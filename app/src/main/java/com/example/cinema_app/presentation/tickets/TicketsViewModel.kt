package com.example.cinema_app.presentation.tickets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.usecase.BookingUseCases
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TicketsViewModel(private val booking: BookingUseCases) : ViewModel() {

    val tickets: StateFlow<List<Booking>> = booking.observeTickets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { booking.refreshTickets() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { TicketsViewModel(appContainer().bookingUseCases) }
        }
    }
}
