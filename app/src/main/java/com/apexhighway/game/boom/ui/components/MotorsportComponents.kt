package com.apexhighway.game.boom.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.ui.theme.ApexColors

/**
 * Chamfered motorsport cockpit card shape with angled top-left and bottom-right corners.
 */
fun chamferShape(cutDp: Dp = 12.dp): Shape = GenericShape { size, _ ->
    val c = (cutDp.value * (size.minDimension / 120f).coerceIn(0.6f, 2.2f))
        .coerceAtMost(size.minDimension * 0.35f)
    moveTo(c, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height - c)
    lineTo(size.width - c, size.height)
    lineTo(0f, size.height)
    lineTo(0f, c)
    close()
}

@Composable
fun ApexPanel(
    modifier: Modifier = Modifier,
    accent: Color = ApexColors.Hairline,
    containerColor: Color = ApexColors.CarbonPanel,
    cutDp: Dp = 12.dp,
    content: @Composable () -> Unit
) {
    val shape = chamferShape(cutDp)
    Surface(
        modifier = modifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, accent)
    ) {
        content()
    }
}

@Composable
fun CoinPill(
    amountText: String,
    modifier: Modifier = Modifier,
    borderColor: Color = Color(0x66FACC15)
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = ApexColors.CarbonPanel,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AssetImage(
                assetPath = "star-coin.gif",
                contentDescription = "Star Coins",
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.headlineSmall,
                color = ApexColors.Gold
            )
        }
    }
}

@Composable
fun RacingStripeBar(
    modifier: Modifier = Modifier,
    leftColor: Color = ApexColors.Amber,
    rightColor: Color = ApexColors.Cyan
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        leftColor,
                        rightColor,
                        Color.Transparent
                    )
                )
            )
    )
}

/**
 * Multi-segment shift-light tachometer bar (cyan -> amber -> coral).
 */
@Composable
fun SegmentedSpeedGauge(
    progress: Float,
    modifier: Modifier = Modifier,
    segments: Int = 14
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(modifier = modifier.height(6.dp)) {
        val gap = 3.dp.toPx()
        val totalGap = gap * (segments - 1)
        val segW = ((size.width - totalGap) / segments).coerceAtLeast(2f)
        val activeCount = (clamped * segments + 0.45f).toInt().coerceIn(0, segments)
        for (i in 0 until segments) {
            val lit = i < activeCount
            val segColor = when {
                !lit -> Color(0x26FFFFFF)
                i >= segments - 4 -> ApexColors.NitroCoral
                i >= segments - 8 -> ApexColors.Amber
                else -> ApexColors.Cyan
            }
            drawRoundRect(
                color = segColor,
                topLeft = Offset(i * (segW + gap), 0f),
                size = Size(segW, size.height),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}

@Composable
fun TelemetryChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    ApexPanel(
        modifier = modifier,
        accent = accent.copy(alpha = 0.42f),
        cutDp = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(24.dp)
                    .background(accent, RoundedCornerShape(999.dp))
            )
            androidx.compose.foundation.layout.Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ApexColors.MutedText
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    color = accent
                )
            }
        }
    }
}
