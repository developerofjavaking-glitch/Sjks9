package com.apexhighway.game.boom.engine

import androidx.compose.ui.graphics.toArgb
import com.apexhighway.game.boom.audio.SoundEngine
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.AwardDef
import com.apexhighway.game.boom.model.BirdSkinSpec
import com.apexhighway.game.boom.model.Difficulty
import com.apexhighway.game.boom.model.FlappyMedal
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.model.HudSnapshot
import com.apexhighway.game.boom.model.PowerUpType
import com.apexhighway.game.boom.model.RunSummary
import com.apexhighway.game.boom.model.SkyStage
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Zero-allocation 60+ FPS native Flappy Bird simulation engine featuring
 * classic tap-to-flap physics, pipe scoring, rounded-hitbox collision,
 * dying tumble animation, collectibles, day-to-night sky progression, and AI attract mode.
 */
class FlappyEngine(
    private val soundEngine: SoundEngine
) {
    companion object {
        const val MAX_PIPES = 12
        const val MAX_COINS = 14
        const val MAX_POWERUPS = 3
        const val MAX_PARTICLES = 90
        const val MAX_POPUPS = 10
        const val MAX_CLOUDS = 6
        const val MAX_STARS = 36
    }

    class PipePair {
        var active = false
        var x = 0f
        var baseGapCenterY = 0f
        var gapCenterY = 0f
        var gapHeight = 200f
        var oscAmp = 0f
        var oscPhase = 0f
        var oscSpeed = 1.6f
        var passed = false
    }

    class CoinItem {
        var active = false
        var x = 0f
        var y = 0f
        var bobPhase = 0f
    }

    class PowerUpItem {
        var active = false
        var type = PowerUpType.SHIELD
        var x = 0f
        var y = 0f
        var bobPhase = 0f
    }

    class Particle {
        var active = false
        var x = 0f
        var y = 0f
        var vx = 0f
        var vy = 0f
        var life = 0f
        var maxLife = 0.5f
        var size = 5f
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

    class CloudProp {
        var x = 0f
        var y = 0f
        var scale = 1f
        var speedMult = 0.25f
    }

    class StarDot {
        var xNorm = 0f
        var yNorm = 0f
        var size = 3f
        var phase = 0f
    }

    val pipePool = Array(MAX_PIPES) { PipePair() }
    val coinPool = Array(MAX_COINS) { CoinItem() }
    val powerUpPool = Array(MAX_POWERUPS) { PowerUpItem() }
    val particlePool = Array(MAX_PARTICLES) { Particle() }
    val popupPool = Array(MAX_POPUPS) { PopupText() }
    val cloudPool = Array(MAX_CLOUDS) { CloudProp() }
    val starPool = Array(MAX_STARS) { StarDot() }

    private val powerTimers = HashMap<PowerUpType, Float>(4)
    private val unlockedDuringRun = HashSet<String>(10)

    var viewWidth = 1080f
        private set
    var viewHeight = 2200f
        private set
    var groundY = 1892f
        private set
    var birdX = 300f
        private set
    var birdY = 900f
        private set
    var birdWidth = 136f
        private set
    var birdHeight = 96f
        private set
    var pipeWidth = 190f
        private set
    var pipeHeight = 1520f
        private set

    var birdVelocityY = 0f
        private set
    var birdTiltDeg = 0f
        private set
    var wingFrameIndex = 0
        private set

    var selectedSkin: BirdSkinSpec = GameCatalog.birdSkins.first()
        private set
    var difficulty: Difficulty = Difficulty.NORMAL
        private set
    var powerUpsEnabled: Boolean = true
        private set

    var isPlaying = false
        private set
    var waitingFirstFlap = true
        private set
    var isDying = false
        private set
    var isPaused = false
        private set

    var elapsedMs = 0L
        private set
    var runElapsedSec = 0f
        private set
    var bgScrollPx = 0.0
        private set
    var groundScrollPx = 0.0
        private set

    var score = 0
        private set
    var runCoins = 0
        private set
    var currentSky: SkyStage = GameCatalog.skyStages.first()
        private set
    var flashAlpha = 0f
        private set
    var shakeTimer = 0f
        private set
    var invulnTimer = 0f
        private set

    private var statusBanner: String? = null
    private var statusBannerTimer = 0f
    private var wingTimer = 0f
    private var wingBoostTimer = 0f
    private var pipesSpawnedCount = 0
    private var lastGapCenterY = 0f
    private var dieSoundPlayed = false
    private var decorInitialized = false
    private var attractFlapCooldown = 0f

    fun applyConfig(skin: BirdSkinSpec, diff: Difficulty, allowPowerUps: Boolean) {
        selectedSkin = skin
        difficulty = diff
        powerUpsEnabled = allowPowerUps
    }

    fun updateViewport(width: Float, height: Float) {
        if (width <= 1f || height <= 1f) return
        val sizeChanged = abs(viewWidth - width) > 2f || abs(viewHeight - height) > 2f
        viewWidth = width
        viewHeight = height
        groundY = height * 0.86f
        birdWidth = min(width * 0.132f, groundY * 0.088f).coerceAtLeast(64f)
        birdHeight = birdWidth * (288f / 408f)
        birdX = min(width * 0.28f, groundY * 0.36f)
        pipeWidth = min(width * 0.185f, groundY * 0.125f).coerceAtLeast(92f)
        pipeHeight = pipeWidth * 8.0f

        if (!decorInitialized || sizeChanged) {
            initBackdropProps()
            decorInitialized = true
            if (!isPlaying) {
                birdY = groundY * 0.45f
            }
        }
    }

    private fun initBackdropProps() {
        for (i in cloudPool.indices) {
            val c = cloudPool[i]
            c.x = (i.toFloat() / MAX_CLOUDS) * (viewWidth + 240f)
            c.y = groundY * (0.12f + Random.nextFloat() * 0.36f)
            c.scale = 0.75f + Random.nextFloat() * 0.65f
            c.speedMult = 0.14f + Random.nextFloat() * 0.12f
        }
        for (s in starPool) {
            s.xNorm = Random.nextFloat()
            s.yNorm = 0.04f + Random.nextFloat() * 0.56f
            s.size = 2.5f + Random.nextFloat() * 3.5f
            s.phase = Random.nextFloat() * 6.283f
        }
    }

    fun startNewRun() {
        isPlaying = true
        waitingFirstFlap = true
        isDying = false
        isPaused = false
        dieSoundPlayed = false
        runElapsedSec = 0f
        score = 0
        runCoins = 0
        currentSky = GameCatalog.skyStages[0]
        flashAlpha = 0f
        shakeTimer = 0f
        invulnTimer = 0f
        birdY = groundY * 0.46f
        birdVelocityY = 0f
        birdTiltDeg = 0f
        wingFrameIndex = 0
        wingTimer = 0f
        wingBoostTimer = 0f
        pipesSpawnedCount = 0
        lastGapCenterY = groundY * 0.46f
        statusBanner = null
        statusBannerTimer = 0f

        powerTimers.clear()
        unlockedDuringRun.clear()
        clearEntityPools()
    }

    private fun clearEntityPools() {
        for (p in pipePool) p.active = false
        for (c in coinPool) c.active = false
        for (pu in powerUpPool) pu.active = false
        for (pt in particlePool) pt.active = false
        for (pop in popupPool) pop.active = false
    }

    fun setPaused(paused: Boolean) {
        isPaused = paused
        soundEngine.setGamePaused(paused)
    }

    fun stopToMenu() {
        isPlaying = false
        waitingFirstFlap = false
        isDying = false
        isPaused = false
        powerTimers.clear()
        clearEntityPools()
        birdY = groundY * 0.45f
        birdVelocityY = 0f
        birdTiltDeg = 0f
    }

    fun hasPowerUp(type: PowerUpType): Boolean = (powerTimers[type] ?: 0f) > 0f

    fun flap() {
        if (!isPlaying || isPaused || isDying) return
        if (waitingFirstFlap) {
            waitingFirstFlap = false
            spawnPipePair(viewWidth + pipeWidth * 0.25f)
        }
        // Crisp 60Hz-calibrated upward impulse matching flappy-bird-master (velocityY = -6 on 640px board)
        val flapVel = -groundY * 0.58f * sqrt(difficulty.gravityMult)
        birdVelocityY = flapVel
        birdTiltDeg = -25f
        wingBoostTimer = 0.22f
        soundEngine.playWing()

        // Crisp feather puff on flap
        repeat(4) {
            spawnParticle(
                birdX - birdWidth * 0.28f,
                birdY + birdHeight * 0.12f,
                -70f - Random.nextFloat() * 110f,
                60f + Random.nextFloat() * 130f,
                0.28f + Random.nextFloat() * 0.14f,
                5.5f + Random.nextFloat() * 3.5f,
                selectedSkin.trailColor
            )
        }
    }

    fun step(dtSecRaw: Float, progress: PlayerProgress, onAwardLive: (AwardDef) -> Unit): RunSummary? {
        val dt = dtSecRaw.coerceIn(0.001f, 0.05f)
        elapsedMs += (dt * 1000f).toLong()

        if (!isPlaying) {
            stepAttractMode(dt)
            return null
        }

        if (isPaused) return null

        if (flashAlpha > 0f) flashAlpha = max(0f, flashAlpha - dt * 3.6f)
        if (shakeTimer > 0f) shakeTimer = max(0f, shakeTimer - dt)
        if (invulnTimer > 0f) invulnTimer = max(0f, invulnTimer - dt)
        if (statusBannerTimer > 0f) {
            statusBannerTimer -= dt
            if (statusBannerTimer <= 0f) statusBanner = null
        }

        updateParticlesAndPopups(dt)

        // Dying tumble to the ground
        if (isDying) {
            val gravity = groundY * 2.85f
            birdVelocityY = min(groundY * 1.35f, birdVelocityY + gravity * dt)
            birdY += birdVelocityY * dt
            birdTiltDeg = min(90f, birdTiltDeg + 340f * dt)
            wingFrameIndex = 1

            val ry = birdHeight * 0.36f
            if (birdY + ry >= groundY) {
                birdY = groundY - ry
                isPlaying = false
                isDying = false
                return buildRunSummary(progress, onAwardLive)
            }
            return null
        }

        val pipeSpacingX = max(pipeWidth * 2.95f, min(viewWidth * 0.54f, groundY * 0.40f))
        val slowActive = hasPowerUp(PowerUpType.SLOW)
        val doubleActive = hasPowerUp(PowerUpType.DOUBLE)
        val scrollSpeed = pipeSpacingX * 0.68f * difficulty.speedMult * (if (slowActive) 0.62f else 1f)

        // Hover gently until the player's first tap
        if (waitingFirstFlap) {
            bgScrollPx += (scrollSpeed * 0.22f * dt).toDouble()
            groundScrollPx += (scrollSpeed * dt).toDouble()
            updateClouds(scrollSpeed, dt)
            birdY = groundY * 0.46f + sin(elapsedMs * 0.0055).toFloat() * birdHeight * 0.35f
            birdTiltDeg = sin(elapsedMs * 0.0055).toFloat() * 4f
            stepWingAnimation(dt, forceFast = true)
            return null
        }

        runElapsedSec += dt

        val powerKeys = powerTimers.keys.toList()
        for (key in powerKeys) {
            val rem = (powerTimers[key] ?: 0f) - dt
            if (rem <= 0f) powerTimers.remove(key) else powerTimers[key] = rem
        }

        // Scroll sky clouds, backdrop & ground
        bgScrollPx += (scrollSpeed * 0.22f * dt).toDouble()
        groundScrollPx += (scrollSpeed * dt).toDouble()
        updateClouds(scrollSpeed, dt)

        // Bird gravity & pitch physics (tuned to flappybird.js gravity = 0.4 @ 60Hz)
        val prevBirdY = birdY
        val gravity = groundY * 2.25f * difficulty.gravityMult
        val maxFall = groundY * 1.10f
        birdVelocityY = min(maxFall, birdVelocityY + gravity * dt)
        birdY += birdVelocityY * dt

        val rx = birdWidth * 0.35f
        val ry = birdHeight * 0.36f

        // Ceiling clamp
        if (birdY - ry < 0f) {
            birdY = ry
            if (birdVelocityY < 0f) birdVelocityY = 0f
        }

        // Smooth pitch angle: snappy upward tilt on flap, graceful nose-dive when falling
        if (birdVelocityY < 0f) {
            birdTiltDeg += (-25f - birdTiltDeg) * min(1f, dt * 16f)
        } else {
            val fallRatio = (birdVelocityY / maxFall).coerceIn(0f, 1f)
            val targetTilt = -12f + fallRatio * 88f
            birdTiltDeg += (targetTilt - birdTiltDeg) * min(1f, dt * 7.5f)
        }
        stepWingAnimation(dt, forceFast = wingBoostTimer > 0f || birdVelocityY < 0f)

        // Check ground collision
        if (birdY + ry >= groundY) {
            birdY = groundY - ry
            triggerCrash(hitGround = true)
            isPlaying = false
            isDying = false
            return buildRunSummary(progress, onAwardLive)
        }

        // Spawn next pipe when rightmost active pipe clears spacing
        var rightmostX = -1f
        for (p in pipePool) {
            if (p.active && p.x > rightmostX) rightmostX = p.x
        }
        if (rightmostX < viewWidth - pipeSpacingX) {
            spawnPipePair(max(viewWidth + pipeWidth * 0.4f, rightmostX + pipeSpacingX))
        }

        // Update pipes, scoring, and collision checks
        for (p in pipePool) {
            if (!p.active) continue
            p.x -= scrollSpeed * dt

            if (p.oscAmp > 0f) {
                p.oscPhase += p.oscSpeed * dt
                p.gapCenterY = p.baseGapCenterY + sin(p.oscPhase) * p.oscAmp
            }

            if (p.x + pipeWidth < -60f) {
                p.active = false
                continue
            }

            // Score point when bird center clears pipe center
            if (!p.passed && birdX > p.x + pipeWidth * 0.5f) {
                p.passed = true
                val pts = if (doubleActive) 2 else 1
                score += pts
                soundEngine.playPoint()
                updateSkyStage()
                spawnPopup("+$pts", birdX + birdWidth * 0.3f, birdY - birdHeight * 0.7f, 0xFFFFFFFF.toInt())
            }

            // Rounded hitbox collision vs top & bottom pipes (with vertical sweep)
            val topBottom = p.gapCenterY - p.gapHeight * 0.5f
            val bottomTop = p.gapCenterY + p.gapHeight * 0.5f
            val hitTop = circleIntersectsPipe(p.x, topBottom - pipeHeight, p.x + pipeWidth, topBottom, rx, ry, prevBirdY)
            val hitBottom = circleIntersectsPipe(p.x, bottomTop, p.x + pipeWidth, bottomTop + pipeHeight, rx, ry, prevBirdY)

            if ((hitTop || hitBottom) && invulnTimer <= 0f) {
                if (hasPowerUp(PowerUpType.SHIELD)) {
                    powerTimers.remove(PowerUpType.SHIELD)
                    invulnTimer = 1.15f
                    birdVelocityY = -groundY * 0.35f
                    birdY = p.gapCenterY.coerceIn(ry + 20f, groundY - ry - 20f)
                    shakeTimer = 0.22f
                    soundEngine.playHit()
                    spawnBurst(birdX, birdY, 0xFF38BDF8.toInt(), 20)
                    spawnPopup("SHIELD SAVED!", birdX, birdY - birdHeight, 0xFF38BDF8.toInt())
                } else {
                    triggerCrash(hitGround = false)
                    return null
                }
            }
        }

        // Update Coins
        val coinRadius = birdWidth * 0.34f
        for (c in coinPool) {
            if (!c.active) continue
            c.x -= scrollSpeed * dt
            c.bobPhase += 4.2f * dt
            val cy = c.y + sin(c.bobPhase) * (birdHeight * 0.14f)
            val dx = (c.x - birdX) / (rx + coinRadius)
            val dy = (cy - birdY) / (ry + coinRadius)
            if (dx * dx + dy * dy <= 1f) {
                c.active = false
                val amt = difficulty.coinMult
                runCoins += amt
                soundEngine.playCollect()
                spawnBurst(c.x, cy, 0xFFFACC15.toInt(), 12)
                spawnPopup("+$amt COIN", c.x, cy - 22f, 0xFFFACC15.toInt())
            } else if (c.x < -80f) {
                c.active = false
            }
        }

        // Update Power-Ups
        val puRadius = birdWidth * 0.40f
        for (pu in powerUpPool) {
            if (!pu.active) continue
            pu.x -= scrollSpeed * dt
            pu.bobPhase += 3.5f * dt
            val py = pu.y + sin(pu.bobPhase) * (birdHeight * 0.16f)
            val dx = (pu.x - birdX) / (rx + puRadius)
            val dy = (py - birdY) / (ry + puRadius)
            if (dx * dx + dy * dy <= 1f) {
                pu.active = false
                powerTimers[pu.type] = pu.type.durationSec
                soundEngine.playPowerUp()
                val accent = pu.type.accentColor.toArgb()
                spawnBurst(pu.x, py, accent, 16)
                spawnPopup(pu.type.label.uppercase(), pu.x, py - 24f, accent)
            } else if (pu.x < -80f) {
                pu.active = false
            }
        }

        checkLiveAwards(progress, onAwardLive)
        return null
    }

    private fun circleIntersectsPipe(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        rx: Float,
        ry: Float,
        prevBirdY: Float
    ): Boolean {
        if (birdX + rx < left || birdX - rx > right) return false
        val minY = min(prevBirdY, birdY)
        val maxY = max(prevBirdY, birdY)
        val clampedBirdY = when {
            top > maxY -> maxY
            bottom < minY -> minY
            else -> birdY.coerceIn(top, bottom)
        }
        val closestX = birdX.coerceIn(left, right)
        val closestY = clampedBirdY.coerceIn(top, bottom)
        val dx = (birdX - closestX) / max(1f, rx)
        val dy = (clampedBirdY - closestY) / max(1f, ry)
        return (dx * dx + dy * dy) <= 1.0f
    }

    private fun triggerCrash(hitGround: Boolean) {
        flashAlpha = 0.85f
        shakeTimer = 0.28f
        soundEngine.playHit()
        if (!hitGround && !dieSoundPlayed) {
            dieSoundPlayed = true
            isDying = true
            birdVelocityY = max(0f, birdVelocityY * 0.3f)
            soundEngine.playDie()
        }
        spawnBurst(birdX, birdY, selectedSkin.trailColor, 18)
        spawnBurst(birdX, birdY, 0xFFFFFFFF.toInt(), 8)
    }

    private fun updateSkyStage() {
        val targetIndex = when {
            score >= 30 -> 2
            score >= 15 -> 1
            else -> 0
        }
        val target = GameCatalog.skyStages[targetIndex]
        if (target.name != currentSky.name) {
            currentSky = target
            statusBanner = target.name.uppercase()
            statusBannerTimer = 2.2f
        }
    }

    private fun stepWingAnimation(dt: Float, forceFast: Boolean) {
        if (wingBoostTimer > 0f) wingBoostTimer = max(0f, wingBoostTimer - dt)
        if (!forceFast && birdVelocityY > groundY * 0.35f) {
            wingFrameIndex = 1 // Glide pose during steep dive
            return
        }
        wingTimer += dt
        val framePeriod = if (wingBoostTimer > 0f) 0.055f else 0.095f
        if (wingTimer >= framePeriod) {
            wingTimer -= framePeriod
            wingFrameIndex = (wingFrameIndex + 1) % GameCatalog.birdFrames.size
        }
    }

    private fun stepAttractMode(dt: Float) {
        val pipeSpacingX = max(pipeWidth * 3.15f, min(viewWidth * 0.58f, groundY * 0.42f))
        val scrollSpeed = pipeSpacingX * 0.62f
        bgScrollPx += (scrollSpeed * 0.22f * dt).toDouble()
        groundScrollPx += (scrollSpeed * dt).toDouble()
        updateClouds(scrollSpeed, dt)
        updateParticlesAndPopups(dt)

        var rightmostX = -1f
        for (p in pipePool) {
            if (p.active) {
                p.x -= scrollSpeed * dt
                if (p.x > rightmostX) rightmostX = p.x
                if (p.x + pipeWidth < -60f) p.active = false
            }
        }
        if (rightmostX < viewWidth - pipeSpacingX) {
            spawnPipePair(max(viewWidth * 0.65f, rightmostX + pipeSpacingX), attract = true)
        }

        // Gentle AI pilot aiming for the upcoming pipe gap
        var targetY = groundY * 0.46f
        var bestDx = Float.MAX_VALUE
        for (p in pipePool) {
            if (p.active && p.x + pipeWidth > birdX - birdWidth * 0.4f) {
                val dx = (p.x + pipeWidth * 0.5f) - birdX
                if (dx < bestDx) {
                    bestDx = dx
                    targetY = p.gapCenterY + birdHeight * 0.15f
                }
            }
        }

        val gravity = groundY * 2.1f
        attractFlapCooldown = max(0f, attractFlapCooldown - dt)
        birdVelocityY = min(groundY * 0.85f, birdVelocityY + gravity * dt)
        if ((birdY > targetY && birdVelocityY > -groundY * 0.1f && attractFlapCooldown <= 0f) || birdY > groundY * 0.78f) {
            birdVelocityY = -groundY * 0.56f
            attractFlapCooldown = 0.22f
            wingBoostTimer = 0.20f
        }
        birdY = (birdY + birdVelocityY * dt).coerceIn(birdHeight, groundY - birdHeight * 0.6f)
        val targetTilt = (birdVelocityY / (groundY * 0.85f) * 45f).coerceIn(-22f, 45f)
        birdTiltDeg += (targetTilt - birdTiltDeg) * min(1f, dt * 10f)
        stepWingAnimation(dt, forceFast = wingBoostTimer > 0f)
    }

    private fun updateClouds(scrollSpeed: Float, dt: Float) {
        for (c in cloudPool) {
            c.x -= scrollSpeed * c.speedMult * dt
            if (c.x < -220f) {
                c.x = viewWidth + 160f + Random.nextFloat() * 140f
                c.y = groundY * (0.10f + Random.nextFloat() * 0.38f)
            }
        }
    }

    private fun updateParticlesAndPopups(dt: Float) {
        for (pt in particlePool) {
            if (!pt.active) continue
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            pt.vy += 420f * dt
            pt.life -= dt
            if (pt.life <= 0f) pt.active = false
        }
        for (pop in popupPool) {
            if (!pop.active) continue
            pop.y -= 72f * dt
            pop.life -= dt
            if (pop.life <= 0f) pop.active = false
        }
    }

    private fun spawnPipePair(x: Float, attract: Boolean = false) {
        val slot = pipePool.firstOrNull { !it.active } ?: return
        pipesSpawnedCount++
        val gapH = groundY * difficulty.gapRatio
        val minCenter = gapH * 0.62f + groundY * 0.08f
        val maxCenter = groundY - gapH * 0.62f - groundY * 0.08f
        val maxDelta = groundY * 0.36f
        val low = max(minCenter, lastGapCenterY - maxDelta)
        val high = min(maxCenter, lastGapCenterY + maxDelta)
        val centerY = low + Random.nextFloat() * max(16f, high - low)
        lastGapCenterY = centerY

        slot.active = true
        slot.x = x
        slot.baseGapCenterY = centerY
        slot.gapCenterY = centerY
        slot.gapHeight = gapH
        slot.passed = false
        slot.oscPhase = Random.nextFloat() * 6.283f
        slot.oscSpeed = 1.5f + Random.nextFloat() * 0.8f
        slot.oscAmp = when {
            attract -> 0f
            difficulty == Difficulty.HARD && pipesSpawnedCount >= 4 -> groundY * 0.065f
            difficulty == Difficulty.NORMAL && score >= 20 -> groundY * 0.045f
            else -> 0f
        }

        if (attract) return

        // Spawn bonus Star Coin inside 55% of pipe gaps
        if (Random.nextFloat() < 0.55f) {
            val coin = coinPool.firstOrNull { !it.active }
            if (coin != null) {
                coin.active = true
                coin.x = x + pipeWidth * 0.5f
                coin.y = centerY + (Random.nextFloat() - 0.5f) * (gapH * 0.34f)
                coin.bobPhase = Random.nextFloat() * 6.283f
            }
        } else if (powerUpsEnabled && pipesSpawnedCount >= 5 && pipesSpawnedCount % 7 == 0) {
            val pu = powerUpPool.firstOrNull { !it.active }
            if (pu != null) {
                val entries = PowerUpType.entries
                pu.active = true
                pu.type = entries[Random.nextInt(entries.size)]
                pu.x = x + pipeWidth * 0.5f
                pu.y = centerY
                pu.bobPhase = Random.nextFloat() * 6.283f
            }
        }
    }

    private fun spawnBurst(x: Float, y: Float, color: Int, count: Int) {
        repeat(count) {
            val angle = Random.nextFloat() * 6.283f
            val speed = 110f + Random.nextFloat() * 320f
            spawnParticle(
                x, y,
                kotlin.math.cos(angle) * speed,
                kotlin.math.sin(angle) * speed - 80f,
                0.35f + Random.nextFloat() * 0.25f,
                5f + Random.nextFloat() * 5f,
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
            if (cond && !progress.unlockedAwardIds.contains(id) && unlockedDuringRun.add(id)) {
                GameCatalog.awards.find { it.id == id }?.let {
                    statusBanner = "MEDAL UNLOCKED: ${it.name.uppercase()}!"
                    statusBannerTimer = 2.4f
                    soundEngine.playUnlock()
                    onAwardLive(it)
                }
            }
        }

        unlockIf("first_point", score >= 1)
        unlockIf("bronze", score >= 10)
        unlockIf("silver", score >= 20)
        unlockIf("gold", score >= 30)
        unlockIf("platinum", score >= 50)
        unlockIf("coins10", runCoins >= 10)
        unlockIf("coins30", progress.totalCoins + runCoins >= 30)
        unlockIf("sunset", score >= 15)
        unlockIf("night", score >= 30)
        unlockIf("pro_ace", difficulty == Difficulty.HARD && score >= 15)
    }

    private fun buildRunSummary(progress: PlayerProgress, onAwardLive: (AwardDef) -> Unit): RunSummary {
        checkLiveAwards(progress, onAwardLive)
        val xp = max(8, score * 4 + runCoins * 2)
        val isNewBest = score > progress.bestScore && score > 0
        val medal = FlappyMedal.forScore(score)
        val newAwards = unlockedDuringRun.mapNotNull { id -> GameCatalog.awards.find { it.id == id } }
        return RunSummary(
            score = score,
            coinsEarned = runCoins,
            xpEarned = xp,
            medal = medal,
            isNewBest = isNewBest,
            newlyUnlockedAwards = newAwards
        )
    }

    fun snapshotHud(): HudSnapshot {
        val activePu = HashMap<PowerUpType, Float>(powerTimers.size)
        for ((k, v) in powerTimers) {
            if (v > 0f) {
                activePu[k] = ((v * 10f).toInt().coerceAtLeast(1)) / 10f
            }
        }
        return HudSnapshot(
            score = score,
            coinsEarned = runCoins,
            skyName = currentSky.name,
            waitingFirstFlap = waitingFirstFlap,
            isDying = isDying,
            activePowerUps = activePu,
            statusBanner = statusBanner
        )
    }
}
