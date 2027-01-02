package org.gurukuladesam.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.gurukuladesam.app.data.model.BookItem
import org.gurukuladesam.app.data.model.MediaPlaylist
import org.gurukuladesam.app.data.model.MediaVideoItem
import org.gurukuladesam.app.data.model.ThemePref
import org.gurukuladesam.app.ui.components.FullAudioPlayerSheet
import org.gurukuladesam.app.ui.components.GlobalSearchSheet
import org.gurukuladesam.app.ui.components.MiniAudioPlayerBar
import org.gurukuladesam.app.ui.screens.CoursesScreen
import org.gurukuladesam.app.ui.screens.ExploreScreen
import org.gurukuladesam.app.ui.screens.HomeScreen
import org.gurukuladesam.app.ui.screens.LibraryScreen
import org.gurukuladesam.app.ui.screens.MediaScreen
import org.gurukuladesam.app.ui.screens.ReaderWebScreen
import org.gurukuladesam.app.ui.screens.VideoPlayerScreen
import org.gurukuladesam.app.ui.strings.uiText
import org.gurukuladesam.app.ui.theme.GkdAmbientBackdrop
import org.gurukuladesam.app.ui.theme.GkdPaletteId
import org.gurukuladesam.app.ui.theme.GuruKulaDesamTheme
import org.gurukuladesam.app.ui.theme.LocalGkdPalette
import org.gurukuladesam.app.ui.theme.pageMoodForTab

