package dev.neil.homepodtv.audiooutput

import dev.neil.homepodtv.audiooutput.protocol.RaopSender.LatencyMode
import org.junit.Assert.*
import org.junit.Test

class OutputSettingsTest {
    @Test fun bufferChoicesMatchTransportFramesAndDefaultTo250ms() {
        assertEquals(listOf(100, 250, 1500, 2000), LatencyMode.entries.map { it.milliseconds }.sorted())
        assertEquals(LatencyMode.LOW, LatencyMode.fromPreference(null))
        assertEquals(LatencyMode.LOW, LatencyMode.fromPreference("invalid"))
        for (mode in LatencyMode.entries) {
            assertEquals(mode, LatencyMode.fromPreference(mode.name))
            assertTrue(mode.frames in mode.min..mode.max)
        }
    }

    @Test fun onlyUndoesOurOwnMuteOnce() {
        var muted = false
        val changes = mutableListOf<Boolean>()
        val session = SessionMute({ muted }) { muted = it; changes.add(it) }
        assertTrue(session.mute())
        assertTrue(muted)
        session.restore()
        session.restore()
        assertEquals(listOf(true, false), changes)
    }

    @Test fun leavesAlreadyMutedDeviceAlone() {
        val session = SessionMute({ true }) { fail("Unexpected volume change") }
        assertTrue(session.mute())
        session.restore()
    }

    @Test fun respectsManualUnmute() {
        var muted = false
        val session = SessionMute({ muted }) { assertTrue(it); muted = it }
        session.mute()
        muted = false
        session.restore()
    }

    @Test fun unsupportedMuteDoesNotClaimALaterUserMute() {
        var muted = false
        val session = SessionMute({ muted }) { assertTrue(it) }
        assertFalse(session.mute())
        muted = true
        session.restore()
    }
}
