package com.apexhighway.game.boom.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.R
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.Difficulty
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.ScreenRoute
import com.apexhighway.game.boom.ui.components.ApexPanel
import com.apexhighway.game.boom.ui.components.AssetImage
import com.apexhighway.game.boom.ui.components.CoinPill
import com.apexhighway.game.boom.ui.components.RacingStripeBar
import com.apexhighway.game.boom.ui.components.TelemetryChip
import com.apexhighway.game.boom.ui.components.chamferShape
import com.apexhighway.game.boom.ui.theme.ApexColors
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

    val pulseTransition = rememberInfiniteTransition(label = "ignition_pulse")
    val ctaGlowScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.018f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cta_scale"
    )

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
                        Color(0xE605070B),
                        Color(0x4D05070B),
                        Color(0x5A05070B),
                        Color(0xF205070B)
                    )
                )
            )
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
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
                    label = "BEST",
                    value = progress.bestScore.toString(),
                    accent = ApexColors.Cyan
                )

                CoinPill(amountText = "${progress.totalCoins}")

                ApexPanel(
                    accent = ApexColors.Emerald.copy(alpha = 0.45f),
                    cutDp = 10.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "LVL ${progress.rankLevel}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = ApexColors.Emerald
                        )
                        Spacer(Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { xpIntoRank },
                            modifier = Modifier
                                .width(56.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = ApexColors.Emerald,
                            trackColor = Color(0x33FFFFFF)
                        )
                    }
                }
            }

            // Center Asymmetric Motorsport Hero Visor + Active Chassis Dock
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val heroShape = chamferShape(16.dp)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = heroShape,
                    color = ApexColors.CarbonPanel,
                    border = BorderStroke(1.dp, Color(0x44FF9F1C))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(144.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_home_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                            alpha = 0.78f
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xEA05070B),
                                            Color(0xAA05070B),
                                            Color(0x5505070B)
                                        )
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = chamferShape(12.dp),
                                color = Color(0xCC05070B),
                                border = BorderStroke(1.dp, ApexColors.Amber.copy(alpha = 0.6f))
                            ) {
                                AssetImage(
                                    assetPath = "game-logo.png",
                                    contentDescription = "Apex Highway Logo",
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }

                            Spacer(Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ApexColors.Cyan.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, ApexColors.Cyan.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "4-LANE NITRO CIRCUIT",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ApexColors.Cyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = "APEX",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = Color(0xFFF8FAFC)
                                )
                                Text(
                                    text = "HIGHWAY",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ApexColors.Amber
                                )
                            }
                        }

                        RacingStripeBar(
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Interactive Pit-Dock Preview Card -> Garage
                val dockShape = chamferShape(14.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(dockShape)
                        .clickable { onNavigate(ScreenRoute.GARAGE) }
                        .testTag("home_car_preview"),
                    shape = dockShape,
                    color = ApexColors.CarbonPanel,
                    border = BorderStroke(1.dp, currentPaint.swatch.copy(alpha = 0.58f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 50.dp, height = 68.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            currentPaint.swatch.copy(alpha = 0.30f),
                                            Color(0xFF05070B)
                                        )
                                    )
                                )
                                .border(1.dp, currentPaint.swatch.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            AssetImage(
                                assetPath = currentCar.assetPath,
                                contentDescription = currentCar.name,
                                modifier = Modifier.size(width = 36.dp, height = 58.dp),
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
                                    shape = RoundedCornerShape(5.dp),
                                    color = currentPaint.swatch.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = currentCar.carClass,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = currentPaint.swatch,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${currentPaint.name} • SPD ${currentCar.speedRating}/10 • N2O ${currentCar.nitroRating}/10 • ${progress.unlockedAwardIds.size}/${GameCatalog.awards.size} Trophies",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ApexColors.MutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open Garage",
                            tint = currentPaint.swatch
                        )
                    }
                }
            }

            // Bottom Launch Control Deck
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Difficulty Selector
                ApexPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accent = ApexColors.Hairline,
                    cutDp = 12.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Difficulty.entries.forEach { diff ->
                            val selected = diff == progress.difficulty
                            val pillShape = chamferShape(8.dp)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(pillShape)
                                    .background(
                                        if (selected) ApexColors.Amber else Color.Transparent
                                    )
                                    .clickable { onSelectDifficulty(diff) }
                                    .testTag("difficulty_${diff.name.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = diff.label.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color(0xFF05070B) else Color(0xFFE2E8F0)
                                )
                                Text(
                                    text = diff.badge,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (selected) Color(0xCC05070B) else ApexColors.MutedText
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Primary Ignition CTA
                Button(
                    onClick = onStartRace,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .graphicsLayer {
                            scaleX = ctaGlowScale
                            scaleY = ctaGlowScale
                        }
                        .testTag("start_race_button"),
                    shape = chamferShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ApexColors.Amber,
                        contentColor = Color(0xFF05070B)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "IGNITION • RACE NOW",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Secondary Nav Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MenuActionTile(
                        icon = Icons.Filled.DirectionsCar,
                        label = "GARAGE",
                        accent = ApexColors.Amber,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_garage_button"),
                        onClick = { onNavigate(ScreenRoute.GARAGE) }
                    )
                    MenuActionTile(
                        icon = Icons.Filled.EmojiEvents,
                        label = "TROPHIES",
                        accent = ApexColors.Gold,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_awards_button"),
                        onClick = { onNavigate(ScreenRoute.AWARDS) }
                    )
                    MenuActionTile(
                        icon = Icons.Filled.Settings,
                        label = "SETUP",
                        accent = ApexColors.Cyan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_settings_button"),
                        onClick = { onNavigate(ScreenRoute.SETTINGS) }
                    )
                }

                Spacer(Modifier.height(8.dp))

                AnimatedContent(
                    targetState = GameCatalog.tips[tipIndex],
                    transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(220)) },
                    label = "pro_tip"
                ) { tip ->
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ApexColors.MutedText,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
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
    val tileShape = chamferShape(11.dp)
    Surface(
        modifier = modifier
            .height(58.dp)
            .clip(tileShape)
            .clickable(onClick = onClick),
        shape = tileShape,
        color = ApexColors.CarbonPanel,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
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
