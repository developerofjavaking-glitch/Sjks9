package com.tictac.toe.boomdevboomdev.data

import android.content.Context
import android.content.SharedPreferences
import com.tictac.toe.boomdevboomdev.model.AiDifficulty
import com.tictac.toe.boomdevboomdev.model.AppSettings
import com.tictac.toe.boomdevboomdev.model.BoardSize
import com.tictac.toe.boomdevboomdev.model.BoardTheme
import com.tictac.toe.boomdevboomdev.model.GameMode
import com.tictac.toe.boomdevboomdev.model.Mark
import com.tictac.toe.boomdevboomdev.model.MatchHistoryEntry
import com.tictac.toe.boomdevboomdev.model.PlayerStats
import com.tictac.toe.boomdevboomdev.model.RuleVariant
import org.json.JSONArray
import org.json.JSONObject

class TicTacToePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("tic_tac_toe_v1", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val theme = runCatching {
            BoardTheme.valueOf(prefs.getString(KEY_THEME, BoardTheme.SLATE_CLASSIC.name) ?: BoardTheme.SLATE_CLASSIC.name)
        }.getOrDefault(BoardTheme.SLATE_CLASSIC)

        return AppSettings(
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            theme = theme,
            swapStarterEachRound = prefs.getBoolean(KEY_SWAP_STARTER, true),
            playerXName = prefs.getString(KEY_PLAYER_X_NAME, "Player X").orEmpty().ifBlank { "Player X" },
            playerOName = prefs.getString(KEY_PLAYER_O_NAME, "Player O").orEmpty().ifBlank { "Player O" }
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putBoolean(KEY_SOUND, settings.soundEnabled)
            .putBoolean(KEY_HAPTICS, settings.hapticsEnabled)
            .putString(KEY_THEME, settings.theme.name)
            .putBoolean(KEY_SWAP_STARTER, settings.swapStarterEachRound)
            .putString(KEY_PLAYER_X_NAME, settings.playerXName)
            .putString(KEY_PLAYER_O_NAME, settings.playerOName)
            .apply()
    }

    fun loadStats(): PlayerStats {
        return PlayerStats(
            totalGames = prefs.getInt(KEY_TOTAL_GAMES, 0),
            xWins = prefs.getInt(KEY_X_WINS, 0),
            oWins = prefs.getInt(KEY_O_WINS, 0),
            draws = prefs.getInt(KEY_DRAWS, 0),
            currentWinStreak = prefs.getInt(KEY_CURRENT_STREAK, 0),
            bestWinStreak = prefs.getInt(KEY_BEST_STREAK, 0),
            aiWins = prefs.getInt(KEY_AI_WINS, 0),
            aiLosses = prefs.getInt(KEY_AI_LOSSES, 0),
            recentMatches = decodeHistory(prefs.getString(KEY_HISTORY, null))
        )
    }

    fun saveStats(stats: PlayerStats) {
        prefs.edit()
            .putInt(KEY_TOTAL_GAMES, stats.totalGames)
            .putInt(KEY_X_WINS, stats.xWins)
            .putInt(KEY_O_WINS, stats.oWins)
            .putInt(KEY_DRAWS, stats.draws)
            .putInt(KEY_CURRENT_STREAK, stats.currentWinStreak)
            .putInt(KEY_BEST_STREAK, stats.bestWinStreak)
            .putInt(KEY_AI_WINS, stats.aiWins)
            .putInt(KEY_AI_LOSSES, stats.aiLosses)
            .putString(KEY_HISTORY, encodeHistory(stats.recentMatches))
            .apply()
    }

    fun resetStats(): PlayerStats {
        val empty = PlayerStats()
        saveStats(empty)
        return empty
    }

    private fun encodeHistory(list: List<MatchHistoryEntry>): String {
        val arr = JSONArray()
        list.take(MAX_HISTORY).forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("mode", entry.mode.name)
                    put("diff", entry.difficulty?.name ?: "")
                    put("size", entry.boardSize.name)
                    put("var", entry.variant.name)
                    put("win", entry.winner.name)
                    put("moves", entry.moveCount)
                    put("ts", entry.timestampMs)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeHistory(raw: String?): List<MatchHistoryEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val diffStr = obj.optString("diff", "")
                    add(
                        MatchHistoryEntry(
                            id = obj.getLong("id"),
                            mode = GameMode.valueOf(obj.getString("mode")),
                            difficulty = if (diffStr.isBlank()) null else AiDifficulty.valueOf(diffStr),
                            boardSize = BoardSize.valueOf(obj.getString("size")),
                            variant = RuleVariant.valueOf(obj.getString("var")),
                            winner = Mark.valueOf(obj.getString("win")),
                            moveCount = obj.getInt("moves"),
                            timestampMs = obj.getLong("ts")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private companion object {
        const val MAX_HISTORY = 15
        const val KEY_SOUND = "sound_enabled"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_THEME = "board_theme"
        const val KEY_SWAP_STARTER = "swap_starter"
        const val KEY_PLAYER_X_NAME = "player_x_name"
        const val KEY_PLAYER_O_NAME = "player_o_name"

        const val KEY_TOTAL_GAMES = "total_games"
        const val KEY_X_WINS = "x_wins"
        const val KEY_O_WINS = "o_wins"
        const val KEY_DRAWS = "draws"
        const val KEY_CURRENT_STREAK = "current_streak"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_AI_WINS = "ai_wins"
        const val KEY_AI_LOSSES = "ai_losses"
        const val KEY_HISTORY = "match_history_json"
    }
}
