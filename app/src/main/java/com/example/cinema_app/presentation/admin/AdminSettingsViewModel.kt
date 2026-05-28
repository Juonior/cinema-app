package com.example.cinema_app.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.domain.model.Pricing
import com.example.cinema_app.domain.usecase.AdminUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminSettingsUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val twoD: String = "",
    val threeD: String = "",
    val imax: String = "",
    val fourDx: String = "",
    val saving: Boolean = false,
    val resetting: Boolean = false,
    val message: String? = null,
)

class AdminSettingsViewModel(private val admin: AdminUseCases) : ViewModel() {

    private val _state = MutableStateFlow(AdminSettingsUiState())
    val state: StateFlow<AdminSettingsUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            admin.getPricing().fold(
                onSuccess = { p ->
                    _state.update {
                        it.copy(
                            loading = false,
                            twoD = p.twoD.toString(),
                            threeD = p.threeD.toString(),
                            imax = p.imax.toString(),
                            fourDx = p.fourDx.toString(),
                        )
                    }
                },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message ?: "Не удалось загрузить цены") } },
            )
        }
    }

    fun onTwoD(v: String) = _state.update { it.copy(twoD = v.filterDigits(), message = null) }
    fun onThreeD(v: String) = _state.update { it.copy(threeD = v.filterDigits(), message = null) }
    fun onImax(v: String) = _state.update { it.copy(imax = v.filterDigits(), message = null) }
    fun onFourDx(v: String) = _state.update { it.copy(fourDx = v.filterDigits(), message = null) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val pricing = Pricing(
            twoD = s.twoD.toIntOrNull() ?: 0,
            threeD = s.threeD.toIntOrNull() ?: 0,
            imax = s.imax.toIntOrNull() ?: 0,
            fourDx = s.fourDx.toIntOrNull() ?: 0,
        )
        if (pricing.twoD <= 0 || pricing.threeD <= 0 || pricing.imax <= 0 || pricing.fourDx <= 0) {
            _state.update { it.copy(error = "Цены должны быть больше нуля", message = null) }
            return
        }
        _state.update { it.copy(saving = true, error = null, message = null) }
        viewModelScope.launch {
            admin.updatePricing(pricing).fold(
                onSuccess = { _state.update { it.copy(saving = false, message = "Цены обновлены") } },
                onFailure = { e -> _state.update { it.copy(saving = false, error = e.message ?: "Не удалось сохранить") } },
            )
        }
    }

    fun reset() {
        if (_state.value.resetting) return
        _state.update { it.copy(resetting = true, error = null, message = null) }
        viewModelScope.launch {
            admin.resetBookings().fold(
                onSuccess = { _state.update { it.copy(resetting = false, message = "База билетов сброшена к значениям по умолчанию") } },
                onFailure = { e -> _state.update { it.copy(resetting = false, error = e.message ?: "Не удалось сбросить базу") } },
            )
        }
    }

    private fun String.filterDigits() = filter { it.isDigit() }.take(6)

    companion object {
        val Factory = viewModelFactory {
            initializer { AdminSettingsViewModel(appContainer().adminUseCases) }
        }
    }
}
