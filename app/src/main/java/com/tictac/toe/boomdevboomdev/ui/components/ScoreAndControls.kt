package com.tictac.toe.boomdevboomdev.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tictac.toe.boomdevboomdev.model.AiDifficulty
import com.tictac.toe.boomdevboomdev.model.BoardSize
import com.tictac.toe.boomdevboomdev.model.GameMode
import com.tictac.toe.boomdevboomdev.model.GameUiState
import com.tictac.toe.boomdevboomdev.model.Mark
import com.tictac.toe.boomdevboomdev.model.RuleVariant
import com.tictac.toe.boomdevboomdev.model.TurnTimerOption
import com.tictac.toe.boomdevboomdev.ui.theme.LocalTicTacToePalette

@Composable
fun TopGameBar(
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTicTacToePalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(1.dp, palette.border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "X",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.xColor
                    )
                    Text(
                        text = "O",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.oColor
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "Tic Tac Toe",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                Text(
                    text = "Classic & Infinity Arena",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            TopBarIconButton(
                icon = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                contentDescription = if (soundEnabled) "Mute sound" else "Enable sound",
                tag = "sound_toggle_button",
                onClick = onToggleSound
            )
            TopBarIconButton(
                icon = Icons.Rounded.BarChart,
                contentDescription = "Statistics and match history",
                tag = "stats_button",
                onClick = onOpenStats
            )
            TopBarIconButton(
                icon = Icons.Rounded.HelpOutline,
                contentDescription = "How to play",
                tag = "rules_button",
                onClick = onOpenRules
            )
            TopBarIconButton(
                icon = Icons.Rounded.Settings,
                contentDescription = "Settings and themes",
                tag = "settings_button",
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun TopBarIconButton(
    icon: ImageVector,
    contentDescription: String,
    tag: String,
    onClick: () -> Unit
) {
    val palette = LocalTicTacToePalette.current
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.textPrimary
        )
    }
}

@Composable
fun ScoreboardStrip(
    state: GameUiState,
    onSwapSide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTicTacToePalette.current
    val xLabel = when {
        state.mode == GameMode.VS_AI && state.humanMark == Mark.X -> "You (X)"
        state.mode == GameMode.VS_AI -> "AI Bot (X)"
        else -> state.settings.playerXName
    }
    val oLabel = when {
        state.mode == GameMode.VS_AI && state.humanMark == Mark.O -> "You (O)"
        state.mode == GameMode.VS_AI -> "AI Bot (O)"
        else -> state.settings.playerOName
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayerScoreCard(
            symbol = "X",
            label = xLabel,
            score = state.sessionXWins,
            accent = palette.xColor,
            container = palette.xContainer,
            isActive = !state.isGameOver && state.currentTurn == Mark.X,
            isAi = state.mode == GameMode.VS_AI && state.humanMark != Mark.X,
            timerSec = if (!state.isGameOver && state.currentTurn == Mark.X) state.timerRemainingSec else 0,
            modifier = Modifier.weight(1f)
        )

        Surface(
            modifier = Modifier.weight(0.74f),
            shape = RoundedCornerShape(18.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DRAWS",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
                Text(
                    text = state.sessionDraws.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary
                )
                if (state.mode == GameMode.VS_AI) {
                    Surface(
                        onClick = onSwapSide,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .testTag("swap_side_button"),
                        shape = RoundedCornerShape(8.dp),
                        color = palette.surfaceElevated
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Swap X or O side",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Be ${state.humanMark.opponent().name}",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                color = palette.textSecondary
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Streak ${state.stats.currentWinStreak}",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = palette.textSecondary
                    )
                }
            }
        }

        PlayerScoreCard(
            symbol = "O",
            label = oLabel,
            score = state.sessionOWins,
            accent = palette.oColor,
            container = palette.oContainer,
            isActive = !state.isGameOver && state.currentTurn == Mark.O,
            isAi = state.mode == GameMode.VS_AI && state.humanMark != Mark.O,
            timerSec = if (!state.isGameOver && state.currentTurn == Mark.O) state.timerRemainingSec else 0,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PlayerScoreCard(
    symbol: String,
    label: String,
    score: Int,
    accent: Color,
    container: Color,
    isActive: Boolean,
    isAi: Boolean,
    timerSec: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalTicTacToePalette.current
    val cardBg by animateColorAsState(
        targetValue = if (isActive) container else palette.surface,
        animationSpec = tween(220),
        label = "player_card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) accent else palette.border,
        animationSpec = tween(220),
        label = "player_card_border"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(if (isActive) 1.8.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (isAi) Icons.Rounded.SmartToy else Icons.Rounded.Person,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = symbol,
                    style = MaterialTheme.typography.titleLarge,
                    color = accent
                )
                Text(
                    text = score.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.textPrimary
                )
                if (timerSec > 0) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.22f))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "${timerSec}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModeAndVariantControls(
    state: GameUiState,
    onSelectMode: (GameMode) -> Unit,
    onSelectDifficulty: (AiDifficulty) -> Unit,
    onSelectBoardSize: (BoardSize) -> Unit,
    onSelectVariant: (RuleVariant) -> Unit,
    onSelectTimer: (TurnTimerOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTicTacToePalette.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Mode Switch + Board Sizes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.weight(1f)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    GameMode.entries.forEach { mode ->
                        val selected = state.mode == mode
                        Surface(
                            onClick = { onSelectMode(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("mode_${mode.name.lowercase()}"),
                            shape = RoundedCornerShape(11.dp),
                            color = if (selected) palette.surfaceElevated else Color.Transparent
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) palette.textPrimary else palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border)
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    BoardSize.entries.forEach { size ->
                        val selected = state.boardSize == size
                        Surface(
                            onClick = { onSelectBoardSize(size) },
                            modifier = Modifier
                                .height(38.dp)
                                .testTag("size_${size.dim}x${size.dim}"),
                            shape = RoundedCornerShape(11.dp),
                            color = if (selected) palette.oContainer else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = size.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) palette.oColor else palette.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Row 2: Rule Variant + Blitz Timer + AI Difficulty chips (scrollable horizontally)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RuleVariant.entries.forEach { variant ->
                val selected = state.ruleVariant == variant
                OptionPill(
                    label = if (variant == RuleVariant.INFINITY) "Infinity 3-Piece" else "Classic Rules",
                    icon = if (variant == RuleVariant.INFINITY) Icons.Rounded.AutoAwesome else null,
                    selected = selected,
                    accent = palette.winGlow,
                    tag = "variant_${variant.name.lowercase()}",
                    onClick = { onSelectVariant(variant) }
                )
            }

            if (state.mode == GameMode.VS_AI) {
                AiDifficulty.entries.forEach { diff ->
                    val selected = state.difficulty == diff
                    OptionPill(
                        label = diff.label,
                        icon = null,
                        selected = selected,
                        accent = palette.xColor,
                        tag = "diff_${diff.name.lowercase()}",
                        onClick = { onSelectDifficulty(diff) }
                    )
                }
            }

            TurnTimerOption.entries.forEach { timer ->
                val selected = state.timerOption == timer
                OptionPill(
                    label = if (timer == TurnTimerOption.OFF) "Timer Off" else "${timer.label} Blitz",
                    icon = Icons.Rounded.Timer,
                    selected = selected,
                    accent = palette.oColor,
                    tag = "timer_${timer.name.lowercase()}",
                    onClick = { onSelectTimer(timer) }
                )
            }
        }
    }
}

@Composable
private fun OptionPill(
    label: String,
    icon: ImageVector?,
    selected: Boolean,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    val palette = LocalTicTacToePalette.current
    Surface(
        onClick = onClick,
        modifier = Modifier
            .sizeIn(minHeight = 36.dp)
            .testTag(tag),
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.18f) else palette.surface,
        border = BorderStroke(1.dp, if (selected) accent else palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) accent else palette.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) palette.textPrimary else palette.textSecondary
            )
        }
    }
}

@Composable
fun ActionControlRow(
    canUndo: Boolean,
    canHint: Boolean,
    isGameOver: Boolean,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onNewRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTicTacToePalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onUndo,
            enabled = canUndo,
            modifier = Modifier
                .weight(1f)
                .sizeIn(minHeight = 48.dp)
                .testTag("undo_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (canUndo) palette.border else palette.border.copy(alpha = 0.25f)),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = "Undo move",
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text("Undo", style = MaterialTheme.typography.labelLarge)
        }

        FilledTonalButton(
            onClick = onHint,
            enabled = canHint,
            modifier = Modifier
                .weight(1f)
                .sizeIn(minHeight = 48.dp)
                .testTag("hint_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = palette.surfaceElevated,
                contentColor = palette.hintColor
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = "Smart move hint",
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text("Hint", style = MaterialTheme.typography.labelLarge)
        }

        Button(
            onClick = onNewRound,
            modifier = Modifier
                .weight(1.3f)
                .sizeIn(minHeight = 48.dp)
                .testTag("new_round_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isGameOver) palette.xColor else palette.oColor,
                contentColor = if (isGameOver) Color.White else Color(0xFF0F172A)
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = if (isGameOver) "Play again" else "Restart round",
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (isGameOver) "Play Again" else "Restart",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
