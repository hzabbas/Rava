package com.rava.music.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackIdentityTest {

    private fun track(id: Long, path: String?) = Track(
        id = id,
        title = "Title",
        artist = "Artist",
        album = "Album",
        durationMs = 1000,
        uri = "content://media/external/audio/media/$id",
        albumId = 1,
        sizeBytes = 100,
        path = path,
    )

    @Test
    fun `tracks with the same path share an identity`() {
        assertEquals(track(1, "/music/a.mp3").identity, track(2, "/music/a.mp3").identity)
    }

    @Test
    fun `tracks without a path fall back to the uri`() {
        val t = track(5, null)
        assertEquals(t.uri, t.identity)
    }

    @Test
    fun `different paths are distinct`() {
        assertEquals(
            false,
            track(1, "/music/a.mp3").identity == track(1, "/music/b.mp3").identity,
        )
    }
}
