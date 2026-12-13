package com.apexhighway.game.boom.ui

import android.app.Application
import androidx.compose.runtime.mutableLongStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.audio.SoundEngine
import com.apexhighway.game.boom.data.GamePreferences
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.engine.HighwayEngine
import com.apexhighway.game.boom.engine.HighwayRenderer
import com.apexhighway.game.boom.model.ControlMode
import com.apexhighway.game.boom.model.Difficulty
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.HudSnapshot
import com.apexhighway.game.boom.model.PaintFinish
import com.apexhighway.game.boom.model.PlayerCarSpec
import com.apexhighway.game.boom.model.RaceSummary
import com.apexhighway.game.boom.model.ScreenRoute
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = GamePreferences(application)
    val assetCache = GameAssetCache()
    val soundEngine = SoundEngine(application)
    val engine = HighwayEngine(soundEngine)
    val renderer = HighwayRenderer(assetCache)

    private val _assetsReady = MutableStateFlow(false)
    val assetsReady: StateFlow<Boolean> = _assetsReady.asStateFlow()

    private val _progress = MutableStateFlow(prefs.load())
    val progress: StateFlow<PlayerProgress> = _progress.asStateFlow()

    private val _route = MutableStateFlow(ScreenRoute.HOME)
    val route: StateFlow<ScreenRoute> = _route.asStateFlow()

    private val _hud = MutableStateFlow(HudSnapshot())
    val hud: StateFlow<HudSnapshot> = _hud.asStateFlow()

    private val _lastSummary = MutableStateFlow<RaceSummary?>(null)
    val lastSummary: StateFlow<RaceSummary?> = _lastSummary.asStateFlow()

    // Read ONLY inside the Canvas draw block so parent Compose trees never recompose at 60 FPS.
    val frameTick = mutableLongStateOf(0L)

    private var hudAccumulatorSec = 0f

    init {
        val current = _progress.value
        soundEngine.setSettings(current.soundEnabled, current.musicEnabled, current.hapticsEnabled)
        syncEngineConfig(current)
        soundEngine.enterMenu()

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                assetCache.preloadAll(
                    getApplication(),
                    GameCatalog.allVehicleAssetPaths(),
                    GameCatalog.allGifAssetPaths()
                )
            }
            _assetsReady.value = true
        }
    }

    private fun syncEngineConfig(p: PlayerProgress) {
        val car = GameCatalog.playerCars.find { it.id == p.selectedCarId } ?: GameCatalog.playerCars.first()
        val paint = GameCatalog.paintFinishes.find { it.id == p.selectedPaintId } ?: GameCatalog.paintFinishes.first()
        engine.applyConfig(car, paint, p.difficulty)
    }

    fun onFrame(dtSec: Float) {
        if (!_assetsReady.value) return
        val currentProgress = _progress.value
        val summary = engine.step(dtSec, currentProgress) { award ->
            val updated = _progress.value.copy(
                unlockedAwardIds = _progress.value.unlockedAwardIds + award.id
            )
            _progress.value = updated
            prefs.save(updated)
        }

        if (summary != null) {
            finalizeRace(summary)
        } else if (engine.isPlaying && !engine.isPaused) {
            hudAccumulatorSec += dtSec
            if (hudAccumulatorSec >= 0.08f) {
                hudAccumulatorSec = 0f
                _hud.value = engine.snapshotHud()
            }
        }

        frameTick.longValue = frameTick.longValue + 1L
    }

    private fun finalizeRace(summary: RaceSummary) {
        val prev = _progress.value
        val newUnlocked = prev.unlockedAwardIds + summary.newlyUnlockedAwards.map { it.id }
        val updated = prev.copy(
            bestScore = max(prev.bestScore, summary.score),
            totalCoins = prev.totalCoins + summary.coinsEarned,
            totalXp = prev.totalXp + summary.xpEarned,
            totalRaces = prev.totalRaces + 1,
            totalDistanceM = prev.totalDistanceM + summary.distanceM,
            unlockedAwardIds = newUnlocked,
            everCollectedPowerUps = prev.everCollectedPowerUps + engine.getCollectedPowerUpsSnapshot()
        )
        _progress.value = updated
        prefs.save(updated)
        _hud.value = engine.snapshotHud()
        _lastSummary.value = summary
        _route.value = ScreenRoute.GAME_OVER
        soundEngine.enterMenu()
    }

    fun startRace() {
        soundEngine.playLightTap()
        syncEngineConfig(_progress.value)
        engine.startNewRace()
        _hud.value = engine.snapshotHud()
        _lastSummary.value = null
        _route.value = ScreenRoute.PLAYING
        soundEngine.startRace()
    }

    fun pauseRace() {
        if (_route.value == ScreenRoute.PLAYING) {
            engine.setPaused(true)
            _route.value = ScreenRoute.PAUSED
        }
    }

    fun resumeRace() {
        if (_route.value == ScreenRoute.PAUSED) {
            engine.setPaused(false)
            _route.value = ScreenRoute.PLAYING
        }
    }

    fun returnHome() {
        engine.stopToMenu()
        _route.value = ScreenRoute.HOME
        soundEngine.enterMenu()
    }

    fun navigateTo(dest: ScreenRoute) {
        soundEngine.playLightTap()
        _route.value = dest
    }

    fun setDifficulty(difficulty: Difficulty) {
        soundEngine.playLightTap()
        val updated = _progress.value.copy(difficulty = difficulty)
        updateProgress(updated)
    }

    fun setControlMode(mode: ControlMode) {
        soundEngine.playLightTap()
        val updated = _progress.value.copy(controlMode = mode)
        updateProgress(updated)
    }

    fun setSoundEnabled(enabled: Boolean) {
        val updated = _progress.value.copy(soundEnabled = enabled)
        updateProgress(updated)
    }

    fun setMusicEnabled(enabled: Boolean) {
        val updated = _progress.value.copy(musicEnabled = enabled)
        updateProgress(updated)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        val updated = _progress.value.copy(hapticsEnabled = enabled)
        updateProgress(updated)
    }

    fun selectOrBuyCar(car: PlayerCarSpec): Boolean {
        val p = _progress.value
        if (p.unlockedCarIds.contains(car.id)) {
            soundEngine.playLightTap()
            updateProgress(p.copy(selectedCarId = car.id))
            return true
        }
        if (p.totalCoins >= car.price) {
            soundEngine.playCollect(true)
            updateProgress(
                p.copy(
                    totalCoins = p.totalCoins - car.price,
                    unlockedCarIds = p.unlockedCarIds + car.id,
                    selectedCarId = car.id
                )
            )
            return true
        }
        return false
    }

    fun selectOrBuyPaint(paint: PaintFinish): Boolean {
        val p = _progress.value
        if (p.unlockedPaintIds.contains(paint.id)) {
            soundEngine.playLightTap()
            updateProgress(p.copy(selectedPaintId = paint.id))
            return true
        }
        if (p.totalCoins >= paint.price) {
            soundEngine.playCollect(true)
            updateProgress(
                p.copy(
                    totalCoins = p.totalCoins - paint.price,
                    unlockedPaintIds = p.unlockedPaintIds + paint.id,
                    selectedPaintId = paint.id
                )
            )
            return true
        }
        return false
    }

    fun resetProgress() {
        soundEngine.playLightTap()
        val fresh = prefs.resetProgress(_progress.value)
        _progress.value = fresh
        syncEngineConfig(fresh)
    }

    private fun updateProgress(updated: PlayerProgress) {
        _progress.value = updated
        prefs.save(updated)
        soundEngine.setSettings(updated.soundEnabled, updated.musicEnabled, updated.hapticsEnabled)
        syncEngineConfig(updated)
    }

    fun onAppPause() {
        if (_route.value == ScreenRoute.PLAYING) {
            pauseRace()
        }
        soundEngine.onAppPause()
    }

    fun onAppResume() {
        soundEngine.onAppResume()
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
