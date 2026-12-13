package com.mycar.launcher.ui

import android.view.ViewGroup
import android.webkit.WebView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mycar.launcher.data.HijriDate
import com.mycar.launcher.data.NextPrayer
import com.mycar.launcher.data.NowPlaying
import com.mycar.launcher.data.Weather
import com.mycar.launcher.data.weatherLabel
import java.util.Locale

@Composable
fun RoundButton(
    icon: ImageVector,
    description: String,
    size: Dp,
    background: Color,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

// ---------------- Time + next prayer ----------------
@Composable
fun ClockCard(now: Long, next: NextPrayer, accent: Color, modifier: Modifier = Modifier) {
    Row(
        modifier.glass().padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(HijriDate.timeText(now), fontSize = 46.sp, fontWeight = FontWeight.SemiBold, lineHeight = 48.sp)
            Text(HijriDate.gregorianText(now), fontSize = 14.sp, color = C.Sub)
            Text(HijriDate.hijriText(now), fontSize = 12.sp, color = C.Muted)
        }
        Column(
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x0FFFFFFF))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("الصلاة القادمة", fontSize = 11.sp, color = C.Muted)
            Text(next.name, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(next.time, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = accent)
            Text(next.remaining, fontSize = 11.sp, color = C.Muted)
        }
    }
}

// ---------------- YouTube ----------------
/** Shows the shared WebView. Moving it between the card and full screen keeps the video playing. */
@Composable
fun WebHost(webView: WebView, modifier: Modifier = Modifier) {
    AndroidView(
        factory = {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView
        },
        modifier = modifier
    )
}

@Composable
fun AudioOnlyOverlay(accent: Color) {
    Box(Modifier.fillMaxSize().background(Color(0xF2101318)), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.Headphones, null, tint = accent, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(6.dp))
            Text("الصوت فقط أثناء القيادة", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("ترجع الصورة إذا وقفت", fontSize = 12.sp, color = C.Muted)
        }
    }
}

@Composable
fun YouTubeCard(
    webView: WebView,
    accent: Color,
    expanded: Boolean,
    audioOnly: Boolean,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.glass().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.SmartDisplay, null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text("يوتيوب", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            RoundButton(Icons.Rounded.Fullscreen, "ملء الشاشة", 36.dp, Color(0x14FFFFFF), C.Sub, onExpand)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
        ) {
            if (!expanded) WebHost(webView, Modifier.fillMaxSize())
            if (audioOnly) AudioOnlyOverlay(accent)
        }
    }
}

// ---------------- Music ----------------
@Composable
fun MusicCard(
    np: NowPlaying?,
    hasAccess: Boolean,
    accent: Color,
    onEnable: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rowModifier = if (hasAccess) modifier else modifier.clickable(onClick = onEnable)
    Row(
        rowModifier
            .glass(tint = Color(0x8C2A2012))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x14FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.MusicNote, null, tint = accent)
        }
        Column(Modifier.weight(1f)) {
            val title: String
            val subtitle: String
            if (!hasAccess) {
                title = "فعّل التحكم بالموسيقى"
                subtitle = "اضغط هنا واسمح للتطبيق"
            } else if (np == null) {
                title = "لا يوجد تشغيل"
                subtitle = "شغّل سبوتيفاي أو بلوتوث الجوال"
            } else {
                title = np.title.ifBlank { np.app.ifBlank { "يعمل الآن" } }
                subtitle = np.artist.ifBlank { np.app }
            }
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 12.sp, color = C.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (hasAccess) {
            RoundButton(Icons.Rounded.SkipNext, "السابق", 40.dp, Color(0x14FFFFFF), C.Text, onPrevious)
            RoundButton(
                if (np?.playing == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                "تشغيل أو إيقاف", 48.dp, accent, C.Ink, onPlayPause
            )
            RoundButton(Icons.Rounded.SkipPrevious, "التالي", 40.dp, Color(0x14FFFFFF), C.Text, onNext)
        }
    }
}

