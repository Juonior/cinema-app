package com.example.cinema_app.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.cinema_app.domain.model.User
import com.example.cinema_app.presentation.auth.AuthScreen
import com.example.cinema_app.presentation.admin.AdminScreen
import com.example.cinema_app.presentation.admin.AdminSettingsScreen
import com.example.cinema_app.presentation.checkout.BookingSuccessScreen
import com.example.cinema_app.presentation.checkout.CheckoutScreen
import com.example.cinema_app.presentation.components.GuestGate
import com.example.cinema_app.presentation.details.MovieDetailScreen
import com.example.cinema_app.presentation.favorites.FavoritesScreen
import com.example.cinema_app.presentation.home.HomeScreen
import com.example.cinema_app.presentation.profile.ProfileScreen
import com.example.cinema_app.presentation.search.SearchScreen
import com.example.cinema_app.presentation.seats.SeatSelectionScreen
import com.example.cinema_app.presentation.tickets.TicketDetailScreen
import com.example.cinema_app.presentation.tickets.TicketsScreen

@Composable
fun CinemaNavHost(
    navController: NavHostController,
    currentUser: User?,
    modifier: Modifier = Modifier,
) {
    val isAuthenticated = currentUser != null
    val onRequireLogin: () -> Unit = { navController.navigate(Routes.AUTH) }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,
        enterTransition = { slideIntoContainer(SlideDirection.Start, tween(320)) + fadeIn(tween(320)) },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(200)) },
        popExitTransition = { slideOutOfContainer(SlideDirection.End, tween(320)) + fadeOut(tween(320)) },
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                currentUser = currentUser,
                onMovieClick = { id -> navController.navigate(Routes.movie(id)) },
                onSearchClick = { navController.navigate(Routes.SEARCH) },
                onAvatarClick = {
                    if (isAuthenticated) navController.navigateToTopLevel(Routes.PROFILE)
                    else navController.navigate(Routes.AUTH)
                },
            )
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                onMovieClick = { id -> navController.navigate(Routes.movie(id)) },
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.MOVIE,
            arguments = listOf(navArgument(Routes.Arg.MOVIE_ID) { type = NavType.StringType }),
        ) { entry ->
            val movieId = entry.arguments?.getString(Routes.Arg.MOVIE_ID).orEmpty()
            MovieDetailScreen(
                movieId = movieId,
                isAuthenticated = isAuthenticated,
                onBack = { navController.popBackStack() },
                onShowtimeSelected = { showtimeId ->
                    if (isAuthenticated) {
                        navController.navigate(Routes.seats(showtimeId, movieId))
                    } else {
                        onRequireLogin()
                    }
                },
            )
        }

        composable(
            route = Routes.SEATS,
            arguments = listOf(
                navArgument(Routes.Arg.SHOWTIME_ID) { type = NavType.StringType },
                navArgument(Routes.Arg.MOVIE_ID) { type = NavType.StringType },
            ),
        ) { entry ->
            SeatSelectionScreen(
                showtimeId = entry.arguments?.getString(Routes.Arg.SHOWTIME_ID).orEmpty(),
                movieId = entry.arguments?.getString(Routes.Arg.MOVIE_ID).orEmpty(),
                onBack = { navController.popBackStack() },
                onProceed = { navController.navigate(Routes.CHECKOUT) },
            )
        }

        composable(Routes.CHECKOUT) {
            CheckoutScreen(
                onBack = { navController.popBackStack() },
                onPaid = { bookingId ->
                    navController.navigate(Routes.success(bookingId)) {
                        // Drop the booking flow from the back stack.
                        popUpTo(Routes.HOME)
                    }
                },
            )
        }

        composable(
            route = Routes.SUCCESS,
            arguments = listOf(navArgument(Routes.Arg.BOOKING_ID) { type = NavType.StringType }),
        ) { entry ->
            BookingSuccessScreen(
                bookingId = entry.arguments?.getString(Routes.Arg.BOOKING_ID).orEmpty(),
                onDone = { navController.navigateToTopLevel(Routes.HOME) },
                onViewTickets = { navController.navigateToTopLevel(Routes.TICKETS) },
            )
        }

        composable(Routes.TICKETS) {
            if (isAuthenticated) {
                TicketsScreen(
                    onBrowse = { navController.navigateToTopLevel(Routes.HOME) },
                    onTicketClick = { bookingId -> navController.navigate(Routes.ticket(bookingId)) },
                )
            } else {
                GuestGate(
                    title = "Войдите в аккаунт",
                    subtitle = "Здесь хранятся ваши билеты. Войдите, чтобы покупать и видеть их.",
                    onLogin = onRequireLogin,
                )
            }
        }

        composable(Routes.PROFILE) {
            if (isAuthenticated) {
                ProfileScreen(
                    onOpenFavorites = { navController.navigate(Routes.FAVORITES) },
                    onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                )
            } else {
                GuestGate(
                    title = "Профиль недоступен",
                    subtitle = "Войдите или зарегистрируйтесь, чтобы открыть профиль и историю.",
                    onLogin = onRequireLogin,
                )
            }
        }

        composable(
            route = Routes.TICKET,
            arguments = listOf(navArgument(Routes.Arg.BOOKING_ID) { type = NavType.StringType }),
        ) { entry ->
            TicketDetailScreen(
                bookingId = entry.arguments?.getString(Routes.Arg.BOOKING_ID).orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onBack = { navController.popBackStack() },
                onMovieClick = { id -> navController.navigate(Routes.movie(id)) },
            )
        }

        composable(Routes.ADMIN) {
            AdminScreen(
                onBack = { navController.popBackStack() },
                onOpenSettings = { navController.navigate(Routes.ADMIN_SETTINGS) },
            )
        }

        composable(Routes.ADMIN_SETTINGS) {
            AdminSettingsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.AUTH) {
            AuthScreen(
                onClose = { navController.popBackStack() },
                onAuthenticated = { navController.popBackStack() },
            )
        }
    }
}
