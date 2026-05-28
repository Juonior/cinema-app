package com.example.cinema_app.domain.model

/** Seat category affecting price and styling. */
enum class SeatType(val label: String, val priceMultiplier: Double) {
    STANDARD("Standard", 1.0),
    VIP("VIP", 1.6),
}

/** A single seat in a hall for a given screening. */
data class Seat(
    val id: String,          // e.g. "C7"
    val row: Int,            // 0-based grid row
    val column: Int,         // 0-based grid column
    val rowLabel: String,    // "C"
    val number: Int,         // 1-based seat number within the row
    val type: SeatType,
    val isOccupied: Boolean,
)

/** Full hall layout for one [Showtime]. */
data class SeatMap(
    val showtimeId: String,
    val rows: Int,
    val columns: Int,
    val basePrice: Int,
    val seats: List<Seat>,
) {
    fun priceOf(seat: Seat): Int = (basePrice * seat.type.priceMultiplier).toInt()
}
