package com.rava.music.data.repository

import com.rava.music.data.model.Track
import com.rava.music.data.source.MediaStoreSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Single source of truth for the scanned local music library. */
class MusicLibraryRepository(
    private val mediaStoreSource: MediaStoreSource,
    private val scope: CoroutineScope,
) {
    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    fun refresh() {
        scope.launch {
            _isScanning.value = true
            try {
                _tracks.value = mediaStoreSource.queryTracks()
            } finally {
                _isScanning.value = false
            }
        }
    }
}
