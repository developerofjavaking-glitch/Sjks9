package com.apexhighway.game.boom.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.Difficulty
import com.apexhighway.game.boom.ui.components.ApexPanel
import com.apexhighway.game.boom.ui.components.RacingStripeBar
import com.apexhighway.game.boom.ui.components.chamferShape
import com.apexhighway.game.boom.ui.theme.ApexColors
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    progress: PlayerProgress,
    birdFrames: List<Bitmap>,
    onStartRun: () -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetMusic: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onResetBest: () -> Unit
) {
    var showSetupDialog by remember { mutableStateOf(false) }
    var flapIdx by remember { mutableIntStateOf(0) }
    val imageFrames = remember(birdFrames) { birdFrames.map { it.asImageBitmap() } }

    LaunchedEffect(imageFrames.size) {
        if (imageFrames.size <= 1) return@LaunchedEffect
        while (true) {
            delay(110L)
            flapIdx = (flapIdx + 1) % imageFrames.size
        }
    }

    val pulse = rememberInfiniteTransition(label = "birdFloat")
    val birdBob by pulse.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "birdBob"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to Color(0x9E060D1A),
                    0.34f to Color(0x0D081224),
                    0.66f to Color(0x14070D19),
                    1.0f to Color(0xDC050912)
                )
            )
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Best Score + Quick Sound/Music/Setup Controls
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ApexPanel(accent = ApexColors.Gold.copy(alpha = 0.55f), cutDp = 10.dp) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "BEST",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ApexColors.MutedText
                            )
                            Text(
                                text = "${progress.bestScore}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = ApexColors.Gold
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickToggleButton(
                            icon = if (progress.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                            contentDescription = "Toggle Sound Effects",
                            active = progress.soundEnabled,
                            accent = ApexColors.Cyan,
                            testTag = "quick_sound_button",
                            onClick = { onSetSound(!progress.soundEnabled) }
                        )
                        QuickToggleButton(
                            icon = if (progress.musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                            contentDescription = "Toggle Music",
                            active = progress.musicEnabled,
                            accent = ApexColors.Gold,
                            testTag = "quick_music_button",
                            onClick = { onSetMusic(!progress.musicEnabled) }
                        )
                        QuickToggleButton(
                            icon = Icons.Filled.Settings,
                            contentDescription = "Game Setup",
                            active = true,
                            accent = ApexColors.Emerald,
                            testTag = "setup_dialog_button",
                            onClick = { showSetupDialog = true }
                        )
                    }
                }

                // Clean Flappy Bird Title Card
                ApexPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accent = ApexColors.Gold.copy(alpha = 0.6f),
                    containerColor = Color(0xCC091224),
                    cutDp = 16.dp
                ) {
                    Column {
                        RacingStripeBar(leftColor = ApexColors.Gold, rightColor = ApexColors.Emerald)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "FLAPPY BIRD",
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp),
                                    color = Color.White
                                )
                                Text(
                                    text = "TAP TO FLY • DODGE THE PIPES",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ApexColors.Cyan
                                )
                            }

                            if (imageFrames.isNotEmpty()) {
                                val frame = imageFrames[flapIdx % imageFrames.size]
                                Image(
                                    bitmap = frame,
                                    contentDescription = "Flappy Bird",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .graphicsLayer { translationY = birdBob }
                                )
                            }
                        }
                    }
                }
            }

            // Open center reveals the live AI-flying bird & scrolling pipes

            // Bottom Launch Deck: Difficulty Selector + Play CTA
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            color = if (selected) accent.copy(alpha = 0.22f) else ApexColors.CarbonPanel,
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
                        text = "PLAY FLAPPY BIRD",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp)
                    )
                }
            }
        }
    }

    if (showSetupDialog) {
        AlertDialog(
            onDismissRequest = { showSetupDialog = false },
            containerColor = ApexColors.CarbonElevated,
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = { Text("AUDIO & SETUP", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SetupSwitchLine("Sound Effects", progress.soundEnabled, ApexColors.Cyan, onSetSound)
                    SetupSwitchLine("Background Music", progress.musicEnabled, ApexColors.Gold, onSetMusic)
                    SetupSwitchLine("Vibration Haptics", progress.hapticsEnabled, ApexColors.Emerald, onSetHaptics)
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            onResetBest()
                            showSetupDialog = false
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = chamferShape(10.dp),
                        border = BorderStroke(1.dp, ApexColors.NitroCoral.copy(alpha = 0.7f))
                    ) {
                        Text("RESET BEST SCORE", style = MaterialTheme.typography.labelLarge, color = ApexColors.NitroCoral)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSetupDialog = false }) {
                    Text("DONE", color = ApexColors.Gold)
                }
            }
        )
    }
}

@Composable
private fun QuickToggleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ApexColors.CarbonPanel,
        border = BorderStroke(1.dp, if (active) accent.copy(alpha = 0.65f) else ApexColors.Hairline)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) accent else ApexColors.MutedText
            )
        }
    }
}

@Composable
private fun SetupSwitchLine(
    label: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = Color.White)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF060A12),
                checkedTrackColor = accent
            )
        )
    }
}