// ---------------- Center: speed + trip ----------------
@Composable
fun DriveCard(
    speed: Float,
    tripKm: Float,
    tripSeconds: Long,
    accent: Color,
    mode: String,
    onMode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.glass(26.dp, Color(0x73101319)).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Speedometer(speed, accent, Modifier.fillMaxWidth().weight(1f))
        Spacer(Modifier.height(10.dp))
        val avg = if (tripSeconds > 0) tripKm / (tripSeconds / 3600f) else 0f
        val h = tripSeconds / 3600
        val m = (tripSeconds % 3600) / 60
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Stat(String.format(Locale.US, "%.1f", tripKm), "كم الرحلة", Modifier.weight(1f))
            Stat("$h:" + m.toString().padStart(2, '0'), "مدة القيادة", Modifier.weight(1f))
            Stat(avg.toInt().toString(), "متوسط السرعة", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.clip(RoundedCornerShape(50)).background(Color(0x0FFFFFFF)).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("اقتصادي", "عادي", "رياضي").forEach { label ->
                val on = label == mode
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (on) accent else Color.Transparent)
                        .clickable { onMode(label) }
                        .padding(horizontal = 22.dp, vertical = 10.dp)
                ) {
                    Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (on) C.Ink else C.Sub)
                }
            }
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Color(0x0DFFFFFF)).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(label, fontSize = 12.sp, color = C.Muted, textAlign = TextAlign.Center)
    }
}

// ---------------- Weather ----------------
@Composable
fun WeatherCard(weather: Weather?, accent: Color, modifier: Modifier = Modifier) {
    Row(
        modifier.glass().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(weather?.let { "${it.temp}°" } ?: "--°", fontSize = 38.sp, fontWeight = FontWeight.SemiBold, lineHeight = 42.sp)
            Text(weather?.let { weatherLabel(it.code) } ?: "جاري التحميل…", fontSize = 13.sp, color = C.Muted)
        }
        val icon = when (weather?.code ?: 0) {
            0 -> Icons.Rounded.WbSunny
            in 51..67, in 80..82 -> Icons.Rounded.WaterDrop
            in 71..77 -> Icons.Rounded.AcUnit
            in 95..99 -> Icons.Rounded.Thunderstorm
            else -> Icons.Rounded.Cloud
        }
        Icon(icon, null, tint = accent, modifier = Modifier.size(44.dp))
    }
}

// ---------------- Navigation shortcuts ----------------
@Composable
fun NavCard(accent: Color, onMaps: () -> Unit, onWaze: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.glass(tint = Color(0xB3101319))) {
        // decorative map
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val road = Color(0xFF1F2530)
            val thick = 12f * density
            listOf(0.22f, 0.55f, 0.82f).forEach { y -> drawLine(road, Offset(0f, h * y), Offset(w, h * y), thick) }
            listOf(0.2f, 0.55f, 0.83f).forEach { x -> drawLine(road, Offset(w * x, 0f), Offset(w * x, h), thick) }
            val route = Path().apply {
                moveTo(w * 0.2f, h)
                lineTo(w * 0.2f, h * 0.55f)
                lineTo(w * 0.55f, h * 0.55f)
                lineTo(w * 0.55f, h * 0.22f)
                lineTo(w, h * 0.22f)
            }
            drawPath(route, accent, style = Stroke(6f * density, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(accent.copy(alpha = 0.3f), 14f * density, Offset(w * 0.2f, h * 0.75f))
            drawCircle(Color.White, 6f * density, Offset(w * 0.2f, h * 0.75f))
        }
        Column(
            Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xE00E1116))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text("إلى وين؟", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("افتح الخرائط بلمسة", fontSize = 13.sp, color = C.Muted)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NavButton("خرائط قوقل", Icons.Rounded.Map, accent, onMaps, Modifier.weight(1f))
                NavButton("ويز", Icons.Rounded.Navigation, accent, onWaze, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun NavButton(label: String, icon: ImageVector, accent: Color, onClick: () -> Unit, modifier: Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xE00E1116))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ---------------- Dock ----------------
data class DockItem(val label: String, val icon: ImageVector, val onClick: () -> Unit)

@Composable
fun Dock(items: List<DockItem>, accent: Color, modifier: Modifier = Modifier) {
    Row(
        modifier.glass(24.dp).height(76.dp).padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { i, item ->
            Column(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = item.onClick)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(item.icon, null, tint = if (i == items.lastIndex) accent else C.Sub, modifier = Modifier.size(26.dp))
                Spacer(Modifier.height(4.dp))
                Text(item.label, fontSize = 12.sp, color = C.Sub, maxLines = 1)
            }
        }
    }
}
