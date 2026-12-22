package com.rava.music.ui.common

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Minimal drag-reorder state for a LazyColumn. Rows move one step each time
 * the drag crosses a row boundary, so the list and the player stay in sync.
 */
class DragReorderState(
    itemCount: Int,
    private val onMove: (from: Int, to: Int) -> Unit,
) {
    var draggingIndex by mutableIntStateOf(-1)
        private set
    var accumulatedDrag by mutableStateOf(0f)
        private set
    var itemCount by mutableIntStateOf(itemCount)

    fun start(index: Int) {
        draggingIndex = index
        accumulatedDrag = 0f
    }

    /** Applies a drag delta in pixels and moves the item across rows as needed. */
    fun drag(deltaY: Float, rowHeightPx: Float) {
        if (draggingIndex < 0 || rowHeightPx <= 0f) return
        accumulatedDrag += deltaY
        while (accumulatedDrag > rowHeightPx / 2 && draggingIndex < itemCount - 1) {
            onMove(draggingIndex, draggingIndex + 1)
            draggingIndex += 1
            accumulatedDrag -= rowHeightPx
        }
        while (accumulatedDrag < -rowHeightPx / 2 && draggingIndex > 0) {
            onMove(draggingIndex, draggingIndex - 1)
            draggingIndex -= 1
            accumulatedDrag += rowHeightPx
        }
    }

    fun end() {
        draggingIndex = -1
        accumulatedDrag = 0f
    }
}

@Composable
fun rememberDragReorderState(
    itemCount: Int,
    onMove: (from: Int, to: Int) -> Unit,
    listState: LazyListState,
): DragReorderState {
    val state = remember { DragReorderState(itemCount, onMove) }
    state.itemCount = itemCount
    return state
}

/** Pointer modifier for a drag handle: starts a reorder and feeds deltas in. */
@Composable
fun Modifier.dragHandle(
    state: DragReorderState,
    index: Int,
    rowHeightPx: Float,
): Modifier {
    val haptics = LocalHapticFeedback.current
    return pointerInput(index) {
        detectDragGestures(
            onDragStart = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                state.start(index)
            },
            onDrag = { change, dragAmount ->
                change.consume()
                state.drag(dragAmount.y, rowHeightPx)
            },
            onDragEnd = { state.end() },
            onDragCancel = { state.end() },
        )
    }
}
