package com.example.cinema_app.data.repository

import com.example.cinema_app.data.local.FavoritesLocalDataSource
import com.example.cinema_app.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FavoritesRepositoryImpl(
    private val local: FavoritesLocalDataSource,
) : FavoritesRepository {
    override val favoriteIds: Flow<Set<String>> = local.favoriteIds
    override suspend fun toggle(movieId: String) = local.toggle(movieId)
    override suspend fun isFavorite(movieId: String): Boolean = local.favoriteIds.first().contains(movieId)
}
