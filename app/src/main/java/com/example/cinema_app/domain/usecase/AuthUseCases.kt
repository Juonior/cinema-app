package com.example.cinema_app.domain.usecase

import com.example.cinema_app.domain.model.AuthState
import com.example.cinema_app.domain.model.User
import com.example.cinema_app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveAuthStateUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Flow<AuthState> = repository.authState
}

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): Result<User> =
        repository.login(email, password)
}

class RegisterUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(name: String, email: String, password: String): Result<User> =
        repository.register(name, email, password)
}

class ContinueAsGuestUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.continueAsGuest()
}

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}

class RequireLoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.requireLogin()
}

/** Bundle of authentication use cases. */
class AuthUseCases(
    val observeAuthState: ObserveAuthStateUseCase,
    val login: LoginUseCase,
    val register: RegisterUseCase,
    val continueAsGuest: ContinueAsGuestUseCase,
    val logout: LogoutUseCase,
    val requireLogin: RequireLoginUseCase,
)
