package com.example.cinema_app.domain.repository

import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.model.BookingDraft
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.Showtime
import kotlinx.coroutines.flow.Flow

/**
 * Domain-facing catalogue & booking contract. The presentation layer never talks
 * to this directly — it goes through use cases. Implemented in the data layer by
 * `CinemaRepositoryImpl`.
 */
interface CinemaRepository {
    val tickets: Flow<List<Booking>>
    val draft: Flow<BookingDraft?>

    suspend fun nowShowing(): Result<List<Movie>>
    suspend fun comingSoon(): Result<List<Movie>>
    suspend fun movie(id: String): Result<Movie>
    suspend fun search(query: String): Result<List<Movie>>
    suspend fun showtimes(movieId: String): Result<List<Showtime>>
    suspend fun seatMap(showtimeId: String): Result<SeatMap>

    fun setDraft(draft: BookingDraft)
    fun clearDraft()
    suspend fun confirmBooking(): Result<Booking>
    suspend fun cancelBooking(id: String): Result<Unit>
    suspend fun refreshTickets(): Result<Unit>
    fun ticketById(id: String): Booking?
}
