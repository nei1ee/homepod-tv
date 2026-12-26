package dev.neil.homepodtv

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import dev.neil.homepodtv.ui.HomePodScreen
import dev.neil.homepodtv.ui.isTv

class MainActivity : ComponentActivity() {
    private val network = registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (!allowed && Build.VERSION.SDK_INT >= 37 && !shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_LOCAL_NETWORK)) {
            startActivity(appSettingsIntent())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (packageManager.hasSystemFeature("android.software.leanback")) {
            WindowCompat.getInsetsController(window, window.decorView).hide(WindowInsetsCompat.Type.systemBars())
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    val tv = isTv()
                    Column(Modifier.safeDrawingPadding().padding(horizontal = if (tv) 40.dp else 12.dp, vertical = 20.dp)) {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(16.dp))
                        HomePodScreen {
                            if (Build.VERSION.SDK_INT >= 37) network.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
                        }
                    }
                }
            }
        }
    }
}
