package com.example.cinema_app.domain.repository

import com.example.cinema_app.domain.model.AuthState
import com.example.cinema_app.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Authentication & session contract. The session is persisted locally so it
 * survives process death; a real backend impl would also hold an access token.
 */
interface AuthRepository {
    /** Persisted session as a stream. Emits [AuthState.Unauthenticated] when empty. */
    val authState: Flow<AuthState>

    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(name: String, email: String, password: String): Result<User>
    suspend fun continueAsGuest()
    suspend fun logout()

    /** Drops the current (guest) session so the login screen is shown again. */
    suspend fun requireLogin()
}
