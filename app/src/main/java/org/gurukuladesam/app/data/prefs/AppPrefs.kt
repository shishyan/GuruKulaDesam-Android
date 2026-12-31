package org.gurukuladesam.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.gurukuladesam.app.data.model.AppLang
import org.gurukuladesam.app.data.model.ThemePref

private val Context.gkdDataStore by preferencesDataStore(name = "gkd_prefs")

data class UserPrefs(
    val lang: AppLang = AppLang.EN,
    val themePref: ThemePref = ThemePref.SYSTEM,
    val bookmarkedBooks: Set<String> = emptySet(),
    val bookmarkedVideos: Set<String> = emptySet(),
    val bookmarkedKurals: Set<String> = emptySet(),
    val bookmarkedCourses: Set<String> = emptySet(),
    val lastReadBookKey: String = "",
    val lastSyncedLabel: String = ""
)

class AppPrefs(private val context: Context) {
    private object Keys {
        val LANG = stringPreferencesKey("app_lang")
        val THEME = stringPreferencesKey("theme_pref")
        val BOOKS = stringSetPreferencesKey("bm_books")
        val VIDEOS = stringSetPreferencesKey("bm_videos")
        val KURALS = stringSetPreferencesKey("bm_kurals")
        val COURSES = stringSetPreferencesKey("bm_courses")
        val LAST_BOOK = stringPreferencesKey("last_book_key")
        val LAST_SYNC = stringPreferencesKey("last_synced_label")
    }

    val prefs: Flow<UserPrefs> = context.gkdDataStore.data.map { p ->
        UserPrefs(
            lang = AppLang.fromCode(p[Keys.LANG]),
            themePref = ThemePref.fromKey(p[Keys.THEME]),
            bookmarkedBooks = p[Keys.BOOKS].orEmpty(),
            bookmarkedVideos = p[Keys.VIDEOS].orEmpty(),
            bookmarkedKurals = p[Keys.KURALS].orEmpty(),
            bookmarkedCourses = p[Keys.COURSES].orEmpty(),
            lastReadBookKey = p[Keys.LAST_BOOK].orEmpty(),
            lastSyncedLabel = p[Keys.LAST_SYNC].orEmpty()
        )
    }

    suspend fun setLang(lang: AppLang) {
        context.gkdDataStore.edit { it[Keys.LANG] = lang.code }
    }

    suspend fun setTheme(theme: ThemePref) {
        context.gkdDataStore.edit { it[Keys.THEME] = theme.key }
    }

    suspend fun toggleBookBookmark(key: String) {
        context.gkdDataStore.edit { p ->
            val cur = p[Keys.BOOKS].orEmpty().toMutableSet()
            if (!cur.add(key)) cur.remove(key)
            p[Keys.BOOKS] = cur
        }
    }

    suspend fun toggleVideoBookmark(ytId: String) {
        context.gkdDataStore.edit { p ->
            val cur = p[Keys.VIDEOS].orEmpty().toMutableSet()
            if (!cur.add(ytId)) cur.remove(ytId)
            p[Keys.VIDEOS] = cur
        }
    }

    suspend fun toggleKuralBookmark(num: Int) {
        val k = num.toString()
        context.gkdDataStore.edit { p ->
            val cur = p[Keys.KURALS].orEmpty().toMutableSet()
            if (!cur.add(k)) cur.remove(k)
            p[Keys.KURALS] = cur
        }
    }

    suspend fun toggleCourseBookmark(id: String) {
        context.gkdDataStore.edit { p ->
            val cur = p[Keys.COURSES].orEmpty().toMutableSet()
            if (!cur.add(id)) cur.remove(id)
            p[Keys.COURSES] = cur
        }
    }

    suspend fun setLastReadBook(key: String) {
        context.gkdDataStore.edit { it[Keys.LAST_BOOK] = key }
    }

    suspend fun setLastSynced(label: String) {
        context.gkdDataStore.edit { it[Keys.LAST_SYNC] = label }
    }
}
