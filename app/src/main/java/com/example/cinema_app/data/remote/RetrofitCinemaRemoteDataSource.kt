package com.example.cinema_app.data.remote

import com.example.cinema_app.data.remote.api.CinePassApi
import com.example.cinema_app.data.remote.dto.CreateBookingRequestDto
import com.example.cinema_app.data.remote.dto.toDomain
import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.Showtime
import com.example.cinema_app.domain.model.User
import retrofit2.HttpException

/** Real backend implementation of [CinemaRemoteDataSource] over Retrofit. */
class RetrofitCinemaRemoteDataSource(private val api: CinePassApi) : CinemaRemoteDataSource {

    override suspend fun getNowShowing(): List<Movie> = api.nowShowing().map { it.toDomain() }

    override suspend fun getComingSoon(): List<Movie> = api.comingSoon().map { it.toDomain() }

    override suspend fun getMovie(id: String): Movie? = try {
        api.movie(id).toDomain()
    } catch (e: HttpException) {
        if (e.code() == 404) null else throw e
    }

    override suspend fun searchMovies(query: String): List<Movie> =
        api.search(query).map { it.toDomain() }

    override suspend fun getShowtimes(movieId: String): List<Showtime> =
        api.showtimes(movieId).map { it.toDomain() }

    override suspend fun getSeatMap(showtimeId: String): SeatMap = api.seats(showtimeId).toDomain()

    override suspend fun createBooking(request: CreateBookingRequest): Booking =
        api.createBooking(CreateBookingRequestDto(request.showtimeId, request.seatIds)).toDomain()

    override suspend fun cancelBooking(bookingId: String) = api.cancelBooking(bookingId)

    override suspend fun getBookings(): List<Booking> = api.bookings().map { it.toDomain() }

    override suspend fun getCurrentUser(): User = api.me().toDomain()
}
