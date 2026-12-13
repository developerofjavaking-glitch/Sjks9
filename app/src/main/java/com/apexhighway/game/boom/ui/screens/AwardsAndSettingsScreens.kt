package com.apexhighway.game.boom.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.R
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.ControlMode
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.ui.components.AssetImage
import com.apexhighway.game.boom.ui.components.RacingStripeBar
import com.apexhighway.game.boom.ui.components.chamferShape
import com.apexhighway.game.boom.ui.theme.ApexColors

@Composable
fun AwardsScreen(
    progress: PlayerProgress,
    onBack: () -> Unit
) {
    val xpIntoRank = (progress.totalXp % 250) / 250f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xF805070B), Color(0xF4080D16), Color(0xFA05070B))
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
                            .testTag("awards_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFFF8FAFC)
                        )
                    }
                    Text(
                        text = "TROPHY ROOM",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFF8FAFC)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ApexColors.CarbonPanel,
                    border = BorderStroke(1.dp, Color(0x55FACC15))
                ) {
                    Text(
                        text = "${progress.unlockedAwardIds.size} / ${GameCatalog.awards.size}",
                        style = MaterialTheme.typography.titleLarge,
                        color = ApexColors.Gold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Driver License Career Podium Banner
            val bannerShape = chamferShape(18.dp)
            Surface(
                shape = bannerShape,
                color = ApexColors.CarbonPanel,
                border = BorderStroke(1.dp, ApexColors.Gold.copy(alpha = 0.45f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_trophy_banner),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(bannerShape),
                        alpha = 0.55f
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x9905070B), Color(0xE805070B))
                                )
                            )
                    )
                    Column {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "SUPER LICENSE TELEMETRY",
                                style = MaterialTheme.typography.labelLarge,
                                color = ApexColors.Gold
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                CareerStat("RACES", "${progress.totalRaces}")
                                CareerStat("DISTANCE", "${progress.totalDistanceM} m")
                                CareerStat("RANK", "LVL ${progress.rankLevel}")
                            }
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(
                                progress = { xpIntoRank },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = ApexColors.Emerald,
                                trackColor = Color(0x33FFFFFF)
                            )
                        }
                        RacingStripeBar(leftColor = ApexColors.Gold, rightColor = ApexColors.Emerald)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(GameCatalog.awards, key = { it.id }) { award ->
                    val unlocked = progress.unlockedAwardIds.contains(award.id)
                    Surface(
                        shape = chamferShape(14.dp),
                        color = if (unlocked) ApexColors.CarbonElevated else ApexColors.CarbonPanel,
                        border = BorderStroke(
                            1.dp,
                            if (unlocked) Color(0x88FACC15) else ApexColors.Hairline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                                .alpha(if (unlocked) 1f else 0.50f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AssetImage(
                                assetPath = award.gifAsset,
                                contentDescription = award.name,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = award.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (unlocked) ApexColors.Gold else Color(0xFFE2E8F0)
                                )
                                Text(
                                    text = award.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ApexColors.MutedText
                                )
                            }
                            if (unlocked) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Unlocked",
                                    tint = ApexColors.Emerald
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = Color(0xFF64748B)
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
private fun CareerStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = ApexColors.MutedText)
        Text(text = value, style = MaterialTheme.typography.headlineSmall, color = ApexColors.Cyan)
    }
}

@Composable
fun SettingsScreen(
    progress: PlayerProgress,
    onSetSound: (Boolean) -> Unit,
    onSetMusic: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSetControlMode: (ControlMode) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xF805070B), Color(0xF4080D16), Color(0xFA05070B))
                )
            )
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFFF8FAFC)
                    )
                }
                Column {
                    Text(
                        text = "PIT SETUP",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFF8FAFC)
                    )
                    Text(
                        text = "AUDIO, HAPTICS & STEERING CALIBRATION",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ApexColors.Cyan
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Surface(
                        shape = chamferShape(16.dp),
                        color = ApexColors.CarbonPanel,
                        border = BorderStroke(1.dp, ApexColors.Hairline)
                    ) {
                        Column {
                            RacingStripeBar(leftColor = ApexColors.Cyan, rightColor = ApexColors.Emerald)
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = ApexColors.Cyan, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("AUDIO & HAPTICS", style = MaterialTheme.typography.labelLarge, color = ApexColors.Cyan)
                                }
                                Spacer(Modifier.height(8.dp))
                                ToggleRow("Engine, Nitro & SFX Audio", progress.soundEnabled, onSetSound)
                                ToggleRow("Menu Theme Music", progress.musicEnabled, onSetMusic)
                                ToggleRow("Crash & Boost Vibration", progress.hapticsEnabled, onSetHaptics)
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = chamferShape(16.dp),
                        color = ApexColors.CarbonPanel,
                        border = BorderStroke(1.dp, ApexColors.Hairline)
                    ) {
                        Column {
                            RacingStripeBar(leftColor = ApexColors.Amber, rightColor = ApexColors.Cyan)
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.TouchApp, contentDescription = null, tint = ApexColors.Amber, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("STEERING CONTROLS", style = MaterialTheme.typography.labelLarge, color = ApexColors.Amber)
                                }
                                Spacer(Modifier.height(8.dp))
                                ControlMode.entries.forEach { mode ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onSetControlMode(mode) }
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = progress.controlMode == mode,
                                            onClick = { onSetControlMode(mode) }
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(mode.label, style = MaterialTheme.typography.titleMedium, color = Color(0xFFF8FAFC))
                                            Text(mode.description, style = MaterialTheme.typography.bodyMedium, color = ApexColors.MutedText)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { confirmReset = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("reset_progress_button"),
                        shape = chamferShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ApexColors.NitroCoral),
                        border = BorderStroke(1.dp, ApexColors.NitroCoral.copy(alpha = 0.45f))
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("RESET SAVED PROGRESS", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Saved Progress?") },
            text = { Text("This clears your best score, Star Coins, XP, unlocked cars, and awards.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onResetProgress()
                    }
                ) {
                    Text("Reset", color = ApexColors.NitroCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = Color(0xFFF8FAFC))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
