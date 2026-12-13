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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Low-latency native audio & haptic engine combining bundled asset audio (opening.wav,
 * carsound.mp3, collect.wav, carhit.mp3) with synthesized PCM WAV SFX for power-ups,
 * near-miss doppler swooshes, unlocks, and crisp UI clicks.
 */
public final class SoundEngine {

    private static final int SAMPLE_RATE = 22050;

    private final Context appContext;
    private final SoundPool soundPool;
    private final int collectSoundId;
    private final int hitSoundId;
    private final int nitroSoundId;
    private final int powerUpSoundId;
    private final int nearMissSoundId;
    private final int clickSoundId;
    private final int unlockSoundId;
    private final Vibrator vibrator;
    private final Set<Integer> loadedSamples = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private MediaPlayer menuPlayer;
    private MediaPlayer enginePlayer;

    private boolean soundEnabled = true;
    private boolean musicEnabled = true;
    private boolean hapticsEnabled = true;
    private boolean isRacing = false;
    private boolean isPaused = false;
    private boolean isForeground = true;
    private float lastEngineRate = 1.0f;

    public SoundEngine(Context context) {
        this.appContext = context.getApplicationContext();

        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        this.soundPool = new SoundPool.Builder()
                .setMaxStreams(8)
                .setAudioAttributes(attrs)
                .build();

        this.soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            if (status == 0) {
                loadedSamples.add(sampleId);
            }
        });

        this.collectSoundId = loadSfxAsset("collect.wav");
        this.hitSoundId = loadSfxAsset("carhit.mp3");
        this.nitroSoundId = loadSynthSfx("sfx_nitro.wav", buildNitroWav());
        this.powerUpSoundId = loadSynthSfx("sfx_powerup.wav", buildPowerUpWav());
        this.nearMissSoundId = loadSynthSfx("sfx_nearmiss.wav", buildNearMissWav());
        this.clickSoundId = loadSynthSfx("sfx_click.wav", buildClickWav());
        this.unlockSoundId = loadSynthSfx("sfx_unlock.wav", buildUnlockWav());
        this.vibrator = resolveVibrator(appContext);
    }

    private static Vibrator resolveVibrator(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vm = (VibratorManager) ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return vm != null ? vm.getDefaultVibrator() : null;
        }
        return (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
    }

    private int loadSfxAsset(String assetName) {
        try (AssetFileDescriptor afd = appContext.getAssets().openFd(assetName)) {
            return soundPool.load(afd, 1);
        } catch (IOException e) {
            return 0;
        }
    }

    private int loadSynthSfx(String cacheFileName, short[] pcmSamples) {
        File out = new File(appContext.getCacheDir(), cacheFileName);
        try (FileOutputStream fos = new FileOutputStream(out)) {
            writeWavFile(fos, pcmSamples);
            return soundPool.load(out.getAbsolutePath(), 1);
        } catch (Exception e) {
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
            mp.prepare();
            mp.setLooping(true);
            mp.setVolume(volume, volume);
            mp.setOnErrorListener((player, what, extra) -> {
                resetBrokenPlayer(player);
                return true;
            });
            mp.setOnCompletionListener(player -> {
                try {
                    player.seekTo(0);
                    player.start();
                } catch (Exception ignored) {
                }
            });
            return mp;
        } catch (Exception e) {
            try {
                mp.release();
            } catch (Exception ignored) {
            }
            return null;
        }
    }

    private synchronized void resetBrokenPlayer(MediaPlayer player) {
        if (player == menuPlayer) {
            menuPlayer = null;
        } else if (player == enginePlayer) {
            enginePlayer = null;
            lastEngineRate = 1.0f;
        }
        try {
            player.release();
        } catch (Exception ignored) {
        }
    }

    private static boolean safeIsPlaying(MediaPlayer mp) {
        if (mp == null) return false;
        try {
            return mp.isPlaying();
        } catch (IllegalStateException e) {
            return false;
        }
    }

    private static void safeStart(MediaPlayer mp) {
        if (mp == null) return;
        try {
            if (!mp.isPlaying()) {
                mp.start();
            }
        } catch (IllegalStateException ignored) {
        }
    }

    private static void safePause(MediaPlayer mp) {
        if (mp == null) return;
        try {
            if (mp.isPlaying()) {
                mp.pause();
            }
        } catch (IllegalStateException ignored) {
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

    public synchronized void updateEngineSpeed(float speedRatio, boolean nitroActive) {
        if (!isForeground || !safeIsPlaying(enginePlayer)) return;
        float clamped = Math.max(0f, Math.min(1.4f, speedRatio));
        float targetRate = Math.max(0.84f, Math.min(1.56f, 0.85f + clamped * 0.44f + (nitroActive ? 0.22f : 0f)));
        if (Math.abs(targetRate - lastEngineRate) < 0.04f) return;
        lastEngineRate = targetRate;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                PlaybackParams params = enginePlayer.getPlaybackParams();
                params.setSpeed(targetRate);
                params.setAudioFallbackMode(PlaybackParams.AUDIO_FALLBACK_MODE_DEFAULT);
                enginePlayer.setPlaybackParams(params);
            } catch (Throwable ignored) {
            }
        }
    }

    private void playPool(int soundId, float vol, float rate, int priority) {
        if (!soundEnabled || soundId == 0 || !loadedSamples.contains(soundId)) return;
        try {
            soundPool.play(soundId, vol, vol, priority, 0, rate);
        } catch (Exception ignored) {
        }
    }

    public void playCollect(boolean isPowerUp) {
        if (isPowerUp) {
            playPool(powerUpSoundId, 0.78f, 1.0f, 1);
        } else {
            playPool(collectSoundId, 0.72f, 1.04f, 1);
        }
    }

    public void playPowerUp(boolean isNitro) {
        if (isNitro) {
            playPool(nitroSoundId, 0.85f, 1.0f, 2);
            if (hapticsEnabled) vibrate(55L);
        } else {
            playPool(powerUpSoundId, 0.78f, 1.0f, 1);
            if (hapticsEnabled) vibrate(30L);
        }
    }

    public void playNearMiss(int combo) {
        float pitch = Math.min(1.38f, 0.96f + Math.max(0, combo - 1) * 0.07f);
        playPool(nearMissSoundId, 0.65f, pitch, 1);
        if (hapticsEnabled) vibrate(18L);
    }

    public void playCrash(boolean shieldSaved) {
        playPool(hitSoundId, shieldSaved ? 0.72f : 0.96f, shieldSaved ? 1.22f : 1.0f, 3);
        if (hapticsEnabled) {
            vibrate(shieldSaved ? 75L : 185L);
        }
    }

    public void playUnlock() {
        playPool(unlockSoundId, 0.82f, 1.0f, 2);
        if (hapticsEnabled) vibrate(40L);
    }

    public void playLightTap() {
        playPool(clickSoundId, 0.48f, 1.0f, 0);
        if (hapticsEnabled) {
            vibrate(20L);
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
        isForeground = false;
        safePause(menuPlayer);
        safePause(enginePlayer);
    }

    public synchronized void onAppResume() {
        isForeground = true;
        syncLoopingAudio();
    }

    private void syncLoopingAudio() {
        if (!isForeground) {
            safePause(menuPlayer);
            safePause(enginePlayer);
            return;
        }
        if (isRacing) {
            stopMenuPlayer();
            if (soundEnabled && !isPaused) {
                if (enginePlayer == null) {
                    enginePlayer = createLoopingPlayer("carsound.mp3", 0.36f);
                    lastEngineRate = 1.0f;
                }
                safeStart(enginePlayer);
            } else {
                safePause(enginePlayer);
            }
        } else {
            stopEnginePlayer();
            if (musicEnabled) {
                if (menuPlayer == null) {
                    menuPlayer = createLoopingPlayer("opening.wav", 0.34f);
                }
                safeStart(menuPlayer);
            } else {
                safePause(menuPlayer);
            }
        }
    }

    private void stopMenuPlayer() {
        if (menuPlayer != null) {
            try {
                if (menuPlayer.isPlaying()) menuPlayer.stop();
            } catch (Exception ignored) {
            }
            try {
                menuPlayer.release();
            } catch (Exception ignored) {
            }
            menuPlayer = null;
        }
    }

    private void stopEnginePlayer() {
        if (enginePlayer != null) {
            try {
                if (enginePlayer.isPlaying()) enginePlayer.stop();
            } catch (Exception ignored) {
            }
            try {
                enginePlayer.release();
            } catch (Exception ignored) {
            }
            enginePlayer = null;
            lastEngineRate = 1.0f;
        }
    }

    public synchronized void release() {
        stopMenuPlayer();
        stopEnginePlayer();
        try {
            soundPool.release();
        } catch (Exception ignored) {
        }
    }

    // --- Synthesized PCM SFX Generators ---

    private static short[] buildNitroWav() {
        int len = (int) (SAMPLE_RATE * 0.42f);
        short[] out = new short[len];
        double phase = 0;
        long seed = 1337L;
        for (int i = 0; i < len; i++) {
            float t = (float) i / len;
            float env = (t < 0.12f ? t / 0.12f : 1f - (t - 0.12f) / 0.88f);
            float freq = 140f + 580f * t * t;
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE;
            seed = (seed * 1664525L + 1013904223L) & 0xFFFFFFFFL;
            float noise = ((seed / (float) 0xFFFFFFFFL) * 2f - 1f);
            float sample = (float) (Math.sin(phase) * 0.55 + noise * 0.38) * env;
            out[i] = (short) Math.max(-32767, Math.min(32767, sample * 26000f));
        }
        return out;
    }

    private static short[] buildPowerUpWav() {
        int len = (int) (SAMPLE_RATE * 0.30f);
        short[] out = new short[len];
        float[] notes = {587.33f, 783.99f, 1174.66f};
        double phase = 0;
        for (int i = 0; i < len; i++) {
            float t = (float) i / len;
            int idx = Math.min(2, (int) (t * 3f));
            float localT = (t * 3f) - idx;
            float env = (1f - t * 0.7f) * (localT < 0.08f ? localT / 0.08f : 1f);
            phase += 2.0 * Math.PI * notes[idx] / SAMPLE_RATE;
            float sample = (float) (Math.sin(phase) * 0.7 + Math.sin(phase * 2.0) * 0.25) * env;
            out[i] = (short) Math.max(-32767, Math.min(32767, sample * 24000f));
        }
        return out;
    }

    private static short[] buildNearMissWav() {
        int len = (int) (SAMPLE_RATE * 0.18f);
        short[] out = new short[len];
        double phase = 0;
        long seed = 4242L;
        for (int i = 0; i < len; i++) {
            float t = (float) i / len;
            float bell = (float) Math.sin(Math.PI * t);
            float freq = 520f * (1f - t * 0.55f);
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE;
            seed = (seed * 1664525L + 1013904223L) & 0xFFFFFFFFL;
            float noise = ((seed / (float) 0xFFFFFFFFL) * 2f - 1f);
            float sample = (float) (Math.sin(phase) * 0.45 + noise * 0.45) * bell;
            out[i] = (short) Math.max(-32767, Math.min(32767, sample * 22000f));
        }
        return out;
    }

    private static short[] buildClickWav() {
        int len = (int) (SAMPLE_RATE * 0.028f);
        short[] out = new short[len];
        for (int i = 0; i < len; i++) {
            float t = (float) i / len;
            float env = (1f - t) * (1f - t);
            float sample = (float) Math.sin(2.0 * Math.PI * (900f - 450f * t) * i / SAMPLE_RATE) * env;
            out[i] = (short) Math.max(-32767, Math.min(32767, sample * 18000f));
        }
        return out;
    }

    private static short[] buildUnlockWav() {
        int len = (int) (SAMPLE_RATE * 0.45f);
        short[] out = new short[len];
        float[] chord = {523.25f, 659.25f, 783.99f, 1046.50f};
        for (int i = 0; i < len; i++) {
            float t = (float) i / len;
            float env = (t < 0.06f ? t / 0.06f : (1f - (t - 0.06f) / 0.94f));
            double sum = 0;
            for (int n = 0; n < chord.length; n++) {
                float onset = n * 0.08f;
                if (t >= onset) {
                    sum += Math.sin(2.0 * Math.PI * chord[n] * (t - onset)) * 0.25;
                }
            }
            out[i] = (short) Math.max(-32767, Math.min(32767, sum * env * 28000f));
        }
        return out;
    }

    private static void writeWavFile(FileOutputStream fos, short[] samples) throws IOException {
        int dataSize = samples.length * 2;
        int totalSize = 36 + dataSize;
        byte[] header = new byte[44];
        header[0] = 'R'; header[1] = 'I'; header[2] = 'F'; header[3] = 'F';
        header[4] = (byte) (totalSize & 0xff);
        header[5] = (byte) ((totalSize >> 8) & 0xff);
        header[6] = (byte) ((totalSize >> 16) & 0xff);
        header[7] = (byte) ((totalSize >> 24) & 0xff);
        header[8] = 'W'; header[9] = 'A'; header[10] = 'V'; header[11] = 'E';
        header[12] = 'f'; header[13] = 'm'; header[14] = 't'; header[15] = ' ';
        header[16] = 16;
        header[20] = 1; // PCM
        header[22] = 1; // Mono
        header[24] = (byte) (SAMPLE_RATE & 0xff);
        header[25] = (byte) ((SAMPLE_RATE >> 8) & 0xff);
        int byteRate = SAMPLE_RATE * 2;
        header[28] = (byte) (byteRate & 0xff);
        header[29] = (byte) ((byteRate >> 8) & 0xff);
        header[30] = (byte) ((byteRate >> 16) & 0xff);
        header[32] = 2;
        header[34] = 16;
        header[36] = 'd'; header[37] = 'a'; header[38] = 't'; header[39] = 'a';
        header[40] = (byte) (dataSize & 0xff);
        header[41] = (byte) ((dataSize >> 8) & 0xff);
        header[42] = (byte) ((dataSize >> 16) & 0xff);
        header[43] = (byte) ((dataSize >> 24) & 0xff);
        fos.write(header);

        byte[] pcm = new byte[dataSize];
        for (int i = 0; i < samples.length; i++) {
            pcm[i * 2] = (byte) (samples[i] & 0xff);
            pcm[i * 2 + 1] = (byte) ((samples[i] >> 8) & 0xff);
        }
        fos.write(pcm);
    }
}
