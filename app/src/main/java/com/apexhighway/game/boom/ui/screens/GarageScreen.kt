package com.apexhighway.game.boom.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.PaintFinish
import com.apexhighway.game.boom.model.PlayerCarSpec
import com.apexhighway.game.boom.ui.components.AssetImage
import androidx.compose.ui.graphics.asComposeColorFilter

@Composable
fun GarageScreen(
    progress: PlayerProgress,
    onSelectOrBuyCar: (PlayerCarSpec) -> Unit,
    onSelectOrBuyPaint: (PaintFinish) -> Unit,
    onBack: () -> Unit
) {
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF2090C12))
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
                    .padding(vertical = 12.dp),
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
                        text = "GARAGE",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFF8FAFC)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF111827),
                    border = BorderStroke(1.dp, Color(0x44FBBF24))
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
                            color = Color(0xFFFBBF24)
                        )
                    }
                }
            }

            // Paint Finish Picker
            Text(
                text = "PAINT FINISH (${activePaint.name.uppercase()})",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF94A3B8)
            )
            Spacer(Modifier.height(8.dp))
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
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else Color(0x44FFFFFF),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color(0xFF090C12))
                            } else if (!unlocked) {
                                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = Color(0xFF090C12), modifier = Modifier.size(18.dp))
                            }
                        }
                        if (!unlocked) {
                            Text(
                                text = "${paint.price}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFBBF24)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Cars List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(GameCatalog.playerCars, key = { it.id }) { car ->
                    val unlocked = progress.unlockedCarIds.contains(car.id)
                    val selected = progress.selectedCarId == car.id
                    val canAfford = progress.totalCoins >= car.price

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) Color(0xFF172235) else Color(0xFF111827),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color(0x28FFFFFF)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 74.dp, height = 110.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF090C12)),
                                contentAlignment = Alignment.Center
                            ) {
                                AssetImage(
                                    assetPath = car.assetPath,
                                    contentDescription = car.name,
                                    modifier = Modifier.size(width = 54.dp, height = 96.dp),
                                    colorFilter = paintFilter
                                )
                            }

                            Spacer(Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = car.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFFF8FAFC)
                                )
                                Text(
                                    text = car.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF94A3B8)
                                )
                                Spacer(Modifier.height(8.dp))
                                MiniStatBar("SPD", car.speedRating / 10f, MaterialTheme.colorScheme.secondary)
                                MiniStatBar("HND", car.handlingRating / 10f, MaterialTheme.colorScheme.tertiary)
                                MiniStatBar("N2O", car.nitroRating / 10f, MaterialTheme.colorScheme.primary)
                            }

                            Spacer(Modifier.width(10.dp))

                            Button(
                                onClick = { onSelectOrBuyCar(car) },
                                enabled = unlocked || canAfford,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        selected -> MaterialTheme.colorScheme.tertiary
                                        unlocked -> MaterialTheme.colorScheme.secondary
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    contentColor = Color(0xFF090C12)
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
