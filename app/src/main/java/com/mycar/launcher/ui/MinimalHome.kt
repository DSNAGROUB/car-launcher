package com.mycar.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mycar.launcher.data.AppEntry
import com.mycar.launcher.data.HijriDate
import com.mycar.launcher.data.NextPrayer
import com.mycar.launcher.data.NowPlaying
import com.mycar.launcher.data.Prefs
import com.mycar.launcher.data.Weather
import com.mycar.launcher.data.launchApp
import com.mycar.launcher.data.loadApp
import com.mycar.launcher.data.weatherLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Gold = Color(0xFFD8B26A)
private val Hair = Color(0x1FFFFFFF)

/**
 * "أسود فخم": pure black, a large thin clock, one line of date / prayer / weather,
 * a small now-playing line, and a row of small icons the driver picks.
 * Long-press any icon to edit (remove with ✕, add with +).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MinimalHome(
    prefs: Prefs,
    now: Long,
    nextPrayer: NextPrayer,
    weather: Weather?,
    nowPlaying: NowPlaying?,
    accent: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onAddApp: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    var editing by remember { mutableStateOf(false) }

    val apps by produceState(initialValue = emptyList<AppEntry>(), prefs.pinned) {
        value = withContext(Dispatchers.Default) { prefs.pinned.mapNotNull { loadApp(context, it) } }
    }
    val mono = remember(prefs.monoIcons) {
        if (prefs.monoIcons) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // a very faint warm glow behind the clock
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width / 2f, size.height * 0.38f),
                    radius = size.height * 0.7f
                ),
                radius = size.height * 0.7f,
                center = Offset(size.width / 2f, size.height * 0.38f)
            )
        }

        // corner buttons: settings and all apps
        Row(
            Modifier.align(Alignment.TopStart).padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RoundButton(Icons.Rounded.Settings, "الإعدادات", 44.dp, Color(0x14FFFFFF), C.Muted, onOpenSettings)
            RoundButton(Icons.Rounded.Apps, "كل التطبيقات", 44.dp, Color(0x14FFFFFF), C.Muted, onOpenDrawer)
        }

        Column(
            Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))

            Text(
                HijriDate.timeText(now),
                fontSize = 128.sp, fontWeight = FontWeight.Thin, color = Color.White,
                lineHeight = 130.sp, letterSpacing = (-2).sp
            )
            Text(
                HijriDate.gregorianText(now) + "   ·   " + HijriDate.hijriText(now),
                fontSize = 17.sp, color = C.Muted
            )
            Spacer(Modifier.height(18.dp))

            // prayer · weather
            Row(
                Modifier.border(1.dp, Hair, RoundedCornerShape(50)).padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("${nextPrayer.name} ${nextPrayer.time}", fontSize = 16.sp, color = Gold, fontWeight = FontWeight.Medium)
                Text(nextPrayer.remaining, fontSize = 14.sp, color = C.Muted)
                if (weather != null) {
                    Box(Modifier.size(4.dp).clip(CircleShape).background(Hair))
                    Text("${weather.temp}°  ${weatherLabel(weather.code)}", fontSize = 15.sp, color = C.Sub)
                }
            }

            Spacer(Modifier.weight(1f))

            // now playing
            if (nowPlaying != null && (nowPlaying.title.isNotBlank() || nowPlaying.app.isNotBlank())) {
                Row(
                    Modifier
                        .widthIn(max = 560.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x0FFFFFFF))
                        .padding(start = 20.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(Modifier.weight(1f, fill = false)) {
                        Text(
                            nowPlaying.title.ifBlank { nowPlaying.app }, fontSize = 15.sp, color = Color.White,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        if (nowPlaying.artist.isNotBlank()) {
                            Text(nowPlaying.artist, fontSize = 12.sp, color = C.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    RoundButton(Icons.Rounded.SkipNext, "السابق", 40.dp, Color.Transparent, C.Sub, onPrevious)
                    RoundButton(
                        if (nowPlaying.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        "تشغيل أو إيقاف", 44.dp, Gold, Color.Black, onPlayPause
                    )
                    RoundButton(Icons.Rounded.SkipPrevious, "التالي", 40.dp, Color.Transparent, C.Sub, onNext)
                }
                Spacer(Modifier.height(18.dp))
            }

            // pinned icons
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                apps.forEach { app ->
                    Box {
                        Column(
                            Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .combinedClickable(
                                    onClick = { if (editing) editing = false else launchApp(context, app.pkg) },
                                    onLongClick = { editing = true }
                                )
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                app.icon, contentDescription = app.label,
                                colorFilter = mono, alpha = if (prefs.monoIcons) 0.85f else 1f,
                                modifier = Modifier.size(46.dp)
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                app.label, fontSize = 11.sp, color = C.Muted, maxLines = 1,
                                overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 72.dp)
                            )
                        }
                        if (editing) {
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE5675A))
                                    .clickable { prefs.updatePinned(prefs.pinned - app.pkg) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Close, "إزالة", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
                if (editing || apps.isEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, Hair, RoundedCornerShape(16.dp))
                                .clickable(onClick = onAddApp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, "إضافة تطبيق", tint = Gold, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.height(5.dp))
                        Text("إضافة", fontSize = 11.sp, color = C.Muted)
                    }
                }
                if (editing) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Gold)
                            .clickable { editing = false }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text("تم", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
                    }
                }
            }
            if (!editing && apps.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text("اضغط مطوّل على أي أيقونة للتعديل", fontSize = 11.sp, color = Color(0x55FFFFFF))
            }
        }
    }
}
