package com.senhafacil.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.senhafacil.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

private val BrandOrange = Color(0xFFE85D04)
private val BrandOrangeMid = Color(0xFF943F0E)
private val BrandObsidian = Color(0xFF1B161E)
private val BrandVioletMid = Color(0xFF493275)
private val BrandViolet = Color(0xFF8B5CF6)

/**
 * Calm, choreographed launch splash matching the final Gera Senha identity
 * (orange -> magenta -> violet gradient + crisp flat-ended white 6-arm asterisk):
 * 1. The crisp white asterisk pops in smoothly with spring physics and rotates 60° into symmetry lock.
 * 2. "Gera Senha" glides upward from a typographic mask while the tagline decodes like a cipher.
 * 3. A silky 650ms circular iris wipe reveals the live screen underneath.
 */
@Composable
fun SplashOverlay(
    isDarkTheme: Boolean,
    onRevealStart: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val asteriskScale = remember { Animatable(0f) }
    val asteriskRotation = remember { Animatable(-60f) }
    val titleProgress = remember { Animatable(0f) }
    val irisReveal = remember { Animatable(0f) }

    val targetTagline = stringResource(R.string.splash_tagline)
    var displayedTagline by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        // Beat 1: Crisp white asterisk springs in and rotates 60° into symmetry lock
        delay(80L)
        launch {
            asteriskScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.58f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        asteriskRotation.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
        )

        // Beat 2: Wordmark glides up from mask + calm cipher tagline decode
        delay(100L)
        launch {
            titleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing)
            )
        }
        val cipherPool = "*#09aZ•◆"
        val steps = 12
        for (step in 1..steps) {
            val lockedCount = (targetTagline.length * step) / steps
            displayedTagline = buildString {
                for (i in targetTagline.indices) {
                    append(
                        when {
                            targetTagline[i] == ' ' -> ' '
                            i < lockedCount -> targetTagline[i]
                            else -> cipherPool[(i + step * 3) % cipherPool.length]
                        }
                    )
                }
            }
            delay(44L)
        }
        displayedTagline = targetTagline

        // Calm confident pause before opening
        delay(420L)

        // Beat 3: Silky circular iris wipe into the live screen
        onRevealStart()
        irisReveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            },
        contentAlignment = Alignment.Center
    ) {
        // Signature full-bleed Azimov Orange -> Obsidian -> Violet diagonal gradient stage
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to BrandOrange,
                        0.22f to BrandOrangeMid,
                        0.50f to BrandObsidian,
                        0.78f to BrandVioletMid,
                        1.0f to BrandViolet
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                val fadeOut = (1f - (irisReveal.value * 2.1f)).coerceIn(0f, 1f)
                alpha = fadeOut
                val lift = 1f + irisReveal.value * 0.07f
                scaleX = lift
                scaleY = lift
            }
        ) {
            // Animated flat-ended rounded-corner white 6-arm asterisk
            Canvas(
                modifier = Modifier
                    .size(116.dp)
                    .graphicsLayer {
                        scaleX = asteriskScale.value
                        scaleY = asteriskScale.value
                    }
            ) {
                val w = size.width
                val h = size.height
                val barW = w * 0.165f
                val barH = h * 0.90f
                val radius = barW * 0.18f
                val pivot = Offset(w / 2f, h / 2f)

                rotate(degrees = asteriskRotation.value, pivot = pivot) {
                    for (deg in floatArrayOf(0f, 60f, 120f)) {
                        rotate(degrees = deg, pivot = pivot) {
                            drawRoundRect(
                                color = Color.White,
                                topLeft = Offset((w - barW) / 2f, (h - barH) / 2f),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(radius, radius)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Box(
                modifier = Modifier.clipToBounds(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 31.sp,
                    letterSpacing = (-0.8).sp,
                    color = Color.White,
                    modifier = Modifier.graphicsLayer {
                        translationY = (1f - titleProgress.value) * 44f
                        alpha = titleProgress.value
                    }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = displayedTagline,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                letterSpacing = 1.4.sp,
                color = Color.White.copy(alpha = 0.86f * titleProgress.value)
            )
        }

        if (irisReveal.value > 0.001f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxRadius = hypot(size.width, size.height) * 0.68f
                val eased = irisReveal.value * irisReveal.value
                drawCircle(
                    color = Color.Black,
                    radius = maxRadius * eased,
                    center = Offset(size.width / 2f, size.height * 0.45f),
                    blendMode = BlendMode.Clear
                )
            }
        }
    }
}
