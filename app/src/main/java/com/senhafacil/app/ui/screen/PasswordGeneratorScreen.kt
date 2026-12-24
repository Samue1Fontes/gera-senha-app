package com.senhafacil.app.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.senhafacil.app.R
import com.senhafacil.app.domain.model.PasswordOption
import com.senhafacil.app.ui.components.GenerateButton
import com.senhafacil.app.ui.components.PasswordDisplayCard
import com.senhafacil.app.ui.components.PasswordLengthSlider
import com.senhafacil.app.ui.components.PasswordOptionSelector
import com.senhafacil.app.ui.components.SplashOverlay
import com.senhafacil.app.ui.state.PasswordUiState
import com.senhafacil.app.ui.theme.GeraSenhaTheme
import com.senhafacil.app.ui.util.copyPasswordSecurely
import com.senhafacil.app.ui.util.pressScale
import com.senhafacil.app.ui.viewmodel.PasswordViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val COPIED_FEEDBACK_DURATION_MS = 2000L

@Composable
fun PasswordGeneratorRoute(
    viewModel: PasswordViewModel,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val clipLabel = stringResource(R.string.clip_label_password)
    val copiedMessage = stringResource(R.string.password_copied_snackbar)
    val systemThemeMessage = stringResource(R.string.following_system_theme)

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var revealMain by rememberSaveable { mutableStateOf(false) }
    var generationId by remember { mutableIntStateOf(0) }
    var copyWaveTrigger by remember { mutableIntStateOf(0) }
    var shimmerTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(uiState.isCopied) {
        if (uiState.isCopied) {
            delay(COPIED_FEEDBACK_DURATION_MS)
            viewModel.clearCopiedFeedback()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        PasswordGeneratorScreen(
            uiState = uiState,
            isDarkTheme = isDarkTheme,
            revealMain = revealMain || !showSplash,
            generationId = generationId,
            copyWaveTrigger = copyWaveTrigger,
            shimmerTrigger = shimmerTrigger,
            snackbarHostState = snackbarHostState,
            onOptionSelected = { option ->
                if (option != uiState.selectedOption) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    generationId++
                }
                viewModel.selectOption(option)
            },
            onLengthChange = { newLength ->
                if (newLength != uiState.length) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                viewModel.updateLength(newLength)
            },
            onGenerateClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                generationId++
                shimmerTrigger++
                viewModel.generatePassword()
            },
            onCopyClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                copyPasswordSecurely(
                    context = context,
                    label = clipLabel,
                    password = uiState.generatedPassword
                )
                copyWaveTrigger++
                viewModel.markCopied()
                coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = copiedMessage,
                        duration = SnackbarDuration.Short
                    )
                }
            },
            onThemeToggleClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.toggleTheme(currentlyDark = isDarkTheme)
            },
            onThemeToggleLongClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.followSystemTheme()
                coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = systemThemeMessage,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        )

        if (showSplash) {
            SplashOverlay(
                isDarkTheme = isDarkTheme,
                onRevealStart = {
                    revealMain = true
                    generationId++
                },
                onFinished = { showSplash = false }
            )
        }
    }
}

