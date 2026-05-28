package com.example.cinema_app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush

private val CinemaDarkColors = darkColorScheme(
    primary = Violet,
    onPrimary = TextPrimary,
    primaryContainer = VioletDark,
    onPrimaryContainer = TextPrimary,
    secondary = Pink,
    onSecondary = TextPrimary,
    secondaryContainer = PinkDark,
    onSecondaryContainer = TextPrimary,
    tertiary = Gold,
    onTertiary = Background,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceVariant,
    outline = Outline,
    outlineVariant = Outline,
    error = ErrorRed,
    onError = Background,
)

/** Reusable brand gradients. Cinematic violet → pink sweeps used across CTAs and accents. */
object CinemaGradients {
    val brand = Brush.linearGradient(
        colors = listOf(Violet, Pink),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )

    val brandSubtle = Brush.linearGradient(listOf(VioletDark, PinkDark))

    val gold = Brush.linearGradient(
        listOf(androidx.compose.ui.graphics.Color(0xFFFFE082), Gold),
    )

    fun posterScrim() = Brush.verticalGradient(
        colors = listOf(
            androidx.compose.ui.graphics.Color.Transparent,
            Background.copy(alpha = 0.55f),
            Background,
        ),
    )

    fun heroScrim() = Brush.verticalGradient(
        0f to androidx.compose.ui.graphics.Color.Transparent,
        0.45f to Background.copy(alpha = 0.35f),
        0.8f to Background.copy(alpha = 0.85f),
        1f to Background,
    )
}

@Composable
fun CinemaTheme(
    // The app is intentionally always in its cinematic dark palette.
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CinemaDarkColors,
        typography = CinemaTypography,
        shapes = CinemaShapes,
        content = content,
    )
}
