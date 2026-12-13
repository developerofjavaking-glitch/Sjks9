package com.tictac.toe.boomdevboomdev.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tictac.toe.boomdevboomdev.model.BoardSize
import com.tictac.toe.boomdevboomdev.model.Mark
import com.tictac.toe.boomdevboomdev.model.WinResult
import com.tictac.toe.boomdevboomdev.ui.theme.LocalTicTacToePalette

@Composable
fun TicTacToeBoard(
    board: List<Mark>,
    boardSize: BoardSize,
    winResult: WinResult?,
    hintCell: Int?,
    lastMovedCell: Int?,
    nextToVanishIndex: Int?,
    isInteractive: Boolean,
    onCellTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTicTacToePalette.current
    val dim = boardSize.dim
    val winSet = remember(winResult) { winResult?.winningCells?.toSet().orEmpty() }

    val strikeProgress = remember { Animatable(0f) }
    LaunchedEffect(winResult) {
        if (winResult != null && !winResult.isDraw && winResult.winningCells.size >= 2) {
            strikeProgress.snapTo(0f)
            strikeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        } else {
            strikeProgress.snapTo(0f)
        }
    }

    val cellGap = when (dim) {
        3 -> 10.dp
        4 -> 8.dp
        else -> 6.dp
    }
    val boardPadding = when (dim) {
        3 -> 14.dp
        4 -> 12.dp
        else -> 10.dp
    }

    Surface(
        modifier = modifier.aspectRatio(1f),
        shape = RoundedCornerShape(26.dp),
        color = palette.boardSurface,
        border = BorderStroke(1.5.dp, palette.border),
        tonalElevation = 4.dp,
        shadowElevation = 8.dp
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(boardPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(cellGap)
            ) {
                for (r in 0 until dim) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(cellGap)
                    ) {
                        for (c in 0 until dim) {
                            val idx = r * dim + c
                            val mark = board.getOrElse(idx) { Mark.NONE }
                            val isWinCell = idx in winSet
                            val isHint = idx == hintCell && mark == Mark.NONE
                            val isLast = idx == lastMovedCell && mark != Mark.NONE
                            val isVanishTarget = idx == nextToVanishIndex && mark != Mark.NONE

                            BoardCell(
                                index = idx,
                                row = r,
                                col = c,
                                dim = dim,
                                mark = mark,
                                isWinCell = isWinCell,
                                isHint = isHint,
                                isLastMoved = isLast,
                                isVanishTarget = isVanishTarget,
                                enabled = isInteractive && mark == Mark.NONE && winResult == null,
                                onClick = { onCellTap(idx) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Winning strike-through line overlay
            if (winResult != null && !winResult.isDraw && winResult.winningCells.size >= 2) {
                val firstIdx = winResult.winningCells.first()
                val lastIdx = winResult.winningCells.last()
                val strikeColor = if (winResult.winner == Mark.X) palette.xColor else palette.oColor

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gapPx = cellGap.toPx()
                    val cellW = (size.width - gapPx * (dim - 1)) / dim
                    val cellH = (size.height - gapPx * (dim - 1)) / dim

                    fun centerOf(index: Int): Offset {
                        val row = index / dim
                        val col = index % dim
                        return Offset(
                            x = col * (cellW + gapPx) + cellW / 2f,
                            y = row * (cellH + gapPx) + cellH / 2f
                        )
                    }

                    val start = centerOf(firstIdx)
                    val end = centerOf(lastIdx)
                    val currentEnd = Offset(
                        x = start.x + (end.x - start.x) * strikeProgress.value,
                        y = start.y + (end.y - start.y) * strikeProgress.value
                    )

                    drawLine(
                        color = strikeColor.copy(alpha = 0.28f),
                        start = start,
                        end = currentEnd,
                        strokeWidth = (cellW * 0.22f).coerceIn(14f, 30f),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.92f),
                        start = start,
                        end = currentEnd,
                        strokeWidth = (cellW * 0.085f).coerceIn(6f, 12f),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardCell(
    index: Int,
    row: Int,
    col: Int,
    dim: Int,
    mark: Mark,
    isWinCell: Boolean,
    isHint: Boolean,
    isLastMoved: Boolean,
    isVanishTarget: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTicTacToePalette.current
    val cornerRadius = when (dim) {
        3 -> 18.dp
        4 -> 14.dp
        else -> 11.dp
    }

    val infiniteTransition = rememberInfiniteTransition(label = "cell_pulse_$index")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val bgColor by animateColorAsState(
        targetValue = when {
            isWinCell && mark == Mark.X -> palette.xContainer
            isWinCell && mark == Mark.O -> palette.oContainer
            isHint -> palette.hintColor.copy(alpha = 0.16f)
            isLastMoved -> palette.cellHover
            else -> palette.cellSurface
        },
        animationSpec = tween(220),
        label = "cell_bg"
    )

    val borderColor = when {
        isWinCell && mark == Mark.X -> palette.xColor.copy(alpha = 0.85f)
        isWinCell && mark == Mark.O -> palette.oColor.copy(alpha = 0.85f)
        isHint -> palette.hintColor.copy(alpha = pulseAlpha)
        isVanishTarget -> palette.textSecondary.copy(alpha = pulseAlpha * 0.65f)
        isLastMoved -> palette.border
        else -> palette.gridLine.copy(alpha = 0.45f)
    }

    val cellScale by animateFloatAsState(
        targetValue = if (isWinCell) 1.03f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "win_scale"
    )

    val markDesc = when (mark) {
        Mark.X -> "X"
        Mark.O -> "O"
        Mark.NONE -> "empty"
    }

    Surface(
        modifier = modifier
            .scale(cellScale)
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick
            )
            .semantics {
                contentDescription = "Row ${row + 1} Column ${col + 1}, $markDesc"
            }
            .testTag("board_cell_$index"),
        shape = RoundedCornerShape(cornerRadius),
        color = bgColor,
        border = BorderStroke(
            width = if (isWinCell || isHint) 2.dp else 1.dp,
            color = borderColor
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (mark != Mark.NONE) {
                val drawProgress = remember(index, mark) { Animatable(0f) }
                LaunchedEffect(index, mark) {
                    drawProgress.snapTo(0f)
                    drawProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                    )
                }

                val markAlpha = if (isVanishTarget) pulseAlpha * 0.55f else 1f
                val strokeFraction = when (dim) {
                    3 -> 0.145f
                    4 -> 0.155f
                    else -> 0.165f
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            when (dim) {
                                3 -> 18.dp
                                4 -> 13.dp
                                else -> 10.dp
                            }
                        )
                ) {
                    val strokeW = size.minDimension * strokeFraction
                    if (mark == Mark.X) {
                        val color = palette.xColor.copy(alpha = markAlpha)
                        val p1 = drawProgress.value.coerceIn(0f, 0.5f) * 2f
                        val p2 = ((drawProgress.value - 0.5f).coerceIn(0f, 0.5f)) * 2f

                        if (p1 > 0f) {
                            drawLine(
                                color = color,
                                start = Offset(0f, 0f),
                                end = Offset(size.width * p1, size.height * p1),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                        }
                        if (p2 > 0f) {
                            drawLine(
                                color = color,
                                start = Offset(size.width, 0f),
                                end = Offset(size.width * (1f - p2), size.height * p2),
                                strokeWidth = strokeW,
                                cap = StrokeCap.Round
                            )
                        }
                    } else {
                        val color = palette.oColor.copy(alpha = markAlpha)
                        val inset = strokeW / 2f
                        drawArc(
                            color = color,
                            startAngle = -90f,
                            sweepAngle = 360f * drawProgress.value,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - strokeW, size.height - strokeW),
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }
                }

                if (isVanishTarget) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .background(
                                color = palette.surfaceElevated.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "FADING",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 8.sp),
                            color = palette.textSecondary
                        )
                    }
                }
            } else if (isHint) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp)
                ) {
                    drawCircle(
                        color = palette.hintColor.copy(alpha = pulseAlpha),
                        radius = size.minDimension * 0.28f,
                        style = Stroke(width = 6f)
                    )
                }
            }
        }
    }
}
