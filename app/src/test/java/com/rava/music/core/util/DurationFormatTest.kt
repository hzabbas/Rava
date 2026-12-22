package com.rava.music.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatTest {

    @Test
    fun `formats minutes and seconds`() {
        assertEquals("3:05", formatDuration(185_000))
    }

    @Test
    fun `pads seconds`() {
        assertEquals("0:07", formatDuration(7_400))
    }

    @Test
    fun `formats hours`() {
        assertEquals("1:02:03", formatDuration(3_723_000))
    }

    @Test
    fun `clamps negative input`() {
        assertEquals("0:00", formatDuration(-50))
    }
}
