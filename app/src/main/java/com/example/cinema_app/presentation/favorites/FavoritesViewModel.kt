package com.example.cinema_app.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.usecase.CatalogUseCases
import com.example.cinema_app.domain.usecase.FavoritesUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val loading: Boolean = true,
    val movies: List<Movie> = emptyList(),
)

class FavoritesViewModel(
    private val favorites: FavoritesUseCases,
    private val catalog: CatalogUseCases,
) : ViewModel() {

    private val _state = MutableStateFlow(FavoritesUiState())
    val state: StateFlow<FavoritesUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            favorites.observeIds().collect { ids ->
                _state.update { it.copy(loading = true) }
                val movies = ids.mapNotNull { id -> catalog.getMovieDetails(id).getOrNull() }
                    .sortedBy { it.title }
                _state.update { FavoritesUiState(loading = false, movies = movies) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                FavoritesViewModel(container.favoritesUseCases, container.catalogUseCases)
            }
        }
    }
}
