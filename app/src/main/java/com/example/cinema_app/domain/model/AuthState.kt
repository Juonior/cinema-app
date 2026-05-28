package com.example.cinema_app.domain.model

/** Current authentication status that drives top-level navigation and feature gating. */
sealed interface AuthState {
    /** Still reading the persisted session. */
    data object Loading : AuthState

    /** No session — the login screen is shown. */
    data object Unauthenticated : AuthState

    /** Browsing as a guest: catalogue only, no booking/tickets/profile. */
    data object Guest : AuthState

    /** Signed-in user with full access. */
    data class Authenticated(val user: User) : AuthState

    val isAuthenticated: Boolean get() = this is Authenticated
    val isGuest: Boolean get() = this is Guest
}
