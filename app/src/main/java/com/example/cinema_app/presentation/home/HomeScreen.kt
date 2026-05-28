package com.example.cinema_app.presentation.home

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.User
import com.example.cinema_app.presentation.components.ErrorState
import com.example.cinema_app.presentation.components.GenreChip
import com.example.cinema_app.presentation.components.LoadingState
import com.example.cinema_app.presentation.components.MoviePosterCard
import com.example.cinema_app.presentation.components.PosterImage
import com.example.cinema_app.presentation.components.Pill
import com.example.cinema_app.presentation.components.RatingBadge
import com.example.cinema_app.presentation.components.SectionHeader
import com.example.cinema_app.presentation.theme.CinemaGradients
import com.example.cinema_app.presentation.theme.SurfaceVariant
import com.example.cinema_app.presentation.theme.TextMuted
import com.example.cinema_app.presentation.theme.TextSecondary
import com.example.cinema_app.util.Formatters

@Composable
fun HomeScreen(
    currentUser: User?,
    onMovieClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onAvatarClick: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when {
        state.loading -> LoadingState(Modifier.fillMaxSize())
        state.error != null -> ErrorState(
            message = state.error!!,
            onRetry = viewModel::load,
            modifier = Modifier.fillMaxSize(),
        )
        else -> HomeContent(state, currentUser, onMovieClick, onSearchClick, onAvatarClick)
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    currentUser: User?,
    onMovieClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onAvatarClick: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item { HomeHeader(currentUser, onSearchClick, onAvatarClick) }
        item { Spacer(Modifier.height(20.dp)) }
        item { FeaturedCarousel(state.featured, onMovieClick) }
        item { Spacer(Modifier.height(28.dp)) }
        item {
            SectionHeader(
                title = "Сейчас в кино",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(14.dp))
            MovieRail(state.nowShowing, onMovieClick)
        }
        item { Spacer(Modifier.height(28.dp)) }
        item {
            SectionHeader(
                title = "Скоро на экранах",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(14.dp))
            MovieRail(state.comingSoon, onMovieClick)
        }
    }
}

@Composable
private fun HomeHeader(
    currentUser: User?,
    onSearchClick: () -> Unit,
    onAvatarClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (currentUser != null) "Привет, ${currentUser.name}" else "Вы зашли как гость",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextMuted,
                )
                Text(
                    "Афиша",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            HomeAvatar(currentUser = currentUser, onClick = onAvatarClick)
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceVariant)
                .clickable(onClick = onSearchClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Filled.Search, contentDescription = null, tint = TextMuted)
            Text("Поиск фильмов и жанров", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun HomeAvatar(currentUser: User?, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(CinemaGradients.brand)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (currentUser != null) {
            PosterImage(
                url = currentUser.avatarUrl,
                title = currentUser.name,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
            )
        } else {
            Text("Г", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun FeaturedCarousel(movies: List<Movie>, onMovieClick: (String) -> Unit) {
    if (movies.isEmpty()) return
    val pagerState = rememberPagerState { movies.size }
    Column {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            pageSpacing = 14.dp,
        ) { page ->
            FeaturedCard(movie = movies[page], onClick = { onMovieClick(movies[page].id) })
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(movies.size) { index ->
                val selected = pagerState.currentPage == index
                val width by animateDpAsState(if (selected) 22.dp else 7.dp, label = "dot")
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(7.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary else SurfaceVariant,
                        ),
                )
            }
        }
    }
}

@Composable
private fun FeaturedCard(movie: Movie, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(430.dp)
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick),
    ) {
        PosterImage(
            url = movie.backdropUrl,
            title = movie.title,
            modifier = Modifier.fillMaxSize(),
        )
        Box(Modifier.fillMaxSize().background(CinemaGradients.posterScrim()))
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(22.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                movie.genres.take(2).forEach { GenreChip(it) }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = movie.title,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RatingBadge(rating = movie.rating)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        Formatters.duration(movie.durationMinutes),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                }
                Pill(text = movie.ageRating)
            }
        }
    }
}

@Composable
private fun MovieRail(movies: List<Movie>, onMovieClick: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(movies, key = { it.id }) { movie ->
            MoviePosterCard(movie = movie, onClick = { onMovieClick(movie.id) })
        }
    }
}
