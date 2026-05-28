package com.example.cinema_app.presentation.components

import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider

private val InkDark = Color(0xFF0D0B14)
private val InkMuted = Color(0xFF6B6678)

/**
 * A [FakeQrCode] that opens a large, full-brightness version on tap so it can be
 * comfortably read by an entrance scanner.
 */
@Composable
fun ZoomableQrCode(
    data: String,
    modifier: Modifier = Modifier,
    dimension: Dp = 180.dp,
    moduleCount: Int = 25,
    caption: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    FakeQrCode(
        data = data,
        modifier = modifier.clickable { expanded = true },
        dimension = dimension,
        moduleCount = moduleCount,
    )
    if (expanded) {
        QrZoomDialog(data = data, caption = caption, onDismiss = { expanded = false })
    }
}

@Composable
private fun QrZoomDialog(data: String, caption: String?, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        MaximizeBrightness()
        val interaction = remember { MutableInteractionSource() }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .clickable(interactionSource = interaction, indication = null, onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            val qrSize = (maxWidth - 96.dp).coerceIn(220.dp, 340.dp)
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!caption.isNullOrBlank()) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.titleLarge,
                        color = InkDark,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(18.dp))
                }
                FakeQrCode(data = data, dimension = qrSize, moduleCount = 25)
                Spacer(Modifier.height(20.dp))
                Text(
                    text = data,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkDark,
                    letterSpacing = 2.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Поднесите код к сканеру на входе",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Temporarily forces the dialog window to full brightness for easier scanning. */
@Composable
private fun MaximizeBrightness() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = (view.parent as? DialogWindowProvider)?.window
        val previous = window?.attributes?.screenBrightness
        window?.let { w ->
            w.attributes = w.attributes.apply { screenBrightness = 1f }
        }
        onDispose {
            window?.let { w ->
                w.attributes = w.attributes.apply {
                    screenBrightness = previous ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                }
            }
        }
    }
}
