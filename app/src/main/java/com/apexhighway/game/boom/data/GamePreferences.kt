package com.apexhighway.game.boom.data

import android.content.Context
import android.content.SharedPreferences
import com.apexhighway.game.boom.model.ControlMode
import com.apexhighway.game.boom.model.Difficulty
import com.apexhighway.game.boom.model.GameCatalog

data class PlayerProgress(
    val bestScore: Int = 0,
    val totalCoins: Int = 0,
    val totalXp: Int = 0,
    val totalRaces: Int = 0,
    val totalDistanceM: Int = 0,
    val selectedCarId: String = "player",
    val unlockedCarIds: Set<String> = setOf("player"),
    val selectedPaintId: String = "sunburst",
    val unlockedPaintIds: Set<String> = GameCatalog.paintFinishes.filter { it.price == 0 }.map { it.id }.toSet(),
    val unlockedAwardIds: Set<String> = emptySet(),
    val everCollectedPowerUps: Set<String> = emptySet(),
    val difficulty: Difficulty = Difficulty.NORMAL,
    val controlMode: ControlMode = ControlMode.HOLD_SIDES,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
) {
    val rankLevel: Int
        get() = 1 + (totalXp / 250)
}

class GamePreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("apex_highway_native_v1", Context.MODE_PRIVATE)

    fun load(): PlayerProgress {
        val freePaints = GameCatalog.paintFinishes.filter { it.price == 0 }.map { it.id }.toSet()
        val difficulty = runCatching {
            Difficulty.valueOf(prefs.getString(KEY_DIFFICULTY, Difficulty.NORMAL.name) ?: Difficulty.NORMAL.name)
        }.getOrDefault(Difficulty.NORMAL)
        val controlMode = runCatching {
            ControlMode.valueOf(prefs.getString(KEY_CONTROL_MODE, ControlMode.HOLD_SIDES.name) ?: ControlMode.HOLD_SIDES.name)
        }.getOrDefault(ControlMode.HOLD_SIDES)

        return PlayerProgress(
            bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
            totalCoins = prefs.getInt(KEY_TOTAL_COINS, 0),
            totalXp = prefs.getInt(KEY_TOTAL_XP, 0),
            totalRaces = prefs.getInt(KEY_TOTAL_RACES, 0),
            totalDistanceM = prefs.getInt(KEY_TOTAL_DISTANCE, 0),
            selectedCarId = prefs.getString(KEY_SELECTED_CAR, "player") ?: "player",
            unlockedCarIds = prefs.getStringSet(KEY_UNLOCKED_CARS, setOf("player"))?.toSet() ?: setOf("player"),
            selectedPaintId = prefs.getString(KEY_SELECTED_PAINT, "sunburst") ?: "sunburst",
            unlockedPaintIds = (prefs.getStringSet(KEY_UNLOCKED_PAINTS, freePaints) ?: freePaints) + freePaints,
            unlockedAwardIds = prefs.getStringSet(KEY_UNLOCKED_AWARDS, emptySet())?.toSet() ?: emptySet(),
            everCollectedPowerUps = prefs.getStringSet(KEY_COLLECTED_PU, emptySet())?.toSet() ?: emptySet(),
            difficulty = difficulty,
            controlMode = controlMode,
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            musicEnabled = prefs.getBoolean(KEY_MUSIC, true),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true)
        )
    }

    fun save(progress: PlayerProgress) {
        prefs.edit()
            .putInt(KEY_BEST_SCORE, progress.bestScore)
            .putInt(KEY_TOTAL_COINS, progress.totalCoins)
            .putInt(KEY_TOTAL_XP, progress.totalXp)
            .putInt(KEY_TOTAL_RACES, progress.totalRaces)
            .putInt(KEY_TOTAL_DISTANCE, progress.totalDistanceM)
            .putString(KEY_SELECTED_CAR, progress.selectedCarId)
            .putStringSet(KEY_UNLOCKED_CARS, progress.unlockedCarIds)
            .putString(KEY_SELECTED_PAINT, progress.selectedPaintId)
            .putStringSet(KEY_UNLOCKED_PAINTS, progress.unlockedPaintIds)
            .putStringSet(KEY_UNLOCKED_AWARDS, progress.unlockedAwardIds)
            .putStringSet(KEY_COLLECTED_PU, progress.everCollectedPowerUps)
            .putString(KEY_DIFFICULTY, progress.difficulty.name)
            .putString(KEY_CONTROL_MODE, progress.controlMode.name)
            .putBoolean(KEY_SOUND, progress.soundEnabled)
            .putBoolean(KEY_MUSIC, progress.musicEnabled)
            .putBoolean(KEY_HAPTICS, progress.hapticsEnabled)
            .apply()
    }

    fun resetProgress(keepSettingsFrom: PlayerProgress): PlayerProgress {
        val fresh = PlayerProgress(
            difficulty = keepSettingsFrom.difficulty,
            controlMode = keepSettingsFrom.controlMode,
            soundEnabled = keepSettingsFrom.soundEnabled,
            musicEnabled = keepSettingsFrom.musicEnabled,
            hapticsEnabled = keepSettingsFrom.hapticsEnabled
        )
        save(fresh)
        return fresh
    }

    private companion object {
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_TOTAL_COINS = "total_coins"
        const val KEY_TOTAL_XP = "total_xp"
        const val KEY_TOTAL_RACES = "total_races"
        const val KEY_TOTAL_DISTANCE = "total_distance"
        const val KEY_SELECTED_CAR = "selected_car"
        const val KEY_UNLOCKED_CARS = "unlocked_cars"
        const val KEY_SELECTED_PAINT = "selected_paint"
        const val KEY_UNLOCKED_PAINTS = "unlocked_paints"
        const val KEY_UNLOCKED_AWARDS = "unlocked_awards"
        const val KEY_COLLECTED_PU = "collected_pu"
        const val KEY_DIFFICULTY = "difficulty"
        const val KEY_CONTROL_MODE = "control_mode"
        const val KEY_SOUND = "sound_enabled"
        const val KEY_MUSIC = "music_enabled"
        const val KEY_HAPTICS = "haptics_enabled"
    }
}
