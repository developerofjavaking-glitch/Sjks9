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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
    roadCenterXPx: () -> Float,
    onSteerDir: (Float) -> Unit,
    onDragTarget: (Float?) -> Unit,
    onPause: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Fullscreen zero-latency multi-touch steering surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(controlMode) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        if (controlMode == ControlMode.HOLD_SIDES) {
                            onDragTarget(null)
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
                            val rw = max(1f, roadWidthPx())
                            val rcx = roadCenterXPx()
                            onDragTarget(((down.position.x - rcx) / rw).coerceIn(-0.41f, 0.41f))
                            while (true) {
                                val event = awaitPointerEvent()
                                val active = event.changes.lastOrNull { it.pressed }
                                if (active == null) {
                                    onDragTarget(null)
                                    break
                                } else {
                                    active.consume()
                                    onDragTarget(((active.position.x - rcx) / rw).coerceIn(-0.41f, 0.41f))
                                }
                            }
                        }
                    }
                }
        )

        // Top HUD Bar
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
                // Score + Distance Pill
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xBB090C12),
                    border = BorderStroke(1.dp, Color(0x33FFFFFF))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${hud.score}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF8FAFC)
                            )
                            Text(
                                text = "${hud.distanceM} m • ${hud.speedKmh} km/h",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }

                // Coins + Pause
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xBB090C12),
                        border = BorderStroke(1.dp, Color(0x44FBBF24))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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
                                color = Color(0xFFFBBF24)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC090C12),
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

            // Level & Biome Progress Bar
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0x99090C12)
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
                            text = if (hud.isRaining) "${hud.biomeName} • RAIN" else hud.biomeName,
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

            // Active Power-ups Strip
            if (hud.activePowerUps.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    hud.activePowerUps.forEach { (type, fraction) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xCC090C12),
                            border = BorderStroke(1.dp, type.accentColor.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AssetImage(
                                    assetPath = type.gifAsset,
                                    contentDescription = type.label,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "${(fraction * type.durationSec).toInt() + 1}s",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = type.accentColor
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
                            color = Color(0xDD111827),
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
    }
}

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA05070B))
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xEE111827),
            border = BorderStroke(1.dp, Color(0x33FFFFFF))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "RACE PAUSED",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color(0xFFF8FAFC)
                )
                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("resume_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color(0xFF090C12)
                    )
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("RESUME", style = MaterialTheme.typography.titleLarge)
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
            .background(Color(0xC205070B))
            .systemBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xF0111827),
            border = BorderStroke(1.dp, if (summary.isNewBest) Color(0xFFFBBF24) else Color(0x33FFFFFF))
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
                        color = Color(0xFFFBBF24)
                    )
                } else {
                    Text(
                        text = "WIPEOUT!",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color(0xFFEF4444)
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Score & Stats Grid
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetric("DISTANCE", "${summary.distanceM} m", MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                    SummaryMetric("COINS", "+${summary.coinsEarned}", Color(0xFFFBBF24), Modifier.weight(1f))
                    SummaryMetric("XP", "+${summary.xpEarned}", Color(0xFFA855F7), Modifier.weight(1f))
                }

                if (summary.newlyUnlockedAwards.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "AWARDS UNLOCKED",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFFBBF24)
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
                        contentColor = Color(0xFF090C12)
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
        color = Color(0xFF1E293B)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF94A3B8))
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = accent)
        }
    }
}
