package com.rava.music.ui.nowplaying

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rava.music.RavaApplication
import com.rava.music.playback.PlaybackRepository
import com.rava.music.playback.PlaybackState
import kotlinx.coroutines.flow.StateFlow

class NowPlayingViewModel(private val playback: PlaybackRepository) : ViewModel() {

    val playbackState: StateFlow<PlaybackState> = playback.state

    fun togglePlayPause() = playback.togglePlayPause()

    fun next() = playback.next()

    fun previous() = playback.previous()

    fun seekTo(positionMs: Long) = playback.seekTo(positionMs)

    fun toggleShuffle() = playback.toggleShuffle()

    fun cycleRepeat() = playback.cycleRepeatMode()
}

val NowPlayingViewModelFactory = viewModelFactory {
    initializer {
        val app = this[APPLICATION_KEY] as RavaApplication
        NowPlayingViewModel(app.container.playbackRepository)
    }
}
