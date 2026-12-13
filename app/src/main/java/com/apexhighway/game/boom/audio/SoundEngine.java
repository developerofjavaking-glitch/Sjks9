package com.apexhighway.game.boom.audio;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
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
 * Low-latency native Flappy Bird audio & haptic engine using bundled assets
 * (flappy/sfx_wing.wav, sfx_point.wav, sfx_hit.wav, sfx_die.wav, sfx_swooshing.wav,
 * collect.wav, and looping flappy/bgm_mario.mp3) plus crisp UI synth clicks.
 */
public final class SoundEngine {

    private static final int SAMPLE_RATE = 22050;

    private final Context appContext;
    private final SoundPool soundPool;
    private final int wingSoundId;
    private final int pointSoundId;
    private final int hitSoundId;
    private final int dieSoundId;
    private final int swooshSoundId;
    private final int collectSoundId;
    private final int clickSoundId;
    private final int unlockSoundId;
    private final Vibrator vibrator;
    private final Set<Integer> loadedSamples = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private MediaPlayer bgmPlayer;

    private boolean soundEnabled = true;
    private boolean musicEnabled = true;
    private boolean hapticsEnabled = true;
    private boolean isPaused = false;
    private boolean isForeground = true;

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

        this.wingSoundId = loadSfxAsset("flappy/sfx_wing.wav");
        this.pointSoundId = loadSfxAsset("flappy/sfx_point.wav");
        this.hitSoundId = loadSfxAsset("flappy/sfx_hit.wav");
        this.dieSoundId = loadSfxAsset("flappy/sfx_die.wav");
        this.swooshSoundId = loadSfxAsset("flappy/sfx_swooshing.wav");
        this.collectSoundId = loadSfxAsset("collect.wav");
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

    private MediaPlayer createLoopingBgmPlayer() {
        MediaPlayer mp = new MediaPlayer();
        try (AssetFileDescriptor afd = appContext.getAssets().openFd("flappy/bgm_mario.mp3")) {
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
            mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            mp.prepare();
            mp.setLooping(true);
            mp.setVolume(0.26f, 0.26f);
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
        if (player == bgmPlayer) {
            bgmPlayer = null;
        }
        try {
            player.release();
        } catch (Exception ignored) {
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
        isPaused = false;
        syncLoopingAudio();
    }

    public synchronized void startGame() {
        isPaused = false;
        playSwoosh();
        syncLoopingAudio();
    }

    public synchronized void setGamePaused(boolean paused) {
        this.isPaused = paused;
        syncLoopingAudio();
    }

    private void playPool(int soundId, float vol, float rate, int priority) {
        if (!soundEnabled || soundId == 0 || !loadedSamples.contains(soundId)) return;
        try {
            soundPool.play(soundId, vol, vol, priority, 0, rate);
        } catch (Exception ignored) {
        }
    }

    public void playWing() {
        playPool(wingSoundId, 0.78f, 1.0f, 2);
        if (hapticsEnabled) vibrate(12L);
    }

    public void playPoint() {
        playPool(pointSoundId, 0.85f, 1.0f, 2);
    }

    public void playCollect() {
        playPool(collectSoundId, 0.72f, 1.08f, 1);
        if (hapticsEnabled) vibrate(16L);
    }

    public void playPowerUp() {
        playPool(unlockSoundId, 0.80f, 1.10f, 2);
        if (hapticsEnabled) vibrate(26L);
    }

    public void playHit() {
        playPool(hitSoundId, 0.96f, 1.0f, 3);
        if (hapticsEnabled) vibrate(145L);
    }

    public void playDie() {
        playPool(dieSoundId, 0.88f, 1.0f, 3);
    }

    public void playSwoosh() {
        playPool(swooshSoundId, 0.72f, 1.0f, 1);
    }

    public void playUnlock() {
        playPool(unlockSoundId, 0.84f, 1.0f, 2);
        if (hapticsEnabled) vibrate(35L);
    }

    public void playLightTap() {
        playPool(clickSoundId, 0.48f, 1.0f, 0);
        if (hapticsEnabled) vibrate(18L);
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
        safePause(bgmPlayer);
    }

    public synchronized void onAppResume() {
        isForeground = true;
        syncLoopingAudio();
    }

    private void syncLoopingAudio() {
        if (!isForeground || isPaused || !musicEnabled) {
            safePause(bgmPlayer);
            return;
        }
        if (bgmPlayer == null) {
            bgmPlayer = createLoopingBgmPlayer();
        }
        safeStart(bgmPlayer);
    }

    public synchronized void release() {
        if (bgmPlayer != null) {
            try {
                if (bgmPlayer.isPlaying()) bgmPlayer.stop();
            } catch (Exception ignored) {
            }
            try {
                bgmPlayer.release();
            } catch (Exception ignored) {
            }
            bgmPlayer = null;
        }
        try {
            soundPool.release();
        } catch (Exception ignored) {
        }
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
        int len = (int) (SAMPLE_RATE * 0.42f);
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
        header[20] = 1;
        header[22] = 1;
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
