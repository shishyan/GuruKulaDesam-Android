package org.gurukuladesam.app.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private const val MOBILE_CLEAN_JS = """
(function() {
  if (document.getElementById('gkd-mobile-app-fix')) return;
  var style = document.createElement('style');
  style.id = 'gkd-mobile-app-fix';
  style.textContent = [
    'html, body { max-width: 100vw !important; overflow-x: hidden !important; -webkit-overflow-scrolling: touch !important; }',
    '.vwa-header, .vwa-footer, .gkd-float-dock, .gkd-quick-dock, .gkd-guru-fab, #gkdFloatDock, .no-print-app { display: none !important; }',
    'img, svg, iframe, video { max-width: 100% !important; }',
    'table { display: block !important; overflow-x: auto !important; max-width: 100% !important; }'
  ].join('\n');
  document.head.appendChild(style);
})();
"""

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ReaderWebScreen(
    url: String,
    title: String,
    bookModeUrl: String? = null,
    webModeUrl: String? = null,
    onPlayAudio: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    var progress by remember { mutableIntStateOf(0) }
    var activeMode by remember(url) {
        mutableStateOf(if (url.contains("view=web")) "web" else "book")
    }
    var currentUrl by remember(url) { mutableStateOf(url) }
    var textZoom by remember { mutableIntStateOf(100) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    // Keep screen awake while reading books
    DisposableEffect(view) {
        val prev = view.keepScreenOn
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = prev }
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onBack()
        }
    }

    fun switchMode(mode: String) {
        val target = if (mode == "book") bookModeUrl else webModeUrl
        if (target != null && activeMode != mode) {
            activeMode = mode
            loadError = null
            currentUrl = target
            webViewRef?.loadUrl(target)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                if (onPlayAudio != null) {
                    IconButton(onClick = onPlayAudio) {
                        Icon(
                            imageVector = Icons.Filled.Headphones,
                            contentDescription = "Listen audiobook",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = { webViewRef?.reload(); loadError = null }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Reload")
                }
                IconButton(onClick = {
                    context.startActivity(
                        Intent.createChooser(
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, currentUrl)
                            },
                            "Share Page"
                        )
                    )
                }) {
                    Icon(Icons.Filled.Share, contentDescription = "Share")
                }
                IconButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl)))
                }) {
                    Icon(Icons.Filled.OpenInBrowser, contentDescription = "Open in browser")
                }
            }
        )

        // Compact native reader toolbar (Book / Web toggle + Text Size A-/A+)
        if (bookModeUrl != null && webModeUrl != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = activeMode == "book",
                        onClick = { switchMode("book") },
                        label = { Text("Flipbook") }
                    )
                    FilterChip(
                        selected = activeMode == "web",
                        onClick = { switchMode("web") },
                        label = { Text("Scroll") }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            textZoom = (textZoom - 10).coerceAtLeast(80)
                            webViewRef?.settings?.textZoom = textZoom
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Filled.TextDecrease, contentDescription = "Smaller text", modifier = Modifier.size(18.dp))
                    }
                    Text("${textZoom}%", style = MaterialTheme.typography.labelSmall)
                    IconButton(
                        onClick = {
                            textZoom = (textZoom + 10).coerceAtMost(160)
                            webViewRef?.settings?.textZoom = textZoom
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Filled.TextIncrease, contentDescription = "Larger text", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        if (progress in 1..99) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (loadError != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Unable to load reader page right now.",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = loadError.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = {
                        loadError = null
                        webViewRef?.loadUrl(currentUrl)
                    }) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Retry")
                    }
                }
            } else {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            webViewRef = this
                            CookieManager.getInstance().setAcceptCookie(true)
                            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.databaseEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.builtInZoomControls = true
                            settings.displayZoomControls = false
                            settings.textZoom = textZoom
                            settings.userAgentString = settings.userAgentString + " GuruKulaDesamApp/1.2"

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, u: String?, favicon: Bitmap?) {
                                    if (u != null) currentUrl = u
                                    loadError = null
                                }

                                override fun onPageFinished(view: WebView?, u: String?) {
                                    if (u != null && u.contains("gurukuladesam.org")) {
                                        view?.evaluateJavascript(MOBILE_CLEAN_JS, null)
                                    }
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        loadError = error?.description?.toString() ?: "Network error"
                                    }
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val target = request?.url ?: return false
                                    val host = target.host.orEmpty().lowercase()
                                    return if (host.endsWith("gurukuladesam.org") ||
                                        host.endsWith("gurukuladesam.com") ||
                                        host.endsWith("shishyan.github.io") ||
                                        host.contains("youtube")
                                    ) {
                                        false
                                    } else {
                                        runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, target)) }
                                        true
                                    }
                                }
                            }
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                }
                            }
                            loadUrl(url)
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
}
