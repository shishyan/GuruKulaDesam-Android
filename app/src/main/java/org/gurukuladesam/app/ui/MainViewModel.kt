package org.gurukuladesam.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.gurukuladesam.app.data.model.AppLang
import org.gurukuladesam.app.data.model.BookItem
import org.gurukuladesam.app.data.model.KuralVerse
import org.gurukuladesam.app.data.model.PlayerTrack
import org.gurukuladesam.app.data.model.ThemePref
import org.gurukuladesam.app.data.prefs.AppPrefs
import org.gurukuladesam.app.data.prefs.ReadingLevel
import org.gurukuladesam.app.data.prefs.UserPrefs
import org.gurukuladesam.app.data.repo.GkdBundle
import org.gurukuladesam.app.data.repo.GkdRepository
import org.gurukuladesam.app.player.AudioPlayerController
import org.gurukuladesam.app.player.AudioPlayerState
import org.gurukuladesam.app.util.GkdSpeechHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class MainUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val bundle: GkdBundle = GkdBundle(),
    val dailyKuralOffset: Int = 0,
    val statusMessage: String? = null
)

class MainViewModel(
    private val repository: GkdRepository,
    private val appPrefs: AppPrefs,
    val audioPlayer: AudioPlayerController,
    val speechHelper: GkdSpeechHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val userPrefs: StateFlow<UserPrefs> = appPrefs.prefs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPrefs()
    )

    val playerState: StateFlow<AudioPlayerState> = audioPlayer.state

    init {
        viewModelScope.launch {
            val offline = repository.loadOfflineBundle()
            _uiState.update { it.copy(isLoading = false, bundle = offline) }
            // Silently refresh live data from gurukuladesam.org in the background
            refreshLive(silent = true)
        }
    }

    fun refreshLive(silent: Boolean = false) {
        if (_uiState.value.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = !silent, statusMessage = null) }
            val (updated, bundle) = repository.refreshFromLive()
            val stamp = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date())
            if (updated) {
                appPrefs.setLastSynced(stamp)
            }
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    bundle = bundle,
                    statusMessage = when {
                        silent -> null
                        updated -> "Synced live catalog from gurukuladesam.org ($stamp)"
                        else -> "Using cached catalog (offline or unreachable)."
                    }
                )
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun nextDailyKural() {
        _uiState.update { it.copy(dailyKuralOffset = it.dailyKuralOffset + 1) }
    }

    fun dailyKural(): Pair<String, KuralVerse>? {
        val chapters = _uiState.value.bundle.thirukkural.chapters
        val all = chapters.flatMap { ch -> ch.kurals.map { ch.adhikaramTa to it } }
        if (all.isEmpty()) return null
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val idx = (dayOfYear + _uiState.value.dailyKuralOffset) % all.size
        return all[idx]
    }

    fun setLang(lang: AppLang) = viewModelScope.launch { appPrefs.setLang(lang) }
    fun setTheme(theme: ThemePref) = viewModelScope.launch { appPrefs.setTheme(theme) }
    fun setPalette(paletteKey: String) = viewModelScope.launch { appPrefs.setPalette(paletteKey) }
    fun setAdaptivePageMoods(enabled: Boolean) = viewModelScope.launch { appPrefs.setAdaptivePageMoods(enabled) }
    fun setSeniorMode(enabled: Boolean) = viewModelScope.launch { appPrefs.setSeniorMode(enabled) }
    fun setFontScale(scale: Float) = viewModelScope.launch { appPrefs.setFontScale(scale) }
    fun setReadingLevel(level: ReadingLevel) = viewModelScope.launch { appPrefs.setReadingLevel(level) }
    fun speakTamil(text: String) = speechHelper.speak(text, languageTag = "ta-IN", rate = 0.80f)
    fun speakEnglish(text: String) = speechHelper.speak(text, languageTag = "en-IN", rate = 0.88f)
    fun toggleBookBookmark(key: String) = viewModelScope.launch { appPrefs.toggleBookBookmark(key) }
    fun toggleVideoBookmark(ytId: String) = viewModelScope.launch { appPrefs.toggleVideoBookmark(ytId) }
    fun toggleKuralBookmark(num: Int) = viewModelScope.launch { appPrefs.toggleKuralBookmark(num) }
    fun toggleCourseBookmark(id: String) = viewModelScope.launch { appPrefs.toggleCourseBookmark(id) }
    fun markBookOpened(key: String) = viewModelScope.launch { appPrefs.setLastReadBook(key) }

    fun playBookAudio(book: BookItem, startLessonId: String? = null) {
        val series = _uiState.value.bundle.bookAudio.books[book.key] ?: return
        val lang = userPrefs.value.lang
        val tracks = series.lessons.entries
            .mapNotNull { (_, lesson) ->
                val meta = lesson.preferredMeta ?: return@mapNotNull null
                if (meta.driveId.isBlank()) return@mapNotNull null
                PlayerTrack(
                    id = lesson.id,
                    title = lesson.localizedTitle(lang),
                    subtitle = "${book.localizedTitle(lang)} • ${meta.durationLabel}",
                    url = meta.streamUrl,
                    artworkUrl = book.coverUrl(lang)
                )
            }
        if (tracks.isEmpty()) return
        val idx = startLessonId?.let { id -> tracks.indexOfFirst { it.id == id }.coerceAtLeast(0) } ?: 0
        audioPlayer.playTracks(tracks, idx)
    }

    fun playTracks(tracks: List<PlayerTrack>, startIndex: Int = 0) {
        audioPlayer.playTracks(tracks, startIndex)
    }

    companion object {
        fun factory(
            repository: GkdRepository,
            prefs: AppPrefs,
            audioPlayer: AudioPlayerController,
            speechHelper: GkdSpeechHelper
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(repository, prefs, audioPlayer, speechHelper) as T
            }
        }
    }
}
