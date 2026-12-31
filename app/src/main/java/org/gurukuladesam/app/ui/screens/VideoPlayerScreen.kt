package org.gurukuladesam.app.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import org.gurukuladesam.app.data.model.AppLang
import org.gurukuladesam.app.data.model.MediaVideoItem
import org.gurukuladesam.app.ui.components.VideoRowCard
import org.gurukuladesam.app.ui.strings.uiText
import org.gurukuladesam.app.ui.theme.AntiqueGold

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private class YtPlayerBridge(
    private val onErrorCode: (Int) -> Unit,
    private val onEnded: () -> Unit
) {
    @JavascriptInterface
    fun postError(code: Int) {
        onErrorCode(code)
    }

    @JavascriptInterface
    fun postEnded() {
        onEnded()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoPlayerScreen(
    video: MediaVideoItem,
    seriesTitle: String,
    queue: List<MediaVideoItem> = emptyList(),
    lang: AppLang,
    bookmarkedIds: Set<String> = emptySet(),
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onToggleQueueItemBookmark: (String) -> Unit = {},
    onSelectVideo: (MediaVideoItem) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val view = LocalView.current
    val t = uiText(lang)

    val watchUrl = "https://www.youtube.com/watch?v=${video.ytId}"
    val drivePreviewUrl = video.driveId.takeIf { it.isNotBlank() }
        ?.let { "https://drive.google.com/file/d/$it/preview" }

    var ytErrorCode by remember(video.ytId) { mutableStateOf<Int?>(null) }
    var useDriveFallback by remember(video.ytId) { mutableStateOf(false) }
    var retryTick by remember(video.ytId) { mutableIntStateOf(0) }
    var customView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    val upNext = remember(queue, video.ytId) {
        queue.filter { it.ytId != video.ytId }.take(30)
    }

    fun exitFullscreen() {
        customViewCallback?.onCustomViewHidden()
        customView = null
        customViewCallback = null
        activity?.let { act ->
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            WindowCompat.getInsetsController(act.window, act.window.decorView)
                .show(WindowInsetsCompat.Type.systemBars())
        }
    }

    BackHandler {
        if (customView != null) {
            exitFullscreen()
        } else {
            onBack()
        }
    }

    DisposableEffect(view) {
        val prev = view.keepScreenOn
        view.keepScreenOn = true
        onDispose {
            view.keepScreenOn = prev
            activity?.let { act ->
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(act.window, act.window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // YouTube IFrame API HTML with proper origin, strict-origin referrer, auto-play, error & end hooks
    val ytHtml = remember(video.ytId, retryTick) {
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="UTF-8">
          <meta name="viewport" content="width=device-width,initial-scale=1.0,maximum-scale=1.0,user-scalable=no">
          <meta name="referrer" content="strict-origin-when-cross-origin">
          <style>
            * { margin:0; padding:0; box-sizing:border-box; }
            html, body, #player { width:100%; height:100%; background:#000; overflow:hidden; }
            iframe { width:100%; height:100%; border:0; }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script>
            var tag = document.createElement('script');
            tag.src = "https://www.youtube.com/iframe_api";
            var firstScriptTag = document.getElementsByTagName('script')[0];
            firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

            var player;
            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                width: '100%',
                height: '100%',
                host: 'https://www.youtube-nocookie.com',
                videoId: '${video.ytId}',
                playerVars: {
                  playsinline: 1,
                  autoplay: 1,
                  rel: 0,
                  modestbranding: 1,
                  fs: 1,
                  origin: 'https://gurukuladesam.org',
                  widget_referrer: 'https://gurukuladesam.org/'
                },
                events: {
                  onReady: function(e) {
                    try { e.target.playVideo(); } catch (_) {}
                  },
                  onStateChange: function(e) {
                    if (e.data === 0 && window.GkdPlayer) {
                      window.GkdPlayer.postEnded();
                    }
                  },
                  onError: function(e) {
                    if (window.GkdPlayer) {
                      window.GkdPlayer.postError(e.data || 150);
                    }
                  }
                }
              });
            }
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    // Fullscreen video overlay when user taps YouTube's fullscreen button
    val fsView = customView
    if (fsView != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        (fsView.parent as? ViewGroup)?.removeView(fsView)
                        addView(
                            fsView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                }
            )
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(seriesTitle.ifBlank { "Guru Kula Desam" }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                if (upNext.isNotEmpty()) {
                    IconButton(onClick = { onSelectVideo(upNext.first()) }) {
                        Icon(Icons.Filled.SkipNext, contentDescription = "Next video")
                    }
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save video",
                        tint = if (isBookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (ytErrorCode != null && !useDriveFallback) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1A0F13))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = Color(0xFFF4C84A),
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = when (ytErrorCode) {
                            100 -> "This video is unavailable or removed on YouTube."
                            101, 150, 153 -> "This video cannot be embedded here by YouTube."
                            else -> "Playback error ($ytErrorCode)."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFDF3D7),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(watchUrl)))
                        }) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t.openYoutube)
                        }
                        if (drivePreviewUrl != null) {
                            OutlinedButton(onClick = {
                                ytErrorCode = null
                                useDriveFallback = true
                            }) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Play Backup")
                            }
                        } else {
                            OutlinedButton(onClick = {
                                ytErrorCode = null
                                retryTick++
                            }) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Retry")
                            }
                        }
                    }
                }
            } else {
                key("${video.ytId}_${useDriveFallback}_$retryTick") {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                setBackgroundColor(android.graphics.Color.BLACK)
                                CookieManager.getInstance().setAcceptCookie(true)
                                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.databaseEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.userAgentString = settings.userAgentString.replace("; wv", "")

                                addJavascriptInterface(
                                    YtPlayerBridge(
                                        onErrorCode = { code ->
                                            post {
                                                if (drivePreviewUrl != null && !useDriveFallback) {
                                                    useDriveFallback = true
                                                } else {
                                                    ytErrorCode = code
                                                }
                                            }
                                        },
                                        onEnded = {
                                            post {
                                                upNext.firstOrNull()?.let(onSelectVideo)
                                            }
                                        }
                                    ),
                                    "GkdPlayer"
                                )

                                webViewClient = object : WebViewClient() {
                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?
                                    ) {
                                        if (request?.isForMainFrame == true) {
                                            ytErrorCode = error?.errorCode ?: -1
                                        }
                                    }
                                }

                                webChromeClient = object : WebChromeClient() {
                                    override fun onShowCustomView(v: View?, cb: CustomViewCallback?) {
                                        if (v == null) return
                                        customView = v
                                        customViewCallback = cb
                                        activity?.let { act ->
                                            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                            val controller = WindowCompat.getInsetsController(act.window, act.window.decorView)
                                            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                                            controller.hide(WindowInsetsCompat.Type.systemBars())
                                        }
                                    }

                                    override fun onHideCustomView() {
                                        exitFullscreen()
                                    }
                                }

                                if (useDriveFallback && drivePreviewUrl != null) {
                                    loadUrl(drivePreviewUrl)
                                } else {
                                    loadDataWithBaseURL(
                                        "https://gurukuladesam.org/",
                                        ytHtml,
                                        "text/html",
                                        "utf-8",
                                        "https://gurukuladesam.org/"
                                    )
                                }
                            }
                        },
                        onRelease = { wv ->
                            wv.stopLoading()
                            wv.destroy()
                        }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (seriesTitle.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = seriesTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (video.formattedDuration.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Duration: ${video.formattedDuration}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(watchUrl))) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t.openYoutube)
                        }
                        if (drivePreviewUrl != null && !useDriveFallback) {
                            OutlinedButton(onClick = {
                                ytErrorCode = null
                                useDriveFallback = true
                            }) {
                                Text("HD Mirror")
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                context.startActivity(
                                    Intent.createChooser(
                                        Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${video.title}\n$watchUrl\n— Guru Kula Desam")
                                        },
                                        "Share Video"
                                    )
                                )
                            }
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (upNext.isNotEmpty()) {
                item {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    Text(
                        text = if (lang == AppLang.TA) "அடுத்த காணொளிகள் (${upNext.size})" else "Up Next in Series (${upNext.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                items(upNext, key = { it.ytId }) { item ->
                    VideoRowCard(
                        video = item,
                        subtitle = if (item.episodeNum > 0) "Episode ${item.episodeNum}" else seriesTitle,
                        isBookmarked = bookmarkedIds.contains(item.ytId),
                        onToggleBookmark = { onToggleQueueItemBookmark(item.ytId) },
                        onClick = { onSelectVideo(item) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
