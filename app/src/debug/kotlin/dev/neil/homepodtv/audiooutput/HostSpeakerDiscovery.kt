package dev.neil.homepodtv.audiooutput

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL

private const val MAX_SNAPSHOT_BYTES = 128 * 1024
private val txtFields = listOf("model", "gid", "gpn", "igl", "deviceid", "tsid")

internal suspend fun watchHostSpeakers(onRecords: (List<SpeakerRecord>) -> Unit): Nothing {
    if (Build.HARDWARE != "ranchu" && Build.HARDWARE != "goldfish") awaitCancellation()
    var previous: String? = null
    var emptyPolls = 0
    while (true) {
        val snapshot = withContext(Dispatchers.IO) { fetchSnapshot() }
        if (snapshot != previous) {
            val records = snapshot?.let(::parseSpeakers).orEmpty()
            // Allow one missed Bonjour scan (the host refreshes every five seconds).
            if (records.isNotEmpty() || ++emptyPolls >= 4) {
                previous = snapshot
                emptyPolls = 0
                onRecords(records)
            }
        } else {
            emptyPolls = 0
        }
        delay(2_000)
    }
}

private fun fetchSnapshot(): String? {
    val endpoint = URL("http://10.0.2.2:8765/speakers")
    val connection = endpoint.openConnection(Proxy.NO_PROXY) as HttpURLConnection
    try {
        connection.connectTimeout = 1_000
        connection.readTimeout = 1_000
        connection.instanceFollowRedirects = false
        if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
        val bytes = ByteArray(MAX_SNAPSHOT_BYTES + 1)
        var size = 0
        connection.inputStream.use { input ->
            while (size < bytes.size) {
                val read = input.read(bytes, size, bytes.size - size)
                if (read == -1) break
                size += read
            }
        }
        return if (size <= MAX_SNAPSHOT_BYTES) bytes.decodeToString(endIndex = size) else null
    } catch (_: IOException) {
        return null
    } finally {
        connection.disconnect()
    }
}

private fun parseSpeakers(snapshot: String): List<SpeakerRecord> {
    try {
        val entries = JSONArray(snapshot)
        return buildList {
            for (index in 0 until minOf(entries.length(), 64)) {
                val entry = entries.optJSONObject(index) ?: continue
                val txt = entry.optJSONObject("txt") ?: continue
                val attributes = txtFields.associateWith { txt.optString(it).encodeToByteArray() }
                speakerRecord(entry.optString("name"), entry.optString("host"), entry.optInt("port"), attributes)
                    ?.let { add(it) }
            }
        }
    } catch (_: JSONException) {
        return emptyList()
    }
}
