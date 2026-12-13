package com.apexhighway.game.boom.model

import androidx.compose.ui.graphics.Color

enum class ScreenRoute {
    HOME,
    GARAGE,
    AWARDS,
    SETTINGS,
    PLAYING,
    PAUSED,
    GAME_OVER
}

enum class Difficulty(
    val label: String,
    val speedMult: Float,
    val gapMult: Float,
    val scoreMult: Float
) {
    EASY("Easy", 0.84f, 1.24f, 0.85f),
    NORMAL("Normal", 1.0f, 1.0f, 1.0f),
    HARD("Hard", 1.18f, 0.86f, 1.35f)
}

enum class ControlMode(val label: String, val description: String) {
    HOLD_SIDES("Tap / Hold Sides", "Hold left or right half of screen to steer"),
    FINGER_DRAG("Finger Drag", "Slide finger horizontally anywhere on the road")
}

enum class PowerUpType(
    val id: String,
    val label: String,
    val gifAsset: String,
    val durationSec: Float,
    val accentColor: Color
) {
    SHIELD("shield", "Shield", "powerups/shield.gif", 8.0f, Color(0xFF38BDF8)),
    MAGNET("magnet", "Magnet", "powerups/magnet.gif", 9.0f, Color(0xFFF43F5E)),
    NITRO("nitro", "Nitro", "powerups/nitro.gif", 5.5f, Color(0xFFF97316)),
    DOUBLE("double", "2X Score", "powerups/double.gif", 10.0f, Color(0xFFA855F7)),
    SLOW("slow", "Slow-Mo", "powerups/slow.gif", 7.0f, Color(0xFF10B981))
}

data class PlayerCarSpec(
    val id: String,
    val assetPath: String,
    val name: String,
    val tagline: String,
    val price: Int,
    val wScale: Float,
    val speedRating: Int,
    val handlingRating: Int,
    val nitroRating: Int
)

data class PaintFinish(
    val id: String,
    val name: String,
    val swatch: Color,
    val hueDeg: Float,
    val saturation: Float = 1.0f,
    val brightness: Float = 1.0f,
    val grayscale: Boolean = false,
    val price: Int = 0
)

data class ObstacleSpec(
    val id: String,
    val assetPath: String,
    val name: String,
    val wScale: Float
)

data class Biome(
    val name: String,
    val subtitle: String,
    val kind: String,
    val ground: Int,
    val shoulder: Int,
    val asphalt: Int,
    val curbA: Int,
    val curbB: Int,
    val accent: Int,
    val foliage: Int,
    val rock: Int
)

data class AwardDef(
    val id: String,
    val gifAsset: String,
    val name: String,
    val description: String
)

data class HudSnapshot(
    val score: Int = 0,
    val distanceM: Int = 0,
    val raceCoins: Int = 0,
    val level: Int = 1,
    val levelProgress: Float = 0f,
    val biomeName: String = "Sunburst Canyon",
    val speedKmh: Int = 120,
    val smashes: Int = 0,
    val isRaining: Boolean = false,
    val activePowerUps: Map<PowerUpType, Float> = emptyMap(),
    val statusBanner: String? = null
)

data class RaceSummary(
    val score: Int,
    val distanceM: Int,
    val coinsEarned: Int,
    val xpEarned: Int,
    val maxLevel: Int,
    val smashes: Int,
    val isNewBest: Boolean,
    val newlyUnlockedAwards: List<AwardDef>
)

object GameCatalog {

    val playerCars = listOf(
        PlayerCarSpec("player", "player_car.png", "Apex Hypercar", "Original signature hypercar", 0, 0.135f, 7, 8, 7),
        PlayerCarSpec("player2", "vehicles/player-apex-gt.svg", "Apex GT-R", "Twin-turbo V12 hypercar", 50, 0.135f, 8, 8, 8),
        PlayerCarSpec("player3", "vehicles/player-lmp-proto.svg", "Valkyrie LMP", "Aero endurance prototype", 75, 0.136f, 9, 8, 8),
        PlayerCarSpec("player4", "vehicles/player-muscle-v8.svg", "Viper Muscle V8", "Supercharged street dragster", 100, 0.138f, 8, 7, 9),
        PlayerCarSpec("player5", "vehicles/player-volt-ev.svg", "Volt Cyber-X", "Electric laser-blade wedge", 125, 0.135f, 9, 9, 8),
        PlayerCarSpec("player6", "vehicles/player-f1-apex.svg", "Apex Formula X", "Open-wheel grand prix racer", 150, 0.142f, 10, 10, 9),
        PlayerCarSpec("player7", "vehicles/player-gullwing.svg", "Solstice GT-S", "Mid-engine track barchetta", 200, 0.136f, 9, 9, 10),
        PlayerCarSpec("player8", "vehicles/player-drift-rx.svg", "Kuro Drift Spec", "Widebody twin-rotor tuner", 400, 0.138f, 10, 10, 10)
    )

