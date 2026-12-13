package com.mycar.launcher.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow

/** Live driving data shared with the UI. */
object DriveData {
    val speedKmh = MutableStateFlow(0f)
    val tripKm = MutableStateFlow(0f)
    val tripSeconds = MutableStateFlow(0L)
    val location = MutableStateFlow<Location?>(null)
}

/** Reads speed from the screen's GPS. No connection to the car is needed. */
class LocationTracker(private val context: Context) : LocationListener {
    private val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private var last: Location? = null
    private var started = false

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun start() {
        if (started || !hasPermission()) return
        try {
            val known = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                } else {
                    null
                }
            if (known != null) DriveData.location.value = known

            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, this, Looper.getMainLooper())
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 60_000L, 50f, this, Looper.getMainLooper())
            }
            started = true
        } catch (e: Exception) {
            started = false
        }
    }

    fun stop() {
        try {
            lm.removeUpdates(this)
        } catch (_: Exception) {
        }
        started = false
    }

    override fun onLocationChanged(loc: Location) {
        if (loc.provider == LocationManager.GPS_PROVIDER) {
            val prev = last
            var kmh = if (loc.hasSpeed()) loc.speed * 3.6f else 0f
            if (!loc.hasSpeed() && prev != null) {
                val dt = (loc.time - prev.time) / 1000f
                if (dt > 0f) kmh = prev.distanceTo(loc) / dt * 3.6f
            }
            if (kmh < 2f) kmh = 0f
            DriveData.speedKmh.value = kmh

            if (prev != null && kmh > 3f) {
                DriveData.tripKm.value = DriveData.tripKm.value + prev.distanceTo(loc) / 1000f
                val step = ((loc.time - prev.time) / 1000L).coerceIn(0L, 5L)
                DriveData.tripSeconds.value = DriveData.tripSeconds.value + step
            }
            last = loc
        }
        DriveData.location.value = loc
    }

    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
}
