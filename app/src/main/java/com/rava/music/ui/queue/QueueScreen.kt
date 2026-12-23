package com.rava.music.ui.queue

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rava.music.core.ui.components.GlassSurface
import com.rava.music.core.util.formatDuration
import com.rava.music.data.model.Track
import com.rava.music.ui.RavaViewModel
import com.rava.music.ui.artwork.TrackArtwork
import com.rava.music.ui.common.EmptyState
import com.rava.music.ui.common.dragHandle
import com.rava.music.ui.common.rememberDragReorderState

@Composable
fun QueueScreen(viewModel: RavaViewModel) {
    val state by viewModel.playbackState.collectAsStateWithLifecycle()
    val queue = state.queue
    val listState = rememberLazyListState()
    val dragState = rememberDragReorderState(
        itemCount = queue.size,
        onMove = viewModel::moveQueueItem,
        listState = listState,
    )
    val rowHeightPx = with(LocalDensity.current) { QueueRowHeight.toPx() }

    if (queue.isEmpty()) {
        EmptyState(
            icon = Icons.AutoMirrored.Rounded.QueueMusic,
            title = "Queue is empty",
            message = "Play something from your library and it will show up here.",
        )
        return
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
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
                onPlay = { viewModel.playQueueItem(index) },
                onRemove = { viewModel.removeQueueItem(index) },
                modifier = Modifier.dragHandle(dragState, index, rowHeightPx),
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
    modifier: Modifier = Modifier,
) {
    val accent = MaterialTheme.colorScheme.primary
    val elevation by animateFloatAsState(
        targetValue = if (isDragged) 1.03f else 1f,
        label = "queueRowScale",
    )
    GlassSurface(
        cornerRadius = 16.dp,
        tint = when {
            isCurrent -> accent.copy(alpha = 0.14f)
            isDragged -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else -> androidx.compose.ui.graphics.Color(0x0DFFFFFF)
        },
        border = if (isCurrent) accent.copy(alpha = 0.35f)
        else com.rava.music.core.ui.theme.GlassBorderSoft,
        modifier = Modifier
            .fillMaxWidth()
            .scale(elevation)
            .clickable(onClick = onPlay),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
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
            TrackArtwork(track, Modifier.size(46.dp), cornerRadius = 10.dp)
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
                modifier = modifier.size(32.dp),
            )
        }
    }
}
