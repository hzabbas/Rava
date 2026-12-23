package com.rava.music.ui.artwork

import android.content.Context
import coil.ImageLoader
import coil.ImageLoaderFactory

/** Application-wide Coil loader that knows how to read audio covers. */
class RavaImageLoader(private val context: Context) : ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(context)
        .components { add(AudioArtworkFetcher.Factory()) }
        .crossfade(180)
        .respectCacheHeaders(false)
        .build()
}
