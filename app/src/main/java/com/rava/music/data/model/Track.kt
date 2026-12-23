package com.rava.music.data.model

/**
 * One audio file discovered on the device.
 *
 * [title] and [artist] are already resolved: they come from file metadata when
 * present and fall back to a readable file name otherwise, so the UI never has
 * to deal with empty strings. [path] is the file-system path when known; it is
 * used to merge MediaStore rows with files found by a direct scan.
 */
data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: String,
    val albumId: Long,
    val sizeBytes: Long,
    val path: String? = null,
) {
    /** Stable hue for generated covers when there is no embedded artwork. */
    val coverSeed: Int
        get() = (albumId shl 8 xor id).toInt()

    /** Identity used for de-duplication and keys: the path when known. */
    val identity: String
        get() = path ?: uri
}
