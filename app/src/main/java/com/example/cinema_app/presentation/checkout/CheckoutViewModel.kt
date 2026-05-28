package com.example.cinema_app.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.domain.model.BookingDraft
import com.example.cinema_app.domain.usecase.BookingUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CheckoutViewModel(private val booking: BookingUseCases) : ViewModel() {

    val draft: StateFlow<BookingDraft?> = booking.observeDraft()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _processing = MutableStateFlow(false)
    val processing: StateFlow<Boolean> = _processing.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun pay(onSuccess: (String) -> Unit) {
        if (_processing.value) return
        _processing.update { true }
        _error.update { null }
        viewModelScope.launch {
            booking.confirmBooking().fold(
                onSuccess = { created ->
                    _processing.update { false }
                    onSuccess(created.id)
                },
                onFailure = { e ->
                    _processing.update { false }
                    _error.update { e.message ?: "Не удалось оплатить" }
                },
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { CheckoutViewModel(appContainer().bookingUseCases) }
        }
    }
}
