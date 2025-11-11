package com.educacion.domangame.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Esta clase representa una palabra del juego.
 * Piensa en ella como una ficha de inventario:
 * cada palabra tiene su ID, texto, categoría y nombre de imagen.
 */
@Entity(tableName = "words")
data class Word(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val text: String,           // Ejemplo: "MAMÁ"
    val category: String,       // Ejemplo: "familia"
    val imageUrl: String,       // Nombre del archivo (sin extensión)
    val difficulty: Int = 1     // 1=fácil, 2=medio, 3=difícil
)