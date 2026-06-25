package com.example.stridesync.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary              = OrangePrimary,
    onPrimary            = TextPrimary,
    primaryContainer     = OrangeLight,
    onPrimaryContainer   = OrangeDark,
    secondary            = YellowPending,
    onSecondary          = TextOnField,
    secondaryContainer   = Color(0xFFFFF8E1),
    onSecondaryContainer = TextOnField,
    background           = Color(0xFFFAFAFA),
    onBackground         = TextOnField,
    surface              = Color(0xFFFFFFFF),
    onSurface            = TextOnField,
    surfaceVariant       = Color(0xFFF5F5F5),
    onSurfaceVariant     = Color(0xFF444444),
    outline              = OrangePrimary,
    error                = RedError,
    onError              = TextPrimary
)

@Composable
fun StrideSyncTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = OrangePrimary.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography  = Typography,
        content     = content
    )
}