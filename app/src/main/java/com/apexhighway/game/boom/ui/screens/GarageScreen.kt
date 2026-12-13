package com.apexhighway.game.boom.ui.screens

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

    val stageUnlocked = progress.unlockedCarIds.contains(inspectedCar.id)
    val stageEquipped = progress.selectedCarId == inspectedCar.id
    val stageCanAfford = progress.totalCoins >= inspectedCar.price

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF507090F))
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
                    Text(
                        text = "PIT GARAGE",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFF8FAFC)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF0E1420),
                    border = BorderStroke(1.dp, Color(0x55FACC15))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssetImage("star-coin.gif", "Coins", Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${progress.totalCoins}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFFFACC15)
                        )
                    }
                }
            }

            // Featured Showroom Stage Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF0E1420),
                border = BorderStroke(1.dp, activePaint.swatch.copy(alpha = 0.55f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_garage_backdrop),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(22.dp)),
                        alpha = 0.42f
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xBB07090F), Color(0xDD07090F))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Stage Car Spotlight
                        Box(
                            modifier = Modifier
                                .size(width = 88.dp, height = 136.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            activePaint.swatch.copy(alpha = 0.28f),
                                            Color(0xAA07090F)
                                        )
                                    )
                                )
                                .border(1.dp, activePaint.swatch.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            AssetImage(
                                assetPath = inspectedCar.assetPath,
                                contentDescription = inspectedCar.name,
                                modifier = Modifier.size(width = 68.dp, height = 120.dp),
                                colorFilter = paintFilter
                            )
                        }

                        Spacer(Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = activePaint.swatch.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = inspectedCar.carClass,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = activePaint.swatch,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = activePaint.name.uppercase(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF94A3B8)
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
                            MiniStatBar("SPD", inspectedCar.speedRating / 10f, MaterialTheme.colorScheme.secondary)
                            MiniStatBar("HND", inspectedCar.handlingRating / 10f, MaterialTheme.colorScheme.tertiary)
                            MiniStatBar("N2O", inspectedCar.nitroRating / 10f, MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { onSelectOrBuyCar(inspectedCar) },
                                enabled = (stageUnlocked && !stageEquipped) || (!stageUnlocked && stageCanAfford),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        stageEquipped -> MaterialTheme.colorScheme.tertiary
                                        stageUnlocked -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    contentColor = Color(0xFF07090F)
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
                }
            }

            Spacer(Modifier.height(12.dp))

            // Paint Finish Picker
            Text(
                text = "PAINT FINISH (${activePaint.name.uppercase()})",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF94A3B8)
            )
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
                                .background(paint.swatch)
                                .border(
                                    width = if (selected) 3.dp else 1.5.dp,
                                    color = if (selected) Color.White else Color(0x44FFFFFF),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color(0xFF07090F))
                            } else if (!unlocked) {
                                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = Color(0xFF07090F), modifier = Modifier.size(18.dp))
                            }
                        }
                        if (!unlocked) {
                            Text(
                                text = "${paint.price} C",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFACC15)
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

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { inspectedCarId = car.id },
                        shape = RoundedCornerShape(18.dp),
                        color = if (inspecting) Color(0xFF161F30) else Color(0xFF0E1420),
                        border = BorderStroke(
                            width = if (inspecting) 2.dp else 1.dp,
                            color = when {
                                selected -> MaterialTheme.colorScheme.tertiary
                                inspecting -> MaterialTheme.colorScheme.primary
                                else -> Color(0x24FFFFFF)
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF07090F)),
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
                                    color = Color(0xFF94A3B8)
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    inspectedCarId = car.id
                                    onSelectOrBuyCar(car)
                                },
                                enabled = unlocked || canAfford,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        selected -> MaterialTheme.colorScheme.tertiary
                                        unlocked -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    contentColor = Color(0xFF07090F)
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
private fun MiniStatBar(label: String, value: Float, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF94A3B8),
            modifier = Modifier.width(34.dp)
        )
        LinearProgressIndicator(
            progress = { value },
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = color,
            trackColor = Color(0x26FFFFFF)
        )
    }
}
