package com.example.cinema_app.domain.usecase

import com.example.cinema_app.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObserveFavoriteIdsUseCase(private val repository: FavoritesRepository) {
    operator fun invoke(): Flow<Set<String>> = repository.favoriteIds
}

class IsFavoriteUseCase(private val repository: FavoritesRepository) {
    operator fun invoke(movieId: String): Flow<Boolean> =
        repository.favoriteIds.map { movieId in it }
}

class ToggleFavoriteUseCase(private val repository: FavoritesRepository) {
    suspend operator fun invoke(movieId: String) = repository.toggle(movieId)
}

class FavoritesUseCases(
    val observeIds: ObserveFavoriteIdsUseCase,
    val isFavorite: IsFavoriteUseCase,
    val toggle: ToggleFavoriteUseCase,
)
