package com.rava.music.playback

import android.net.Uri
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.rava.music.data.model.Track

/**
 * Round-trips [Track] through Media3 items. Every field needed to rebuild a
 * Track is stored in the metadata extras, so the queue survives controller
 * reconnects and process recreation without a side table.
 */
object MediaItemMapping {

    private const val EXTRA_ID = "rava.track.id"
    private const val EXTRA_URI = "rava.track.uri"
    private const val EXTRA_ALBUM = "rava.track.album"
    private const val EXTRA_ALBUM_ID = "rava.track.album_id"
    private const val EXTRA_DURATION = "rava.track.duration"
    private const val EXTRA_SIZE = "rava.track.size"
    const val EXTRA_SEED = "rava.cover.seed"

    fun Track.toMediaItem(): MediaItem {
        val extras = bundleOf(
            EXTRA_ID to id,
            EXTRA_URI to uri,
            EXTRA_ALBUM to album,
            EXTRA_ALBUM_ID to albumId,
            EXTRA_DURATION to durationMs,
            EXTRA_SIZE to sizeBytes,
            EXTRA_SEED to coverSeed,
        )
        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setArtworkUri(AlbumArt.uriOrNull(albumId))
                    .setIsBrowsable(false)
                    .setIsPlayable(true)
                    .setExtras(extras)
                    .build(),
            )
            .build()
    }

    fun MediaItem.toTrack(): Track? {
        val extras: Bundle = mediaMetadata.extras ?: return null
        val id = extras.getLong(EXTRA_ID, -1L)
        val uri = extras.getString(EXTRA_URI)
        if (id < 0 || uri == null) return null
        return Track(
            id = id,
            title = mediaMetadata.title?.toString() ?: "Untitled",
            artist = mediaMetadata.artist?.toString() ?: "Unknown Artist",
            album = extras.getString(EXTRA_ALBUM).orEmpty(),
            albumId = extras.getLong(EXTRA_ALBUM_ID, -1L),
            durationMs = extras.getLong(EXTRA_DURATION, 0L),
            uri = uri,
            sizeBytes = extras.getLong(EXTRA_SIZE, 0L),
        )
    }
}

object AlbumArt {
    private const val BASE = "content://media/external/audio/albumart"

    fun uriOrNull(albumId: Long): Uri? =
        if (albumId > 0) Uri.parse("$BASE/$albumId") else null
}
