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
    var autoOpen by mutableStateOf(sp.getBoolean(KEY_AUTO_OPEN, true))
        private set

    /** "full" = speedometer layout, "minimal" = black screen with chosen icons. */
    var layout by mutableStateOf(sp.getString(KEY_LAYOUT, LAYOUT_FULL) ?: LAYOUT_FULL)
        private set
    /** Apps pinned on the black screen, in order. */
    var pinned by mutableStateOf(
        sp.getString(KEY_PINNED, null)?.split(',')?.filter { it.isNotBlank() } ?: DEFAULT_PINNED
    )
        private set
    var monoIcons by mutableStateOf(sp.getBoolean(KEY_MONO, true))
        private set

    fun updateLayout(value: String) {
        layout = value
        sp.edit().putString(KEY_LAYOUT, value).apply()
    }

    fun updatePinned(value: List<String>) {
        pinned = value.distinct()
        sp.edit().putString(KEY_PINNED, pinned.joinToString(",")).apply()
    }

    fun updateMonoIcons(value: Boolean) {
        monoIcons = value
        sp.edit().putBoolean(KEY_MONO, value).apply()
    }

    fun updateAutoOpen(value: Boolean) {
        autoOpen = value
        sp.edit().putBoolean(KEY_AUTO_OPEN, value).apply()
    }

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
        private const val KEY_AUTO_OPEN = "auto_open" // same key AutoStart reads
        private const val KEY_LAYOUT = "layout"
        private const val KEY_PINNED = "pinned"
        private const val KEY_MONO = "mono_icons"
        const val LAYOUT_FULL = "full"
        const val LAYOUT_MINIMAL = "minimal"

        val DEFAULT_PINNED = listOf(
            "com.google.android.apps.maps",
            "com.waze",
            "com.google.android.youtube",
            "com.spotify.music",
            "com.whatsapp"
        )

        /** Amber, blue, green, red */
        val ACCENTS = listOf(
            0xFFF2A93B.toInt(),
            0xFF4FA3FF.toInt(),
            0xFF3DD68C.toInt(),
            0xFFE5675A.toInt()
        )
    }
}
