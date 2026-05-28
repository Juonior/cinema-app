package com.example.cinema_app.data.remote

import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.Showtime
import com.example.cinema_app.domain.model.User

/**
 * Contract for the cinema backend.
 *
 * This is the seam between the app and the server. Today it is fulfilled by
 * [FakeCinemaRemoteDataSource] (in-memory mock data). When the Dockerised REST
 * backend is ready, add a `RetrofitCinemaRemoteDataSource` implementing this same
 * interface and swap it in `AppContainer` — no UI or repository changes required.
 */
interface CinemaRemoteDataSource {
    suspend fun getNowShowing(): List<Movie>
    suspend fun getComingSoon(): List<Movie>
    suspend fun getMovie(id: String): Movie?
    suspend fun searchMovies(query: String): List<Movie>
    suspend fun getShowtimes(movieId: String): List<Showtime>
    suspend fun getSeatMap(showtimeId: String): SeatMap
    suspend fun createBooking(request: CreateBookingRequest): Booking
    suspend fun cancelBooking(bookingId: String)
    suspend fun getBookings(): List<Booking>
    suspend fun getCurrentUser(): User
}

/** Payload sent to the backend to reserve seats for a screening. */
data class CreateBookingRequest(
    val showtimeId: String,
    val seatIds: List<String>,
)
