package org.gurukuladesam.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.gurukuladesam.app.data.model.BookItem
import org.gurukuladesam.app.data.model.MediaVideoItem
import org.gurukuladesam.app.data.prefs.UserPrefs
import org.gurukuladesam.app.ui.MainUiState
import org.gurukuladesam.app.ui.components.BookCoverCard
import org.gurukuladesam.app.ui.strings.uiText
import org.gurukuladesam.app.ui.theme.AntiqueGold

@Composable
fun LibraryScreen(
    uiState: MainUiState,
    prefs: UserPrefs,
    selectedBook: BookItem?,
    onSelectBook: (BookItem?) -> Unit,
    onToggleBookBookmark: (String) -> Unit,
    onOpenReader: (BookItem) -> Unit,
    onPlayBookAudio: (BookItem, String?) -> Unit,
    onOpenVideo: (MediaVideoItem, String) -> Unit
) {
    val t = uiText(prefs.lang)
    var query by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf("All") }

    val tiers = listOf("All", "Saved", "Pre-School", "School", "UG", "PG", "PhD", "Sacred Lives", "Upanishads", "Research")
    val filtered = remember(uiState.bundle.books, query, selectedTier, prefs.bookmarkedBooks, prefs.readingLevel) {
        val q = query.trim().lowercase()
        uiState.bundle.books.filter { book ->
            val tierOk = when (selectedTier) {
                "All" -> when (prefs.readingLevel) {
                    org.gurukuladesam.app.data.prefs.ReadingLevel.KID -> book.tierLabel in setOf("Pre-School", "School")
                    org.gurukuladesam.app.data.prefs.ReadingLevel.FAMILY -> book.tierLabel in setOf("Pre-School", "School", "Sacred Lives")
                    org.gurukuladesam.app.data.prefs.ReadingLevel.SCHOLAR -> book.tierLabel in setOf("UG", "PG", "PhD", "Upanishads", "Research")
                    org.gurukuladesam.app.data.prefs.ReadingLevel.ALL -> true
                }
                "Saved" -> prefs.bookmarkedBooks.contains(book.key)
                else -> book.tierLabel.equals(selectedTier, ignoreCase = true)
            }
            val queryOk = q.isEmpty() ||
                book.titleEn.lowercase().contains(q) ||
                book.titleTa.lowercase().contains(q) ||
                book.titleHi.lowercase().contains(q) ||
                book.titleTe.lowercase().contains(q) ||
                book.descEn.lowercase().contains(q) ||
                book.series.lowercase().contains(q)
            tierOk && queryOk
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(t.searchBooks) },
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

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tiers) { tier ->
                FilterChip(
                    selected = selectedTier == tier,
                    onClick = { selectedTier = tier },
                    label = { Text(if (tier == "All") t.all else if (tier == "Saved") t.saved else tier) }
                )
            }
        }

        Text(
            text = "${filtered.size} books",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.key }) { book ->
                BookCoverCard(
                    book = book,
                    lang = prefs.lang,
                    hasAudio = uiState.bundle.bookAudio.books.containsKey(book.key),
                    hasVideo = uiState.bundle.bookVideos.books.containsKey(book.key),
                    isBookmarked = prefs.bookmarkedBooks.contains(book.key),
                    onClick = { onSelectBook(book) }
                )
            }
        }
    }

    if (selectedBook != null) {
        BookDetailSheet(
            book = selectedBook,
            uiState = uiState,
            prefs = prefs,
            onDismiss = { onSelectBook(null) },
            onToggleBookmark = { onToggleBookBookmark(selectedBook.key) },
            onOpenReader = {
                onSelectBook(null)
                onOpenReader(selectedBook)
            },
            onPlayAudioLesson = { lessonId ->
                onPlayBookAudio(selectedBook, lessonId)
            },
            onOpenVideoLesson = { ytId, title ->
                onSelectBook(null)
                onOpenVideo(MediaVideoItem(ytId = ytId, title = title), selectedBook.localizedTitle(prefs.lang))
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailSheet(
    book: BookItem,
    uiState: MainUiState,
    prefs: UserPrefs,
    onDismiss: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenReader: () -> Unit,
    onPlayAudioLesson: (String?) -> Unit,
    onOpenVideoLesson: (String, String) -> Unit
) {
    val t = uiText(prefs.lang)
    val context = LocalContext.current
    val isSaved = prefs.bookmarkedBooks.contains(book.key)
    val audioSeries = uiState.bundle.bookAudio.books[book.key]
    val videoSeries = uiState.bundle.bookVideos.books[book.key]

    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${book.tierLabel} • ${book.chapters} ch",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = book.localizedTitle(prefs.lang),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        if (book.descEn.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = book.descEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = onToggleBookmark) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Save book",
                                tint = if (isSaved) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            context.startActivity(
                                Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${book.localizedTitle(prefs.lang)}\n${book.readerUrl(prefs.lang)}")
                                    },
                                    "Share Book"
                                )
                            )
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = "Share")
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onOpenReader, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(t.openReader)
                    }
                    if (audioSeries != null && audioSeries.lessons.isNotEmpty()) {
                        OutlinedButton(onClick = { onPlayAudioLesson(null) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Headphones, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(t.playAudio)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            if (audioSeries != null && audioSeries.lessons.isNotEmpty()) {
                item {
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "${t.audiobooks} (${audioSeries.lessons.size} lessons • ${audioSeries.totalDurationMin.toInt()} min)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                }
                items(audioSeries.lessons.entries.toList().take(25)) { (_, lesson) ->
                    val meta = lesson.preferredMeta
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayAudioLesson(lesson.id) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = lesson.localizedTitle(prefs.lang),
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (meta != null) {
                            Text(
                                text = meta.durationLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (videoSeries != null && videoSeries.lessons.isNotEmpty()) {
                item {
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "${t.watchVideo} (${videoSeries.lessons.size} lessons)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                }
                items(videoSeries.lessons.entries.toList().take(15)) { (_, lesson) ->
                    if (lesson.youtubeId.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenVideoLesson(lesson.youtubeId, lesson.titleEn.ifBlank { lesson.titleTa }) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PlayCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (prefs.lang == org.gurukuladesam.app.data.model.AppLang.TA) lesson.titleTa.ifBlank { lesson.titleEn } else lesson.titleEn.ifBlank { lesson.titleTa },
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = lesson.durationLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(28.dp)) }
        }
    }
}
