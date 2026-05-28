package com.example.cinema_app.domain.model

/** A confirmed purchase: a movie, a screening and the chosen seats. */
data class Booking(
    val id: String,            // also encoded into the ticket QR
    val movie: Movie,
    val showtime: Showtime,
    val seats: List<Seat>,
    val totalPrice: Int,
    val purchasedAtEpochMillis: Long,
) {
    val seatLabels: String get() = seats.joinToString(", ") { it.id }
}

/** Draft of a booking held while the user is in the checkout flow. */
data class BookingDraft(
    val movie: Movie,
    val showtime: Showtime,
    val seats: List<Seat>,
    val pricePerSeat: Map<String, Int>,
) {
    val total: Int get() = pricePerSeat.values.sum()
}
