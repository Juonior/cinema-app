package com.example.cinema_app.data.repository

import com.example.cinema_app.data.remote.CinemaRemoteDataSource
import com.example.cinema_app.data.remote.CreateBookingRequest
import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.model.BookingDraft
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.Showtime
import com.example.cinema_app.domain.repository.CinemaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Data-layer implementation of [CinemaRepository]. Wraps the remote data source
 * and holds session-local booking state (draft + issued tickets).
 */
class CinemaRepositoryImpl(
    private val remote: CinemaRemoteDataSource,
) : CinemaRepository {

    private val _tickets = MutableStateFlow<List<Booking>>(emptyList())
    override val tickets: StateFlow<List<Booking>> = _tickets.asStateFlow()

    private val _draft = MutableStateFlow<BookingDraft?>(null)
    override val draft: StateFlow<BookingDraft?> = _draft.asStateFlow()

    override suspend fun nowShowing(): Result<List<Movie>> = runCatching { remote.getNowShowing() }
    override suspend fun comingSoon(): Result<List<Movie>> = runCatching { remote.getComingSoon() }
    override suspend fun movie(id: String): Result<Movie> =
        runCatching { remote.getMovie(id) ?: error("Фильм не найден") }
    override suspend fun search(query: String): Result<List<Movie>> =
        runCatching { remote.searchMovies(query) }
    override suspend fun showtimes(movieId: String): Result<List<Showtime>> =
        runCatching { remote.getShowtimes(movieId) }
    override suspend fun seatMap(showtimeId: String): Result<SeatMap> =
        runCatching { remote.getSeatMap(showtimeId) }

    override fun setDraft(draft: BookingDraft) { _draft.value = draft }
    override fun clearDraft() { _draft.value = null }

    override suspend fun confirmBooking(): Result<Booking> = runCatching {
        val current = _draft.value ?: error("Нет данных о бронировании")
        val booking = remote.createBooking(
            CreateBookingRequest(
                showtimeId = current.showtime.id,
                seatIds = current.seats.map { it.id },
            ),
        )
        _tickets.update { listOf(booking) + it }
        _draft.value = null
        booking
    }

    override suspend fun cancelBooking(id: String): Result<Unit> = runCatching {
        remote.cancelBooking(id)
        _tickets.value = remote.getBookings()
    }

    override suspend fun refreshTickets(): Result<Unit> = runCatching {
        _tickets.value = remote.getBookings()
    }

    override fun ticketById(id: String): Booking? = _tickets.value.firstOrNull { it.id == id }
}
