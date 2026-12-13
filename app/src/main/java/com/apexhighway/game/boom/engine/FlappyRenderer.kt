package com.apexhighway.game.boom.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.PowerUpType
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Hardware-accelerated Canvas renderer drawing the authentic Flappy Bird background,
 * parallax clouds, Starlit Night stars, top & bottom green pipes, scrolling ground,
 * collectibles, feather particles, and 4-frame wing-animated bird sprite.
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
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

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
    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val flashPaint = Paint()
    private val popupPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val popupShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val drawRect = RectF()
    private var cachedSkinId: String? = null
    private var cachedSkinFilter: ColorMatrixColorFilter? = null

    fun draw(canvas: Canvas, engine: FlappyEngine) {
        val w = engine.viewWidth
        val h = engine.viewHeight
        val groundY = engine.groundY
        if (w <= 1f || h <= 1f) return

        canvas.save()
        if (engine.shakeTimer > 0f) {
            val mag = engine.shakeTimer * 24f
            val sx = sin(engine.elapsedMs * 0.17f) * mag
            val sy = cos(engine.elapsedMs * 0.23f) * mag
            canvas.translate(sx, sy)
        }

        // 1. Tiled Classic Sky + City Skyline Background (flappybirdbg.png)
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

        // Sky Stage Dusk / Night Tint + Twinkling Stars
        val sky = engine.currentSky
        if (sky.tintColor != 0) {
            skyTintPaint.color = sky.tintColor
            canvas.drawRect(0f, 0f, w, groundY, skyTintPaint)
        }
        if (sky.showStars) {
            for (s in engine.starPool) {
                val twinkle = (0.45f + 0.55f * sin(engine.elapsedMs * 0.004f + s.phase))
                val alpha = (twinkle * 220f).toInt().coerceIn(30, 230)
                starPaint.color = (alpha shl 24) or 0xFEF9C3
                canvas.drawCircle(s.xNorm * w, s.yNorm * groundY, s.size, starPaint)
            }
        }

        // 2. Soft Drifting Clouds
        for (c in engine.cloudPool) {
            val r = 28f * c.scale
            canvas.drawCircle(c.x, c.y, r, cloudPaint)
            canvas.drawCircle(c.x + r * 0.8f, c.y - r * 0.25f, r * 0.85f, cloudPaint)
            canvas.drawCircle(c.x + r * 1.55f, c.y + r * 0.05f, r * 0.72f, cloudPaint)
        }

        // 3. Top & Bottom Pipes (toppipe.png / bottompipe.png)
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

        // 4. Bonus Star Coins
        val coinAnim = assetCache.getAnimation("star-coin.gif")
        val coinSize = engine.birdWidth * 0.68f
        for (c in engine.coinPool) {
            if (!c.active) continue
            val cy = c.y + sin(c.bobPhase) * (engine.birdHeight * 0.14f)
            glowPaint.color = 0x44FACC15
            canvas.drawCircle(c.x, cy, coinSize * 0.64f, glowPaint)
            val bmp = coinAnim?.frameAt(engine.elapsedMs)
            if (bmp != null) {
                drawRect.set(c.x - coinSize * 0.5f, cy - coinSize * 0.5f, c.x + coinSize * 0.5f, cy + coinSize * 0.5f)
                canvas.drawBitmap(bmp, null, drawRect, bitmapPaint)
            }
        }

        // 5. Power-Ups
        val puSize = engine.birdWidth * 0.78f
        for (pu in engine.powerUpPool) {
            if (!pu.active) continue
            val py = pu.y + sin(pu.bobPhase) * (engine.birdHeight * 0.16f)
            val accentRgb = pu.type.accentColor.toArgb() and 0x00FFFFFF
            glowPaint.color = 0x33000000 or accentRgb
            canvas.drawCircle(pu.x, py, puSize * 0.72f, glowPaint)
            auraPaint.color = 0xDD000000.toInt() or accentRgb
            auraPaint.strokeWidth = 4f
            val pulse = 1f + sin(engine.elapsedMs * 0.01f) * 0.08f
            canvas.drawCircle(pu.x, py, puSize * 0.62f * pulse, auraPaint)

            val anim = assetCache.getAnimation(pu.type.gifAsset)
            val bmp = anim?.frameAt(engine.elapsedMs)
            if (bmp != null) {
                drawRect.set(pu.x - puSize * 0.5f, py - puSize * 0.5f, pu.x + puSize * 0.5f, py + puSize * 0.5f)
                canvas.drawBitmap(bmp, null, drawRect, bitmapPaint)
            }
        }

        // 6. Classic Striped Scrolling Ground
        drawScrollingGround(canvas, engine, w, h, groundY)

        // 7. Feather & Spark Particles
        for (pt in engine.particlePool) {
            if (!pt.active) continue
            val alpha = ((pt.life / pt.maxLife) * 255f).toInt().coerceIn(0, 255)
            particlePaint.color = (pt.color and 0x00FFFFFF) or (alpha shl 24)
            canvas.drawCircle(pt.x, pt.y, pt.size, particlePaint)
        }

        // 8. Flappy Bird Sprite (4-frame flap + plumage tint + shield ring + rotation)
        drawBird(canvas, engine)

        // 9. Floating Score & Coin Popups (fast 2-pass drop shadow, zero HWUI blur allocation)
        val popSize = (engine.birdWidth * 0.34f).coerceIn(28f, 46f)
        popupPaint.textSize = popSize
        popupShadowPaint.textSize = popSize
        for (pop in engine.popupPool) {
            if (!pop.active) continue
            val alpha = ((pop.life / 0.85f) * 255f).toInt().coerceIn(0, 255)
            popupShadowPaint.color = (alpha shl 24)
            canvas.drawText(pop.text, pop.x + 2.5f, pop.y + 3f, popupShadowPaint)
            popupPaint.color = (pop.color and 0x00FFFFFF) or (alpha shl 24)
            canvas.drawText(pop.text, pop.x, pop.y, popupPaint)
        }

        // 10. Crash White Screen Flash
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

        val skin = engine.selectedSkin
        if (cachedSkinId != skin.id) {
            cachedSkinId = skin.id
            cachedSkinFilter = if (skin.id == "classic") null else {
                GameAssetCache.createPaintFilter(
                    skin.hueDeg,
                    skin.saturation,
                    skin.brightness,
                    skin.grayscale
                )
            }
        }
        birdPaint.colorFilter = cachedSkinFilter
        birdPaint.alpha = if (engine.invulnTimer > 0f && ((engine.elapsedMs / 75L) % 2L == 0L)) 130 else 255

        if (engine.hasPowerUp(PowerUpType.SHIELD)) {
            auraPaint.color = 0xCC38BDF8.toInt()
            auraPaint.strokeWidth = 5f
            val r = max(bw, bh) * 0.72f + sin(engine.elapsedMs * 0.01f) * 4f
            canvas.drawCircle(bx, by, r, auraPaint)
        }

        canvas.save()
        canvas.rotate(engine.birdTiltDeg, bx, by)
        drawRect.set(bx - bw * 0.5f, by - bh * 0.5f, bx + bw * 0.5f, by + bh * 0.5f)
        canvas.drawBitmap(bmp, null, drawRect, birdPaint)
        canvas.restore()
    }
}
