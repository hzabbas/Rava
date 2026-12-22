package com.rava.music

import android.app.Application
import coil.ImageLoaderFactory
import com.rava.music.core.di.AppContainer
import com.rava.music.ui.artwork.RavaImageLoader

class RavaApplication : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader() = RavaImageLoader(this).newImageLoader()
}
