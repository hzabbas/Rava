package com.rava.music.ui.queue

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rava.music.core.util.formatDuration
import com.rava.music.data.model.Track
import com.rava.music.ui.artwork.TrackArtwork
import com.rava.music.ui.common.EmptyState
import com.rava.music.ui.common.dragHandle
import com.rava.music.ui.common.rememberDragReorderState

@Composable
fun QueueScreen(
    viewModel: QueueViewModel = viewModel(factory = QueueViewModelFactory),
) {
    val state by viewModel.playbackState.collectAsStateWithLifecycle()
    val queue = state.queue
    val listState = rememberLazyListState()
    val dragState = rememberDragReorderState(
        itemCount = queue.size,
        onMove = viewModel::moveItem,
        listState = listState,
    )
    val rowHeightPx = with(LocalDensity.current) { QueueRowHeight.toPx() }

    if (queue.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.QueueMusic,
            title = "Queue is empty",
            message = "Play something from your library and it will show up here.",
        )
        return
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(QueueRowSpacing),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Column(Modifier.padding(bottom = 12.dp)) {
                Text("Queue", style = MaterialTheme.typography.displaySmall)
                Text(
                    "Drag the handle to change what plays next.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        itemsIndexed(queue) { index, track ->
            QueueRow(
                track = track,
                isCurrent = index == state.currentIndex,
                isDragged = dragState.draggingIndex == index,
                onPlay = { viewModel.playAt(index) },
                onRemove = { viewModel.remove(index) },
                dragHandleModifier = Modifier.dragHandle(dragState, index, rowHeightPx),
            )
        }
    }
}

private val QueueRowHeight = 58.dp
private val QueueRowSpacing = 6.dp

@Composable
private fun QueueRow(
    track: Track,
    isCurrent: Boolean,
    isDragged: Boolean,
    onPlay: () -> Unit,
    onRemove: () -> Unit,
    dragHandleModifier: Modifier,
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                when {
                    isDragged -> MaterialTheme.colorScheme.surfaceVariant
                    isCurrent -> MaterialTheme.colorScheme.surfaceVariant
                    else -> MaterialTheme.colorScheme.surface
                },
            )
            .clickable(onClick = onPlay)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        if (isCurrent) {
            Icon(
                Icons.Rounded.GraphicEq,
                contentDescription = "Now playing",
                tint = accent,
                modifier = Modifier
                    .size(18.dp)
                    .padding(end = 2.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        TrackArtwork(track, Modifier.size(46.dp), cornerRadius = 8.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                track.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCurrent) accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                track.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            formatDuration(track.durationMs),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        IconButton(onClick = onRemove) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Remove from queue",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            Icons.Rounded.DragHandle,
            contentDescription = "Reorder",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = dragHandleModifier.size(32.dp),
        )
    }
}
