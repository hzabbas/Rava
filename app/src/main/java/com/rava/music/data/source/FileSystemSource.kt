package com.rava.music.data.source

import android.media.MediaMetadataRetriever
import com.rava.music.data.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Finds audio files by walking the shared storage directly.
 *
 * MediaStore only knows about files the media scanner has indexed; music
 * copied over USB, downloaded or unzipped by another app is often missing
 * from it. Walking the Music directories fills that gap. Only the directory
 * tree is walked here (cheap); metadata is read lazily from each file header.
 */
class FileSystemSource {

    suspend fun scan(existingPaths: Set<String>): List<Track> = withContext(Dispatchers.IO) {
        val roots = storageRoots()
        val found = mutableListOf<Track>()
        for (root in roots) {
            if (!root.isDirectory || !root.canRead()) continue
            walk(root, existingPaths, found, depth = 0)
        }
        found
    }

    private fun storageRoots(): List<File> {
        val roots = mutableListOf<File>()
        val primary = android.os.Environment.getExternalStorageDirectory()
        if (primary != null) {
            listOf("Music", "Download", "Downloads", "Podcasts", "Ringtones").forEach { name ->
                File(primary, name).takeIf { it.isDirectory }?.let(roots::add)
            }
        }
        return roots
    }

    private fun walk(
        dir: File,
        existingPaths: Set<String>,
        out: MutableList<Track>,
        depth: Int,
    ) {
        if (depth > MAX_DEPTH) return
        val children = dir.listFiles() ?: return
        for (child in children) {
            if (child.isHidden) continue
            if (child.isDirectory) {
                walk(child, existingPaths, out, depth + 1)
            } else if (child.extension.lowercase() in AUDIO_EXTENSIONS &&
                child.length() > MIN_FILE_BYTES &&
                child.absolutePath !in existingPaths
            ) {
                readMetadata(child)?.let(out::add)
            }
        }
    }

    private fun readMetadata(file: File): Track? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val duration = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            if (duration <= 0) return null
            val fallbackName = file.nameWithoutExtension
            Track(
                // Negative ids keep file-system tracks from colliding with MediaStore ids.
                id = -file.absolutePath.hashCode().toLong(),
                title = MetadataFallback.resolveTitle(
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE),
                    fallbackName,
                ),
                artist = MetadataFallback.resolveArtist(
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST),
                ),
                album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                    .orEmpty(),
                durationMs = duration,
                uri = file.toURI().toString(),
                albumId = -1,
                sizeBytes = file.length(),
                path = file.absolutePath,
            )
        } catch (_: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    private companion object {
        const val MAX_DEPTH = 8
        const val MIN_FILE_BYTES = 64 * 1024L
        val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "aac", "ogg", "opus", "flac", "wav", "wma", "amr", "mp4a")
    }
}
