package org.gurukuladesam.app.ui.components

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.gurukuladesam.app.data.model.AppLang
import org.gurukuladesam.app.data.model.BookItem
import org.gurukuladesam.app.data.model.ChantingStep
import org.gurukuladesam.app.data.model.CounselingCourse
import org.gurukuladesam.app.data.model.MediaVideoItem
import org.gurukuladesam.app.ui.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchSheet(
    uiState: MainUiState,
    lang: AppLang,
    initialQuery: String = "",
    onDismiss: () -> Unit,
    onOpenBook: (BookItem) -> Unit,
    onOpenVideo: (MediaVideoItem, String) -> Unit,
    onOpenChant: (ChantingStep) -> Unit,
    onOpenCourse: (CounselingCourse) -> Unit,
    onOpenKuralWeb: (String) -> Unit
) {
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) query = spoken
        }
    }

    val q = query.trim().lowercase()
    val books = remember(uiState.bundle.books, q) {
        if (q.length < 2) emptyList()
        else uiState.bundle.books.filter {
            it.titleEn.lowercase().contains(q) || it.titleTa.lowercase().contains(q) ||
                it.titleHi.lowercase().contains(q) || it.titleTe.lowercase().contains(q) ||
                it.descEn.lowercase().contains(q)
        }.take(8)
    }
    val chants = remember(uiState.bundle.chanting.steps, q) {
        if (q.length < 2) emptyList()
        else uiState.bundle.chanting.steps.filter {
            it.titleEn.lowercase().contains(q) || it.titleTa.lowercase().contains(q) ||
                it.mathamEn.lowercase().contains(q) || it.step.toString() == q
        }.take(8)
    }
    val kurals = remember(uiState.bundle.thirukkural.chapters, q) {
        if (q.length < 2) emptyList()
        else uiState.bundle.thirukkural.chapters.filter {
            it.adhikaramTa.lowercase().contains(q) || it.paalTa.lowercase().contains(q) ||
                it.ch.toString() == q
        }.take(5)
    }
    val videos = remember(uiState.bundle.mediaVault.playlists, q) {
        if (q.length < 2) emptyList()
        else uiState.bundle.mediaVault.playlists
            .flatMap { pl -> pl.items.map { it to pl.title } }
            .distinctBy { it.first.ytId }
            .filter { (v, pl) -> v.title.lowercase().contains(q) || pl.lowercase().contains(q) }
            .take(8)
    }
    val courses = remember(uiState.bundle.counseling.courses, q) {
        if (q.length < 2) emptyList()
        else uiState.bundle.counseling.courses.filter {
            it.titleEn.lowercase().contains(q) || it.titleTa.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }.take(6)
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (lang == AppLang.TA) "எல்லாவற்றிலும் தேடுக" else "Search Everything",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        if (lang == AppLang.TA) "நூல், பாராயணம், குறள், காணொளி..."
                        else "Books, chants, Thirukkural, videos..."
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    Row {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear")
                            }
                        }
                        IconButton(onClick = {
                            runCatching {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (lang == AppLang.TA) "ta-IN" else "en-IN")
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search Guru Kula Desam")
                                }
                                voiceLauncher.launch(intent)
                            }
                        }) {
                            Icon(Icons.Filled.Mic, contentDescription = "Voice search", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (q.length < 2) {
                    item {
                        Text(
                            text = if (lang == AppLang.TA)
                                "எ.கா: திருக்குறள், விநாயகர், முருகன், அன்பியல், யோகா"
                            else
                                "Try typing or speaking: Ganesha, Thirukkural, Rama, Yoga, Focus, Bedtime",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                        )
                    }
                } else if (books.isEmpty() && chants.isEmpty() && kurals.isEmpty() && videos.isEmpty() && courses.isEmpty()) {
                    item {
                        Text(
                            text = "No matches for \"$query\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 4.dp)
                        )
                    }
                }

                if (books.isNotEmpty()) {
                    item { SearchGroupLabel("Books (${books.size})") }
                    items(books, key = { "b_${it.key}" }) { b ->
                        SearchResultRow(Icons.AutoMirrored.Filled.MenuBook, b.localizedTitle(lang), "${b.tierLabel} • ${b.chapters} ch") {
                            onDismiss(); onOpenBook(b)
                        }
                    }
                }
                if (chants.isNotEmpty()) {
                    item { SearchGroupLabel("1,008 Sacred Chants (${chants.size})") }
                    items(chants, key = { "c_${it.step}" }) { c ->
                        SearchResultRow(Icons.Filled.SelfImprovement, c.localizedTitle(lang), "Step ${c.step} • ${c.localizedMatham(lang)}") {
                            onDismiss(); onOpenChant(c)
                        }
                    }
                }
                if (kurals.isNotEmpty()) {
                    item { SearchGroupLabel("Thirukkural Chapters (${kurals.size})") }
                    items(kurals, key = { "k_${it.ch}" }) { k ->
                        SearchResultRow(Icons.AutoMirrored.Filled.MenuBook, "#${k.ch} ${k.adhikaramTa}", "${k.paalTa} • ${k.kuralStart}-${k.kuralEnd}") {
                            onDismiss(); onOpenKuralWeb(k.adhikaramTa)
                        }
                    }
                }
                if (videos.isNotEmpty()) {
                    item { SearchGroupLabel("Videos (${videos.size})") }
                    items(videos, key = { "v_${it.first.ytId}" }) { (v, pl) ->
                        SearchResultRow(Icons.Filled.PlayArrow, v.title, pl) {
                            onDismiss(); onOpenVideo(v, pl)
                        }
                    }
                }
                if (courses.isNotEmpty()) {
                    item { SearchGroupLabel("Counseling Courses (${courses.size})") }
                    items(courses, key = { "cr_${it.id}" }) { c ->
                        SearchResultRow(Icons.Filled.School, c.localizedTitle(lang), c.localizedCategory(lang)) {
                            onDismiss(); onOpenCourse(c)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchGroupLabel(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 4.dp)
    )
}

@Composable
private fun SearchResultRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
