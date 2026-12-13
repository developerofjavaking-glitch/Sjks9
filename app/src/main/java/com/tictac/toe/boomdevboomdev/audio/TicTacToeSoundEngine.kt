package com.tictac.toe.boomdevboomdev.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

class TicTacToeSoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val loadedSamples = ConcurrentHashMap.newKeySet<Int>()
    private val worker = Executors.newSingleThreadExecutor { r ->
        Thread(r, "TicTacToeAudioWorker").apply { isDaemon = true }
    }

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
        .apply {
            setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) loadedSamples.add(sampleId)
            }
        }

    private val vibrator: Vibrator? = resolveVibrator(appContext)

    @Volatile private var released = false
    @Volatile private var sfxPlaceX = 0
    @Volatile private var sfxPlaceO = 0
    @Volatile private var sfxWin = 0
    @Volatile private var sfxLose = 0
    @Volatile private var sfxDraw = 0
    @Volatile private var sfxVanish = 0
    @Volatile private var sfxUndo = 0
    @Volatile private var sfxHint = 0
    @Volatile private var sfxTap = 0
    @Volatile private var sfxNewRound = 0

    @Volatile var soundEnabled: Boolean = true
    @Volatile var hapticsEnabled: Boolean = true

    init {
        worker.execute {
            if (released) return@execute
            sfxPlaceX = loadAsset("audio/sfx_place_x.wav")
            sfxPlaceO = loadAsset("audio/sfx_place_o.wav")
            sfxWin = loadAsset("audio/sfx_win.wav")
            sfxLose = loadAsset("audio/sfx_lose.wav")
            sfxDraw = loadAsset("audio/sfx_draw.wav")
            sfxVanish = loadAsset("audio/sfx_vanish.wav")
            sfxUndo = loadAsset("audio/sfx_undo.wav")
            sfxHint = loadAsset("audio/sfx_hint.wav")
            sfxTap = loadAsset("audio/sfx_tap.wav")
            sfxNewRound = loadAsset("audio/sfx_new_round.wav")
        }
    }

    private fun loadAsset(path: String): Int {
        return try {
            appContext.assets.openFd(path).use { afd ->
                soundPool.load(afd, 1)
            }
        } catch (_: Exception) {
            0
        }
    }

    private fun play(sampleId: Int, volume: Float = 0.85f, priority: Int = 1) {
        if (released || !soundEnabled || sampleId == 0 || !loadedSamples.contains(sampleId)) return
        try {
            soundPool.play(sampleId, volume, volume, priority, 0, 1.0f)
        } catch (_: Exception) {
        }
    }

    fun playPlaceX() {
        play(sfxPlaceX, 0.88f, 2)
        vibrate(14L)
    }

    fun playPlaceO() {
        play(sfxPlaceO, 0.88f, 2)
        vibrate(14L)
    }

    fun playVanish() {
        play(sfxVanish, 0.72f, 1)
    }

    fun playWin() {
        play(sfxWin, 0.94f, 3)
        vibrate(55L)
    }

    fun playLose() {
        play(sfxLose, 0.85f, 3)
        vibrate(35L)
    }

    fun playDraw() {
        play(sfxDraw, 0.82f, 2)
        vibrate(22L)
    }

    fun playUndo() {
        play(sfxUndo, 0.78f, 1)
        vibrate(10L)
    }

    fun playHint() {
        play(sfxHint, 0.80f, 1)
        vibrate(10L)
    }

    fun playTap() {
        play(sfxTap, 0.55f, 0)
        vibrate(8L)
    }

    fun playNewRound() {
        play(sfxNewRound, 0.76f, 1)
        vibrate(12L)
    }

    @Suppress("DEPRECATION")
    private fun vibrate(durationMs: Long) {
        if (!hapticsEnabled || vibrator == null || released) return
        worker.execute {
            try {
                if (!vibrator.hasVibrator()) return@execute
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    vibrator.vibrate(durationMs)
                }
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        released = true
        try {
            soundPool.release()
        } catch (_: Exception) {
        }
        worker.shutdownNow()
    }

    private companion object {
        @Suppress("DEPRECATION")
        fun resolveVibrator(ctx: Context): Vibrator? {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }
    }
}
