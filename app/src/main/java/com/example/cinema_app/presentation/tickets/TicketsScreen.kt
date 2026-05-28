package com.example.cinema_app.presentation.tickets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.presentation.components.EmptyState
import com.example.cinema_app.presentation.components.Pill
import com.example.cinema_app.presentation.components.PosterImage
import com.example.cinema_app.presentation.components.ZoomableQrCode
import com.example.cinema_app.presentation.theme.CinemaGradients
import com.example.cinema_app.presentation.theme.SurfaceElevated
import com.example.cinema_app.presentation.theme.SurfaceVariant
import com.example.cinema_app.presentation.theme.TextMuted
import com.example.cinema_app.presentation.theme.TextSecondary
import com.example.cinema_app.util.Formatters

@Composable
fun TicketsScreen(
    onBrowse: () -> Unit,
    onTicketClick: (String) -> Unit,
    viewModel: TicketsViewModel = viewModel(factory = TicketsViewModel.Factory),
) {
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()
    val now = remember(tickets) { System.currentTimeMillis() }
    val upcoming = tickets.filter { it.showtime.startEpochMillis >= now }
    val past = tickets.filter { it.showtime.startEpochMillis < now }

    var tab by remember { mutableIntStateOf(0) }
    val visible = if (tab == 0) upcoming else past

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Text(
            "Мои билеты",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp),
        )
        Spacer(Modifier.height(16.dp))
        SegmentedTabs(
            options = listOf("Активные (${upcoming.size})", "Прошедшие (${past.size})"),
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(16.dp))

        if (visible.isEmpty()) {
            EmptyState(
                title = if (tab == 0) "Нет активных билетов" else "Нет прошедших сеансов",
                subtitle = if (tab == 0) "Выберите фильм и забронируйте места" else "Здесь появится история ваших походов в кино",
                icon = Icons.Outlined.ConfirmationNumber,
                modifier = Modifier.weight(1f),
            )
            if (tab == 0) {
                Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    Text(
                        "Перейти к афише",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.clickable(onClick = onBrowse).padding(8.dp),
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(visible, key = { it.id }) { booking ->
                    TicketCard(booking, dimmed = tab == 1, onClick = { onTicketClick(booking.id) })
                }
            }
        }
    }
}

@Composable
private fun SegmentedTabs(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val isSelected = index == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .then(if (isSelected) Modifier.background(CinemaGradients.brand) else Modifier)
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) androidx.compose.ui.graphics.Color.White else TextMuted,
                )
            }
        }
    }
}

@Composable
private fun TicketCard(booking: Booking, dimmed: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (dimmed) 0.6f else 1f)
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceElevated)
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 96.dp)
                .clip(RoundedCornerShape(12.dp)),
        ) {
            PosterImage(url = booking.movie.posterUrl, title = booking.movie.title, modifier = Modifier.fillMaxSize())
        }
        Column(Modifier.weight(1f)) {
            Text(
                booking.movie.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                booking.showtime.cinemaName,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                Formatters.fullDateTime(booking.showtime.startEpochMillis),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pill(text = booking.showtime.format.label)
                Pill(text = "Места: ${booking.seatLabels}")
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ZoomableQrCode(
                data = booking.id,
                dimension = 72.dp,
                moduleCount = 21,
                caption = booking.movie.title,
            )
            Spacer(Modifier.height(6.dp))
            Text("Увеличить", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}
