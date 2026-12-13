package com.apexhighway.game.boom.data

import android.content.Context
import android.content.SharedPreferences
import com.apexhighway.game.boom.model.Difficulty
import com.apexhighway.game.boom.model.GameCatalog

data class PlayerProgress(
    val bestScore: Int = 0,
    val totalCoins: Int = 0,
    val totalXp: Int = 0,
    val totalRuns: Int = 0,
    val totalPipesCleared: Int = 0,
    val selectedSkinId: String = "classic",
    val unlockedSkinIds: Set<String> = GameCatalog.birdSkins.filter { it.price == 0 }.map { it.id }.toSet(),
    val unlockedAwardIds: Set<String> = emptySet(),
    val difficulty: Difficulty = Difficulty.NORMAL,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val powerUpsEnabled: Boolean = true
) {
    val rankLevel: Int
        get() = 1 + (totalXp / 150)
}

class GamePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("flappy_bird_native_v1", Context.MODE_PRIVATE)

    fun load(): PlayerProgress {
        val freeSkins = GameCatalog.birdSkins.filter { it.price == 0 }.map { it.id }.toSet()
        val difficulty = runCatching {
            Difficulty.valueOf(prefs.getString(KEY_DIFFICULTY, Difficulty.NORMAL.name) ?: Difficulty.NORMAL.name)
        }.getOrDefault(Difficulty.NORMAL)

        return PlayerProgress(
            bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
            totalCoins = prefs.getInt(KEY_TOTAL_COINS, 0),
            totalXp = prefs.getInt(KEY_TOTAL_XP, 0),
            totalRuns = prefs.getInt(KEY_TOTAL_RUNS, 0),
            totalPipesCleared = prefs.getInt(KEY_TOTAL_PIPES, 0),
            selectedSkinId = prefs.getString(KEY_SELECTED_SKIN, "classic") ?: "classic",
            unlockedSkinIds = (prefs.getStringSet(KEY_UNLOCKED_SKINS, freeSkins) ?: freeSkins) + freeSkins,
            unlockedAwardIds = prefs.getStringSet(KEY_UNLOCKED_AWARDS, emptySet())?.toSet() ?: emptySet(),
            difficulty = difficulty,
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            musicEnabled = prefs.getBoolean(KEY_MUSIC, true),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            powerUpsEnabled = prefs.getBoolean(KEY_POWERUPS, true)
        )
    }

    fun save(progress: PlayerProgress) {
        prefs.edit()
            .putInt(KEY_BEST_SCORE, progress.bestScore)
            .putInt(KEY_TOTAL_COINS, progress.totalCoins)
            .putInt(KEY_TOTAL_XP, progress.totalXp)
            .putInt(KEY_TOTAL_RUNS, progress.totalRuns)
            .putInt(KEY_TOTAL_PIPES, progress.totalPipesCleared)
            .putString(KEY_SELECTED_SKIN, progress.selectedSkinId)
            .putStringSet(KEY_UNLOCKED_SKINS, progress.unlockedSkinIds)
            .putStringSet(KEY_UNLOCKED_AWARDS, progress.unlockedAwardIds)
            .putString(KEY_DIFFICULTY, progress.difficulty.name)
            .putBoolean(KEY_SOUND, progress.soundEnabled)
            .putBoolean(KEY_MUSIC, progress.musicEnabled)
            .putBoolean(KEY_HAPTICS, progress.hapticsEnabled)
            .putBoolean(KEY_POWERUPS, progress.powerUpsEnabled)
            .apply()
    }

    fun resetProgress(keepSettingsFrom: PlayerProgress): PlayerProgress {
        val fresh = PlayerProgress(
            difficulty = keepSettingsFrom.difficulty,
            soundEnabled = keepSettingsFrom.soundEnabled,
            musicEnabled = keepSettingsFrom.musicEnabled,
            hapticsEnabled = keepSettingsFrom.hapticsEnabled,
            powerUpsEnabled = keepSettingsFrom.powerUpsEnabled
        )
        save(fresh)
        return fresh
    }

    private companion object {
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_TOTAL_COINS = "total_coins"
        const val KEY_TOTAL_XP = "total_xp"
        const val KEY_TOTAL_RUNS = "total_runs"
        const val KEY_TOTAL_PIPES = "total_pipes"
        const val KEY_SELECTED_SKIN = "selected_skin"
        const val KEY_UNLOCKED_SKINS = "unlocked_skins"
        const val KEY_UNLOCKED_AWARDS = "unlocked_awards"
        const val KEY_DIFFICULTY = "difficulty"
        const val KEY_SOUND = "sound_enabled"
        const val KEY_MUSIC = "music_enabled"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_POWERUPS = "powerups_enabled"
    }
}
