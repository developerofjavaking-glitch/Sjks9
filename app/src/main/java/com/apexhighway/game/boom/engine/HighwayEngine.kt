package com.apexhighway.game.boom.engine

import com.apexhighway.game.boom.audio.SoundEngine
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.AwardDef
import com.apexhighway.game.boom.model.Biome
import com.apexhighway.game.boom.model.Difficulty
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.HudSnapshot
import com.apexhighway.game.boom.model.ObstacleSpec
import com.apexhighway.game.boom.model.PaintFinish
import com.apexhighway.game.boom.model.PlayerCarSpec
import com.apexhighway.game.boom.model.PowerUpType
import com.apexhighway.game.boom.model.RaceSummary
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-allocation 60+ FPS highway simulation featuring realistic car-tier speed scaling,
 * anti-overlap traffic braking AI, near-miss combo system, skid marks, shockwaves, and live attract mode.
 */
class HighwayEngine(
    private val soundEngine: SoundEngine
) {
    companion object {
        val LANE_OFFSETS = floatArrayOf(-0.36f, -0.12f, 0.12f, 0.36f)
        const val MAX_TRAFFIC = 14
        const val MAX_COINS = 24
        const val MAX_POWERUPS = 4
        const val MAX_PARTICLES = 110
        const val MAX_POPUPS = 12
        const val MAX_RINGS = 8
        const val MAX_SKIDS = 38
        const val MAX_SCENERY = 28
        const val MAX_RAIN = 75
    }

    class TrafficCar {
        var active = false
        var specIndex = 0
        var lane = 0
        var normX = 0f
        var y = 0f
        var speedRatio = 0.45f
        var wScale = 0.132f
        var aspectRatio = 2.08f
        var isBraking = false
        var nearMissed = false
    }

    class CoinItem {
        var active = false
        var normX = 0f
        var y = 0f
    }

    class PowerUpItem {
        var active = false
        var type = PowerUpType.SHIELD
        var normX = 0f
        var y = 0f
    }

    class Particle {
        var active = false
        var x = 0f
        var y = 0f
        var vx = 0f
        var vy = 0f
        var life = 0f
        var maxLife = 0.5f
        var size = 4f
        var color = 0xFFFFFFFF.toInt()
    }

    class PopupText {
        var active = false
        var text = ""
        var x = 0f
        var y = 0f
        var life = 0f
        var color = 0xFFFFFFFF.toInt()
    }

    class ShockwaveRing {
        var active = false
        var x = 0f
        var y = 0f
        var radius = 10f
        var maxRadius = 200f
        var life = 0f
        var maxLife = 0.4f
        var color = 0xFFFFFFFF.toInt()
    }

    class SkidMark {
        var active = false
        var xLeft = 0f
        var xRight = 0f
        var y = 0f
        var life = 0f
    }

    class SceneryProp {
        var xSide = -1f
        var xOffset = 0.2f
        var y = 0f
        var size = 24f
        var kind = 0
    }

    class RainDrop {
        var x = 0f
        var y = 0f
        var len = 24f
        var speed = 1350f
    }

    val trafficPool = Array(MAX_TRAFFIC) { TrafficCar() }
    val coinPool = Array(MAX_COINS) { CoinItem() }
    val powerUpPool = Array(MAX_POWERUPS) { PowerUpItem() }
    val particlePool = Array(MAX_PARTICLES) { Particle() }
    val popupPool = Array(MAX_POPUPS) { PopupText() }
    val ringPool = Array(MAX_RINGS) { ShockwaveRing() }
    val skidPool = Array(MAX_SKIDS) { SkidMark() }
    val sceneryPool = Array(MAX_SCENERY) { SceneryProp() }
    val rainPool = Array(MAX_RAIN) { RainDrop() }

    private val powerTimers = HashMap<PowerUpType, Float>(5)
    private val collectedPowerUpsThisRace = HashSet<String>(5)
    private val unlockedDuringRace = HashSet<String>(10)

    var viewWidth = 1080f
        private set
    var viewHeight = 2200f
        private set
    var roadCenterX = 540f
        private set
    var roadWidth = 760f
        private set

    var selectedCar: PlayerCarSpec = GameCatalog.playerCars.first()
        private set
    var selectedPaint: PaintFinish = GameCatalog.paintFinishes.first()
        private set
    var difficulty: Difficulty = Difficulty.NORMAL
        private set

    var playerNormX = LANE_OFFSETS[1]
        private set
    var playerVx = 0f
        private set
    var playerTiltDeg = 0f
        private set
    var playerY = 1700f
        private set

    @Volatile var steerDir = 0f
    @Volatile var dragDeltaNormX = 0f
    @Volatile var dragActive = false

    var isPlaying = false
        private set
    var isPaused = false
        private set
    var elapsedMs = 0L
        private set
    var raceElapsedSec = 0f
        private set
    var roadScrollPx = 0.0
        private set
    var score = 0f
        private set
    var distanceM = 0f
        private set
    var raceCoins = 0
        private set
    var smashes = 0
        private set
    var nearMisses = 0
        private set
    var comboCount = 0
        private set
    private var comboTimer = 0f

    var level = 1
        private set
    var maxLevelReached = 1
        private set
    var currentBiome: Biome = GameCatalog.biomes.first()
        private set
    var isRaining = false
        private set
    var rainIntensity = 0f
        private set
    var lightningAlpha = 0f
        private set
    var shakeTimer = 0f
        private set
    var invulnTimer = 0f
        private set
    var speedPxPerSec = 650f
        private set
    var speedRatio = 0.35f
        private set

    private var statusBanner: String? = null
    private var statusBannerTimer = 0f
    private var trafficSpawnTimer = 0.7f
    private var coinSpawnTimer = 1.0f
    private var powerUpSpawnTimer = 5.0f
    private var nitroExhaustTimer = 0f
    private var skidSpawnTimer = 0f
    private var lightningCooldown = 5f
    private var attractSpawnTimer = 0.9f
    private var attractTargetNormX = LANE_OFFSETS[1]
    private var sceneryInitialized = false

    fun applyConfig(car: PlayerCarSpec, paint: PaintFinish, diff: Difficulty) {
        selectedCar = car
        selectedPaint = paint
        difficulty = diff
    }

    fun updateViewport(width: Float, height: Float) {
        if (width <= 1f || height <= 1f) return
        val sizeChanged = abs(viewWidth - width) > 2f || abs(viewHeight - height) > 2f
        viewWidth = width
        viewHeight = height
        roadCenterX = width * 0.5f
        roadWidth = min(width * 0.78f, height * 0.54f)
        playerY = height * 0.77f
        if (!sceneryInitialized || sizeChanged) {
            initSceneryAndRain()
            sceneryInitialized = true
        }
    }

    private fun initSceneryAndRain() {
        for (i in sceneryPool.indices) {
            val s = sceneryPool[i]
            s.xSide = if (i % 2 == 0) -1f else 1f
            s.xOffset = 0.14f + Random.nextFloat() * 0.82f
            s.y = (i.toFloat() / MAX_SCENERY) * (viewHeight + 240f) - 120f
            s.size = 20f + Random.nextFloat() * 26f
            s.kind = Random.nextInt(3)
        }
        for (r in rainPool) {
            r.x = Random.nextFloat() * viewWidth
            r.y = Random.nextFloat() * viewHeight
            r.len = 24f + Random.nextFloat() * 28f
            r.speed = 1350f + Random.nextFloat() * 550f
        }
    }

    fun startNewRace() {
        isPlaying = true
        isPaused = false
        raceElapsedSec = 0f
        score = 0f
        distanceM = 0f
        raceCoins = 0
        smashes = 0
        nearMisses = 0
        comboCount = 0
        comboTimer = 0f
        level = 1
        maxLevelReached = 1
        currentBiome = GameCatalog.biomes[0]
        isRaining = false
        rainIntensity = 0f
        lightningAlpha = 0f
        shakeTimer = 0f
        invulnTimer = 0f
        val speedUnit = max(viewHeight, roadWidth * 2.15f)
        speedPxPerSec = speedUnit * 0.28f
        speedRatio = ((speedPxPerSec / max(1f, speedUnit)) * 255f / 460f).coerceIn(0.16f, 1f)
        playerNormX = LANE_OFFSETS[1]
        playerVx = 0f
        playerTiltDeg = 0f
        steerDir = 0f
        dragDeltaNormX = 0f
        dragActive = false
        trafficSpawnTimer = 0.65f
        coinSpawnTimer = 0.85f
        powerUpSpawnTimer = 5.0f
        statusBanner = "LEVEL 1 • ${currentBiome.name.uppercase()}"
        statusBannerTimer = 2.0f

        powerTimers.clear()
        collectedPowerUpsThisRace.clear()
        unlockedDuringRace.clear()
        clearEntityPools()
    }

    private fun clearEntityPools() {
        for (c in trafficPool) c.active = false
        for (c in coinPool) c.active = false
        for (p in powerUpPool) p.active = false
        for (p in particlePool) p.active = false
        for (p in popupPool) p.active = false
        for (r in ringPool) r.active = false
        for (s in skidPool) s.active = false
    }

    fun setPaused(paused: Boolean) {
        isPaused = paused
        if (paused) {
            steerDir = 0f
            dragDeltaNormX = 0f
            dragActive = false
        }
        soundEngine.setRacePaused(paused)
    }

    fun stopToMenu() {
        isPlaying = false
        isPaused = false
        steerDir = 0f
        dragDeltaNormX = 0f
        dragActive = false
        powerTimers.clear()
        clearEntityPools()
    }

    fun hasPowerUp(type: PowerUpType): Boolean = (powerTimers[type] ?: 0f) > 0f

    fun step(dtSecRaw: Float, progress: PlayerProgress, onAwardLive: (AwardDef) -> Unit): RaceSummary? {
        val dt = dtSecRaw.coerceIn(0.001f, 0.05f)
        elapsedMs += (dt * 1000f).toLong()

        if (!isPlaying) {
            stepAttractMode(dt)
            return null
        }

        if (isPaused) return null

        raceElapsedSec += dt
        if (shakeTimer > 0f) shakeTimer = max(0f, shakeTimer - dt)
        if (invulnTimer > 0f) invulnTimer = max(0f, invulnTimer - dt)
        if (lightningAlpha > 0f) lightningAlpha = max(0f, lightningAlpha - dt * 2.4f)
        if (comboTimer > 0f) {
            comboTimer -= dt
            if (comboTimer <= 0f) comboCount = 0
        }
        if (statusBannerTimer > 0f) {
            statusBannerTimer -= dt
            if (statusBannerTimer <= 0f) statusBanner = null
        }

        val powerKeys = powerTimers.keys.toList()
        for (key in powerKeys) {
            val rem = (powerTimers[key] ?: 0f) - dt
            if (rem <= 0f) powerTimers.remove(key) else powerTimers[key] = rem
        }

        val nitroActive = hasPowerUp(PowerUpType.NITRO)
        val slowActive = hasPowerUp(PowerUpType.SLOW)
        val magnetActive = hasPowerUp(PowerUpType.MAGNET)
        val doubleActive = hasPowerUp(PowerUpType.DOUBLE)

        // Responsive, frame-rate independent speed curve tied to car stats, difficulty & capped level growth
        val speedUnit = max(1f, max(viewHeight, roadWidth * 2.15f))
        val launchRamp = min(1f, 0.48f + raceElapsedSec / 0.65f)
        val carSpeedFactor = 0.84f + selectedCar.speedRating * 0.036f
        val levelSpeedScale = min(1.58f, 1f + ln(1f + (level - 1) * 0.20f) * 0.44f)
        val baseSpeed = speedUnit * 0.52f * difficulty.speedMult * carSpeedFactor * levelSpeedScale * launchRamp

        val targetSpeed = when {
            nitroActive -> baseSpeed * (1.46f + selectedCar.nitroRating * 0.022f)
            slowActive -> baseSpeed * 0.85f
            else -> baseSpeed
        }
        val speedLerp = 1f - kotlin.math.exp(-6.5f * dt)
        speedPxPerSec += (targetSpeed - speedPxPerSec) * speedLerp
        val kmhFloat = (speedPxPerSec / speedUnit) * 255f
        speedRatio = (kmhFloat / 460f).coerceIn(0.16f, 1.0f)
        roadScrollPx += (speedPxPerSec * dt).toDouble()

        // Distance, score, level & biome
        val metersStep = (kmhFloat / 3.6f) * dt
        distanceM += metersStep
        score += metersStep * 0.42f * difficulty.scoreMult * (if (doubleActive) 2f else 1f)

        val newLevel = 1 + (distanceM / 500f).toInt()
        if (newLevel > level) {
            level = newLevel
            if (level > maxLevelReached) maxLevelReached = level
            currentBiome = GameCatalog.biomes[(level - 1) % GameCatalog.biomes.size]
            isRaining = level >= 3 && (level % 2 == 1)
            statusBanner = if (isRaining) {
                "LEVEL $level • ${currentBiome.name.uppercase()} • STORM"
            } else {
                "LEVEL $level • ${currentBiome.name.uppercase()}"
            }
            statusBannerTimer = 2.4f
        }

        val targetRain = if (isRaining) 1f else 0f
        rainIntensity += (targetRain - rainIntensity) * (1f - kotlin.math.exp(-2.2f * dt))
        if (isRaining) {
            lightningCooldown -= dt
            if (lightningCooldown <= 0f) {
                lightningCooldown = 4.5f + Random.nextFloat() * 6.5f
                lightningAlpha = 0.28f
            }
        }

        soundEngine.updateEngineSpeed(speedRatio, nitroActive)

        // Precision steering: relative finger drag OR smooth analog hold-sides
        val handling = 2.15f + selectedCar.handlingRating * 0.20f
        if (dragActive) {
            val delta = dragDeltaNormX
            dragDeltaNormX = 0f
            val prevNormX = playerNormX
            playerNormX = (playerNormX + delta * 1.18f).coerceIn(-0.41f, 0.41f)
            playerVx = ((playerNormX - prevNormX) / dt).coerceIn(-2.8f, 2.8f)
        } else {
            val targetVx = steerDir * handling * 0.88f
            playerVx += (targetVx - playerVx) * min(1f, dt * 15f)
            playerNormX = (playerNormX + playerVx * dt).coerceIn(-0.41f, 0.41f)
            if (abs(playerNormX) >= 0.409f) {
                playerVx *= 0.25f
            }
        }
        val targetTilt = (playerVx * 6.8f).coerceIn(-13f, 13f)
        playerTiltDeg += (targetTilt - playerTiltDeg) * min(1f, dt * 14f)

        // Tire skid marks on hard cornering
        if (abs(playerTiltDeg) > 7.5f) {
            skidSpawnTimer -= dt
            if (skidSpawnTimer <= 0f) {
                skidSpawnTimer = 0.028f
                val px = roadCenterX + playerNormX * roadWidth
                val halfWheelTrack = roadWidth * selectedCar.wScale * 0.34f
                val rearY = playerY + roadWidth * selectedCar.wScale * 0.68f
                spawnSkid(px - halfWheelTrack, px + halfWheelTrack, rearY)
            }
        }

        // Exhaust sparks & plasma jet particles
        nitroExhaustTimer -= dt
        val exhaustInterval = if (nitroActive) 0.020f else 0.065f
        if (nitroExhaustTimer <= 0f) {
            nitroExhaustTimer = exhaustInterval
            val px = roadCenterX + playerNormX * roadWidth
            val py = playerY + roadWidth * selectedCar.wScale * 0.94f
            if (nitroActive) {
                spawnParticle(px - 10f, py, (Random.nextFloat() - 0.5f) * 55f, 460f, 0.20f, 9f, 0xFF22D3EE.toInt())
                spawnParticle(px + 10f, py, (Random.nextFloat() - 0.5f) * 55f, 460f, 0.20f, 9f, 0xFFFB923C.toInt())
            } else {
                spawnParticle(px + (Random.nextFloat() - 0.5f) * 16f, py, (Random.nextFloat() - 0.5f) * 28f, 260f, 0.14f, 4.5f, 0x88F97316.toInt())
            }
        }

        // Spawners (paced consistently across Slow-Mo and high levels)
        val spawnTick = if (slowActive) dt * 0.55f else dt
        trafficSpawnTimer -= spawnTick
        if (trafficSpawnTimer <= 0f) {
            spawnTrafficCar()
            val minGap = (0.48f * difficulty.gapMult / (1f + (level - 1) * 0.045f)).coerceIn(0.28f, 0.84f)
            trafficSpawnTimer = minGap + Random.nextFloat() * 0.34f
        }

        coinSpawnTimer -= spawnTick
        if (coinSpawnTimer <= 0f) {
            spawnCoinArc()
            coinSpawnTimer = 1.35f + Random.nextFloat() * 1.0f
        }

        powerUpSpawnTimer -= dt
        if (powerUpSpawnTimer <= 0f) {
            spawnPowerUp()
            powerUpSpawnTimer = 6.2f + Random.nextFloat() * 4.2f
        }

        updateScenery(speedPxPerSec, dt)
        if (rainIntensity > 0.02f) {
            for (r in rainPool) {
                r.y += (r.speed + speedPxPerSec * 0.35f) * dt
                r.x -= 190f * dt
                if (r.y > viewHeight + 40f || r.x < -30f) {
                    r.x = Random.nextFloat() * (viewWidth + 140f)
                    r.y = -40f - Random.nextFloat() * 120f
                }
            }
        }
        updateVfxPools(speedPxPerSec, dt)

        // Player hitbox synced to rendered vehicle proportions
        val pX = roadCenterX + playerNormX * roadWidth
        val pW = roadWidth * selectedCar.wScale
        val pH = pW * selectedCar.aspectRatio
        val pHitW = pW * 0.78f
        val pHitH = pH * 0.88f

        // Coins & Magnet pull (swept vertical interval prevents high-speed tunneling)
        val coinRadius = roadWidth * 0.045f
        for (c in coinPool) {
            if (!c.active) continue
            val prevY = c.y
            c.y += speedPxPerSec * dt
            if (magnetActive) {
                val cx = roadCenterX + c.normX * roadWidth
                val dx = pX - cx
                val dy = playerY - c.y
                val distSq = dx * dx + dy * dy
                val magRange = roadWidth * 0.78f
                if (distSq < magRange * magRange && distSq > 1f) {
                    val dist = kotlin.math.sqrt(distSq)
                    val pull = 1050f * dt
                    c.normX += ((dx / dist) * pull) / max(1f, roadWidth)
                    c.y += (dy / dist) * pull
                }
            }
            val cx = roadCenterX + c.normX * roadWidth
            val segMinY = min(prevY, c.y)
            val segMaxY = max(prevY, c.y)
            val coinDy = when {
                playerY < segMinY -> segMinY - playerY
                playerY > segMaxY -> playerY - segMaxY
                else -> 0f
            }
            if (abs(cx - pX) < (pHitW * 0.5f + coinRadius) && coinDy < (pHitH * 0.5f + coinRadius)) {
                c.active = false
                raceCoins += 1
                val pts = if (doubleActive) 10 else 5
                score += pts
                soundEngine.playCollect(false)
                spawnBurst(cx, c.y, 0xFFFACC15.toInt(), 9)
                spawnPopup("+$pts", cx, c.y - 16f, 0xFFFACC15.toInt())
            } else if (c.y > viewHeight + 90f) {
                c.active = false
            }
        }

        // Power-ups (swept vertical interval prevents high-speed tunneling)
        val puRadius = roadWidth * 0.056f
        for (p in powerUpPool) {
            if (!p.active) continue
            val prevY = p.y
            p.y += speedPxPerSec * 0.90f * dt
            val px = roadCenterX + p.normX * roadWidth
            val segMinY = min(prevY, p.y)
            val segMaxY = max(prevY, p.y)
            val puDy = when {
                playerY < segMinY -> segMinY - playerY
                playerY > segMaxY -> playerY - segMaxY
                else -> 0f
            }
            if (abs(px - pX) < (pHitW * 0.5f + puRadius) && puDy < (pHitH * 0.5f + puRadius)) {
                p.active = false
                powerTimers[p.type] = p.type.durationSec
                collectedPowerUpsThisRace.add(p.type.id)
                soundEngine.playPowerUp(p.type == PowerUpType.NITRO)
                val accent = p.type.accentColor.value.toInt()
                spawnBurst(px, p.y, accent, 16)
                spawnRing(px, p.y, roadWidth * 0.24f, accent)
                spawnPopup(p.type.label.uppercase(), px, p.y - 24f, accent)
                score += if (doubleActive) 20f else 10f
            } else if (p.y > viewHeight + 90f) {
                p.active = false
            }
        }

        // Traffic movement with anti-overlap braking AI + swept superellipse collision + Near-Miss checks
        val slowMult = if (slowActive) 0.54f else 1f
        for (i in trafficPool.indices) {
            val car = trafficPool[i]
            if (!car.active) continue

            val prevY = car.y
            val cW = roadWidth * car.wScale
            val cH = cW * car.aspectRatio
            var relSpeed = speedPxPerSec * (1f - car.speedRatio) * slowMult
            relSpeed = max(speedUnit * 0.16f * slowMult, relSpeed)
            var nextY = prevY + relSpeed * dt

            // Check ahead car in same lane to prevent overlapping / stacking
            car.isBraking = false
            for (j in trafficPool.indices) {
                if (i == j) continue
                val ahead = trafficPool[j]
                if (!ahead.active || ahead.lane != car.lane) continue
                // Ahead on screen = larger Y (moving downward ahead of trailing car)
                if (ahead.y > prevY) {
                    val aheadH = roadWidth * ahead.wScale * ahead.aspectRatio
                    val minSep = (cH + aheadH) * 0.56f
                    if (ahead.y - nextY < minSep) {
                        nextY = max(prevY, ahead.y - minSep)
                        car.isBraking = true
                    }
                }
            }

            car.y = nextY
            if (car.y > viewHeight + 280f) {
                car.active = false
                continue
            }

            val cx = roadCenterX + car.normX * roadWidth
            val cHitW = cW * 0.78f
            val cHitH = cH * 0.88f
            val halfW = (pHitW + cHitW) * 0.5f
            val halfH = (pHitH + cHitH) * 0.5f

            val dx = abs(cx - pX)
            val segMinY = min(prevY, car.y)
            val segMaxY = max(prevY, car.y)
            val dy = when {
                playerY < segMinY -> segMinY - playerY
                playerY > segMaxY -> playerY - segMaxY
                else -> 0f
            }
            val nx = dx / max(1f, halfW)
            val ny = dy / max(1f, halfH)
            val collided = nx < 1f && ny < 1f && ((nx * nx * nx * nx) + (ny * ny * ny * ny) <= 1.0f)

            if (collided) {
                if (nitroActive) {
                    car.active = false
                    smashes += 1
                    val bonus = if (doubleActive) 50 else 25
                    score += bonus
                    shakeTimer = 0.18f
                    soundEngine.playCrash(true)
                    spawnBurst(cx, car.y, 0xFFF97316.toInt(), 22)
                    spawnRing(cx, car.y, roadWidth * 0.28f, 0xFFF97316.toInt())
                    spawnPopup("SMASH! +$bonus", cx, car.y - 22f, 0xFFFB923C.toInt())
                } else if (hasPowerUp(PowerUpType.SHIELD)) {
                    powerTimers.remove(PowerUpType.SHIELD)
                    invulnTimer = 1.35f
                    car.active = false
                    smashes += 1
                    val bonus = if (doubleActive) 40 else 20
                    score += bonus
                    shakeTimer = 0.26f
                    soundEngine.playCrash(true)
                    spawnBurst(cx, car.y, 0xFF38BDF8.toInt(), 24)
                    spawnRing(pX, playerY, roadWidth * 0.42f, 0xFF38BDF8.toInt())
                    spawnPopup("SHIELD BLAST!", pX, playerY - 42f, 0xFF38BDF8.toInt())
                } else if (invulnTimer <= 0f) {
                    shakeTimer = 0.42f
                    soundEngine.playCrash(false)
                    spawnBurst(pX, playerY, 0xFFEF4444.toInt(), 30)
                    spawnRing(pX, playerY, roadWidth * 0.45f, 0xFFEF4444.toInt())
                    isPlaying = false
                    return buildRaceSummary(progress, onAwardLive)
                }
            } else if (!car.nearMissed && !nitroActive && invulnTimer <= 0f && car.y >= playerY - cH * 0.15f) {
                val closeY = abs(car.y - playerY) < halfH + cH * 0.18f
                val closeX = dx < halfW + roadWidth * 0.055f
                if (closeY && closeX) {
                    car.nearMissed = true
                    nearMisses += 1
                    comboCount = min(10, comboCount + 1)
                    comboTimer = 2.6f
                    val bonus = 15 * comboCount * (if (doubleActive) 2 else 1)
                    score += bonus
                    soundEngine.playNearMiss(comboCount)
                    spawnBurst((cx + pX) * 0.5f, playerY, 0xFF22D3EE.toInt(), 8)
                    val label = if (comboCount > 1) "NEAR MISS x$comboCount! +$bonus" else "NEAR MISS! +$bonus"
                    spawnPopup(label, pX, playerY - 46f, 0xFF22D3EE.toInt())
                }
            }
        }

        checkLiveAwards(progress, onAwardLive)
        return null
    }

    private fun stepAttractMode(dt: Float) {
        val speedUnit = max(1f, max(viewHeight, roadWidth * 2.15f))
        val cruiseSpeed = speedUnit * 0.42f
        speedPxPerSec = cruiseSpeed
        speedRatio = ((cruiseSpeed / speedUnit) * 255f / 460f).coerceIn(0.16f, 1f)
        roadScrollPx += (cruiseSpeed * dt).toDouble()
        updateScenery(cruiseSpeed, dt)
        updateVfxPools(cruiseSpeed, dt)

        // Spawn gentle attract traffic & steer player smoothly to an open lane
        attractSpawnTimer -= dt
        if (attractSpawnTimer <= 0f) {
            spawnTrafficCar()
            attractSpawnTimer = 1.05f + Random.nextFloat() * 0.6f
        }

        for (i in trafficPool.indices) {
            val car = trafficPool[i]
            if (!car.active) continue
            val cH = roadWidth * car.wScale * car.aspectRatio
            var nextY = car.y + cruiseSpeed * (1f - car.speedRatio) * dt
            car.isBraking = false
            for (j in trafficPool.indices) {
                if (i == j) continue
                val ahead = trafficPool[j]
                if (!ahead.active || ahead.lane != car.lane) continue
                if (ahead.y > car.y) {
                    val aheadH = roadWidth * ahead.wScale * ahead.aspectRatio
                    val minSep = (cH + aheadH) * 0.56f
                    if (ahead.y - nextY < minSep) {
                        nextY = max(car.y, ahead.y - minSep)
                        car.isBraking = true
                    }
                }
            }
            car.y = nextY
            if (car.y > viewHeight + 280f) {
                car.active = false
            }
        }

        var bestLane = 1
        var bestClearance = -1f
        for (lane in 0 until 4) {
            var nearestY = Float.MAX_VALUE
            for (car in trafficPool) {
                if (car.active && car.lane == lane && car.y < playerY + 80f) {
                    val dist = playerY - car.y
                    if (dist > -100f && dist < nearestY) nearestY = dist
                }
            }
            if (nearestY > bestClearance) {
                bestClearance = nearestY
                bestLane = lane
            }
        }
        attractTargetNormX = LANE_OFFSETS[bestLane]
        val diff = attractTargetNormX - playerNormX
        playerVx = diff * 3.8f
        playerNormX += playerVx * dt
        playerTiltDeg = (playerVx * 6.5f).coerceIn(-9f, 9f)
    }

    private fun updateScenery(speed: Float, dt: Float) {
        for (s in sceneryPool) {
            s.y += speed * 0.96f * dt
            if (s.y > viewHeight + 120f) {
                s.y = -110f - Random.nextFloat() * 80f
                s.xOffset = 0.14f + Random.nextFloat() * 0.82f
                s.size = 20f + Random.nextFloat() * 26f
                s.kind = Random.nextInt(3)
            }
        }
    }

    private fun updateVfxPools(roadSpeed: Float, dt: Float) {
        for (p in particlePool) {
            if (!p.active) continue
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt
            if (p.life <= 0f) p.active = false
        }
        for (pop in popupPool) {
            if (!pop.active) continue
            pop.y -= 85f * dt
            pop.life -= dt
            if (pop.life <= 0f) pop.active = false
        }
        for (r in ringPool) {
            if (!r.active) continue
            r.life -= dt
            val prog = 1f - (r.life / r.maxLife).coerceIn(0f, 1f)
            r.radius = r.maxRadius * prog
            if (r.life <= 0f) r.active = false
        }
        for (s in skidPool) {
            if (!s.active) continue
            s.y += roadSpeed * dt
            s.life -= dt
            if (s.life <= 0f || s.y > viewHeight + 40f) s.active = false
        }
    }

    private fun spawnTrafficCar() {
        val slot = trafficPool.firstOrNull { !it.active } ?: return
        val candidateLanes = IntArray(4)
        var candidateCount = 0
        for (lane in 0 until 4) {
            var blocked = false
            for (other in trafficPool) {
                if (other.active && other.lane == lane && other.y < viewHeight * 0.34f) {
                    blocked = true
                    break
                }
            }
            if (!blocked) {
                candidateLanes[candidateCount++] = lane
            }
        }
        if (candidateCount == 0) return

        // Always keep at least 1 open escape lane in the top third of the highway
        var occupiedTopLanes = 0
        for (lane in 0 until 4) {
            for (other in trafficPool) {
                if (other.active && other.lane == lane && other.y < viewHeight * 0.34f) {
                    occupiedTopLanes++
                    break
                }
            }
        }
        if (occupiedTopLanes >= 3) return

        val chosenLane = candidateLanes[Random.nextInt(candidateCount)]
        val obsIndex = Random.nextInt(GameCatalog.obstacles.size)
        val obs: ObstacleSpec = GameCatalog.obstacles[obsIndex]

        slot.active = true
        slot.specIndex = obsIndex
        slot.lane = chosenLane
        slot.normX = LANE_OFFSETS[chosenLane]
        slot.y = -210f - Random.nextFloat() * 75f
        slot.wScale = obs.wScale
        slot.aspectRatio = obs.aspectRatio
        slot.speedRatio = when {
            obs.wScale >= 0.156f -> 0.24f + Random.nextFloat() * 0.14f
            obs.wScale >= 0.144f -> 0.30f + Random.nextFloat() * 0.16f
            else -> 0.36f + Random.nextFloat() * 0.18f
        }
        slot.isBraking = false
        slot.nearMissed = false
    }

    private fun spawnCoinArc() {
        val lane = Random.nextInt(4)
        val count = 3 + Random.nextInt(4)
        val startY = -120f
        val spacing = 74f
        for (i in 0 until count) {
            val slot = coinPool.firstOrNull { !it.active } ?: return
            slot.active = true
            slot.normX = LANE_OFFSETS[lane]
            slot.y = startY - i * spacing
        }
    }

    private fun spawnPowerUp() {
        val slot = powerUpPool.firstOrNull { !it.active } ?: return
        val lane = Random.nextInt(4)
        val types = PowerUpType.entries
        slot.active = true
        slot.type = types[Random.nextInt(types.size)]
        slot.normX = LANE_OFFSETS[lane]
        slot.y = -140f
    }

    private fun spawnBurst(x: Float, y: Float, color: Int, count: Int) {
        repeat(count) {
            val angle = Random.nextFloat() * 6.283f
            val speed = 130f + Random.nextFloat() * 360f
            spawnParticle(
                x, y,
                kotlin.math.cos(angle) * speed,
                kotlin.math.sin(angle) * speed,
                0.32f + Random.nextFloat() * 0.28f,
                4.5f + Random.nextFloat() * 6.5f,
                color
            )
        }
    }

    private fun spawnParticle(x: Float, y: Float, vx: Float, vy: Float, maxLife: Float, size: Float, color: Int) {
        val slot = particlePool.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.x = x
        slot.y = y
        slot.vx = vx
        slot.vy = vy
        slot.life = maxLife
        slot.maxLife = maxLife
        slot.size = size
        slot.color = color
    }

    private fun spawnPopup(text: String, x: Float, y: Float, color: Int) {
        val slot = popupPool.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.text = text
        slot.x = x
        slot.y = y
        slot.life = 0.90f
        slot.color = color
    }

    private fun spawnRing(x: Float, y: Float, maxRadius: Float, color: Int) {
        val slot = ringPool.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.x = x
        slot.y = y
        slot.radius = 12f
        slot.maxRadius = maxRadius
        slot.life = 0.42f
        slot.maxLife = 0.42f
        slot.color = color
    }

    private fun spawnSkid(xL: Float, xR: Float, y: Float) {
        val slot = skidPool.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.xLeft = xL
        slot.xRight = xR
        slot.y = y
        slot.life = 0.45f
    }

    private fun checkLiveAwards(progress: PlayerProgress, onAwardLive: (AwardDef) -> Unit) {
        fun unlockIf(id: String, cond: Boolean) {
            if (cond && !progress.unlockedAwardIds.contains(id) && unlockedDuringRace.add(id)) {
                GameCatalog.awards.find { it.id == id }?.let {
                    statusBanner = "AWARD UNLOCKED: ${it.name.uppercase()}!"
                    statusBannerTimer = 2.5f
                    soundEngine.playUnlock()
                    onAwardLive(it)
                }
            }
        }
        val intScore = score.toInt()
        val intDist = distanceM.toInt()
        val allPowerUps = (progress.everCollectedPowerUps + collectedPowerUpsThisRace).size >= PowerUpType.entries.size

        unlockIf("first", raceCoins >= 1)
        unlockIf("c10", raceCoins >= 10)
        unlockIf("c30", raceCoins >= 30)
        unlockIf("s100", intScore >= 100)
        unlockIf("s300", intScore >= 300)
        unlockIf("d1000", intDist >= 1000)
        unlockIf("lvl5", level >= 5)
        unlockIf("smash5", smashes >= 5)
        unlockIf("allpu", allPowerUps)
        unlockIf("rain", level >= 4 && isRaining)
    }

    private fun buildRaceSummary(progress: PlayerProgress, onAwardLive: (AwardDef) -> Unit): RaceSummary {
        checkLiveAwards(progress, onAwardLive)
        val finalScore = score.toInt()
        val finalDist = distanceM.toInt()
        val xp = max(12, finalScore / 3 + raceCoins * 2 + nearMisses * 3)
        val isNewBest = finalScore > progress.bestScore && finalScore > 0
        val newAwards = unlockedDuringRace.mapNotNull { id -> GameCatalog.awards.find { it.id == id } }
        return RaceSummary(
            score = finalScore,
            distanceM = finalDist,
            coinsEarned = raceCoins,
            xpEarned = xp,
            maxLevel = maxLevelReached,
            smashes = smashes,
            nearMisses = nearMisses,
            isNewBest = isNewBest,
            newlyUnlockedAwards = newAwards
        )
    }

    fun getCollectedPowerUpsSnapshot(): Set<String> = collectedPowerUpsThisRace.toSet()

    fun snapshotHud(): HudSnapshot {
        val activePu = HashMap<PowerUpType, Float>(powerTimers.size)
        for ((k, v) in powerTimers) {
            if (v > 0f) activePu[k] = v / k.durationSec
        }
        val levelPct = ((distanceM % 500f) / 500f).coerceIn(0f, 1f)
        val speedUnit = max(1f, max(viewHeight, roadWidth * 2.15f))
        val kmhFloat = (speedPxPerSec / speedUnit) * 255f
        val kmh = kmhFloat.toInt().coerceIn(80, 460)
        return HudSnapshot(
            score = score.toInt(),
            distanceM = distanceM.toInt(),
            raceCoins = raceCoins,
            level = level,
            levelProgress = levelPct,
            biomeName = currentBiome.name,
            speedKmh = kmh,
            speedRatio = (kmhFloat / 460f).coerceIn(0.16f, 1f),
            smashes = smashes,
            nearMisses = nearMisses,
            comboCount = comboCount,
            isRaining = isRaining,
            showControlHints = isPlaying && raceElapsedSec < 2.6f,
            activePowerUps = activePu,
            statusBanner = statusBanner
        )
    }
}
