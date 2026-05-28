package com.example.cinema_app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext

private val gradientPalette = listOf(
    listOf(Color(0xFF8B5CF6), Color(0xFF4C1D95)),
    listOf(Color(0xFFEC4899), Color(0xFF831843)),
    listOf(Color(0xFF06B6D4), Color(0xFF164E63)),
    listOf(Color(0xFFF59E0B), Color(0xFF7C2D12)),
    listOf(Color(0xFF10B981), Color(0xFF064E3B)),
    listOf(Color(0xFF6366F1), Color(0xFF312E81)),
    listOf(Color(0xFFF43F5E), Color(0xFF7F1D1D)),
)

/** Deterministic brand gradient derived from a string seed (offline poster fallback). */
fun gradientFor(seed: String): Brush {
    val colors = gradientPalette[(seed.hashCode().rem(gradientPalette.size) + gradientPalette.size) % gradientPalette.size]
    return Brush.linearGradient(colors)
}

/**
 * Loads a remote image with a graceful offline fallback: a deterministic gradient
 * (with the title initial) shown while loading and on error.
 */
@Composable
fun PosterImage(
    url: String,
    title: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    showInitial: Boolean = true,
) {
    val fallback = remember(title) { gradientFor(title) }
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(url)
            .crossfade(true)
            .build(),
        contentDescription = title,
        contentScale = contentScale,
        modifier = modifier,
        loading = {
            Box(Modifier.fillMaxSize().background(fallback).shimmer())
        },
        error = {
            GradientFallback(title = title, brush = fallback, showInitial = showInitial)
        },
    )
}

@Composable
private fun GradientFallback(title: String, brush: Brush, showInitial: Boolean) {
    Box(
        modifier = Modifier.fillMaxSize().background(brush),
        contentAlignment = Alignment.Center,
    ) {
        if (showInitial) {
            Text(
                text = title.take(1).uppercase(),
                color = Color.White.copy(alpha = 0.85f),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 44.sp,
            )
        }
    }
}

/** Just the gradient, no image — used for decorative blocks. */
@Composable
fun GradientBlock(seed: String, modifier: Modifier = Modifier) {
    Box(modifier.background(gradientFor(seed)))
}
