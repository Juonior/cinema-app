package com.example.cinema_app.domain.repository

import kotlinx.coroutines.flow.Flow

/** Locally-persisted favorite movie ids. */
interface FavoritesRepository {
    val favoriteIds: Flow<Set<String>>
    suspend fun toggle(movieId: String)
    suspend fun isFavorite(movieId: String): Boolean
}
