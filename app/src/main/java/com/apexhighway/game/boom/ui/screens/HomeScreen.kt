package com.apexhighway.game.boom.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.Difficulty
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.ScreenRoute
import com.apexhighway.game.boom.ui.components.AssetImage
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    progress: PlayerProgress,
    onStartRace: () -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onNavigate: (ScreenRoute) -> Unit
) {
    var tipIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4500L)
            tipIndex = (tipIndex + 1) % GameCatalog.tips.size
        }
    }

    val currentCar = remember(progress.selectedCarId) {
        GameCatalog.playerCars.find { it.id == progress.selectedCarId } ?: GameCatalog.playerCars.first()
    }
    val currentPaint = remember(progress.selectedPaintId) {
        GameCatalog.paintFinishes.find { it.id == progress.selectedPaintId } ?: GameCatalog.paintFinishes.first()
    }
    val paintFilter = remember(currentPaint) {
        if (currentPaint.id == "sunburst") null else {
            GameAssetCache.createPaintFilter(
                currentPaint.hueDeg,
                currentPaint.saturation,
                currentPaint.brightness,
                currentPaint.grayscale
            ).asComposeColorFilter()
        }
    }
    val xpIntoRank = (progress.totalXp % 250) / 250f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xD807090F),
                        Color(0x6607090F),
                        Color(0xEE07090F)
                    )
                )
            )
            .systemBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Telemetry Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelemetryChip(
                    label = "BEST SCORE",
                    value = progress.bestScore.toString(),
                    accent = MaterialTheme.colorScheme.secondary
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xCC0E1420),
                    border = BorderStroke(1.dp, Color(0x55FACC15))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssetImage(
                            assetPath = "star-coin.gif",
                            contentDescription = "Star Coins",
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${progress.totalCoins}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFFFACC15)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xCC0E1420),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "LVL ${progress.rankLevel}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { xpIntoRank },
                            modifier = Modifier
                                .width(54.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = MaterialTheme.colorScheme.tertiary,
                            trackColor = Color(0x33FFFFFF)
                        )
                    }
                }
            }

            // Center Hero Brand + Active Ride Showroom Pill
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0x880E1420),
                    border = BorderStroke(1.dp, Color(0x33FF9F1C))
                ) {
                    AssetImage(
                        assetPath = "game-logo.png",
                        contentDescription = "Apex Highway Logo",
                        modifier = Modifier
                            .padding(8.dp)
                            .size(136.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "APEX HIGHWAY",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color(0xFFF8FAFC)
                )

                Spacer(Modifier.height(8.dp))

                // Interactive Equipped Car Preview Card -> Tap opens Garage
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onNavigate(ScreenRoute.GARAGE) }
                        .testTag("home_car_preview"),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xCC0E1420),
                    border = BorderStroke(1.dp, currentPaint.swatch.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 48.dp, height = 64.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF07090F)),
                            contentAlignment = Alignment.Center
                        ) {
                            AssetImage(
                                assetPath = currentCar.assetPath,
                                contentDescription = currentCar.name,
                                modifier = Modifier.size(width = 36.dp, height = 56.dp),
                                colorFilter = paintFilter
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = currentCar.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFFF8FAFC),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = currentPaint.swatch.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = currentCar.carClass,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = currentPaint.swatch,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${currentPaint.name} • SPD ${currentCar.speedRating}/10 • ${progress.unlockedAwardIds.size}/${GameCatalog.awards.size} Awards",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open Garage",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // Bottom Launch Control Deck
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Difficulty Selector with Multipliers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xCC0E1420))
                        .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        val selected = diff == progress.difficulty
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                                )
                                .clickable { onSelectDifficulty(diff) }
                                .testTag("difficulty_${diff.name.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = diff.label.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color(0xFF07090F) else Color(0xFFE2E8F0)
                            )
                            Text(
                                text = diff.badge,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (selected) Color(0xCC07090F) else Color(0xFF94A3B8)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Primary Ignition CTA
                Button(
                    onClick = onStartRace,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .testTag("start_race_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color(0xFF07090F)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "RACE NOW",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Secondary Nav Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MenuActionTile(
                        icon = Icons.Filled.DirectionsCar,
                        label = "GARAGE",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_garage_button"),
                        onClick = { onNavigate(ScreenRoute.GARAGE) }
                    )
                    MenuActionTile(
                        icon = Icons.Filled.EmojiEvents,
                        label = "AWARDS",
                        accent = Color(0xFFFACC15),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_awards_button"),
                        onClick = { onNavigate(ScreenRoute.AWARDS) }
                    )
                    MenuActionTile(
                        icon = Icons.Filled.Settings,
                        label = "SETTINGS",
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_settings_button"),
                        onClick = { onNavigate(ScreenRoute.SETTINGS) }
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = GameCatalog.tips[tipIndex],
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun TelemetryChip(label: String, value: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xCC0E1420),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF94A3B8)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent
            )
        }
    }
}

@Composable
private fun MenuActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xCC0E1420),
        border = BorderStroke(1.dp, Color(0x2EFFFFFF))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFE2E8F0)
            )
        }
    }
}
