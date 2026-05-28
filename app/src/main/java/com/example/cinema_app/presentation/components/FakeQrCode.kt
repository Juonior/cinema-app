package com.example.cinema_app.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/**
 * Decorative, deterministic QR-style code drawn from the booking id. Not a real
 * scannable QR — the backend will return a true payload later; this keeps the
 * ticket looking authentic offline.
 */
@Composable
fun FakeQrCode(
    data: String,
    modifier: Modifier = Modifier,
    dimension: Dp = 180.dp,
    moduleCount: Int = 25,
) {
    val matrix = remember(data, moduleCount) { buildMatrix(data, moduleCount) }
    Canvas(
        modifier = modifier
            .size(dimension)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp),
    ) {
        val cell = size.minDimension / moduleCount
        for (r in 0 until moduleCount) {
            for (c in 0 until moduleCount) {
                if (matrix[r][c]) {
                    drawRect(
                        color = Color(0xFF0D0B14),
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell, cell),
                    )
                }
            }
        }
    }
}

private fun buildMatrix(data: String, n: Int): Array<BooleanArray> {
    val rng = Random(data.hashCode().toLong())
    val m = Array(n) { BooleanArray(n) { rng.nextFloat() < 0.46f } }
    // Three finder patterns (top-left, top-right, bottom-left).
    placeFinder(m, 0, 0, n)
    placeFinder(m, 0, n - 7, n)
    placeFinder(m, n - 7, 0, n)
    return m
}

private fun placeFinder(m: Array<BooleanArray>, top: Int, left: Int, n: Int) {
    for (r in 0 until 7) {
        for (c in 0 until 7) {
            val rr = top + r
            val cc = left + c
            if (rr !in 0 until n || cc !in 0 until n) continue
            val border = r == 0 || r == 6 || c == 0 || c == 6
            val core = r in 2..4 && c in 2..4
            m[rr][cc] = border || core
        }
    }
    // Quiet ring around finder.
    for (r in -1..7) {
        for (c in -1..7) {
            if (r in 0..6 && c in 0..6) continue
            val rr = top + r
            val cc = left + c
            if (rr in 0 until n && cc in 0 until n) m[rr][cc] = false
        }
    }
}
