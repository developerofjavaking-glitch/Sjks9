package com.tictac.toe.boomdevboomdev.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tictac.toe.boomdevboomdev.R
import com.tictac.toe.boomdevboomdev.model.AppSettings
import com.tictac.toe.boomdevboomdev.model.BoardTheme
import com.tictac.toe.boomdevboomdev.model.GameMode
import com.tictac.toe.boomdevboomdev.model.Mark
import com.tictac.toe.boomdevboomdev.model.MatchHistoryEntry
import com.tictac.toe.boomdevboomdev.model.PlayerStats
import com.tictac.toe.boomdevboomdev.ui.theme.LocalTicTacToePalette
import com.tictac.toe.boomdevboomdev.ui.theme.paletteFor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsBottomSheet(
    stats: PlayerStats,
    onResetStats: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalTicTacToePalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    BackHandler(onBack = onDismiss)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Career Stats", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${stats.totalGames} matches played",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
                if (stats.totalGames > 0) {
                    TextButton(
                        onClick = onResetStats,
                        modifier = Modifier.testTag("reset_stats_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Reset stats",
                            tint = palette.xColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Reset", color = palette.xColor)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    title = "Best Streak",
                    value = stats.bestWinStreak.toString(),
                    icon = Icons.Rounded.LocalFireDepartment,
                    accent = palette.xColor,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = "AI Wins",
                    value = "${stats.aiWins}W / ${stats.aiLosses}L",
                    icon = Icons.Rounded.SmartToy,
                    accent = palette.oColor,
                    modifier = Modifier.weight(1f)
                )
                val winRate = if (stats.totalGames == 0) 0 else {
                    ((stats.xWins + stats.oWins) * 100f / stats.totalGames).toInt()
                }
                StatMetricCard(
                    title = "Decisive",
                    value = "$winRate%",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = palette.winGlow,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = palette.border)

            Text("Recent Matches", style = MaterialTheme.typography.titleLarge)

            if (stats.recentMatches.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridOn,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "No matches recorded yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Play a round in Classic or Infinity mode to track your streak and history.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(stats.recentMatches, key = { it.id }) { item ->
                        MatchHistoryRow(item)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalTicTacToePalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(value, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
            Text(title, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        }
    }
}

@Composable
private fun MatchHistoryRow(entry: MatchHistoryEntry) {
    val palette = LocalTicTacToePalette.current
    val timeText = remember(entry.timestampMs) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(entry.timestampMs))
    }
    val outcomeText = when (entry.winner) {
        Mark.X -> "X Won"
        Mark.O -> "O Won"
        Mark.NONE -> "Draw"
    }
    val badgeColor = when (entry.winner) {
        Mark.X -> palette.xColor
        Mark.O -> palette.oColor
        Mark.NONE -> palette.drawColor
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceElevated,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val modeDesc = if (entry.mode == GameMode.VS_AI) {
                    "vs AI (${entry.difficulty?.label ?: "Bot"})"
                } else {
                    "2 Players"
                }
                Text(
                    text = "${entry.boardSize.label} ${entry.variant.label} • $modeDesc",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = "${entry.moveCount} moves • $timeText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeColor.copy(alpha = 0.2f)
            ) {
                Text(
                    text = outcomeText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    settings: AppSettings,
    onSelectTheme: (BoardTheme) -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onResetSession: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalTicTacToePalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var xName by remember(settings.playerXName) { mutableStateOf(settings.playerXName) }
    var oName by remember(settings.playerOName) { mutableStateOf(settings.playerOName) }
    BackHandler(onBack = onDismiss)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Board & Settings", style = MaterialTheme.typography.headlineSmall)

            Text("Board Theme", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BoardTheme.entries.chunked(2).forEach { rowThemes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowThemes.forEach { theme ->
                            val preview = paletteFor(theme)
                            val selected = settings.theme == theme
                            Surface(
                                onClick = { onSelectTheme(theme) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_${theme.name.lowercase()}"),
                                shape = RoundedCornerShape(14.dp),
                                color = preview.surface,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) preview.xColor else preview.border
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(preview.xColor)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(preview.oColor)
                                    )
                                    Text(
                                        text = theme.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = preview.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.border)

            SettingSwitchRow(
                title = "Sound Effects",
                subtitle = "Tactile X/O cues and victory fanfare",
                checked = settings.soundEnabled,
                tag = "setting_sound_switch",
                onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) }
            )
            SettingSwitchRow(
                title = "Haptic Feedback",
                subtitle = "Subtle vibration on tile placement & wins",
                checked = settings.hapticsEnabled,
                tag = "setting_haptics_switch",
                onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) }
            )
            SettingSwitchRow(
                title = "Alternate First Turn",
                subtitle = "Automatically swap X and O starter each round",
                checked = settings.swapStarterEachRound,
                tag = "setting_swap_switch",
                onCheckedChange = { onUpdateSettings(settings.copy(swapStarterEachRound = it)) }
            )

            HorizontalDivider(color = palette.border)

            Text("2-Player Names", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = xName,
                    onValueChange = {
                        xName = it.take(14)
                        onUpdateSettings(settings.copy(playerXName = xName.ifBlank { "Player X" }))
                    },
                    label = { Text("X Name") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("player_x_name_input")
                )
                OutlinedTextField(
                    value = oName,
                    onValueChange = {
                        oName = it.take(14)
                        onUpdateSettings(settings.copy(playerOName = oName.ifBlank { "Player O" }))
                    },
                    label = { Text("O Name") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("player_o_name_input")
                )
            }

            OutlinedButton(
                onClick = {
                    onResetSession()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reset_session_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Reset Session Scoreboard")
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalTicTacToePalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToPlayBottomSheet(
    onDismiss: () -> Unit
) {
    val palette = LocalTicTacToePalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    BackHandler(onBack = onDismiss)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_tictactoe_banner),
                contentDescription = "Classic Tic Tac Toe showcase",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(18.dp))
            )

            Text("How to Play", style = MaterialTheme.typography.headlineSmall)

            RuleCard(
                title = "Classic 3×3 & Expanded Grids",
                body = "Connect 3 in a row on 3×3, or step up to 4×4 and 5×5 where 4 marks in any line wins.",
                icon = Icons.Rounded.GridOn,
                accent = palette.oColor
            )
            RuleCard(
                title = "Infinity 3-Piece Mode",
                body = "Each player can only keep 3 marks on the board at once. Placing your 4th mark vanishes your oldest mark (marked FADING) — draws are impossible!",
                icon = Icons.Rounded.AutoAwesome,
                accent = palette.winGlow
            )
            RuleCard(
                title = "4 Smart AI Personalities",
                body = "From Casual warmups to Tactician, unbeatable Grandmaster Minimax, and Adaptive AI that levels up alongside your win streak.",
                icon = Icons.Rounded.SmartToy,
                accent = palette.xColor
            )
        }
    }
}

@Composable
private fun RuleCard(
    title: String,
    body: String,
    icon: ImageVector,
    accent: Color
) {
    val palette = LocalTicTacToePalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.18f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
            }
        }
    }
}
