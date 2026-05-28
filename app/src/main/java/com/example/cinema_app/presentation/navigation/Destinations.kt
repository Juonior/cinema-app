package com.example.cinema_app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

/** All navigation routes plus typed builders for parameterised ones. */
object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val TICKETS = "tickets"
    const val PROFILE = "profile"
    const val AUTH = "auth"
    const val FAVORITES = "favorites"
    const val ADMIN = "admin"
    const val ADMIN_SETTINGS = "admin_settings"

    const val MOVIE = "movie/{movieId}"
    const val SEATS = "seats/{showtimeId}/{movieId}"
    const val CHECKOUT = "checkout"
    const val SUCCESS = "success/{bookingId}"
    const val TICKET = "ticket/{bookingId}"

    fun movie(movieId: String) = "movie/$movieId"
    fun seats(showtimeId: String, movieId: String) = "seats/$showtimeId/$movieId"
    fun success(bookingId: String) = "success/$bookingId"
    fun ticket(bookingId: String) = "ticket/$bookingId"

    object Arg {
        const val MOVIE_ID = "movieId"
        const val SHOWTIME_ID = "showtimeId"
        const val BOOKING_ID = "bookingId"
    }
}

/** Bottom-bar tabs. */
enum class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val icon: ImageVector,
) {
    HOME(Routes.HOME, "Афиша", Icons.Filled.Home, Icons.Outlined.Home),
    TICKETS(Routes.TICKETS, "Билеты", Icons.Filled.ConfirmationNumber, Icons.Outlined.ConfirmationNumber),
    PROFILE(Routes.PROFILE, "Профиль", Icons.Filled.Person, Icons.Outlined.Person),
}

val topLevelRoutes: Set<String> = TopLevelDestination.entries.map { it.route }.toSet()
