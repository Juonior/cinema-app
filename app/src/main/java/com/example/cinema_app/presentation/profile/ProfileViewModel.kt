package com.example.cinema_app.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.domain.model.AuthState
import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.model.User
import com.example.cinema_app.domain.usecase.AuthUseCases
import com.example.cinema_app.domain.usecase.BookingUseCases
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val auth: AuthUseCases,
    private val booking: BookingUseCases,
) : ViewModel() {

    val user: StateFlow<User?> = auth.observeAuthState()
        .map { (it as? AuthState.Authenticated)?.user }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val tickets: StateFlow<List<Booking>> = booking.observeTickets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch { booking.refreshTickets() }
    }

    fun logout() {
        viewModelScope.launch { auth.logout() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                ProfileViewModel(container.authUseCases, container.bookingUseCases)
            }
        }
    }
}
