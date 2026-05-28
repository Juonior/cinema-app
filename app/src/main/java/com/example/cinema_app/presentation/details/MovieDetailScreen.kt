package com.example.cinema_app.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lock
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
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.Showtime
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.presentation.components.CircleIconButton
import com.example.cinema_app.presentation.components.ErrorState
import com.example.cinema_app.presentation.components.GenreChip
import com.example.cinema_app.presentation.components.LoadingState
import com.example.cinema_app.presentation.components.Pill
import com.example.cinema_app.presentation.components.PosterImage
import com.example.cinema_app.presentation.components.RatingBadge
import com.example.cinema_app.presentation.theme.CinemaGradients
import com.example.cinema_app.presentation.theme.Pink
import com.example.cinema_app.presentation.theme.SurfaceElevated
import com.example.cinema_app.presentation.theme.TextMuted
import com.example.cinema_app.presentation.theme.TextSecondary
import com.example.cinema_app.util.Formatters

@Composable
fun MovieDetailScreen(
    movieId: String,
    isAuthenticated: Boolean,
    onBack: () -> Unit,
    onShowtimeSelected: (String) -> Unit,
) {
    val viewModel: MovieDetailViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val container = appContainer()
                MovieDetailViewModel(container.catalogUseCases, container.favoritesUseCases, movieId)
            }
        },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        when {
            state.loading -> LoadingState(Modifier.fillMaxSize())
            state.error != null || state.movie == null -> ErrorState(
                message = state.error ?: "Фильм не найден",
                onRetry = viewModel::load,
                modifier = Modifier.fillMaxSize(),
            )
            else -> DetailContent(
                movie = state.movie!!,
                state = state,
                isAuthenticated = isAuthenticated,
                onSelectDay = viewModel::selectDay,
                onShowtimeSelected = onShowtimeSelected,
            )
        }

        CircleIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            onClick = onBack,
            contentDescription = "Назад",
            modifier = Modifier
                .statusBarsPadding()
                .padding(12.dp)
                .align(Alignment.TopStart),
        )

        if (state.movie != null) {
            CircleIconButton(
                icon = if (state.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                onClick = viewModel::toggleFavorite,
                contentDescription = "В избранное",
                tint = if (state.isFavorite) Pink else Color.White,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(12.dp)
                    .align(Alignment.TopEnd),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailContent(
    movie: Movie,
    state: MovieDetailUiState,
    isAuthenticated: Boolean,
    onSelectDay: (Long) -> Unit,
    onShowtimeSelected: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // ── Hero ──────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp),
        ) {
            PosterImage(url = movie.backdropUrl, title = movie.title, modifier = Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(CinemaGradients.heroScrim()))
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (movie.tagline.isNotEmpty()) {
                    Text(
                        text = movie.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(16.dp))
            // ── Meta row ──────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (movie.rating > 0) RatingBadge(rating = movie.rating, background = SurfaceElevated)
                MetaItem(icon = { Icon(Icons.Outlined.AccessTime, null, tint = TextSecondary, modifier = Modifier.size(16.dp)) }, text = Formatters.duration(movie.durationMinutes))
                Pill(text = movie.ageRating)
                Pill(text = movie.releaseYear.toString())
            }

            Spacer(Modifier.height(16.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                movie.genres.forEach { GenreChip(it) }
            }

            Spacer(Modifier.height(22.dp))
            Text("О фильме", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(8.dp))
            Text(
                text = movie.synopsis,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(Modifier.height(22.dp))
            InfoLine(label = "Режиссёр", value = movie.director)
            Spacer(Modifier.height(10.dp))
            InfoLine(label = "В ролях", value = movie.cast.joinToString(", "))

            Spacer(Modifier.height(28.dp))

            if (movie.isNowShowing) {
                SessionsSection(
                    state = state,
                    isAuthenticated = isAuthenticated,
                    onSelectDay = onSelectDay,
                    onShowtimeSelected = onShowtimeSelected,
                )
            } else {
                ComingSoonBanner()
            }
        }
        Spacer(Modifier.height(28.dp).navigationBarsPadding())
    }
}

@Composable
private fun MetaItem(icon: @Composable () -> Unit, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        icon()
        Text(text, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            modifier = Modifier.width(96.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SessionsSection(
    state: MovieDetailUiState,
    isAuthenticated: Boolean,
    onSelectDay: (Long) -> Unit,
    onShowtimeSelected: (String) -> Unit,
) {
    Text("Сеансы", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
    if (!isAuthenticated) {
        Spacer(Modifier.height(12.dp))
        GuestSessionsHint()
    }
    Spacer(Modifier.height(14.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(state.days, key = { it }) { day ->
            DayChip(
                dayMillis = day,
                selected = day == state.selectedDay,
                onClick = { onSelectDay(day) },
            )
        }
    }
    Spacer(Modifier.height(20.dp))

    val byCinema = state.showtimesForSelectedDay.groupBy { it.cinemaName }
    byCinema.forEach { (cinema, times) ->
        Text(cinema, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(10.dp))
        SessionTimes(times, onShowtimeSelected)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun GuestSessionsHint() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
        Text(
            "Войдите в аккаунт, чтобы выбрать места и купить билет",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SessionTimes(times: List<Showtime>, onShowtimeSelected: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        times.forEach { showtime -> TimeChip(showtime, onClick = { onShowtimeSelected(showtime.id) }) }
    }
}

@Composable
private fun TimeChip(showtime: Showtime, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .background(SurfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = Formatters.time(showtime.startEpochMillis),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "${showtime.format.label} · от ${Formatters.price(showtime.basePrice)}",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
private fun DayChip(dayMillis: Long, selected: Boolean, onClick: () -> Unit) {
    val container =
        if (selected) Modifier.background(CinemaGradients.brand)
        else Modifier.background(SurfaceElevated)
    Column(
        modifier = Modifier
            .width(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .then(container)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = Formatters.weekdayShort(dayMillis),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else TextMuted,
        )
        Text(
            text = Formatters.dayOfMonth(dayMillis),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun ComingSoonBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceElevated)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(CinemaGradients.brand),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Color.White)
        }
        Column {
            Text("Скоро в прокате", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text(
                "Сеансы появятся ближе к премьере",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}
