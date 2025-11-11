package com.educacion.domangame.ui.screens

import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.educacion.domangame.data.Word
import com.educacion.domangame.ui.DragAndDropState
import com.educacion.domangame.ui.components.DraggableWordCard
import com.educacion.domangame.ui.components.DropTargetImage
import com.educacion.domangame.ui.rememberDragAndDropState
import com.educacion.domangame.viewmodel.GameState
import com.educacion.domangame.viewmodel.GameViewModel

@Composable
fun GameScreen(
    childName: String,
    onGameFinished: (Int, Int) -> Unit,
    viewModel: GameViewModel = viewModel()
) {
    val gameState by viewModel.gameState.collectAsState()
    val dragState = rememberDragAndDropState()

    var targetPositions by remember {
        mutableStateOf<Map<Int, Pair<Offset, IntSize>>>(emptyMap())
    }

    // ✅ CORREGIDO: Elimina este LaunchedEffect problemático
    // LaunchedEffect(gameState is GameState.Finished) {
    //     if (gameState is GameState.Finished) {
    //         dragState.reset() // ← ESTA LINEA CAUSABA EL CRASH
    //         targetPositions = emptyMap()
    //     }
    // }

    // En su lugar, usa este enfoque:
    LaunchedEffect(gameState) {
        when (gameState) {
            is GameState.Finished -> {
                // Limpiar estados cuando el juego termina
                dragState.stopDragging() // ✅ Usa stopDragging en lugar de reset
                targetPositions = emptyMap()
            }
            is GameState.Playing -> {
                // Reiniciar posiciones cuando comienza un nuevo juego
                targetPositions = emptyMap()
            }
            else -> {
                // No hacer nada para otros estados
            }
        }
    }

    LaunchedEffect(Unit) {
        Log.d("GameScreen", "Iniciando juego para: $childName")
        viewModel.startNewGame(childName)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        when (val state = gameState) {
            is GameState.Loading -> {
                LoadingScreen()
            }

            is GameState.Playing -> {
                PlayingScreen(
                    state = state,
                    dragState = dragState,
                    targetPositions = targetPositions,
                    onTargetPositionCalculated = { wordId, position, size ->
                        targetPositions = targetPositions + (wordId to (position to size))
                    },
                    onWordDropped = { wordId ->
                        val hoveredTargetId = findHoveredTarget(
                            dragState.dragPosition,
                            dragState.draggedItemSize,
                            targetPositions
                        )

                        Log.d("GameScreen", "Palabra $wordId soltada sobre target: $hoveredTargetId")

                        if (hoveredTargetId != null) {
                            viewModel.checkMatch(wordId, hoveredTargetId)
                        }
                    }
                )
            }

            is GameState.Finished -> {
                GameResultsScreen(
                    childName = childName,
                    correctCount = state.correctCount,
                    totalCount = state.totalCount,
                    timeSpentMs = state.timeSpentMs,
                    onTryAgain = {
                        // Limpiar estados antes de reiniciar
                        dragState.stopDragging()
                        targetPositions = emptyMap()
                        viewModel.startNewGame(childName)
                    },
                    onExit = {
                        onGameFinished(state.correctCount, state.totalCount)
                    }
                )
            }
        }
    }
}



@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Preparando el juego...",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun PlayingScreen(
    state: GameState.Playing,
    dragState: DragAndDropState,
    targetPositions: Map<Int, Pair<Offset, IntSize>>,
    onTargetPositionCalculated: (Int, Offset, IntSize) -> Unit,
    onWordDropped: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Mostrar progreso actual
        val correctMatches = state.matches.values.count { it == true }
        Text(
            text = "Progreso: $correctMatches/${state.words.size}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.secondary
        )

        Text(
            text = "Arrastra las palabras a sus imágenes",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Grid de imágenes objetivo
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(state.words) { word ->
                val isMatched = state.matches[word.id] == true
                val isIncorrect = state.matches[word.id] == false
                val isHovered = dragState.isDragging &&
                        dragState.draggedItemId != word.id &&
                        isPositionOverTarget(
                            dragState.dragPosition,
                            dragState.draggedItemSize,
                            targetPositions[word.id]
                        )

                DropTargetImage(
                    word = word,
                    isHovered = isHovered,
                    isMatched = isMatched,
                    isIncorrect = isIncorrect,
                    onPositionCalculated = { position, size ->
                        onTargetPositionCalculated(word.id, position, size)
                    }
                )
            }
        }

        HorizontalDivider()

        // Palabras arrastrables
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
        ) {
            state.shuffledWords.forEach { word ->
                val isMatched = state.matches[word.id] == true
                val isDragging = dragState.draggedItemId == word.id

                // Solo mostrar palabras no emparejadas correctamente
                if (!isMatched) {
                    DraggableWordCard(
                        word = word,
                        isMatched = isMatched,
                        isDragging = isDragging,
                        onDragStart = { position, size ->
                            dragState.startDragging(word.id, size, position)
                        },
                        onDrag = { dragAmount ->
                            dragState.updateDragPosition(
                                dragState.dragPosition + dragAmount
                            )
                        },
                        onDragEnd = {
                            onWordDropped(word.id)
                            dragState.stopDragging()
                        }
                    )
                }
            }
        }
    }

    // Mostrar carta flotante durante el arrastre
    if (dragState.isDragging) {
        FloatingDragCard(
            dragState = dragState,
            word = state.words.find { it.id == dragState.draggedItemId }
        )
    }
}

