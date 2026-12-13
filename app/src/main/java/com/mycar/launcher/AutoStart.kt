package com.mycar.launcher

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Brings the launcher to the front when the car starts.
 * - Full boot: BootReceiver (and Android opens the default home app anyway).
 * - Screens that "sleep" when the car is off: the screen turning back on after
 *   more than a minute off, or power coming back, counts as the car starting.
 */
object AutoStart {
    private const val PREFS = "launcher"
    const val KEY_AUTO_OPEN = "auto_open"

    fun enabled(c: Context): Boolean =
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_AUTO_OPEN, true)

    fun open(c: Context) {
        if (!enabled(c)) return
        try {
            c.startActivity(
                Intent(c, MainActivity::class.java).addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                )
            )
        } catch (_: Exception) {
        }
    }

    /** Android 10+ only lets an app open itself from the background with "display over other apps". */
    fun canOpenFromBackground(c: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || Settings.canDrawOverlays(c)

    fun isDefaultHome(c: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val info = c.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return info?.activityInfo?.packageName == c.packageName
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AutoStart.open(context)
    }
}

class LauncherApp : Application() {
    private var screenOffAt = 0L

    private val wakeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> screenOffAt = SystemClock.elapsedRealtime()
                Intent.ACTION_POWER_CONNECTED -> {
                    screenOffAt = 0L
                    AutoStart.open(context)
                }
                else -> {
                    val wasOff = screenOffAt != 0L &&
                        SystemClock.elapsedRealtime() - screenOffAt > 60_000L
                    if (wasOff) {
                        screenOffAt = 0L
                        AutoStart.open(context)
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_POWER_CONNECTED)
        }
        ContextCompat.registerReceiver(this, wakeReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
    }
}
