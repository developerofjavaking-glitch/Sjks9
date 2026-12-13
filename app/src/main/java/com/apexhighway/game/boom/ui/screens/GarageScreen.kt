package com.apexhighway.game.boom.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asComposeColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.R
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.PaintFinish
import com.apexhighway.game.boom.model.PlayerCarSpec
import com.apexhighway.game.boom.ui.components.AssetImage
import com.apexhighway.game.boom.ui.components.CoinPill
import com.apexhighway.game.boom.ui.components.RacingStripeBar
import com.apexhighway.game.boom.ui.components.chamferShape
import com.apexhighway.game.boom.ui.theme.ApexColors

@Composable
fun GarageScreen(
    progress: PlayerProgress,
    onSelectOrBuyCar: (PlayerCarSpec) -> Unit,
    onSelectOrBuyPaint: (PaintFinish) -> Unit,
    onBack: () -> Unit
) {
    var inspectedCarId by remember(progress.selectedCarId) {
        mutableStateOf(progress.selectedCarId)
    }
    val inspectedCar = remember(inspectedCarId) {
        GameCatalog.playerCars.find { it.id == inspectedCarId } ?: GameCatalog.playerCars.first()
    }
    val activePaint = remember(progress.selectedPaintId) {
        GameCatalog.paintFinishes.find { it.id == progress.selectedPaintId } ?: GameCatalog.paintFinishes.first()
    }
    val paintFilter: ColorFilter? = remember(activePaint) {
        if (activePaint.id == "sunburst") null else {
            GameAssetCache.createPaintFilter(
                activePaint.hueDeg,
                activePaint.saturation,
                activePaint.brightness,
                activePaint.grayscale
            ).asComposeColorFilter()
        }
    }

    val animSpd by animateFloatAsState(
        targetValue = inspectedCar.speedRating / 10f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "spd"
    )
    val animHnd by animateFloatAsState(
        targetValue = inspectedCar.handlingRating / 10f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "hnd"
    )
    val animN2o by animateFloatAsState(
        targetValue = inspectedCar.nitroRating / 10f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "n2o"
    )

    val stageUnlocked = progress.unlockedCarIds.contains(inspectedCar.id)
    val stageEquipped = progress.selectedCarId == inspectedCar.id
    val stageCanAfford = progress.totalCoins >= inspectedCar.price

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xF805070B),
                        Color(0xF4080D16),
                        Color(0xFA05070B)
                    )
                )
            )
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .padding(horizontal = 16.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("garage_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFFF8FAFC)
                        )
                    }
                    Column {
                        Text(
                            text = "PIT GARAGE",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFF8FAFC)
                        )
                        Text(
                            text = "${progress.unlockedCarIds.size}/${GameCatalog.playerCars.size} CHASSIS UNLOCKED",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ApexColors.Cyan
                        )
                    }
                }

                CoinPill(amountText = "${progress.totalCoins}")
            }

            // Showroom Turntable Stage
            val stageShape = chamferShape(18.dp)
            Surface(
                shape = stageShape,
                color = ApexColors.CarbonPanel,
                border = BorderStroke(1.2.dp, activePaint.swatch.copy(alpha = 0.65f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_garage_backdrop),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(stageShape),
                        alpha = 0.50f
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xAA05070B), Color(0xE605070B))
                                )
                            )
                    )
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Stage Car Spotlight Pad
                            Box(
                                modifier = Modifier
                                    .size(width = 92.dp, height = 142.dp)
                                    .clip(chamferShape(12.dp))
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                activePaint.swatch.copy(alpha = 0.34f),
                                                Color(0xCC05070B)
                                            )
                                        )
                                    )
                                    .border(1.dp, activePaint.swatch.copy(alpha = 0.45f), chamferShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                AssetImage(
                                    assetPath = inspectedCar.assetPath,
                                    contentDescription = inspectedCar.name,
                                    modifier = Modifier.size(width = 70.dp, height = 124.dp),
                                    colorFilter = paintFilter
                                )
                            }

                            Spacer(Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(5.dp),
                                        color = activePaint.swatch.copy(alpha = 0.22f)
                                    ) {
                                        Text(
                                            text = inspectedCar.carClass,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = activePaint.swatch,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = activePaint.name.uppercase(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ApexColors.MutedText
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = inspectedCar.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color(0xFFF8FAFC),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = inspectedCar.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFCBD5E1),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(8.dp))
                                MiniStatBar("SPD", animSpd, ApexColors.Cyan, inspectedCar.speedRating)
                                MiniStatBar("HND", animHnd, ApexColors.Emerald, inspectedCar.handlingRating)
                                MiniStatBar("N2O", animN2o, ApexColors.Amber, inspectedCar.nitroRating)
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { onSelectOrBuyCar(inspectedCar) },
                                    enabled = (stageUnlocked && !stageEquipped) || (!stageUnlocked && stageCanAfford),
                                    shape = chamferShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            stageEquipped -> ApexColors.Emerald
                                            stageUnlocked -> ApexColors.Cyan
                                            else -> ApexColors.Amber
                                        },
                                        contentColor = Color(0xFF05070B)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("stage_car_action")
                                ) {
                                    Text(
                                        text = when {
                                            stageEquipped -> "EQUIPPED ON TRACK"
                                            stageUnlocked -> "EQUIP VEHICLE"
                                            stageCanAfford -> "UNLOCK FOR ${inspectedCar.price} C"
                                            else -> "NEED ${inspectedCar.price} COINS"
                                        },
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                        RacingStripeBar(leftColor = activePaint.swatch, rightColor = ApexColors.Cyan)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Paint Finish Picker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVERY PAINT FINISH",
                    style = MaterialTheme.typography.labelLarge,
                    color = ApexColors.MutedText
                )
                Text(
                    text = activePaint.name.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = activePaint.swatch
                )
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(GameCatalog.paintFinishes, key = { it.id }) { paint ->
                    val unlocked = progress.unlockedPaintIds.contains(paint.id)
                    val selected = progress.selectedPaintId == paint.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onSelectOrBuyPaint(paint) }
                            .testTag("paint_${paint.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(paint.swatch, paint.swatch.copy(alpha = 0.65f))
                                    )
                                )
                                .border(
                                    width = if (selected) 3.dp else 1.5.dp,
                                    color = if (selected) Color.White else Color(0x44FFFFFF),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color(0xFF05070B))
                            } else if (!unlocked) {
                                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = Color(0xFF05070B), modifier = Modifier.size(18.dp))
                            }
                        }
                        if (!unlocked) {
                            Text(
                                text = "${paint.price} C",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ApexColors.Gold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Fleet List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(GameCatalog.playerCars, key = { it.id }) { car ->
                    val unlocked = progress.unlockedCarIds.contains(car.id)
                    val selected = progress.selectedCarId == car.id
                    val inspecting = inspectedCar.id == car.id
                    val canAfford = progress.totalCoins >= car.price
                    val cardShape = chamferShape(14.dp)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .clickable { inspectedCarId = car.id },
                        shape = cardShape,
                        color = if (inspecting) ApexColors.CarbonElevated else ApexColors.CarbonPanel,
                        border = BorderStroke(
                            width = if (inspecting) 1.8.dp else 1.dp,
                            color = when {
                                selected -> ApexColors.Emerald
                                inspecting -> ApexColors.Amber
                                else -> ApexColors.Hairline
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 58.dp, height = 84.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF05070B))
                                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                AssetImage(
                                    assetPath = car.assetPath,
                                    contentDescription = car.name,
                                    modifier = Modifier.size(width = 44.dp, height = 74.dp),
                                    colorFilter = paintFilter
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = car.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFFF8FAFC)
                                )
                                Text(
                                    text = "${car.carClass} • SPD ${car.speedRating} • HND ${car.handlingRating} • N2O ${car.nitroRating}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ApexColors.MutedText
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    inspectedCarId = car.id
                                    onSelectOrBuyCar(car)
                                },
                                enabled = unlocked || canAfford,
                                shape = chamferShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        selected -> ApexColors.Emerald
                                        unlocked -> ApexColors.Cyan
                                        else -> ApexColors.Amber
                                    },
                                    contentColor = Color(0xFF05070B)
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("car_action_${car.id}")
                            ) {
                                Text(
                                    text = when {
                                        selected -> "EQUIPPED"
                                        unlocked -> "SELECT"
                                        else -> "${car.price} C"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatBar(label: String, value: Float, color: Color, numeric: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = ApexColors.MutedText,
            modifier = Modifier.width(36.dp)
        )
        LinearProgressIndicator(
            progress = { value.coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = color,
            trackColor = Color(0x28FFFFFF)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "$numeric",
            style = MaterialTheme.typography.labelLarge,
            color = color
        )
    }
}
