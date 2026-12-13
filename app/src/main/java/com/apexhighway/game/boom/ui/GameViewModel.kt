package com.apexhighway.game.boom.ui

import android.app.Application
import androidx.compose.runtime.mutableLongStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.audio.SoundEngine
import com.apexhighway.game.boom.data.GamePreferences
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.engine.FlappyEngine
import com.apexhighway.game.boom.engine.FlappyRenderer
import com.apexhighway.game.boom.model.BirdSkinSpec
import com.apexhighway.game.boom.model.Difficulty
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.HudSnapshot
import com.apexhighway.game.boom.model.RunSummary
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
    val engine = FlappyEngine(soundEngine)
    val renderer = FlappyRenderer(assetCache)

    private val _assetsReady = MutableStateFlow(false)
    val assetsReady: StateFlow<Boolean> = _assetsReady.asStateFlow()

    private val _progress = MutableStateFlow(prefs.load())
    val progress: StateFlow<PlayerProgress> = _progress.asStateFlow()

    private val _route = MutableStateFlow(ScreenRoute.HOME)
    val route: StateFlow<ScreenRoute> = _route.asStateFlow()

    private val _hud = MutableStateFlow(HudSnapshot())
    val hud: StateFlow<HudSnapshot> = _hud.asStateFlow()

    private val _lastSummary = MutableStateFlow<RunSummary?>(null)
    val lastSummary: StateFlow<RunSummary?> = _lastSummary.asStateFlow()

    // Observed strictly inside Canvas DrawScope to avoid Compose tree recompositions at 60 FPS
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
                    GameCatalog.allSpriteAssetPaths(),
                    GameCatalog.allGifAssetPaths()
                )
            }
            _assetsReady.value = true
        }
    }

    private fun syncEngineConfig(p: PlayerProgress) {
        val skin = GameCatalog.birdSkins.find { it.id == p.selectedSkinId } ?: GameCatalog.birdSkins.first()
        engine.applyConfig(skin, p.difficulty, p.powerUpsEnabled)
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
            finalizeRun(summary)
        } else if (engine.isPlaying && !engine.isPaused) {
            hudAccumulatorSec += dtSec
            if (hudAccumulatorSec >= 0.08f) {
                hudAccumulatorSec = 0f
                val nextHud = engine.snapshotHud()
                if (nextHud != _hud.value) {
                    _hud.value = nextHud
                }
            }
        }

        frameTick.longValue = frameTick.longValue + 1L
    }

    fun onFlap() {
        engine.flap()
        if (engine.isPlaying && !engine.isPaused) {
            _hud.value = engine.snapshotHud()
        }
    }

    private fun finalizeRun(summary: RunSummary) {
        val prev = _progress.value
        val newUnlocked = prev.unlockedAwardIds + summary.newlyUnlockedAwards.map { it.id }
        val updated = prev.copy(
            bestScore = max(prev.bestScore, summary.score),
            totalCoins = prev.totalCoins + summary.coinsEarned,
            totalXp = prev.totalXp + summary.xpEarned,
            totalRuns = prev.totalRuns + 1,
            totalPipesCleared = prev.totalPipesCleared + summary.score,
            unlockedAwardIds = newUnlocked
        )
        _progress.value = updated
        prefs.save(updated)
        _hud.value = engine.snapshotHud()
        _lastSummary.value = summary
        _route.value = ScreenRoute.GAME_OVER
        soundEngine.enterMenu()
    }

    fun startRun() {
        soundEngine.playLightTap()
        syncEngineConfig(_progress.value)
        engine.startNewRun()
        _hud.value = engine.snapshotHud()
        _lastSummary.value = null
        _route.value = ScreenRoute.PLAYING
        soundEngine.startGame()
    }

    fun pauseGame() {
        if (_route.value == ScreenRoute.PLAYING) {
            engine.setPaused(true)
            _route.value = ScreenRoute.PAUSED
        }
    }

    fun resumeGame() {
        if (_route.value == ScreenRoute.PAUSED) {
            engine.setPaused(false)
            _route.value = ScreenRoute.PLAYING
        }
    }

    fun returnHome() {
        soundEngine.playLightTap()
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
        updateProgress(_progress.value.copy(difficulty = difficulty))
    }

    fun setSoundEnabled(enabled: Boolean) {
        updateProgress(_progress.value.copy(soundEnabled = enabled))
    }

    fun setMusicEnabled(enabled: Boolean) {
        updateProgress(_progress.value.copy(musicEnabled = enabled))
    }

    fun setHapticsEnabled(enabled: Boolean) {
        updateProgress(_progress.value.copy(hapticsEnabled = enabled))
    }

    fun setPowerUpsEnabled(enabled: Boolean) {
        updateProgress(_progress.value.copy(powerUpsEnabled = enabled))
    }

    fun selectOrBuySkin(skin: BirdSkinSpec): Boolean {
        val p = _progress.value
        if (p.unlockedSkinIds.contains(skin.id)) {
            soundEngine.playLightTap()
            updateProgress(p.copy(selectedSkinId = skin.id))
            return true
        }
        if (p.totalCoins >= skin.price) {
            soundEngine.playUnlock()
            updateProgress(
                p.copy(
                    totalCoins = p.totalCoins - skin.price,
                    unlockedSkinIds = p.unlockedSkinIds + skin.id,
                    selectedSkinId = skin.id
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
            pauseGame()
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
