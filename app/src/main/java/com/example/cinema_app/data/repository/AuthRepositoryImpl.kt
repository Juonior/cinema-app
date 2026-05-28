package com.example.cinema_app.data.repository

import com.example.cinema_app.data.local.SessionLocalDataSource
import com.example.cinema_app.data.remote.AuthRemoteDataSource
import com.example.cinema_app.data.remote.TokenProvider
import com.example.cinema_app.domain.model.AuthState
import com.example.cinema_app.domain.model.User
import com.example.cinema_app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

/**
 * Data-layer [AuthRepository]: authenticates via [AuthRemoteDataSource], persists the
 * session through [SessionLocalDataSource] and keeps [TokenProvider] (read by the
 * network interceptor) in sync.
 */
class AuthRepositoryImpl(
    private val remote: AuthRemoteDataSource,
    private val session: SessionLocalDataSource,
    private val tokenProvider: TokenProvider,
) : AuthRepository {

    override val authState: Flow<AuthState> = session.authState

    override suspend fun login(email: String, password: String): Result<User> = runCatching {
        val result = remote.login(email, password)
        tokenProvider.token = result.token
        session.saveAuthenticated(result.user, result.token)
        result.user
    }

    override suspend fun register(name: String, email: String, password: String): Result<User> = runCatching {
        val result = remote.register(name, email, password)
        tokenProvider.token = result.token
        session.saveAuthenticated(result.user, result.token)
        result.user
    }

    override suspend fun continueAsGuest() {
        tokenProvider.token = null
        session.saveGuest()
    }

    override suspend fun logout() {
        tokenProvider.token = null
        session.clear()
    }

    override suspend fun requireLogin() {
        tokenProvider.token = null
        session.clear()
    }
}
