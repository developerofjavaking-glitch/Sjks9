package com.apexhighway.game.boom.engine

import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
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
 * Hardware-accelerated Canvas renderer with dynamic vehicle headlights, brake lights,
 * paint-matched underglow, biome scenery silhouettes, shockwaves, and storm lightning.
 */
class HighwayRenderer(
    private val assetCache: GameAssetCache
) {
    private val groundPaint = Paint()
    private val shoulderPaint = Paint()
    private val asphaltPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val roadTintPaint = Paint()
    private val wetGlossPaint = Paint()
    private val curbPaint = Paint()
    private val lanePaint = Paint().apply {
        color = 0xAAFFFFFF.toInt()
        style = Paint.Style.FILL
    }
    private val edgeLinePaint = Paint().apply {
        color = 0xDDF8FAFC.toInt()
        style = Paint.Style.FILL
    }
    private val trackWearPaint = Paint().apply {
        color = 0x1E000000
        style = Paint.Style.FILL
    }
    private val chevronPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x1CFFFFFF
        style = Paint.Style.STROKE
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val chevronPath = Path()
    private val sceneryPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sceneryDetailPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x70000000
    }
    private val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val brakePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val underglowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val skidPaint = Paint().apply {
        strokeWidth = 7f
        strokeCap = Paint.Cap.ROUND
    }
    private val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rainPaint = Paint().apply {
        color = 0x88BAE6FD.toInt()
        strokeWidth = 2.6f
        strokeCap = Paint.Cap.ROUND
    }
    private val speedLinePaint = Paint().apply {
        strokeWidth = 3.2f
        strokeCap = Paint.Cap.ROUND
    }
    private val lightningPaint = Paint()
    private val popupPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
        setShadowLayer(8f, 0f, 3f, Color.BLACK)
    }

    private val drawRect = RectF()
    private val shadowRect = RectF()
    private val beamPath = Path()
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
        val nightWeight = when (biome.kind) {
            "metro", "volcano", "neon" -> 1.0f
            "sakura", "coast" -> 0.55f
            else -> 0.35f + engine.rainIntensity * 0.4f
        }

        canvas.save()
        if (engine.shakeTimer > 0f) {
            val mag = engine.shakeTimer * 28f
            canvas.translate((Random.nextFloat() - 0.5f) * mag, (Random.nextFloat() - 0.5f) * mag)
        }

        // 1. Biome Ground
        groundPaint.color = biome.ground
        canvas.drawRect(0f, 0f, w, h, groundPaint)

        // 2. Detailed Scenery Props
        drawScenery(canvas, engine, roadLeft, roadRight)

        // 3. Shoulders & Animated Curbs
        val shoulderW = engine.roadWidth * 0.11f
        shoulderPaint.color = biome.shoulder
        canvas.drawRect(roadLeft - shoulderW, 0f, roadRight + shoulderW, h, shoulderPaint)

        val curbW = engine.roadWidth * 0.038f
        val segH = 44f
        val curbOffset = (engine.roadScrollPx % (segH * 2.0)).toFloat()
        var y = -segH * 2f + curbOffset
        var toggle = false
        while (y < h + segH) {
            curbPaint.color = if (toggle) biome.curbA else biome.curbB
            canvas.drawRect(roadLeft - curbW, y, roadLeft, y + segH, curbPaint)
            canvas.drawRect(roadRight, y, roadRight + curbW, y + segH, curbPaint)
            toggle = !toggle
            y += segH
        }

        // 4. Asphalt Road (seamless road.jpg grain + biome tint + storm wet gloss)
        val roadBmp = assetCache.roadBitmap
        if (roadBmp != null) {
            if (roadShader == null) {
                roadShader = BitmapShader(roadBmp, Shader.TileMode.MIRROR, Shader.TileMode.REPEAT)
                asphaltPaint.shader = roadShader
            }
            val laneScale = (engine.roadWidth * 0.25f) / roadBmp.width.toFloat()
            val texPeriod = max(1.0, (roadBmp.height * laneScale).toDouble())
            shaderMatrix.reset()
            shaderMatrix.setScale(laneScale, laneScale)
            shaderMatrix.postTranslate(roadLeft, (engine.roadScrollPx % texPeriod).toFloat())
            roadShader?.setLocalMatrix(shaderMatrix)
            canvas.drawRect(roadLeft, 0f, roadRight, h, asphaltPaint)

            roadTintPaint.color = (biome.asphalt and 0x00FFFFFF) or 0x66000000
            canvas.drawRect(roadLeft, 0f, roadRight, h, roadTintPaint)
        } else {
            roadTintPaint.color = biome.asphalt
            canvas.drawRect(roadLeft, 0f, roadRight, h, roadTintPaint)
        }

        if (engine.rainIntensity > 0.05f) {
            wetGlossPaint.color = (0x2438BDF8 and 0x00FFFFFF) or ((engine.rainIntensity * 38f).toInt() shl 24)
            canvas.drawRect(roadLeft, 0f, roadRight, h, wetGlossPaint)
        }

        // Subtle longitudinal lane tire-wear tracks
        val trackHalfW = engine.roadWidth * 0.055f
        for (laneOffset in HighwayEngine.LANE_OFFSETS) {
            val lcx = engine.roadCenterX + laneOffset * engine.roadWidth
            canvas.drawRect(lcx - trackHalfW, 0f, lcx + trackHalfW, h, trackWearPaint)
        }

        // Biome accent edge glow + crisp white edge strips
        roadTintPaint.color = (biome.accent and 0x00FFFFFF) or 0x3A000000
        canvas.drawRect(roadLeft, 0f, roadLeft + 14f, h, roadTintPaint)
        canvas.drawRect(roadRight - 14f, 0f, roadRight, h, roadTintPaint)
        canvas.drawRect(roadLeft + 4f, 0f, roadLeft + 9f, h, edgeLinePaint)
        canvas.drawRect(roadRight - 9f, 0f, roadRight - 4f, h, edgeLinePaint)

        // Scrolling forward speed chevrons on center lanes
        val chevPeriod = 480f
        val chevOffset = (engine.roadScrollPx % chevPeriod.toDouble()).toFloat()
        val chevW = engine.roadWidth * 0.045f
        var cy = -chevPeriod + chevOffset
        while (cy < h + 80f) {
            for (laneIdx in 1..2) {
                val cx = engine.roadCenterX + HighwayEngine.LANE_OFFSETS[laneIdx] * engine.roadWidth
                chevronPath.reset()
                chevronPath.moveTo(cx - chevW, cy + 16f)
                chevronPath.lineTo(cx, cy)
                chevronPath.lineTo(cx + chevW, cy + 16f)
                canvas.drawPath(chevronPath, chevronPaint)
            }
            cy += chevPeriod
        }

        // 5. Dashed Lane Dividers
        val dashH = 56f
        val dashPeriod = 128f
        val dashOffset = (engine.roadScrollPx % dashPeriod.toDouble()).toFloat()
        val dividerRatios = floatArrayOf(-0.24f, 0f, 0.24f)
        for (ratio in dividerRatios) {
            val lx = engine.roadCenterX + ratio * engine.roadWidth - 3.5f
            var dy = -dashPeriod + dashOffset
            while (dy < h + dashH) {
                canvas.drawRect(lx, dy, lx + 7f, dy + dashH, lanePaint)
                dy += dashPeriod
            }
        }

        // 6. Tire Skid Marks
        for (sk in engine.skidPool) {
            if (!sk.active) continue
            val alpha = ((sk.life / 0.45f) * 115f).toInt().coerceIn(0, 115)
            skidPaint.color = (alpha shl 24) or 0x0B0F17
            canvas.drawLine(sk.xLeft, sk.y, sk.xLeft, sk.y + 18f, skidPaint)
            canvas.drawLine(sk.xRight, sk.y, sk.xRight, sk.y + 18f, skidPaint)
        }

        // 7. Coins (composited star-coin.gif frames + golden glow)
        val coinAnim = assetCache.getAnimation("star-coin.gif")
        val coinSize = engine.roadWidth * 0.088f
        for (c in engine.coinPool) {
            if (!c.active) continue
            val cx = engine.roadCenterX + c.normX * engine.roadWidth
            underglowPaint.color = 0x33FACC15
            canvas.drawCircle(cx, c.y, coinSize * 0.56f, underglowPaint)
            val bmp = coinAnim?.frameAt(engine.elapsedMs)
            if (bmp != null) {
                drawRect.set(cx - coinSize * 0.5f, c.y - coinSize * 0.5f, cx + coinSize * 0.5f, c.y + coinSize * 0.5f)
                canvas.drawBitmap(bmp, null, drawRect, bitmapPaint)
            } else {
                particlePaint.color = 0xFFFACC15.toInt()
                canvas.drawCircle(cx, c.y, coinSize * 0.4f, particlePaint)
            }
        }

        // 8. Power-Ups (animated powerups/*.gif + pulsing energy ring)
        val puSize = engine.roadWidth * 0.114f
        for (p in engine.powerUpPool) {
            if (!p.active) continue
            val px = engine.roadCenterX + p.normX * engine.roadWidth
            val accentRgb = p.type.accentColor.value.toInt() and 0x00FFFFFF
            underglowPaint.color = 0x2E000000 or accentRgb
            canvas.drawCircle(px, p.y, puSize * 0.66f, underglowPaint)
            auraPaint.color = 0xCC000000.toInt() or accentRgb
            auraPaint.strokeWidth = 4.5f
            val pulse = 1f + sin(engine.elapsedMs * 0.01f) * 0.08f
            canvas.drawCircle(px, p.y, puSize * 0.58f * pulse, auraPaint)

            val anim = assetCache.getAnimation(p.type.gifAsset)
            val bmp = anim?.frameAt(engine.elapsedMs)
            if (bmp != null) {
                drawRect.set(px - puSize * 0.5f, p.y - puSize * 0.5f, px + puSize * 0.5f, p.y + puSize * 0.5f)
                canvas.drawBitmap(bmp, null, drawRect, bitmapPaint)
            }
        }

        // 9. Traffic Obstacles (with forward headlights + red taillights / brake glow)
        for (car in engine.trafficPool) {
            if (!car.active) continue
            val spec = GameCatalog.obstacles[car.specIndex]
            val bmp = assetCache.getBitmap(spec.assetPath) ?: continue
            val cx = engine.roadCenterX + car.normX * engine.roadWidth
            val cw = engine.roadWidth * car.wScale
            val ch = cw * spec.aspectRatio

            drawHeadlightCone(canvas, cx - cw * 0.28f, car.y - ch * 0.44f, cw * 0.52f, ch * 0.55f, (42 * nightWeight).toInt(), 0xFEF9C3)
            drawHeadlightCone(canvas, cx + cw * 0.28f, car.y - ch * 0.44f, cw * 0.52f, ch * 0.55f, (42 * nightWeight).toInt(), 0xFEF9C3)

            shadowRect.set(cx - cw * 0.46f, car.y - ch * 0.44f + 10f, cx + cw * 0.46f, car.y + ch * 0.48f + 10f)
            canvas.drawOval(shadowRect, shadowPaint)

            drawRect.set(cx - cw * 0.5f, car.y - ch * 0.5f, cx + cw * 0.5f, car.y + ch * 0.5f)
            canvas.drawBitmap(bmp, null, drawRect, bitmapPaint)

            // Taillight & active braking glow
            val tailAlpha = if (car.isBraking) 185 else (75 * nightWeight).toInt()
            val tailR = if (car.isBraking) cw * 0.20f else cw * 0.12f
            brakePaint.color = (tailAlpha shl 24) or 0xEF4444
            canvas.drawCircle(cx - cw * 0.28f, car.y + ch * 0.46f, tailR, brakePaint)
            canvas.drawCircle(cx + cw * 0.28f, car.y + ch * 0.46f, tailR, brakePaint)
        }

        // 10. Player Car (underglow + headlights + exhaust flames + paint filter + powerup domes)
        drawPlayerCar(canvas, engine, nightWeight)

        // 11. Shockwave Rings & Particles
        for (r in engine.ringPool) {
            if (!r.active) continue
            val alpha = ((r.life / r.maxLife) * 210f).toInt().coerceIn(0, 210)
            auraPaint.color = (r.color and 0x00FFFFFF) or (alpha shl 24)
            auraPaint.strokeWidth = 6f * (r.life / r.maxLife).coerceIn(0.2f, 1f)
            canvas.drawCircle(r.x, r.y, r.radius, auraPaint)
        }

        for (p in engine.particlePool) {
            if (!p.active) continue
            val alpha = ((p.life / p.maxLife) * 255f).toInt().coerceIn(0, 255)
            particlePaint.color = (p.color and 0x00FFFFFF) or (alpha shl 24)
            canvas.drawCircle(p.x, p.y, p.size, particlePaint)
        }

        // 12. High-Speed Motion Lines (driven by roadScrollPx so velocity matches & freezes on pause)
        val nitroActive = engine.hasPowerUp(PowerUpType.NITRO)
        if (nitroActive || engine.speedRatio > 0.48f) {
            val lineAlpha = if (nitroActive) 115 else ((engine.speedRatio - 0.48f) * 190f).toInt().coerceIn(0, 88)
            speedLinePaint.color = (lineAlpha shl 24) or (if (nitroActive) 0x38BDF8 else 0xE0F2FE)
            val count = if (nitroActive) 14 else 7
            val streakMult = if (nitroActive) 2.1 else 1.45
            val span = (h + 220f).toDouble()
            for (i in 0 until count) {
                val lx = (w * ((i * 79 + 11) % 100) / 100f)
                val ly = (((engine.roadScrollPx * streakMult + i * 195.0) % span).toFloat()) - 150f
                canvas.drawLine(lx, ly, lx, ly + (if (nitroActive) 130f else 85f), speedLinePaint)
            }
        }

        // 13. Storm Rain + Lightning Flash
        if (engine.rainIntensity > 0.02f) {
            rainPaint.alpha = (engine.rainIntensity * 145f).toInt().coerceIn(0, 165)
            for (r in engine.rainPool) {
                canvas.drawLine(r.x, r.y, r.x - 6f, r.y + r.len, rainPaint)
            }
        }
        if (engine.lightningAlpha > 0.01f) {
            lightningPaint.color = ((engine.lightningAlpha * 255f).toInt().coerceIn(0, 90) shl 24) or 0xE0F2FE
            canvas.drawRect(0f, 0f, w, h, lightningPaint)
        }

        // 14. Floating Score & Combo Popups
        popupPaint.textSize = (engine.roadWidth * 0.050f).coerceIn(28f, 44f)
        for (pop in engine.popupPool) {
            if (!pop.active) continue
            val alpha = ((pop.life / 0.90f) * 255f).toInt().coerceIn(0, 255)
            popupPaint.color = (pop.color and 0x00FFFFFF) or (alpha shl 24)
            canvas.drawText(pop.text, pop.x, pop.y, popupPaint)
        }

        canvas.restore()
    }

    private fun drawHeadlightCone(canvas: Canvas, x: Float, y: Float, halfSpread: Float, length: Float, alpha: Int, rgb: Int) {
        if (alpha <= 4) return
        beamPaint.color = (alpha shl 24) or rgb
        beamPath.reset()
        beamPath.moveTo(x - 4f, y)
        beamPath.lineTo(x + 4f, y)
        beamPath.lineTo(x + halfSpread, y - length)
        beamPath.lineTo(x - halfSpread, y - length)
        beamPath.close()
        canvas.drawPath(beamPath, beamPaint)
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
            when (biome.kind) {
                "metro", "neon" -> {
                    sceneryPaint.color = biome.rock
                    drawRect.set(px - s.size * 0.85f, s.y - s.size * 0.7f, px + s.size * 0.85f, s.y + s.size * 0.7f)
                    canvas.drawRoundRect(drawRect, 6f, 6f, sceneryPaint)
                    sceneryDetailPaint.color = biome.accent
                    canvas.drawCircle(px, s.y, s.size * 0.25f, sceneryDetailPaint)
                }
                "volcano" -> {
                    sceneryPaint.color = biome.rock
                    canvas.drawCircle(px, s.y, s.size * 0.85f, sceneryPaint)
                    if (s.kind == 2) {
                        sceneryDetailPaint.color = 0xAAFB923C.toInt()
                        canvas.drawCircle(px, s.y, s.size * 0.42f, sceneryDetailPaint)
                    }
                }
                "coast", "arctic" -> {
                    sceneryPaint.color = if (s.kind == 0) biome.foliage else biome.rock
                    canvas.drawCircle(px, s.y, s.size * 0.9f, sceneryPaint)
                    sceneryDetailPaint.color = biome.accent
                    canvas.drawCircle(px + s.size * 0.18f, s.y - s.size * 0.18f, s.size * 0.35f, sceneryDetailPaint)
                }
                else -> {
                    if (s.kind == 0) {
                        sceneryPaint.color = biome.foliage
                        canvas.drawCircle(px, s.y, s.size, sceneryPaint)
                        sceneryDetailPaint.color = biome.accent
                        canvas.drawCircle(px - s.size * 0.2f, s.y - s.size * 0.2f, s.size * 0.35f, sceneryDetailPaint)
                    } else if (s.kind == 1) {
                        sceneryPaint.color = biome.rock
                        drawRect.set(px - s.size * 0.8f, s.y - s.size * 0.6f, px + s.size * 0.8f, s.y + s.size * 0.6f)
                        canvas.drawRoundRect(drawRect, 12f, 12f, sceneryPaint)
                    } else {
                        sceneryPaint.color = biome.accent
                        canvas.drawCircle(px, s.y, s.size * 0.52f, sceneryPaint)
                    }
                }
            }
        }
    }

    private fun drawPlayerCar(canvas: Canvas, engine: HighwayEngine, nightWeight: Float) {
        val bmp = assetCache.getBitmap(engine.selectedCar.assetPath) ?: return
        val px = engine.roadCenterX + engine.playerNormX * engine.roadWidth
        val py = engine.playerY
        val cw = engine.roadWidth * engine.selectedCar.wScale
        val ch = cw * engine.selectedCar.aspectRatio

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
        playerPaint.alpha = if (engine.invulnTimer > 0f && ((engine.elapsedMs / 80L) % 2L == 0L)) 125 else 255

        // Paint-matched neon underglow
        val underRgb = paintFinish.swatch.value.toInt() and 0x00FFFFFF
        underglowPaint.color = (0x36 shl 24) or underRgb
        shadowRect.set(px - cw * 0.62f, py - ch * 0.54f, px + cw * 0.62f, py + ch * 0.54f)
        canvas.drawOval(shadowRect, underglowPaint)

        // Shield energy dome
        if (engine.hasPowerUp(PowerUpType.SHIELD)) {
            auraPaint.color = 0xBB38BDF8.toInt()
            auraPaint.strokeWidth = 6f
            val r = max(cw, ch) * 0.64f + sin(engine.elapsedMs * 0.01f) * 5f
            canvas.drawCircle(px, py, r, auraPaint)
        }

        // Magnet field ring
        if (engine.hasPowerUp(PowerUpType.MAGNET)) {
            auraPaint.color = 0x99F43F5E.toInt()
            auraPaint.strokeWidth = 4f
            val r = max(cw, ch) * 0.72f + sin(engine.elapsedMs * 0.012f) * 6f
            canvas.drawCircle(px, py, r, auraPaint)
        }

        canvas.save()
        canvas.rotate(engine.playerTiltDeg, px, py)

        // Dual forward headlight beams
        val beamAlpha = (56 + 44 * nightWeight).toInt().coerceIn(45, 110)
        val beamLen = ch * (0.85f + engine.speedRatio * 0.35f)
        drawHeadlightCone(canvas, px - cw * 0.28f, py - ch * 0.45f, cw * 0.62f, beamLen, beamAlpha, 0xE0F2FE)
        drawHeadlightCone(canvas, px + cw * 0.28f, py - ch * 0.45f, cw * 0.62f, beamLen, beamAlpha, 0xE0F2FE)

        // Twin exhaust flames (roaring cyan during Nitro)
        val nitroActive = engine.hasPowerUp(PowerUpType.NITRO)
        val flameLen = ch * (if (nitroActive) 0.42f else 0.14f) + sin(engine.elapsedMs * 0.05f) * 8f
        if (flameLen > 4f) {
            brakePaint.color = if (nitroActive) 0xCC22D3EE.toInt() else 0x88FB923C.toInt()
            drawRect.set(px - cw * 0.20f, py + ch * 0.46f, px - cw * 0.06f, py + ch * 0.46f + flameLen)
            canvas.drawOval(drawRect, brakePaint)
            drawRect.set(px + cw * 0.06f, py + ch * 0.46f, px + cw * 0.20f, py + ch * 0.46f + flameLen)
            canvas.drawOval(drawRect, brakePaint)
        }

        // Ground shadow + car sprite
        shadowRect.set(px - cw * 0.46f, py - ch * 0.44f + 12f, px + cw * 0.46f, py + ch * 0.48f + 12f)
        canvas.drawOval(shadowRect, shadowPaint)

        drawRect.set(px - cw * 0.5f, py - ch * 0.5f, px + cw * 0.5f, py + ch * 0.5f)
        canvas.drawBitmap(bmp, null, drawRect, playerPaint)
        canvas.restore()
    }
}
