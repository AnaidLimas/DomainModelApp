package com.educacion.domangame.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_progress")
data class ChildProgress(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val childName: String,
    val wordId: Int,
    val isCorrect: Boolean,
    val timeSpentMs: Long,
    val timestamp: Long = System.currentTimeMillis()
)