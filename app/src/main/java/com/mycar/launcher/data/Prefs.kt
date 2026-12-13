package com.mycar.launcher.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Launcher settings, saved on the device and observable by the UI. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("launcher", Context.MODE_PRIVATE)

    var accent by mutableIntStateOf(sp.getInt(KEY_ACCENT, ACCENTS[0]))
        private set
    var animated by mutableStateOf(sp.getBoolean(KEY_ANIMATED, true))
        private set
    var audioOnlyWhileMoving by mutableStateOf(sp.getBoolean(KEY_AUDIO_ONLY, false))
        private set

    fun updateAccent(value: Int) {
        accent = value
        sp.edit().putInt(KEY_ACCENT, value).apply()
    }

    fun updateAnimated(value: Boolean) {
        animated = value
        sp.edit().putBoolean(KEY_ANIMATED, value).apply()
    }

    fun updateAudioOnly(value: Boolean) {
        audioOnlyWhileMoving = value
        sp.edit().putBoolean(KEY_AUDIO_ONLY, value).apply()
    }

    companion object {
        private const val KEY_ACCENT = "accent"
        private const val KEY_ANIMATED = "animated"
        private const val KEY_AUDIO_ONLY = "audio_only"

        /** Amber, blue, green, red */
        val ACCENTS = listOf(
            0xFFF2A93B.toInt(),
            0xFF4FA3FF.toInt(),
            0xFF3DD68C.toInt(),
            0xFFE5675A.toInt()
        )
    }
}
