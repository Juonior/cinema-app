package com.example.cinema_app.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.usecase.CatalogUseCases
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val loading: Boolean = false,
    val searched: Boolean = false,
    val results: List<Movie> = emptyList(),
)

class SearchViewModel(private val catalog: CatalogUseCases) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        searchJob?.cancel()
        if (query.isBlank()) {
            _state.update { it.copy(results = emptyList(), loading = false, searched = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(300) // debounce keystrokes
            _state.update { it.copy(loading = true) }
            val results = catalog.searchMovies(query).getOrDefault(emptyList())
            _state.update { it.copy(loading = false, searched = true, results = results) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { SearchViewModel(appContainer().catalogUseCases) }
        }
    }
}
