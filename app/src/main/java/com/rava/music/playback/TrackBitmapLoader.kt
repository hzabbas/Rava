package com.rava.music.playback

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.BitmapLoader
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlin.math.abs

/**
 * Supplies notification and lock-screen artwork:
 * 1. embedded picture in the audio file,
 * 2. a generated gradient cover seeded by the track.
 *
 * The artwork URI points at MediaStore album art, which the system notification
 * can load on its own, so only the two above are handled here.
 */
@UnstableApi
class TrackBitmapLoader(private val context: Context) : BitmapLoader {

    override fun supportsMimeType(mimeType: String): Boolean = mimeType.startsWith("image/")

    override fun decodeBitmap(data: ByteArray): ListenableFuture<Bitmap> =
        Futures.immediateFailedFuture(UnsupportedOperationException("Decoding is not supported"))

    override fun loadBitmapFromMetadata(metadata: MediaMetadata): ListenableFuture<Bitmap> {
        val trackUri = metadata.extras?.getString("rava.track.uri")
        val seed = metadata.extras?.getInt(MediaItemMapping.EXTRA_SEED) ?: 0
        embeddedPicture(trackUri)?.let { return Futures.immediateFuture(it) }
        return Futures.immediateFuture(generatedCover(seed))
    }

    override fun loadBitmap(uri: Uri): ListenableFuture<Bitmap> {
        albumArt(uri)?.let { return Futures.immediateFuture(it) }
        return Futures.immediateFailedFuture(IllegalStateException("Cannot load $uri"))
    }

    private fun embeddedPicture(trackUri: String?): Bitmap? {
        if (trackUri == null) return null
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, Uri.parse(trackUri))
            retriever.embeddedPicture?.let { bytes ->
                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    private fun albumArt(uri: Uri): Bitmap? = try {
        context.contentResolver.openInputStream(uri)?.use(android.graphics.BitmapFactory::decodeStream)
    } catch (_: Exception) {
        null
    }

    private fun generatedCover(seed: Int): Bitmap {
        val size = 512
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val hue = abs(seed % 360).toFloat()
        val top = hslColor(hue, 0.55f, 0.45f)
        val bottom = hslColor((hue + 40f) % 360f, 0.6f, 0.22f)
        val paint = Paint().apply {
            shader = LinearGradient(0f, 0f, 0f, size.toFloat(), top, bottom, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)
        return bitmap
    }

    private fun hslColor(hue: Float, saturation: Float, lightness: Float): Int {
        val c = (1 - abs(2 * lightness - 1)) * saturation
        val x = c * (1 - abs((hue / 60) % 2 - 1))
        val m = lightness - c / 2
        val (r, g, b) = when {
            hue < 60 -> Triple(c, x, 0f)
            hue < 120 -> Triple(x, c, 0f)
            hue < 180 -> Triple(0f, c, x)
            hue < 240 -> Triple(0f, x, c)
            hue < 300 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return android.graphics.Color.rgb(
            ((r + m) * 255).toInt().coerceIn(0, 255),
            ((g + m) * 255).toInt().coerceIn(0, 255),
            ((b + m) * 255).toInt().coerceIn(0, 255),
        )
    }
}
