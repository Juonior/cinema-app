package com.example.cinema_app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class MovieDto(
    val id: String,
    val title: String,
    val tagline: String = "",
    val posterUrl: String = "",
    val backdropUrl: String = "",
    val genres: List<String> = emptyList(),
    val rating: Double = 0.0,
    val durationMinutes: Int = 0,
    val releaseYear: Int = 0,
    val ageRating: String = "",
    val synopsis: String = "",
    val director: String = "",
    val cast: List<String> = emptyList(),
    val isNowShowing: Boolean = true,
)

@Serializable
data class ShowtimeDto(
    val id: String,
    val movieId: String,
    val cinemaName: String,
    val hallName: String,
    val format: String,
    val startEpochMillis: Long,
    val basePrice: Int,
)

@Serializable
data class SeatDto(
    val id: String,
    val row: Int,
    val column: Int,
    val rowLabel: String,
    val number: Int,
    val type: String,
    val isOccupied: Boolean,
)

@Serializable
data class SeatMapDto(
    val showtimeId: String,
    val rows: Int,
    val columns: Int,
    val basePrice: Int,
    val seats: List<SeatDto>,
)

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String = "",
    val loyaltyPoints: Int = 0,
    val memberSince: Int = 0,
    val role: String = "USER",
)

@Serializable
data class BookingDto(
    val id: String,
    val movie: MovieDto,
    val showtime: ShowtimeDto,
    val seats: List<SeatDto>,
    val totalPrice: Int,
    val purchasedAtEpochMillis: Long,
)

@Serializable
data class AuthResponseDto(
    val token: String,
    val user: UserDto,
)

@Serializable
data class CinemaStatsDto(
    val cinemaName: String,
    val revenue: Int,
    val ticketsSold: Int,
    val bookings: Int,
)

@Serializable
data class MovieStatsDto(
    val movieId: String,
    val title: String,
    val revenue: Int,
    val ticketsSold: Int,
)

@Serializable
data class AdminStatsDto(
    val totalRevenue: Int,
    val totalTicketsSold: Int,
    val totalBookings: Int,
    val averageTicketPrice: Int,
    val cinemas: List<CinemaStatsDto>,
    val topMovies: List<MovieStatsDto>,
)

@Serializable
data class PricingDto(
    val twoD: Int,
    val threeD: Int,
    val imax: Int,
    val fourDx: Int,
)

// ── Request bodies ─────────────────────────────────────────────────────
@Serializable
data class RegisterRequestDto(val name: String, val email: String, val password: String)

@Serializable
data class LoginRequestDto(val email: String, val password: String)

@Serializable
data class CreateBookingRequestDto(val showtimeId: String, val seatIds: List<String>)
