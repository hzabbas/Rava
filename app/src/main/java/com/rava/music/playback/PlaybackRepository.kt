package com.rava.music.playback

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.rava.music.data.model.Track
import com.rava.music.playback.MediaItemMapping.toMediaItem
import com.rava.music.playback.MediaItemMapping.toTrack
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

enum class RepeatMode { OFF, ALL, ONE }

data class PlaybackState(
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val shuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val isReady: Boolean = false,
) {
    val hasTrack: Boolean get() = currentTrack != null
}

/**
 * Owns the connection to the playback service and mirrors its state into a
 * single flow. The UI only reads [state] and calls commands; it never touches
 * the player directly.
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class PlaybackRepository(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var controller: MediaController? = null
    private var controllerFuture: com.google.common.util.concurrent.ListenableFuture<MediaController>? = null
    private var positionTicker: Job? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            publish(player)
        }

        override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
            controller?.let(::publish)
        }
    }

    init {
        // MediaController is thread-confined to the thread that built it, and
        // its listener callbacks arrive on that thread. Build it on the main
        // thread (Application.onCreate runs there) and every later call to the
        // controller happens there too.
        val mainDispatcher = Dispatchers.Main.immediate
        scope.launch(mainDispatcher) {
            val sessionToken = SessionToken(
                context,
                ComponentName(context, PlaybackService::class.java),
            )
            val future = MediaController.Builder(context, sessionToken).buildAsync()
            val controller = try {
                future.await()
            } catch (_: Exception) {
                // The service could not be started; the UI stays in its empty state.
                return@launch
            }
            controllerFuture = future
            controller.addListener(listener)
            this@PlaybackRepository.controller = controller
            publish(controller)
            _state.update { it.copy(isReady = true) }
        }
        positionTicker = scope.launch(mainDispatcher) {
            while (isActive) {
                controller?.let { player ->
                    if (player.isPlaying) {
                        _state.update {
                            it.copy(positionMs = player.currentPosition.coerceAtLeast(0))
                        }
                    }
                }
                delay(POSITION_TICK_MS)
            }
        }
    }

    fun playFromLibrary(tracks: List<Track>, startIndex: Int) {
        val player = controller ?: return
        player.setMediaItems(tracks.map { it.toMediaItem() }, startIndex, 0)
        player.prepare()
        player.play()
    }

    fun playTrack(track: Track, queue: List<Track>) {
        val index = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playFromLibrary(queue, index)
    }

    fun playItemAt(index: Int) {
        val player = controller ?: return
        player.seekToDefaultPosition(index)
        player.play()
    }

    fun togglePlayPause() {
        val player = controller ?: return
        when {
            player.isPlaying -> player.pause()
            player.playbackState == Player.STATE_ENDED -> {
                player.seekTo(0, 0)
                player.play()
            }
            else -> player.play()
        }
    }

    fun next() {
        controller?.seekToNextMediaItem()
    }

    fun previous() {
        val player = controller ?: return
        if (player.currentPosition > RESTART_THRESHOLD_MS) {
            player.seekTo(0)
        } else {
            player.seekToPreviousMediaItem()
        }
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
        _state.update { it.copy(positionMs = positionMs) }
    }

    fun toggleShuffle() {
        val player = controller ?: return
        player.shuffleModeEnabled = !player.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val player = controller ?: return
        player.repeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    /** Moves a queue entry, used by drag reordering. */
    fun moveQueueItem(from: Int, to: Int) {
        controller?.moveMediaItem(from, to)
    }

    fun removeQueueItem(index: Int) {
        controller?.removeMediaItem(index)
    }

    /** Releases the controller; called when the owning scope goes away. */
    fun dispose() {
        positionTicker?.cancel()
        controller?.removeListener(listener)
        controllerFuture?.let(MediaController::releaseFuture)
        controller = null
        controllerFuture = null
    }

    private fun publish(player: Player) {
        val index = player.currentMediaItemIndex
        val queue = List(player.mediaItemCount) { i -> player.getMediaItemAt(i).toTrack() }
            .mapNotNull { it }
        _state.value = PlaybackState(
            currentTrack = player.currentMediaItem?.toTrack(),
            isPlaying = player.isPlaying,
            positionMs = player.currentPosition.coerceAtLeast(0),
            durationMs = player.duration.takeIf { it > 0 } ?: player.currentMediaItem?.toTrack()?.durationMs ?: 0,
            shuffle = player.shuffleModeEnabled,
            repeatMode = when (player.repeatMode) {
                Player.REPEAT_MODE_ALL -> RepeatMode.ALL
                Player.REPEAT_MODE_ONE -> RepeatMode.ONE
                else -> RepeatMode.OFF
            },
            queue = queue,
            currentIndex = index,
            isReady = _state.value.isReady,
        )
    }

    private companion object {
        const val POSITION_TICK_MS = 500L
        const val RESTART_THRESHOLD_MS = 3_000L
    }
}
