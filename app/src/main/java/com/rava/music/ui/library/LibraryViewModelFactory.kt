package com.rava.music.ui.library

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.rava.music.RavaApplication

/** Builds LibraryViewModel from the application's dependency container. */
val LibraryViewModelFactory = viewModelFactory {
    initializer {
        val app = this[APPLICATION_KEY] as RavaApplication
        LibraryViewModel(app.container.musicLibraryRepository)
    }
}
