package com.rava.music.ui.common

import org.junit.Assert.assertEquals
import org.junit.Test

class DragReorderStateTest {

    @Test
    fun `dragging down half a row moves the item down once`() {
        val moves = mutableListOf<Pair<Int, Int>>()
        val state = DragReorderState(itemCount = 5) { from, to -> moves += from to to }

        state.start(1)
        state.drag(deltaY = 60f, rowHeightPx = 100f)

        assertEquals(listOf(1 to 2), moves)
        assertEquals(2, state.draggingIndex)
    }

    @Test
    fun `dragging up moves the item up`() {
        val moves = mutableListOf<Pair<Int, Int>>()
        val state = DragReorderState(itemCount = 5) { from, to -> moves += from to to }

        state.start(3)
        state.drag(deltaY = -55f, rowHeightPx = 100f)

        assertEquals(listOf(3 to 2), moves)
        assertEquals(2, state.draggingIndex)
    }

    @Test
    fun `item cannot move below the first row`() {
        val moves = mutableListOf<Pair<Int, Int>>()
        val state = DragReorderState(itemCount = 3) { from, to -> moves += from to to }

        state.start(0)
        state.drag(deltaY = -500f, rowHeightPx = 100f)

        assertEquals(emptyList<Pair<Int, Int>>(), moves)
        assertEquals(0, state.draggingIndex)
    }

    @Test
    fun `item cannot move past the last row`() {
        val moves = mutableListOf<Pair<Int, Int>>()
        val state = DragReorderState(itemCount = 3) { from, to -> moves += from to to }

        state.start(2)
        state.drag(deltaY = 500f, rowHeightPx = 100f)

        assertEquals(emptyList<Pair<Int, Int>>(), moves)
        assertEquals(2, state.draggingIndex)
    }

    @Test
    fun `end resets the drag`() {
        val state = DragReorderState(itemCount = 3) { _, _ -> }

        state.start(1)
        state.end()

        assertEquals(-1, state.draggingIndex)
    }
}
