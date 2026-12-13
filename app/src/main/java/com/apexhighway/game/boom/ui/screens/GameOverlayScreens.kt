package com.apexhighway.game.boom.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.model.ControlMode
import com.apexhighway.game.boom.model.HudSnapshot
import com.apexhighway.game.boom.model.RaceSummary
import com.apexhighway.game.boom.ui.components.AssetImage
import kotlin.math.max

@Composable
fun GameHudOverlay(
    hud: HudSnapshot,
    controlMode: ControlMode,
    roadWidthPx: () -> Float,
    onSteerDir: (Float) -> Unit,
    onDragActive: (Boolean) -> Unit,
    onDragDelta: (Float) -> Unit,
    onPause: () -> Unit
) {
    val speedAccent = when {
        hud.speedKmh >= 310 -> Color(0xFFFB3758)
        hud.speedKmh >= 220 -> Color(0xFFFF9F1C)
        else -> Color(0xFF22D3EE)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fullscreen zero-latency multi-touch steering layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(controlMode) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        if (controlMode == ControlMode.HOLD_SIDES) {
                            onDragActive(false)
                            onSteerDir(if (down.position.x < w * 0.5f) -1f else 1f)
                            while (true) {
                                val event = awaitPointerEvent()
                                val active = event.changes.lastOrNull { it.pressed }
                                if (active == null) {
                                    onSteerDir(0f)
                                    break
                                } else {
                                    onSteerDir(if (active.position.x < w * 0.5f) -1f else 1f)
                                }
                            }
                        } else {
                            onSteerDir(0f)
                            onDragActive(true)
                            var prevX = down.position.x
                            while (true) {
                                val event = awaitPointerEvent()
                                val active = event.changes.lastOrNull { it.pressed }
                                if (active == null) {
                                    onDragActive(false)
                                    break
                                } else {
                                    active.consume()
                                    val rw = max(1f, roadWidthPx())
                                    val dx = active.position.x - prevX
                                    prevX = active.position.x
                                    onDragDelta(dx / rw)
                                }
                            }
                        }
                    }
                }
        )

        // Top Telemetry HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .systemBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Score + Speedometer Pill
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xC807090F),
                    border = BorderStroke(1.dp, speedAccent.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${hud.score}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF8FAFC)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${hud.speedKmh} KM/H",
                                style = MaterialTheme.typography.labelLarge,
                                color = speedAccent,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { hud.speedRatio },
                            modifier = Modifier
                                .width(138.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = speedAccent,
                            trackColor = Color(0x28FFFFFF)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${hud.distanceM} m • ${hud.nearMisses} Close",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                // Coins + Pause
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xC807090F),
                        border = BorderStroke(1.dp, Color(0x55FACC15))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssetImage(
                                assetPath = "star-coin.gif",
                                contentDescription = "Race Coins",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "+${hud.raceCoins}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFFFACC15)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC07090F),
                        border = BorderStroke(1.dp, Color(0x33FFFFFF))
                    ) {
                        IconButton(
                            onClick = onPause,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("pause_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Pause,
                                contentDescription = "Pause Race",
                                tint = Color(0xFFF8FAFC)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Level & Biome Progress Strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xAA07090F)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "LEVEL ${hud.level}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (hud.isRaining) "${hud.biomeName} • STORM" else hud.biomeName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { hud.levelProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = Color(0x33FFFFFF)
                    )
                }
            }

            // Near-Miss Combo Pill + Active Power-Ups
            if (hud.comboCount > 1 || hud.activePowerUps.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (hud.comboCount > 1) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xDD082F49),
                            border = BorderStroke(1.dp, Color(0xFF22D3EE))
                        ) {
                            Text(
                                text = "COMBO x${hud.comboCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF22D3EE),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    hud.activePowerUps.forEach { (type, fraction) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xCC07090F),
                            border = BorderStroke(1.dp, type.accentColor.copy(alpha = 0.75f))
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AssetImage(
                                        assetPath = type.gifAsset,
                                        contentDescription = type.label,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "${(fraction * type.durationSec).toInt() + 1}s",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = type.accentColor
                                    )
                                }
                                Spacer(Modifier.height(3.dp))
                                LinearProgressIndicator(
                                    progress = { fraction.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .width(46.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = type.accentColor,
                                    trackColor = Color(0x28FFFFFF)
                                )
                            }
                        }
                    }
                }
            }

            // Level-up / Award Banner
            AnimatedVisibility(
                visible = hud.statusBanner != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                hud.statusBanner?.let { banner ->
                    Spacer(Modifier.height(10.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xE60E1420),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Text(
                                text = banner,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Brief fading control hints on race start
        AnimatedVisibility(
            visible = hud.showControlHints,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            if (controlMode == ControlMode.HOLD_SIDES) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xAA07090F),
                        border = BorderStroke(1.dp, Color(0x44FFFFFF))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = Color(0xFFF8FAFC))
                            Text("HOLD LEFT", style = MaterialTheme.typography.labelLarge, color = Color(0xFFF8FAFC))
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xAA07090F),
                        border = BorderStroke(1.dp, Color(0x44FFFFFF))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("HOLD RIGHT", style = MaterialTheme.typography.labelLarge, color = Color(0xFFF8FAFC))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFFF8FAFC))
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xAA07090F),
                    border = BorderStroke(1.dp, Color(0x44FFFFFF))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Swipe, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text("GLIDE FINGER TO STEER", style = MaterialTheme.typography.labelLarge, color = Color(0xFFF8FAFC))
                    }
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
            .background(Color(0xB804060A))
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xF20E1420),
            border = BorderStroke(1.dp, Color(0x33FFFFFF))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PIT STOP",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color(0xFFF8FAFC)
                )
                Text(
                    text = "LEVEL ${hud.level} • ${hud.biomeName.uppercase()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryMetric("SCORE", "${hud.score}", Color(0xFFF8FAFC), Modifier.weight(1f))
                    SummaryMetric("DIST", "${hud.distanceM} m", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                    SummaryMetric("COINS", "+${hud.raceCoins}", Color(0xFFFACC15), Modifier.weight(1f))
                }

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("resume_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color(0xFF07090F)
                    )
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("RESUME RACE", style = MaterialTheme.typography.titleLarge)
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pause_restart_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("RESTART", style = MaterialTheme.typography.titleLarge)
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pause_home_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("MAIN MENU", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
fun GameOverOverlay(
    summary: RaceSummary,
    bestScore: Int,
    onPlayAgain: () -> Unit,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC804060A))
            .systemBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xF50E1420),
            border = BorderStroke(1.dp, if (summary.isNewBest) Color(0xFFFACC15) else Color(0x33FFFFFF))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (summary.isNewBest) {
                    AssetImage(
                        assetPath = "awards/new-best.gif",
                        contentDescription = "New Best Score",
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "NEW HIGH SCORE!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFFACC15)
                    )
                } else {
                    Text(
                        text = "WIPEOUT!",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color(0xFFFB3758)
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetric("SCORE", "${summary.score}", Color(0xFFF8FAFC), Modifier.weight(1f))
                    SummaryMetric("BEST", "$bestScore", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryMetric("DISTANCE", "${summary.distanceM} m", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                    SummaryMetric("COINS", "+${summary.coinsEarned}", Color(0xFFFACC15), Modifier.weight(1f))
                    SummaryMetric("CLOSE", "${summary.nearMisses}", Color(0xFF22D3EE), Modifier.weight(1f))
                    SummaryMetric("XP", "+${summary.xpEarned}", Color(0xFFA855F7), Modifier.weight(1f))
                }

                if (summary.newlyUnlockedAwards.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "AWARDS UNLOCKED",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFACC15)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        summary.newlyUnlockedAwards.take(4).forEach { award ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AssetImage(
                                    assetPath = award.gifAsset,
                                    contentDescription = award.name,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = award.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("play_again_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color(0xFF07090F)
                    )
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "RACE AGAIN",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("gameover_home_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("MAIN MENU", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF161F30)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = accent)
        }
    }
}
