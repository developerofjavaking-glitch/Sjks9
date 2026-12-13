package com.apexhighway.game.boom.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apexhighway.game.boom.model.FlappyMedal
import com.apexhighway.game.boom.model.HudSnapshot
import com.apexhighway.game.boom.model.RunSummary
import com.apexhighway.game.boom.ui.components.ApexPanel
import com.apexhighway.game.boom.ui.components.AssetImage
import com.apexhighway.game.boom.ui.components.CoinPill
import com.apexhighway.game.boom.ui.components.RacingStripeBar
import com.apexhighway.game.boom.ui.components.chamferShape
import com.apexhighway.game.boom.ui.theme.ApexColors
import java.util.Locale

@Composable
fun GameHudOverlay(
    hud: HudSnapshot,
    onFlap: () -> Unit,
    onPause: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) {
        // Dedicated fullscreen flap detector placed beneath interactive HUD buttons
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("flap_touch_area")
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = true)
                        down.consume()
                        onFlap()
                    }
                }
        )

        // Top HUD row: Sky Badge + Coins + Pause Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ApexPanel(accent = Color(0x5522D3EE), cutDp = 10.dp) {
                Text(
                    text = hud.skyName.uppercase(),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = ApexColors.Cyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CoinPill(amountText = "+${hud.coinsEarned}")

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ApexColors.CarbonPanel,
                    border = BorderStroke(1.dp, ApexColors.Hairline)
                ) {
                    IconButton(
                        onClick = onPause,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = "Pause Game",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Giant arcade score readout centered near top
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 66.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = hud.score.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 60.sp,
                    lineHeight = 62.sp,
                    shadow = Shadow(
                        color = Color(0xCC000000),
                        offset = Offset(0f, 5f),
                        blurRadius = 8f
                    )
                ),
                color = Color.White
            )

            if (hud.activePowerUps.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    hud.activePowerUps.forEach { (type, remSec) ->
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ApexColors.CarbonPanel,
                            border = BorderStroke(1.dp, type.accentColor.copy(alpha = 0.8f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                AssetImage(
                                    assetPath = type.gifAsset,
                                    contentDescription = type.label,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${type.label.uppercase()} ${String.format(Locale.US, "%.1fs", remSec)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = type.accentColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // "GET READY — TAP TO FLAP!" prompt before the first tap
        AnimatedVisibility(
            visible = hud.waitingFirstFlap && !hud.isDying,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 150.dp)
        ) {
            val tapPulse = rememberInfiniteTransition(label = "tapReady")
            val scale by tapPulse.animateFloat(
                initialValue = 0.94f,
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(
                    animation = tween(650),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "tapScale"
            )

            ApexPanel(
                accent = ApexColors.Gold.copy(alpha = 0.7f),
                containerColor = Color(0xD80A1222),
                cutDp = 14.dp,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.TouchApp,
                        contentDescription = null,
                        tint = ApexColors.Gold,
                        modifier = Modifier.size(26.dp)
                    )
                    Column {
                        Text(
                            text = "GET READY!",
                            style = MaterialTheme.typography.titleLarge,
                            color = ApexColors.Gold
                        )
                        Text(
                            text = "TAP ANYWHERE TO FLAP",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Status banner (sky shift, shield absorb, achievement unlock)
        AnimatedVisibility(
            visible = hud.statusBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp)
        ) {
            hud.statusBanner?.let { banner ->
                Surface(
                    shape = chamferShape(10.dp),
                    color = Color(0xE00A1324),
                    border = BorderStroke(1.5.dp, ApexColors.Gold)
                ) {
                    Text(
                        text = banner,
                        style = MaterialTheme.typography.labelLarge,
                        color = ApexColors.Gold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PauseOverlay(
    hud: HudSnapshot,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8040812))
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        ApexPanel(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            accent = ApexColors.Cyan.copy(alpha = 0.6f),
            cutDp = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                RacingStripeBar(leftColor = ApexColors.Cyan, rightColor = ApexColors.Gold)
                Text(
                    text = "FLIGHT PAUSED",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SCORE", style = MaterialTheme.typography.bodyMedium, color = ApexColors.MutedText)
                        Text("${hud.score}", style = MaterialTheme.typography.displaySmall, color = ApexColors.Cyan)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("COINS", style = MaterialTheme.typography.bodyMedium, color = ApexColors.MutedText)
                        Text("+${hud.coinsEarned}", style = MaterialTheme.typography.displaySmall, color = ApexColors.Gold)
                    }
                }

                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("resume_button"),
                    shape = chamferShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ApexColors.Emerald,
                        contentColor = Color(0xFF041A12)
                    )
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("RESUME FLIGHT", style = MaterialTheme.typography.titleLarge)
                }

                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("restart_button"),
                    shape = chamferShape(12.dp),
                    border = BorderStroke(1.dp, ApexColors.Gold)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = ApexColors.Gold)
                    Spacer(Modifier.width(8.dp))
                    Text("RESTART RUN", style = MaterialTheme.typography.labelLarge, color = ApexColors.Gold)
                }

                OutlinedButton(
                    onClick = onHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("home_button"),
                    shape = chamferShape(12.dp),
                    border = BorderStroke(1.dp, ApexColors.Hairline)
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("MAIN MENU", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun GameOverOverlay(
    summary: RunSummary,
    bestScore: Int,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8040812))
            .systemBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        ApexPanel(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp),
            accent = if (summary.isNewBest) ApexColors.Gold else ApexColors.NitroCoral.copy(alpha = 0.7f),
            cutDp = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RacingStripeBar(
                    leftColor = if (summary.isNewBest) ApexColors.Gold else ApexColors.NitroCoral,
                    rightColor = ApexColors.Cyan
                )

                Text(
                    text = if (summary.isNewBest) "NEW HIGH SCORE!" else "GAME OVER",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (summary.isNewBest) ApexColors.Gold else Color.White,
                    textAlign = TextAlign.Center
                )

                // Classic Flappy Bird Scorecard (Medal + Score / Best)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = chamferShape(14.dp),
                    color = Color(0xFF0E1729),
                    border = BorderStroke(1.dp, Color(0x38FFFFFF))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Medal slot
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "MEDAL",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ApexColors.MutedText
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(summary.medal.color.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = summary.medal.label,
                                    tint = summary.medal.color,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (summary.medal == FlappyMedal.NONE) "SCORE 10+" else summary.medal.label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = summary.medal.color,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Score & Best columns
                        Column(
                            modifier = Modifier.weight(1.2f),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("SCORE", style = MaterialTheme.typography.bodyMedium, color = ApexColors.MutedText)
                                Text(
                                    text = summary.score.toString(),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (summary.isNewBest) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = ApexColors.NitroCoral
                                        ) {
                                            Text(
                                                text = "NEW",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(5.dp))
                                    }
                                    Text("BEST", style = MaterialTheme.typography.bodyMedium, color = ApexColors.MutedText)
                                }
                                Text(
                                    text = bestScore.toString(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = ApexColors.Gold
                                )
                            }
                        }
                    }
                }

                // Rewards earned row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = chamferShape(10.dp),
                        color = Color(0xFF0E1729),
                        border = BorderStroke(1.dp, ApexColors.Gold.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            AssetImage(
                                assetPath = "star-coin.gif",
                                contentDescription = "Coins Earned",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "+${summary.coinsEarned} COINS",
                                style = MaterialTheme.typography.labelLarge,
                                color = ApexColors.Gold
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = chamferShape(10.dp),
                        color = Color(0xFF0E1729),
                        border = BorderStroke(1.dp, ApexColors.Emerald.copy(alpha = 0.4f))
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+${summary.xpEarned} XP",
                                style = MaterialTheme.typography.labelLarge,
                                color = ApexColors.Emerald
                            )
                        }
                    }
                }

                if (summary.newlyUnlockedAwards.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = chamferShape(10.dp),
                        color = ApexColors.Gold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ApexColors.Gold.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AssetImage(
                                assetPath = summary.newlyUnlockedAwards.first().gifAsset,
                                contentDescription = summary.newlyUnlockedAwards.first().name,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "UNLOCKED: ${summary.newlyUnlockedAwards.joinToString { it.name }}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = ApexColors.Gold
                            )
                        }
                    }
                }

                // Actions
                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("play_again_button"),
                    shape = chamferShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ApexColors.Gold,
                        contentColor = Color(0xFF090E18)
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("FLY AGAIN", style = MaterialTheme.typography.titleLarge)
                }

                OutlinedButton(
                    onClick = onHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("game_over_home_button"),
                    shape = chamferShape(12.dp),
                    border = BorderStroke(1.dp, ApexColors.Hairline)
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("MAIN MENU", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }
    }
}
