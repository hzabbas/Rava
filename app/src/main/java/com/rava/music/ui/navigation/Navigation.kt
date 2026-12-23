package com.rava.music.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
    const val LIBRARY = "library"
    const val CATEGORIES = "categories"
    const val QUEUE = "queue"
    const val NOW_PLAYING = "now_playing"
}

sealed class Destination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Library : Destination(Routes.LIBRARY, "Library", Icons.Outlined.LibraryMusic)
    data object Categories : Destination(Routes.CATEGORIES, "Categories", Icons.Outlined.Category)
    data object Queue : Destination(Routes.QUEUE, "Queue", Icons.AutoMirrored.Outlined.QueueMusic)
}

val TopLevelDestinations = listOf(
    Destination.Library,
    Destination.Categories,
    Destination.Queue,
)
