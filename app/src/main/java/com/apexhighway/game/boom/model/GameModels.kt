package com.apexhighway.game.boom.model

import androidx.compose.ui.graphics.Color

enum class ScreenRoute {
    HOME,
    NEST,
    AWARDS,
    SETTINGS,
    PLAYING,
    PAUSED,
    GAME_OVER
}

enum class Difficulty(
    val label: String,
    val badge: String,
    val speedMult: Float,
    val gapRatio: Float,
    val gravityMult: Float,
    val coinMult: Int
) {
    EASY("Chill", "WIDE GAP", 0.88f, 0.285f, 0.90f, 1),
    NORMAL("Classic", "ARCADE", 1.00f, 0.242f, 1.00f, 1),
    HARD("Pro", "TIGHT • MOVING", 1.16f, 0.205f, 1.08f, 2)
}

enum class PowerUpType(
    val id: String,
    val label: String,
    val gifAsset: String,
    val durationSec: Float,
    val accentColor: Color
) {
    SHIELD("shield", "Shield", "powerups/shield.gif", 9.0f, Color(0xFF38BDF8)),
    DOUBLE("double", "2X Score", "powerups/double.gif", 8.0f, Color(0xFFA855F7)),
    SLOW("slow", "Slow-Mo", "powerups/slow.gif", 6.5f, Color(0xFF10B981))
}

enum class FlappyMedal(
    val label: String,
    val minScore: Int,
    val color: Color
) {
    NONE("NO MEDAL", 0, Color(0xFF64748B)),
    BRONZE("BRONZE MEDAL", 10, Color(0xFFD97706)),
    SILVER("SILVER MEDAL", 20, Color(0xFFE2E8F0)),
    GOLD("GOLD MEDAL", 30, Color(0xFFFACC15)),
    PLATINUM("PLATINUM MEDAL", 50, Color(0xFF38BDF8));

    companion object {
        fun forScore(score: Int): FlappyMedal = when {
            score >= 50 -> PLATINUM
            score >= 30 -> GOLD
            score >= 20 -> SILVER
            score >= 10 -> BRONZE
            else -> NONE
        }
    }
}

data class BirdSkinSpec(
    val id: String,
    val name: String,
    val tagline: String,
    val swatch: Color,
    val trailColor: Int,
    val hueDeg: Float,
    val saturation: Float = 1.0f,
    val brightness: Float = 1.0f,
    val grayscale: Boolean = false,
    val price: Int = 0
)

data class SkyStage(
    val name: String,
    val tintColor: Int,
    val showStars: Boolean
)

data class AwardDef(
    val id: String,
    val gifAsset: String,
    val name: String,
    val description: String
)

data class HudSnapshot(
    val score: Int = 0,
    val coinsEarned: Int = 0,
    val skyName: String = "Daylight Sky",
    val waitingFirstFlap: Boolean = true,
    val isDying: Boolean = false,
    val activePowerUps: Map<PowerUpType, Float> = emptyMap(),
    val statusBanner: String? = null
)

data class RunSummary(
    val score: Int,
    val coinsEarned: Int,
    val xpEarned: Int,
    val medal: FlappyMedal,
    val isNewBest: Boolean,
    val newlyUnlockedAwards: List<AwardDef>
)

object GameCatalog {

    val birdFrames = listOf(
        "flappy/flappybird0.png",
        "flappy/flappybird1.png",
        "flappy/flappybird2.png",
        "flappy/flappybird3.png"
    )

    val birdSkins = listOf(
        BirdSkinSpec("classic", "Classic Canary", "The iconic golden arcade flyer", Color(0xFFFACC15), 0xFFFDE047.toInt(), 0f),
        BirdSkinSpec("cardinal", "Crimson Cardinal", "Fiery red plumage with ember feathers", Color(0xFFFB3758), 0xFFFB7185.toInt(), -38f, saturation = 1.25f),
        BirdSkinSpec("bluejay", "Sky Bluejay", "Electric azure racer built for tight pipes", Color(0xFF38BDF8), 0xFF38BDF8.toInt(), 165f, saturation = 1.20f),
        BirdSkinSpec("emerald", "Emerald Parakeet", "Vibrant jungle flyer with mint trail", Color(0xFF22C55E), 0xFF4ADE80.toInt(), 75f, saturation = 1.18f, price = 15),
        BirdSkinSpec("violet", "Royal Phoenix", "Neon twilight plumage from dusk skies", Color(0xFFA855F7), 0xFFC084FC.toInt(), 235f, saturation = 1.25f, price = 30),
        BirdSkinSpec("shadow", "Shadow Raven", "Monochrome stealth night-wing", Color(0xFFCBD5E1), 0xFFE2E8F0.toInt(), 0f, saturation = 0f, brightness = 0.92f, grayscale = true, price = 45),
        BirdSkinSpec("solar", "Golden Legend", "Radiant championship champion glow", Color(0xFFFF9F1C), 0xFFFACC15.toInt(), -8f, saturation = 1.45f, brightness = 1.15f, price = 75)
    )

    val skyStages = listOf(
        SkyStage("Daylight Sky", 0x00000000, false),
        SkyStage("Golden Sunset", 0x3EF97316, false),
        SkyStage("Starlit Night", 0x90070B19.toInt(), true)
    )

    val awards = listOf(
        AwardDef("first_point", "awards/first.gif", "First Flight", "Clear your very first pipe"),
        AwardDef("bronze", "awards/s100.gif", "Bronze Wings", "Score 10 points in a single run"),
        AwardDef("silver", "awards/s300.gif", "Silver Flyer", "Score 20 points in a single run"),
        AwardDef("gold", "awards/lvl5.gif", "Gold Ace", "Score 30 points in a single run"),
        AwardDef("platinum", "awards/new-best.gif", "Platinum Legend", "Score 50 points in a single run"),
        AwardDef("coins10", "awards/c10.gif", "Coin Catcher", "Grab 10 Star Coins in one flight"),
        AwardDef("coins30", "awards/c30.gif", "Sky Treasure", "Collect 30 total Star Coins"),
        AwardDef("sunset", "awards/rain.gif", "Sunset Glider", "Reach the Golden Sunset sky (15+)"),
        AwardDef("night", "awards/d1000.gif", "Night Owl", "Fly into the Starlit Night sky (30+)"),
        AwardDef("pro_ace", "awards/smash5.gif", "Pro Pilot", "Score 15+ points on Pro difficulty")
    )

    val tips = listOf(
        "Tap anywhere on screen for instant, crisp upward wing flaps!",
        "Score 10, 20, 30, or 50 to earn Bronze, Silver, Gold, and Platinum Medals.",
        "Collect gleaming Star Coins between pipes to unlock new bird skins.",
        "Sky shifts from Daylight to Sunset at 15 points and Starlit Night at 30!",
        "Shield lets you bounce safely off a pipe without ending your run.",
        "Try Pro mode for tighter gaps, moving pipes, and 2x coin rewards!"
    )

    fun allSpriteAssetPaths(): List<String> = listOf(
        "flappy/flappybirdbg.png",
        "flappy/toppipe.png",
        "flappy/bottompipe.png",
        "flappy/flappybird.png"
    ) + birdFrames

    fun allGifAssetPaths(): List<String> =
        listOf("flappy/flappybird.gif", "star-coin.gif") + PowerUpType.entries.map { it.gifAsset }
}
