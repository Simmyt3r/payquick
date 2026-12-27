package com.aistudio.payquick.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = BrandBlue700,
    onPrimary = Color.White,
    primaryContainer = BrandBlue50,
    onPrimaryContainer = BrandNavy,
    secondary = BrandBlue500,
    onSecondary = Color.White,
    secondaryContainer = BrandBlue100,
    onSecondaryContainer = BrandNavy,
    tertiary = MintTintInk,
    onTertiary = Color.White,
    tertiaryContainer = MintTintBg,
    onTertiaryContainer = SuccessInk,
    background = AppBackground,
    onBackground = InkPrimary,
    surface = AppSurface,
    onSurface = InkPrimary,
    surfaceVariant = AppSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = AppOutline,
    outlineVariant = AppOutlineStrong,
    error = ErrorInk,
    onError = Color.White,
    errorContainer = ErrorBg,
    onErrorContainer = ErrorInk,
)

private val DarkColors = darkColorScheme(
    primary = BrandBlueSoft,
    onPrimary = BrandNavy,
    primaryContainer = BrandBlue700,
    onPrimaryContainer = Color.White,
    secondary = BrandBlue400,
    onSecondary = Color.White,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    tertiary = MintTintBg,
    onTertiary = SuccessInk,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFECACA),
)

@Composable
fun PayquickTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PayquickTypography,
        shapes = PayquickShapes,
        content = content,
    )
}
