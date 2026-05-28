package com.example.cinema_app.domain.usecase

import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.Showtime
import com.example.cinema_app.domain.repository.CinemaRepository

class GetNowShowingUseCase(private val repository: CinemaRepository) {
    suspend operator fun invoke(): Result<List<Movie>> = repository.nowShowing()
}

class GetComingSoonUseCase(private val repository: CinemaRepository) {
    suspend operator fun invoke(): Result<List<Movie>> = repository.comingSoon()
}

class GetMovieDetailsUseCase(private val repository: CinemaRepository) {
    suspend operator fun invoke(movieId: String): Result<Movie> = repository.movie(movieId)
}

class SearchMoviesUseCase(private val repository: CinemaRepository) {
    suspend operator fun invoke(query: String): Result<List<Movie>> = repository.search(query)
}

class GetShowtimesUseCase(private val repository: CinemaRepository) {
    suspend operator fun invoke(movieId: String): Result<List<Showtime>> = repository.showtimes(movieId)
}

class GetSeatMapUseCase(private val repository: CinemaRepository) {
    suspend operator fun invoke(showtimeId: String): Result<SeatMap> = repository.seatMap(showtimeId)
}

/** Bundle of catalogue-related use cases injected into the relevant ViewModels. */
class CatalogUseCases(
    val getNowShowing: GetNowShowingUseCase,
    val getComingSoon: GetComingSoonUseCase,
    val getMovieDetails: GetMovieDetailsUseCase,
    val searchMovies: SearchMoviesUseCase,
    val getShowtimes: GetShowtimesUseCase,
    val getSeatMap: GetSeatMapUseCase,
)
