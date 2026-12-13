package com.apexhighway.game.boom.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.mutableLongStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.audio.SoundEngine
import com.apexhighway.game.boom.data.GamePreferences
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.engine.FlappyEngine
import com.apexhighway.game.boom.engine.FlappyRenderer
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

    val frameTick = mutableLongStateOf(0L)
    private var hudAccumulatorSec = 0f

    init {
        val current = _progress.value
        soundEngine.setSettings(current.soundEnabled, current.musicEnabled, current.hapticsEnabled)
        engine.applyDifficulty(current.difficulty)
        soundEngine.enterMenu()

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                assetCache.preloadAll(getApplication(), GameCatalog.allSpriteAssetPaths())
            }
            _assetsReady.value = true
        }
    }

    fun getSpriteBitmap(assetPath: String): Bitmap? = assetCache.getBitmap(assetPath)

    fun onFrame(dtSec: Float) {
        if (!_assetsReady.value) return
        val summary = engine.step(dtSec, _progress.value)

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
            val nextHud = engine.snapshotHud()
            if (nextHud != _hud.value) {
                _hud.value = nextHud
            }
        }
    }

    private fun finalizeRun(summary: RunSummary) {
        val prev = _progress.value
        val updated = prev.copy(
            bestScore = max(prev.bestScore, summary.score),
            totalRuns = prev.totalRuns + 1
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
        engine.applyDifficulty(_progress.value.difficulty)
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

    fun resetBestScore() {
        soundEngine.playLightTap()
        val fresh = prefs.resetBestScore(_progress.value)
        _progress.value = fresh
    }

    private fun updateProgress(updated: PlayerProgress) {
        _progress.value = updated
        prefs.save(updated)
        soundEngine.setSettings(updated.soundEnabled, updated.musicEnabled, updated.hapticsEnabled)
        engine.applyDifficulty(updated.difficulty)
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
