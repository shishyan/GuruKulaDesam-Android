package org.gurukuladesam.app.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.gurukuladesam.app.data.model.AppLang
import org.gurukuladesam.app.data.model.MediaVideoItem
import org.gurukuladesam.app.ui.components.VideoRowCard
import org.gurukuladesam.app.ui.strings.uiText
import org.gurukuladesam.app.ui.theme.AntiqueGold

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
    val view = LocalView.current
    val t = uiText(lang)
    val watchUrl = "https://www.youtube.com/watch?v=${video.ytId}"

    // Keep screen awake while watching sacred films/lectures
    DisposableEffect(view) {
        val prev = view.keepScreenOn
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = prev }
    }

    val embedHtml = """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width,initial-scale=1.0">
          <style>
            html,body { margin:0; padding:0; width:100%; height:100%; background:#000; overflow:hidden; }
            iframe { border:0; width:100%; height:100%; }
          </style>
        </head>
        <body>
          <iframe
            src="https://www.youtube-nocookie.com/embed/${video.ytId}?playsinline=1&rel=0&modestbranding=1"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
            allowfullscreen>
          </iframe>
        </body>
        </html>
    """.trimIndent()

    val upNext = queue.filter { it.ytId != video.ytId }.take(25)

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(seriesTitle.ifBlank { "Guru Kula Desam" }, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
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
                .background(Color.Black)
        ) {
            key(video.ytId) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            webChromeClient = WebChromeClient()
                            loadDataWithBaseURL("https://gurukuladesam.org/", embedHtml, "text/html", "utf-8", null)
                        }
                    },
                    onRelease = { it.destroy() }
                )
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
                            Icon(Icons.Filled.OpenInNew, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(t.openYoutube)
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
                            Icon(Icons.Filled.Share, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Share")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "If a video restricts embedded playback, tap \"${t.openYoutube}\" above to play it directly in YouTube.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
