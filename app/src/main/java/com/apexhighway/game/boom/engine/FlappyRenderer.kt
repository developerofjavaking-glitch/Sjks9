package com.apexhighway.game.boom.engine

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.model.GameCatalog
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Pure, zero-allocation hardware-accelerated Canvas renderer drawing
 * the authentic Flappy Bird skyline, clouds, twilight stars, top & bottom pipes,
 * scrolling ground, feather particles, and 4-frame wing-animated bird.
 */
class FlappyRenderer(
    private val assetCache: GameAssetCache
) {
    private val bgPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val skyTintPaint = Paint()
    private val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x55FFFFFF
    }
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pipePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val birdPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    private val dirtPaint = Paint().apply {
        color = 0xFFDED895.toInt()
    }
    private val grassPaint = Paint().apply {
        color = 0xFF73BF2E.toInt()
    }
    private val grassStripePaint = Paint().apply {
        color = 0xFF558C22.toInt()
    }
    private val groundBorderPaint = Paint().apply {
        color = 0xFF2E4716.toInt()
    }
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val flashPaint = Paint()
    private val drawRect = RectF()

    fun draw(canvas: Canvas, engine: FlappyEngine) {
        val w = engine.viewWidth
        val h = engine.viewHeight
        val groundY = engine.groundY
        if (w <= 1f || h <= 1f) return

        canvas.save()
        if (engine.shakeTimer > 0f) {
            val mag = engine.shakeTimer * 24f
            canvas.translate(sin(engine.elapsedMs * 0.17f) * mag, cos(engine.elapsedMs * 0.23f) * mag)
        }

        // 1. Tiled Classic Sky & Skyline Backdrop (flappybirdbg.png)
        val bgBmp = assetCache.getBitmap("flappy/flappybirdbg.png")
        if (bgBmp != null) {
            val tileW = max(w * 0.5f, groundY * (bgBmp.width.toFloat() / max(1, bgBmp.height)))
            val offset = (engine.bgScrollPx % tileW.toDouble()).toFloat()
            var bx = -offset
            while (bx < w + tileW) {
                drawRect.set(bx, 0f, bx + tileW + 2f, groundY + 4f)
                canvas.drawBitmap(bgBmp, null, drawRect, bgPaint)
                bx += tileW
            }
        } else {
            skyTintPaint.color = 0xFF70C5CE.toInt()
            canvas.drawRect(0f, 0f, w, groundY, skyTintPaint)
        }

        val sky = engine.currentSky
        if (sky.tintColor != 0) {
            skyTintPaint.color = sky.tintColor
            canvas.drawRect(0f, 0f, w, groundY, skyTintPaint)
        }
        if (sky.showStars) {
            for (s in engine.starPool) {
                val twinkle = 0.45f + 0.55f * sin(engine.elapsedMs * 0.004f + s.phase)
                val alpha = (twinkle * 220f).toInt().coerceIn(30, 230)
                starPaint.color = (alpha shl 24) or 0xFEF9C3
                canvas.drawCircle(s.xNorm * w, s.yNorm * groundY, s.size, starPaint)
            }
        }

        // 2. Drifting Clouds
        for (c in engine.cloudPool) {
            val r = 28f * c.scale
            canvas.drawCircle(c.x, c.y, r, cloudPaint)
            canvas.drawCircle(c.x + r * 0.8f, c.y - r * 0.25f, r * 0.85f, cloudPaint)
            canvas.drawCircle(c.x + r * 1.55f, c.y + r * 0.05f, r * 0.72f, cloudPaint)
        }

        // 3. Top & Bottom Pipes
        val topPipeBmp = assetCache.getBitmap("flappy/toppipe.png")
        val bottomPipeBmp = assetCache.getBitmap("flappy/bottompipe.png")
        val pw = engine.pipeWidth
        val ph = engine.pipeHeight
        for (p in engine.pipePool) {
            if (!p.active) continue
            val topBottom = p.gapCenterY - p.gapHeight * 0.5f
            val bottomTop = p.gapCenterY + p.gapHeight * 0.5f

            if (topPipeBmp != null) {
                drawRect.set(p.x, topBottom - ph, p.x + pw, topBottom)
                canvas.drawBitmap(topPipeBmp, null, drawRect, pipePaint)
            }
            if (bottomPipeBmp != null) {
                drawRect.set(p.x, bottomTop, p.x + pw, bottomTop + ph)
                canvas.drawBitmap(bottomPipeBmp, null, drawRect, pipePaint)
            }
        }

        // 4. Scrolling Striped Ground
        drawScrollingGround(canvas, engine, w, h, groundY)

        // 5. Feather & Impact Particles
        for (pt in engine.particlePool) {
            if (!pt.active) continue
            val alpha = ((pt.life / pt.maxLife) * 255f).toInt().coerceIn(0, 255)
            particlePaint.color = (pt.color and 0x00FFFFFF) or (alpha shl 24)
            canvas.drawCircle(pt.x, pt.y, pt.size, particlePaint)
        }

        // 6. Flappy Bird Sprite
        drawBird(canvas, engine)

        // 7. Crash Flash
        if (engine.flashAlpha > 0.01f) {
            flashPaint.color = ((engine.flashAlpha * 230f).toInt().coerceIn(0, 230) shl 24) or 0xFFFFFF
            canvas.drawRect(0f, 0f, w, h, flashPaint)
        }

        canvas.restore()
    }

    private fun drawScrollingGround(
        canvas: Canvas,
        engine: FlappyEngine,
        w: Float,
        h: Float,
        groundY: Float
    ) {
        val grassH = ((h - groundY) * 0.16f).coerceIn(18f, 34f)
        canvas.drawRect(0f, groundY, w, h, dirtPaint)
        canvas.drawRect(0f, groundY, w, groundY + grassH, grassPaint)

        val stripePeriod = 48f
        val offset = (engine.groundScrollPx % stripePeriod.toDouble()).toFloat()
        var sx = -stripePeriod - offset
        while (sx < w + stripePeriod) {
            canvas.drawRect(sx, groundY + 4f, sx + 22f, groundY + grassH - 3f, grassStripePaint)
            sx += stripePeriod
        }

        canvas.drawRect(0f, groundY, w, groundY + 4f, groundBorderPaint)
        canvas.drawRect(0f, groundY + grassH - 3f, w, groundY + grassH, groundBorderPaint)
    }

    private fun drawBird(canvas: Canvas, engine: FlappyEngine) {
        val framePath = GameCatalog.birdFrames[engine.wingFrameIndex.coerceIn(0, GameCatalog.birdFrames.size - 1)]
        val bmp = assetCache.getBitmap(framePath) ?: assetCache.getBitmap("flappy/flappybird.png") ?: return

        val bx = engine.birdX
        val by = engine.birdY
        val bw = engine.birdWidth
        val bh = engine.birdHeight

        canvas.save()
        canvas.rotate(engine.birdTiltDeg, bx, by)
        drawRect.set(bx - bw * 0.5f, by - bh * 0.5f, bx + bw * 0.5f, by + bh * 0.5f)
        canvas.drawBitmap(bmp, null, drawRect, birdPaint)
        canvas.restore()
    }
}