    val paintFinishes = listOf(
        PaintFinish("sunburst", "Sunburst", Color(0xFFFF9F1C), 0f),
        PaintFinish("crimson", "Crimson", Color(0xFFFF3B3B), -32f),
        PaintFinish("lime", "Lime", Color(0xFF7DFF3B), 85f),
        PaintFinish("ocean", "Ocean", Color(0xFF2B8CFF), 185f),
        PaintFinish("violet", "Violet", Color(0xFF9B5CFF), 245f),
        PaintFinish("magenta", "Magenta", Color(0xFFFF4FD8), 292f),
        PaintFinish("stealth", "Stealth", Color(0xFFCBD5E1), 0f, saturation = 0f, brightness = 1.18f, grayscale = true),
        PaintFinish("gold", "Gold Rush", Color(0xFFFBBF24), 12f, saturation = 1.45f, brightness = 1.14f, price = 150),
        PaintFinish("emerald", "Emerald", Color(0xFF10B981), 125f, saturation = 1.18f, brightness = 0.98f, price = 150),
        PaintFinish("cyan_ice", "Cyan Ice", Color(0xFF22D3EE), 158f, saturation = 1.25f, brightness = 1.12f, price = 200)
    )

    val obstacles = listOf(
        ObstacleSpec("ob1", "obstacle1.png", "Crimson Coupe", 0.132f),
        ObstacleSpec("ob2", "obstacle2.png", "Cobalt GT", 0.130f),
        ObstacleSpec("ob3", "obstacle3.png", "Emerald Tuner", 0.132f),
        ObstacleSpec("ob4", "obstacle4.png", "Titanium Sedan", 0.132f),
        ObstacleSpec("ob5", "obstacle5.png", "City Taxi", 0.134f),
        ObstacleSpec("ob6", "obstacle6.png", "Highway Patrol", 0.132f),
        ObstacleSpec("ob7", "obstacle7.png", "Violet Roadster", 0.136f),
        ObstacleSpec("ob8", "obstacle8.png", "Charcoal SUV", 0.146f),
        ObstacleSpec("ob9", "vehicles/ob-superbike.svg", "Apex Superbike", 0.088f),
        ObstacleSpec("ob10", "vehicles/ob-ambulance.svg", "EMS Ambulance", 0.154f),
        ObstacleSpec("ob11", "vehicles/ob-box-truck.svg", "Freight Box Truck", 0.162f),
        ObstacleSpec("ob12", "vehicles/ob-hazard-truck.svg", "Hazard Utility", 0.150f),
        ObstacleSpec("ob13", "vehicles/ob-armored-van.svg", "Armored Bullion Van", 0.152f),
        ObstacleSpec("ob14", "vehicles/ob-sunset-muscle.svg", "Sunset Muscle", 0.135f),
        ObstacleSpec("ob15", "vehicles/ob-crimson-coupe.svg", "Crimson GT-R", 0.132f),
        ObstacleSpec("ob16", "vehicles/ob-cobalt-gt.svg", "Cobalt Stripe GT", 0.130f),
        ObstacleSpec("ob17", "vehicles/ob-emerald-tuner.svg", "Emerald Carbon", 0.132f),
        ObstacleSpec("ob18", "vehicles/ob-titanium-sedan.svg", "Executive Sedan", 0.132f),
        ObstacleSpec("ob19", "vehicles/ob-city-taxi.svg", "Metro Cab", 0.134f),
        ObstacleSpec("ob20", "vehicles/ob-highway-patrol.svg", "State Interceptor", 0.134f),
        ObstacleSpec("ob21", "vehicles/ob-violet-roadster.svg", "Violet Spyder", 0.134f),
        ObstacleSpec("ob22", "vehicles/ob-charcoal-suv.svg", "Tactical SUV", 0.146f)
    )

