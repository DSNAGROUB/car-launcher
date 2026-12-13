package com.mycar.launcher.ui

import android.webkit.WebView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mycar.launcher.data.AppEntry
import com.mycar.launcher.data.Prefs
import com.mycar.launcher.data.launchApp
import com.mycar.launcher.data.loadApps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Blocks taps from reaching what's underneath, without a ripple. */
@Composable
private fun Modifier.consumeTaps(): Modifier =
    this.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}

@Composable
fun AppDrawer(
    title: String = "كل التطبيقات",
    subtitle: String? = null,
    onPick: ((String) -> Unit)? = null,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val apps by produceState(initialValue = emptyList<AppEntry>()) {
        value = withContext(Dispatchers.Default) { loadApps(context) }
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xF207090D))
            .consumeTaps()
            .padding(24.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                if (subtitle != null) Text(subtitle, fontSize = 14.sp, color = C.Muted)
            }
            RoundButton(Icons.Rounded.Close, "إغلاق", 48.dp, Color(0x1AFFFFFF), Color.White, onClose)
        }
        Spacer(Modifier.height(16.dp))
        LazyVerticalGrid(columns = GridCells.Adaptive(112.dp), modifier = Modifier.fillMaxSize()) {
            items(apps, key = { it.pkg }) { app ->
                Column(
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            if (onPick != null) onPick(app.pkg) else launchApp(context, app.pkg)
                            onClose()
                        }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(app.icon, contentDescription = null, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        app.label, fontSize = 13.sp, color = C.Sub, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsSheet(
    prefs: Prefs,
    hasLocation: Boolean,
    hasMediaAccess: Boolean,
    isDefaultHome: Boolean,
    canAutoOpen: Boolean,
    onRequestLocation: () -> Unit,
    onMediaAccess: () -> Unit,
    onSetDefaultHome: () -> Unit,
    onAllowAutoOpen: () -> Unit,
    onClose: () -> Unit
) {
    val accent = Color(prefs.accent)
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xB3000000))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .width(520.dp)
                .glass(26.dp, Color(0xF0141820))
                .consumeTaps()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("إعدادات الواجهة", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                RoundButton(Icons.Rounded.Close, "إغلاق", 44.dp, Color(0x1AFFFFFF), Color.White, onClose)
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("لون الثيم", fontSize = 15.sp, color = C.Sub)
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Prefs.ACCENTS.forEach { c ->
                        val selected = c == prefs.accent
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(3.dp, if (selected) Color.White else Color.Transparent, CircleShape)
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .clickable { prefs.updateAccent(c) }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("شكل الواجهة", fontSize = 15.sp, color = C.Sub)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(Prefs.LAYOUT_FULL to "كاملة مع العداد", Prefs.LAYOUT_MINIMAL to "أسود فخم").forEach { (id, label) ->
                        val on = prefs.layout == id
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (on) accent else Color(0x0FFFFFFF))
                                .clickable { prefs.updateLayout(id) }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (on) C.Ink else C.Text)
                        }
                    }
                }
            }
            if (prefs.layout == Prefs.LAYOUT_MINIMAL) {
                ToggleRow("أيقونات بالأبيض والأسود", "تعطي الشاشة السوداء شكل أفخم", prefs.monoIcons, accent) {
                    prefs.updateMonoIcons(it)
                }
            }

            ToggleRow("خلفية متحركة", "أطفئها إذا حسيت الشاشة ثقيلة", prefs.animated, accent) {
                prefs.updateAnimated(it)
            }
            ToggleRow(
                "يوتيوب: صوت فقط أثناء القيادة",
                "إذا مطفي، الفيديو يشتغل دايماً",
                prefs.audioOnlyWhileMoving, accent
            ) { prefs.updateAudioOnly(it) }

            ToggleRow(
                "افتح الواجهة أول ما تشتغل السيارة",
                "ترجع لها تلقائياً عند تشغيل الشاشة",
                prefs.autoOpen, accent
            ) { prefs.updateAutoOpen(it) }
            if (prefs.autoOpen && !canAutoOpen) {
                ActionRow("السماح بالفتح التلقائي", "فعّل \"الظهور فوق التطبيقات\" للانشر السيارة", accent, onAllowAutoOpen)
            }
            if (isDefaultHome) {
                ActionRow("✓ هذي واجهتك الرئيسية", "اضغط لو تبي تغيّرها", C.Muted, onSetDefaultHome)
            } else {
                ActionRow("تعيين كواجهة رئيسية", "اختر لانشر السيارة ثم \"دائماً\"", accent, onSetDefaultHome)
            }
            if (!hasLocation) ActionRow("السماح بالموقع", "للسرعة وأوقات الصلاة والطقس", accent, onRequestLocation)
            if (!hasMediaAccess) ActionRow("التحكم بالموسيقى", "فعّل لانشر السيارة في القائمة", accent, onMediaAccess)
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, accent: Color, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 13.sp, color = C.Muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = accent, checkedThumbColor = C.Ink)
        )
    }
}

@Composable
private fun ActionRow(title: String, subtitle: String, accent: Color, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x0FFFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = accent)
            Text(subtitle, fontSize = 13.sp, color = C.Muted)
        }
    }
}
