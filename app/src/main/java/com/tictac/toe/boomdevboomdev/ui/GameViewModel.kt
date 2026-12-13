package com.tictac.toe.boomdevboomdev.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tictac.toe.boomdevboomdev.audio.TicTacToeSoundEngine
import com.tictac.toe.boomdevboomdev.data.TicTacToePreferences
import com.tictac.toe.boomdevboomdev.engine.TicTacToeEngine
import com.tictac.toe.boomdevboomdev.model.AiDifficulty
import com.tictac.toe.boomdevboomdev.model.AppSettings
import com.tictac.toe.boomdevboomdev.model.BoardSize
import com.tictac.toe.boomdevboomdev.model.BoardTheme
import com.tictac.toe.boomdevboomdev.model.GameMode
import com.tictac.toe.boomdevboomdev.model.GameUiState
import com.tictac.toe.boomdevboomdev.model.Mark
import com.tictac.toe.boomdevboomdev.model.MatchHistoryEntry
import com.tictac.toe.boomdevboomdev.model.RuleVariant
import com.tictac.toe.boomdevboomdev.model.TurnTimerOption
import com.tictac.toe.boomdevboomdev.model.WinResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = TicTacToePreferences(application)
    private val soundEngine = TicTacToeSoundEngine(application)

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null
    private var timerJob: Job? = null

    private fun createInitialState(): GameUiState {
        val settings = prefs.loadSettings()
        val stats = prefs.loadStats()
        soundEngine.soundEnabled = settings.soundEnabled
        soundEngine.hapticsEnabled = settings.hapticsEnabled
        return GameUiState(
            settings = settings,
            stats = stats
        )
    }

    fun onCellTapped(index: Int) {
        val state = _uiState.value
        if (state.isGameOver || state.isAiThinking) return
        if (state.mode == GameMode.VS_AI && state.currentTurn != state.humanMark) return
        if (index !in state.board.indices || state.board[index] != Mark.NONE) return

        commitMove(index)
    }

    private fun commitMove(index: Int) {
        val state = _uiState.value
        val activeMark = state.currentTurn
        val outcome = TicTacToeEngine.applyMove(
            board = state.board,
            xQueue = state.xQueue,
            oQueue = state.oQueue,
            index = index,
            mark = activeMark,
            boardSize = state.boardSize,
            variant = state.ruleVariant
        ) ?: return

        if (activeMark == Mark.X) soundEngine.playPlaceX() else soundEngine.playPlaceO()
        if (outcome.record.removedIndex != null) {
            soundEngine.playVanish()
        }

        val updatedHistory = state.moveHistory + outcome.record
        val result = outcome.winResult

        if (result != null) {
            timerJob?.cancel()
            val updatedStats = recordFinishedMatch(state, result, updatedHistory.size)
            prefs.saveStats(updatedStats)
            playOutcomeSound(state, result)

            _uiState.update {
                it.copy(
                    board = outcome.board,
                    xQueue = outcome.xQueue,
                    oQueue = outcome.oQueue,
                    moveHistory = updatedHistory,
                    winResult = result,
                    isAiThinking = false,
                    hintCell = null,
                    lastMovedCell = index,
                    vanishedCell = outcome.record.removedIndex,
                    timerRemainingSec = 0,
                    sessionXWins = it.sessionXWins + if (result.winner == Mark.X) 1 else 0,
                    sessionOWins = it.sessionOWins + if (result.winner == Mark.O) 1 else 0,
                    sessionDraws = it.sessionDraws + if (result.isDraw) 1 else 0,
                    stats = updatedStats
                )
            }
            return
        }

        val nextTurn = activeMark.opponent()
        _uiState.update {
            it.copy(
                board = outcome.board,
                xQueue = outcome.xQueue,
                oQueue = outcome.oQueue,
                moveHistory = updatedHistory,
                currentTurn = nextTurn,
                isAiThinking = it.mode == GameMode.VS_AI && nextTurn != it.humanMark,
                hintCell = null,
                lastMovedCell = index,
                vanishedCell = outcome.record.removedIndex
            )
        }

        val afterState = _uiState.value
        if (afterState.mode == GameMode.VS_AI && afterState.currentTurn != afterState.humanMark) {
            scheduleAiMove()
        } else {
            restartTurnTimer()
        }
    }

    private fun playOutcomeSound(state: GameUiState, result: WinResult) {
        when {
            result.isDraw -> soundEngine.playDraw()
            state.mode == GameMode.VS_AI && result.winner != state.humanMark -> soundEngine.playLose()
            else -> soundEngine.playWin()
        }
    }

    private fun recordFinishedMatch(
        state: GameUiState,
        result: WinResult,
        moveCount: Int
    ): com.tictac.toe.boomdevboomdev.model.PlayerStats {
        val current = state.stats
        val humanWonVsAi = state.mode == GameMode.VS_AI && result.winner == state.humanMark
        val aiWonVsHuman = state.mode == GameMode.VS_AI && !result.isDraw && result.winner != state.humanMark

        val newStreak = when {
            state.mode == GameMode.VS_AI -> when {
                humanWonVsAi -> current.currentWinStreak + 1
                aiWonVsHuman -> 0
                else -> current.currentWinStreak
            }
            !result.isDraw -> current.currentWinStreak + 1
            else -> 0
        }

        val entry = MatchHistoryEntry(
            id = System.currentTimeMillis(),
            mode = state.mode,
            difficulty = if (state.mode == GameMode.VS_AI) state.difficulty else null,
            boardSize = state.boardSize,
            variant = state.ruleVariant,
            winner = result.winner,
            moveCount = moveCount,
            timestampMs = System.currentTimeMillis()
        )

        return current.copy(
            totalGames = current.totalGames + 1,
            xWins = current.xWins + if (result.winner == Mark.X) 1 else 0,
            oWins = current.oWins + if (result.winner == Mark.O) 1 else 0,
            draws = current.draws + if (result.isDraw) 1 else 0,
            currentWinStreak = newStreak,
            bestWinStreak = maxOf(current.bestWinStreak, newStreak),
            aiWins = current.aiWins + if (humanWonVsAi) 1 else 0,
            aiLosses = current.aiLosses + if (aiWonVsHuman) 1 else 0,
            recentMatches = (listOf(entry) + current.recentMatches).take(15)
        )
    }

    private fun scheduleAiMove() {
        aiJob?.cancel()
        timerJob?.cancel()
        aiJob = viewModelScope.launch {
            delay(320L)
            val snap = _uiState.value
            if (snap.isGameOver || snap.mode != GameMode.VS_AI || snap.currentTurn == snap.humanMark) {
                _uiState.update { it.copy(isAiThinking = false) }
                return@launch
            }
            val move = withContext(Dispatchers.Default) {
                TicTacToeEngine.chooseBestMove(
                    board = snap.board,
                    xQueue = snap.xQueue,
                    oQueue = snap.oQueue,
                    aiMark = snap.currentTurn,
                    boardSize = snap.boardSize,
                    variant = snap.ruleVariant,
                    difficulty = snap.difficulty,
                    playerWinStreak = snap.stats.currentWinStreak
                )
            }
            if (move != null && !_uiState.value.isGameOver) {
                commitMove(move)
            } else {
                _uiState.update { it.copy(isAiThinking = false) }
            }
        }
    }

    private fun restartTurnTimer() {
        timerJob?.cancel()
        val state = _uiState.value
        val limit = state.timerOption.seconds
        if (limit <= 0 || state.isGameOver || state.isAiThinking) {
            _uiState.update { it.copy(timerRemainingSec = 0) }
            return
        }
        _uiState.update { it.copy(timerRemainingSec = limit) }
        timerJob = viewModelScope.launch {
            var remaining = limit
            while (remaining > 0) {
                delay(1000L)
                remaining--
                val curr = _uiState.value
                if (curr.isGameOver || curr.isAiThinking) return@launch
                _uiState.update { it.copy(timerRemainingSec = remaining) }
            }
            val expired = _uiState.value
            if (!expired.isGameOver && !expired.isAiThinking) {
                val empty = expired.board.indices.filter { expired.board[it] == Mark.NONE }
                if (empty.isNotEmpty()) {
                    commitMove(empty.random())
                }
            }
        }
    }

    fun onUndo() {
        val state = _uiState.value
        if (!state.canUndo) return

        val stepsToUndo = if (state.mode == GameMode.VS_AI) {
            // Undo AI response + human move if AI moved last, or just human move if AI started and only AI didn't move yet
            if (state.moveHistory.last().mark != state.humanMark && state.moveHistory.size >= 2) 2 else 1
        } else {
            1
        }

        val mutableBoard = state.board.toMutableList()
        val mutableXQueue = state.xQueue.toMutableList()
        val mutableOQueue = state.oQueue.toMutableList()
        val mutableHistory = state.moveHistory.toMutableList()

        repeat(stepsToUndo.coerceAtMost(mutableHistory.size)) {
            val last = mutableHistory.removeAt(mutableHistory.lastIndex)
            mutableBoard[last.index] = Mark.NONE
            if (last.mark == Mark.X && mutableXQueue.isNotEmpty()) {
                mutableXQueue.removeAt(mutableXQueue.lastIndex)
            } else if (last.mark == Mark.O && mutableOQueue.isNotEmpty()) {
                mutableOQueue.removeAt(mutableOQueue.lastIndex)
            }
            if (last.removedIndex != null && last.removedMark != null) {
                mutableBoard[last.removedIndex] = last.removedMark
                if (last.removedMark == Mark.X) {
                    mutableXQueue.add(0, last.removedIndex)
                } else {
                    mutableOQueue.add(0, last.removedIndex)
                }
            }
        }

        val nextTurn = if (mutableHistory.isEmpty()) {
            state.startingMark
        } else {
            mutableHistory.last().mark.opponent()
        }

        soundEngine.playUndo()
        _uiState.update {
            it.copy(
                board = mutableBoard,
                xQueue = mutableXQueue,
                oQueue = mutableOQueue,
                moveHistory = mutableHistory,
                currentTurn = nextTurn,
                hintCell = null,
                lastMovedCell = mutableHistory.lastOrNull()?.index,
                vanishedCell = null,
                isAiThinking = false
            )
        }
        restartTurnTimer()
    }

    fun onHint() {
        val state = _uiState.value
        if (state.isGameOver || state.isAiThinking) return
        viewModelScope.launch {
            val hint = withContext(Dispatchers.Default) {
                TicTacToeEngine.computeHintMove(
                    board = state.board,
                    xQueue = state.xQueue,
                    oQueue = state.oQueue,
                    forMark = state.currentTurn,
                    boardSize = state.boardSize,
                    variant = state.ruleVariant
                )
            }
            if (hint != null) {
                soundEngine.playHint()
                _uiState.update { it.copy(hintCell = hint) }
            }
        }
    }

    fun startNewRound(rotateStarter: Boolean = true) {
        aiJob?.cancel()
        timerJob?.cancel()
        soundEngine.playNewRound()

        val state = _uiState.value
        val nextStarter = if (rotateStarter && state.settings.swapStarterEachRound && state.winResult != null) {
            state.startingMark.opponent()
        } else {
            state.startingMark
        }

        resetBoardWith(
            mode = state.mode,
            difficulty = state.difficulty,
            boardSize = state.boardSize,
            ruleVariant = state.ruleVariant,
            timerOption = state.timerOption,
            startingMark = nextStarter,
            humanMark = state.humanMark
        )
    }

    fun setMode(mode: GameMode) {
        if (_uiState.value.mode == mode) return
        soundEngine.playTap()
        val s = _uiState.value
        resetBoardWith(
            mode = mode,
            difficulty = s.difficulty,
            boardSize = s.boardSize,
            ruleVariant = s.ruleVariant,
            timerOption = s.timerOption,
            startingMark = Mark.X,
            humanMark = s.humanMark
        )
    }

    fun setDifficulty(difficulty: AiDifficulty) {
        if (_uiState.value.difficulty == difficulty) return
        soundEngine.playTap()
        val s = _uiState.value
        resetBoardWith(
            mode = GameMode.VS_AI,
            difficulty = difficulty,
            boardSize = s.boardSize,
            ruleVariant = s.ruleVariant,
            timerOption = s.timerOption,
            startingMark = Mark.X,
            humanMark = s.humanMark
        )
    }

    fun setBoardSize(boardSize: BoardSize) {
        if (_uiState.value.boardSize == boardSize) return
        soundEngine.playTap()
        val s = _uiState.value
        val nextVariant = if (boardSize != BoardSize.THREE) RuleVariant.CLASSIC else s.ruleVariant
        resetBoardWith(
            mode = s.mode,
            difficulty = s.difficulty,
            boardSize = boardSize,
            ruleVariant = nextVariant,
            timerOption = s.timerOption,
            startingMark = Mark.X,
            humanMark = s.humanMark
        )
    }

    fun setRuleVariant(variant: RuleVariant) {
        if (_uiState.value.ruleVariant == variant) return
        soundEngine.playTap()
        val s = _uiState.value
        val nextSize = if (variant == RuleVariant.INFINITY) BoardSize.THREE else s.boardSize
        resetBoardWith(
            mode = s.mode,
            difficulty = s.difficulty,
            boardSize = nextSize,
            ruleVariant = variant,
            timerOption = s.timerOption,
            startingMark = Mark.X,
            humanMark = s.humanMark
        )
    }

    fun setTimerOption(option: TurnTimerOption) {
        if (_uiState.value.timerOption == option) return
        soundEngine.playTap()
        _uiState.update { it.copy(timerOption = option) }
        restartTurnTimer()
    }

    fun swapHumanMark() {
        soundEngine.playTap()
        val s = _uiState.value
        val nextHuman = s.humanMark.opponent()
        resetBoardWith(
            mode = s.mode,
            difficulty = s.difficulty,
            boardSize = s.boardSize,
            ruleVariant = s.ruleVariant,
            timerOption = s.timerOption,
            startingMark = Mark.X,
            humanMark = nextHuman
        )
    }

    private fun resetBoardWith(
        mode: GameMode,
        difficulty: AiDifficulty,
        boardSize: BoardSize,
        ruleVariant: RuleVariant,
        timerOption: TurnTimerOption,
        startingMark: Mark,
        humanMark: Mark
    ) {
        aiJob?.cancel()
        timerJob?.cancel()

        val aiStarts = mode == GameMode.VS_AI && startingMark != humanMark
        _uiState.update {
            it.copy(
                mode = mode,
                difficulty = difficulty,
                boardSize = boardSize,
                ruleVariant = ruleVariant,
                timerOption = timerOption,
                board = List(boardSize.dim * boardSize.dim) { Mark.NONE },
                xQueue = emptyList(),
                oQueue = emptyList(),
                moveHistory = emptyList(),
                currentTurn = startingMark,
                startingMark = startingMark,
                humanMark = humanMark,
                winResult = null,
                isAiThinking = aiStarts,
                hintCell = null,
                lastMovedCell = null,
                vanishedCell = null,
                timerRemainingSec = if (aiStarts) 0 else timerOption.seconds
            )
        }

        if (aiStarts) {
            scheduleAiMove()
        } else {
            restartTurnTimer()
        }
    }

    fun setTheme(theme: BoardTheme) {
        soundEngine.playTap()
        updateSettings(_uiState.value.settings.copy(theme = theme))
    }

    fun toggleSound() {
        val next = !_uiState.value.settings.soundEnabled
        updateSettings(_uiState.value.settings.copy(soundEnabled = next))
        if (next) soundEngine.playTap()
    }

    fun toggleHaptics() {
        val next = !_uiState.value.settings.hapticsEnabled
        updateSettings(_uiState.value.settings.copy(hapticsEnabled = next))
        soundEngine.playTap()
    }

    fun updateSettings(settings: AppSettings) {
        soundEngine.soundEnabled = settings.soundEnabled
        soundEngine.hapticsEnabled = settings.hapticsEnabled
        prefs.saveSettings(settings)
        _uiState.update { it.copy(settings = settings) }
    }

    fun resetSessionScores() {
        soundEngine.playTap()
        _uiState.update {
            it.copy(sessionXWins = 0, sessionOWins = 0, sessionDraws = 0)
        }
    }

    fun resetAllStats() {
        soundEngine.playTap()
        val empty = prefs.resetStats()
        _uiState.update {
            it.copy(
                stats = empty,
                sessionXWins = 0,
                sessionOWins = 0,
                sessionDraws = 0
            )
        }
    }

    fun playUiTap() {
        soundEngine.playTap()
    }

    override fun onCleared() {
        aiJob?.cancel()
        timerJob?.cancel()
        soundEngine.release()
        super.onCleared()
    }
}
