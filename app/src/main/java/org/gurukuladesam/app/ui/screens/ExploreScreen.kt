package org.gurukuladesam.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.gurukuladesam.app.BuildConfig
import org.gurukuladesam.app.data.model.AppLang
import org.gurukuladesam.app.data.model.BookItem
import org.gurukuladesam.app.data.model.MediaVideoItem
import org.gurukuladesam.app.data.model.ThemePref
import org.gurukuladesam.app.data.prefs.ReadingLevel
import org.gurukuladesam.app.data.prefs.UserPrefs
import org.gurukuladesam.app.ui.MainUiState
import org.gurukuladesam.app.ui.strings.uiText
import org.gurukuladesam.app.ui.theme.GkdPaletteId
import org.gurukuladesam.app.ui.theme.paletteFor

@Composable
fun ExploreScreen(
    uiState: MainUiState,
    prefs: UserPrefs,
    onSetLang: (AppLang) -> Unit,
    onSetTheme: (ThemePref) -> Unit,
    onSetPalette: (String) -> Unit,
    onSetAdaptiveMoods: (Boolean) -> Unit,
    onSetSeniorMode: (Boolean) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetReadingLevel: (ReadingLevel) -> Unit,
    onRefreshLive: () -> Unit,
    onOpenBook: (BookItem) -> Unit,
    onOpenVideo: (MediaVideoItem, String) -> Unit,
    onOpenWeb: (String, String) -> Unit
) {
    val t = uiText(prefs.lang)
    val context = LocalContext.current
    var showSavedSheet by remember { mutableStateOf(false) }

    val totalSaved = prefs.bookmarkedBooks.size + prefs.bookmarkedVideos.size +
        prefs.bookmarkedKurals.size + prefs.bookmarkedCourses.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Language Selector
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(t.language, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLang.entries.forEach { lang ->
                            FilterChip(
                                selected = prefs.lang == lang,
                                onClick = { onSetLang(lang) },
                                label = { Text(lang.shortLabel) }
                            )
                        }
                    }
                }
            }
        }

        // Senior Mode & Global Font Size
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (prefs.lang == AppLang.TA) "எளிய காட்சி (முதியோர் முறை)" else "Senior / Easy View Mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (prefs.lang == AppLang.TA) "பெரிய பட்டன்கள் & அமைதியான முகப்பு" else "Big calm buttons & easier reading",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = prefs.seniorMode, onCheckedChange = onSetSeniorMode)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (prefs.lang == AppLang.TA) "எழுத்து அளவு" else "App Text Size",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1.0f to "A  100%", 1.15f to "A+ 115%", 1.30f to "A++ 130%").forEach { (sc, lbl) ->
                            FilterChip(
                                selected = kotlin.math.abs(prefs.fontScale - sc) < 0.03f,
                                onClick = { onSetFontScale(sc) },
                                label = { Text(lbl) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (prefs.lang == AppLang.TA) "வாசிப்பு நிலை" else "Reading Level",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReadingLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = prefs.readingLevel == lvl,
                                onClick = { onSetReadingLevel(lvl) },
                                label = { Text(lvl.label(prefs.lang)) }
                            )
                        }
                    }
                }
            }
        }

        // Futuristic Theme Gallery (#01 default + #04, #06, #07, #10, #11 + Adaptive Page Moods)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (prefs.lang == AppLang.TA) "வண்ணத் தீம் (#01–#11)" else "App Theme & Page Moods",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    val presets = GkdPaletteId.selectablePresets
                    for (row in presets.chunked(2)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { preset ->
                                val pal = paletteFor(preset)
                                val selected = prefs.paletteKey == preset.key
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = pal.bgTop,
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) pal.accent1 else pal.cardBorder,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSetPalette(preset.key) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(pal.accentBrush)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = preset.displayName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = pal.ink,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = preset.shortTag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = pal.muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Adaptive Page Moods",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Matches Library (#04), Media (#03), Video (#02), Courses (#06) & Explore (#10)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = prefs.adaptivePageMoods, onCheckedChange = onSetAdaptiveMoods)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ThemePref.LIGHT to "Light",
                            ThemePref.DARK to "Dark",
                            ThemePref.SYSTEM to "Auto"
                        ).forEach { (pref, label) ->
                            FilterChip(
                                selected = prefs.themePref == pref,
                                onClick = { onSetTheme(pref) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        // Saved Summary + Live Sync
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSavedSheet = true },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("${t.saved} ($totalSaved)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = "Open saved")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${prefs.bookmarkedBooks.size} books • ${prefs.bookmarkedVideos.size} videos • ${prefs.bookmarkedKurals.size} kurals • ${prefs.bookmarkedCourses.size} courses",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable { showSavedSheet = true }
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onRefreshLive,
                        enabled = !uiState.isRefreshing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (uiState.isRefreshing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(t.refreshCatalog)
                    }
                    if (prefs.lastSyncedLabel.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Last synced: ${prefs.lastSyncedLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    uiState.statusMessage?.let { msg ->
                        Spacer(Modifier.height(6.dp))
                        Text(msg, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Institute Portals
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    PortalLinkRow(Icons.Filled.School, "Free Enrollment (/enroll/)") {
                        onOpenWeb("https://gurukuladesam.org/enroll/", "Free Enrollment")
                    }
                    HorizontalDivider()
                    PortalLinkRow(Icons.Filled.School, "Assessment & Study Plan") {
                        onOpenWeb("https://gurukuladesam.org/assessment/", "Assessment")
                    }
                    HorizontalDivider()
                    PortalLinkRow(Icons.Filled.School, "Student, Parent & Teacher Portals") {
                        onOpenWeb("https://gurukuladesam.org/my-learning/", "My Learning")
                    }
                    HorizontalDivider()
                    PortalLinkRow(Icons.Filled.School, "1,008 Sacred Chanting (/chanting/)") {
                        onOpenWeb("https://gurukuladesam.org/chanting/", "1,008 Sacred Chanting")
                    }
                    HorizontalDivider()
                    PortalLinkRow(Icons.Filled.School, "108 Sacred Lives Encyclopedia") {
                        onOpenWeb("https://gurukuladesam.org/sacred-lives/", "108 Sacred Lives")
                    }
                    HorizontalDivider()
                    PortalLinkRow(Icons.Filled.OpenInBrowser, "Official Website (gurukuladesam.org)") {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://gurukuladesam.org/")))
                    }
                    HorizontalDivider()
                    PortalLinkRow(Icons.Filled.OpenInBrowser, "YouTube: @guru-kula-desam") {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/@guru-kula-desam")))
                    }
                    HorizontalDivider()
                    PortalLinkRow(Icons.Filled.Policy, "Privacy Policy") {
                        onOpenWeb("https://shishyan.github.io/GuruKulaDesam-Android/privacy-policy.html", "Privacy Policy")
                    }
                }
            }
        }

        // Mandatory Safety & Crisis Helpline Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            t.safetyTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "For acute crisis, severe withdrawal, or distress, please contact a licensed doctor or 24x7 helpline immediately. Educational content does not replace medical care.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:14416")))
                        }) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tele-MANAS 14416")
                        }
                        OutlinedButton(onClick = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
                        }) {
                            Text("112")
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Guru Kula Desam v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • Voluntary Guru Dakshina • 100% Free Education",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    if (showSavedSheet) {
        SavedItemsSheet(
            uiState = uiState,
            prefs = prefs,
            onDismiss = { showSavedSheet = false },
            onOpenBook = { b ->
                showSavedSheet = false
                onOpenBook(b)
            },
            onOpenVideo = { v, s ->
                showSavedSheet = false
                onOpenVideo(v, s)
            },
            onOpenWeb = { u, title ->
                showSavedSheet = false
                onOpenWeb(u, title)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedItemsSheet(
    uiState: MainUiState,
    prefs: UserPrefs,
    onDismiss: () -> Unit,
    onOpenBook: (BookItem) -> Unit,
    onOpenVideo: (MediaVideoItem, String) -> Unit,
    onOpenWeb: (String, String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val savedBooks = remember(uiState.bundle.books, prefs.bookmarkedBooks) {
        uiState.bundle.books.filter { prefs.bookmarkedBooks.contains(it.key) }
    }
    val savedVideos = remember(uiState.bundle.mediaVault.playlists, prefs.bookmarkedVideos) {
        uiState.bundle.mediaVault.playlists
            .flatMap { pl -> pl.items.map { it to pl.title } }
            .distinctBy { it.first.ytId }
            .filter { prefs.bookmarkedVideos.contains(it.first.ytId) }
    }
    val savedKurals = remember(uiState.bundle.thirukkural.chapters, prefs.bookmarkedKurals) {
        uiState.bundle.thirukkural.chapters
            .flatMap { ch -> ch.kurals.map { ch.adhikaramTa to it } }
            .filter { prefs.bookmarkedKurals.contains(it.second.num.toString()) }
    }
    val savedCourses = remember(uiState.bundle.counseling.courses, prefs.bookmarkedCourses) {
        uiState.bundle.counseling.courses.filter { prefs.bookmarkedCourses.contains(it.id) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Saved Library",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
            TabRow(selectedTabIndex = tab) {
                listOf(
                    "Books (${savedBooks.size})",
                    "Videos (${savedVideos.size})",
                    "Kurals (${savedKurals.size})",
                    "Courses (${savedCourses.size})"
                ).forEachIndexed { idx, label ->
                    Tab(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (tab) {
                    0 -> {
                        if (savedBooks.isEmpty()) item { EmptySavedText("No saved books yet. Tap the bookmark icon on any book.") }
                        items(savedBooks, key = { it.key }) { book ->
                            SavedRow(book.localizedTitle(prefs.lang), "${book.tierLabel} • ${book.chapters} ch") { onOpenBook(book) }
                        }
                    }
                    1 -> {
                        if (savedVideos.isEmpty()) item { EmptySavedText("No saved videos yet. Bookmark any video in Media.") }
                        items(savedVideos, key = { it.first.ytId }) { (v, pl) ->
                            SavedRow(v.title, pl) { onOpenVideo(v, pl) }
                        }
                    }
                    2 -> {
                        if (savedKurals.isEmpty()) item { EmptySavedText("No saved Kurals yet. Bookmark your favorites from Home or Courses.") }
                        items(savedKurals, key = { it.second.num }) { (adh, k) ->
                            SavedRow("#${k.num} — $adh", "${k.line1}\n${k.line2}") {
                                onOpenWeb("https://gurukuladesam.org/thirukkural/", adh)
                            }
                        }
                    }
                    3 -> {
                        if (savedCourses.isEmpty()) item { EmptySavedText("No saved counseling courses yet.") }
                        items(savedCourses, key = { it.id }) { c ->
                            SavedRow(c.localizedTitle(prefs.lang), c.localizedCategory(prefs.lang)) {
                                onOpenWeb(c.webUrl, c.localizedTitle(prefs.lang))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySavedText(msg: String) {
    Text(
        text = msg,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 20.dp)
    )
}

@Composable
private fun SavedRow(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun PortalLinkRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
