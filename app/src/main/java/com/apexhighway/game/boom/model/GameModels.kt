package com.apexhighway.game.boom.model

import androidx.compose.ui.graphics.Color

enum class ScreenRoute {
    HOME,
    PLAYING,
    PAUSED,
    GAME_OVER
}

enum class Difficulty(
    val label: String,
    val badge: String,
    val speedMult: Float,
    val gapRatio: Float,
    val gravityMult: Float
) {
    EASY("Chill", "WIDE GAP", 0.88f, 0.290f, 0.90f),
    NORMAL("Classic", "ARCADE", 1.00f, 0.250f, 1.00f),
    HARD("Pro", "TIGHT • MOVING", 1.15f, 0.212f, 1.08f)
}

enum class FlappyMedal(
    val label: String,
    val color: Color
) {
    NONE("SCORE 10+", Color(0xFF64748B)),
    BRONZE("BRONZE MEDAL", Color(0xFFD97706)),
    SILVER("SILVER MEDAL", Color(0xFFE2E8F0)),
    GOLD("GOLD MEDAL", Color(0xFFFACC15)),
    PLATINUM("PLATINUM MEDAL", Color(0xFF38BDF8));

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

data class SkyStage(
    val name: String,
    val tintColor: Int,
    val showStars: Boolean
)

data class HudSnapshot(
    val score: Int = 0,
    val waitingFirstFlap: Boolean = true,
    val isDying: Boolean = false,
    val skyBanner: String? = null
)

data class RunSummary(
    val score: Int,
    val medal: FlappyMedal,
    val isNewBest: Boolean
)

object GameCatalog {

    val birdFrames = listOf(
        "flappy/flappybird0.png",
        "flappy/flappybird1.png",
        "flappy/flappybird2.png",
        "flappy/flappybird3.png"
    )

    val skyStages = listOf(
        SkyStage("Daylight Sky", 0x00000000, false),
        SkyStage("Golden Sunset", 0x3EF97316, false),
        SkyStage("Starlit Night", 0x90070B19.toInt(), true)
    )

    fun allSpriteAssetPaths(): List<String> = listOf(
        "flappy/flappybirdbg.png",
        "flappy/toppipe.png",
        "flappy/bottompipe.png",
        "flappy/flappybird.png"
    ) + birdFrames
}
