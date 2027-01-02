package org.gurukuladesam.app.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.gurukuladesam.app.R
import org.gurukuladesam.app.data.model.AppLang
import org.gurukuladesam.app.data.model.BookItem
import org.gurukuladesam.app.data.model.KuralVerse
import org.gurukuladesam.app.data.model.MediaPlaylist
import org.gurukuladesam.app.data.model.MediaVideoItem
import org.gurukuladesam.app.data.prefs.ReadingLevel
import org.gurukuladesam.app.data.prefs.UserPrefs
import org.gurukuladesam.app.ui.MainUiState
import org.gurukuladesam.app.ui.components.BookCoverCard
import org.gurukuladesam.app.ui.components.SectionHeader
import org.gurukuladesam.app.ui.components.VideoRowCard
import org.gurukuladesam.app.ui.strings.uiText
import org.gurukuladesam.app.ui.theme.DeepCrimson
import org.gurukuladesam.app.ui.theme.SacredCrimson
import org.gurukuladesam.app.ui.theme.SoftGold
import org.gurukuladesam.app.util.KuralShareCard

@Composable
fun HomeScreen(
    uiState: MainUiState,
    prefs: UserPrefs,
    dailyKural: Pair<String, KuralVerse>?,
    onNextKural: () -> Unit,
    onSpeakKural: (String) -> Unit,
    onToggleKuralBookmark: (Int) -> Unit,
    onSetReadingLevel: (ReadingLevel) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBook: (BookItem) -> Unit,
    onOpenVideo: (MediaVideoItem, String) -> Unit,
    onToggleVideoBookmark: (String) -> Unit,
    onOpenPlaylist: (MediaPlaylist) -> Unit,
    onOpenWeb: (String, String) -> Unit,
    onJumpLibrary: () -> Unit,
    onJumpMedia: () -> Unit,
    onJumpCourses: () -> Unit,
    onJumpExplore: () -> Unit
) {
    val t = uiText(prefs.lang)
    val context = LocalContext.current
    val books = uiState.bundle.books
    val playlists = remember(uiState.bundle.mediaVault.playlists) {
        uiState.bundle.mediaVault.playlists
            .filter { it.channel == "gkd" && it.items.isNotEmpty() }
            .take(12)
    }
    val featuredBooks = remember(books, prefs.readingLevel) {
        val list = when (prefs.readingLevel) {
            ReadingLevel.KID -> books.filter { it.tierLabel in setOf("Pre-School", "School") }
            ReadingLevel.FAMILY -> books.filter { it.tierLabel in setOf("Pre-School", "School", "Sacred Lives") }
            ReadingLevel.SCHOLAR -> books.filter { it.tierLabel in setOf("UG", "PG", "PhD", "Upanishads", "Research") }
            ReadingLevel.ALL -> books.filter { it.tierLabel in setOf("Pre-School", "School", "Sacred Lives") }
        }
        list.take(16).ifEmpty { books.take(16) }
    }
    val latestVideos = remember(uiState.bundle.mediaVault.playlists) {
        uiState.bundle.mediaVault.playlists
            .filter { it.channel == "gkd" }
            .flatMap { pl -> pl.items.take(2).map { it to pl.title } }
            .distinctBy { it.first.ytId }
            .take(8)
    }
    val continueBook = remember(prefs.lastReadBookKey, books) {
        books.firstOrNull { it.key == prefs.lastReadBookKey }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 110.dp)
    ) {
        // Sacred Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SacredCrimson, DeepCrimson, Color(0xFF28121B))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.gkd_logo),
                            contentDescription = "Guru Kula Desam",
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t.brandTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFFDF3D7)
                            )
                            Text(
                                text = t.brandSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftGold
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HeroStat("${books.size}", if (prefs.lang == AppLang.TA) "நூல்கள்" else "Books")
                        HeroStat("${uiState.bundle.chanting.readySteps.coerceAtLeast(1008)}", if (prefs.lang == AppLang.TA) "பாராயணம்" else "Chants")
                        HeroStat("${uiState.bundle.mediaVault.stats.uniqueVideos.coerceAtLeast(1597)}", if (prefs.lang == AppLang.TA) "காணொளி" else "Videos")
                        HeroStat("${uiState.bundle.counseling.courses.size.coerceAtLeast(108)}", if (prefs.lang == AppLang.TA) "பயிற்சி" else "Courses")
                    }
                }
            }
        }

        // Unified Search + Voice Search Bar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable(onClick = onOpenSearch)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (prefs.lang == AppLang.TA) "எல்லாவற்றிலும் தேடுக அல்லது பேசுக..." else "Search or speak: Ganesha, Kural, Yoga...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Filled.Mic, contentDescription = "Voice search", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Reading Level Filter (Kids / Family / Scholar / All)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ReadingLevel.entries) { lvl ->
                    FilterChip(
                        selected = prefs.readingLevel == lvl,
                        onClick = { onSetReadingLevel(lvl) },
                        label = { Text(lvl.label(prefs.lang)) }
                    )
                }
            }
        }

        // Daily Thirukkural Wisdom Card (with Read-Aloud TTS + WhatsApp Share Card)
        if (dailyKural != null) {
            item {
                val (adhikaram, kural) = dailyKural
                val isSaved = prefs.bookmarkedKurals.contains(kural.num.toString())
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "✦ ${t.dailyWisdom} • #${kural.num}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                IconButton(
                                    onClick = { onSpeakKural("${kural.line1}. ${kural.line2}") },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Read aloud",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleKuralBookmark(kural.num) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Save kural",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        KuralShareCard.shareAsImage(
                                            context = context,
                                            kuralNum = kural.num,
                                            adhikaram = adhikaram,
                                            line1 = kural.line1,
                                            line2 = kural.line2
                                        )
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Share,
                                        contentDescription = "Share image card",
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onNextKural,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = t.nextKural,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${kural.line1}\n${kural.line2}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "$adhikaram  •  Tap speaker to listen or share card",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }

        // Senior / Easy View Big-Card Mode
        if (prefs.seniorMode) {
            item {
                SectionHeader(
                    title = if (prefs.lang == AppLang.TA) "எளிய அணுகல் (பெரிய பட்டன்கள்)" else "Easy View (Big Buttons)"
                )
            }
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SeniorBigActionCard(
                        icon = Icons.Filled.SelfImprovement,
                        title = if (prefs.lang == AppLang.TA) "1,008 புனித பாராயணம்" else "Morning Chants (1,008)",
                        subtitle = if (prefs.lang == AppLang.TA) "எளிய துதிகள் & மந்திரங்கள்" else "Simple daily prayers & slokas",
                        onClick = { onOpenWeb("https://gurukuladesam.org/chanting/", "1,008 Sacred Chanting") }
                    )
                    SeniorBigActionCard(
                        icon = Icons.Filled.Headphones,
                        title = if (prefs.lang == AppLang.TA) "பக்தி இசை & ஒலிநூல்கள்" else "Listen to Bhajans & Audio",
                        subtitle = if (prefs.lang == AppLang.TA) "பின்னணியில் தொடர்ந்து கேளுங்கள்" else "Plays with screen off & sleep timer",
                        onClick = onJumpMedia
                    )
                    SeniorBigActionCard(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        title = if (prefs.lang == AppLang.TA) "நூல்களைப் படிக்க" else "Read Sacred Stories & Books",
                        subtitle = "${books.size} books • Big text zoom inside",
                        onClick = onJumpLibrary
                    )
                    SeniorBigActionCard(
                        icon = Icons.Filled.School,
                        title = if (prefs.lang == AppLang.TA) "திருக்குறள் & 108 பயிற்சி" else "Thirukkural & Life Courses",
                        subtitle = "133 chapters • 108 gentle guides",
                        onClick = onJumpCourses
                    )
                    SeniorBigActionCard(
                        icon = Icons.Filled.Call,
                        title = if (prefs.lang == AppLang.TA) "அவசர உதவி எண்கள் & அமைப்புகள்" else "Settings & 24x7 Helplines",
                        subtitle = "Tele-MANAS 14416 • Text Size • Language",
                        onClick = onJumpExplore
                    )
                }
            }
            return@LazyColumn
        }

        // Continue Reading Banner
        if (continueBook != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clickable { onOpenBook(continueBook) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (prefs.lang == AppLang.TA) "தொடர்ந்து படிக்க" else "Continue Reading",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = continueBook.localizedTitle(prefs.lang),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    }
                }
            }
        }

        // Quick Portals
        item {
            SectionHeader(title = t.quickPortals)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    QuickPortalChip(Icons.Filled.SelfImprovement, if (prefs.lang == AppLang.TA) "1008 பாராயணம்" else "1,008 Chants") {
                        onOpenWeb("https://gurukuladesam.org/chanting/", "1,008 Sacred Chanting")
                    }
                }
                item {
                    QuickPortalChip(Icons.Filled.AutoStories, if (prefs.lang == AppLang.TA) "108 மகான்கள்" else "Sacred Lives") {
                        onOpenWeb("https://gurukuladesam.org/sacred-lives/", "108 Sacred Lives")
                    }
                }
                item {
                    QuickPortalChip(Icons.Filled.School, if (prefs.lang == AppLang.TA) "பள்ளிப் பாடங்கள்" else "School Boards") {
                        onOpenWeb("https://gurukuladesam.org/boards/", "Indian School Boards")
                    }
                }
                item {
                    QuickPortalChip(Icons.Filled.Favorite, if (prefs.lang == AppLang.TA) "வாழ்வியல் 108" else "Healing 108") {
                        onJumpCourses()
                    }
                }
                item {
                    QuickPortalChip(Icons.AutoMirrored.Filled.MenuBook, if (prefs.lang == AppLang.TA) "சேர்க்கை" else "Free Enroll") {
                        onOpenWeb("https://gurukuladesam.org/enroll/", "Free Enrollment")
                    }
                }
                item {
                    QuickPortalChip(Icons.Filled.CalendarMonth, if (prefs.lang == AppLang.TA) "சத்சங்கம்" else "Gatherings") {
                        onOpenWeb("https://gurukuladesam.org/contact/", "Weekly Gatherings")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Featured Books Carousel
        item {
            SectionHeader(
                title = "${t.featuredBooks} (${prefs.readingLevel.label(prefs.lang)})",
                actionLabel = t.all,
                onAction = onJumpLibrary
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredBooks, key = { it.key }) { book ->
                    BookCoverCard(
                        book = book,
                        lang = prefs.lang,
                        hasAudio = uiState.bundle.bookAudio.books.containsKey(book.key),
                        hasVideo = uiState.bundle.bookVideos.books.containsKey(book.key),
                        isBookmarked = prefs.bookmarkedBooks.contains(book.key),
                        onClick = { onOpenBook(book) },
                        modifier = Modifier.width(138.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // @guru-kula-desam Devotional Playlists
        if (playlists.isNotEmpty()) {
            item {
                SectionHeader(title = t.devotionalPlaylists, actionLabel = t.all, onAction = onJumpMedia)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(playlists, key = { it.id }) { pl ->
                        Card(
                            modifier = Modifier
                                .width(205.dp)
                                .clickable { onOpenPlaylist(pl) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .background(Color(0xFF231319))
                                ) {
                                    AsyncImage(
                                        model = pl.poster,
                                        contentDescription = pl.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Surface(
                                        color = Color(0xCC000000),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                    ) {
                                        Text(
                                            text = "${pl.count} eps",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = pl.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (prefs.lang == AppLang.TA) pl.catTa else pl.catEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        // Featured @guru-kula-desam Videos
        if (latestVideos.isNotEmpty()) {
            item {
                SectionHeader(
                    title = if (prefs.lang == AppLang.TA) "பக்தி & திருக்குறள் காணொளிகள்" else "Sacred Videos & Hymns",
                    actionLabel = t.all,
                    onAction = onJumpMedia
                )
            }
            items(latestVideos, key = { it.first.ytId }) { (video, playlistTitle) ->
                VideoRowCard(
                    video = video,
                    subtitle = playlistTitle,
                    isBookmarked = prefs.bookmarkedVideos.contains(video.ytId),
                    onToggleBookmark = { onToggleVideoBookmark(video.ytId) },
                    onClick = { onOpenVideo(video, playlistTitle) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun SeniorBigActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun HeroStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = SoftGold,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFF3E9DC)
        )
    }
}

@Composable
private fun QuickPortalChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
