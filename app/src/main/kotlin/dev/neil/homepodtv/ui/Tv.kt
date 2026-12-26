package dev.neil.homepodtv.ui

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

internal val TvText = Color(0xFFF5F5F7)
internal val TvMuted = Color(0xFFB6B6BE)
internal val TvTile = Color(0xFF28282E)
internal val TvInk = Color(0xFF111113)
internal const val FOCUS_MS = 110

@Composable
internal fun isTv() = LocalConfiguration.current.uiMode and Configuration.UI_MODE_TYPE_MASK == Configuration.UI_MODE_TYPE_TELEVISION ||
    LocalContext.current.packageManager.hasSystemFeature("android.software.leanback") ||
    LocalConfiguration.current.touchscreen == Configuration.TOUCHSCREEN_NOTOUCH

internal suspend fun FocusRequester.requestFocusUntilLanded() {
    repeat(10) {
        if (runCatching { requestFocus() }.getOrDefault(false)) return
        withFrameNanos { }
    }
}
