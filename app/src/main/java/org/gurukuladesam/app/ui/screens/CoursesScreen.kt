package org.gurukuladesam.app.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.gurukuladesam.app.data.model.AppLang
import org.gurukuladesam.app.data.model.BookItem
import org.gurukuladesam.app.data.model.MediaVideoItem
import org.gurukuladesam.app.data.prefs.UserPrefs
import org.gurukuladesam.app.ui.MainUiState
import org.gurukuladesam.app.ui.strings.uiText
import org.gurukuladesam.app.ui.theme.AntiqueGold

@Composable
fun CoursesScreen(
    uiState: MainUiState,
    prefs: UserPrefs,
    onToggleKuralBookmark: (Int) -> Unit,
    onToggleCourseBookmark: (String) -> Unit,
    onOpenVideo: (MediaVideoItem, String) -> Unit,
    onOpenWeb: (String, String) -> Unit,
    onOpenBook: (BookItem) -> Unit,
    onPlayBookAudio: (BookItem, String?) -> Unit
) {
    val t = uiText(prefs.lang)
    val context = LocalContext.current
    var tabIdx by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var expandedCh by remember { mutableStateOf<Int?>(1) }
    var selectedMatham by remember { mutableStateOf("all") }

    val kuralSongByChapter = remember(uiState.bundle.mediaVault.playlists) {
        val chRegex = Regex("""அதிகாரம்\s*(\d+)""")
        buildMap {
            uiState.bundle.mediaVault.playlists
                .filter { it.category == "thirukkural" || it.title.contains("திருக்குறள்") }
                .flatMap { it.items }
                .forEach { video ->
                    val chNum = chRegex.find(video.title)?.groupValues?.getOrNull(1)?.toIntOrNull()
                    if (chNum != null && !containsKey(chNum)) {
                        put(chNum, video)
                    }
                }
        }
    }

    val kuralChapters = remember(uiState.bundle.thirukkural.chapters, query) {
        val q = query.trim().lowercase()
        uiState.bundle.thirukkural.chapters.filter { ch ->
            q.isEmpty() ||
                ch.adhikaramTa.lowercase().contains(q) ||
                ch.paalTa.lowercase().contains(q) ||
                ch.iyalTa.lowercase().contains(q) ||
                ch.ch.toString() == q ||
                ch.kurals.any { it.line1.lowercase().contains(q) || it.line2.lowercase().contains(q) }
        }
    }

    val courses = remember(uiState.bundle.counseling.courses, query) {
        val q = query.trim().lowercase()
        uiState.bundle.counseling.courses.filter { c ->
            q.isEmpty() ||
                c.titleEn.lowercase().contains(q) ||
                c.titleTa.lowercase().contains(q) ||
                c.titleHi.lowercase().contains(q) ||
                c.titleTe.lowercase().contains(q) ||
                c.category.lowercase().contains(q) ||
                c.categoryTa.lowercase().contains(q)
        }
    }

    val audiobookList = remember(uiState.bundle.books, uiState.bundle.bookAudio.books, query) {
        val q = query.trim().lowercase()
        uiState.bundle.books
            .filter { uiState.bundle.bookAudio.books.containsKey(it.key) }
            .filter { b ->
                q.isEmpty() || b.titleEn.lowercase().contains(q) || b.titleTa.lowercase().contains(q)
            }
    }

    val filteredChants = remember(uiState.bundle.chanting.steps, selectedMatham, query) {
        val q = query.trim().lowercase()
        uiState.bundle.chanting.steps.filter { s ->
            val mOk = selectedMatham == "all" || s.matham.equals(selectedMatham, ignoreCase = true)
            val qOk = q.isEmpty() ||
                s.titleEn.lowercase().contains(q) ||
                s.titleTa.lowercase().contains(q) ||
                s.mathamEn.lowercase().contains(q) ||
                s.step.toString() == q
            mOk && qOk
        }.take(250)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = tabIdx, edgePadding = 8.dp) {
            listOf(t.thirukkural, t.chanting, t.healing, t.academy, t.audiobooks).forEachIndexed { idx, label ->
                Tab(
                    selected = tabIdx == idx,
                    onClick = { tabIdx = idx },
                    text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }

        if (tabIdx != 3) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(t.searchCourses) },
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
        }

        when (tabIdx) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(kuralChapters, key = { it.ch }) { ch ->
                    val isExpanded = expandedCh == ch.ch
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedCh = if (isExpanded) null else ch.ch }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${ch.ch}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ch.adhikaramTa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${ch.paalTa} • ${ch.iyalTa} • #${ch.kuralStart}-${ch.kuralEnd}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                val matchedSong = kuralSongByChapter[ch.ch]
                                if (matchedSong != null) {
                                    IconButton(onClick = {
                                        onOpenVideo(matchedSong, ch.paalTa)
                                    }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Listen song", tint = MaterialTheme.colorScheme.primary)
                                    }
                                } else {
                                    ch.matchedYoutubeId?.let { ytId ->
                                        IconButton(onClick = {
                                            onOpenVideo(MediaVideoItem(ytId = ytId, title = "திருக்குறள் ${ch.ch}: ${ch.adhikaramTa}"), ch.paalTa)
                                        }) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = "Listen song", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null
                                )
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
                                    ch.kurals.forEach { k ->
                                        val isSaved = prefs.bookmarkedKurals.contains(k.num.toString())
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                                        Row(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "#${k.num}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text("${k.line1}\n${k.line2}", style = MaterialTheme.typography.bodyMedium)
                                            }
                                            IconButton(
                                                onClick = { onToggleKuralBookmark(k.num) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                    contentDescription = "Save",
                                                    tint = if (isSaved) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    context.startActivity(
                                                        Intent.createChooser(
                                                            Intent(Intent.ACTION_SEND).apply {
                                                                type = "text/plain"
                                                                putExtra(Intent.EXTRA_TEXT, "Thirukkural #${k.num} (${ch.adhikaramTa})\n${k.line1}\n${k.line2}\n— Guru Kula Desam")
                                                            },
                                                            "Share Kural"
                                                        )
                                                    )
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Filled.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedButton(
                                        onClick = { onOpenWeb("https://gurukuladesam.org/thirukkural/", ch.adhikaramTa) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (prefs.lang == AppLang.TA) "முழு விளக்கவுரை திறக்க" else "Open Full Commentary")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> Column(modifier = Modifier.fillMaxSize()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedMatham == "all",
                            onClick = { selectedMatham = "all" },
                            label = { Text("${t.all} (${uiState.bundle.chanting.steps.size})") }
                        )
                    }
                    items(uiState.bundle.chanting.mathams, key = { it.id }) { m ->
                        FilterChip(
                            selected = selectedMatham == m.id,
                            onClick = { selectedMatham = m.id },
                            label = { Text(m.localizedName(prefs.lang)) }
                        )
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onOpenWeb("https://gurukuladesam.org/chanting/", "1,008 Sacred Chanting")
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (prefs.lang == AppLang.TA) uiState.bundle.chanting.titleTa else uiState.bundle.chanting.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${uiState.bundle.chanting.readySteps}/${uiState.bundle.chanting.totalSteps} Ready • ${uiState.bundle.chanting.totalVolumes} Volumes • Tap to open full portal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                    items(filteredChants, key = { it.step }) { ch ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onOpenWeb(ch.readerUrl(prefs.lang), ch.localizedTitle(prefs.lang))
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${ch.step}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ch.localizedTitle(prefs.lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Vol ${ch.vol} • ${ch.localizedMatham(prefs.lang)} • ${ch.ageTier}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = "Open scroll",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            2 -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(courses, key = { it.id }) { c ->
                    val isSaved = prefs.bookmarkedCourses.contains(c.id)
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "#${c.num} • ${c.localizedCategory(prefs.lang)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(c.localizedTitle(prefs.lang), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { onToggleCourseBookmark(c.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Save course",
                                        tint = if (isSaved) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (c.duration.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(c.duration, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            val wish = if (prefs.lang == AppLang.TA) c.wishTa.ifBlank { c.wishEn } else c.wishEn
                            if (wish.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(wish, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { onOpenWeb(c.webUrl, c.localizedTitle(prefs.lang)) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (prefs.lang == AppLang.TA) "பயிற்சியைத் தொடங்கு" else "Open Guided Journey")
                            }
                        }
                    }
                }
            }

            3 -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                if (prefs.lang == AppLang.TA) uiState.bundle.academy.nameTa else uiState.bundle.academy.nameEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (prefs.lang == AppLang.TA) uiState.bundle.academy.policyTa else uiState.bundle.academy.policyEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
                items(uiState.bundle.academy.levels, key = { it.level }) { lvl ->
                    val swatch = runCatching { Color(android.graphics.Color.parseColor(lvl.colorHex)) }.getOrDefault(MaterialTheme.colorScheme.primary)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenWeb("https://gurukuladesam.org/levels/", lvl.rankEn) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(swatch, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("L${lvl.level}", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (prefs.lang == AppLang.TA) lvl.rankTa else lvl.rankEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${if (prefs.lang == AppLang.TA) lvl.durationTa else lvl.durationEn} • ${if (prefs.lang == AppLang.TA) lvl.ageBandTa else lvl.ageBand}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    if (prefs.lang == AppLang.TA) lvl.meaningTa else lvl.meaningEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            4 -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(audiobookList, key = { it.key }) { book ->
                    val series = uiState.bundle.bookAudio.books[book.key]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBook(book) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Headphones, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(book.localizedTitle(prefs.lang), style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                if (series != null) {
                                    Text(
                                        "${series.lessons.size} lessons • ${series.totalDurationMin.toInt()} min",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = { onPlayBookAudio(book, null) }) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Play audiobook", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
