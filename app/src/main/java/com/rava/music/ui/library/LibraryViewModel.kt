package com.rava.music.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rava.music.RavaApplication
import com.rava.music.data.model.Track
import com.rava.music.data.repository.MusicLibraryRepository
import com.rava.music.playback.PlaybackRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LibraryUiState(
    val tracks: List<Track> = emptyList(),
    val isScanning: Boolean = false,
    val nowPlayingId: Long? = null,
)

class LibraryViewModel(
    private val repository: MusicLibraryRepository,
    private val playback: PlaybackRepository,
) : ViewModel() {

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.tracks,
        repository.isScanning,
        playback.state,
    ) { tracks, scanning, playbackState ->
        LibraryUiState(
            tracks = tracks,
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
    }

    fun refresh() {
        repository.refresh()
    }

    /** Plays [track] with the rest of the library as the surrounding queue. */
    fun playTrack(track: Track) {
        playback.playTrack(track, uiState.value.tracks)
    }
}

/** Builds LibraryViewModel from the application's dependency container. */
val LibraryViewModelFactory = viewModelFactory {
    initializer {
        val app = this[APPLICATION_KEY] as RavaApplication
        LibraryViewModel(app.container.musicLibraryRepository, app.container.playbackRepository)
    }
}
