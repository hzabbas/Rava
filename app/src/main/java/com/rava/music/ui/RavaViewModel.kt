package com.rava.music.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rava.music.RavaApplication
import com.rava.music.data.model.Track
import com.rava.music.data.repository.CategoryRepository
import com.rava.music.data.repository.MusicLibraryRepository
import com.rava.music.data.repository.ScanStatus
import com.rava.music.domain.model.Category
import com.rava.music.playback.PlaybackRepository
import com.rava.music.playback.PlaybackState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * One ViewModel for the whole app, owned by the activity. Every screen reads
 * from it, so the media player state is collected once instead of once per
 * screen.
 */
class RavaViewModel(
    private val library: MusicLibraryRepository,
    private val playback: PlaybackRepository,
    private val categories: CategoryRepository,
) : ViewModel() {

    val playbackState: StateFlow<PlaybackState> = playback.state

    val libraryState: StateFlow<LibraryState> = combine(
        library.tracks,
        library.scanStatus,
    ) { tracks, status ->
        LibraryState(tracks = tracks, scanStatus = status)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, LibraryState())

    val categoriesState: StateFlow<List<Category>> = categories.categories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    /** Track whose action sheet is open. */
    val selectedTrack = MutableStateFlow<Track?>(null)

    init {
        library.refresh()
        viewModelScope.launch { categories.ensureDefaults() }
    }

    fun rescan() = library.refresh()

    fun playTrack(track: Track) {
        playback.playTrack(track, libraryState.value.tracks)
    }

    fun playAll(shuffled: Boolean) {
        val tracks = libraryState.value.tracks
        if (tracks.isEmpty()) return
        playback.playFromLibrary(
            tracks = if (shuffled) tracks.shuffled() else tracks,
            startIndex = 0,
        )
    }

    fun togglePlayPause() = playback.togglePlayPause()
    fun next() = playback.next()
    fun previous() = playback.previous()
    fun seekTo(positionMs: Long) = playback.seekTo(positionMs)
    fun toggleShuffle() = playback.toggleShuffle()
    fun cycleRepeat() = playback.cycleRepeatMode()
    fun playQueueItem(index: Int) = playback.playItemAt(index)
    fun removeQueueItem(index: Int) = playback.removeQueueItem(index)
    fun moveQueueItem(from: Int, to: Int) = playback.moveQueueItem(from, to)

    fun selectTrack(track: Track?) {
        selectedTrack.value = track
    }

    fun assignSelectedTo(categoryId: Long) {
        val track = selectedTrack.value ?: return
        viewModelScope.launch {
            categories.assignTrack(track.id, categoryId)
            selectedTrack.value = null
        }
    }

    fun deleteTrack(track: Track) {
        viewModelScope.launch {
            library.deleteTrack(track)
            if (selectedTrack.value?.identity == track.identity) selectedTrack.value = null
        }
    }

    fun addCategory(name: String, color: androidx.compose.ui.graphics.Color, iconKey: String) {
        viewModelScope.launch { categories.addCategory(name, color, iconKey) }
    }

    fun updateCategory(category: Category) {
        viewModelScope.launch { categories.updateCategory(category) }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch { categories.deleteCategory(category) }
    }
}

data class LibraryState(
    val tracks: List<Track> = emptyList(),
    val scanStatus: ScanStatus = ScanStatus.IDLE,
)

val RavaViewModelFactory = viewModelFactory {
    initializer {
        val app = this[APPLICATION_KEY] as RavaApplication
        RavaViewModel(
            library = app.container.musicLibraryRepository,
            playback = app.container.playbackRepository,
            categories = app.container.categoryRepository,
        )
    }
}
