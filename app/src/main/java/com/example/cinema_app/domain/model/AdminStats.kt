package com.example.cinema_app.domain.model

/** Aggregated sales analytics for the admin dashboard. */
data class AdminStats(
    val totalRevenue: Int,
    val totalTicketsSold: Int,
    val totalBookings: Int,
    val averageTicketPrice: Int,
    val cinemas: List<CinemaStats>,
    val topMovies: List<MovieStats>,
)

data class CinemaStats(
    val cinemaName: String,
    val revenue: Int,
    val ticketsSold: Int,
    val bookings: Int,
)

data class MovieStats(
    val movieId: String,
    val title: String,
    val revenue: Int,
    val ticketsSold: Int,
)
