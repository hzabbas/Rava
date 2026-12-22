package com.rava.music.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rava.music.RavaApplication
import com.rava.music.data.model.Track
import com.rava.music.data.repository.CategoryRepository
import com.rava.music.data.repository.MusicLibraryRepository
import com.rava.music.domain.model.Category
import com.rava.music.playback.PlaybackRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LibraryUiState(
    val tracks: List<Track> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isScanning: Boolean = false,
    val nowPlayingId: Long? = null,
)

class LibraryViewModel(
    private val repository: MusicLibraryRepository,
    private val playback: PlaybackRepository,
    private val categories: CategoryRepository,
) : ViewModel() {

    /** Category last assigned by a drop, shown as a short confirmation. */
    private val _lastAssigned = MutableStateFlow<Category?>(null)
    val lastAssigned: StateFlow<Category?> = _lastAssigned

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.tracks,
        repository.isScanning,
        playback.state,
        categories.categories,
    ) { tracks, scanning, playbackState, categoryList ->
        LibraryUiState(
            tracks = tracks,
            categories = categoryList,
            isScanning = scanning,
            nowPlayingId = playbackState.currentTrack?.id,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState(),
    )

    init {
        repository.refresh()
        viewModelScope.launch { categories.ensureDefaults() }
    }

    fun refresh() {
        repository.refresh()
    }

    /** Plays [track] with the rest of the library as the surrounding queue. */
    fun playTrack(track: Track) {
        playback.playTrack(track, uiState.value.tracks)
    }

    /** Assigns [track] to [categoryId] after a drop. */
    fun assignToCategory(track: Track, categoryId: Long) {
        viewModelScope.launch {
            categories.assignTrack(track.id, categoryId)
            _lastAssigned.value = categories.categoryById(categoryId)
        }
    }

    fun clearLastAssigned() {
        _lastAssigned.value = null
    }
}

/** Builds LibraryViewModel from the application's dependency container. */
val LibraryViewModelFactory = viewModelFactory {
    initializer {
        val app = this[APPLICATION_KEY] as RavaApplication
        LibraryViewModel(
            repository = app.container.musicLibraryRepository,
            playback = app.container.playbackRepository,
            categories = app.container.categoryRepository,
        )
    }
}
