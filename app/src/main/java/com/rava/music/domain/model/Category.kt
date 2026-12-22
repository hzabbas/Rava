package com.rava.music.domain.model

import androidx.compose.ui.graphics.Color

/** A user-defined playlist bucket, rendered as a colored, iconic target. */
data class Category(
    val id: Long,
    val name: String,
    val color: Color,
    val iconKey: String,
    val position: Int,
    val trackCount: Int = 0,
)

/** Icons selectable for a category, keyed by a stable string stored in Room. */
object CategoryIcons {
    const val CHILL = "chill"
    const val DRIVE = "drive"
    const val WORKOUT = "workout"
    const val FOCUS = "focus"
    const val SAD = "sad"
    const val PARTY = "party"
    const val HEART = "heart"
    const val STAR = "star"
    const val MOON = "moon"
    const val SUN = "sun"

    val all: List<String> = listOf(
        CHILL, DRIVE, WORKOUT, FOCUS, SAD, PARTY, HEART, STAR, MOON, SUN,
    )
}

/** Palette offered when picking a category color. */
object CategoryColors {
    val all: List<Color> = listOf(
        Color(0xFF38BDF8), // sky
        Color(0xFFFB923C), // orange
        Color(0xFFF43F5E), // rose
        Color(0xFFA78BFA), // violet
        Color(0xFF64748B), // slate
        Color(0xFFF472B6), // pink
        Color(0xFF34D399), // emerald
        Color(0xFFFBBF24), // amber
        Color(0xFF22D3EE), // cyan
        Color(0xFFEF4444), // red
    )
}
