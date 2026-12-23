package com.rava.music.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rava.music.core.ui.components.AuroraBackground
import com.rava.music.core.ui.theme.Ink
import com.rava.music.ui.categories.CategoriesScreen
import com.rava.music.ui.library.LibraryScreen
import com.rava.music.ui.navigation.Routes
import com.rava.music.ui.navigation.TopLevelDestinations
import com.rava.music.ui.nowplaying.NowPlayingScreen
import com.rava.music.ui.playback.MiniPlayer
import com.rava.music.ui.playback.GlassNavBar
import com.rava.music.ui.queue.QueueScreen
import com.rava.music.ui.track.TrackActionSheet

@Composable
fun RavaApp() {
    val viewModel: RavaViewModel = viewModel(factory = RavaViewModelFactory)
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val categories by viewModel.categoriesState.collectAsStateWithLifecycle()
    val selectedTrack by viewModel.selectedTrack.collectAsStateWithLifecycle()

    var currentRoute by rememberSaveable { mutableStateOf(Routes.LIBRARY) }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }

    AuroraBackground {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    Column {
                        AnimatedVisibility(
                            visible = playbackState.hasTrack && !showNowPlaying,
                            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        ) {
                            MiniPlayer(
                                state = playbackState,
                                onTogglePlay = viewModel::togglePlayPause,
                                onNext = viewModel::next,
                                onOpen = { showNowPlaying = true },
                            )
                        }
                        AnimatedVisibility(
                            visible = !showNowPlaying,
                            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        ) {
                            GlassNavBar(
                                currentRoute = currentRoute,
                                onSelect = { currentRoute = it },
                            )
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
                ) {
                    AnimatedContent(
                        targetState = currentRoute,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "tabContent",
                    ) { route ->
                        when (route) {
                            Routes.LIBRARY -> LibraryScreen(viewModel = viewModel)
                            Routes.CATEGORIES -> CategoriesScreen(viewModel = viewModel)
                            Routes.QUEUE -> QueueScreen(viewModel = viewModel)
                        }
                    }
                }
            }

            // Now Playing slides up over everything, keeping the backdrop alive.
            AnimatedVisibility(
                visible = showNowPlaying,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
            ) {
                NowPlayingScreen(
                    viewModel = viewModel,
                    onBack = { showNowPlaying = false },
                )
            }

            // Track action sheet with quick delete.
            TrackActionSheet(
                track = selectedTrack,
                categories = categories,
                onDismiss = { viewModel.selectTrack(null) },
                onDelete = { viewModel.deleteTrack(it) },
                onAssign = { categoryId -> viewModel.assignSelectedTo(categoryId) },
            )
        }
    }
}
