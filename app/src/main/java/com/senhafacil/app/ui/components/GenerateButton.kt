package com.senhafacil.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.senhafacil.app.R
import com.senhafacil.app.ui.theme.GeraSenhaThemeTokens
import com.senhafacil.app.ui.util.pressScale

@Composable
fun GenerateButton(
    shimmerTrigger: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = GeraSenhaThemeTokens.extendedColors
    val interactionSource = remember { MutableInteractionSource() }
    val shimmer = remember { Animatable(-0.5f) }

    LaunchedEffect(shimmerTrigger) {
        if (shimmerTrigger > 0) {
            shimmer.snapTo(-0.5f)
            shimmer.animateTo(
                targetValue = 1.5f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
            )
        }
    }

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = extendedColors.ctaContainer,
            contentColor = extendedColors.ctaContent
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .pressScale(interactionSource = interactionSource, pressedScale = 0.97f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp)),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            if (shimmer.value > -0.45f && shimmer.value < 1.45f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val x = size.width * shimmer.value
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            start = Offset(x - size.width * 0.22f, 0f),
                            end = Offset(x + size.width * 0.22f, size.height)
                        )
                    )
                }
            }

            Text(
                text = stringResource(R.string.generate_password_button),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
