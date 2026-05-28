package com.example.cinema_app.presentation.tickets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.usecase.BookingUseCases
import com.example.cinema_app.domain.usecase.CatalogUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TicketDetailUiState(
    val loading: Boolean = true,
    val booking: Booking? = null,
    val seatMap: SeatMap? = null,
    val error: String? = null,
    val cancelling: Boolean = false,
)

class TicketDetailViewModel(
    private val catalog: CatalogUseCases,
    private val booking: BookingUseCases,
    private val bookingId: String,
) : ViewModel() {

    private val _state = MutableStateFlow(TicketDetailUiState())
    val state: StateFlow<TicketDetailUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        val ticket = booking.getTicket(bookingId)
        if (ticket == null) {
            _state.update { it.copy(loading = false, error = "Билет не найден") }
            return
        }
        viewModelScope.launch {
            // Load the hall layout so we can highlight the booked seats in context.
            val map = catalog.getSeatMap(ticket.showtime.id).getOrNull()
            _state.update { it.copy(loading = false, booking = ticket, seatMap = map) }
        }
    }

    /** Refunds the ticket (allowed only before the screening starts). */
    fun cancel(onSuccess: () -> Unit) {
        val current = _state.value.booking ?: return
        if (_state.value.cancelling) return
        _state.update { it.copy(cancelling = true, error = null) }
        viewModelScope.launch {
            booking.cancelBooking(current.id).fold(
                onSuccess = { onSuccess() },
                onFailure = { e ->
                    _state.update { it.copy(cancelling = false, error = e.message ?: "Не удалось сдать билет") }
                },
            )
        }
    }
}
