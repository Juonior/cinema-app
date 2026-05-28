package com.example.cinema_app.data.remote

import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.Showtime
import com.example.cinema_app.domain.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/**
 * In-memory stand-in for the real backend. Adds artificial latency so loading
 * states are exercised, and remembers seats reserved during the session so the
 * seat map stays consistent across navigation.
 *
 * Replace with a Retrofit-backed implementation once the Docker API is live.
 */
class FakeCinemaRemoteDataSource : CinemaRemoteDataSource {

    private val mutex = Mutex()
    private val bookings = mutableListOf<Booking>()
    private val bookedSeatsByShowtime = mutableMapOf<String, MutableSet<String>>()

    override suspend fun getNowShowing(): List<Movie> {
        delay(NETWORK_DELAY)
        return MockCatalog.nowShowing
    }

    override suspend fun getComingSoon(): List<Movie> {
        delay(NETWORK_DELAY)
        return MockCatalog.comingSoon
    }

    override suspend fun getMovie(id: String): Movie? {
        delay(SHORT_DELAY)
        return MockCatalog.findMovie(id)
    }

    override suspend fun searchMovies(query: String): List<Movie> {
        delay(SHORT_DELAY)
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return MockCatalog.allMovies.filter {
            it.title.lowercase().contains(q) ||
                it.genres.any { g -> g.lowercase().contains(q) } ||
                it.director.lowercase().contains(q)
        }
    }

    override suspend fun getShowtimes(movieId: String): List<Showtime> {
        delay(SHORT_DELAY)
        return MockCatalog.showtimesFor(movieId)
    }

    override suspend fun getSeatMap(showtimeId: String): SeatMap {
        delay(NETWORK_DELAY)
        val extra = mutex.withLock { bookedSeatsByShowtime[showtimeId]?.toSet() ?: emptySet() }
        return MockCatalog.seatMapFor(showtimeId, extra)
    }

    override suspend fun createBooking(request: CreateBookingRequest): Booking = mutex.withLock {
        delay(NETWORK_DELAY)
        val showtime = MockCatalog.showtimesFor(
            request.showtimeId.substringBefore("-d"),
        ).first { it.id == request.showtimeId }
        val movie = MockCatalog.findMovie(showtime.movieId)!!

        val alreadyBooked = bookedSeatsByShowtime.getOrPut(request.showtimeId) { mutableSetOf() }
        val map = MockCatalog.seatMapFor(request.showtimeId, alreadyBooked)
        val chosen = map.seats.filter { it.id in request.seatIds }
        val total = chosen.sumOf { map.priceOf(it) }

        alreadyBooked.addAll(request.seatIds)

        val booking = Booking(
            id = "CP-" + UUID.randomUUID().toString().take(8).uppercase(),
            movie = movie,
            showtime = showtime,
            seats = chosen,
            totalPrice = total,
            purchasedAtEpochMillis = System.currentTimeMillis(),
        )
        bookings.add(0, booking)
        booking
    }

    override suspend fun cancelBooking(bookingId: String) = mutex.withLock {
        delay(SHORT_DELAY)
        val booking = bookings.firstOrNull { it.id == bookingId } ?: return@withLock
        bookings.removeAll { it.id == bookingId }
        bookedSeatsByShowtime[booking.showtime.id]?.removeAll(booking.seats.map { it.id }.toSet())
    }

    override suspend fun getBookings(): List<Booking> {
        delay(SHORT_DELAY)
        return mutex.withLock { bookings.toList() }
    }

    override suspend fun getCurrentUser(): User {
        delay(SHORT_DELAY)
        return MockCatalog.currentUser
    }

    private companion object {
        const val NETWORK_DELAY = 750L
        const val SHORT_DELAY = 400L
    }
}
