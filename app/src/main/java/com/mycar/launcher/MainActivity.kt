package com.mycar.launcher

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
import com.mycar.launcher.data.openIntent
import com.mycar.launcher.ui.HomeScreen

class MainActivity : ComponentActivity() {
    private lateinit var prefs: Prefs
    private lateinit var tracker: LocationTracker
    private lateinit var media: MediaHub
    private val webView by lazy { createYouTubeWebView(this) }

    private var hasLocation by mutableStateOf(false)
    private var hasMediaAccess by mutableStateOf(false)
    private var isDefaultHome by mutableStateOf(false)
    private var canAutoOpen by mutableStateOf(false)

    private val roleRequest =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            isDefaultHome = AutoStart.isDefaultHome(this)
        }

    private val locationPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            hasLocation = tracker.hasPermission()
            if (hasLocation) tracker.start()
            askToBeHomeOnce()
        }

    /** Opens Android's "choose home app" so the launcher shows on every start. */
    private fun requestDefaultHome() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                try {
                    roleRequest.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
                    return
                } catch (_: Exception) {
                }
            }
        }
        openIntent(this, Intent(Settings.ACTION_HOME_SETTINGS))
    }

    private fun askToBeHomeOnce() {
        if (AutoStart.isDefaultHome(this)) return
        val sp = getSharedPreferences("launcher", MODE_PRIVATE)
        if (sp.getBoolean("asked_home", false)) return
        sp.edit().putBoolean("asked_home", true).apply()
        requestDefaultHome()
    }

    private fun allowAutoOpen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            openIntent(this, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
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
        if (!hasLocation) requestLocation() else askToBeHomeOnce()

        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(prefs.accent))) {
                HomeScreen(
                    prefs = prefs,
                    media = media,
                    webView = webView,
                    hasLocation = hasLocation,
                    hasMediaAccess = hasMediaAccess,
                    isDefaultHome = isDefaultHome,
                    canAutoOpen = canAutoOpen,
                    onRequestLocation = { requestLocation() },
                    onSetDefaultHome = { requestDefaultHome() },
                    onAllowAutoOpen = { allowAutoOpen() }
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
        isDefaultHome = AutoStart.isDefaultHome(this)
        canAutoOpen = AutoStart.canOpenFromBackground(this)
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
