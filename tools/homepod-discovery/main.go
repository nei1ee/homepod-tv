//go:build darwin && cgo

// HomePod discovery for Android Emulator debug builds, using macOS Bonjour.
package main

/*
#include <arpa/inet.h>
#include <dns_sd.h>
#include <poll.h>
#include <stdint.h>
#include <stdlib.h>

extern void addService(uintptr_t, DNSServiceFlags, uint32_t, char *, char *);
extern void setService(uintptr_t, char *, uint16_t, uint16_t, unsigned char *);

static inline void browseReply(DNSServiceRef ref, DNSServiceFlags flags, uint32_t index,
    DNSServiceErrorType error, const char *name, const char *type, const char *domain, void *context) {
    if (!error) addService((uintptr_t)context, flags, index, (char *)name, (char *)domain);
}

static inline void resolveReply(DNSServiceRef ref, DNSServiceFlags flags, uint32_t index,
    DNSServiceErrorType error, const char *fullName, const char *host, uint16_t port,
    uint16_t txtLen, const unsigned char *txt, void *context) {
    if (!error) setService((uintptr_t)context, (char *)host, ntohs(port), txtLen, (unsigned char *)txt);
}

static inline DNSServiceErrorType browse(DNSServiceRef *ref, uintptr_t handle) {
    return DNSServiceBrowse(ref, 0, 0, "_airplay._tcp", "local.", browseReply, (void *)handle);
}

static inline DNSServiceErrorType resolve(DNSServiceRef *ref, uint32_t index, char *name,
    char *domain, uintptr_t handle) {
    return DNSServiceResolve(ref, 0, index, name, "_airplay._tcp", domain, resolveReply, (void *)handle);
}

static inline int waitForReply(DNSServiceRef ref, int milliseconds) {
    struct pollfd socket = { .fd = DNSServiceRefSockFD(ref), .events = POLLIN };
    return poll(&socket, 1, milliseconds);
}
*/
import "C"

import (
	"context"
	"encoding/json"
	"errors"
	"log"
	"net"
	"net/http"
	"os"
	"os/signal"
	"runtime/cgo"
	"slices"
	"strings"
	"sync"
	"sync/atomic"
	"syscall"
	"time"
	"unsafe"
)

const listenAddress = "127.0.0.1:8765"

type service struct {
	name, domain string
	index        C.uint32_t
}

type speaker struct {
	Name string            `json:"name"`
	Host string            `json:"host"`
	Port int               `json:"port"`
	TXT  map[string]string `json:"txt"`
}

//export addService
func addService(handle C.uintptr_t, flags C.DNSServiceFlags, index C.uint32_t, name, domain *C.char) {
	services := cgo.Handle(handle).Value().(map[service]struct{})
	entry := service{C.GoString(name), C.GoString(domain), index}
	if flags&C.kDNSServiceFlagsAdd == 0 {
		delete(services, entry)
	} else if len(services) < 64 {
		services[entry] = struct{}{}
	}
}

//export setService
func setService(handle C.uintptr_t, host *C.char, port, length C.uint16_t, txt *C.uchar) {
	result := cgo.Handle(handle).Value().(*speaker)
	result.Host, result.Port = C.GoString(host), int(port)
	result.TXT = make(map[string]string)
	for _, key := range []string{"model", "gid", "gpn", "igl", "deviceid", "tsid"} {
		cKey := C.CString(key)
		var size C.uint8_t
		value := C.TXTRecordGetValuePtr(length, unsafe.Pointer(txt), cKey, &size)
		C.free(unsafe.Pointer(cKey))
		if value != nil {
			result.TXT[key] = string(C.GoBytes(value, C.int(size)))
		}
	}
}

func processReplies(ctx context.Context, ref C.DNSServiceRef, done func() bool) {
	for ctx.Err() == nil && !done() {
		ready := C.waitForReply(ref, 100)
		if ready < 0 || (ready > 0 && C.DNSServiceProcessResult(ref) != 0) {
			return
		}
	}
}

