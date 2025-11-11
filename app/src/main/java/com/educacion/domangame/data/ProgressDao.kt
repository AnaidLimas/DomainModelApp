package com.educacion.domangame.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM child_progress WHERE childName = :childName")
    fun getProgressByChild(childName: String): Flow<List<ChildProgress>>

    @Query("SELECT * FROM child_progress WHERE childName = :childName AND timestamp >= :startDate")
    fun getRecentProgress(childName: String, startDate: Long): Flow<List<ChildProgress>>

    @Query("SELECT (SUM(CASE WHEN isCorrect = 1 THEN 1 ELSE 0 END) * 100.0 / COUNT(*)) FROM child_progress WHERE childName = :childName")
    suspend fun getSuccessRate(childName: String): Double?

    @Insert
    suspend fun insertProgress(progress: ChildProgress)

    @Query("DELETE FROM child_progress WHERE childName = :childName")
    suspend fun deleteProgressByChild(childName: String)
}