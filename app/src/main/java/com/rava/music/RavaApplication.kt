package com.rava.music

import android.app.Application
import com.rava.music.core.di.AppContainer

class RavaApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
