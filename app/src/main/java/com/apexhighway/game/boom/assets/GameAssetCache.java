package com.apexhighway.game.boom.assets;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Movie;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pre-decodes and caches all Flappy Bird sprites, pipes, sky backdrop,
 * and properly composited GIF89a frames off the UI thread for zero-allocation 60+ FPS rendering.
 */
public final class GameAssetCache {

    public static final class AnimatedFrames {
        public final List<Bitmap> frames;
        public final int[] cumulativeEndMs;
        public final int durationMs;

        public AnimatedFrames(List<Bitmap> frames, int[] frameDelaysMs) {
            this.frames = frames;
            this.cumulativeEndMs = new int[frames.size()];
            int total = 0;
            for (int i = 0; i < frames.size(); i++) {
                int delay = (frameDelaysMs != null && i < frameDelaysMs.length) ? Math.max(20, frameDelaysMs[i]) : 50;
                total += delay;
                cumulativeEndMs[i] = total;
            }
            this.durationMs = Math.max(100, total);
        }

        public Bitmap frameAt(long elapsedMs) {
            if (frames.isEmpty()) return null;
            if (frames.size() == 1) return frames.get(0);
            int t = (int) (Math.abs(elapsedMs) % durationMs);
            for (int i = 0; i < cumulativeEndMs.length; i++) {
                if (t < cumulativeEndMs[i]) {
                    return frames.get(i);
                }
            }
            return frames.get(frames.size() - 1);
        }
    }

    private final Map<String, Bitmap> bitmaps = new HashMap<>();
    private final Map<String, AnimatedFrames> animations = new HashMap<>();
    private volatile boolean ready = false;

    public boolean isReady() {
        return ready;
    }

    public Bitmap getBitmap(String assetPath) {
        return bitmaps.get(assetPath);
    }

    public AnimatedFrames getAnimation(String assetPath) {
        return animations.get(assetPath);
    }

    public void preloadAll(Context context, List<String> spriteAssets, List<String> gifAssets) {
        if (ready) return;
        AssetManager am = context.getAssets();

        for (String path : spriteAssets) {
            int maxDim = path.contains("pipe") ? 1536 : (path.contains("bg") ? 1024 : 420);
            Bitmap bmp = decodeBitmap(am, path, maxDim);
            if (bmp != null) {
                bitmaps.put(path, bmp);
            }
        }

        for (String gifPath : gifAssets) {
            AnimatedFrames anim = decodeGifFrames(am, gifPath, 140);
            if (anim != null) {
                animations.put(gifPath, anim);
            }
        }

        ready = true;
    }

