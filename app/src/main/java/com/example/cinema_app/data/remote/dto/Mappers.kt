package com.example.cinema_app.data.remote.dto

import com.example.cinema_app.domain.model.AdminStats
import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.model.CinemaStats
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.MovieStats
import com.example.cinema_app.domain.model.Pricing
import com.example.cinema_app.domain.model.ScreeningFormat
import com.example.cinema_app.domain.model.Seat
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.SeatType
import com.example.cinema_app.domain.model.Showtime
import com.example.cinema_app.domain.model.User
import com.example.cinema_app.domain.model.UserRole

fun MovieDto.toDomain() = Movie(
    id = id,
    title = title,
    tagline = tagline,
    posterUrl = posterUrl,
    backdropUrl = backdropUrl,
    genres = genres,
    rating = rating,
    durationMinutes = durationMinutes,
    releaseYear = releaseYear,
    ageRating = ageRating,
    synopsis = synopsis,
    director = director,
    cast = cast,
    isNowShowing = isNowShowing,
)

fun ShowtimeDto.toDomain() = Showtime(
    id = id,
    movieId = movieId,
    cinemaName = cinemaName,
    hallName = hallName,
    format = format.toScreeningFormat(),
    startEpochMillis = startEpochMillis,
    basePrice = basePrice,
)

fun SeatDto.toDomain() = Seat(
    id = id,
    row = row,
    column = column,
    rowLabel = rowLabel,
    number = number,
    type = if (type.equals("VIP", ignoreCase = true)) SeatType.VIP else SeatType.STANDARD,
    isOccupied = isOccupied,
)

fun SeatMapDto.toDomain() = SeatMap(
    showtimeId = showtimeId,
    rows = rows,
    columns = columns,
    basePrice = basePrice,
    seats = seats.map { it.toDomain() },
)

fun UserDto.toDomain() = User(
    id = id,
    name = name,
    email = email,
    avatarUrl = avatarUrl,
    loyaltyPoints = loyaltyPoints,
    memberSince = memberSince,
    role = if (role.equals("ADMIN", ignoreCase = true)) UserRole.ADMIN else UserRole.USER,
)

fun BookingDto.toDomain() = Booking(
    id = id,
    movie = movie.toDomain(),
    showtime = showtime.toDomain(),
    seats = seats.map { it.toDomain() },
    totalPrice = totalPrice,
    purchasedAtEpochMillis = purchasedAtEpochMillis,
)

fun AdminStatsDto.toDomain() = AdminStats(
    totalRevenue = totalRevenue,
    totalTicketsSold = totalTicketsSold,
    totalBookings = totalBookings,
    averageTicketPrice = averageTicketPrice,
    cinemas = cinemas.map { CinemaStats(it.cinemaName, it.revenue, it.ticketsSold, it.bookings) },
    topMovies = topMovies.map { MovieStats(it.movieId, it.title, it.revenue, it.ticketsSold) },
)

fun PricingDto.toDomain() = Pricing(twoD = twoD, threeD = threeD, imax = imax, fourDx = fourDx)

fun Pricing.toDto() = PricingDto(twoD = twoD, threeD = threeD, imax = imax, fourDx = fourDx)

private fun String.toScreeningFormat(): ScreeningFormat =
    ScreeningFormat.entries.firstOrNull { it.label.equals(this, ignoreCase = true) }
        ?: ScreeningFormat.TWO_D
