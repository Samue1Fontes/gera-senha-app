package com.senhafacil.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.senhafacil.app.data.preferences.SharedPreferencesThemeRepository
import com.senhafacil.app.domain.model.ThemeMode
import com.senhafacil.app.ui.screen.PasswordGeneratorRoute
import com.senhafacil.app.ui.theme.ThemeTransitionContainer
import com.senhafacil.app.ui.viewmodel.PasswordViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: PasswordViewModel by viewModels {
        PasswordViewModel.provideFactory(
            themeRepository = SharedPreferencesThemeRepository(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val insetsController = WindowInsetsControllerCompat(window, window.decorView)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(isDarkTheme) {
                delay(200L)
                insetsController.isAppearanceLightStatusBars = !isDarkTheme
                insetsController.isAppearanceLightNavigationBars = !isDarkTheme
            }

            ThemeTransitionContainer(darkTheme = isDarkTheme) { renderedDarkTheme ->
                PasswordGeneratorRoute(
                    viewModel = viewModel,
                    isDarkTheme = renderedDarkTheme
                )
            }
        }
    }
}
