package com.example.cinema_app.presentation.seats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinema_app.domain.model.BookingDraft
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.Seat
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.Showtime
import com.example.cinema_app.domain.usecase.BookingUseCases
import com.example.cinema_app.domain.usecase.CatalogUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val MAX_SEATS = 8

data class SeatUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val movie: Movie? = null,
    val showtime: Showtime? = null,
    val seatMap: SeatMap? = null,
    val selected: Set<String> = emptySet(),
) {
    val selectedSeats: List<Seat>
        get() = seatMap?.seats?.filter { it.id in selected }.orEmpty()

    val total: Int
        get() = seatMap?.let { map -> selectedSeats.sumOf { map.priceOf(it) } } ?: 0
}

class SeatSelectionViewModel(
    private val catalog: CatalogUseCases,
    private val booking: BookingUseCases,
    private val showtimeId: String,
    private val movieId: String,
) : ViewModel() {

    private val _state = MutableStateFlow(SeatUiState())
    val state: StateFlow<SeatUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val movie = catalog.getMovieDetails(movieId).getOrNull()
            val showtime = catalog.getShowtimes(movieId).getOrDefault(emptyList())
                .firstOrNull { it.id == showtimeId }
            catalog.getSeatMap(showtimeId).fold(
                onSuccess = { map ->
                    _state.update {
                        it.copy(loading = false, movie = movie, showtime = showtime, seatMap = map)
                    }
                },
                onFailure = { e ->
                    _state.update { it.copy(loading = false, error = e.message ?: "Не удалось загрузить зал") }
                },
            )
        }
    }

    fun toggleSeat(seat: Seat) {
        if (seat.isOccupied) return
        _state.update { current ->
            val updated = current.selected.toMutableSet()
            when {
                seat.id in updated -> updated.remove(seat.id)
                updated.size >= MAX_SEATS -> return@update current
                else -> updated.add(seat.id)
            }
            current.copy(selected = updated)
        }
    }

    /** Persists the current selection as the active booking draft. */
    fun prepareDraft(): Boolean {
        val s = _state.value
        val map = s.seatMap ?: return false
        val movie = s.movie ?: return false
        val showtime = s.showtime ?: return false
        if (s.selectedSeats.isEmpty()) return false
        booking.setDraft(
            BookingDraft(
                movie = movie,
                showtime = showtime,
                seats = s.selectedSeats,
                pricePerSeat = s.selectedSeats.associate { it.id to map.priceOf(it) },
            ),
        )
        return true
    }
}
