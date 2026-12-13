package com.apexhighway.game.boom.assets;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pre-decodes and caches all Flappy Bird sprites off the UI thread for zero-allocation 60+ FPS rendering.
 */
public final class GameAssetCache {

    private final Map<String, Bitmap> bitmaps = new HashMap<>();
    private volatile boolean ready = false;

    public boolean isReady() {
        return ready;
    }

    public Bitmap getBitmap(String assetPath) {
        return bitmaps.get(assetPath);
    }

    public void preloadAll(Context context, List<String> spriteAssets) {
        if (ready) return;
        AssetManager am = context.getAssets();
        for (String path : spriteAssets) {
            int maxDim = path.contains("pipe") ? 1536 : (path.contains("bg") ? 1024 : 420);
            Bitmap bmp = decodeBitmap(am, path, maxDim);
            if (bmp != null) {
                bitmaps.put(path, bmp);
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
}