    val biomes = listOf(
        Biome("Sunburst Canyon", "Desert sandstone mesas & sun-baked tarmac", "canyon", 0xFFDEB27A.toInt(), 0xFFBD8C56.toInt(), 0xFF2C303A.toInt(), 0xFFE04034.toInt(), 0xFFF4F4F6.toInt(), 0xFFD97706.toInt(), 0xFF40914C.toInt(), 0xFF94603E.toInt()),
        Biome("Pacific Bridge", "Ocean causeway with coastal wave crests", "coast", 0xFF127294.toInt(), 0xFF8290A2.toInt(), 0xFF323844.toInt(), 0xFF38BDF8.toInt(), 0xFFF1F5F9.toInt(), 0xFF0EA5E9.toInt(), 0xFF22A862.toInt(), 0xFF64748B.toInt()),
        Biome("Alpine Pass", "High-altitude evergreen forest highway", "alpine", 0xFF386C44.toInt(), 0xFF7A766A.toInt(), 0xFF2A2E36.toInt(), 0xFFEF4444.toInt(), 0xFFF8FAFC.toInt(), 0xFF10B981.toInt(), 0xFF1C5C36.toInt(), 0xFF6E7680.toInt()),
        Biome("Midnight Metro", "Illuminated city expressway & rooftop glow", "metro", 0xFF111726.toInt(), 0xFF262E42.toInt(), 0xFF1C202C.toInt(), 0xFFF59E0B.toInt(), 0xFF38BDF8.toInt(), 0xFFFACC15.toInt(), 0xFF1E293B.toInt(), 0xFF334155.toInt()),
        Biome("Sakura Express", "Cherry blossom boulevard & stone lanterns", "sakura", 0xFF406A4E.toInt(), 0xFF92888E.toInt(), 0xFF2A2C38.toInt(), 0xFFF472B6.toInt(), 0xFFFDF2F8.toInt(), 0xFFF472B6.toInt(), 0xFFF9A8D4.toInt(), 0xFF78717A.toInt()),
        Biome("Volcanic Ridge", "Basalt caldera & glowing magma fissures", "volcano", 0xFF261416.toInt(), 0xFF443436.toInt(), 0xFF1E1C22.toInt(), 0xFFF97316.toInt(), 0xFF332D34.toInt(), 0xFFFB923C.toInt(), 0xFFEF4444.toInt(), 0xFF483A3C.toInt()),
        Biome("Arctic Tundra", "Glacier snowfields & frosted ice crystals", "arctic", 0xFFCCE0F0.toInt(), 0xFF94AAC2.toInt(), 0xFF2E384A.toInt(), 0xFF38BDF8.toInt(), 0xFFF8FAFC.toInt(), 0xFF7DD3FC.toInt(), 0xFF2A6C72.toInt(), 0xFF94C2E0.toInt()),
        Biome("Neon Synthway", "Cyber-grid highway & electric synth towers", "neon", 0xFF120A2A.toInt(), 0xFF321A5C.toInt(), 0xFF181236.toInt(), 0xFF22D3EE.toInt(), 0xFFEC4899.toInt(), 0xFF22D3EE.toInt(), 0xFFEC4899.toInt(), 0xFF4C1D95.toInt())
    )

    val awards = listOf(
        AwardDef("first", "awards/first.gif", "First Coin", "Collect your first Star Coin"),
        AwardDef("c10", "awards/c10.gif", "Coin Hunter", "Collect 10 coins in one race"),
        AwardDef("c30", "awards/c30.gif", "Treasure Trove", "Collect 30 coins in one race"),
        AwardDef("s100", "awards/s100.gif", "Rising Star", "Score 100 points in one race"),
        AwardDef("s300", "awards/s300.gif", "Road Legend", "Score 300 points in one race"),
        AwardDef("d1000", "awards/d1000.gif", "Long Hauler", "Drive 1,000 m in one race"),
        AwardDef("lvl5", "awards/lvl5.gif", "Speed Demon", "Reach Level 5 in a race"),
        AwardDef("smash5", "awards/smash5.gif", "Wrecking Ball", "Smash 5 cars with Nitro or Shield"),
        AwardDef("allpu", "awards/allpu.gif", "Collector", "Pick up every power-up type"),
        AwardDef("rain", "awards/rain.gif", "Rain Rider", "Survive a rainstorm from Level 3+")
    )

    val tips = listOf(
        "Collect Star Coins in arcs to chain quick score streaks.",
        "Nitro lets you smash straight through oncoming highway traffic.",
        "Watch for wider box trucks and ambulances — switch lanes early!",
        "Shield absorbs one crash and blasts traffic out of your path.",
        "Magnet pulls nearby coins across lanes right to your bumper.",
        "Hold left or right anywhere on the road to steer smoothly.",
        "Rainstorms begin from Level 3 onward — keep your eyes ahead!"
    )

    fun allVehicleAssetPaths(): List<String> =
        playerCars.map { it.assetPath } + obstacles.map { it.assetPath }

    fun allGifAssetPaths(): List<String> =
        listOf("star-coin.gif") + PowerUpType.entries.map { it.gifAsset }
}
