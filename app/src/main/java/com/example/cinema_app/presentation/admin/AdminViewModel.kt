package com.example.cinema_app.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.domain.model.AdminStats
import com.example.cinema_app.domain.usecase.AdminUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val stats: AdminStats? = null,
)

class AdminViewModel(private val admin: AdminUseCases) : ViewModel() {

    private val _state = MutableStateFlow(AdminUiState())
    val state: StateFlow<AdminUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            admin.getStats().fold(
                onSuccess = { stats -> _state.update { it.copy(loading = false, stats = stats) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message ?: "Не удалось загрузить статистику") } },
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { AdminViewModel(appContainer().adminUseCases) }
        }
    }
}
