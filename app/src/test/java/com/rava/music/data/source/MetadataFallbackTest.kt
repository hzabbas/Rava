package com.rava.music.data.source

import org.junit.Assert.assertEquals
import org.junit.Test

class MetadataFallbackTest {

    @Test
    fun `title keeps real metadata`() {
        assertEquals("Bloodline", MetadataFallback.resolveTitle("Bloodline", 1L))
    }

    @Test
    fun `title falls back for unknown marker`() {
        assertEquals("Untitled 7", MetadataFallback.resolveTitle("<unknown>", 7L))
    }

    @Test
    fun `title falls back for blank`() {
        assertEquals("Untitled 3", MetadataFallback.resolveTitle("   ", 3L))
    }

    @Test
    fun `persian title is preserved`() {
        val title = "\u0628\u0627\u0631\u0627\u0646"
        assertEquals(title, MetadataFallback.resolveTitle(title, 1L))
    }

    @Test
    fun `artist falls back for unknown marker`() {
        assertEquals(MetadataFallback.UNKNOWN_ARTIST, MetadataFallback.resolveArtist("<unknown>"))
    }

    @Test
    fun `artist falls back for null`() {
        assertEquals(MetadataFallback.UNKNOWN_ARTIST, MetadataFallback.resolveArtist(null))
    }

    @Test
    fun `persian artist is preserved`() {
        val artist = "\u0645\u062d\u0645\u062f\u0631\u0636\u0627"
        assertEquals(artist, MetadataFallback.resolveArtist(artist))
    }
}
