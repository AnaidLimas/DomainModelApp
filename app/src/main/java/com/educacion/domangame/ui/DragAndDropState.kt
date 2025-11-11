package com.educacion.domangame.ui

import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize

/**
 * Estado que rastrea el drag and drop.
 * Como un GPS que sigue tu dedo.
 */
// En tu archivo DragAndDropState.kt
@Stable
class DragAndDropState {
    var isDragging by mutableStateOf(false)
    var draggedItemId by mutableIntStateOf(-1)
    var draggedItemSize by mutableStateOf(IntSize.Zero)
    var dragPosition by mutableStateOf(Offset.Zero)
    var startDragPosition by mutableStateOf(Offset.Zero)

    fun startDragging(itemId: Int, size: IntSize, startPosition: Offset) {
        isDragging = true
        draggedItemId = itemId
        draggedItemSize = size
        startDragPosition = startPosition
        dragPosition = startPosition
    }

    fun updateDragPosition(newPosition: Offset) {
        dragPosition = newPosition
    }

    fun stopDragging() {
        isDragging = false
        draggedItemId = -1
        draggedItemSize = IntSize.Zero
        dragPosition = Offset.Zero
        startDragPosition = Offset.Zero
    }

    // ✅ AÑADE ESTA FUNCIÓN QUE FALTABA:
    fun reset() {
        stopDragging()
        // Limpiar cualquier otro estado si es necesario
    }
}

@Composable
fun rememberDragAndDropState(): DragAndDropState {
    return remember { DragAndDropState() }
}