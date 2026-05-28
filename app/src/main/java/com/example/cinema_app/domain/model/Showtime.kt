package com.example.cinema_app.domain.model

/** Hall format / projection technology. */
enum class ScreeningFormat(val label: String) {
    TWO_D("2D"),
    THREE_D("3D"),
    IMAX("IMAX"),
    FOUR_DX("4DX"),
}

/** A single scheduled screening of a [Movie]. */
data class Showtime(
    val id: String,
    val movieId: String,
    val cinemaName: String,
    val hallName: String,
    val format: ScreeningFormat,
    val startEpochMillis: Long,
    val basePrice: Int,          // base seat price in ₽
)
