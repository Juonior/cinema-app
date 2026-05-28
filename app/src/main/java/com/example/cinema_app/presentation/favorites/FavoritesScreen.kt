package com.example.cinema_app.presentation.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cinema_app.presentation.components.CinemaTopAppBar
import com.example.cinema_app.presentation.components.EmptyState
import com.example.cinema_app.presentation.components.LoadingState
import com.example.cinema_app.presentation.components.MovieListItem

@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onMovieClick: (String) -> Unit,
    viewModel: FavoritesViewModel = viewModel(factory = FavoritesViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        CinemaTopAppBar(title = "Избранное", onBack = onBack)
        when {
            state.loading -> LoadingState(Modifier.weight(1f))
            state.movies.isEmpty() -> EmptyState(
                title = "Пока пусто",
                subtitle = "Отмечайте фильмы сердечком на странице фильма — они появятся здесь",
                icon = Icons.Outlined.FavoriteBorder,
                modifier = Modifier.weight(1f),
            )
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                items(state.movies, key = { it.id }) { movie ->
                    MovieListItem(movie = movie, onClick = { onMovieClick(movie.id) })
                }
            }
        }
    }
}
