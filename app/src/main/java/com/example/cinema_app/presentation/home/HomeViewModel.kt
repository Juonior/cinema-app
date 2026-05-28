package com.example.cinema_app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.usecase.CatalogUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val featured: List<Movie> = emptyList(),
    val nowShowing: List<Movie> = emptyList(),
    val comingSoon: List<Movie> = emptyList(),
)

class HomeViewModel(private val catalog: CatalogUseCases) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            catalog.getNowShowing().fold(
                onSuccess = { movies ->
                    _state.update {
                        it.copy(
                            loading = false,
                            nowShowing = movies,
                            featured = movies.sortedByDescending { m -> m.rating }.take(5),
                            comingSoon = catalog.getComingSoon().getOrDefault(emptyList()),
                        )
                    }
                },
                onFailure = { e ->
                    _state.update { it.copy(loading = false, error = e.message ?: "Ошибка загрузки") }
                },
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { HomeViewModel(appContainer().catalogUseCases) }
        }
    }
}
