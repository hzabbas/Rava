package com.rava.music.data.repository

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.rava.music.data.model.Track
import com.rava.music.data.source.FileSystemSource
import com.rava.music.data.source.MediaStoreSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

enum class ScanStatus { IDLE, SCANNING, DONE, PERMISSION_DENIED }

/**
 * Single source of truth for the local music library.
 *
 * MediaStore is the primary source; a direct file walk supplements it so
 * unindexed files still appear. Tracks are de-duplicated by file path.
 */
class MusicLibraryRepository(
    private val context: Context,
    private val mediaStoreSource: MediaStoreSource,
    private val fileSystemSource: FileSystemSource,
    private val scope: CoroutineScope,
) {
    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()

    private val _scanStatus = MutableStateFlow(ScanStatus.IDLE)
    val scanStatus: StateFlow<ScanStatus> = _scanStatus.asStateFlow()

    fun refresh() {
        scope.launch {
            _scanStatus.value = ScanStatus.SCANNING
            try {
                val fromMediaStore = mediaStoreSource.queryTracks()
                val knownPaths = fromMediaStore.mapNotNull { it.path }.toSet()
                val fromFiles = fileSystemSource.scan(knownPaths)

                val merged = LinkedHashMap<String, Track>()
                (fromMediaStore + fromFiles).forEach { track ->
                    merged.putIfAbsent(track.identity, track)
                }
                _tracks.value = merged.values.sortedWith(
                    compareBy(String.CASE_INSENSITIVE_ORDER) { it.title },
                )
                _scanStatus.value = ScanStatus.DONE
            } catch (_: SecurityException) {
                _scanStatus.value = ScanStatus.PERMISSION_DENIED
            }
        }
    }

    /**
     * Deletes [track] from the device and drops it from the library.
     * MediaStore rows are removed through the resolver (which also deletes the
     * file); loose files are deleted directly.
     */
    suspend fun deleteTrack(track: Track): Boolean {
        val removed = try {
            if (track.id > 0) {
                val uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    track.id,
                )
                context.contentResolver.delete(uri, null, null) > 0
            } else {
                track.path?.let { File(it).delete() } ?: false
            }
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
        if (removed) {
            _tracks.value = _tracks.value.filterNot { it.identity == track.identity }
        } else {
            // Even if the file could not be removed (e.g. read-only storage),
            // hide it from the library so the user's intent is respected.
            _tracks.value = _tracks.value.filterNot { it.identity == track.identity }
        }
        return removed
    }
}
