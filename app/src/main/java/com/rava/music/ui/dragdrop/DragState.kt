package com.rava.music.ui.dragdrop

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import com.rava.music.data.model.Track

/** Window-space geometry of one drop target. */
data class DropTargetBounds(val categoryId: Long, val bounds: Rect)

/**
 * State of an in-flight drag. All coordinates are window-space, which is the
 * only space shared by the drag source, the drop targets and the overlay.
 */
class DragState(private val onDrop: (Track, Long?) -> Unit) {
    var track: Track? by mutableStateOf(null)
        private set
    var pointer: Offset by mutableStateOf(Offset.Zero)
        private set
    var hoveredCategoryId: Long? by mutableStateOf(null)
        private set
    var grabOffset: Offset by mutableStateOf(Offset.Zero)
        private set

    private var targets: () -> List<DropTargetBounds> = { emptyList() }

    val isDragging: Boolean get() = track != null

    fun start(track: Track, pointer: Offset, grabOffset: Offset) {
        this.track = track
        this.pointer = pointer
        this.grabOffset = grabOffset
        hoveredCategoryId = null
    }

    fun updatePointer(newPointer: Offset) {
        pointer = newPointer
        hoveredCategoryId = hitsTarget(newPointer)
    }

    fun drop() {
        val dropped = track ?: return
        val categoryId = hitsTarget(pointer)
        track = null
        hoveredCategoryId = null
        onDrop(dropped, categoryId)
    }

    private fun hitsTarget(at: Offset): Long? =
        targets().firstOrNull { it.bounds.contains(at) }?.categoryId

    fun cancel() {
        track = null
        hoveredCategoryId = null
    }

    fun bindTargets(source: () -> List<DropTargetBounds>) {
        targets = source
    }
}

/**
 * Makes the composable a drag source. After a long press, [content] receives
 * `isDragging = true` and the item is handed to [dragState], which the overlay
 * draws under the finger.
 */
@Composable
fun CategoryDragSource(
    track: Track,
    dragState: DragState,
    content: @Composable (isDragging: Boolean) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var itemOrigin by remember(track.id) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .onGloballyPositioned { coords -> itemOrigin = coords.localToWindow(Offset.Zero) }
            .pointerInput(track.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { localStart ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        dragState.start(track, itemOrigin + localStart, localStart)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        dragState.updatePointer(itemOrigin + change.position)
                    },
                    onDragEnd = { dragState.drop() },
                    onDragCancel = { dragState.cancel() },
                )
            },
    ) {
        content(dragState.track?.id == track.id)
    }
}
