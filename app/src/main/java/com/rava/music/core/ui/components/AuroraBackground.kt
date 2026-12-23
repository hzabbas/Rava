package com.rava.music.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.rava.music.core.ui.theme.AuroraAmber
import com.rava.music.core.ui.theme.AuroraRose
import com.rava.music.core.ui.theme.AuroraTeal
import com.rava.music.core.ui.theme.AuroraViolet
import com.rava.music.core.ui.theme.Ink

/**
 * Ambient backdrop: deep ink with soft radial color fields. Everything glass
 * sits on top of this, which is what makes the translucency readable.
 * [accent] tints the main field (e.g. the current category color).
 */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Ink)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf((accent ?: AuroraAmber).copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                        radius = size.minDimension * 0.75f,
                    ),
                    radius = size.minDimension * 0.75f,
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(AuroraViolet.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.45f),
                        radius = size.minDimension * 0.8f,
                    ),
                    radius = size.minDimension * 0.8f,
                    center = Offset(size.width * 0.08f, size.height * 0.45f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(AuroraTeal.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.7f, size.height * 0.95f),
                        radius = size.minDimension * 0.7f,
                    ),
                    radius = size.minDimension * 0.7f,
                    center = Offset(size.width * 0.7f, size.height * 0.95f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(AuroraRose.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.2f, size.height * 0.9f),
                        radius = size.minDimension * 0.55f,
                    ),
                    radius = size.minDimension * 0.55f,
                    center = Offset(size.width * 0.2f, size.height * 0.9f),
                )
            },
    ) {
        content()
    }
}
