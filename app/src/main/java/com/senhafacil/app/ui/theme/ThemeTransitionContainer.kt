package com.senhafacil.app.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer

private const val CROSSFADE_DURATION_MS = 460
private val SmoothCrossfadeEasing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

/**
 * GPU-accelerated crossfade wrapper for theme changes.
 *
 * On theme toggle:
 * 1. Captures the currently rendered frame into a hardware [GraphicsLayer] once.
 * 2. Switches [GeraSenhaTheme] underneath in a single recomposition pass.
 * 3. Smoothly fades the cached old-theme texture out purely on the GPU — zero
 *    per-frame recompositions, zero color-scheme swaps mid-animation, zero flash.
 */
@Composable
fun ThemeTransitionContainer(
    darkTheme: Boolean,
    content: @Composable (renderedDarkTheme: Boolean) -> Unit
) {
    val snapshotLayer = rememberGraphicsLayer()
    var renderedDarkTheme by remember { mutableStateOf(darkTheme) }
    var capturePending by remember { mutableStateOf(false) }
    var isFading by remember { mutableStateOf(false) }
    val fadeAlpha = remember { Animatable(0f) }

    LaunchedEffect(darkTheme) {
        if (darkTheme == renderedDarkTheme) return@LaunchedEffect

        // Reset alpha before capturing so subsequent toggles never draw a transparent snapshot.
        snapshotLayer.alpha = 1f
        capturePending = true
        withFrameNanos { }

        renderedDarkTheme = darkTheme
        isFading = true
        fadeAlpha.snapTo(1f)
        fadeAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(
                durationMillis = CROSSFADE_DURATION_MS,
                easing = SmoothCrossfadeEasing
            )
        )
        isFading = false
        snapshotLayer.alpha = 1f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithContent {
                if (capturePending) {
                    snapshotLayer.alpha = 1f
                    snapshotLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    capturePending = false
                    drawContent()
                    drawLayer(snapshotLayer)
                } else {
                    drawContent()
                    if (isFading && fadeAlpha.value > 0.004f) {
                        snapshotLayer.alpha = fadeAlpha.value
                        drawLayer(snapshotLayer)
                    }
                }
            }
    ) {
        GeraSenhaTheme(darkTheme = renderedDarkTheme) {
            content(renderedDarkTheme)
        }
    }
}
