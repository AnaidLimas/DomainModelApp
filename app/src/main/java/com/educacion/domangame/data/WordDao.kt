package com.educacion.domangame.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO: Define las operaciones que podemos hacer con las palabras.
 * Como el menú de opciones de un cajero automático:
 * - Consultar saldo (getAllWords)
 * - Depositar (insertWord)
 * - Retirar (deleteWord)
 */
@Dao
interface WordDao {

    // Flow: Los datos se actualizan automáticamente
    @Query("SELECT * FROM words ORDER BY category, text")
    fun getAllWords(): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE category = :category")
    fun getWordsByCategory(category: String): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE difficulty = :level")
    fun getWordsByDifficulty(level: Int): Flow<List<Word>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: Word)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<Word>)

    @Delete
    suspend fun deleteWord(word: Word)

    @Query("DELETE FROM words")
    suspend fun deleteAllWords()
}