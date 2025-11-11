package com.educacion.domangame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.educacion.domangame.ui.screens.GameScreen
import com.educacion.domangame.ui.screens.HomeScreen
import com.educacion.domangame.ui.theme.DomanLearningAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DomanLearningAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var currentChildName by remember { mutableStateOf("") }

    when (currentScreen) {
        is Screen.Home -> {
            HomeScreen(
                onStartGame = { name ->
                    currentChildName = name
                    currentScreen = Screen.Game
                }
            )
        }

        is Screen.Game -> {
            GameScreen(
                childName = currentChildName,
                onGameFinished = { _, _ ->
                    // Cuando el juego termina, volvemos al Home
                    // La pantalla de resultados está dentro del GameScreen
                    currentScreen = Screen.Home
                }
            )
        }
    }
}

sealed class Screen {
    object Home : Screen()
    object Game : Screen()
}