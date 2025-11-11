package com.educacion.domangame.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.educacion.domangame.R
import com.educacion.domangame.data.*
import com.educacion.domangame.utils.AudioManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val wordRepository = WordRepository(database.wordDao())
    private val progressRepository = ProgressRepository(database.progressDao())
    private val audioManager = AudioManager(application.applicationContext)

    private val _gameState = MutableStateFlow<GameState>(GameState.Loading)
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _currentChild = MutableStateFlow("")
    val currentChild: StateFlow<String> = _currentChild.asStateFlow()

    val availableWords: StateFlow<List<Word>> = wordRepository.allWords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var isInitialized = false

    init {
        viewModelScope.launch {
            try {
                Log.d("GameViewModel", "Iniciando inicialización...")

                availableWords
                    .filter { it.isNotEmpty() }
                    .first()

                isInitialized = true
                Log.d("GameViewModel", "Palabras inicializadas: ${availableWords.value.size}")

            } catch (e: Exception) {
                Log.e("GameViewModel", "Error inicializando", e)
                wordRepository.initializeSampleWords()
                delay(1000)
                isInitialized = true
            }
        }
    }

    fun startNewGame(childName: String, numberOfWords: Int = 4) {
        _currentChild.value = childName

        viewModelScope.launch {
            try {
                Log.d("GameViewModel", "Iniciando juego para: $childName")

                if (!isInitialized) {
                    Log.d("GameViewModel", "Esperando inicialización...")
                    _gameState.value = GameState.Loading

                    if (availableWords.value.isEmpty()) {
                        Log.d("GameViewModel", "Insertando palabras de ejemplo...")
                        wordRepository.initializeSampleWords()

                        availableWords
                            .filter { it.isNotEmpty() }
                            .first()
                    }

                    isInitialized = true
                }

                val allWords = availableWords.value
                Log.d("GameViewModel", "Palabras disponibles: ${allWords.size}")

                if (allWords.isEmpty()) {
                    Log.e("GameViewModel", "No hay palabras disponibles")
                    return@launch
                }

                // ✅ CORREGIDO: Asegurar que no hay palabras duplicadas
                val selectedWords = allWords.distinctBy { it.text } // Eliminar duplicados por texto
                    .shuffled()
                    .take(numberOfWords)
                    .distinctBy { it.id } // Eliminar duplicados por ID

                Log.d("GameViewModel", "Palabras seleccionadas: ${selectedWords.map { it.text }}")
                Log.d("GameViewModel", "IDs seleccionados: ${selectedWords.map { it.id }}")

                // Verificar que no hay duplicados
                val hasDuplicates = selectedWords.size != selectedWords.distinctBy { it.id }.size
                if (hasDuplicates) {
                    Log.e("GameViewModel", "¡HAY DUPLICADOS EN LAS PALABRAS SELECCIONADAS!")
                }

                _gameState.value = GameState.Playing(
                    words = selectedWords,
                    shuffledWords = selectedWords.shuffled(),
                    matches = emptyMap(),
                    startTime = System.currentTimeMillis()
                )

                Log.d("GameViewModel", "Juego iniciado correctamente")

            } catch (e: Exception) {
                Log.e("GameViewModel", "Error iniciando juego", e)
            }
        }
    }

    /**
     * Verifica si una palabra coincide con una imagen.
     */
    fun checkMatch(wordId: Int, targetImageId: Int) {
        val currentState = _gameState.value as? GameState.Playing ?: return

        Log.d("GameViewModel", "Verificando: word=$wordId, targetImage=$targetImageId")

        // Verificar si la palabra arrastrada coincide con la imagen objetivo
        val isCorrect = wordId == targetImageId

        Log.d("GameViewModel", "¿Es correcto? $isCorrect")

        // Reproducir sonido según el resultado
        viewModelScope.launch {
            try {
                if (isCorrect) {
                    audioManager.playSound(R.raw.correct_sound)
                } else {
                    audioManager.playSound(R.raw.incorrect_sound)
                }
            } catch (e: Exception) {
                Log.e("GameViewModel", "Error reproduciendo sonido: ${e.message}")
            }
        }

        // Actualizar matches - guardamos si la combinación es correcta
        val newMatches = currentState.matches + (wordId to isCorrect)

        viewModelScope.launch {
            val timeSpent = System.currentTimeMillis() - currentState.startTime

            try {
                progressRepository.recordAttempt(
                    childName = _currentChild.value,
                    wordId = wordId,
                    isCorrect = isCorrect,
                    timeSpentMs = timeSpent
                )
            } catch (e: Exception) {
                Log.e("GameViewModel", "Error guardando progreso", e)
            }

            // Verificar si todas las palabras han sido emparejadas
            val allWordsMatched = currentState.words.all { word ->
                newMatches.containsKey(word.id)
            }

            if (allWordsMatched) {
                // Calcular puntuación final
                val correctMatches = newMatches.values.count { it == true }

                Log.d("GameViewModel", "Juego terminado. Correctas: $correctMatches de ${newMatches.size}")

                _gameState.value = GameState.Finished(
                    correctCount = correctMatches,
                    totalCount = currentState.words.size,
                    timeSpentMs = timeSpent
                )
            } else {
                // Continuar jugando
                _gameState.value = currentState.copy(matches = newMatches)
            }
        }
    }

    fun resetGame() {
        _gameState.value = GameState.Loading
    }

    // Limpiar recursos cuando el ViewModel sea destruido
    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }
}

sealed class GameState {
    object Loading : GameState()

    data class Playing(
        val words: List<Word>,
        val shuffledWords: List<Word>,
        val matches: Map<Int, Boolean>, // Map<wordId, isCorrect>
        val startTime: Long
    ) : GameState()

    data class Finished(
        val correctCount: Int,
        val totalCount: Int,
        val timeSpentMs: Long
    ) : GameState()
}