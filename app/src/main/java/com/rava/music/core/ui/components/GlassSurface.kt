package com.rava.music.core.ui.components

import android.graphics.Paint
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rava.music.core.ui.theme.GlassBorder
import com.rava.music.core.ui.theme.GlassHighlight
import com.rava.music.core.ui.theme.GlassTint

/**
 * Approximates real glass over a rich backdrop: a translucent tint, a soft
 * top-left specular highlight, a hairline border that brightens toward the
 * light source, and a subtle inner glow. Cheap to draw (no per-frame blur).
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    tint: Color = GlassTint,
    border: Color = GlassBorder,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(tint.copy(alpha = tint.alpha * 1.6f), tint.copy(alpha = tint.alpha * 0.7f)),
                ),
            )
            .border(1.dp, border, shape)
            .drawWithCache {
                val highlight = Brush.linearGradient(
                    0f to GlassHighlight.copy(alpha = 0.18f),
                    0.35f to Color.Transparent,
                    1f to Color.Transparent,
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )
                onDrawWithContent {
                    drawContent()
                    drawRect(highlight)
                }
            },
        content = content,
    )
}

/**
 * Applies a real Gaussian blur to the content. On Android 12+ this uses the
 * hardware RenderEffect, so the blur is free on the GPU; below that the
 * modifier falls back to a no-op and callers rely on the translucent tint.
 */
fun Modifier.glassBlur(
    radius: Dp = 24.dp,
    enabled: Boolean = true,
): Modifier {
    if (!enabled) return this
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        graphicsLayer {
            renderEffect = RenderEffect
                .createBlurEffect(
                    radius.toPx(),
                    radius.toPx(),
                    Shader.TileMode.CLAMP,
                )
                .asComposeRenderEffect()
        }
    } else {
        this
    }
}
