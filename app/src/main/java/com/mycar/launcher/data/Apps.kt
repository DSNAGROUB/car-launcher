package com.mycar.launcher.data

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class AppEntry(val label: String, val pkg: String, val icon: ImageBitmap)

/** Every app that has an icon in the device's app list. */
fun loadApps(context: Context): List<AppEntry> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, 0)
        .filter { it.activityInfo.packageName != context.packageName }
        .map {
            AppEntry(
                label = it.loadLabel(pm).toString(),
                pkg = it.activityInfo.packageName,
                icon = it.loadIcon(pm).toBitmap(96, 96).asImageBitmap()
            )
        }
        .distinctBy { it.pkg }
        .sortedBy { it.label.lowercase() }
}

/** One app's name and icon, or null if it isn't installed. */
fun loadApp(context: Context, pkg: String): AppEntry? = try {
    val pm = context.packageManager
    if (pm.getLaunchIntentForPackage(pkg) == null) {
        null
    } else {
        val info = pm.getApplicationInfo(pkg, 0)
        AppEntry(
            label = pm.getApplicationLabel(info).toString(),
            pkg = pkg,
            icon = pm.getApplicationIcon(pkg).toBitmap(128, 128).asImageBitmap()
        )
    }
} catch (e: Exception) {
    null
}

/** Opens an app by package name. Shows a message if it isn't installed. */
fun launchApp(context: Context, pkg: String) {
    val intent = context.packageManager.getLaunchIntentForPackage(pkg)
    if (intent == null) {
        Toast.makeText(context, "التطبيق غير مثبت على الشاشة", Toast.LENGTH_SHORT).show()
        return
    }
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

fun openIntent(context: Context, intent: Intent) {
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(context, "غير متاح على هذه الشاشة", Toast.LENGTH_SHORT).show()
    }
}