// NUEVA PANTALLA: Resultados con opción de intentar nuevamente
@Composable
private fun GameResultsScreen(
    childName: String,
    correctCount: Int,
    totalCount: Int,
    timeSpentMs: Long,
    onTryAgain: () -> Unit,
    onExit: () -> Unit
) {
    val minutes = (timeSpentMs / 1000) / 60
    val seconds = (timeSpentMs / 1000) % 60
    val scorePercentage = (correctCount.toFloat() / totalCount.toFloat() * 100).toInt()

    // Frase motivadora según el puntaje
    val motivationalPhrase = getMotivationalPhrase(scorePercentage)
    val emoji = getResultEmoji(scorePercentage)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Encabezado
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "¡Juego Terminado!",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Jugador: $childName",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Tarjeta de resultados
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    // Emoji y frase motivadora
                    Text(
                        text = emoji,
                        fontSize = 64.sp
                    )

                    Text(
                        text = motivationalPhrase,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )

                    // Puntuación
                    Text(
                        text = "$correctCount / $totalCount",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = getScoreColor(scorePercentage)
                    )

                    Text(
                        text = "$scorePercentage% de aciertos",
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Tiempo
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Tiempo",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Tiempo: ${minutes}m ${seconds}s",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Botones de acción
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onTryAgain,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Intentar nuevamente",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Intentar Nuevamente",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = onExit,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Salir",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Salir",
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

// Función para obtener frase motivadora según el puntaje
private fun getMotivationalPhrase(percentage: Int): String {
    return when {
        percentage >= 90 -> "¡Excelente! Eres un genio 🎯"
        percentage >= 70 -> "¡Muy bien! Sigue así ⭐"
        percentage >= 50 -> "¡Buen trabajo! Practica más 💪"
        else -> "¡Sigue intentándolo! La práctica hace al maestro 🌟"
    }
}

// Función para obtener emoji según el puntaje
private fun getResultEmoji(percentage: Int): String {
    return when {
        percentage >= 90 -> "🎉"
        percentage >= 70 -> "⭐"
        percentage >= 50 -> "👍"
        else -> "💪"
    }
}

// Función para obtener color según el puntaje
private fun getScoreColor(percentage: Int): Color {
    return when {
        percentage >= 90 -> Color(0xFF4CAF50) // Verde
        percentage >= 70 -> Color(0xFF2196F3) // Azul
        percentage >= 50 -> Color(0xFFFF9800) // Naranja
        else -> Color(0xFFF44336) // Rojo
    }
}

@Composable
private fun FloatingDragCard(
    dragState: DragAndDropState,
    word: Word?
) {
    if (word == null) return

    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .offset(
                x = with(density) { dragState.dragPosition.x.toDp() },
                y = with(density) { dragState.dragPosition.y.toDp() }
            )
            .zIndex(1000f)
    ) {
        Card(
            modifier = Modifier.size(width = 140.dp, height = 80.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = word.text,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

private fun isPositionOverTarget(
    dragPosition: Offset,
    dragSize: IntSize,
    targetInfo: Pair<Offset, IntSize>?
): Boolean {
    if (targetInfo == null) return false

    val (targetPosition, targetSize) = targetInfo

    val dragRect = Rect(
        left = dragPosition.x,
        top = dragPosition.y,
        right = dragPosition.x + dragSize.width,
        bottom = dragPosition.y + dragSize.height
    )

    val targetRect = Rect(
        left = targetPosition.x,
        top = targetPosition.y,
        right = targetPosition.x + targetSize.width,
        bottom = targetPosition.y + targetSize.height
    )

    return dragRect.overlaps(targetRect)
}

private fun findHoveredTarget(
    dragPosition: Offset,
    dragSize: IntSize,
    targetPositions: Map<Int, Pair<Offset, IntSize>>
): Int? {
    return targetPositions.entries.firstOrNull { (_, targetInfo) ->
        isPositionOverTarget(dragPosition, dragSize, targetInfo)
    }?.key
}