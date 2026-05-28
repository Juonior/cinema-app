package com.example.cinema_app.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.domain.model.AuthState
import com.example.cinema_app.domain.usecase.AuthUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { LOGIN, REGISTER }

data class AuthFormState(
    val mode: AuthMode = AuthMode.LOGIN,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
)

class AuthViewModel(private val auth: AuthUseCases) : ViewModel() {

    val authState: StateFlow<AuthState> = auth.observeAuthState()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthState.Loading)

    private val _form = MutableStateFlow(AuthFormState())
    val form: StateFlow<AuthFormState> = _form.asStateFlow()

    fun setMode(mode: AuthMode) = _form.update { it.copy(mode = mode, error = null) }
    fun onNameChange(value: String) = _form.update { it.copy(name = value, error = null) }
    fun onEmailChange(value: String) = _form.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _form.update { it.copy(password = value, error = null) }

    fun submit() {
        val state = _form.value
        if (state.loading) return
        validate(state)?.let { message ->
            _form.update { it.copy(error = message) }
            return
        }
        _form.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result = when (state.mode) {
                AuthMode.LOGIN -> auth.login(state.email.trim(), state.password)
                AuthMode.REGISTER -> auth.register(state.name.trim(), state.email.trim(), state.password)
            }
            result.onFailure { e ->
                _form.update { it.copy(loading = false, error = e.message ?: "Не удалось войти") }
            }
            // On success the persisted auth state changes and the root navigates away;
            // this ViewModel (and its form) is discarded with the auth screen.
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch { auth.continueAsGuest() }
    }

    /** Drops the guest session so the login screen is shown (guest tapped a gated action). */
    fun requireLogin() {
        viewModelScope.launch { auth.requireLogin() }
    }

    private fun validate(state: AuthFormState): String? = when {
        state.mode == AuthMode.REGISTER && state.name.isBlank() -> "Введите имя"
        !EMAIL_REGEX.matches(state.email.trim()) -> "Введите корректный email"
        state.password.length < 4 -> "Пароль должен быть не короче 4 символов"
        else -> null
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

        val Factory = viewModelFactory {
            initializer { AuthViewModel(appContainer().authUseCases) }
        }
    }
}
