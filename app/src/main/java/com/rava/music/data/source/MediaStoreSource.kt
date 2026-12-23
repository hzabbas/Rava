package com.rava.music.data.source

import android.content.ContentResolver
import android.content.ContentUris
import android.provider.MediaStore
import com.rava.music.data.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads audio rows from MediaStore. Artist names use the MediaStore artist
 * table (via the ARTIST column), which already returns real Unicode text for
 * Persian names; unknown artists are reported as placeholder text by the
 * platform and normalized to "Unknown Artist" here.
 */
class MediaStoreSource(private val contentResolver: ContentResolver) {

    suspend fun queryTracks(): List<Track> = withContext(Dispatchers.IO) {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND " +
            "${MediaStore.Audio.Media.DURATION} > 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        val tracks = mutableListOf<Track>()
        // Access can be revoked between the UI permission check and this query,
        // or be reported granted while the provider still denies it. An empty
        // library is the correct degraded state; crashing at startup is not.
        val cursor = try {
            contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder,
            )
        } catch (_: SecurityException) {
            null
        }
        cursor?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id,
                )
                tracks += Track(
                    id = id,
                    title = MetadataFallback.resolveTitle(cursor.getString(titleCol), id),
                    artist = MetadataFallback.resolveArtist(cursor.getString(artistCol)),
                    album = cursor.getString(albumCol).orEmpty(),
                    durationMs = cursor.getLong(durationCol),
                    uri = uri.toString(),
                    albumId = cursor.getLong(albumIdCol),
                    sizeBytes = cursor.getLong(sizeCol),
                )
            }
        }
        tracks
    }
}
