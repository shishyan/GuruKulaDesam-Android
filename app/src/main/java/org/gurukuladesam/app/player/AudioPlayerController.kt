package org.gurukuladesam.app.player

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.gurukuladesam.app.data.model.PlayerTrack

data class AudioPlayerState(
    val currentTrack: PlayerTrack? = null,
    val queue: List<PlayerTrack> = emptyList(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerRemainingSec: Int = 0,
    val error: String? = null
)

class AudioPlayerController(private val context: Context) {
    private val scope = CoroutineScope(Dispatchers.Main.immediate)
    private var controller: MediaController? = null
    private var progressJob: Job? = null
    private var sleepJob: Job? = null
    private var pendingQueue: Pair<List<PlayerTrack>, Int>? = null

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying, error = null) }
            if (isPlaying) startProgressLoop() else progressJob?.cancel()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _state.update {
                it.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    durationMs = controller?.duration?.coerceAtLeast(0L) ?: it.durationMs
                )
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val idx = controller?.currentMediaItemIndex ?: 0
            val track = _state.value.queue.getOrNull(idx)
            if (track != null) {
                _state.update { it.copy(currentTrack = track, positionMs = 0L, error = null) }
            }
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            _state.update { it.copy(isPlaying = false, isBuffering = false, error = "Unable to stream audio right now.") }
        }
    }

    private fun ensureController(onReady: (MediaController) -> Unit) {
        val existing = controller
        if (existing != null) {
            onReady(existing)
            return
        }
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            runCatching {
                val ctrl = future.get()
                controller = ctrl
                ctrl.addListener(listener)
                ctrl.setPlaybackSpeed(_state.value.playbackSpeed)
                onReady(ctrl)
                pendingQueue?.let { (q, i) ->
                    pendingQueue = null
                    applyQueue(ctrl, q, i)
                }
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun playTracks(tracks: List<PlayerTrack>, startIndex: Int = 0) {
        if (tracks.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, tracks.lastIndex)
        _state.update { it.copy(queue = tracks, currentTrack = tracks[safeIdx], isBuffering = true, error = null) }
        val ctrl = controller
        if (ctrl == null) {
            pendingQueue = tracks to safeIdx
            ensureController { }
        } else {
            applyQueue(ctrl, tracks, safeIdx)
        }
    }

    private fun applyQueue(ctrl: MediaController, tracks: List<PlayerTrack>, startIndex: Int) {
        val mediaItems = tracks.map { t ->
            MediaItem.Builder()
                .setMediaId(t.id)
                .setUri(Uri.parse(t.url))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(t.title)
                        .setArtist(t.subtitle)
                        .apply {
                            t.artworkUrl?.takeIf { it.isNotBlank() }?.let { setArtworkUri(Uri.parse(it)) }
                        }
                        .build()
                )
                .build()
        }
        ctrl.setMediaItems(mediaItems, startIndex, 0L)
        ctrl.setPlaybackSpeed(_state.value.playbackSpeed)
        ctrl.prepare()
        ctrl.play()
    }

    fun togglePlayPause() {
        val ctrl = controller ?: return
        if (ctrl.isPlaying) ctrl.pause() else ctrl.play()
    }

    fun next() {
        controller?.takeIf { it.hasNextMediaItem() }?.seekToNext()
    }

    fun previous() {
        controller?.takeIf { it.hasPreviousMediaItem() }?.seekToPrevious()
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0L))
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        controller?.setPlaybackSpeed(clamped)
        _state.update { it.copy(playbackSpeed = clamped) }
    }

    fun setSleepTimerMinutes(minutes: Int) {
        sleepJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = 0) }
            return
        }
        var remaining = minutes * 60
        _state.update { it.copy(sleepTimerRemainingSec = remaining) }
        sleepJob = scope.launch {
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining -= 1
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            if (remaining <= 0) {
                controller?.pause()
                _state.update { it.copy(sleepTimerRemainingSec = 0) }
            }
        }
    }

    fun dismiss() {
        progressJob?.cancel()
        sleepJob?.cancel()
        controller?.stop()
        controller?.clearMediaItems()
        _state.value = AudioPlayerState(playbackSpeed = _state.value.playbackSpeed)
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                controller?.let { ctrl ->
                    _state.update {
                        it.copy(
                            positionMs = ctrl.currentPosition.coerceAtLeast(0L),
                            durationMs = ctrl.duration.coerceAtLeast(0L)
                        )
                    }
                }
                delay(500)
            }
        }
    }

    fun release() {
        progressJob?.cancel()
        sleepJob?.cancel()
        controller?.removeListener(listener)
        controller?.release()
        controller = null
    }
}
