package com.educacion.domangame.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository: Intermediario entre la UI y la base de datos.
 * Ventaja: Si cambias de base de datos, solo modificas esto.
 */
class WordRepository(private val wordDao: WordDao) {

    val allWords: Flow<List<Word>> = wordDao.getAllWords()

    fun getWordsByCategory(category: String): Flow<List<Word>> {
        return wordDao.getWordsByCategory(category)
    }

    fun getWordsByDifficulty(level: Int): Flow<List<Word>> {
        return wordDao.getWordsByDifficulty(level)
    }

    suspend fun insert(word: Word) {
        wordDao.insertWord(word)
    }

    suspend fun insertMultiple(words: List<Word>) {
        wordDao.insertWords(words)
    }

    suspend fun delete(word: Word) {
        wordDao.deleteWord(word)
    }

    /**
     * Palabras de ejemplo para empezar.
     * En una app real, vendrían de un servidor.
     */
    suspend fun initializeSampleWords() {
        val sampleWords = listOf(
            Word(text = "MAMÁ", category = "familia", imageUrl = "mama", difficulty = 1),
            Word(text = "PAPÁ", category = "familia", imageUrl = "papa", difficulty = 1),
            Word(text = "AGUA", category = "bebidas", imageUrl = "agua", difficulty = 1),
            Word(text = "SOL", category = "naturaleza", imageUrl = "sol", difficulty = 1),
            Word(text = "GATO", category = "animales", imageUrl = "gato", difficulty = 1),
            Word(text = "PERRO", category = "animales", imageUrl = "perro", difficulty = 1),
            Word(text = "CASA", category = "lugares", imageUrl = "casa", difficulty = 1),
            Word(text = "PELOTA", category = "juguetes", imageUrl = "pelota", difficulty = 2)
        )
        insertMultiple(sampleWords)
    }
}