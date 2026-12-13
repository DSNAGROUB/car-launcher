package com.mycar.launcher

import android.Manifest
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.mycar.launcher.data.LocationTracker
import com.mycar.launcher.data.MediaHub
import com.mycar.launcher.data.Prefs
import com.mycar.launcher.data.createYouTubeWebView
import com.mycar.launcher.ui.HomeScreen

class MainActivity : ComponentActivity() {
    private lateinit var prefs: Prefs
    private lateinit var tracker: LocationTracker
    private lateinit var media: MediaHub
    private val webView by lazy { createYouTubeWebView(this) }

    private var hasLocation by mutableStateOf(false)
    private var hasMediaAccess by mutableStateOf(false)

    private val locationPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            hasLocation = tracker.hasPermission()
            if (hasLocation) tracker.start()
        }

    private fun requestLocation() {
        locationPermission.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        tracker = LocationTracker(applicationContext)
        media = MediaHub(applicationContext)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemBars()

        hasLocation = tracker.hasPermission()
        if (!hasLocation) requestLocation()

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(prefs.accent))) {
                HomeScreen(
                    prefs = prefs,
                    media = media,
                    webView = webView,
                    hasLocation = hasLocation,
                    hasMediaAccess = hasMediaAccess,
                    onRequestLocation = { requestLocation() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        hasLocation = tracker.hasPermission()
        if (hasLocation) tracker.start()
        hasMediaAccess = media.hasAccess()
        media.start()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    override fun onDestroy() {
        tracker.stop()
        media.stop()
        super.onDestroy()
    }

    private fun hideSystemBars() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}
