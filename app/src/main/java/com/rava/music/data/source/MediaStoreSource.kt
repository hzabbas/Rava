package com.rava.music.data.source

import android.content.ContentResolver
import android.content.ContentUris
import android.provider.MediaStore
import com.rava.music.data.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads audio rows from MediaStore.
 *
 * MediaStore already returns real Unicode text for Persian titles and artist
 * names; unknown metadata is normalized by [MetadataFallback]. The query is
 * deliberately tolerant: the strict `IS_MUSIC` flag drops files whose tags are
 * incomplete, so a fallback query without it runs when the first comes back
 * empty.
 */
class MediaStoreSource(private val contentResolver: ContentResolver) {

    suspend fun queryTracks(): List<Track> = withContext(Dispatchers.IO) {
        val strict = query(
            selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0",
        )
        if (strict.isNotEmpty()) strict else query(selection = null)
    }

    private fun query(selection: String?): List<Track> {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATA,
        )
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        val tracks = mutableListOf<Track>()
        // Access can be revoked between the UI permission check and this query,
        // or be reported granted while the provider still denies it. An empty
        // library is the correct degraded state; crashing is not.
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
        } catch (_: Exception) {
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
            val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)

            while (cursor.moveToNext()) {
                val duration = cursor.getLong(durationCol)
                if (duration <= 0) continue
                val id = cursor.getLong(idCol)
                val path = if (dataCol >= 0) cursor.getString(dataCol) else null
                tracks += Track(
                    id = id,
                    title = MetadataFallback.resolveTitle(cursor.getString(titleCol), id),
                    artist = MetadataFallback.resolveArtist(cursor.getString(artistCol)),
                    album = cursor.getString(albumCol).orEmpty(),
                    durationMs = duration,
                    uri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        id,
                    ).toString(),
                    albumId = cursor.getLong(albumIdCol),
                    sizeBytes = cursor.getLong(sizeCol),
                    path = path,
                )
            }
        }
        return tracks
    }
}
