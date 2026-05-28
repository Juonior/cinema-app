package com.example.cinema_app.presentation.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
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
import com.example.cinema_app.domain.model.CinemaStats
import com.example.cinema_app.domain.model.MovieStats
import com.example.cinema_app.presentation.components.CinemaTopAppBar
import com.example.cinema_app.presentation.components.CircleIconButton
import com.example.cinema_app.presentation.components.ErrorState
import com.example.cinema_app.presentation.components.LoadingState
import com.example.cinema_app.presentation.theme.CinemaGradients
import com.example.cinema_app.presentation.theme.SurfaceElevated
import com.example.cinema_app.presentation.theme.SurfaceVariant
import com.example.cinema_app.presentation.theme.TextMuted
import com.example.cinema_app.presentation.theme.TextSecondary
import com.example.cinema_app.util.Formatters

@Composable
fun AdminScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: AdminViewModel = viewModel(factory = AdminViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        CinemaTopAppBar(
            title = "Аналитика",
            onBack = onBack,
            actions = {
                CircleIconButton(
                    icon = Icons.Outlined.Settings,
                    onClick = onOpenSettings,
                    contentDescription = "Настройки",
                    background = MaterialTheme.colorScheme.surfaceVariant,
                )
            },
        )
        when {
            state.loading -> LoadingState(Modifier.weight(1f))
            state.stats == null -> ErrorState(
                message = state.error ?: "Нет данных",
                onRetry = viewModel::load,
                modifier = Modifier.weight(1f),
            )
            else -> {
                val stats = state.stats!!
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                ) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiCard("Выручка", Formatters.price(stats.totalRevenue), highlight = true, modifier = Modifier.weight(1f))
                        KpiCard("Средний чек", Formatters.price(stats.averageTicketPrice), modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiCard("Продано мест", stats.totalTicketsSold.toString(), modifier = Modifier.weight(1f))
                        KpiCard("Броней", stats.totalBookings.toString(), modifier = Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(28.dp))
                    Text("Выручка по кинотеатрам", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(14.dp))
                    val maxRevenue = stats.cinemas.maxOfOrNull { it.revenue } ?: 0
                    stats.cinemas.forEach { cinema ->
                        CinemaRow(cinema, maxRevenue)
                        Spacer(Modifier.height(14.dp))
                    }

                    Spacer(Modifier.height(14.dp))
                    Text("Топ фильмов по выручке", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(14.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(SurfaceElevated),
                    ) {
                        stats.topMovies.forEachIndexed { index, movie ->
                            MovieRow(index + 1, movie)
                        }
                    }
                    Spacer(Modifier.height(28.dp).navigationBarsPadding())
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, modifier: Modifier = Modifier, highlight: Boolean = false) {
    val bg = if (highlight) Modifier.background(CinemaGradients.brand) else Modifier.background(SurfaceElevated)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .then(bg)
            .padding(16.dp),
    ) {
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = if (highlight) Color.White else MaterialTheme.colorScheme.onBackground,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (highlight) Color.White.copy(alpha = 0.85f) else TextMuted,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun CinemaRow(cinema: CinemaStats, maxRevenue: Int) {
    val fraction = if (maxRevenue > 0) cinema.revenue.toFloat() / maxRevenue else 0f
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(cinema.cinemaName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text(Formatters.price(cinema.revenue), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(SurfaceVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(CinemaGradients.brand),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "${cinema.ticketsSold} мест · ${cinema.bookings} броней",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
    }
}

@Composable
private fun MovieRow(rank: Int, movie: MovieStats) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("$rank", style = MaterialTheme.typography.titleMedium, color = TextMuted)
        Column(Modifier.weight(1f)) {
            Text(
                movie.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text("${movie.ticketsSold} мест", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Text(Formatters.price(movie.revenue), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
    }
}
