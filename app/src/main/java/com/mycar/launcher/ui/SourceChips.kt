package com.mycar.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mycar.launcher.data.MUSIC_SOURCES
import com.mycar.launcher.data.MusicSource
import com.mycar.launcher.data.targetPackage

/**
 * Bluetooth / USB / Spotify / Radio. Tap opens that source's app; long-press picks another app.
 * [sourceApps] maps source id to its app package (null = not found yet).
 * [playingPackage] lights up the source that is playing right now.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SourceChips(
    sourceApps: Map<String, String?>,
    playingPackage: String?,
    accent: Color,
    onOpen: (MusicSource) -> Unit,
    onChoose: (MusicSource) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier.glass(18.dp).padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        MUSIC_SOURCES.forEach { source ->
            val pkg = sourceApps[source.id]
            val active = pkg != null && targetPackage(pkg) == playingPackage
            val icon = when (source.id) {
                "bt" -> Icons.Rounded.Bluetooth
                "usb" -> Icons.Rounded.Usb
                "radio" -> Icons.Rounded.Radio
                else -> Icons.Rounded.LibraryMusic
            }
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(13.dp))
                    .background(if (active) accent else Color(0x0DFFFFFF))
                    .combinedClickable(onClick = { onOpen(source) }, onLongClick = { onChoose(source) })
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, null, tint = if (active) C.Ink else accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    source.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    color = if (active) C.Ink else C.Sub, maxLines = 1
                )
            }
        }
    }
}
