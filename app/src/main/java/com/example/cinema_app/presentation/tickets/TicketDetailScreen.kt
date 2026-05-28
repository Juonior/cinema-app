package com.example.cinema_app.presentation.tickets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cinema_app.di.appContainer
import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.domain.model.Seat
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.SeatType
import com.example.cinema_app.presentation.components.CircleIconButton
import com.example.cinema_app.presentation.components.ErrorState
import com.example.cinema_app.presentation.components.LoadingState
import com.example.cinema_app.presentation.components.Pill
import com.example.cinema_app.presentation.components.PosterImage
import com.example.cinema_app.presentation.components.ZoomableQrCode
import com.example.cinema_app.presentation.theme.CinemaGradients
import com.example.cinema_app.presentation.theme.ErrorRed
import com.example.cinema_app.presentation.theme.Gold
import com.example.cinema_app.presentation.theme.SeatAvailable
import com.example.cinema_app.presentation.theme.SeatOccupied
import com.example.cinema_app.presentation.theme.SurfaceElevated
import com.example.cinema_app.presentation.theme.TextMuted
import com.example.cinema_app.presentation.theme.TextSecondary
import com.example.cinema_app.presentation.theme.Violet
import com.example.cinema_app.util.Formatters

@Composable
fun TicketDetailScreen(
    bookingId: String,
    onBack: () -> Unit,
) {
    val viewModel: TicketDetailViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val container = appContainer()
                TicketDetailViewModel(container.catalogUseCases, container.bookingUseCases, bookingId)
            }
        },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        when {
            state.loading -> LoadingState(Modifier.fillMaxSize())
            state.booking == null -> ErrorState(
                message = state.error ?: "Билет не найден",
                onRetry = viewModel::load,
                modifier = Modifier.fillMaxSize(),
            )
            else -> TicketDetailContent(
                booking = state.booking!!,
                seatMap = state.seatMap,
                cancelling = state.cancelling,
                error = state.error,
                onCancel = { viewModel.cancel(onBack) },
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
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TicketDetailContent(
    booking: Booking,
    seatMap: SeatMap?,
    cancelling: Boolean,
    error: String?,
    onCancel: () -> Unit,
) {
    val mySeats = booking.seats.map { it.id }.toSet()
    val canRefund = booking.showtime.startEpochMillis > System.currentTimeMillis()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Hero(booking)

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(18.dp))

            // ── Total + seats ─────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Сумма", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    Text(
                        Formatters.price(booking.totalPrice),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Pill(text = Formatters.relativeDay(booking.showtime.startEpochMillis))
            }

            Spacer(Modifier.height(20.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                booking.seats.forEach { seat ->
                    Pill(
                        text = "Ряд ${seat.rowLabel} · место ${seat.number}",
                        background = SurfaceElevated,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            SectionTitle("Зал и места")
            Spacer(Modifier.height(16.dp))
            if (seatMap != null) {
                HallMap(seatMap = seatMap, mySeats = mySeats)
            } else {
                Text(
                    "Схема зала недоступна",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }

            Spacer(Modifier.height(32.dp))
            SectionTitle("Билет")
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ZoomableQrCode(data = booking.id, dimension = 200.dp, caption = booking.movie.title)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        booking.id,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "Покажите код на входе · нажмите, чтобы увеличить",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
            SectionTitle("Детали")
            Spacer(Modifier.height(16.dp))
            DetailsCard(booking)

            if (canRefund) {
                Spacer(Modifier.height(20.dp))
                if (error != null) {
                    Text(
                        error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
                RefundButton(loading = cancelling, onClick = onCancel)
                Text(
                    "Сдать билет можно до начала сеанса. Деньги вернутся на счёт.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                )
            }

            Spacer(Modifier.height(28.dp).navigationBarsPadding())
        }
    }
}

@Composable
private fun RefundButton(loading: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, ErrorRed, RoundedCornerShape(16.dp))
            .clickable(enabled = !loading, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(color = ErrorRed, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
        } else {
            Text("Сдать билет", style = MaterialTheme.typography.titleMedium, color = ErrorRed)
        }
    }
}

@Composable
private fun Hero(booking: Booking) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp),
    ) {
        PosterImage(
            url = booking.movie.backdropUrl,
            title = booking.movie.title,
            modifier = Modifier.fillMaxSize(),
        )
        Box(Modifier.fillMaxSize().background(CinemaGradients.heroScrim()))
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(text = booking.showtime.format.label)
                Pill(text = booking.movie.ageRating)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = booking.movie.title,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${booking.showtime.cinemaName} · ${booking.showtime.hallName}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
}

@Composable
private fun HallMap(seatMap: SeatMap, mySeats: Set<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceElevated)
            .padding(vertical = 20.dp),
    ) {
        ScreenArc()
        Spacer(Modifier.height(20.dp))
        val byRow = seatMap.seats.groupBy { it.row }.toSortedMap()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            byRow.forEach { (_, seats) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        seats.first().rowLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.width(16.dp),
                    )
                    seats.sortedBy { it.column }.forEach { seat ->
                        if (seat.column == seatMap.columns / 2) Spacer(Modifier.width(10.dp))
                        SeatDot(seat = seat, mine = seat.id in mySeats)
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Legend()
    }
}

@Composable
private fun ScreenArc() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(26.dp)) {
            val path = Path().apply {
                moveTo(0f, size.height)
                quadraticTo(size.width / 2f, -size.height * 0.6f, size.width, size.height)
            }
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(listOf(Violet, Gold)),
                style = Stroke(width = 5f),
            )
        }
        Text(
            "ЭКРАН",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            letterSpacing = 5.sp,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun SeatDot(seat: Seat, mine: Boolean) {
    val color = when {
        mine -> Violet
        seat.isOccupied -> SeatOccupied
        else -> SeatAvailable
    }
    val border = if (!mine && !seat.isOccupied && seat.type == SeatType.VIP) Gold else Color.Transparent
    Box(
        modifier = Modifier
            .padding(2.5.dp)
            .size(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(color)
            .border(1.5.dp, border, RoundedCornerShape(6.dp)),
    )
}

@Composable
private fun Legend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        LegendItem(Violet, "Ваши места")
        Spacer(Modifier.width(16.dp))
        LegendItem(SeatOccupied, "Занято")
        Spacer(Modifier.width(16.dp))
        LegendItem(SeatAvailable, "Свободно")
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun DetailsCard(booking: Booking) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        InfoRow("Дата и время", Formatters.fullDateTime(booking.showtime.startEpochMillis))
        InfoRow("Кинотеатр", booking.showtime.cinemaName)
        InfoRow("Зал", booking.showtime.hallName)
        InfoRow("Формат", booking.showtime.format.label)
        InfoRow("Места", booking.seats.joinToString(", ") { "${it.rowLabel}${it.number}" })
        InfoRow("Код брони", booking.id)
        InfoRow("Куплено", Formatters.fullDateTime(booking.purchasedAtEpochMillis))
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextMuted, modifier = Modifier.width(110.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
        )
    }
}
