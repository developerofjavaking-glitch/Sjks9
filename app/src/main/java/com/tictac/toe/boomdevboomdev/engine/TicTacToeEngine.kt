package com.tictac.toe.boomdevboomdev.engine

import com.tictac.toe.boomdevboomdev.model.AiDifficulty
import com.tictac.toe.boomdevboomdev.model.BoardSize
import com.tictac.toe.boomdevboomdev.model.Mark
import com.tictac.toe.boomdevboomdev.model.MoveRecord
import com.tictac.toe.boomdevboomdev.model.RuleVariant
import com.tictac.toe.boomdevboomdev.model.WinResult
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object TicTacToeEngine {

    private val winLinesCache = mutableMapOf<Pair<Int, Int>, List<List<Int>>>()

    fun getWinLines(dim: Int, winLength: Int): List<List<Int>> {
        val key = dim to winLength
        winLinesCache[key]?.let { return it }

        val lines = mutableListOf<List<Int>>()
        val dirs = listOf(
            0 to 1,   // horizontal
            1 to 0,   // vertical
            1 to 1,   // diagonal down-right
            1 to -1   // diagonal down-left
        )

        for (r in 0 until dim) {
            for (c in 0 until dim) {
                for ((dr, dc) in dirs) {
                    val endR = r + (winLength - 1) * dr
                    val endC = c + (winLength - 1) * dc
                    if (endR in 0 until dim && endC in 0 until dim) {
                        val line = ArrayList<Int>(winLength)
                        for (step in 0 until winLength) {
                            line.add((r + step * dr) * dim + (c + step * dc))
                        }
                        lines.add(line)
                    }
                }
            }
        }

        winLinesCache[key] = lines
        return lines
    }

    fun evaluateBoard(board: List<Mark>, boardSize: BoardSize): WinResult? {
        val lines = getWinLines(boardSize.dim, boardSize.winLength)
        for (line in lines) {
            val first = board[line[0]]
            if (first != Mark.NONE) {
                var allMatch = true
                for (i in 1 until line.size) {
                    if (board[line[i]] != first) {
                        allMatch = false
                        break
                    }
                }
                if (allMatch) {
                    return WinResult(winner = first, winningCells = line, isDraw = false)
                }
            }
        }
        if (board.none { it == Mark.NONE }) {
            return WinResult(winner = Mark.NONE, winningCells = emptyList(), isDraw = true)
        }
        return null
    }

    data class MoveOutcome(
        val board: List<Mark>,
        val xQueue: List<Int>,
        val oQueue: List<Int>,
        val record: MoveRecord,
        val winResult: WinResult?
    )

    fun applyMove(
        board: List<Mark>,
        xQueue: List<Int>,
        oQueue: List<Int>,
        index: Int,
        mark: Mark,
        boardSize: BoardSize,
        variant: RuleVariant
    ): MoveOutcome? {
        if (index !in board.indices || board[index] != Mark.NONE || mark == Mark.NONE) return null

        val nextBoard = board.toMutableList()
        var nextXQueue = xQueue
        var nextOQueue = oQueue
        var removedIndex: Int? = null
        var removedMark: Mark? = null

        if (variant == RuleVariant.INFINITY && boardSize == BoardSize.THREE) {
            val queue = (if (mark == Mark.X) xQueue else oQueue).toMutableList()
            if (queue.size >= 3) {
                val oldest = queue.removeAt(0)
                nextBoard[oldest] = Mark.NONE
                removedIndex = oldest
                removedMark = mark
            }
            queue.add(index)
            if (mark == Mark.X) nextXQueue = queue else nextOQueue = queue
        } else {
            if (mark == Mark.X) nextXQueue = xQueue + index else nextOQueue = oQueue + index
        }

        nextBoard[index] = mark
        val result = evaluateBoard(nextBoard, boardSize)
        return MoveOutcome(
            board = nextBoard,
            xQueue = nextXQueue,
            oQueue = nextOQueue,
            record = MoveRecord(
                index = index,
                mark = mark,
                removedIndex = removedIndex,
                removedMark = removedMark
            ),
            winResult = result
        )
    }

    fun chooseBestMove(
        board: List<Mark>,
        xQueue: List<Int>,
        oQueue: List<Int>,
        aiMark: Mark,
        boardSize: BoardSize,
        variant: RuleVariant,
        difficulty: AiDifficulty,
        playerWinStreak: Int
    ): Int? {
        val emptyCells = board.indices.filter { board[it] == Mark.NONE }
        if (emptyCells.isEmpty()) return null

        val effectiveDifficulty = when (difficulty) {
            AiDifficulty.ADAPTIVE -> when {
                playerWinStreak >= 3 -> AiDifficulty.GRANDMASTER
                playerWinStreak >= 1 -> AiDifficulty.TACTICIAN
                else -> AiDifficulty.CASUAL
            }
            else -> difficulty
        }

        val humanMark = aiMark.opponent()

        // 1. Check immediate win first
        val winningMove = findImmediateWin(board, xQueue, oQueue, aiMark, boardSize, variant, emptyCells)
        if (winningMove != null) {
            if (effectiveDifficulty != AiDifficulty.CASUAL || Random.nextFloat() < 0.78f) {
                return winningMove
            }
        }

        // 2. Casual mode: mostly relaxed play
        if (effectiveDifficulty == AiDifficulty.CASUAL) {
            val blockMove = findImmediateWin(board, xQueue, oQueue, humanMark, boardSize, variant, emptyCells)
            if (blockMove != null && Random.nextFloat() < 0.38f) {
                return blockMove
            }
            return emptyCells.random()
        }

        // 3. Always block immediate opponent win in Tactician / Grandmaster
        val blockMove = findImmediateWin(board, xQueue, oQueue, humanMark, boardSize, variant, emptyCells)
        if (blockMove != null) {
            return blockMove
        }

        // 4. Tactician: 25% chance to pick a strong tactical candidate instead of deep search
        if (effectiveDifficulty == AiDifficulty.TACTICIAN && Random.nextFloat() < 0.22f) {
            val centers = preferredCenters(boardSize).filter { board[it] == Mark.NONE }
            if (centers.isNotEmpty()) return centers.random()
            return emptyCells.random()
        }

        // 5. Optimal search
        return computeOptimalMove(board, xQueue, oQueue, aiMark, boardSize, variant)
    }

    fun computeHintMove(
        board: List<Mark>,
        xQueue: List<Int>,
        oQueue: List<Int>,
        forMark: Mark,
        boardSize: BoardSize,
        variant: RuleVariant
    ): Int? {
        val emptyCells = board.indices.filter { board[it] == Mark.NONE }
        if (emptyCells.isEmpty()) return null
        val immediate = findImmediateWin(board, xQueue, oQueue, forMark, boardSize, variant, emptyCells)
        if (immediate != null) return immediate
        val block = findImmediateWin(board, xQueue, oQueue, forMark.opponent(), boardSize, variant, emptyCells)
        if (block != null) return block
        return computeOptimalMove(board, xQueue, oQueue, forMark, boardSize, variant)
    }

    private fun findImmediateWin(
        board: List<Mark>,
        xQueue: List<Int>,
        oQueue: List<Int>,
        mark: Mark,
        boardSize: BoardSize,
        variant: RuleVariant,
        emptyCells: List<Int>
    ): Int? {
        for (cell in emptyCells) {
            val outcome = applyMove(board, xQueue, oQueue, cell, mark, boardSize, variant)
            if (outcome?.winResult?.winner == mark) {
                return cell
            }
        }
        return null
    }

    private fun preferredCenters(boardSize: BoardSize): List<Int> = when (boardSize) {
        BoardSize.THREE -> listOf(4, 0, 2, 6, 8)
        BoardSize.FOUR -> listOf(5, 6, 9, 10)
        BoardSize.FIVE -> listOf(12, 6, 8, 16, 18, 7, 11, 13, 17)
    }

    private fun computeOptimalMove(
        board: List<Mark>,
        xQueue: List<Int>,
        oQueue: List<Int>,
        aiMark: Mark,
        boardSize: BoardSize,
        variant: RuleVariant
    ): Int? {
        val emptyCount = board.count { it == Mark.NONE }
        // Fast classic opening on empty 3x3 or large grids
        if (emptyCount == board.size) {
            return preferredCenters(boardSize).first()
        }

        val candidates = orderCandidates(board, boardSize)
        if (candidates.isEmpty()) return null

        val maxDepth = when {
            boardSize == BoardSize.THREE && variant == RuleVariant.CLASSIC -> 9
            boardSize == BoardSize.THREE && variant == RuleVariant.INFINITY -> 6
            boardSize == BoardSize.FOUR -> 4
            else -> 3
        }

        var bestScore = Int.MIN_VALUE
        val bestMoves = mutableListOf<Int>()

        for (cell in candidates) {
            val next = applyMove(board, xQueue, oQueue, cell, aiMark, boardSize, variant) ?: continue
            val score = minimax(
                board = next.board,
                xQueue = next.xQueue,
                oQueue = next.oQueue,
                turn = aiMark.opponent(),
                aiMark = aiMark,
                boardSize = boardSize,
                variant = variant,
                depth = 1,
                maxDepth = maxDepth,
                alpha = Int.MIN_VALUE,
                beta = Int.MAX_VALUE
            )
            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(cell)
            } else if (score == bestScore) {
                bestMoves.add(cell)
            }
        }

        return bestMoves.randomOrNull() ?: candidates.first()
    }

    private fun orderCandidates(board: List<Mark>, boardSize: BoardSize): List<Int> {
        val dim = boardSize.dim
        val empty = board.indices.filter { board[it] == Mark.NONE }
        if (dim == 3) {
            val priority = intArrayOf(4, 0, 2, 6, 8, 1, 3, 5, 7)
            return priority.filter { board[it] == Mark.NONE }
        }
        // On 4x4 and 5x5, prioritize center & cells adjacent to existing marks
        val center = (dim - 1) / 2.0
        return empty.sortedByDescending { idx ->
            val r = idx / dim
            val c = idx % dim
            var adjScore = 0
            for (dr in -1..1) {
                for (dc in -1..1) {
                    if (dr == 0 && dc == 0) continue
                    val nr = r + dr
                    val nc = c + dc
                    if (nr in 0 until dim && nc in 0 until dim) {
                        if (board[nr * dim + nc] != Mark.NONE) adjScore += 10
                    }
                }
            }
            val distPenalty = ((kotlin.math.abs(r - center) + kotlin.math.abs(c - center)) * 2).toInt()
            adjScore - distPenalty
        }
    }

    private fun minimax(
        board: List<Mark>,
        xQueue: List<Int>,
        oQueue: List<Int>,
        turn: Mark,
        aiMark: Mark,
        boardSize: BoardSize,
        variant: RuleVariant,
        depth: Int,
        maxDepth: Int,
        alpha: Int,
        beta: Int
    ): Int {
        val eval = evaluateBoard(board, boardSize)
        if (eval != null) {
            return when {
                eval.isDraw -> 0
                eval.winner == aiMark -> 1000 - depth * 12
                else -> -1000 + depth * 12
            }
        }
        if (depth >= maxDepth) {
            return heuristicScore(board, aiMark, boardSize)
        }

        var a = alpha
        var b = beta
        val candidates = orderCandidates(board, boardSize).let {
            if (boardSize.dim >= 4 && it.size > 10) it.take(10) else it
        }

        if (turn == aiMark) {
            var best = Int.MIN_VALUE
            for (cell in candidates) {
                val next = applyMove(board, xQueue, oQueue, cell, turn, boardSize, variant) ?: continue
                val score = minimax(
                    board = next.board,
                    xQueue = next.xQueue,
                    oQueue = next.oQueue,
                    turn = turn.opponent(),
                    aiMark = aiMark,
                    boardSize = boardSize,
                    variant = variant,
                    depth = depth + 1,
                    maxDepth = maxDepth,
                    alpha = a,
                    beta = b
                )
                best = max(best, score)
                a = max(a, best)
                if (b <= a) break
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (cell in candidates) {
                val next = applyMove(board, xQueue, oQueue, cell, turn, boardSize, variant) ?: continue
                val score = minimax(
                    board = next.board,
                    xQueue = next.xQueue,
                    oQueue = next.oQueue,
                    turn = turn.opponent(),
                    aiMark = aiMark,
                    boardSize = boardSize,
                    variant = variant,
                    depth = depth + 1,
                    maxDepth = maxDepth,
                    alpha = a,
                    beta = b
                )
                best = min(best, score)
                b = min(b, best)
                if (b <= a) break
            }
            return best
        }
    }

    private fun heuristicScore(board: List<Mark>, aiMark: Mark, boardSize: BoardSize): Int {
        val humanMark = aiMark.opponent()
        val lines = getWinLines(boardSize.dim, boardSize.winLength)
        var score = 0
        for (line in lines) {
            var aiCount = 0
            var humanCount = 0
            for (idx in line) {
                val cell = board[idx]
                if (cell == aiMark) aiCount++
                else if (cell == humanMark) humanCount++
            }
            if (aiCount > 0 && humanCount == 0) {
                score += when (aiCount) {
                    1 -> 2
                    2 -> 14
                    3 -> 90
                    else -> 250
                }
            } else if (humanCount > 0 && aiCount == 0) {
                score -= when (humanCount) {
                    1 -> 2
                    2 -> 16
                    3 -> 110
                    else -> 280
                }
            }
        }
        return score
    }
}
