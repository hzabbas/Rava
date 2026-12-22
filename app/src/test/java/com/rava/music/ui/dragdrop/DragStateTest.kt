package com.rava.music.ui.dragdrop

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.rava.music.data.model.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DragStateTest {

    private val track = Track(
        id = 1,
        title = "Song",
        artist = "Artist",
        album = "Album",
        durationMs = 1000,
        uri = "content://track/1",
        albumId = 1,
        sizeBytes = 100,
    )

    private fun dragState(drops: MutableList<Pair<Track, Long?>>) = DragState { t, c -> drops += t to c }

    @Test
    fun `drop inside a target assigns that category`() {
        val drops = mutableListOf<Pair<Track, Long?>>()
        val state = dragState(drops)
        state.bindTargets { listOf(DropTargetBounds(42, Rect(0f, 0f, 100f, 100f))) }

        state.start(track, Offset(10f, 10f), Offset.Zero)
        state.updatePointer(Offset(50f, 50f))
        assertEquals(42L, state.hoveredCategoryId)
        state.drop()

        assertEquals(track to 42L, drops.single())
    }

    @Test
    fun `drop outside cancels the assignment`() {
        val drops = mutableListOf<Pair<Track, Long?>>()
        val state = dragState(drops)
        state.bindTargets { listOf(DropTargetBounds(42, Rect(0f, 0f, 100f, 100f))) }

        state.start(track, Offset(10f, 10f), Offset.Zero)
        state.updatePointer(Offset(500f, 500f))
        assertNull(state.hoveredCategoryId)
        state.drop()

        assertEquals(track to null, drops.single())
    }

    @Test
    fun `cancel leaves no pending drag and no drop`() {
        val drops = mutableListOf<Pair<Track, Long?>>()
        val state = dragState(drops)

        state.start(track, Offset.Zero, Offset.Zero)
        state.cancel()

        assertEquals(false, state.isDragging)
        assertEquals(0, drops.size)
    }
}
