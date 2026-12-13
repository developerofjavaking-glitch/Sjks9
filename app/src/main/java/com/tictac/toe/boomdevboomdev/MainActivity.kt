package com.tictac.toe.boomdevboomdev

import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tictac.toe.boomdevboomdev.ui.GameViewModel
import com.tictac.toe.boomdevboomdev.ui.screens.TicTacToeScreen
import com.tictac.toe.boomdevboomdev.ui.theme.TicTacToeTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()
    private var lastBackPressedAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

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
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val isDark = state.settings.theme.isDark

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }

            TicTacToeTheme(boardTheme = state.settings.theme) {
                TicTacToeScreen(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}