private data class NavItem(val label: String, val icon: ImageVector)
private data class WebTarget(
    val url: String,
    val title: String,
    val audioBook: BookItem? = null,
    val bookModeUrl: String? = null,
    val webModeUrl: String? = null
)
private data class VideoTarget(
    val video: MediaVideoItem,
    val seriesTitle: String,
    val queue: List<MediaVideoItem> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GkdApp(
    viewModel: MainViewModel,
    initialDeepLink: String? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val t = uiText(prefs.lang)

    var selectedTab by remember { mutableIntStateOf(0) }
    var webTarget by remember { mutableStateOf<WebTarget?>(null) }
    var videoTarget by remember { mutableStateOf<VideoTarget?>(null) }
    var selectedBook by remember { mutableStateOf<BookItem?>(null) }
    var selectedPlaylist by remember { mutableStateOf<MediaPlaylist?>(null) }
    var showFullPlayer by remember { mutableStateOf(false) }
    var showGlobalSearch by remember { mutableStateOf(false) }

    LaunchedEffect(initialDeepLink) {
        if (!initialDeepLink.isNullOrBlank() && initialDeepLink.startsWith("https://gurukuladesam.org")) {
            webTarget = WebTarget(initialDeepLink, "Guru Kula Desam")
        }
    }

    val userPalette = remember(prefs.paletteKey) { GkdPaletteId.fromKey(prefs.paletteKey) }
    val activePalette = when {
        videoTarget != null -> GkdPaletteId.OBSIDIAN_SAFFRON
        else -> pageMoodForTab(selectedTab, userPalette, prefs.adaptivePageMoods)
    }
    val effectiveThemePref = if (activePalette in setOf(
            GkdPaletteId.PEACOCK_PRISM,
            GkdPaletteId.OBSIDIAN_SAFFRON,
            GkdPaletteId.COSMIC_NEEL,
            GkdPaletteId.MIDNIGHT_AMETHYST
        )
    ) ThemePref.DARK else prefs.themePref

    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, prefs.fontScale) {
        Density(baseDensity.density, baseDensity.fontScale * prefs.fontScale)
    }

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        GuruKulaDesamTheme(themePref = effectiveThemePref, paletteId = activePalette) {
            GkdAmbientBackdrop {
                // Full-screen Reader overlay (with optional simultaneous Audiobook playback button)
                webTarget?.let { target ->
                    val audioAction = target.audioBook?.takeIf { uiState.bundle.bookAudio.books.containsKey(it.key) }?.let { bk ->
                        { viewModel.playBookAudio(bk) }
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) {
                            ReaderWebScreen(
                                url = target.url,
                                title = target.title,
                                bookModeUrl = target.bookModeUrl,
                                webModeUrl = target.webModeUrl,
                                onPlayAudio = audioAction,
                                onBack = { webTarget = null }
                            )
                        }
                        if (playerState.currentTrack != null) {
                            MiniAudioPlayerBar(
                                state = playerState,
                                onExpand = { showFullPlayer = true },
                                onTogglePlay = viewModel.audioPlayer::togglePlayPause,
                                onNext = viewModel.audioPlayer::next,
                                onClose = viewModel.audioPlayer::dismiss
                            )
                        }
                    }
                    if (showFullPlayer && playerState.currentTrack != null) {
                        FullAudioPlayerSheet(
                            state = playerState,
                            onDismiss = { showFullPlayer = false },
                            onTogglePlay = viewModel.audioPlayer::togglePlayPause,
                            onPrev = viewModel.audioPlayer::previous,
                            onNext = viewModel.audioPlayer::next,
                            onSeek = viewModel.audioPlayer::seekTo,
                            onSetSpeed = viewModel.audioPlayer::setPlaybackSpeed,
                            onSetSleepTimer = viewModel.audioPlayer::setSleepTimerMinutes
                        )
                    }
                    return@GkdAmbientBackdrop
                }

                // Full-screen Video Player overlay (OLED #02 Obsidian Saffron mood)
                videoTarget?.let { target ->
                    LaunchedEffect(target.video.ytId) {
                        if (playerState.isPlaying) {
                            viewModel.audioPlayer.togglePlayPause()
                        }
                    }
                    VideoPlayerScreen(
                        video = target.video,
                        seriesTitle = target.seriesTitle,
                        queue = target.queue,
                        lang = prefs.lang,
                        bookmarkedIds = prefs.bookmarkedVideos,
                        isBookmarked = prefs.bookmarkedVideos.contains(target.video.ytId),
                        onToggleBookmark = { viewModel.toggleVideoBookmark(target.video.ytId) },
                        onToggleQueueItemBookmark = viewModel::toggleVideoBookmark,
                        onSelectVideo = { next -> videoTarget = target.copy(video = next) },
                        onBack = { videoTarget = null }
                    )
                    return@GkdAmbientBackdrop
                }

                val navItems = listOf(
                    NavItem(t.navHome, Icons.Filled.Home),
                    NavItem(t.navLibrary, Icons.AutoMirrored.Filled.LibraryBooks),
                    NavItem(t.navMedia, Icons.Filled.PlayCircle),
                    NavItem(t.navCourses, Icons.Filled.School),
                    NavItem(t.navMore, Icons.Filled.Explore)
                )

                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = {
                        if (selectedTab != 0) {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = navItems[selectedTab].label,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color.Transparent
                                )
                            )
                        }
                    },
                    bottomBar = {
                        Column {
                            if (playerState.currentTrack != null) {
                                MiniAudioPlayerBar(
                                    state = playerState,
                                    onExpand = { showFullPlayer = true },
                                    onTogglePlay = viewModel.audioPlayer::togglePlayPause,
                                    onNext = viewModel.audioPlayer::next,
                                    onClose = viewModel.audioPlayer::dismiss
                                )
                            }
                            FloatingGlassBottomNav(
                                items = navItems,
                                selectedIndex = selectedTab,
                                onSelect = { selectedTab = it }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        } else {
                            when (selectedTab) {
                                0 -> HomeScreen(
                                    uiState = uiState,
                                    prefs = prefs,
                                    dailyKural = viewModel.dailyKural(),
                                    onNextKural = viewModel::nextDailyKural,
                                    onSpeakKural = viewModel::speakTamil,
                                    onToggleKuralBookmark = viewModel::toggleKuralBookmark,
                                    onSetReadingLevel = viewModel::setReadingLevel,
                                    onOpenSearch = { showGlobalSearch = true },
                                    onOpenBook = { book ->
                                        selectedBook = book
                                        selectedTab = 1
                                    },
                                    onOpenVideo = { v, s -> videoTarget = VideoTarget(v, s) },
                                    onToggleVideoBookmark = viewModel::toggleVideoBookmark,
                                    onOpenPlaylist = { pl ->
                                        selectedPlaylist = pl
                                        selectedTab = 2
                                    },
                                    onOpenWeb = { u, title -> webTarget = WebTarget(u, title) },
                                    onJumpLibrary = { selectedTab = 1 },
                                    onJumpMedia = { selectedTab = 2 },
                                    onJumpCourses = { selectedTab = 3 },
                                    onJumpExplore = { selectedTab = 4 }
                                )

                                1 -> LibraryScreen(
                                    uiState = uiState,
                                    prefs = prefs,
                                    selectedBook = selectedBook,
                                    onSelectBook = { selectedBook = it },
                                    onToggleBookBookmark = viewModel::toggleBookBookmark,
                                    onOpenReader = { book ->
                                        viewModel.markBookOpened(book.key)
                                        webTarget = WebTarget(
                                            url = book.readerUrl(prefs.lang, view = "book"),
                                            title = book.localizedTitle(prefs.lang),
                                            audioBook = book,
                                            bookModeUrl = book.readerUrl(prefs.lang, view = "book"),
                                            webModeUrl = book.readerUrl(prefs.lang, view = "web")
                                        )
                                    },
                                    onPlayBookAudio = viewModel::playBookAudio,
                                    onOpenVideo = { v, s -> videoTarget = VideoTarget(v, s) }
                                )

                                2 -> MediaScreen(
                                    uiState = uiState,
                                    prefs = prefs,
                                    selectedPlaylist = selectedPlaylist,
                                    onSelectPlaylist = { selectedPlaylist = it },
                                    onOpenVideo = { v, s, q -> videoTarget = VideoTarget(v, s, q) },
                                    onToggleVideoBookmark = viewModel::toggleVideoBookmark,
                                    onPlayTracks = viewModel::playTracks
                                )

                                3 -> CoursesScreen(
                                    uiState = uiState,
                                    prefs = prefs,
                                    onToggleKuralBookmark = viewModel::toggleKuralBookmark,
                                    onToggleCourseBookmark = viewModel::toggleCourseBookmark,
                                    onOpenVideo = { v, s -> videoTarget = VideoTarget(v, s) },
                                    onOpenWeb = { u, title -> webTarget = WebTarget(u, title) },
                                    onOpenBook = { book ->
                                        selectedBook = book
                                        selectedTab = 1
                                    },
                                    onPlayBookAudio = viewModel::playBookAudio
                                )

                                4 -> ExploreScreen(
                                    uiState = uiState,
                                    prefs = prefs,
                                    onSetLang = viewModel::setLang,
                                    onSetTheme = viewModel::setTheme,
                                    onSetPalette = viewModel::setPalette,
                                    onSetAdaptiveMoods = viewModel::setAdaptivePageMoods,
                                    onSetSeniorMode = viewModel::setSeniorMode,
                                    onSetFontScale = viewModel::setFontScale,
                                    onSetReadingLevel = viewModel::setReadingLevel,
                                    onRefreshLive = { viewModel.refreshLive(silent = false) },
                                    onOpenBook = { book ->
                                        selectedBook = book
                                        selectedTab = 1
                                    },
                                    onOpenVideo = { v, s -> videoTarget = VideoTarget(v, s) },
                                    onOpenWeb = { u, title -> webTarget = WebTarget(u, title) }
                                )
                            }
                        }
                    }
                }

                if (showGlobalSearch) {
                    GlobalSearchSheet(
                        uiState = uiState,
                        lang = prefs.lang,
                        onDismiss = { showGlobalSearch = false },
                        onOpenBook = { book ->
                            selectedBook = book
                            selectedTab = 1
                        },
                        onOpenVideo = { v, pl -> videoTarget = VideoTarget(v, pl) },
                        onOpenChant = { ch ->
                            webTarget = WebTarget(ch.readerUrl(prefs.lang), ch.localizedTitle(prefs.lang))
                        },
                        onOpenCourse = { c ->
                            webTarget = WebTarget(c.webUrl, c.localizedTitle(prefs.lang))
                        },
                        onOpenKuralWeb = { adh ->
                            webTarget = WebTarget("https://gurukuladesam.org/thirukkural/", adh)
                        }
                    )
                }

                if (showFullPlayer && playerState.currentTrack != null) {
                    FullAudioPlayerSheet(
                        state = playerState,
                        onDismiss = { showFullPlayer = false },
                        onTogglePlay = viewModel.audioPlayer::togglePlayPause,
                        onPrev = viewModel.audioPlayer::previous,
                        onNext = viewModel.audioPlayer::next,
                        onSeek = viewModel.audioPlayer::seekTo,
                        onSetSpeed = viewModel.audioPlayer::setPlaybackSpeed,
                        onSetSleepTimer = viewModel.audioPlayer::setSleepTimerMinutes
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassBottomNav(
    items: List<NavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val pal = LocalGkdPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Surface(
            color = pal.navBg,
            shape = RoundedCornerShape(30.dp),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .border(1.dp, pal.cardBorder, RoundedCornerShape(30.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEachIndexed { idx, item ->
                    val active = idx == selectedIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp, vertical = 7.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .then(
                                if (active) Modifier.background(pal.accentBrush)
                                else Modifier
                            )
                            .clickable { onSelect(idx) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (active) Color.White else pal.muted,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) Color.White else pal.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
