package com.example.cinema_app.presentation.seats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.domain.model.Seat
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.SeatType
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.presentation.components.CircleIconButton
import com.example.cinema_app.presentation.components.ErrorState
import com.example.cinema_app.presentation.components.GradientButton
import com.example.cinema_app.presentation.components.LoadingState
import com.example.cinema_app.presentation.theme.Gold
import com.example.cinema_app.presentation.theme.SeatAvailable
import com.example.cinema_app.presentation.theme.SeatOccupied
import com.example.cinema_app.presentation.theme.SurfaceElevated
import com.example.cinema_app.presentation.theme.TextMuted
import com.example.cinema_app.presentation.theme.TextSecondary
import com.example.cinema_app.presentation.theme.Violet
import com.example.cinema_app.util.Formatters

@Composable
fun SeatSelectionScreen(
    showtimeId: String,
    movieId: String,
    onBack: () -> Unit,
    onProceed: () -> Unit,
) {
    val viewModel: SeatSelectionViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val container = appContainer()
                SeatSelectionViewModel(container.catalogUseCases, container.bookingUseCases, showtimeId, movieId)
            }
        },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        Header(
            title = state.movie?.title ?: "Выбор мест",
            subtitle = state.showtime?.let {
                "${Formatters.relativeDay(it.startEpochMillis)}, ${Formatters.time(it.startEpochMillis)} · ${it.format.label}"
            },
            onBack = onBack,
        )

        when {
            state.loading -> LoadingState(Modifier.weight(1f))
            state.error != null || state.seatMap == null -> ErrorState(
                message = state.error ?: "Зал недоступен",
                onRetry = viewModel::load,
                modifier = Modifier.weight(1f),
            )
            else -> {
                val map = state.seatMap!!
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                ) {
                    ScreenIndicator()
                    Spacer(Modifier.height(28.dp))
                    SeatGrid(
                        map = map,
                        selected = state.selected,
                        onSeatClick = viewModel::toggleSeat,
                    )
                    Spacer(Modifier.height(28.dp))
                    Legend()
                    Spacer(Modifier.height(20.dp))
                }
                SummaryBar(
                    seatLabels = state.selectedSeats.joinToString(", ") { it.id },
                    count = state.selected.size,
                    total = state.total,
                    enabled = state.selected.isNotEmpty(),
                    onProceed = { if (viewModel.prepareDraft()) onProceed() },
                )
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String?, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            onClick = onBack,
            contentDescription = "Назад",
            background = MaterialTheme.colorScheme.surfaceVariant,
        )
        Column(Modifier.padding(start = 12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun ScreenIndicator() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(34.dp)) {
            val path = Path().apply {
                moveTo(0f, size.height)
                quadraticTo(size.width / 2f, -size.height * 0.6f, size.width, size.height)
            }
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(listOf(Violet, Gold)),
                style = Stroke(width = 6f),
            )
        }
        Text(
            "ЭКРАН",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            letterSpacing = 6.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun SeatGrid(
    map: SeatMap,
    selected: Set<String>,
    onSeatClick: (Seat) -> Unit,
) {
    val byRow = map.seats.groupBy { it.row }.toSortedMap()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        byRow.forEach { (_, seats) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    seats.first().rowLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.width(20.dp),
                )
                seats.sortedBy { it.column }.forEach { seat ->
                    // Aisle gap in the middle of the hall.
                    if (seat.column == map.columns / 2) Spacer(Modifier.width(14.dp))
                    SeatView(
                        seat = seat,
                        isSelected = seat.id in selected,
                        onClick = { onSeatClick(seat) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SeatView(seat: Seat, isSelected: Boolean, onClick: () -> Unit) {
    val color = when {
        seat.isOccupied -> SeatOccupied
        isSelected -> Violet
        else -> SeatAvailable
    }
    val borderColor = when {
        isSelected -> Violet
        seat.type == SeatType.VIP && !seat.isOccupied -> Gold
        else -> Color.Transparent
    }
    Box(
        modifier = Modifier
            .padding(3.dp)
            .size(26.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(color)
            .border(1.5.dp, borderColor, RoundedCornerShape(7.dp))
            .clickable(enabled = !seat.isOccupied, onClick = onClick),
    )
}

@Composable
private fun Legend() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        LegendItem(SeatAvailable, "Свободно", null)
        LegendItem(Violet, "Выбрано", null)
        LegendItem(SeatOccupied, "Занято", null)
        LegendItem(SeatAvailable, "VIP", Gold)
    }
}

@Composable
private fun LegendItem(color: Color, label: String, border: Color?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(color)
                .then(if (border != null) Modifier.border(1.5.dp, border, RoundedCornerShape(5.dp)) else Modifier),
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun SummaryBar(
    seatLabels: String,
    count: Int,
    total: Int,
    enabled: Boolean,
    onProceed: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(SurfaceElevated)
            .padding(20.dp)
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (count == 0) "Места не выбраны" else "$count ${seatsWord(count)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                )
                Text(
                    if (count == 0) "Выберите места на схеме" else seatLabels,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Итого", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                Text(
                    Formatters.price(total),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        GradientButton(
            text = "Продолжить",
            onClick = onProceed,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun seatsWord(count: Int): String {
    val mod10 = count % 10
    val mod100 = count % 100
    return when {
        mod10 == 1 && mod100 != 11 -> "место"
        mod10 in 2..4 && mod100 !in 12..14 -> "места"
        else -> "мест"
    }
}
