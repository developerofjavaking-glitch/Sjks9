package com.apexhighway.game.boom.assets;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Movie;

import com.caverock.androidsvg.SVG;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pre-decodes and caches all game bitmaps (PNG, JPG, SVG via AndroidSVG, and GIF frames)
 * into memory off the UI thread so the 60+ FPS game loop performs zero disk I/O or decoding.
 */
public final class GameAssetCache {

    public static final class AnimatedFrames {
        public final List<Bitmap> frames;
        public final int durationMs;

        public AnimatedFrames(List<Bitmap> frames, int durationMs) {
            this.frames = frames;
            this.durationMs = Math.max(250, durationMs);
        }

        public Bitmap frameAt(long elapsedMs) {
            if (frames.isEmpty()) return null;
            if (frames.size() == 1) return frames.get(0);
            int mod = (int) (elapsedMs % durationMs);
            int idx = (mod * frames.size()) / durationMs;
            if (idx < 0) idx = 0;
            if (idx >= frames.size()) idx = frames.size() - 1;
            return frames.get(idx);
        }
    }

    private final Map<String, Bitmap> bitmaps = new HashMap<>();
    private final Map<String, AnimatedFrames> animations = new HashMap<>();
    private Bitmap roadBitmap;
    private volatile boolean ready = false;

    public boolean isReady() {
        return ready;
    }

    public Bitmap getRoadBitmap() {
        return roadBitmap;
    }

    public Bitmap getBitmap(String assetPath) {
        return bitmaps.get(assetPath);
    }

    public AnimatedFrames getAnimation(String assetPath) {
        return animations.get(assetPath);
    }

    public void preloadAll(Context context, List<String> vehicleAssets, List<String> gifAssets) {
        if (ready) return;
        AssetManager am = context.getAssets();

        roadBitmap = decodeBitmap(am, "road.jpg", 512);
        bitmaps.put("game-logo.png", decodeBitmap(am, "game-logo.png", 512));

        for (String path : vehicleAssets) {
            Bitmap bmp;
            if (path.endsWith(".svg")) {
                bmp = decodeSvg(am, path, 220, 420);
            } else {
                bmp = decodeBitmap(am, path, 320);
            }
            if (bmp != null) {
                bitmaps.put(path, bmp);
            }
        }

        for (String gifPath : gifAssets) {
            AnimatedFrames anim = decodeGifFrames(am, gifPath, 112);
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

    private Bitmap decodeSvg(AssetManager am, String path, int targetW, int targetH) {
        try (InputStream is = am.open(path)) {
            SVG svg = SVG.getFromInputStream(is);
            float docW = svg.getDocumentWidth();
            float docH = svg.getDocumentHeight();
            if (docW <= 0 || docH <= 0) {
                if (svg.getDocumentViewBox() != null) {
                    docW = svg.getDocumentViewBox().width();
                    docH = svg.getDocumentViewBox().height();
                } else {
                    docW = targetW;
                    docH = targetH;
                }
            }
            float aspect = docW / Math.max(1f, docH);
            int w = targetW;
            int h = Math.max(1, Math.round(w / aspect));
            if (h > targetH) {
                h = targetH;
                w = Math.max(1, Math.round(h * aspect));
            }
            svg.setDocumentWidth(w);
            svg.setDocumentHeight(h);
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bmp);
            svg.renderToCanvas(canvas);
            return bmp;
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    private AnimatedFrames decodeGifFrames(AssetManager am, String path, int sizePx) {
        try (InputStream is = am.open(path)) {
            Movie movie = Movie.decodeStream(is);
            if (movie == null || movie.width() <= 0 || movie.height() <= 0) {
                return null;
            }
            int duration = movie.duration();
            if (duration <= 0) duration = 800;

            int frameCount = Math.min(20, Math.max(8, duration / 50));
            List<Bitmap> list = new ArrayList<>(frameCount);
            float scale = Math.min((float) sizePx / movie.width(), (float) sizePx / movie.height());
            int outW = Math.max(1, Math.round(movie.width() * scale));
            int outH = Math.max(1, Math.round(movie.height() * scale));

            for (int i = 0; i < frameCount; i++) {
                int timeMs = (i * duration) / frameCount;
                movie.setTime(timeMs);
                Bitmap frame = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(frame);
                c.scale(scale, scale);
                movie.draw(c, 0, 0);
                list.add(frame);
            }
            return new AnimatedFrames(Collections.unmodifiableList(list), duration);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Builds a ColorMatrixColorFilter matching the paint finish's hue, saturation, and brightness.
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
