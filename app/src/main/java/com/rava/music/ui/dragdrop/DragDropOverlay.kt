package com.rava.music.ui.dragdrop

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.rava.music.domain.model.Category
import com.rava.music.ui.artwork.TrackArtwork
import com.rava.music.ui.categories.categoryIcon
import kotlin.math.roundToInt

/**
 * Full-screen drag layer drawn above the app content. While a track is lifted
 * it blurs everything behind it, animates the category targets in and draws
 * the floating track card under the finger.
 */
@Composable
fun DragDropOverlay(
    dragState: DragState,
    categories: List<Category>,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        content()

        AnimatedVisibility(
            visible = dragState.isDragging,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .blur(18.dp),
            )
        }

        AnimatedVisibility(
            visible = dragState.isDragging,
            enter = fadeIn(tween(200, delayMillis = 60)) + scaleIn(initialScale = 0.92f),
            exit = fadeOut(tween(140)),
        ) {
            CategoryTargets(dragState = dragState, categories = categories)
        }

        dragState.track?.let { track ->
            FloatingTrack(track = track, dragState = dragState)
        }
    }
}

@Composable
private fun CategoryTargets(
    dragState: DragState,
    categories: List<Category>,
) {
    val targetBounds = remember { mutableStateMapOf<Long, Rect>() }
    dragState.bindTargets {
        targetBounds.map { (id, rect) -> DropTargetBounds(id, rect) }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(32.dp))
        Text(
            "Drop into a category",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        categories.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { category ->
                    val hovered = dragState.hoveredCategoryId == category.id
                    val scale by animateFloatAsState(
                        targetValue = if (hovered) 1.06f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "targetScale",
                    )
                    CategoryTarget(
                        category = category,
                        hovered = hovered,
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .onGloballyPositioned { coords ->
                                val origin = coords.localToWindow(Offset.Zero)
                                targetBounds[category.id] = Rect(
                                    origin,
                                    origin + Offset(
                                        coords.size.width.toFloat(),
                                        coords.size.height.toFloat(),
                                    ),
                                )
                            },
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CategoryTarget(
    category: Category,
    hovered: Boolean,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (hovered) category.color else Color.White.copy(alpha = 0.18f)
    val bg = if (hovered) category.color.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.08f)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(if (hovered) 2.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(category.color.copy(alpha = 0.25f)),
        ) {
            Icon(
                categoryIcon(category.iconKey),
                contentDescription = null,
                tint = category.color,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            category.name,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FloatingTrack(
    track: com.rava.music.data.model.Track,
    dragState: DragState,
) {
    // Pointer coordinates are in window space; the overlay is laid out below
    // the system bars, so shift by the top inset to draw in the right place.
    val topInset = with(LocalDensity.current) {
        WindowInsets.statusBars.getTop(this).toDp()
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (dragState.pointer.x - dragState.grabOffset.x).roundToInt(),
                    y = (dragState.pointer.y - dragState.grabOffset.y - topInset.toPx()).roundToInt(),
                )
            }
            .width(240.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(10.dp),
    ) {
        TrackArtwork(track, Modifier.size(44.dp), cornerRadius = 8.dp)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                track.title,
                style = MaterialTheme.typography.titleMedium,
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
    }
}
