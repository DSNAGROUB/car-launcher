package com.mycar.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent

/** A place music can come from, and words that usually appear in the matching head-unit app. */
data class MusicSource(val id: String, val label: String, val keys: List<String>)

val MUSIC_SOURCES = listOf(
    MusicSource("bt", "بلوتوث", listOf("موسيقى البلوتوث", "bt music", "btmusic", "bluetooth music", "a2dp", "bluetooth", "بلوتوث", ".bt")),
    MusicSource("usb", "USB", listOf("usb", "موسيقى", "music", "الوسائط", "media", "player", "mp3")),
    MusicSource("spotify", "سبوتيفاي", listOf("com.spotify.music")),
    MusicSource("radio", "راديو", listOf("radio", "راديو", "الإذاعة", "إذاعة", ".fm", "fm "))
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
        if (launchIntent(c, saved) != null) return saved
    }
    // one entry per icon: (launch target, lowercased package+class, lowercased label)
    val icons = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
        .filter { it.activityInfo.packageName != c.packageName }
        .map {
            val cn = ComponentName(it.activityInfo.packageName, it.activityInfo.name)
            Triple(cn.flattenToString(), cn.flattenToString().lowercase(), it.loadLabel(pm).toString().lowercase())
        }

    // keep the USB guess away from Bluetooth, YouTube, Spotify, radio and video
    val exclude = if (source.id == "usb") {
        listOf("bluetooth", "بلوتوث", ".bt", "youtube", "spotify", "radio", "راديو", "إذاعة", "الإذاعة", "video", "فيديو")
    } else {
        emptyList()
    }
    // keys are in order of preference: the first key that matches any icon wins
    for (k in source.keys) {
        val hit = icons.firstOrNull { (_, id, label) ->
            (id.contains(k) || label.contains(k)) && exclude.none { e -> id.contains(e) || label.contains(e) }
        }
        if (hit != null) return hit.first
    }
    return null
}
