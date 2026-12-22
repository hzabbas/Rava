package com.rava.music.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rava.music.ui.categories.CategoriesScreen
import com.rava.music.ui.library.LibraryScreen
import com.rava.music.ui.navigation.Routes
import com.rava.music.ui.navigation.TopLevelDestinations
import com.rava.music.ui.nowplaying.NowPlayingScreen
import com.rava.music.ui.nowplaying.NowPlayingViewModel
import com.rava.music.ui.nowplaying.NowPlayingViewModelFactory
import com.rava.music.ui.playback.MiniPlayer
import com.rava.music.ui.queue.QueueScreen

@Composable
fun RavaApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val playbackViewModel: NowPlayingViewModel =
        viewModel(factory = NowPlayingViewModelFactory)
    val playbackState by playbackViewModel.playbackState.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            if (currentRoute != Routes.NOW_PLAYING) {
                Column {
                    MiniPlayer(
                        state = playbackState,
                        onTogglePlay = playbackViewModel::togglePlayPause,
                        onNext = playbackViewModel::next,
                        onOpen = { navController.navigateSingleTop(Routes.NOW_PLAYING) },
                    )
                    NavigationBar(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface) {
                        TopLevelDestinations.forEach { destination ->
                            NavigationBarItem(
                                selected = currentRoute == destination.route,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(destination.icon, contentDescription = destination.label) },
                                label = { Text(destination.label) },
                                colors = NavigationBarItemDefaults.colors(),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LIBRARY,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            composable(Routes.LIBRARY) {
                LibraryScreen()
            }
            composable(Routes.CATEGORIES) {
                CategoriesScreen()
            }
            composable(Routes.QUEUE) {
                QueueScreen()
            }
            composable(Routes.NOW_PLAYING) {
                NowPlayingScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun NavHostController.navigateSingleTop(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}
