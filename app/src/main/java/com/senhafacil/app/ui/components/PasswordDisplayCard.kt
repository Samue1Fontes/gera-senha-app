package com.senhafacil.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.senhafacil.app.R
import com.senhafacil.app.ui.theme.GeraSenhaThemeTokens
import com.senhafacil.app.ui.theme.PasswordTextStyle
import com.senhafacil.app.ui.util.pressScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PasswordDisplayCard(
    password: String,
    charset: String,
    generationId: Int,
    isCopied: Boolean,
    copyWaveTrigger: Int,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = GeraSenhaThemeTokens.extendedColors
    val interactionSource = remember { MutableInteractionSource() }
    val accentColor = MaterialTheme.colorScheme.primary
    val borderColor = if (isCopied) extendedColors.success else MaterialTheme.colorScheme.outline
    val hintColor = if (isCopied) extendedColors.success else MaterialTheme.colorScheme.onSurfaceVariant

    // Subtle slow breathing ambient aura inside the card
    val infiniteTransition = rememberInfiniteTransition(label = "CardAmbientGlow")
    val glowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowPhase"
    )

    // Expanding success ripple wave on copy
    val waveProgress = remember { Animatable(0f) }
    val waveAlpha = remember { Animatable(0f) }
    LaunchedEffect(copyWaveTrigger) {
        if (copyWaveTrigger > 0) {
            waveProgress.snapTo(0f)
            waveAlpha.snapTo(0.24f)
            launch {
                waveProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
                )
            }
            waveAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
            )
        }
    }

    // Smooth left-to-right cipher scramble decode when generating or changing mode
    var displayedPassword by remember { mutableStateOf(password) }
    LaunchedEffect(generationId, password) {
        if (generationId == 0 || charset.isEmpty() || password.isEmpty()) {
            displayedPassword = password
            return@LaunchedEffect
        }
        val frames = 11
        for (frame in 1..frames) {
            val lockedCount = (password.length * frame) / frames
            displayedPassword = buildString(password.length) {
                for (i in password.indices) {
                    if (i < lockedCount) {
                        append(password[i])
                    } else {
                        append(charset[(i * 7 + frame * 13 + generationId * 3) % charset.length])
                    }
                }
            }
            delay(36L)
        }
        displayedPassword = password
    }

    val copyA11yLabel = stringResource(R.string.copy_password_content_description)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 240.dp)
            .pressScale(interactionSource = interactionSource, pressedScale = 0.985f)
            .semantics {
                role = Role.Button
                contentDescription = copyA11yLabel
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onCopyClick
            ),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val auraAlpha = if (extendedColors.isDark) 0.11f else 0.06f
                val driftX = size.width * (0.38f + 0.24f * glowPhase)
                val driftY = size.height * (0.34f + 0.28f * (1f - glowPhase))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = auraAlpha), Color.Transparent),
                        center = Offset(driftX, driftY),
                        radius = size.minDimension * 0.85f
                    ),
                    center = Offset(driftX, driftY),
                    radius = size.minDimension * 0.85f
                )

                if (waveAlpha.value > 0.005f) {
                    val maxRadius = size.maxDimension * 0.82f
                    drawCircle(
                        color = extendedColors.success.copy(alpha = waveAlpha.value),
                        radius = maxRadius * waveProgress.value,
                        center = Offset(size.width / 2f, size.height / 2f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            ) {
                // Constant font size across all lengths (4..16), always large and centered.
                Text(
                    text = displayedPassword,
                    style = PasswordTextStyle.copy(
                        fontSize = 25.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                )

                AnimatedContent(
                    targetState = isCopied,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically { it / 3 })
                            .togetherWith(fadeOut(tween(140)) + slideOutVertically { -it / 3 })
                    },
                    label = "CopyHintTransition",
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) { copied ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (copied) R.drawable.ic_check else R.drawable.ic_copy
                            ),
                            contentDescription = null,
                            tint = hintColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                id = if (copied) R.string.password_copied else R.string.tap_to_copy
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = hintColor
                        )
                    }
                }
            }
        }
    }
}
