package com.example.cinema_app.presentation.checkout

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cinema_app.CinemaApplication
import com.example.cinema_app.domain.model.Booking
import com.example.cinema_app.presentation.components.EmptyState
import com.example.cinema_app.presentation.components.GradientButton
import com.example.cinema_app.presentation.components.ZoomableQrCode
import com.example.cinema_app.presentation.theme.CinemaGradients
import com.example.cinema_app.presentation.theme.SurfaceElevated
import com.example.cinema_app.presentation.theme.TextMuted
import com.example.cinema_app.presentation.theme.TextSecondary
import com.example.cinema_app.util.Formatters

@Composable
fun BookingSuccessScreen(
    bookingId: String,
    onDone: () -> Unit,
    onViewTickets: () -> Unit,
) {
    val context = LocalContext.current
    val booking = remember(bookingId) {
        (context.applicationContext as CinemaApplication).container.bookingUseCases.getTicket(bookingId)
    }

    if (booking == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            EmptyState(
                title = "Билет не найден",
                subtitle = "Проверьте раздел «Билеты»",
                modifier = Modifier.fillMaxSize(),
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(40.dp))
        SuccessCheck()
        Spacer(Modifier.height(24.dp))
        Text(
            "Оплачено!",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Билеты сохранены в разделе «Билеты». Покажите QR-код на входе.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        TicketCard(booking)
        Spacer(Modifier.height(28.dp))
        GradientButton(
            text = "Мои билеты",
            onClick = onViewTickets,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "На главную",
            style = MaterialTheme.typography.titleMedium,
            color = TextMuted,
            modifier = Modifier
                .clickable(onClick = onDone)
                .padding(12.dp),
        )
        Spacer(Modifier.height(20.dp).navigationBarsPadding())
    }
}

@Composable
private fun SuccessCheck() {
    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.3f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "check-scale",
    )
    LaunchedEffect(Unit) { visible = true }
    Box(
        modifier = Modifier
            .size(96.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(CinemaGradients.brand),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Filled.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(48.dp),
        )
    }
}

@Composable
private fun TicketCard(booking: Booking) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(SurfaceElevated)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            booking.movie.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            "${booking.showtime.cinemaName} · ${booking.showtime.hallName}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        ZoomableQrCode(data = booking.id, dimension = 190.dp, caption = booking.movie.title)
        Spacer(Modifier.height(8.dp))
        Text(
            "Нажмите на код, чтобы увеличить",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TicketField("Сеанс", Formatters.fullDateTime(booking.showtime.startEpochMillis))
            TicketField("Формат", booking.showtime.format.label, alignEnd = true)
        }
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TicketField("Места", booking.seatLabels)
            TicketField("Код брони", booking.id, alignEnd = true)
        }
    }
}

@Composable
private fun TicketField(label: String, value: String, alignEnd: Boolean = false) {
    Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            value,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
