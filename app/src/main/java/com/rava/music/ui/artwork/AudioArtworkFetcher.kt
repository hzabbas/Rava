package com.rava.music.ui.artwork

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import coil.ImageLoader
import coil.decode.DataSource
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.fetch.SourceResult
import coil.request.Options
import okio.Buffer

/**
 * Coil fetcher for a track's cover art. Reads artwork embedded in the audio
 * file first, then falls back to the MediaStore album art table.
 */
class AudioArtworkFetcher(
    private val data: AudioArtwork,
    private val options: Options,
) : Fetcher {

    override suspend fun fetch(): FetchResult? {
        val context = options.context
        val bytes = embeddedPicture(context) ?: albumArt(context) ?: return null
        val source = Buffer().apply { write(bytes) }
        return SourceResult(
            source = coil.decode.ImageSource(source, context),
            mimeType = null,
            dataSource = DataSource.DISK,
        )
    }

    private fun embeddedPicture(context: Context): ByteArray? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, Uri.parse(data.trackUri))
            retriever.embeddedPicture
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    private fun albumArt(context: Context): ByteArray? {
        val albumArtUri = data.albumArtUri ?: return null
        return try {
            context.contentResolver.openInputStream(Uri.parse(albumArtUri))?.use { it.readBytes() }
        } catch (_: Exception) {
            null
        }
    }

    class Factory : Fetcher.Factory<AudioArtwork> {
        override fun create(data: AudioArtwork, options: Options, imageLoader: ImageLoader): Fetcher =
            AudioArtworkFetcher(data, options)
    }
}

/**
 * Coil model describing where a track's artwork can be found. A data class on
 * purpose: Coil keys its memory cache by model equality, so equal tracks reuse
 * the decoded bitmap instead of re-reading the file.
 */
data class AudioArtwork(
    val trackUri: String,
    val albumArtUri: String?,
)
