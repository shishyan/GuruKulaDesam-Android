package org.gurukuladesam.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.gurukuladesam.app.data.model.AppLang
import org.gurukuladesam.app.data.model.DriveAudioAlbum
import org.gurukuladesam.app.data.model.MediaPlaylist
import org.gurukuladesam.app.data.model.MediaVideoItem
import org.gurukuladesam.app.data.model.PlayerTrack
import org.gurukuladesam.app.data.model.YtMusicRelease
import org.gurukuladesam.app.data.prefs.UserPrefs
import org.gurukuladesam.app.ui.MainUiState
import org.gurukuladesam.app.ui.components.VideoRowCard
import org.gurukuladesam.app.ui.strings.uiText

@Composable
fun MediaScreen(
    uiState: MainUiState,
    prefs: UserPrefs,
    selectedPlaylist: MediaPlaylist?,
    onSelectPlaylist: (MediaPlaylist?) -> Unit,
    onOpenVideo: (MediaVideoItem, String, List<MediaVideoItem>) -> Unit,
    onToggleVideoBookmark: (String) -> Unit,
    onPlayTracks: (List<PlayerTrack>, Int) -> Unit
) {
    val t = uiText(prefs.lang)
    var tabIdx by remember { mutableIntStateOf(0) }
    var channelFilter by remember { mutableStateOf("gkd") }
    var categoryFilter by remember { mutableStateOf("all") }
    var query by remember { mutableStateOf("") }
    var selectedAlbum by remember { mutableStateOf<DriveAudioAlbum?>(null) }
    var selectedMusicRelease by remember { mutableStateOf<YtMusicRelease?>(null) }

    val mv = uiState.bundle.mediaVault
    val channelChips = listOf(
        "all" to t.all,
        "gkd" to "@guru-kula-desam",
        "karmicgenie" to "@karmicgenie",
        "influenzian" to "@influenzian"
    )
    val categoryChips = listOf(
        "all" to t.all,
        "devotional_songs" to if (prefs.lang == AppLang.TA) "பக்திப் பாடல்" else "Songs",
        "thirukkural" to if (prefs.lang == AppLang.TA) "திருக்குறள்" else "Thirukkural",
        "tamil_series" to if (prefs.lang == AppLang.TA) "தொடர்கள்" else "Series",
        "thala_varalaru" to if (prefs.lang == AppLang.TA) "தல வரலாறு" else "Temples",
        "meditation_audio" to if (prefs.lang == AppLang.TA) "தியானம்" else "Meditation",
        "operating_manuals" to "Manuals"
    )

    val filteredPlaylists = remember(mv.playlists, channelFilter, categoryFilter, query) {
        val q = query.trim().lowercase()
        mv.playlists.filter { pl ->
            val chOk = channelFilter == "all" || pl.channel == channelFilter
            val catOk = categoryFilter == "all" || pl.category == categoryFilter
            val qOk = q.isEmpty() || pl.title.lowercase().contains(q) || pl.catEn.lowercase().contains(q) || pl.catTa.lowercase().contains(q)
            chOk && catOk && qOk
        }
    }

    val filteredVideos = remember(mv.playlists, channelFilter, categoryFilter, query) {
        val q = query.trim().lowercase()
        mv.playlists
            .filter { (channelFilter == "all" || it.channel == channelFilter) && (categoryFilter == "all" || it.category == categoryFilter) }
            .flatMap { pl -> pl.items.map { it to pl.title } }
            .distinctBy { it.first.ytId }
            .filter { (v, plTitle) ->
                q.isEmpty() || v.title.lowercase().contains(q) || plTitle.lowercase().contains(q)
            }
            .take(150)
    }

    val filteredMusic = remember(mv.ytMusicReleases, query) {
        val q = query.trim().lowercase()
        mv.ytMusicReleases.filter { r ->
            q.isEmpty() || r.title.lowercase().contains(q) || r.group.lowercase().contains(q)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tabIdx) {
            listOf(t.playlists, t.videos, t.music, t.pureAudio).forEachIndexed { idx, label ->
                Tab(
                    selected = tabIdx == idx,
                    onClick = { tabIdx = idx },
                    text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(t.searchVideos) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        if (tabIdx == 0 || tabIdx == 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(channelChips) { (key, label) ->
                    FilterChip(
                        selected = channelFilter == key,
                        onClick = { channelFilter = key },
                        label = { Text(label) }
                    )
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categoryChips) { (key, label) ->
                    FilterChip(
                        selected = categoryFilter == key,
                        onClick = { categoryFilter = key },
                        label = { Text(label) }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        when (tabIdx) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredPlaylists, key = { it.id }) { pl ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPlaylist(pl) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(120.dp)
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF211319))
                            ) {
                                AsyncImage(
                                    model = pl.poster,
                                    contentDescription = pl.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    color = Color(0xCC000000),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        "${pl.count} eps",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pl.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "${if (prefs.lang == AppLang.TA) pl.catTa else pl.catEn} • ${pl.minutesInt} min",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            1 -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredVideos, key = { it.first.ytId }) { (video, plTitle) ->
                    VideoRowCard(
                        video = video,
                        subtitle = plTitle,
                        isBookmarked = prefs.bookmarkedVideos.contains(video.ytId),
                        onToggleBookmark = { onToggleVideoBookmark(video.ytId) },
                        onClick = { onOpenVideo(video, plTitle, filteredVideos.map { it.first }) }
                    )
                }
            }

            2 -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredMusic, key = { it.id }) { release ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMusicRelease = release },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF28121B)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (release.cover.isNotBlank()) {
                                    AsyncImage(
                                        model = release.cover,
                                        contentDescription = release.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(Icons.Filled.MusicNote, contentDescription = null, tint = Color.White)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(release.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${release.count} tracks • ${release.group}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            3 -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(mv.driveAudioAlbums, key = { it.id }) { album ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAlbum = album },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Headphones, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(album.localizedTitle(prefs.lang), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${album.tracks.size} audio tracks • Stream via gurukuladesam.org",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedPlaylist != null) {
        PlaylistSheet(
            playlist = selectedPlaylist,
            prefs = prefs,
            onDismiss = { onSelectPlaylist(null) },
            onToggleVideoBookmark = onToggleVideoBookmark,
            onOpenVideo = { v ->
                onSelectPlaylist(null)
                onOpenVideo(v, selectedPlaylist.title, selectedPlaylist.items)
            }
        )
    }

    selectedMusicRelease?.let { release ->
        ReleaseSheet(
            release = release,
            prefs = prefs,
            onDismiss = { selectedMusicRelease = null },
            onToggleVideoBookmark = onToggleVideoBookmark,
            onOpenVideo = { v ->
                selectedMusicRelease = null
                onOpenVideo(v, release.title, release.tracks)
            }
        )
    }

    selectedAlbum?.let { album ->
        AudioAlbumSheet(
            album = album,
            prefs = prefs,
            onDismiss = { selectedAlbum = null },
            onPlayTrackIndex = { idx ->
                val tracks = album.tracks.filter { it.driveId.isNotBlank() }.map { tr ->
                    PlayerTrack(
                        id = tr.driveId,
                        title = tr.title,
                        subtitle = tr.album.ifBlank { album.localizedTitle(prefs.lang) },
                        url = tr.streamUrl
                    )
                }
                onPlayTracks(tracks, idx)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistSheet(
    playlist: MediaPlaylist,
    prefs: UserPrefs,
    onDismiss: () -> Unit,
    onToggleVideoBookmark: (String) -> Unit,
    onOpenVideo: (MediaVideoItem) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(playlist.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                "${playlist.items.size} episodes • ${playlist.minutesInt} min",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                items(playlist.items, key = { it.ytId }) { video ->
                    VideoRowCard(
                        video = video,
                        subtitle = if (video.episodeNum > 0) "Episode ${video.episodeNum}" else playlist.catEn,
                        isBookmarked = prefs.bookmarkedVideos.contains(video.ytId),
                        onToggleBookmark = { onToggleVideoBookmark(video.ytId) },
                        onClick = { onOpenVideo(video) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReleaseSheet(
    release: YtMusicRelease,
    prefs: UserPrefs,
    onDismiss: () -> Unit,
    onToggleVideoBookmark: (String) -> Unit,
    onOpenVideo: (MediaVideoItem) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Text(release.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                "${release.tracks.size} tracks",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                items(release.tracks, key = { it.ytId }) { track ->
                    VideoRowCard(
                        video = track,
                        subtitle = release.group,
                        isBookmarked = prefs.bookmarkedVideos.contains(track.ytId),
                        onToggleBookmark = { onToggleVideoBookmark(track.ytId) },
                        onClick = { onOpenVideo(track) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AudioAlbumSheet(
    album: DriveAudioAlbum,
    prefs: UserPrefs,
    onDismiss: () -> Unit,
    onPlayTrackIndex: (Int) -> Unit
) {
    val validTracks = remember(album) { album.tracks.filter { it.driveId.isNotBlank() } }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(album.localizedTitle(prefs.lang), style = MaterialTheme.typography.titleLarge)
            Text(
                "${validTracks.size} tracks",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            LazyColumn(contentPadding = PaddingValues(bottom = 28.dp)) {
                items(validTracks.size) { idx ->
                    val tr = validTracks[idx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayTrackIndex(idx) }
                            .padding(vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (tr.album.isNotBlank()) {
                                Text(tr.album, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                        if (tr.ext.isNotBlank()) {
                            Text(tr.ext, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}
