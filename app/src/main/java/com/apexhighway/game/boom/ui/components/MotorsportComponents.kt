package com.apexhighway.game.boom.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.ui.theme.ApexColors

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
    Surface(
        modifier = modifier,
        shape = chamferShape(cutDp),
        color = containerColor,
        border = BorderStroke(1.dp, accent)
    ) {
        content()
    }
}

@Composable
fun RacingStripeBar(
    modifier: Modifier = Modifier,
    leftColor: Color = ApexColors.Gold,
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
