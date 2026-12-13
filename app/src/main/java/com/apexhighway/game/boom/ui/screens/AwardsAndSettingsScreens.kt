package com.apexhighway.game.boom.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.ui.components.ApexPanel
import com.apexhighway.game.boom.ui.components.AssetImage
import com.apexhighway.game.boom.ui.components.RacingStripeBar
import com.apexhighway.game.boom.ui.components.chamferShape
import com.apexhighway.game.boom.ui.theme.ApexColors

@Composable
fun AwardsScreen(
    progress: PlayerProgress,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB050914))
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "MEDALS & AWARDS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }

                Text(
                    text = "${progress.unlockedAwardIds.size}/${GameCatalog.awards.size}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ApexColors.Gold
                )
            }

            Spacer(Modifier.height(10.dp))

            // Flight Career Stats
            ApexPanel(
                modifier = Modifier.fillMaxWidth(),
                accent = ApexColors.Gold.copy(alpha = 0.55f),
                cutDp = 14.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    RacingStripeBar(leftColor = ApexColors.Gold, rightColor = ApexColors.Cyan)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CareerStat("BEST SCORE", "${progress.bestScore}", ApexColors.Gold)
                        CareerStat("FLIGHTS", "${progress.totalRuns}", ApexColors.Cyan)
                        CareerStat("PIPES", "${progress.totalPipesCleared}", ApexColors.Emerald)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "PILOT RANK ${progress.rankLevel} • ${progress.totalXp % 150}/150 XP TO NEXT",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ApexColors.MutedText
                    )
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (progress.totalXp % 150) / 150f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = ApexColors.Emerald,
                        trackColor = Color(0x28FFFFFF)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(GameCatalog.awards, key = { it.id }) { award ->
                    val unlocked = progress.unlockedAwardIds.contains(award.id)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = chamferShape(12.dp),
                        color = if (unlocked) Color(0xFF101C2F) else ApexColors.CarbonPanel,
                        border = BorderStroke(
                            1.dp,
                            if (unlocked) ApexColors.Gold.copy(alpha = 0.6f) else ApexColors.Hairline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .alpha(if (unlocked) 1f else 0.58f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(chamferShape(8.dp))
                                    .background(if (unlocked) Color(0x24FACC15) else Color(0x18FFFFFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (unlocked) {
                                    AssetImage(
                                        assetPath = award.gifAsset,
                                        contentDescription = award.name,
                                        modifier = Modifier.size(42.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Locked",
                                        tint = ApexColors.MutedText
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = award.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (unlocked) ApexColors.Gold else Color.White
                                )
                                Text(
                                    text = award.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ApexColors.MutedText
                                )
                            }

                            Text(
                                text = if (unlocked) "EARNED" else "LOCKED",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (unlocked) ApexColors.Emerald else ApexColors.MutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CareerStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = ApexColors.MutedText)
        Text(text = value, style = MaterialTheme.typography.headlineSmall, color = color)
    }
}

@Composable
fun SettingsScreen(
    progress: PlayerProgress,
    onSetSound: (Boolean) -> Unit,
    onSetMusic: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSetPowerUps: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB050914))
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "GAME SETUP",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }

            SettingToggleRow(
                title = "Wing, Point & Crash SFX",
                subtitle = "Play crisp arcade flap, chime, and pipe hit sounds",
                icon = Icons.Filled.VolumeUp,
                checked = progress.soundEnabled,
                accent = ApexColors.Cyan,
                testTag = "toggle_sound",
                onCheckedChange = onSetSound
            )

            SettingToggleRow(
                title = "Arcade Theme Music",
                subtitle = "Background chiptune soundtrack while flying",
                icon = Icons.Filled.MusicNote,
                checked = progress.musicEnabled,
                accent = ApexColors.Gold,
                testTag = "toggle_music",
                onCheckedChange = onSetMusic
            )

            SettingToggleRow(
                title = "Flap & Crash Haptics",
                subtitle = "Tactile vibration feedback on hits & unlocks",
                icon = Icons.Filled.Vibration,
                checked = progress.hapticsEnabled,
                accent = ApexColors.Emerald,
                testTag = "toggle_haptics",
                onCheckedChange = onSetHaptics
            )

            SettingToggleRow(
                title = "In-Flight Coins & Power-Ups",
                subtitle = "Spawn Star Coins, Shield, 2X Score & Slow-Mo orbs (off = pure classic)",
                icon = Icons.Filled.Bolt,
                checked = progress.powerUpsEnabled,
                accent = ApexColors.Amber,
                testTag = "toggle_powerups",
                onCheckedChange = onSetPowerUps
            )

            Spacer(Modifier.height(6.dp))

            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("reset_progress_button"),
                shape = chamferShape(12.dp),
                border = BorderStroke(1.dp, ApexColors.NitroCoral.copy(alpha = 0.7f))
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteForever,
                    contentDescription = null,
                    tint = ApexColors.NitroCoral
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "RESET SAVED PROGRESS",
                    style = MaterialTheme.typography.labelLarge,
                    color = ApexColors.NitroCoral
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = ApexColors.CarbonElevated,
            titleContentColor = Color.White,
            textContentColor = ApexColors.MutedText,
            title = { Text("Reset All Progress?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "This will clear your high score, coins, unlocked bird skins, and medals. Audio preferences will be preserved.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ApexColors.NitroCoral)
                ) {
                    Text("RESET", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("CANCEL", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    accent: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = chamferShape(12.dp),
        color = ApexColors.CarbonPanel,
        border = BorderStroke(1.dp, if (checked) accent.copy(alpha = 0.45f) else ApexColors.Hairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = ApexColors.MutedText)
            }
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF060A12),
                    checkedTrackColor = accent
                )
            )
        }
    }
}
