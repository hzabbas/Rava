package com.rava.music.data.source

/**
 * Normalizes metadata coming from media files. MediaStore can return empty
 * strings or the literal "<unknown>" marker when a tag is missing; the UI
 * should instead see a sensible human-readable value.
 */
object MetadataFallback {

    const val UNKNOWN_ARTIST = "Unknown Artist"
    const val UNTITLED = "Untitled"

    private val unknownMarkers = setOf("<unknown>", "unknown", "", "null")

    fun resolveTitle(rawTitle: String?, trackId: Long): String =
        resolveTitle(rawTitle, "$UNTITLED $trackId")

    /** Uses [fallbackName] (usually the file name) when the tag is missing. */
    fun resolveTitle(rawTitle: String?, fallbackName: String): String {
        val title = rawTitle?.trim()
        return if (title.isNullOrEmpty() || title.lowercase() in unknownMarkers) {
            fallbackName.ifBlank { UNTITLED }
        } else {
            title
        }
    }

    fun resolveArtist(rawArtist: String?): String {
        val artist = rawArtist?.trim()
        return if (artist.isNullOrEmpty() || artist.lowercase() in unknownMarkers) {
            UNKNOWN_ARTIST
        } else {
            artist
        }
    }
}
