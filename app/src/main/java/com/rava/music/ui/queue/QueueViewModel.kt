package com.rava.music.ui.queue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rava.music.RavaApplication
import com.rava.music.playback.PlaybackRepository
import com.rava.music.playback.PlaybackState
import kotlinx.coroutines.flow.StateFlow

class QueueViewModel(private val playback: PlaybackRepository) : ViewModel() {

    val playbackState: StateFlow<PlaybackState> = playback.state

    fun playAt(index: Int) = playback.playItemAt(index)

    fun remove(index: Int) = playback.removeQueueItem(index)

    fun moveItem(from: Int, to: Int) = playback.moveQueueItem(from, to)
}

val QueueViewModelFactory = viewModelFactory {
    initializer {
        val app = this[APPLICATION_KEY] as RavaApplication
        QueueViewModel(app.container.playbackRepository)
    }
}
