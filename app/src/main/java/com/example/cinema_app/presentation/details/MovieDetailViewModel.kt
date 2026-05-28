package com.example.cinema_app.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.Showtime
import com.example.cinema_app.domain.usecase.CatalogUseCases
import com.example.cinema_app.domain.usecase.FavoritesUseCases
import com.example.cinema_app.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MovieDetailUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val movie: Movie? = null,
    val days: List<Long> = emptyList(),       // start-of-day millis with screenings
    val selectedDay: Long? = null,
    val showtimes: List<Showtime> = emptyList(),
    val isFavorite: Boolean = false,
) {
    val showtimesForSelectedDay: List<Showtime>
        get() = showtimes.filter { selectedDay != null && Formatters.isSameDay(it.startEpochMillis, selectedDay) }
}

class MovieDetailViewModel(
    private val catalog: CatalogUseCases,
    private val favorites: FavoritesUseCases,
    private val movieId: String,
) : ViewModel() {

    private val _state = MutableStateFlow(MovieDetailUiState())
    val state: StateFlow<MovieDetailUiState> = _state.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            favorites.isFavorite(movieId).collect { fav -> _state.update { it.copy(isFavorite = fav) } }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch { favorites.toggle(movieId) }
    }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            catalog.getMovieDetails(movieId).fold(
                onSuccess = { movie ->
                    val showtimes = catalog.getShowtimes(movieId).getOrDefault(emptyList())
                    val days = showtimes
                        .map { Formatters.startOfDay(it.startEpochMillis) }
                        .distinct()
                        .sorted()
                    _state.update {
                        it.copy(
                            loading = false,
                            movie = movie,
                            showtimes = showtimes,
                            days = days,
                            selectedDay = days.firstOrNull(),
                        )
                    }
                },
                onFailure = { e ->
                    _state.update { it.copy(loading = false, error = e.message ?: "Ошибка загрузки") }
                },
            )
        }
    }

    fun selectDay(dayMillis: Long) {
        _state.update { it.copy(selectedDay = dayMillis) }
    }
}
