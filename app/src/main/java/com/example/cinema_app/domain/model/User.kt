package com.example.cinema_app.domain.model

/** Signed-in account shown on the profile screen. */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatarUrl: String,
    val loyaltyPoints: Int,
    val memberSince: Int,        // year
    val role: UserRole = UserRole.USER,
) {
    val isAdmin: Boolean get() = role == UserRole.ADMIN
}