    private Bitmap decodeBitmap(AssetManager am, String path, int maxDim) {
        try (InputStream is = am.open(path)) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap raw = BitmapFactory.decodeStream(is, null, opts);
            if (raw == null) return null;
            int w = raw.getWidth();
            int h = raw.getHeight();
            if (w <= maxDim && h <= maxDim) return raw;
            float scale = Math.min((float) maxDim / w, (float) maxDim / h);
            int nw = Math.max(1, Math.round(w * scale));
            int nh = Math.max(1, Math.round(h * scale));
            Bitmap scaled = Bitmap.createScaledBitmap(raw, nw, nh, true);
            if (scaled != raw) raw.recycle();
            return scaled;
        } catch (Exception e) {
            return null;
        }
    }

    private AnimatedFrames decodeGifFrames(AssetManager am, String path, int sizePx) {
        try (InputStream is = am.open(path)) {
            byte[] data = readAllBytes(is);
            AnimatedFrames decoded = Gif89aDecoder.decode(data, sizePx);
            if (decoded != null && !decoded.frames.isEmpty()) {
                return decoded;
            }
        } catch (Exception ignored) {
        }
        return decodeGifFramesLegacyMovie(am, path, sizePx);
    }

    @SuppressWarnings("deprecation")
    private AnimatedFrames decodeGifFramesLegacyMovie(AssetManager am, String path, int sizePx) {
        try (InputStream is = am.open(path)) {
            Movie movie = Movie.decodeStream(is);
            if (movie == null || movie.width() <= 0 || movie.height() <= 0) {
                return null;
            }
            int duration = movie.duration();
            if (duration <= 0) duration = 800;

            int frameCount = Math.min(20, Math.max(8, duration / 50));
            List<Bitmap> list = new ArrayList<>(frameCount);
            int[] delays = new int[frameCount];
            int stepMs = Math.max(20, duration / frameCount);
            float scale = Math.min((float) sizePx / movie.width(), (float) sizePx / movie.height());
            int outW = Math.max(1, Math.round(movie.width() * scale));
            int outH = Math.max(1, Math.round(movie.height() * scale));

            for (int i = 0; i < frameCount; i++) {
                int timeMs = (i * duration) / frameCount;
                movie.setTime(timeMs);
                Bitmap frame = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
                frame.eraseColor(Color.TRANSPARENT);
                Canvas c = new Canvas(frame);
                c.scale(scale, scale);
                movie.draw(c, 0, 0);
                list.add(frame);
                delays[i] = stepMs;
            }
            return new AnimatedFrames(Collections.unmodifiableList(list), delays);
        } catch (Exception e) {
            return null;
        }
    }

    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream(Math.max(4096, is.available()));
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) != -1) {
            bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }

    private static final class Gif89aDecoder {
        private final byte[] data;
        private int pos;
        private int logicalW;
        private int logicalH;
        private int[] gct;

        private Gif89aDecoder(byte[] data) {
            this.data = data;
        }

        static AnimatedFrames decode(byte[] data, int maxSizePx) {
            if (data == null || data.length < 14) return null;
            String sig = new String(data, 0, 6);
            if (!"GIF89a".equals(sig) && !"GIF87a".equals(sig)) return null;
            return new Gif89aDecoder(data).parse(maxSizePx);
        }

        private int u8() {
            return pos < data.length ? (data[pos++] & 0xFF) : 0;
        }

        private int u16() {
            int lo = u8();
            int hi = u8();
            return lo | (hi << 8);
        }

        private int[] readColorTable(int count) {
            int[] table = new int[count];
            for (int i = 0; i < count; i++) {
                int r = u8();
                int g = u8();
                int b = u8();
                table[i] = 0xFF000000 | (r << 16) | (g << 8) | b;
            }
            return table;
        }

        private byte[] readSubBlocks() {
            ByteArrayOutputStream out = new ByteArrayOutputStream(1024);
            while (pos < data.length) {
                int len = u8();
                if (len == 0) break;
                int avail = Math.min(len, data.length - pos);
                out.write(data, pos, avail);
                pos += avail;
            }
            return out.toByteArray();
        }

        private void skipSubBlocks() {
            while (pos < data.length) {
                int len = u8();
                if (len == 0) break;
                pos = Math.min(data.length, pos + len);
            }
        }

        private AnimatedFrames parse(int maxSizePx) {
            pos = 6;
            logicalW = u16();
            logicalH = u16();
            if (logicalW <= 0 || logicalH <= 0) return null;

            int packed = u8();
            u8();
            u8();
            if ((packed & 0x80) != 0) {
                int gctSize = 1 << ((packed & 0x07) + 1);
                gct = readColorTable(gctSize);
            }

            float scale = Math.min((float) maxSizePx / logicalW, (float) maxSizePx / logicalH);
            int outW = Math.max(1, Math.round(logicalW * scale));
            int outH = Math.max(1, Math.round(logicalH * scale));

            int[] canvasPixels = new int[logicalW * logicalH];
            int[] prevPixels = new int[logicalW * logicalH];
            List<Bitmap> frames = new ArrayList<>();
            List<Integer> delays = new ArrayList<>();

            int disposal = 0;
            boolean hasTransparency = false;
            int transIndex = 0;
            int delayMs = 50;

            while (pos < data.length) {
                int block = u8();
                if (block == 0x3B) {
                    break;
                } else if (block == 0x21) {
                    int label = u8();
                    if (label == 0xF9) {
                        int gceSize = u8();
                        int gcePacked = u8();
                        disposal = (gcePacked >> 2) & 0x07;
                        hasTransparency = (gcePacked & 0x01) != 0;
                        int delayCs = u16();
                        delayMs = Math.max(20, delayCs * 10);
                        transIndex = u8();
                        if (gceSize > 4) pos += (gceSize - 4);
                        u8();
                    } else {
                        skipSubBlocks();
                    }
                } else if (block == 0x2C) {
                    int ix = u16();
                    int iy = u16();
                    int iw = u16();
                    int ih = u16();
                    int imgPacked = u8();

                    boolean hasLct = (imgPacked & 0x80) != 0;
                    boolean interlaced = (imgPacked & 0x40) != 0;
                    int[] colorTable = hasLct ? readColorTable(1 << ((imgPacked & 0x07) + 1)) : gct;

                    int minCodeSize = u8();
                    byte[] lzwData = readSubBlocks();
                    if (colorTable == null || iw <= 0 || ih <= 0) continue;

                    if (disposal == 3) {
                        System.arraycopy(canvasPixels, 0, prevPixels, 0, canvasPixels.length);
                    }

                    byte[] indices = decodeLzw(lzwData, minCodeSize, iw * ih);
                    writeFramePixels(canvasPixels, indices, colorTable, ix, iy, iw, ih, interlaced, hasTransparency, transIndex);

                    Bitmap full = Bitmap.createBitmap(canvasPixels, logicalW, logicalH, Bitmap.Config.ARGB_8888);
                    Bitmap scaled = (logicalW == outW && logicalH == outH)
                            ? full
                            : Bitmap.createScaledBitmap(full, outW, outH, true);
                    if (scaled != full) full.recycle();

                    frames.add(scaled);
                    delays.add(delayMs);

                    if (disposal == 2) {
                        clearRect(canvasPixels, ix, iy, iw, ih);
                    } else if (disposal == 3) {
                        System.arraycopy(prevPixels, 0, canvasPixels, 0, canvasPixels.length);
                    }

                    disposal = 0;
                    hasTransparency = false;
                    transIndex = 0;
                    delayMs = 50;
                } else {
                    break;
                }
            }

            if (frames.isEmpty()) return null;
            int[] delayArr = new int[delays.size()];
            for (int i = 0; i < delays.size(); i++) {
                delayArr[i] = delays.get(i);
            }
            return new AnimatedFrames(Collections.unmodifiableList(frames), delayArr);
        }

        private void clearRect(int[] pixels, int x, int y, int w, int h) {
            int xEnd = Math.min(logicalW, x + w);
            int yEnd = Math.min(logicalH, y + h);
            for (int row = Math.max(0, y); row < yEnd; row++) {
                Arrays.fill(pixels, row * logicalW + Math.max(0, x), row * logicalW + xEnd, Color.TRANSPARENT);
            }
        }

        private void writeFramePixels(
                int[] canvas, byte[] indices, int[] table,
                int ix, int iy, int iw, int ih,
                boolean interlaced, boolean hasTrans, int transIdx
        ) {
            int pass = 1;
            int inc = 8;
            int iline = 0;
            for (int row = 0; row < ih; row++) {
                int targetRow = row;
                if (interlaced) {
                    if (iline >= ih) {
                        pass++;
                        switch (pass) {
                            case 2: iline = 4; inc = 8; break;
                            case 3: iline = 2; inc = 4; break;
                            default: iline = 1; inc = 2; break;
                        }
                    }
                    targetRow = iline;
                    iline += inc;
                }
                int destY = iy + targetRow;
                if (destY < 0 || destY >= logicalH) continue;
                int srcRowOff = row * iw;
                int destRowOff = destY * logicalW;
                for (int col = 0; col < iw; col++) {
                    int destX = ix + col;
                    if (destX < 0 || destX >= logicalW) continue;
                    int colorIdx = indices[srcRowOff + col] & 0xFF;
                    if (hasTrans && colorIdx == transIdx) continue;
                    if (colorIdx < table.length) {
                        canvas[destRowOff + destX] = table[colorIdx];
                    }
                }
            }
        }

        private static byte[] decodeLzw(byte[] lzwData, int minCodeSize, int pixelCount) {
            byte[] output = new byte[pixelCount];
            if (lzwData == null || lzwData.length == 0) return output;

            int clearCode = 1 << minCodeSize;
            int eoiCode = clearCode + 1;
            int available = clearCode + 2;
            int codeSize = minCodeSize + 1;
            int codeMask = (1 << codeSize) - 1;

            int[] prefix = new int[4096];
            byte[] suffix = new byte[4096];
            byte[] stack = new byte[4096];

            for (int i = 0; i < clearCode; i++) {
                prefix[i] = 0;
                suffix[i] = (byte) i;
            }

            int bytePos = 0;
            int bitBuf = 0;
            int bitCount = 0;
            int oldCode = -1;
            int firstChar = 0;
            int outPos = 0;

            while (outPos < pixelCount) {
                while (bitCount < codeSize) {
                    if (bytePos >= lzwData.length) return output;
                    bitBuf |= (lzwData[bytePos++] & 0xFF) << bitCount;
                    bitCount += 8;
                }
                int code = bitBuf & codeMask;
                bitBuf >>= codeSize;
                bitCount -= codeSize;

                if (code == clearCode) {
                    codeSize = minCodeSize + 1;
                    codeMask = (1 << codeSize) - 1;
                    available = clearCode + 2;
                    oldCode = -1;
                    continue;
                }
                if (code == eoiCode) break;

                if (oldCode == -1) {
                    output[outPos++] = suffix[code];
                    oldCode = code;
                    firstChar = code;
                    continue;
                }

                int inCode = code;
                int stackTop = 0;
                if (code >= available) {
                    stack[stackTop++] = (byte) firstChar;
                    code = oldCode;
                }
                while (code >= clearCode) {
                    if (stackTop >= stack.length) break;
                    stack[stackTop++] = suffix[code];
                    code = prefix[code];
                }
                firstChar = suffix[code] & 0xFF;
                if (available < 4096) {
                    prefix[available] = oldCode;
                    suffix[available] = (byte) firstChar;
                    available++;
                    if ((available & codeMask) == 0 && available < 4096) {
                        codeSize++;
                        codeMask = (1 << codeSize) - 1;
                    }
                }
                oldCode = inCode;

                output[outPos++] = (byte) firstChar;
                while (stackTop > 0 && outPos < pixelCount) {
                    output[outPos++] = stack[--stackTop];
                }
            }
            return output;
        }
    }

    /**
     * Builds a ColorMatrixColorFilter matching the bird plumage finish's hue, saturation, and brightness.
     */
    public static ColorMatrixColorFilter createPaintFilter(
            float hueDeg, float saturation, float brightness, boolean grayscale
    ) {
        ColorMatrix combined = new ColorMatrix();
        if (grayscale) {
            combined.setSaturation(0f);
        } else if (Math.abs(saturation - 1f) > 0.01f) {
            combined.setSaturation(saturation);
        }

        if (Math.abs(hueDeg) > 0.5f && !grayscale) {
            ColorMatrix hueMatrix = new ColorMatrix();
            double rad = Math.toRadians(hueDeg);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);
            float lumR = 0.213f, lumG = 0.715f, lumB = 0.072f;
            float[] mat = new float[]{
                    lumR + cos * (1 - lumR) + sin * (-lumR), lumG + cos * (-lumG) + sin * (-lumG), lumB + cos * (-lumB) + sin * (1 - lumB), 0, 0,
                    lumR + cos * (-lumR) + sin * (0.143f), lumG + cos * (1 - lumG) + sin * (0.140f), lumB + cos * (-lumB) + sin * (-0.283f), 0, 0,
                    lumR + cos * (-lumR) + sin * (-(1 - lumR)), lumG + cos * (-lumG) + sin * (lumG), lumB + cos * (1 - lumB) + sin * (lumB), 0, 0,
                    0, 0, 0, 1, 0
            };
            hueMatrix.set(mat);
            combined.postConcat(hueMatrix);
        }

        if (Math.abs(brightness - 1f) > 0.01f) {
            ColorMatrix brightMatrix = new ColorMatrix();
            brightMatrix.setScale(brightness, brightness, brightness, 1f);
            combined.postConcat(brightMatrix);
        }

        return new ColorMatrixColorFilter(combined);
    }
}