func resolveSpeaker(ctx context.Context, entry service) speaker {
	result := speaker{Name: entry.name}
	handle := cgo.NewHandle(&result)
	defer handle.Delete()
	name, domain := C.CString(entry.name), C.CString(entry.domain)
	defer C.free(unsafe.Pointer(name))
	defer C.free(unsafe.Pointer(domain))
	var ref C.DNSServiceRef
	if C.resolve(&ref, entry.index, name, domain, C.uintptr_t(handle)) != 0 {
		return speaker{}
	}
	defer C.DNSServiceRefDeallocate(ref)
	processReplies(ctx, ref, func() bool { return result.Host != "" })
	model := result.TXT["model"]
	if !strings.HasPrefix(model, "AudioAccessory") && !strings.HasPrefix(model, "HomePod") {
		return speaker{}
	}
	addresses, err := net.DefaultResolver.LookupNetIP(ctx, "ip4", result.Host)
	if err != nil || len(addresses) == 0 {
		return speaker{}
	}
	result.Host = addresses[0].String()
	return result
}

func discover(ctx context.Context) []speaker {
	services := make(map[service]struct{})
	handle := cgo.NewHandle(services)
	defer handle.Delete()
	var ref C.DNSServiceRef
	if code := C.browse(&ref, C.uintptr_t(handle)); code != 0 {
		log.Printf("Bonjour browse failed (%d)", code)
		return []speaker{}
	}
	browseContext, cancelBrowse := context.WithTimeout(ctx, time.Second)
	processReplies(browseContext, ref, func() bool { return false })
	cancelBrowse()
	C.DNSServiceRefDeallocate(ref)

	resolveContext, cancelResolve := context.WithTimeout(ctx, 2*time.Second)
	defer cancelResolve()
	var workers sync.WaitGroup
	results := make(chan speaker, len(services))
	for entry := range services {
		workers.Go(func() { results <- resolveSpeaker(resolveContext, entry) })
	}
	workers.Wait()
	close(results)

	speakers := make([]speaker, 0, len(services))
	for result := range results {
		if result.Port > 0 {
			speakers = append(speakers, result)
		}
	}
	slices.SortFunc(speakers, func(a, b speaker) int {
		return strings.Compare(a.Name+"\x00"+a.Host, b.Name+"\x00"+b.Host)
	})
	return speakers
}

func main() {
	ctx, stop := signal.NotifyContext(context.Background(), os.Interrupt, syscall.SIGTERM)
	defer stop()
	listener, err := net.Listen("tcp4", listenAddress)
	if err != nil {
		log.Fatal(err)
	}
	var snapshot atomic.Value
	snapshot.Store([]speaker{})
	var worker sync.WaitGroup
	worker.Go(func() {
		ticker := time.NewTicker(5 * time.Second)
		defer ticker.Stop()
		for ctx.Err() == nil {
			snapshot.Store(discover(ctx))
			select {
			case <-ctx.Done():
				return
			case <-ticker.C:
			}
		}
	})
	mux := http.NewServeMux()
	mux.HandleFunc("GET /speakers", func(w http.ResponseWriter, r *http.Request) {
		if r.Host != listenAddress && r.Host != "10.0.2.2:8765" {
			http.Error(w, "Unexpected host", http.StatusBadRequest)
			return
		}
		w.Header().Set("Content-Type", "application/json")
		w.Header().Set("Cache-Control", "no-store")
		if err := json.NewEncoder(w).Encode(snapshot.Load()); err != nil {
			log.Printf("Writing snapshot: %v", err)
		}
	})
	server := &http.Server{
		Handler: mux, ReadHeaderTimeout: 2 * time.Second, WriteTimeout: 2 * time.Second,
		IdleTimeout: 10 * time.Second,
	}
	context.AfterFunc(ctx, func() { _ = server.Close() })
	log.Printf("HomePod discovery listening at http://%s/speakers", listenAddress)
	err = server.Serve(listener)
	stop()
	worker.Wait()
	if err != nil && !errors.Is(err, http.ErrServerClosed) {
		log.Fatal(err)
	}
}
