package com.rava.music.ui.categories

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.rava.music.domain.model.CategoryIcons

/** Maps the stable icon keys stored in Room to Compose vectors. */
fun categoryIcon(key: String): ImageVector = when (key) {
    CategoryIcons.CHILL -> Icons.Rounded.NightsStay
    CategoryIcons.DRIVE -> Icons.Rounded.DirectionsCar
    CategoryIcons.WORKOUT -> Icons.Rounded.FitnessCenter
    CategoryIcons.FOCUS -> Icons.Rounded.Psychology
    CategoryIcons.SAD -> Icons.Rounded.SentimentDissatisfied
    CategoryIcons.PARTY -> Icons.Rounded.Celebration
    CategoryIcons.HEART -> Icons.Rounded.Favorite
    CategoryIcons.STAR -> Icons.Rounded.Star
    CategoryIcons.MOON -> Icons.Rounded.Bedtime
    CategoryIcons.SUN -> Icons.Rounded.WbSunny
    else -> Icons.Rounded.Bolt
}
