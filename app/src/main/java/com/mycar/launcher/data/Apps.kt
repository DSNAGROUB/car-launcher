package com.mycar.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

/**
 * [pkg] is the launch target: either a package name ("com.waze") or one screen of an app
 * ("com.syu.bt/.BtMusicActivity"). Head units often put several icons in one package,
 * e.g. "بلوتوث" and "موسيقى البلوتوث", so each icon is kept separately.
 */
data class AppEntry(val label: String, val pkg: String, val icon: ImageBitmap)

/** Package part of a launch target. */
fun targetPackage(target: String): String = target.substringBefore('/')

private fun componentOf(target: String): ComponentName? =
    if (target.contains('/')) ComponentName.unflattenFromString(target) else null

/** Every icon in the device's app list (one entry per icon, not per package). */
fun loadApps(context: Context): List<AppEntry> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .filter { it.activityInfo.packageName != context.packageName }
        .map {
            AppEntry(
                label = it.loadLabel(pm).toString(),
                pkg = ComponentName(it.activityInfo.packageName, it.activityInfo.name).flattenToString(),
                icon = it.loadIcon(pm).toBitmap(96, 96).asImageBitmap()
            )
        }
        .distinctBy { it.pkg }
        .sortedBy { it.label.lowercase() }
}

/** Builds the intent that opens a launch target, or null if it isn't installed. */
fun launchIntent(context: Context, target: String): Intent? {
    val pm = context.packageManager
    val cn = componentOf(target)
    if (cn != null) {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(cn)
        return if (pm.resolveActivity(i, 0) != null) i else pm.getLaunchIntentForPackage(cn.packageName)
    }
    return pm.getLaunchIntentForPackage(target)
}

/** One icon's name and picture, or null if it isn't installed. */
fun loadApp(context: Context, target: String): AppEntry? = try {
    val pm = context.packageManager
    val cn = componentOf(target)
    if (cn != null) {
        val info = pm.getActivityInfo(cn, 0)
        AppEntry(info.loadLabel(pm).toString(), target, info.loadIcon(pm).toBitmap(128, 128).asImageBitmap())
    } else if (pm.getLaunchIntentForPackage(target) == null) {
        null
    } else {
        val info = pm.getApplicationInfo(target, 0)
        AppEntry(
            label = pm.getApplicationLabel(info).toString(),
            pkg = target,
            icon = pm.getApplicationIcon(target).toBitmap(128, 128).asImageBitmap()
        )
    }
} catch (e: Exception) {
    null
}

/** Opens an app (or one screen of it). Shows a message if it isn't installed. */
fun launchApp(context: Context, target: String) {
    val intent = launchIntent(context, target)
    if (intent == null) {
        Toast.makeText(context, "التطبيق غير مثبت على الشاشة", Toast.LENGTH_SHORT).show()
        return
    }
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "ما قدر يفتح التطبيق", Toast.LENGTH_SHORT).show()
    }
}

fun openIntent(context: Context, intent: Intent) {
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(context, "غير متاح على هذه الشاشة", Toast.LENGTH_SHORT).show()
    }
}
