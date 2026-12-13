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
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asComposeColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.Difficulty
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.ScreenRoute
import com.apexhighway.game.boom.ui.components.ApexPanel
import com.apexhighway.game.boom.ui.components.AssetImage
import com.apexhighway.game.boom.ui.components.CoinPill
import com.apexhighway.game.boom.ui.components.RacingStripeBar
import com.apexhighway.game.boom.ui.components.chamferShape
import com.apexhighway.game.boom.ui.theme.ApexColors
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    progress: PlayerProgress,
    onStartRun: () -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onNavigate: (ScreenRoute) -> Unit
) {
    val activeSkin = remember(progress.selectedSkinId) {
        GameCatalog.birdSkins.find { it.id == progress.selectedSkinId } ?: GameCatalog.birdSkins.first()
    }
    val birdFilter: ColorFilter? = remember(activeSkin) {
        if (activeSkin.id == "classic") null else {
            GameAssetCache.createPaintFilter(
                activeSkin.hueDeg,
                activeSkin.saturation,
                activeSkin.brightness,
                activeSkin.grayscale
            ).asComposeColorFilter()
        }
    }

    var tipIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(4800L)
            tipIndex = (tipIndex + 1) % GameCatalog.tips.size
        }
    }

    val pulse = rememberInfiniteTransition(label = "birdFloat")
    val birdBob by pulse.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "birdBob"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to Color(0xBD060D1A),
                    0.34f to Color(0x1E081224),
                    0.62f to Color(0x28070D19),
                    1.0f to Color(0xF0050912)
                )
            )
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top header: Best Score, Coins, Pilot Rank + Flappy Bird Hero Card
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ApexPanel(accent = Color(0x6622D3EE), cutDp = 10.dp) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Text(
                                text = "BEST SCORE",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ApexColors.MutedText
                            )
                            Text(
                                text = "${progress.bestScore} PTS",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ApexColors.Cyan
                            )
                        }
                    }

                    CoinPill(amountText = progress.totalCoins.toString())

                    ApexPanel(accent = Color(0x6610B981), cutDp = 10.dp) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "RANK ${progress.rankLevel}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ApexColors.Emerald
                            )
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (progress.totalXp % 150) / 150f },
                                modifier = Modifier
                                    .width(66.dp)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = ApexColors.Emerald,
                                trackColor = Color(0x33FFFFFF)
                            )
                        }
                    }
                }

                // Compact translucent title & active bird preview so live AI bird flies visibly below
                ApexPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_bird_preview")
                        .clickable { onNavigate(ScreenRoute.NEST) },
                    accent = activeSkin.swatch.copy(alpha = 0.55f),
                    containerColor = Color(0xCF091224),
                    cutDp = 16.dp
                ) {
                    Column {
                        RacingStripeBar(leftColor = ApexColors.Gold, rightColor = ApexColors.Emerald)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ARCADE SKY EDITION",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ApexColors.Cyan
                                )
                                Text(
                                    text = "FLAPPY BIRD",
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = activeSkin.swatch.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, activeSkin.swatch.copy(alpha = 0.7f))
                                    ) {
                                        Text(
                                            text = activeSkin.name.uppercase(),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = activeSkin.swatch,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = "Tap to swap skin",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ApexColors.MutedText
                                    )
                                }
                            }

                            Spacer(Modifier.width(10.dp))

                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                activeSkin.swatch.copy(alpha = 0.28f),
                                                Color.Transparent
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                AssetImage(
                                    assetPath = "flappy/flappybird.gif",
                                    contentDescription = activeSkin.name,
                                    colorFilter = birdFilter,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .graphicsLayer { translationY = birdBob }
                                )
                            }
                        }
                    }
                }
            }

            // Open center window reveals the live AI-flying Flappy Bird & scrolling pipes

            // Bottom Launch Deck
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Rotating arcade tip strip
                ApexPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accent = Color(0x38FFFFFF),
                    containerColor = Color(0xCC0A1120),
                    cutDp = 10.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = ApexColors.Gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        AnimatedContent(
                            targetState = GameCatalog.tips[tipIndex],
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tipAnim"
                        ) { tip ->
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2E8F0),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Difficulty selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        val selected = diff == progress.difficulty
                        val accent = when (diff) {
                            Difficulty.EASY -> ApexColors.Emerald
                            Difficulty.NORMAL -> ApexColors.Gold
                            Difficulty.HARD -> ApexColors.NitroCoral
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("difficulty_${diff.name.lowercase()}")
                                .clickable { onSelectDifficulty(diff) },
                            shape = chamferShape(10.dp),
                            color = if (selected) accent.copy(alpha = 0.20f) else ApexColors.CarbonPanel,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) accent else ApexColors.Hairline
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = diff.label.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) accent else Color.White
                                )
                                Text(
                                    text = diff.badge,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp),
                                    color = if (selected) accent.copy(alpha = 0.9f) else ApexColors.MutedText
                                )
                            }
                        }
                    }
                }

                // Primary Play CTA
                Button(
                    onClick = onStartRun,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("start_race_button"),
                    shape = chamferShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ApexColors.Gold,
                        contentColor = Color(0xFF0A0E17)
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "TAP TO FLY • PLAY",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp)
                    )
                }

                // 3-Button Secondary Navigation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeNavTile(
                        label = "BIRDS",
                        sublabel = "${progress.unlockedSkinIds.size}/${GameCatalog.birdSkins.size}",
                        icon = Icons.Filled.Style,
                        accent = ApexColors.Cyan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_birds"),
                        onClick = { onNavigate(ScreenRoute.NEST) }
                    )
                    HomeNavTile(
                        label = "MEDALS",
                        sublabel = "${progress.unlockedAwardIds.size}/${GameCatalog.awards.size}",
                        icon = Icons.Filled.EmojiEvents,
                        accent = ApexColors.Gold,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_awards"),
                        onClick = { onNavigate(ScreenRoute.AWARDS) }
                    )
                    HomeNavTile(
                        label = "SETUP",
                        sublabel = "AUDIO",
                        icon = Icons.Filled.Settings,
                        accent = ApexColors.Emerald,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_settings"),
                        onClick = { onNavigate(ScreenRoute.SETTINGS) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeNavTile(
    label: String,
    sublabel: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(56.dp)
            .clickable(onClick = onClick),
        shape = chamferShape(12.dp),
        color = ApexColors.CarbonPanel,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.40f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp),
                    color = ApexColors.MutedText,
                    maxLines = 1
                )
            }
        }
    }
}
