package com.mycar.launcher.data

import android.content.Context
import android.content.Intent

/** A place music can come from, and words that usually appear in the matching head-unit app. */
data class MusicSource(val id: String, val label: String, val keys: List<String>)

val MUSIC_SOURCES = listOf(
    MusicSource("bt", "بلوتوث", listOf("bluetooth", "بلوتوث", "btmusic", "bt music", "a2dp", ".bt")),
    MusicSource("usb", "USB", listOf("usb", "music", "موسيقى", "الوسائط", "media", "player", "mp3")),
    MusicSource("spotify", "سبوتيفاي", listOf("com.spotify.music")),
    MusicSource("radio", "راديو", listOf("radio", "راديو", ".fm", "fm "))
)

private fun prefs(c: Context) = c.getSharedPreferences("launcher", Context.MODE_PRIVATE)

fun saveSourceApp(c: Context, sourceId: String, pkg: String) {
    prefs(c).edit().putString("src_$sourceId", pkg).apply()
}

/**
 * The app to open for a source: the one the user picked, else a best guess from the
 * installed apps' names, else null (then the UI asks the user to pick).
 */
fun findSourceApp(c: Context, source: MusicSource): String? {
    val pm = c.packageManager
    prefs(c).getString("src_${source.id}", null)?.let { saved ->
        if (pm.getLaunchIntentForPackage(saved) != null) return saved
    }
    val apps = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
        .map { it.activityInfo.packageName to it.loadLabel(pm).toString().lowercase() }
        .filter { it.first != c.packageName }

    // keep the USB guess from landing on Bluetooth, YouTube, Spotify or the radio
    val exclude = if (source.id == "usb") {
        listOf("bluetooth", "بلوتوث", ".bt", "youtube", "spotify", "radio", "راديو", "video", "فيديو")
    } else {
        emptyList()
    }
    return apps.firstOrNull { (original, label) ->
        val pkg = original.lowercase()
        source.keys.any { k -> pkg.contains(k) || label.contains(k) } &&
            exclude.none { e -> pkg.contains(e) || label.contains(e) }
    }?.first
}
