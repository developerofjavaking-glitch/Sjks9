package com.apexhighway.game.boom

import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apexhighway.game.boom.model.ScreenRoute
import com.apexhighway.game.boom.ui.GameViewModel
import com.apexhighway.game.boom.ui.components.AssetImage
import com.apexhighway.game.boom.ui.screens.AwardsScreen
import com.apexhighway.game.boom.ui.screens.BirdNestScreen
import com.apexhighway.game.boom.ui.screens.GameHudOverlay
import com.apexhighway.game.boom.ui.screens.GameOverOverlay
import com.apexhighway.game.boom.ui.screens.HomeScreen
import com.apexhighway.game.boom.ui.screens.PauseOverlay
import com.apexhighway.game.boom.ui.screens.SettingsScreen
import com.apexhighway.game.boom.ui.theme.ApexHighwayTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()
    private var lastBackPressedAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val now = SystemClock.elapsedRealtime()
                if (now - lastBackPressedAt < 2000L) {
                    finish()
                    return
                }
                lastBackPressedAt = now
                Toast.makeText(this@MainActivity, R.string.press_back_again, Toast.LENGTH_SHORT).show()
            }
        })

        setContent {
            ApexHighwayTheme {
                FlappyBirdApp(viewModel = viewModel)
            }
        }
        enterImmersiveMode()
    }

    private fun enterImmersiveMode() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enterImmersiveMode()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResume()
    }

    override fun onPause() {
        viewModel.onAppPause()
        super.onPause()
    }
}

@Composable
private fun FlappyBirdApp(viewModel: GameViewModel) {
    val assetsReady by viewModel.assetsReady.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val route by viewModel.route.collectAsStateWithLifecycle()
    val hud by viewModel.hud.collectAsStateWithLifecycle()
    val summary by viewModel.lastSummary.collectAsStateWithLifecycle()

    LaunchedEffect(assetsReady) {
        if (!assetsReady) return@LaunchedEffect
        var prevNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                val dt = if (prevNanos == 0L) 0.016f else (frameNanos - prevNanos) / 1_000_000_000f
                prevNanos = frameNanos
                viewModel.onFrame(dt)
            }
        }
    }

    BackHandler(enabled = route != ScreenRoute.HOME) {
        when (route) {
            ScreenRoute.PLAYING -> viewModel.pauseGame()
            ScreenRoute.PAUSED -> viewModel.resumeGame()
            ScreenRoute.NEST,
            ScreenRoute.AWARDS,
            ScreenRoute.SETTINGS,
            ScreenRoute.GAME_OVER -> viewModel.returnHome()
            ScreenRoute.HOME -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1222))
    ) {
        if (!assetsReady) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AssetImage(
                    assetPath = "flappy/flappybird.gif",
                    contentDescription = "Flappy Bird",
                    modifier = Modifier.size(120.dp)
                )
                Spacer(Modifier.height(16.dp))
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "LOADING SKIES & PIPES...",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFBAE6FD)
                )
            }
            return@Box
        }

        // Native 60+ FPS Hardware-Accelerated Flappy Bird Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            @Suppress("UNUSED_VARIABLE")
            val tick = viewModel.frameTick.longValue
            viewModel.engine.updateViewport(size.width, size.height)
            drawIntoCanvas { canvas ->
                viewModel.renderer.draw(canvas.nativeCanvas, viewModel.engine)
            }
        }

        when (route) {
            ScreenRoute.HOME -> HomeScreen(
                progress = progress,
                onStartRun = viewModel::startRun,
                onSelectDifficulty = viewModel::setDifficulty,
                onNavigate = viewModel::navigateTo
            )

            ScreenRoute.PLAYING -> GameHudOverlay(
                hud = hud,
                onFlap = viewModel::onFlap,
                onPause = viewModel::pauseGame
            )

            ScreenRoute.PAUSED -> PauseOverlay(
                hud = hud,
                onResume = viewModel::resumeGame,
                onRestart = viewModel::startRun,
                onHome = viewModel::returnHome
            )

            ScreenRoute.GAME_OVER -> summary?.let { s ->
                GameOverOverlay(
                    summary = s,
                    bestScore = progress.bestScore,
                    onPlayAgain = viewModel::startRun,
                    onHome = viewModel::returnHome
                )
            }

            ScreenRoute.NEST -> BirdNestScreen(
                progress = progress,
                onSelectOrBuySkin = { viewModel.selectOrBuySkin(it) },
                onBack = viewModel::returnHome
            )

            ScreenRoute.AWARDS -> AwardsScreen(
                progress = progress,
                onBack = viewModel::returnHome
            )

            ScreenRoute.SETTINGS -> SettingsScreen(
                progress = progress,
                onSetSound = viewModel::setSoundEnabled,
                onSetMusic = viewModel::setMusicEnabled,
                onSetHaptics = viewModel::setHapticsEnabled,
                onSetPowerUps = viewModel::setPowerUpsEnabled,
                onResetProgress = viewModel::resetProgress,
                onBack = viewModel::returnHome
            )
        }
    }
}
