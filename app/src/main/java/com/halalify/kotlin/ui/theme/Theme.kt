package com.halalify.kotlin.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.halalify.kotlin.settings.AppLanguage
import com.halalify.kotlin.settings.AppThemeMode

/* ---- Neumorphic palette ------------------------------------------------- */
// One monochrome surface tone per theme (base == page background), plus a soft
// emerald accent kept for interactive state so controls stay legible. Text
// contrast is held at WCAG AA in both themes.

internal val NeuLight = NeuShadow(
    base = Color(0xFFE7EDE9),
    light = Color(0xFFF6FAF8),
    dark = Color(0xFFCAD5CF),
)
internal val NeuDark = NeuShadow(
    base = Color(0xFF141C2E),
    light = Color(0xFF1E2942),
    dark = Color(0xFF090D18),
)

internal val HalalifyLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF0B6B4B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFEADD),
    onPrimaryContainer = Color(0xFF05301E),
    inversePrimary = Color(0xFF52DDA0),
    secondary = Color(0xFF2E6A62),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE9E3),
    onSecondaryContainer = Color(0xFF06201C),
    tertiary = Color(0xFF3C5D8A),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFE7EDE9),
    onBackground = Color(0xFF1E2A24),
    surface = Color(0xFFE7EDE9),
    onSurface = Color(0xFF1E2A24),
    surfaceVariant = Color(0xFFDDE5E0),
    onSurfaceVariant = Color(0xFF54655D),
    surfaceTint = Color(0xFF0B6B4B),
    surfaceBright = Color(0xFFF3F7F5),
    surfaceDim = Color(0xFFD5DED9),
    surfaceContainerLowest = Color(0xFFE7EDE9),
    surfaceContainerLow = Color(0xFFE7EDE9),
    surfaceContainer = Color(0xFFE7EDE9),
    surfaceContainerHigh = Color(0xFFDEE6E1),
    surfaceContainerHighest = Color(0xFFD8E1DB),
    outline = Color(0xFFA9B8B1),
    outlineVariant = Color(0xFFC8D3CD),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF6DDD9),
    onErrorContainer = Color(0xFF410E0B),
    scrim = Color(0xFF000000),
)

internal val HalalifyDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF2FE5A9),
    onPrimary = Color(0xFF00301F),
    primaryContainer = Color(0xFF124B3D),
    onPrimaryContainer = Color(0xFFBFF7E1),
    inversePrimary = Color(0xFF0B6B4B),
    secondary = Color(0xFF8FC6F2),
    onSecondary = Color(0xFF06263F),
    secondaryContainer = Color(0xFF1B3A56),
    onSecondaryContainer = Color(0xFFCBE4FB),
    tertiary = Color(0xFFB6C2F0),
    onTertiary = Color(0xFF1B2551),
    background = Color(0xFF141C2E),
    onBackground = Color(0xFFE5EAF6),
    surface = Color(0xFF141C2E),
    onSurface = Color(0xFFE5EAF6),
    surfaceVariant = Color(0xFF1C2740),
    onSurfaceVariant = Color(0xFF9BA8C6),
    surfaceTint = Color(0xFF2FE5A9),
    surfaceBright = Color(0xFF2A3654),
    surfaceDim = Color(0xFF10182A),
    surfaceContainerLowest = Color(0xFF141C2E),
    surfaceContainerLow = Color(0xFF141C2E),
    surfaceContainer = Color(0xFF141C2E),
    surfaceContainerHigh = Color(0xFF1C2740),
    surfaceContainerHighest = Color(0xFF243050),
    outline = Color(0xFF3A4562),
    outlineVariant = Color(0xFF29334C),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF561E19),
    errorContainer = Color(0xFF73342C),
    onErrorContainer = Color(0xFFFFDAD6),
    scrim = Color(0xFF000000),
)

/**
 * Halalify theme wrapper: resolves light/dark from [themeMode], crossfades the
 * key colors on a theme change, sets the layout direction for the language, and
 * keeps the system bar icons legible against the app background.
 */
@Composable
internal fun HalalifyTheme(
    themeMode: AppThemeMode,
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        AppThemeMode.NORMAL -> isSystemInDarkTheme()
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }
    val target = if (dark) HalalifyDarkColors else HalalifyLightColors
    val spec = tween<Color>(durationMillis = 420, easing = FastOutSlowInEasing)

    val colorScheme = target.copy(
        primary = animateColorAsState(target.primary, spec, label = "primary").value,
        onPrimary = animateColorAsState(target.onPrimary, spec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(target.primaryContainer, spec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(target.onPrimaryContainer, spec, label = "onPrimaryContainer").value,
        background = animateColorAsState(target.background, spec, label = "background").value,
        onBackground = animateColorAsState(target.onBackground, spec, label = "onBackground").value,
        surface = animateColorAsState(target.surface, spec, label = "surface").value,
        onSurface = animateColorAsState(target.onSurface, spec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(target.surfaceVariant, spec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(target.onSurfaceVariant, spec, label = "onSurfaceVariant").value,
        outline = animateColorAsState(target.outline, spec, label = "outline").value,
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val bars = WindowCompat.getInsetsController(window, view)
            bars.isAppearanceLightStatusBars = !dark
            bars.isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides
            if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalNeuShadow provides if (dark) NeuDark else NeuLight,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HalalifyTypography,
            content = content,
        )
    }
}
