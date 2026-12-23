package com.rava.music.ui.nowplaying

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rava.music.core.ui.components.AuroraBackground
import com.rava.music.core.ui.components.GlassIconButton
import com.rava.music.core.util.formatDuration
import com.rava.music.playback.RepeatMode
import com.rava.music.ui.RavaViewModel
import com.rava.music.ui.artwork.TrackArtwork
import com.rava.music.ui.common.EmptyState

@Composable
fun NowPlayingScreen(viewModel: RavaViewModel, onBack: () -> Unit) {
    val state by viewModel.playbackState.collectAsStateWithLifecycle()
    val track = state.currentTrack

    AuroraBackground(Modifier.fillMaxSize()) {
        if (track == null) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.statusBarsPadding().padding(8.dp)) {
                    GlassIconButton(onClick = onBack) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Back")
                    }
                }
                EmptyState(
                    icon = Icons.Rounded.MusicOff,
                    title = "Nothing playing",
                    message = "Pick a track from your library to start.",
                )
            }
            return@AuroraBackground
        }

        var dragPosition by remember { mutableStateOf<Float?>(null) }
        val displayedPosition = dragPosition ?: state.positionMs.toFloat()
        val progress = if (state.durationMs > 0) {
            (displayedPosition / state.durationMs).coerceIn(0f, 1f)
        } else {
            0f
        }
        val artworkScale by animateFloatAsState(
            targetValue = if (state.isPlaying) 1f else 0.94f,
            label = "artworkScale",
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            ) {
                GlassIconButton(onClick = onBack, size = 44.dp) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Back")
                }
                Text(
                    "Now Playing",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.size(44.dp))
            }

            Spacer(Modifier.weight(0.55f))
            TrackArtwork(
                track = track,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .graphicsLayer {
                        scaleX = artworkScale
                        scaleY = artworkScale
                    },
                cornerRadius = 28.dp,
            )
            Spacer(Modifier.height(28.dp))

            Text(
                track.title,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                track.artist,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(20.dp))
            Slider(
                value = progress,
                onValueChange = { dragPosition = it * state.durationMs },
                onValueChangeFinished = {
                    dragPosition?.let { viewModel.seekTo(it.toLong()) }
                    dragPosition = null
                },
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = Color.White.copy(alpha = 0.16f),
                ),
            )
            Row(Modifier.fillMaxWidth()) {
                Text(
                    formatDuration(displayedPosition.toLong()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    formatDuration(state.durationMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.weight(0.45f))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth(),
            ) {
                GlassIconButton(onClick = viewModel::toggleShuffle, size = 44.dp) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (state.shuffle) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                GlassIconButton(onClick = viewModel::previous, size = 52.dp) {
                    Icon(
                        Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        modifier = Modifier.size(30.dp),
                    )
                }
                GlassIconButton(
                    onClick = viewModel::togglePlayPause,
                    size = 76.dp,
                ) {
                    Icon(
                        if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp),
                    )
                }
                GlassIconButton(onClick = viewModel::next, size = 52.dp) {
                    Icon(
                        Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        modifier = Modifier.size(30.dp),
                    )
                }
                GlassIconButton(onClick = viewModel::cycleRepeat, size = 44.dp) {
                    Icon(
                        if (state.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne
                        else Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        tint = if (state.repeatMode != RepeatMode.OFF) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
