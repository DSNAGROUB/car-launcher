package com.mycar.launcher.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.graphics.Bitmap
import android.os.Build
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/** Pauses any video in the YouTube box (so Bluetooth/Spotify music can take over). */
const val PAUSE_VIDEOS_JS = "document.querySelectorAll('video').forEach(function(v){v.pause();});"

/**
 * The YouTube box: one WebView kept alive for the whole session, plus its load status
 * so the box can say what went wrong instead of staying dark.
 */
class YouTubePlayer(context: Context) {
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var progress by mutableStateOf(0)
        private set

    /** Version of the screen's built-in browser engine, e.g. "70.0.3538.110". */
    val engineVersion: String? = detectEngineVersion(context)
    private val engineMajor: Int = engineVersion?.substringBefore('.')?.toIntOrNull() ?: 0

    /** The YouTube site needs a reasonably recent engine; very old ones show a blank page. */
    val engineTooOld: Boolean get() = engineMajor in 1 until MIN_ENGINE

    /** null when the screen has no working Android System WebView. */
    val webView: WebView? = try {
        build(context)
    } catch (e: Throwable) {
        error = "متصفح النظام (Android System WebView) غير موجود أو معطّل في هذي الشاشة"
        loading = false
        null
    }

    fun reload() {
        val w = webView ?: return
        error = null
        loading = true
        if (w.url.isNullOrBlank()) w.loadUrl(HOME) else w.reload()
    }

    fun pauseVideos() {
        webView?.evaluateJavascript(PAUSE_VIDEOS_JS, null)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun build(context: Context): WebView = WebView(context).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        // stop YouTube's feed from autoplaying previews (they can steal the audio from Bluetooth)
        settings.mediaPlaybackRequiresUserGesture = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        // present as normal mobile Chrome; some sites refuse embedded browsers
        settings.userAgentString = settings.userAgentString.replace("; wv", "")
        setBackgroundColor(android.graphics.Color.BLACK)
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val scheme = request.url.scheme ?: ""
                return !(scheme == "http" || scheme == "https")
            }

            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                loading = true
                error = null
            }

            override fun onPageFinished(view: WebView, url: String?) {
                loading = false
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, err: WebResourceError) {
                if (request.isForMainFrame) {
                    loading = false
                    error = "ما قدر يفتح يوتيوب. تأكد إن الشاشة متصلة بالإنترنت\n(${err.description})"
                }
            }

            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                // keep the launcher alive if the browser engine crashes
                error = "توقف متصفح يوتيوب. اضغط إعادة المحاولة"
                loading = false
                return true
            }
        }
        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                this@YouTubePlayer.progress = newProgress
            }
        }
        loadUrl(HOME)
    }

    companion object {
        const val HOME = "https://m.youtube.com"
        private const val MIN_ENGINE = 90

        fun detectEngineVersion(context: Context): String? {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WebView.getCurrentWebViewPackage()?.versionName?.let { return it }
            }
            for (p in listOf("com.google.android.webview", "com.android.webview", "com.android.chrome")) {
                try {
                    return context.packageManager.getPackageInfo(p, 0).versionName
                } catch (_: Exception) {
                }
            }
            return null
        }
    }
}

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

/** The player plus whatever status it needs: loading, an error with buttons, or audio-only. */
@Composable
private fun PlayerArea(player: YouTubePlayer, accent: Color, audioOnly: Boolean, showWeb: Boolean, onOpenApp: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        val web = player.webView
        if (web != null && showWeb) WebHost(web, Modifier.fillMaxSize())

        val context = androidx.compose.ui.platform.LocalContext.current
        val error = player.error ?: if (player.engineTooOld) {
            "متصفح النظام في الشاشة قديم (نسخة ${player.engineVersion}) ويوتيوب ما يشتغل عليه.\nحدّث \"Android System WebView\" من المتجر"
        } else {
            null
        }
        if (error != null) {
            Column(
                Modifier.fillMaxSize().background(Color(0xF2101318)).padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(error, fontSize = 13.sp, color = C.Sub, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (player.engineTooOld) {
                        SmallButton("تحديث من المتجر", accent, C.Ink) {
                            try {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.webview"))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            } catch (_: Exception) {
                            }
                        }
                    } else if (web != null) {
                        SmallButton("إعادة المحاولة", accent, C.Ink) { player.reload() }
                    }
                    SmallButton("افتح تطبيق يوتيوب", Color(0x1FFFFFFF), C.Text, onOpenApp)
                }
            }
        } else if (player.loading) {
            Box(
                Modifier.align(Alignment.BottomCenter).padding(8.dp)
                    .clip(RoundedCornerShape(50)).background(Color(0xCC000000))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    "جاري تحميل يوتيوب… ${player.progress}%  ·  WebView ${player.engineVersion?.substringBefore('.') ?: "?"}",
                    fontSize = 12.sp, color = C.Sub
                )
            }
        }
        if (audioOnly) AudioOnlyOverlay(accent)
    }
}

@Composable
private fun SmallButton(label: String, bg: Color, fg: Color, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(50)).background(bg).clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = fg)
    }
}

@Composable
fun YouTubeCard(
    player: YouTubePlayer,
    accent: Color,
    expanded: Boolean,
    audioOnly: Boolean,
    onExpand: () -> Unit,
    onOpenApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.glassNoClip().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                .background(Color.Black, RoundedCornerShape(14.dp))
        ) {
            PlayerArea(player, accent, audioOnly, showWeb = !expanded, onOpenApp = onOpenApp)
        }
    }
}

@Composable
fun YouTubeFullscreen(player: YouTubePlayer, accent: Color, audioOnly: Boolean, onOpenApp: () -> Unit, onClose: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
    ) {
        PlayerArea(player, accent, audioOnly, showWeb = true, onOpenApp = onOpenApp)
        Box(Modifier.align(Alignment.TopEnd).padding(12.dp)) {
            RoundButton(Icons.Rounded.FullscreenExit, "تصغير", 52.dp, Color(0xB3000000), Color.White, onClose)
        }
    }
}
