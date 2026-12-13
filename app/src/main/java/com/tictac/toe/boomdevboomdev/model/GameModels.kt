package com.tictac.toe.boomdevboomdev.model

enum class Mark {
    NONE,
    X,
    O;

    fun opponent(): Mark = when (this) {
        X -> O
        O -> X
        NONE -> NONE
    }
}

enum class GameMode(val label: String) {
    VS_AI("vs AI"),
    LOCAL_PVP("2 Players")
}

enum class AiDifficulty(val label: String, val subtitle: String) {
    CASUAL("Casual", "Relaxed & beatable"),
    TACTICIAN("Tactician", "Blocks & spots forks"),
    GRANDMASTER("Grandmaster", "Optimal Minimax"),
    ADAPTIVE("Adaptive", "Scales with your streak")
}

enum class BoardSize(val dim: Int, val winLength: Int, val label: String) {
    THREE(3, 3, "3×3"),
    FOUR(4, 4, "4×4"),
    FIVE(5, 4, "5×5")
}

enum class RuleVariant(val label: String, val description: String) {
    CLASSIC("Classic", "Fill the line before the board fills up"),
    INFINITY("Infinity", "Max 3 marks each — oldest vanishes, zero draws!")
}

enum class TurnTimerOption(val seconds: Int, val label: String) {
    OFF(0, "Off"),
    FIVE(5, "5s"),
    TEN(10, "10s")
}

enum class BoardTheme(val label: String, val isDark: Boolean) {
    SLATE_CLASSIC("Classic Slate", true),
    IVORY_PAPER("Warm Ivory", false),
    MIDNIGHT_NEON("Midnight Neon", true),
    WALNUT_CLUB("Walnut Club", true)
}

data class MoveRecord(
    val index: Int,
    val mark: Mark,
    val removedIndex: Int? = null,
    val removedMark: Mark? = null
)

data class WinResult(
    val winner: Mark,
    val winningCells: List<Int>,
    val isDraw: Boolean
)

data class MatchHistoryEntry(
    val id: Long,
    val mode: GameMode,
    val difficulty: AiDifficulty?,
    val boardSize: BoardSize,
    val variant: RuleVariant,
    val winner: Mark,
    val moveCount: Int,
    val timestampMs: Long
)

data class PlayerStats(
    val totalGames: Int = 0,
    val xWins: Int = 0,
    val oWins: Int = 0,
    val draws: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val aiWins: Int = 0,
    val aiLosses: Int = 0,
    val recentMatches: List<MatchHistoryEntry> = emptyList()
)

data class AppSettings(
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val theme: BoardTheme = BoardTheme.SLATE_CLASSIC,
    val swapStarterEachRound: Boolean = true,
    val playerXName: String = "Player X",
    val playerOName: String = "Player O"
)

data class GameUiState(
    val mode: GameMode = GameMode.VS_AI,
    val difficulty: AiDifficulty = AiDifficulty.TACTICIAN,
    val boardSize: BoardSize = BoardSize.THREE,
    val ruleVariant: RuleVariant = RuleVariant.CLASSIC,
    val timerOption: TurnTimerOption = TurnTimerOption.OFF,
    val timerRemainingSec: Int = 0,
    val board: List<Mark> = List(9) { Mark.NONE },
    val xQueue: List<Int> = emptyList(),
    val oQueue: List<Int> = emptyList(),
    val moveHistory: List<MoveRecord> = emptyList(),
    val currentTurn: Mark = Mark.X,
    val startingMark: Mark = Mark.X,
    val humanMark: Mark = Mark.X,
    val winResult: WinResult? = null,
    val isAiThinking: Boolean = false,
    val hintCell: Int? = null,
    val lastMovedCell: Int? = null,
    val vanishedCell: Int? = null,
    val sessionXWins: Int = 0,
    val sessionOWins: Int = 0,
    val sessionDraws: Int = 0,
    val stats: PlayerStats = PlayerStats(),
    val settings: AppSettings = AppSettings()
) {
    val isGameOver: Boolean get() = winResult != null
    val nextToVanishIndex: Int?
        get() {
            if (ruleVariant != RuleVariant.INFINITY || isGameOver) return null
            val activeQueue = if (currentTurn == Mark.X) xQueue else oQueue
            return if (activeQueue.size >= 3) activeQueue.firstOrNull() else null
        }
    val canUndo: Boolean
        get() = !isAiThinking && !isGameOver && moveHistory.isNotEmpty()
}
