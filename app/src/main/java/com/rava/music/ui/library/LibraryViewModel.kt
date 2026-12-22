package com.rava.music.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rava.music.data.model.Track
import com.rava.music.data.repository.MusicLibraryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LibraryUiState(
    val tracks: List<Track> = emptyList(),
    val isScanning: Boolean = false,
)

class LibraryViewModel(private val repository: MusicLibraryRepository) : ViewModel() {

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.tracks,
        repository.isScanning,
    ) { tracks, scanning ->
        LibraryUiState(tracks = tracks, isScanning = scanning)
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
}
