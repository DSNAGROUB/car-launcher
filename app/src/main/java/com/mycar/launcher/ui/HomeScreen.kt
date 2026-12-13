package com.mycar.launcher.ui

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mycar.launcher.data.DriveData
import com.mycar.launcher.data.MediaHub
import com.mycar.launcher.data.PrayerTimes
import com.mycar.launcher.data.Prefs
import com.mycar.launcher.data.Weather
import com.mycar.launcher.data.fetchWeather
import com.mycar.launcher.data.MUSIC_SOURCES
import com.mycar.launcher.data.MusicSource
import com.mycar.launcher.data.findSourceApp
import com.mycar.launcher.data.launchApp
import com.mycar.launcher.data.saveSourceApp
import com.mycar.launcher.data.openIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

// Riyadh, used until the GPS gives a position
private const val DEFAULT_LAT = 24.7136
private const val DEFAULT_LNG = 46.6753

@Composable
fun HomeScreen(
    prefs: Prefs,
    media: MediaHub,
    youtube: YouTubePlayer,
    hasLocation: Boolean,
    hasMediaAccess: Boolean,
    isDefaultHome: Boolean,
    canAutoOpen: Boolean,
    onRequestLocation: () -> Unit,
    onSetDefaultHome: () -> Unit,
    onAllowAutoOpen: () -> Unit
) {
    val context = LocalContext.current
    val accent = Color(prefs.accent)

    val speed by DriveData.speedKmh.collectAsState()
    val tripKm by DriveData.tripKm.collectAsState()
    val tripSeconds by DriveData.tripSeconds.collectAsState()
    val location by DriveData.location.collectAsState()
    val gpsStatus by DriveData.gpsStatus.collectAsState()
    val nowPlaying by media.state.collectAsState()

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000L - now % 1000L)
        }
    }

    val lat = location?.latitude ?: DEFAULT_LAT
    val lng = location?.longitude ?: DEFAULT_LNG
    val nextPrayer = remember(now / 60_000L, lat.roundToInt(), lng.roundToInt()) {
        PrayerTimes.next(now, lat, lng)
    }

    var weather by remember { mutableStateOf<Weather?>(null) }
    LaunchedEffect(lat.roundToInt(), lng.roundToInt()) {
        while (true) {
            fetchWeather(lat, lng)?.let { weather = it }
            delay(30 * 60 * 1000L)
        }
    }

    var mode by remember { mutableStateOf("عادي") }
    var showDrawer by remember { mutableStateOf(false) }
    var pickingPin by remember { mutableStateOf(false) }
    var choosingSource by remember { mutableStateOf<MusicSource?>(null) }
    var sourceApps by remember { mutableStateOf<Map<String, String?>>(emptyMap()) }
    var sourcesVersion by remember { mutableStateOf(0) }
    LaunchedEffect(sourcesVersion) {
        sourceApps = withContext(Dispatchers.Default) {
            MUSIC_SOURCES.associate { it.id to findSourceApp(context, it) }
        }
    }
    val openSource: (MusicSource) -> Unit = { source ->
        val pkg = sourceApps[source.id]
        if (pkg != null) launchApp(context, pkg) else choosingSource = source
    }
    var showSettings by remember { mutableStateOf(false) }
    var ytExpanded by remember { mutableStateOf(false) }

    val audioOnly = prefs.audioOnlyWhileMoving && speed > 10f
    val openMediaSettings = {
        openIntent(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    val openYouTubeApp = { launchApp(context, "com.google.android.youtube") }

    BackHandler(enabled = showDrawer || showSettings || ytExpanded || choosingSource != null || pickingPin) {
        choosingSource = null
        pickingPin = false
        showDrawer = false
        showSettings = false
        ytExpanded = false
    }

    val dock = listOf(
        DockItem("الخرائط", Icons.Rounded.Map) { launchApp(context, "com.google.android.apps.maps") },
        DockItem("ويز", Icons.Rounded.Navigation) { launchApp(context, "com.waze") },
        DockItem("يوتيوب", Icons.Rounded.SmartDisplay) { launchApp(context, "com.google.android.youtube") },
        DockItem("سبوتيفاي", Icons.Rounded.LibraryMusic) { launchApp(context, "com.spotify.music") },
        DockItem("واتساب", Icons.Rounded.Chat) { launchApp(context, "com.whatsapp") },
        DockItem("الثيم", Icons.Rounded.Palette) { showSettings = true },
        DockItem("الإعدادات", Icons.Rounded.Settings) { openIntent(context, Intent(Settings.ACTION_SETTINGS)) },
        DockItem("التطبيقات", Icons.Rounded.Apps) { showDrawer = true }
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalContentColor provides C.Text
    ) {
        Box(Modifier.fillMaxSize()) {
          if (prefs.layout == Prefs.LAYOUT_MINIMAL) {
            MinimalHome(
                prefs = prefs,
                now = now,
                nextPrayer = nextPrayer,
                weather = weather,
                nowPlaying = nowPlaying,
                accent = accent,
                onPlayPause = {
                    youtube.pauseVideos()
                    media.playPause()
                },
                onNext = { media.next() },
                onPrevious = { media.previous() },
                onAddApp = { pickingPin = true },
                onOpenDrawer = { showDrawer = true },
                onOpenSettings = { showSettings = true }
            )
          } else {
            AnimatedBackground(accent, prefs.animated)

            Column(
                Modifier.fillMaxSize().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // right: time + next prayer, YouTube, music
                    Column(
                        Modifier.weight(0.28f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ClockCard(now, nextPrayer, accent, Modifier.fillMaxWidth())
                        YouTubeCard(
                            youtube, accent, ytExpanded, audioOnly,
                            onExpand = { ytExpanded = true },
                            onOpenApp = openYouTubeApp,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                        SourceChips(
                            sourceApps = sourceApps,
                            playingPackage = nowPlaying?.let { media.sourcePackage() },
                            accent = accent,
                            onOpen = openSource,
                            onChoose = { choosingSource = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        MusicCard(
                            np = nowPlaying,
                            hasAccess = hasMediaAccess,
                            accent = accent,
                            onEnable = openMediaSettings,
                            onPlayPause = {
                                youtube.pauseVideos()
                                media.playPause()
                            },
                            onOpenSource = { media.sourcePackage()?.let { launchApp(context, it) } },
                            onNext = { media.next() },
                            onPrevious = { media.previous() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // center: speed
                    DriveCard(
                        speed, tripKm, tripSeconds, gpsStatus, accent, mode,
                        onMode = { mode = it },
                        modifier = Modifier.weight(0.43f).fillMaxHeight()
                    )

                    // left: weather + navigation
                    Column(
                        Modifier.weight(0.29f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WeatherCard(weather, accent, Modifier.fillMaxWidth())
                        NavCard(
                            accent,
                            onMaps = { launchApp(context, "com.google.android.apps.maps") },
                            onWaze = { launchApp(context, "com.waze") },
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                    }
                }
                Dock(dock, accent, Modifier.fillMaxWidth())
            }
          }

            if (ytExpanded) {
                YouTubeFullscreen(youtube, accent, audioOnly, openYouTubeApp) { ytExpanded = false }
            }
            if (showDrawer) {
                AppDrawer { showDrawer = false }
            }
            if (pickingPin) {
                AppDrawer(
                    title = "أضف تطبيق للشاشة السوداء",
                    subtitle = "اختر التطبيق اللي تبيه يظهر كأيقونة",
                    onPick = { pkg -> prefs.updatePinned(prefs.pinned + pkg) },
                    onClose = { pickingPin = false }
                )
            }
            choosingSource?.let { source ->
                AppDrawer(
                    title = "اختر تطبيق ${source.label}",
                    subtitle = "التطبيق اللي يفتح لما تضغط زر ${source.label}. تقدر تغيّره بضغطة طويلة على الزر",
                    onPick = { pkg ->
                        saveSourceApp(context, source.id, pkg)
                        sourcesVersion++
                        launchApp(context, pkg)
                    },
                    onClose = { choosingSource = null }
                )
            }
            if (showSettings) {
                SettingsSheet(
                    prefs = prefs,
                    hasLocation = hasLocation,
                    hasMediaAccess = hasMediaAccess,
                    isDefaultHome = isDefaultHome,
                    canAutoOpen = canAutoOpen,
                    onRequestLocation = onRequestLocation,
                    onMediaAccess = openMediaSettings,
                    onSetDefaultHome = onSetDefaultHome,
                    onAllowAutoOpen = onAllowAutoOpen,
                    onClose = { showSettings = false }
                )
            }
        }
    }
}
