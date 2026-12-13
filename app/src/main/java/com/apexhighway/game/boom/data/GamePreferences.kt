package com.apexhighway.game.boom.data

import android.content.Context
import android.content.SharedPreferences
import com.apexhighway.game.boom.model.Difficulty

data class PlayerProgress(
    val bestScore: Int = 0,
    val totalRuns: Int = 0,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

class GamePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("flappy_bird_native_v1", Context.MODE_PRIVATE)

    fun load(): PlayerProgress {
        val difficulty = runCatching {
            Difficulty.valueOf(prefs.getString(KEY_DIFFICULTY, Difficulty.NORMAL.name) ?: Difficulty.NORMAL.name)
        }.getOrDefault(Difficulty.NORMAL)

        return PlayerProgress(
            bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
            totalRuns = prefs.getInt(KEY_TOTAL_RUNS, 0),
            difficulty = difficulty,
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            musicEnabled = prefs.getBoolean(KEY_MUSIC, true),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true)
        )
    }

    fun save(progress: PlayerProgress) {
        prefs.edit()
            .putInt(KEY_BEST_SCORE, progress.bestScore)
            .putInt(KEY_TOTAL_RUNS, progress.totalRuns)
            .putString(KEY_DIFFICULTY, progress.difficulty.name)
            .putBoolean(KEY_SOUND, progress.soundEnabled)
            .putBoolean(KEY_MUSIC, progress.musicEnabled)
            .putBoolean(KEY_HAPTICS, progress.hapticsEnabled)
            .apply()
    }

    fun resetBestScore(current: PlayerProgress): PlayerProgress {
        val fresh = current.copy(bestScore = 0, totalRuns = 0)
        save(fresh)
        return fresh
    }

    private companion object {
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_TOTAL_RUNS = "total_runs"
        const val KEY_DIFFICULTY = "difficulty"
        const val KEY_SOUND = "sound_enabled"
        const val KEY_MUSIC = "music_enabled"
        const val KEY_HAPTICS = "haptics_enabled"
    }
}