@Composable
fun PasswordGeneratorScreen(
    uiState: PasswordUiState,
    isDarkTheme: Boolean,
    revealMain: Boolean,
    generationId: Int,
    copyWaveTrigger: Int,
    shimmerTrigger: Int,
    snackbarHostState: SnackbarHostState,
    onOptionSelected: (PasswordOption) -> Unit,
    onLengthChange: (Int) -> Unit,
    onGenerateClick: () -> Unit,
    onCopyClick: () -> Unit,
    onThemeToggleClick: () -> Unit,
    onThemeToggleLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentScale by animateFloatAsState(
        targetValue = if (revealMain) 1f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "MainContentScale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (revealMain) 1f else 0.85f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "MainContentAlpha"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(14.dp),
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .graphicsLayer {
                    scaleX = contentScale
                    scaleY = contentScale
                    alpha = contentAlpha
                },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TopHeaderBar(
                    isDarkTheme = isDarkTheme,
                    onThemeToggleClick = onThemeToggleClick,
                    onThemeToggleLongClick = onThemeToggleLongClick
                )

                Spacer(modifier = Modifier.height(18.dp))

                PasswordDisplayCard(
                    password = uiState.generatedPassword,
                    charset = uiState.selectedOption.charset,
                    generationId = generationId,
                    isCopied = uiState.isCopied,
                    copyWaveTrigger = copyWaveTrigger,
                    onCopyClick = onCopyClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                Spacer(modifier = Modifier.height(22.dp))

                PasswordLengthSlider(
                    length = uiState.length,
                    onLengthChange = onLengthChange
                )

                Spacer(modifier = Modifier.height(18.dp))

                PasswordOptionSelector(
                    selectedOption = uiState.selectedOption,
                    onOptionSelected = onOptionSelected
                )

                Spacer(modifier = Modifier.height(14.dp))

                GenerateButton(
                    shimmerTrigger = shimmerTrigger,
                    onClick = onGenerateClick
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.copyright_notice),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TopHeaderBar(
    isDarkTheme: Boolean,
    onThemeToggleClick: () -> Unit,
    onThemeToggleLongClick: () -> Unit
) {
    val toggleInteraction = remember { MutableInteractionSource() }
    val toggleRotation by animateFloatAsState(
        targetValue = if (isDarkTheme) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ThemeIconRotation"
    )
    val toggleLabel = stringResource(
        id = if (isDarkTheme) {
            R.string.switch_to_light_theme
        } else {
            R.string.switch_to_dark_theme
        }
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.width(6.dp))

            val markColor = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                val barW = w * 0.19f
                val barH = h * 0.92f
                val radius = barW * 0.22f
                val pivot = Offset(w / 2f, h / 2f)

                for (deg in floatArrayOf(0f, 60f, 120f)) {
                    rotate(degrees = deg, pivot = pivot) {
                        drawRoundRect(
                            color = markColor,
                            topLeft = Offset((w - barW) / 2f, (h - barH) / 2f),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .pressScale(interactionSource = toggleInteraction, pressedScale = 0.86f)
                .clip(CircleShape)
                .semantics {
                    role = Role.Button
                    contentDescription = toggleLabel
                }
                .combinedClickable(
                    interactionSource = toggleInteraction,
                    indication = null,
                    onClick = onThemeToggleClick,
                    onLongClick = onThemeToggleLongClick
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isDarkTheme,
                transitionSpec = {
                    (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.6f, animationSpec = tween(260, easing = FastOutSlowInEasing)))
                        .togetherWith(
                            fadeOut(tween(180)) + scaleOut(targetScale = 0.6f, animationSpec = tween(180))
                        )
                },
                label = "ThemeIconTransition",
                modifier = Modifier.graphicsLayer { rotationZ = toggleRotation }
            ) { dark ->
                Icon(
                    painter = painterResource(
                        id = if (dark) R.drawable.ic_sun else R.drawable.ic_moon
                    ),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Claro (Azimov)")
@Composable
private fun PasswordGeneratorLightPreview() {
    GeraSenhaTheme(darkTheme = false) {
        PasswordGeneratorScreen(
            uiState = PasswordUiState(
                selectedOption = PasswordOption.COMPLETE,
                length = 8,
                generatedPassword = "k7#Qp2!x",
                isCopied = false
            ),
            isDarkTheme = false,
            revealMain = true,
            generationId = 0,
            copyWaveTrigger = 0,
            shimmerTrigger = 0,
            snackbarHostState = remember { SnackbarHostState() },
            onOptionSelected = {},
            onLengthChange = {},
            onGenerateClick = {},
            onCopyClick = {},
            onThemeToggleClick = {},
            onThemeToggleLongClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Escuro (Obsidian)")
@Composable
private fun PasswordGeneratorDarkPreview() {
    GeraSenhaTheme(darkTheme = true) {
        PasswordGeneratorScreen(
            uiState = PasswordUiState(
                selectedOption = PasswordOption.COMPLETE,
                length = 8,
                generatedPassword = "k7#Qp2!x",
                isCopied = false
            ),
            isDarkTheme = true,
            revealMain = true,
            generationId = 0,
            copyWaveTrigger = 0,
            shimmerTrigger = 0,
            snackbarHostState = remember { SnackbarHostState() },
            onOptionSelected = {},
            onLengthChange = {},
            onGenerateClick = {},
            onCopyClick = {},
            onThemeToggleClick = {},
            onThemeToggleLongClick = {}
        )
    }
}
