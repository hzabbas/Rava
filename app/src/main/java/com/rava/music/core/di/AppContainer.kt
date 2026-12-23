package com.rava.music.core.di

import android.content.Context
import com.rava.music.data.local.RavaDatabase
import com.rava.music.data.repository.CategoryRepository
import com.rava.music.data.repository.MusicLibraryRepository
import com.rava.music.data.source.FileSystemSource
import com.rava.music.data.source.MediaStoreSource
import com.rava.music.playback.PlaybackRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Manual dependency container: one place that owns long-lived singletons.
 * Kept deliberately small so each layer can grow its own factory as needed.
 */
class AppContainer(private val context: Context) {

    val applicationScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val mediaStoreSource: MediaStoreSource by lazy {
        MediaStoreSource(context.contentResolver)
    }

    private val fileSystemSource: FileSystemSource by lazy { FileSystemSource() }

    private val database: RavaDatabase by lazy { RavaDatabase.build(context) }

    val musicLibraryRepository: MusicLibraryRepository by lazy {
        MusicLibraryRepository(
            context = context.applicationContext,
            mediaStoreSource = mediaStoreSource,
            fileSystemSource = fileSystemSource,
            scope = applicationScope,
        )
    }

    val playbackRepository: PlaybackRepository by lazy {
        PlaybackRepository(context.applicationContext, applicationScope)
    }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(database.categoryDao())
    }
}
