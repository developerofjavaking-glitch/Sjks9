package com.apexhighway.game.boom.audio;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.media.SoundPool;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

import java.io.IOException;

/**
 * Low-latency native audio and haptic engine using SoundPool for SFX and MediaPlayer
 * for looping menu/engine audio directly from app assets.
 */
public final class SoundEngine {

    private final Context appContext;
    private final SoundPool soundPool;
    private final int collectSoundId;
    private final int hitSoundId;
    private final Vibrator vibrator;

    private MediaPlayer menuPlayer;
    private MediaPlayer enginePlayer;

    private boolean soundEnabled = true;
    private boolean musicEnabled = true;
    private boolean hapticsEnabled = true;
    private boolean isRacing = false;
    private boolean isPaused = false;
    private float lastEngineRate = 1.0f;

    public SoundEngine(Context context) {
        this.appContext = context.getApplicationContext();

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        this.soundPool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(attrs)
                .build();

        this.collectSoundId = loadSfx("collect.wav");
        this.hitSoundId = loadSfx("carhit.mp3");
        this.vibrator = resolveVibrator(appContext);
    }

    private static Vibrator resolveVibrator(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vm = (VibratorManager) ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return vm != null ? vm.getDefaultVibrator() : null;
        }
        return (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
    }

    private int loadSfx(String assetName) {
        try (AssetFileDescriptor afd = appContext.getAssets().openFd(assetName)) {
            return soundPool.load(afd, 1);
        } catch (IOException e) {
            return 0;
        }
    }

    private MediaPlayer createLoopingPlayer(String assetName, float volume) {
        MediaPlayer mp = new MediaPlayer();
        try (AssetFileDescriptor afd = appContext.getAssets().openFd(assetName)) {
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            mp.setLooping(true);
            mp.setVolume(volume, volume);
            mp.prepare();
            return mp;
        } catch (Exception e) {
            mp.release();
            return null;
        }
    }

    public synchronized void setSettings(boolean sound, boolean music, boolean haptics) {
        this.soundEnabled = sound;
        this.musicEnabled = music;
        this.hapticsEnabled = haptics;
        syncLoopingAudio();
    }

    public synchronized void enterMenu() {
        isRacing = false;
        isPaused = false;
        stopEnginePlayer();
        syncLoopingAudio();
    }

    public synchronized void startRace() {
        isRacing = true;
        isPaused = false;
        stopMenuPlayer();
        syncLoopingAudio();
    }

    public synchronized void setRacePaused(boolean paused) {
        this.isPaused = paused;
        syncLoopingAudio();
    }

    public synchronized void updateEngineSpeed(float normalizedSpeed, boolean nitroActive) {
        if (enginePlayer == null || !enginePlayer.isPlaying()) return;
        float targetRate = Math.max(0.82f, Math.min(1.65f, 0.85f + normalizedSpeed * 0.45f + (nitroActive ? 0.28f : 0f)));
        if (Math.abs(targetRate - lastEngineRate) < 0.04f) return;
        lastEngineRate = targetRate;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                PlaybackParams params = enginePlayer.getPlaybackParams();
                params.setSpeed(targetRate);
                enginePlayer.setPlaybackParams(params);
            } catch (Exception ignored) {
                // Some devices reject rapid PlaybackParams updates
            }
        }
    }

    public void playCollect(boolean isPowerUp) {
        if (!soundEnabled || collectSoundId == 0) return;
        float rate = isPowerUp ? 1.24f : 1.0f;
        soundPool.play(collectSoundId, 0.72f, 0.72f, 1, 0, rate);
    }

    public void playCrash(boolean shieldSaved) {
        if (soundEnabled && hitSoundId != 0) {
            soundPool.play(hitSoundId, shieldSaved ? 0.68f : 0.95f, shieldSaved ? 0.68f : 0.95f, 2, 0, shieldSaved ? 1.18f : 1.0f);
        }
        if (hapticsEnabled) {
            vibrate(shieldSaved ? 75L : 180L);
        }
    }

    public void playLightTap() {
        if (hapticsEnabled) {
            vibrate(25L);
        }
    }

    @SuppressWarnings("deprecation")
    private void vibrate(long durationMs) {
        if (vibrator == null || !vibrator.hasVibrator()) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(durationMs);
            }
        } catch (SecurityException ignored) {
        }
    }

    public synchronized void onAppPause() {
        if (menuPlayer != null && menuPlayer.isPlaying()) {
            menuPlayer.pause();
        }
        if (enginePlayer != null && enginePlayer.isPlaying()) {
            enginePlayer.pause();
        }
    }

    public synchronized void onAppResume() {
        syncLoopingAudio();
    }

    private void syncLoopingAudio() {
        if (isRacing) {
            stopMenuPlayer();
            if (soundEnabled && !isPaused) {
                if (enginePlayer == null) {
                    enginePlayer = createLoopingPlayer("carsound.mp3", 0.36f);
                }
                if (enginePlayer != null && !enginePlayer.isPlaying()) {
                    enginePlayer.start();
                }
            } else if (enginePlayer != null && enginePlayer.isPlaying()) {
                enginePlayer.pause();
            }
        } else {
            stopEnginePlayer();
            if (musicEnabled) {
                if (menuPlayer == null) {
                    menuPlayer = createLoopingPlayer("opening.wav", 0.34f);
                }
                if (menuPlayer != null && !menuPlayer.isPlaying()) {
                    menuPlayer.start();
                }
            } else if (menuPlayer != null && menuPlayer.isPlaying()) {
                menuPlayer.pause();
            }
        }
    }

    private void stopMenuPlayer() {
        if (menuPlayer != null) {
            try {
                if (menuPlayer.isPlaying()) menuPlayer.stop();
            } catch (Exception ignored) {
            }
            menuPlayer.release();
            menuPlayer = null;
        }
    }

    private void stopEnginePlayer() {
        if (enginePlayer != null) {
            try {
                if (enginePlayer.isPlaying()) enginePlayer.stop();
            } catch (Exception ignored) {
            }
            enginePlayer.release();
            enginePlayer = null;
            lastEngineRate = 1.0f;
        }
    }

    public synchronized void release() {
        stopMenuPlayer();
        stopEnginePlayer();
        soundPool.release();
    }
}
