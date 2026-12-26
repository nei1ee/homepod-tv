package dev.neil.homepodtv.audiooutput

import android.content.Context
import dev.neil.homepodtv.audiooutput.protocol.RaopSender.LatencyMode

internal class OutputSettings(context: Context) {
    private val prefs = context.getSharedPreferences("audio_output", Context.MODE_PRIVATE)

    var latency: LatencyMode
        get() = LatencyMode.fromPreference(prefs.getString("latency", null))
        set(value) = prefs.edit().putString("latency", value.name).apply()

    var autoMute: Boolean
        get() = prefs.getBoolean("auto_mute", true)
        set(value) = prefs.edit().putBoolean("auto_mute", value).apply()
}

/** Leave the volume index intact and undo only a mute applied by this session. */
internal class SessionMute(
    private val isMuted: () -> Boolean,
    private val setMuted: (Boolean) -> Unit
) {
    private var owned = false

    fun mute(): Boolean {
        if (isMuted()) return true
        setMuted(true)
        owned = true
        return isMuted().also { owned = it }
    }

    fun restore() {
        if (owned && isMuted()) setMuted(false)
        owned = false
    }
}
