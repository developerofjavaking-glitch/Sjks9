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
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-allocation 60+ FPS highway racing simulation using pre-allocated entity pools.
 */
class HighwayEngine(
    private val soundEngine: SoundEngine
) {
    companion object {
        val LANE_OFFSETS = floatArrayOf(-0.36f, -0.12f, 0.12f, 0.36f)
        const val MAX_TRAFFIC = 14
        const val MAX_COINS = 24
        const val MAX_POWERUPS = 4
        const val MAX_PARTICLES = 96
        const val MAX_POPUPS = 10
        const val MAX_SCENERY = 26
        const val MAX_RAIN = 70
    }

    class TrafficCar {
        var active = false
        var specIndex = 0
        var lane = 0
        var normX = 0f
        var y = 0f
        var speedRatio = 0.45f
        var wScale = 0.132f
        var hitCooldown = 0f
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
        var speed = 1300f
    }

    val trafficPool = Array(MAX_TRAFFIC) { TrafficCar() }
    val coinPool = Array(MAX_COINS) { CoinItem() }
    val powerUpPool = Array(MAX_POWERUPS) { PowerUpItem() }
    val particlePool = Array(MAX_PARTICLES) { Particle() }
    val popupPool = Array(MAX_POPUPS) { PopupText() }
    val sceneryPool = Array(MAX_SCENERY) { SceneryProp() }
    val rainPool = Array(MAX_RAIN) { RainDrop() }

    private val powerTimers = HashMap<PowerUpType, Float>(5)
    private val collectedPowerUpsThisRace = HashSet<String>(5)
    private val unlockedDuringRace = HashSet<String>(10)

    // Viewport dimensions (updated smoothly on layout)
    var viewWidth = 1080f
        private set
    var viewHeight = 2200f
        private set
    var roadCenterX = 540f
        private set
    var roadWidth = 760f
        private set

    // Active car & appearance
    var selectedCar: PlayerCarSpec = GameCatalog.playerCars.first()
        private set
    var selectedPaint: PaintFinish = GameCatalog.paintFinishes.first()
        private set
    var difficulty: Difficulty = Difficulty.NORMAL
        private set

    // Player state
    var playerNormX = LANE_OFFSETS[1]
        private set
    var playerVx = 0f
        private set
    var playerTiltDeg = 0f
        private set
    var playerY = 1700f
        private set

    // Steering input
    @Volatile var steerDir = 0f // -1 left, 0 neutral, +1 right
    @Volatile var dragTargetNormX: Float? = null

    // Race state
    var isPlaying = false
        private set
    var isPaused = false
        private set
    var elapsedMs = 0L
        private set
    var roadScrollPx = 0f
        private set
    var score = 0f
        private set
    var distanceM = 0f
        private set
    var raceCoins = 0
        private set
    var smashes = 0
        private set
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
    var shakeTimer = 0f
        private set
    var invulnTimer = 0f
        private set
    var speedPxPerSec = 540f
        private set
    private var statusBanner: String? = null
    private var statusBannerTimer = 0f

    private var trafficSpawnTimer = 0.8f
    private var coinSpawnTimer = 1.1f
    private var powerUpSpawnTimer = 5.5f
    private var nitroExhaustTimer = 0f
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
            s.xOffset = 0.16f + Random.nextFloat() * 0.82f
            s.y = (i.toFloat() / MAX_SCENERY) * (viewHeight + 240f) - 120f
            s.size = 18f + Random.nextFloat() * 26f
            s.kind = Random.nextInt(3)
        }
        for (r in rainPool) {
            r.x = Random.nextFloat() * viewWidth
            r.y = Random.nextFloat() * viewHeight
            r.len = 22f + Random.nextFloat() * 26f
            r.speed = 1250f + Random.nextFloat() * 550f
        }
    }

    fun startNewRace() {
        isPlaying = true
        isPaused = false
        score = 0f
        distanceM = 0f
        raceCoins = 0
        smashes = 0
        level = 1
        maxLevelReached = 1
        currentBiome = GameCatalog.biomes[0]
        isRaining = false
        rainIntensity = 0f
        shakeTimer = 0f
        invulnTimer = 0f
        playerNormX = LANE_OFFSETS[1]
        playerVx = 0f
        playerTiltDeg = 0f
        steerDir = 0f
        dragTargetNormX = null
        trafficSpawnTimer = 0.5f
        coinSpawnTimer = 0.8f
        powerUpSpawnTimer = 5.0f
        statusBanner = "LEVEL 1 • ${currentBiome.name.uppercase()}"
        statusBannerTimer = 2.0f

        powerTimers.clear()
        collectedPowerUpsThisRace.clear()
        unlockedDuringRace.clear()

        for (c in trafficPool) c.active = false
        for (c in coinPool) c.active = false
        for (p in powerUpPool) p.active = false
        for (p in particlePool) p.active = false
        for (p in popupPool) p.active = false
    }

    fun setPaused(paused: Boolean) {
        isPaused = paused
        soundEngine.setRacePaused(paused)
    }

    fun stopToMenu() {
        isPlaying = false
        isPaused = false
        steerDir = 0f
        dragTargetNormX = null
        powerTimers.clear()
        for (c in trafficPool) c.active = false
        for (c in coinPool) c.active = false
        for (p in powerUpPool) p.active = false
    }

    fun hasPowerUp(type: PowerUpType): Boolean = (powerTimers[type] ?: 0f) > 0f

    fun getPowerRemaining(type: PowerUpType): Float = powerTimers[type] ?: 0f

    /**
     * Advances simulation by dtSec. Returns a RaceSummary ONLY on the exact frame the player crashes.
     */
    fun step(dtSecRaw: Float, progress: PlayerProgress, onAwardLive: (AwardDef) -> Unit): RaceSummary? {
        val dt = dtSecRaw.coerceIn(0.001f, 0.05f)
        elapsedMs += (dt * 1000f).toLong()

        if (!isPlaying) {
            // Attract mode: gentle highway cruise on Home screen
            val cruiseSpeed = viewHeight * 0.34f
            speedPxPerSec = cruiseSpeed
            roadScrollPx += cruiseSpeed * dt
            playerNormX = sin(elapsedMs * 0.0009f) * 0.16f
            playerTiltDeg = sin(elapsedMs * 0.0009f + 1.2f) * 3.5f
            updateScenery(cruiseSpeed, dt)
            return null
        }

        if (isPaused) return null

        // Tick timers
        if (shakeTimer > 0f) shakeTimer = max(0f, shakeTimer - dt)
        if (invulnTimer > 0f) invulnTimer = max(0f, invulnTimer - dt)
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

        // Speed curve
        val carSpeedFactor = 0.94f + selectedCar.speedRating * 0.015f
        val levelSpeedScale = 1f + (level - 1) * 0.11f
        val baseSpeed = viewHeight * 0.44f * difficulty.speedMult * carSpeedFactor * levelSpeedScale
        val targetSpeed = when {
            nitroActive -> baseSpeed * (1.58f + selectedCar.nitroRating * 0.02f)
            slowActive -> baseSpeed * 0.64f
            else -> baseSpeed
        }
        speedPxPerSec += (targetSpeed - speedPxPerSec) * min(1f, dt * 6f)
        roadScrollPx += speedPxPerSec * dt

        // Update distance, score, level & biome
        val metersStep = (speedPxPerSec / max(1f, viewHeight)) * 58f * dt
        distanceM += metersStep
        val scoreGain = metersStep * 0.45f * difficulty.scoreMult * (if (doubleActive) 2f else 1f)
        score += scoreGain

        val newLevel = 1 + (distanceM / 320f).toInt()
        if (newLevel > level) {
            level = newLevel
            if (level > maxLevelReached) maxLevelReached = level
            currentBiome = GameCatalog.biomes[(level - 1) % GameCatalog.biomes.size]
            isRaining = level >= 3 && (level % 2 == 1)
            statusBanner = if (isRaining) {
                "LEVEL $level • ${currentBiome.name.uppercase()} • RAIN"
            } else {
                "LEVEL $level • ${currentBiome.name.uppercase()}"
            }
            statusBannerTimer = 2.4f
        }

        val targetRain = if (isRaining) 1f else 0f
        rainIntensity += (targetRain - rainIntensity) * min(1f, dt * 2f)

        soundEngine.updateEngineSpeed((speedPxPerSec / max(1f, viewHeight * 0.9f)), nitroActive)

        // Smooth steering
        val handling = 1.9f + selectedCar.handlingRating * 0.14f
        val dragTarget = dragTargetNormX
        if (dragTarget != null) {
            val diff = (dragTarget - playerNormX).coerceIn(-0.5f, 0.5f)
            playerVx = diff * handling * 6.5f
        } else {
            val targetVx = steerDir * handling * 0.95f
            playerVx += (targetVx - playerVx) * min(1f, dt * 13f)
        }
        playerNormX = (playerNormX + playerVx * dt).coerceIn(-0.41f, 0.41f)
        if (abs(playerNormX) >= 0.409f && dragTarget == null) {
            playerVx *= 0.25f
        }
        val targetTilt = (playerVx * 7.5f).coerceIn(-12f, 12f)
        playerTiltDeg += (targetTilt - playerTiltDeg) * min(1f, dt * 14f)

        // Nitro exhaust particles
        if (nitroActive) {
            nitroExhaustTimer -= dt
            if (nitroExhaustTimer <= 0f) {
                nitroExhaustTimer = 0.025f
                val px = roadCenterX + playerNormX * roadWidth
                val py = playerY + roadWidth * selectedCar.wScale * 0.92f
                spawnParticle(px + (Random.nextFloat() - 0.5f) * 20f, py, (Random.nextFloat() - 0.5f) * 60f, 380f, 0.22f, 10f, 0xFFFB923C.toInt())
                spawnParticle(px + (Random.nextFloat() - 0.5f) * 14f, py, (Random.nextFloat() - 0.5f) * 40f, 440f, 0.18f, 7f, 0xFF38BDF8.toInt())
            }
        }

        // Spawners
        trafficSpawnTimer -= dt
        if (trafficSpawnTimer <= 0f) {
            spawnTrafficCar()
            val minGap = (0.48f * difficulty.gapMult / (1f + (level - 1) * 0.08f)).coerceIn(0.24f, 0.85f)
            trafficSpawnTimer = minGap + Random.nextFloat() * 0.42f
        }

        coinSpawnTimer -= dt
        if (coinSpawnTimer <= 0f) {
            spawnCoinArc()
            coinSpawnTimer = 1.45f + Random.nextFloat() * 1.1f
        }

        powerUpSpawnTimer -= dt
        if (powerUpSpawnTimer <= 0f) {
            spawnPowerUp()
            powerUpSpawnTimer = 6.5f + Random.nextFloat() * 4.5f
        }

        // Update scenery, rain, particles, popups
        updateScenery(speedPxPerSec, dt)
        if (rainIntensity > 0.02f) {
            for (r in rainPool) {
                r.y += (r.speed + speedPxPerSec * 0.35f) * dt
                r.x -= 180f * dt
                if (r.y > viewHeight + 40f || r.x < -30f) {
                    r.x = Random.nextFloat() * (viewWidth + 140f)
                    r.y = -40f - Random.nextFloat() * 120f
                }
            }
        }
        updateParticlesAndPopups(dt)

        // Player hitbox
        val pX = roadCenterX + playerNormX * roadWidth
        val pW = roadWidth * selectedCar.wScale
        val pH = pW * 1.92f
        val pHitW = pW * 0.72f
        val pHitH = pH * 0.78f

        // Update coins & magnet pull
        val coinRadius = roadWidth * 0.045f
        for (c in coinPool) {
            if (!c.active) continue
            c.y += speedPxPerSec * dt
            if (magnetActive) {
                val cx = roadCenterX + c.normX * roadWidth
                val dx = pX - cx
                val dy = playerY - c.y
                val distSq = dx * dx + dy * dy
                val magRange = roadWidth * 0.72f
                if (distSq < magRange * magRange && distSq > 1f) {
                    val dist = kotlin.math.sqrt(distSq)
                    val pull = 920f * dt
                    c.normX += ((dx / dist) * pull) / max(1f, roadWidth)
                    c.y += (dy / dist) * pull
                }
            }
            val cx = roadCenterX + c.normX * roadWidth
            if (abs(cx - pX) < (pHitW * 0.5f + coinRadius) && abs(c.y - playerY) < (pHitH * 0.5f + coinRadius)) {
                c.active = false
                raceCoins += 1
                val pts = if (doubleActive) 10 else 5
                score += pts
                soundEngine.playCollect(false)
                spawnBurst(cx, c.y, 0xFFFACC15.toInt(), 8)
                spawnPopup("+$pts", cx, c.y - 16f, 0xFFFACC15.toInt())
            } else if (c.y > viewHeight + 90f) {
                c.active = false
            }
        }

        // Update power-ups
        val puRadius = roadWidth * 0.056f
        for (p in powerUpPool) {
            if (!p.active) continue
            p.y += speedPxPerSec * 0.92f * dt
            val px = roadCenterX + p.normX * roadWidth
            if (abs(px - pX) < (pHitW * 0.5f + puRadius) && abs(p.y - playerY) < (pHitH * 0.5f + puRadius)) {
                p.active = false
                powerTimers[p.type] = p.type.durationSec
                collectedPowerUpsThisRace.add(p.type.id)
                soundEngine.playCollect(true)
                spawnBurst(px, p.y, p.type.accentColor.value.toInt(), 14)
                spawnPopup(p.type.label.uppercase(), px, p.y - 20f, 0xFF38BDF8.toInt())
                score += if (doubleActive) 20f else 10f
            } else if (p.y > viewHeight + 90f) {
                p.active = false
            }
        }

        // Update traffic & check collisions
        for (car in trafficPool) {
            if (!car.active) continue
            if (car.hitCooldown > 0f) car.hitCooldown -= dt

            val relSpeed = speedPxPerSec * (1f - car.speedRatio * (if (slowActive) 0.55f else 1f))
            car.y += max(viewHeight * 0.16f, relSpeed) * dt
            if (car.y > viewHeight + 240f) {
                car.active = false
                continue
            }

            if (car.hitCooldown > 0f) continue
            val cx = roadCenterX + car.normX * roadWidth
            val cW = roadWidth * car.wScale
            val cH = cW * 1.92f
            val overlapX = abs(cx - pX) < (pHitW + cW * 0.72f) * 0.5f
            val overlapY = abs(car.y - playerY) < (pHitH + cH * 0.78f) * 0.5f

            if (overlapX && overlapY) {
                if (nitroActive) {
                    car.active = false
                    smashes += 1
                    val bonus = if (doubleActive) 50 else 25
                    score += bonus
                    shakeTimer = 0.18f
                    soundEngine.playCrash(true)
                    spawnBurst(cx, car.y, 0xFFF97316.toInt(), 18)
                    spawnPopup("SMASH! +$bonus", cx, car.y - 20f, 0xFFFB923C.toInt())
                } else if (hasPowerUp(PowerUpType.SHIELD)) {
                    powerTimers.remove(PowerUpType.SHIELD)
                    invulnTimer = 1.2f
                    car.active = false
                    smashes += 1
                    val bonus = if (doubleActive) 40 else 20
                    score += bonus
                    shakeTimer = 0.25f
                    soundEngine.playCrash(true)
                    spawnBurst(cx, car.y, 0xFF38BDF8.toInt(), 20)
                    spawnPopup("SHIELD BLAST!", pX, playerY - 40f, 0xFF38BDF8.toInt())
                } else if (invulnTimer <= 0f) {
                    // Crash! Game Over
                    shakeTimer = 0.4f
                    soundEngine.playCrash(false)
                    spawnBurst(pX, playerY, 0xFFEF4444.toInt(), 26)
                    isPlaying = false
                    return buildRaceSummary(progress, onAwardLive)
                }
            }
        }

        checkLiveAwards(progress, onAwardLive)
        return null
    }

    private fun updateScenery(speed: Float, dt: Float) {
        for (s in sceneryPool) {
            s.y += speed * 0.96f * dt
            if (s.y > viewHeight + 120f) {
                s.y = -100f - Random.nextFloat() * 80f
                s.xOffset = 0.16f + Random.nextFloat() * 0.82f
                s.size = 18f + Random.nextFloat() * 26f
                s.kind = Random.nextInt(3)
            }
        }
    }

    private fun updateParticlesAndPopups(dt: Float) {
        for (p in particlePool) {
            if (!p.active) continue
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt
            if (p.life <= 0f) p.active = false
        }
        for (pop in popupPool) {
            if (!pop.active) continue
            pop.y -= 75f * dt
            pop.life -= dt
            if (pop.life <= 0f) pop.active = false
        }
    }

    private fun spawnTrafficCar() {
        val slot = trafficPool.firstOrNull { !it.active } ?: return
        val candidateLanes = IntArray(4)
        var candidateCount = 0
        for (lane in 0 until 4) {
            var blocked = false
            for (other in trafficPool) {
                if (other.active && other.lane == lane && other.y < viewHeight * 0.26f) {
                    blocked = true
                    break
                }
            }
            if (!blocked) {
                candidateLanes[candidateCount++] = lane
            }
        }
        if (candidateCount == 0) return

        // Ensure at least 1 other lane stays clear in the top spawn band so no impossible walls appear
        var occupiedTopLanes = 0
        for (lane in 0 until 4) {
            for (other in trafficPool) {
                if (other.active && other.lane == lane && other.y < viewHeight * 0.22f) {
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
        slot.y = -180f - Random.nextFloat() * 80f
        slot.wScale = obs.wScale
        slot.speedRatio = 0.34f + Random.nextFloat() * 0.26f
        slot.hitCooldown = 0f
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
            val speed = 120f + Random.nextFloat() * 340f
            spawnParticle(
                x, y,
                kotlin.math.cos(angle) * speed,
                kotlin.math.sin(angle) * speed,
                0.35f + Random.nextFloat() * 0.25f,
                5f + Random.nextFloat() * 6f,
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
        slot.life = 0.85f
        slot.color = color
    }

    private fun checkLiveAwards(progress: PlayerProgress, onAwardLive: (AwardDef) -> Unit) {
        fun unlockIf(id: String, cond: Boolean) {
            if (cond && !progress.unlockedAwardIds.contains(id) && unlockedDuringRace.add(id)) {
                GameCatalog.awards.find { it.id == id }?.let {
                    statusBanner = "AWARD: ${it.name.uppercase()}!"
                    statusBannerTimer = 2.4f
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
        val xp = max(10, finalScore / 3 + raceCoins * 2)
        val isNewBest = finalScore > progress.bestScore && finalScore > 0
        val newAwards = unlockedDuringRace.mapNotNull { id -> GameCatalog.awards.find { it.id == id } }
        return RaceSummary(
            score = finalScore,
            distanceM = finalDist,
            coinsEarned = raceCoins,
            xpEarned = xp,
            maxLevel = maxLevelReached,
            smashes = smashes,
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
        val levelPct = ((distanceM % 320f) / 320f).coerceIn(0f, 1f)
        val kmh = (speedPxPerSec / max(1f, viewHeight) * 280f).toInt().coerceIn(80, 420)
        return HudSnapshot(
            score = score.toInt(),
            distanceM = distanceM.toInt(),
            raceCoins = raceCoins,
            level = level,
            levelProgress = levelPct,
            biomeName = currentBiome.name,
            speedKmh = kmh,
            smashes = smashes,
            isRaining = isRaining,
            activePowerUps = activePu,
            statusBanner = statusBanner
        )
    }
}
