package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkStudioColorScheme = darkColorScheme(
    primary = CrimsonRed,
    onPrimary = PureWhite,
    primaryContainer = CrimsonTintDark,
    onPrimaryContainer = CrimsonRedGlow,
    secondary = PureWhite,
    onSecondary = ObsidianBlack,
    secondaryContainer = CharcoalElevated,
    onSecondaryContainer = InkWhite,
    tertiary = CrimsonRedGlow,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = InkWhite,
    surface = CharcoalBase,
    onSurface = InkWhite,
    surfaceVariant = CharcoalCard,
    onSurfaceVariant = InkMutedDark,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CharcoalBase,
    surfaceContainer = CharcoalCard,
    surfaceContainerHigh = CharcoalElevated,
    surfaceContainerHighest = CharcoalOutline,
    outline = CharcoalOutline,
    outlineVariant = CharcoalElevated,
    error = CrimsonRedGlow,
    onError = ObsidianBlack
)

private val LightEditorialColorScheme = lightColorScheme(
    primary = CrimsonRed,
    onPrimary = PureWhite,
    primaryContainer = CrimsonTintLight,
    onPrimaryContainer = CrimsonRedDark,
    secondary = InkBlack,
    onSecondary = PureWhite,
    secondaryContainer = LightElevated,
    onSecondaryContainer = InkBlack,
    tertiary = CrimsonRedDark,
    onTertiary = PureWhite,
    background = SoftAlabaster,
    onBackground = InkBlack,
    surface = PureWhite,
    onSurface = InkBlack,
    surfaceVariant = LightElevated,
    onSurfaceVariant = InkMutedLight,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SoftAlabaster,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightElevated,
    surfaceContainerHighest = LightOutline,
    outline = LightOutline,
    outlineVariant = LightElevated,
    error = CrimsonRedDark,
    onError = PureWhite
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShoukatFunTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkStudioColorScheme else LightEditorialColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
