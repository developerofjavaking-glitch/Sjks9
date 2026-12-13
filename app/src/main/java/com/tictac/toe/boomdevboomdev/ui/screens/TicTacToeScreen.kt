package com.tictac.toe.boomdevboomdev.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.tictac.toe.boomdevboomdev.model.GameMode
import com.tictac.toe.boomdevboomdev.model.GameUiState
import com.tictac.toe.boomdevboomdev.model.Mark
import com.tictac.toe.boomdevboomdev.model.RuleVariant
import com.tictac.toe.boomdevboomdev.ui.GameViewModel
import com.tictac.toe.boomdevboomdev.ui.components.ActionControlRow
import com.tictac.toe.boomdevboomdev.ui.components.ModeAndVariantControls
import com.tictac.toe.boomdevboomdev.ui.components.ScoreboardStrip
import com.tictac.toe.boomdevboomdev.ui.components.TicTacToeBoard
import com.tictac.toe.boomdevboomdev.ui.components.TopGameBar
import com.tictac.toe.boomdevboomdev.ui.theme.LocalTicTacToePalette

@Composable
fun TicTacToeScreen(
    state: GameUiState,
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalTicTacToePalette.current
    var showStats by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgBottom)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val isWideLayout = maxWidth > 680.dp && maxWidth > maxHeight

            if (isWideLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1040.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        TopGameBar(
                            soundEnabled = state.settings.soundEnabled,
                            onToggleSound = viewModel::toggleSound,
                            onOpenStats = {
                                viewModel.playUiTap()
                                showStats = true
                            },
                            onOpenRules = {
                                viewModel.playUiTap()
                                showRules = true
                            },
                            onOpenSettings = {
                                viewModel.playUiTap()
                                showSettings = true
                            }
                        )
                        ScoreboardStrip(
                            state = state,
                            onSwapSide = viewModel::swapHumanMark
                        )
                        StatusBanner(state = state)
                        ModeAndVariantControls(
                            state = state,
                            onSelectMode = viewModel::setMode,
                            onSelectDifficulty = viewModel::setDifficulty,
                            onSelectBoardSize = viewModel::setBoardSize,
                            onSelectVariant = viewModel::setRuleVariant,
                            onSelectTimer = viewModel::setTimerOption
                        )
                        ActionControlRow(
                            canUndo = state.canUndo,
                            canHint = !state.isGameOver && !state.isAiThinking,
                            isGameOver = state.isGameOver,
                            onUndo = viewModel::onUndo,
                            onHint = viewModel::onHint,
                            onNewRound = { viewModel.startNewRound() }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        TicTacToeBoard(
                            board = state.board,
                            boardSize = state.boardSize,
                            winResult = state.winResult,
                            hintCell = state.hintCell,
                            lastMovedCell = state.lastMovedCell,
                            nextToVanishIndex = state.nextToVanishIndex,
                            isInteractive = !state.isGameOver && !state.isAiThinking,
                            onCellTap = viewModel::onCellTapped,
                            modifier = Modifier.widthIn(max = 460.dp)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 540.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TopGameBar(
                        soundEnabled = state.settings.soundEnabled,
                        onToggleSound = viewModel::toggleSound,
                        onOpenStats = {
                            viewModel.playUiTap()
                            showStats = true
                        },
                        onOpenRules = {
                            viewModel.playUiTap()
                            showRules = true
                        },
                        onOpenSettings = {
                            viewModel.playUiTap()
                            showSettings = true
                        }
                    )

                    ScoreboardStrip(
                        state = state,
                        onSwapSide = viewModel::swapHumanMark
                    )

                    ModeAndVariantControls(
                        state = state,
                        onSelectMode = viewModel::setMode,
                        onSelectDifficulty = viewModel::setDifficulty,
                        onSelectBoardSize = viewModel::setBoardSize,
                        onSelectVariant = viewModel::setRuleVariant,
                        onSelectTimer = viewModel::setTimerOption
                    )

                    StatusBanner(state = state)

                    TicTacToeBoard(
                        board = state.board,
                        boardSize = state.boardSize,
                        winResult = state.winResult,
                        hintCell = state.hintCell,
                        lastMovedCell = state.lastMovedCell,
                        nextToVanishIndex = state.nextToVanishIndex,
                        isInteractive = !state.isGameOver && !state.isAiThinking,
                        onCellTap = viewModel::onCellTapped,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .padding(vertical = 4.dp)
                            .widthIn(max = 420.dp)
                    )

                    Spacer(Modifier.height(2.dp))

                    ActionControlRow(
                        canUndo = state.canUndo,
                        canHint = !state.isGameOver && !state.isAiThinking,
                        isGameOver = state.isGameOver,
                        onUndo = viewModel::onUndo,
                        onHint = viewModel::onHint,
                        onNewRound = { viewModel.startNewRound() }
                    )
                }
            }
        }
    }

    if (showStats) {
        StatsBottomSheet(
            stats = state.stats,
            onResetStats = viewModel::resetAllStats,
            onDismiss = { showStats = false }
        )
    }

    if (showSettings) {
        SettingsBottomSheet(
            settings = state.settings,
            onSelectTheme = viewModel::setTheme,
            onUpdateSettings = viewModel::updateSettings,
            onResetSession = viewModel::resetSessionScores,
            onDismiss = { showSettings = false }
        )
    }

    if (showRules) {
        HowToPlayBottomSheet(
            onDismiss = { showRules = false }
        )
    }
}

@Composable
private fun StatusBanner(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalTicTacToePalette.current
    val (headline, accent) = when {
        state.winResult != null && state.winResult.isDraw ->
            "Stalemate — It's a Draw!" to palette.drawColor
        state.winResult != null -> {
            val winMark = state.winResult.winner
            val text = when {
                state.mode == GameMode.VS_AI && winMark == state.humanMark -> "Victory! You Beat the AI"
                state.mode == GameMode.VS_AI -> "AI Wins This Round"
                winMark == Mark.X -> "${state.settings.playerXName} Wins!"
                else -> "${state.settings.playerOName} Wins!"
            }
            text to if (winMark == Mark.X) palette.xColor else palette.oColor
        }
        state.isAiThinking -> "AI (${state.difficulty.label}) is thinking..." to palette.oColor
        state.ruleVariant == RuleVariant.INFINITY && state.nextToVanishIndex != null ->
            "${state.currentTurn.name}'s Turn • Oldest mark fades next" to
                if (state.currentTurn == Mark.X) palette.xColor else palette.oColor
        state.mode == GameMode.VS_AI && state.currentTurn == state.humanMark ->
            "Your Turn (${state.humanMark.name})" to
                if (state.humanMark == Mark.X) palette.xColor else palette.oColor
        else -> {
            val activeName = if (state.currentTurn == Mark.X) state.settings.playerXName else state.settings.playerOName
            "$activeName's Turn (${state.currentTurn.name})" to
                if (state.currentTurn == Mark.X) palette.xColor else palette.oColor
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        AnimatedContent(
            targetState = headline,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "status_banner_anim"
        ) { text ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (state.winResult != null) {
                    androidx.compose.material3.Icon(
                        imageVector = if (state.winResult.isDraw) Icons.Rounded.Handshake else Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                } else if (state.ruleVariant == RuleVariant.INFINITY) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(accent, CircleShape)
                    )
                }
                Spacer(Modifier.size(8.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
            }
        }
    }
}
