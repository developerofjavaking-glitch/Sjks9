package com.apexhighway.game.boom.engine

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.PaintFinish
import com.apexhighway.game.boom.model.PowerUpType
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * Hardware-accelerated native Canvas renderer with zero per-frame allocations.
 */
class HighwayRenderer(
    private val assetCache: GameAssetCache
) {
    private val groundPaint = Paint()
    private val shoulderPaint = Paint()
    private val asphaltPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val roadTintPaint = Paint()
    private val curbPaint = Paint()
    private val lanePaint = Paint().apply {
        color = 0xAAFFFFFF.toInt()
        style = Paint.Style.FILL
    }
    private val edgeLinePaint = Paint().apply {
        color = 0xCCFFFFFF.toInt()
        style = Paint.Style.FILL
    }
    private val sceneryPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x66000000
    }
    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rainPaint = Paint().apply {
        color = 0x80BAE6FD.toInt()
        strokeWidth = 2.4f
        strokeCap = Paint.Cap.ROUND
    }
    private val speedLinePaint = Paint().apply {
        color = 0x55E0F2FE
        strokeWidth = 3f
        strokeCap = Paint.Cap.ROUND
    }
    private val popupPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
        setShadowLayer(6f, 0f, 2f, Color.BLACK)
    }

    private val drawRect = RectF()
    private val shadowRect = RectF()
    private val shaderMatrix = Matrix()
    private var roadShader: BitmapShader? = null
    private var cachedPaintId: String? = null
    private var cachedPaintFilter: ColorMatrixColorFilter? = null

    fun draw(canvas: Canvas, engine: HighwayEngine) {
        val w = engine.viewWidth
        val h = engine.viewHeight
        if (w <= 1f || h <= 1f) return

        val roadLeft = engine.roadCenterX - engine.roadWidth * 0.5f
        val roadRight = engine.roadCenterX + engine.roadWidth * 0.5f
        val biome = engine.currentBiome

        canvas.save()
        if (engine.shakeTimer > 0f) {
            val mag = engine.shakeTimer * 26f
            canvas.translate((Random.nextFloat() - 0.5f) * mag, (Random.nextFloat() - 0.5f) * mag)
        }

        // 1. Biome Ground
        groundPaint.color = biome.ground
        canvas.drawRect(0f, 0f, w, h, groundPaint)

        // 2. Scenery Props (trees, rocks, neon pillars, lanterns)
        drawScenery(canvas, engine, roadLeft, roadRight)

        // 3. Shoulders & Curbs
        val shoulderW = engine.roadWidth * 0.11f
        shoulderPaint.color = biome.shoulder
        canvas.drawRect(roadLeft - shoulderW, 0f, roadRight + shoulderW, h, shoulderPaint)

        val curbW = engine.roadWidth * 0.036f
        val segH = 44f
        val curbOffset = engine.roadScrollPx % (segH * 2f)
        var y = -segH * 2f + curbOffset
        var toggle = false
        while (y < h + segH) {
            curbPaint.color = if (toggle) biome.curbA else biome.curbB
            canvas.drawRect(roadLeft - curbW, y, roadLeft, y + segH, curbPaint)
            canvas.drawRect(roadRight, y, roadRight + curbW, y + segH, curbPaint)
            toggle = !toggle
            y += segH
        }

        // 4. Asphalt Road (tiled road.jpg shader + subtle biome tint)
        val roadBmp = assetCache.roadBitmap
        if (roadBmp != null) {
            if (roadShader == null) {
                roadShader = BitmapShader(roadBmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
                asphaltPaint.shader = roadShader
            }
            val tileScale = engine.roadWidth / roadBmp.width.toFloat()
            shaderMatrix.reset()
            shaderMatrix.setScale(tileScale, tileScale)
            shaderMatrix.postTranslate(roadLeft, engine.roadScrollPx % (roadBmp.height * tileScale))
            roadShader?.setLocalMatrix(shaderMatrix)
            canvas.drawRect(roadLeft, 0f, roadRight, h, asphaltPaint)

            roadTintPaint.color = (biome.asphalt and 0x00FFFFFF) or 0x72000000
            canvas.drawRect(roadLeft, 0f, roadRight, h, roadTintPaint)
        } else {
            roadTintPaint.color = biome.asphalt
            canvas.drawRect(roadLeft, 0f, roadRight, h, roadTintPaint)
        }

        // Edge strips
        canvas.drawRect(roadLeft + 4f, 0f, roadLeft + 9f, h, edgeLinePaint)
        canvas.drawRect(roadRight - 9f, 0f, roadRight - 4f, h, edgeLinePaint)

        // 5. Dashed Lane Dividers (3 dividers for 4 lanes)
        val dashH = 56f
        val dashPeriod = 128f
        val dashOffset = engine.roadScrollPx % dashPeriod
        val dividerRatios = floatArrayOf(-0.24f, 0f, 0.24f)
        for (ratio in dividerRatios) {
            val lx = engine.roadCenterX + ratio * engine.roadWidth - 3.5f
            var dy = -dashPeriod + dashOffset
            while (dy < h + dashH) {
                canvas.drawRect(lx, dy, lx + 7f, dy + dashH, lanePaint)
                dy += dashPeriod
            }
        }

        // 6. Coins (animated star-coin.gif frames)
        val coinAnim = assetCache.getAnimation("star-coin.gif")
        val coinSize = engine.roadWidth * 0.088f
        for (c in engine.coinPool) {
            if (!c.active) continue
            val cx = engine.roadCenterX + c.normX * engine.roadWidth
            val bmp = coinAnim?.frameAt(engine.elapsedMs)
            if (bmp != null) {
                drawRect.set(cx - coinSize * 0.5f, c.y - coinSize * 0.5f, cx + coinSize * 0.5f, c.y + coinSize * 0.5f)
                canvas.drawBitmap(bmp, null, drawRect, bitmapPaint)
            } else {
                particlePaint.color = 0xFFFACC15.toInt()
                canvas.drawCircle(cx, c.y, coinSize * 0.4f, particlePaint)
            }
        }

        // 7. Power-Ups (animated powerups/*.gif frames + glow ring)
        val puSize = engine.roadWidth * 0.112f
        for (p in engine.powerUpPool) {
            if (!p.active) continue
            val px = engine.roadCenterX + p.normX * engine.roadWidth
            auraPaint.color = p.type.accentColor.value.toInt()
            auraPaint.strokeWidth = 4f
            val pulse = 1f + sin(engine.elapsedMs * 0.009f) * 0.08f
            canvas.drawCircle(px, p.y, puSize * 0.58f * pulse, auraPaint)

            val anim = assetCache.getAnimation(p.type.gifAsset)
            val bmp = anim?.frameAt(engine.elapsedMs)
            if (bmp != null) {
                drawRect.set(px - puSize * 0.5f, p.y - puSize * 0.5f, px + puSize * 0.5f, p.y + puSize * 0.5f)
                canvas.drawBitmap(bmp, null, drawRect, bitmapPaint)
            }
        }

        // 8. Traffic Obstacles
        for (car in engine.trafficPool) {
            if (!car.active) continue
            val spec = GameCatalog.obstacles[car.specIndex]
            val bmp = assetCache.getBitmap(spec.assetPath) ?: continue
            val cx = engine.roadCenterX + car.normX * engine.roadWidth
            val cw = engine.roadWidth * car.wScale
            val ch = cw * (bmp.height.toFloat() / bmp.width.toFloat()).coerceIn(1.3f, 2.5f)

            shadowRect.set(cx - cw * 0.46f, car.y - ch * 0.44f + 10f, cx + cw * 0.46f, car.y + ch * 0.48f + 10f)
            canvas.drawOval(shadowRect, shadowPaint)

            drawRect.set(cx - cw * 0.5f, car.y - ch * 0.5f, cx + cw * 0.5f, car.y + ch * 0.5f)
            canvas.drawBitmap(bmp, null, drawRect, bitmapPaint)
        }

        // 9. Player Car (with cached ColorMatrix paint finish + tilt + Shield/Nitro aura)
        drawPlayerCar(canvas, engine)

        // 10. Particles
        for (p in engine.particlePool) {
            if (!p.active) continue
            val alpha = ((p.life / p.maxLife) * 255f).toInt().coerceIn(0, 255)
            particlePaint.color = (p.color and 0x00FFFFFF) or (alpha shl 24)
            canvas.drawCircle(p.x, p.y, p.size, particlePaint)
        }

        // 11. Nitro Speed Lines
        if (engine.hasPowerUp(PowerUpType.NITRO)) {
            for (i in 0 until 12) {
                val lx = (w * ((i * 83) % 100) / 100f)
                val ly = ((engine.elapsedMs * 2.4f + i * 190f) % (h + 200f)) - 150f
                canvas.drawLine(lx, ly, lx, ly + 110f, speedLinePaint)
            }
        }

        // 12. Rain Overlay (from Level 3+)
        if (engine.rainIntensity > 0.02f) {
            rainPaint.alpha = (engine.rainIntensity * 140f).toInt().coerceIn(0, 160)
            for (r in engine.rainPool) {
                canvas.drawLine(r.x, r.y, r.x - 5f, r.y + r.len, rainPaint)
            }
        }

        // 13. Floating Score Popups
        popupPaint.textSize = (engine.roadWidth * 0.052f).coerceIn(28f, 44f)
        for (pop in engine.popupPool) {
            if (!pop.active) continue
            val alpha = ((pop.life / 0.85f) * 255f).toInt().coerceIn(0, 255)
            popupPaint.color = (pop.color and 0x00FFFFFF) or (alpha shl 24)
            canvas.drawText(pop.text, pop.x, pop.y, popupPaint)
        }

        canvas.restore()
    }

    private fun drawScenery(canvas: Canvas, engine: HighwayEngine, roadLeft: Float, roadRight: Float) {
        val biome = engine.currentBiome
        val leftSpace = (roadLeft - engine.roadWidth * 0.11f).coerceAtLeast(0f)
        val rightStart = roadRight + engine.roadWidth * 0.11f
        val rightSpace = (engine.viewWidth - rightStart).coerceAtLeast(0f)

        for (s in engine.sceneryPool) {
            val px = if (s.xSide < 0f) {
                leftSpace * (1f - s.xOffset)
            } else {
                rightStart + rightSpace * s.xOffset
            }
            when (s.kind) {
                0 -> {
                    sceneryPaint.color = biome.foliage
                    canvas.drawCircle(px, s.y, s.size, sceneryPaint)
                }
                1 -> {
                    sceneryPaint.color = biome.rock
                    drawRect.set(px - s.size * 0.8f, s.y - s.size * 0.6f, px + s.size * 0.8f, s.y + s.size * 0.6f)
                    canvas.drawRoundRect(drawRect, 10f, 10f, sceneryPaint)
                }
                else -> {
                    sceneryPaint.color = biome.accent
                    canvas.drawCircle(px, s.y, s.size * 0.45f, sceneryPaint)
                }
            }
        }
    }

    private fun drawPlayerCar(canvas: Canvas, engine: HighwayEngine) {
        val bmp: Bitmap = assetCache.getBitmap(engine.selectedCar.assetPath) ?: return
        val px = engine.roadCenterX + engine.playerNormX * engine.roadWidth
        val py = engine.playerY
        val cw = engine.roadWidth * engine.selectedCar.wScale
        val ch = cw * (bmp.height.toFloat() / bmp.width.toFloat()).coerceIn(1.4f, 2.4f)

        val paintFinish: PaintFinish = engine.selectedPaint
        if (cachedPaintId != paintFinish.id) {
            cachedPaintId = paintFinish.id
            cachedPaintFilter = if (paintFinish.id == "sunburst") null else {
                GameAssetCache.createPaintFilter(
                    paintFinish.hueDeg,
                    paintFinish.saturation,
                    paintFinish.brightness,
                    paintFinish.grayscale
                )
            }
        }
        playerPaint.colorFilter = cachedPaintFilter
        playerPaint.alpha = if (engine.invulnTimer > 0f && ((engine.elapsedMs / 80L) % 2L == 0L)) 120 else 255

        // Shield energy dome
        if (engine.hasPowerUp(PowerUpType.SHIELD)) {
            auraPaint.color = 0xAA38BDF8.toInt()
            auraPaint.strokeWidth = 6f
            val r = max(cw, ch) * 0.64f + sin(engine.elapsedMs * 0.01f) * 5f
            canvas.drawCircle(px, py, r, auraPaint)
        }

        // Magnet field ring
        if (engine.hasPowerUp(PowerUpType.MAGNET)) {
            auraPaint.color = 0x88F43F5E.toInt()
            auraPaint.strokeWidth = 4f
            val r = max(cw, ch) * 0.72f + sin(engine.elapsedMs * 0.012f) * 6f
            canvas.drawCircle(px, py, r, auraPaint)
        }

        canvas.save()
        canvas.rotate(engine.playerTiltDeg, px, py)
        shadowRect.set(px - cw * 0.46f, py - ch * 0.44f + 12f, px + cw * 0.46f, py + ch * 0.48f + 12f)
        canvas.drawOval(shadowRect, shadowPaint)

        drawRect.set(px - cw * 0.5f, py - ch * 0.5f, px + cw * 0.5f, py + ch * 0.5f)
        canvas.drawBitmap(bmp, null, drawRect, playerPaint)
        canvas.restore()
    }
}
