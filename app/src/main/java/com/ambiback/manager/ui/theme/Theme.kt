package com.ambiback.manager.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = AccentDark,
    onPrimary = OnAccentDark,
    primaryContainer = AccentContainerDark,
    onPrimaryContainer = OnAccentContainerDark,
    inversePrimary = AccentLight,
    secondary = NeutralDark,
    onSecondary = OnAccentDark,
    secondaryContainer = TintDark,
    onSecondaryContainer = TextDark,
    tertiary = WarnDark,
    onTertiary = OnAccentDark,
    tertiaryContainer = WarnContainerDark,
    onTertiaryContainer = OnWarnContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = BgDark,
    onBackground = TextDark,
    surface = BgDark,
    onSurface = TextDark,
    surfaceVariant = FillDark,
    onSurfaceVariant = Text2Dark,
    surfaceTint = AccentDark,
    inverseSurface = TextDark,
    inverseOnSurface = BgDark,
    surfaceDim = BgDark,
    surfaceBright = FillDark,
    surfaceContainerLowest = BgDark,
    surfaceContainerLow = CardDark,
    surfaceContainer = CardHighDark,
    surfaceContainerHigh = CardHighDark,
    surfaceContainerHighest = FillDark,
    outline = OutlineDark,
    outlineVariant = LineDark
)

private val LightColorScheme = lightColorScheme(
    primary = AccentLight,
    onPrimary = OnAccentLight,
    primaryContainer = AccentContainerLight,
    onPrimaryContainer = OnAccentContainerLight,
    inversePrimary = AccentDark,
    secondary = NeutralLight,
    onSecondary = OnAccentLight,
    secondaryContainer = TintLight,
    onSecondaryContainer = TextLight,
    tertiary = WarnLight,
    onTertiary = OnAccentLight,
    tertiaryContainer = WarnContainerLight,
    onTertiaryContainer = OnWarnContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = BgLight,
    onBackground = TextLight,
    surface = BgLight,
    onSurface = TextLight,
    surfaceVariant = FillLight,
    onSurfaceVariant = Text2Light,
    surfaceTint = AccentLight,
    inverseSurface = TextLight,
    inverseOnSurface = BgLight,
    surfaceDim = FillLight,
    surfaceBright = CardLight,
    surfaceContainerLowest = CardLight,
    surfaceContainerLow = CardLight,
    surfaceContainer = CardLight,
    surfaceContainerHigh = CardLight,
    surfaceContainerHighest = FillLight,
    outline = OutlineLight,
    outlineVariant = LineLight
)

/** Colors with a fixed meaning that Material has no role for. Always shown next to a text. */
@Immutable
data class StatusColors(
    /** Connected, LEDs running. */
    val ok: Color,
    /** Busy: connecting, waiting. */
    val busy: Color,
    /** Off, idle. */
    val idle: Color
)

val LocalStatusColors = staticCompositionLocalOf { StatusColors(OkLight, AccentLight, Text2Light) }

/** Same corner radius as the web UI (14 px cards, 10 px buttons and tiles). */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AmbiBackManagerTheme(
    themeMode: String = "system",
    /** When true (and API 31+), use Material You dynamic color. Default false = AmbiBack palette. */
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "dark"  -> true
        "light" -> false
        else    -> isSystemInDarkTheme()
    }
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Let enableEdgeToEdge() own the status-bar color; only adjust icon appearance.
            // Both bars, so a forced app theme that differs from the system keeps readable icons.
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val statusColors = if (darkTheme) StatusColors(OkDark, AccentDark, Text2Dark)
                       else StatusColors(OkLight, AccentLight, Text2Light)

    CompositionLocalProvider(LocalStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
