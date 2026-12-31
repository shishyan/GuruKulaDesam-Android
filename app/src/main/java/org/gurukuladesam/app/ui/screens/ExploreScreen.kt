package org.gurukuladesam.app.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.gurukuladesam.app.BuildConfig
import org.gurukuladesam.app.data.model.AppLang
import org.gurukuladesam.app.data.model.ThemePref
import org.gurukuladesam.app.data.prefs.UserPrefs
import org.gurukuladesam.app.ui.MainUiState
import org.gurukuladesam.app.ui.strings.uiText

@Composable
fun ExploreScreen(
    uiState: MainUiState,
    prefs: UserPrefs,
    onSetLang: (AppLang) -> Unit,
    onSetTheme: (ThemePref) -> Unit,
    onRefreshLive: () -> Unit,
    onOpenWeb: (String, String) -> Unit
) {
    val t = uiText(prefs.lang)
    val context = LocalContext.current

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

        // Theme Selector
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(t.appearance, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ThemePref.SYSTEM to "System",
                            ThemePref.LIGHT to "Ivory",
                            ThemePref.DARK to "Dark"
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(t.saved, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${prefs.bookmarkedBooks.size} books • ${prefs.bookmarkedVideos.size} videos • ${prefs.bookmarkedKurals.size} kurals • ${prefs.bookmarkedCourses.size} courses",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    PortalLinkRow(Icons.Filled.Policy, "Privacy Policy & About") {
                        onOpenWeb("https://gurukuladesam.org/about/", "About Guru Kula Desam")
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
