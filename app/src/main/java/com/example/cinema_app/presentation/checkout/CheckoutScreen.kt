package com.example.cinema_app.presentation.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cinema_app.domain.model.BookingDraft
import com.example.cinema_app.presentation.components.CinemaTopAppBar
import com.example.cinema_app.presentation.components.EmptyState
import com.example.cinema_app.presentation.components.GradientButton
import com.example.cinema_app.presentation.components.PosterImage
import com.example.cinema_app.presentation.theme.SurfaceElevated
import com.example.cinema_app.presentation.theme.SuccessGreen
import com.example.cinema_app.presentation.theme.TextMuted
import com.example.cinema_app.presentation.theme.TextSecondary
import com.example.cinema_app.util.Formatters

private data class PayMethod(val title: String, val subtitle: String, val icon: ImageVector)

@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onPaid: (String) -> Unit,
    viewModel: CheckoutViewModel = viewModel(factory = CheckoutViewModel.Factory),
) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val processing by viewModel.processing.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        CinemaTopAppBar(title = "Оформление", onBack = onBack)

        val currentDraft = draft
        if (currentDraft == null) {
            EmptyState(
                title = "Заказ не найден",
                subtitle = "Вернитесь и выберите места заново",
                modifier = Modifier.weight(1f),
            )
        } else {
            CheckoutContent(
                draft = currentDraft,
                processing = processing,
                error = error,
                onPay = { viewModel.pay(onPaid) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CheckoutContent(
    draft: BookingDraft,
    processing: Boolean,
    error: String?,
    onPay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val methods = remember {
        listOf(
            PayMethod("Банковская карта", "•••• 4242", Icons.Outlined.CreditCard),
            PayMethod("СБП", "Система быстрых платежей", Icons.Outlined.AccountBalanceWallet),
            PayMethod("Наличные в кассе", "Оплата при получении", Icons.Outlined.Payments),
        )
    }
    var selectedMethod by remember { mutableIntStateOf(0) }

    Column(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            OrderSummary(draft)
            Spacer(Modifier.height(20.dp))
            PriceBreakdown(draft)
            Spacer(Modifier.height(24.dp))

            Text("Способ оплаты", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(12.dp))
            methods.forEachIndexed { index, method ->
                PaymentOption(
                    method = method,
                    selected = index == selectedMethod,
                    onClick = { selectedMethod = index },
                )
                if (index != methods.lastIndex) Spacer(Modifier.height(10.dp))
            }

            if (error != null) {
                Spacer(Modifier.height(16.dp))
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(20.dp))
        }

        // Bottom pay bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(SurfaceElevated)
                .padding(20.dp)
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("К оплате", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                Text(
                    Formatters.price(draft.total),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            GradientButton(
                text = "Оплатить ${Formatters.price(draft.total)}",
                onClick = onPay,
                loading = processing,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun OrderSummary(draft: BookingDraft) {
    Spacer(Modifier.height(16.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceElevated)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 70.dp, height = 104.dp)
                .clip(RoundedCornerShape(12.dp)),
        ) {
            PosterImage(url = draft.movie.posterUrl, title = draft.movie.title, modifier = Modifier.fillMaxSize())
        }
        Column(Modifier.weight(1f)) {
            Text(
                draft.movie.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(6.dp))
            SummaryLine("Кинотеатр", draft.showtime.cinemaName)
            SummaryLine("Зал", draft.showtime.hallName)
            SummaryLine("Сеанс", Formatters.fullDateTime(draft.showtime.startEpochMillis))
            SummaryLine("Формат", draft.showtime.format.label)
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(modifier = Modifier.padding(top = 2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.width(78.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
private fun PriceBreakdown(draft: BookingDraft) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceElevated)
            .padding(16.dp),
    ) {
        Text("Места", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(10.dp))
        draft.seats.forEach { seat ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "Ряд ${seat.rowLabel}, место ${seat.number} · ${seat.type.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                Text(
                    Formatters.price(draft.pricePerSeat[seat.id] ?: 0),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

@Composable
private fun PaymentOption(method: PayMethod, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceElevated)
            .border(
                width = 1.5.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(method.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(method.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text(method.subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Icon(
            imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) SuccessGreen else TextMuted,
        )
    }
}
