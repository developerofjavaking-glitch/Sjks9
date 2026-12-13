package com.apexhighway.game.boom.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.R
import com.apexhighway.game.boom.model.ControlMode
import com.apexhighway.game.boom.model.HudSnapshot
import com.apexhighway.game.boom.model.RaceSummary
import com.apexhighway.game.boom.ui.components.ApexPanel
import com.apexhighway.game.boom.ui.components.AssetImage
import com.apexhighway.game.boom.ui.components.CoinPill
import com.apexhighway.game.boom.ui.components.RacingStripeBar
import com.apexhighway.game.boom.ui.components.SegmentedSpeedGauge
import com.apexhighway.game.boom.ui.components.chamferShape
import com.apexhighway.game.boom.ui.theme.ApexColors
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
        hud.speedKmh >= 310 -> ApexColors.NitroCoral
        hud.speedKmh >= 220 -> ApexColors.Amber
        else -> ApexColors.Cyan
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

        // Top Racing Cockpit Telemetry HUD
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
                // Score + Shift-Light Speedometer Cluster
                ApexPanel(
                    accent = speedAccent.copy(alpha = 0.50f),
                    containerColor = ApexColors.CarbonGlass,
                    cutDp = 12.dp
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${hud.score}",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color(0xFFF8FAFC)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${hud.speedKmh} KM/H",
                                style = MaterialTheme.typography.labelLarge,
                                color = speedAccent,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        SegmentedSpeedGauge(
                            progress = hud.speedRatio,
                            modifier = Modifier.width(156.dp),
                            segments = 14
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${hud.distanceM} m • ${hud.nearMisses} Close",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ApexColors.MutedText
                        )
                    }
                }

                // Coins + Pause
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CoinPill(
                        amountText = "+${hud.raceCoins}",
                        borderColor = Color(0x66FACC15)
                    )

                    Surface(
                        shape = chamferShape(10.dp),
                        color = ApexColors.CarbonGlass,
                        border = BorderStroke(1.dp, Color(0x44FFFFFF))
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

            // Level & Biome Progress Ribbon
            ApexPanel(
                accent = Color(0x2222D3EE),
                containerColor = ApexColors.CarbonGlass,
                cutDp = 8.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STAGE ${hud.level}",
                            style = MaterialTheme.typography.labelLarge,
                            color = ApexColors.Cyan
                        )
                        Text(
                            text = if (hud.isRaining) "${hud.biomeName.uppercase()} • STORM" else hud.biomeName.uppercase(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (hud.isRaining) ApexColors.Cyan else Color(0xFFCBD5E1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { hud.levelProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = ApexColors.Cyan,
                        trackColor = Color(0x28FFFFFF)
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
                        ApexPanel(
                            accent = ApexColors.Cyan,
                            containerColor = Color(0xDD082F49),
                            cutDp = 8.dp
                        ) {
                            Text(
                                text = "COMBO x${hud.comboCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ApexColors.Cyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    hud.activePowerUps.forEach { (type, fraction) ->
                        ApexPanel(
                            accent = type.accentColor.copy(alpha = 0.85f),
                            containerColor = ApexColors.CarbonGlass,
                            cutDp = 8.dp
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
                        ApexPanel(
                            accent = ApexColors.Amber,
                            containerColor = Color(0xEA0B101A),
                            cutDp = 10.dp
                        ) {
                            Text(
                                text = banner,
                                style = MaterialTheme.typography.titleLarge,
                                color = ApexColors.Amber,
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
                    ApexPanel(
                        accent = Color(0x44FFFFFF),
                        containerColor = ApexColors.CarbonGlass,
                        cutDp = 10.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = Color(0xFFF8FAFC))
                            Text("HOLD LEFT", style = MaterialTheme.typography.labelLarge, color = Color(0xFFF8FAFC))
                        }
                    }
                    ApexPanel(
                        accent = Color(0x44FFFFFF),
                        containerColor = ApexColors.CarbonGlass,
                        cutDp = 10.dp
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
                ApexPanel(
                    accent = Color(0x44FFFFFF),
                    containerColor = ApexColors.CarbonGlass,
                    cutDp = 10.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Swipe, contentDescription = null, tint = ApexColors.Cyan)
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
            .background(Color(0xC2030508))
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        val cardShape = chamferShape(18.dp)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = cardShape,
            color = ApexColors.CarbonElevated,
            border = BorderStroke(1.dp, ApexColors.Amber.copy(alpha = 0.45f))
        ) {
            Column {
                RacingStripeBar()
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "PIT LANE HOLD",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color(0xFFF8FAFC)
                    )
                    Text(
                        text = "STAGE ${hud.level} • ${hud.biomeName.uppercase()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ApexColors.Cyan
                    )
                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryMetric("SCORE", "${hud.score}", Color(0xFFF8FAFC), Modifier.weight(1f))
                        SummaryMetric("DIST", "${hud.distanceM} m", ApexColors.Emerald, Modifier.weight(1f))
                        SummaryMetric("COINS", "+${hud.raceCoins}", ApexColors.Gold, Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(18.dp))

                    Button(
                        onClick = onResume,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("resume_button"),
                        shape = chamferShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ApexColors.Amber,
                            contentColor = Color(0xFF05070B)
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
                        shape = chamferShape(12.dp)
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
                        shape = chamferShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("MAIN MENU", style = MaterialTheme.typography.titleLarge)
                    }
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
    val accent = if (summary.isNewBest) ApexColors.Gold else ApexColors.NitroCoral

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC030508))
            .systemBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        val cardShape = chamferShape(20.dp)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = cardShape,
            color = ApexColors.CarbonElevated,
            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.65f))
        ) {
            Column {
                // Header Visual Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                ) {
                    Image(
                        painter = painterResource(
                            id = if (summary.isNewBest) R.drawable.img_trophy_banner else R.drawable.img_wipeout_banner
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                        alpha = 0.72f
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x5505070B), Color(0xEA0B101A))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (summary.isNewBest) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AssetImage(
                                    assetPath = "awards/new-best.gif",
                                    contentDescription = "New Best Score",
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "NEW HIGH SCORE!",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ApexColors.Gold
                                )
                            }
                        } else {
                            Text(
                                text = "WIPEOUT!",
                                style = MaterialTheme.typography.displayLarge,
                                color = ApexColors.NitroCoral
                            )
                        }
                        Text(
                            text = "STAGE ${summary.maxLevel} TELEMETRY",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }

                RacingStripeBar(leftColor = accent, rightColor = ApexColors.Amber)

                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryMetric("SCORE", "${summary.score}", Color(0xFFF8FAFC), Modifier.weight(1f))
                        SummaryMetric("BEST", "$bestScore", ApexColors.Cyan, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryMetric("DIST", "${summary.distanceM} m", ApexColors.Emerald, Modifier.weight(1f))
                        SummaryMetric("COINS", "+${summary.coinsEarned}", ApexColors.Gold, Modifier.weight(1f))
                        SummaryMetric("CLOSE", "${summary.nearMisses}", ApexColors.Cyan, Modifier.weight(1f))
                        SummaryMetric("XP", "+${summary.xpEarned}", Color(0xFFA855F7), Modifier.weight(1f))
                    }

                    if (summary.newlyUnlockedAwards.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "TROPHIES UNLOCKED",
                            style = MaterialTheme.typography.labelLarge,
                            color = ApexColors.Gold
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
                                        modifier = Modifier.size(46.dp)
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

                    Spacer(Modifier.height(18.dp))

                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("play_again_button"),
                        shape = chamferShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ApexColors.Amber,
                            contentColor = Color(0xFF05070B)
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
                        shape = chamferShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("MAIN MENU", style = MaterialTheme.typography.titleLarge)
                    }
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
        shape = chamferShape(9.dp),
        color = Color(0xFF0B101A),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = ApexColors.MutedText)
            Text(text = value, style = MaterialTheme.typography.headlineSmall, color = accent)
        }
    }
}
