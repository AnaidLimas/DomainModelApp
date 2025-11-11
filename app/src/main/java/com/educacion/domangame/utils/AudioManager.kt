package com.educacion.domangame.utils

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AudioManager(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null

    suspend fun playSound(soundResId: Int) {
        withContext(Dispatchers.IO) {
            try {
                // Liberar el MediaPlayer anterior si existe
                mediaPlayer?.release()

                mediaPlayer = MediaPlayer.create(context, soundResId)
                mediaPlayer?.let { player ->
                    player.setOnCompletionListener {
                        it.release()
                        mediaPlayer = null
                    }
                    player.start()
                }
            } catch (e: Exception) {
                Log.e("AudioManager", "Error reproduciendo sonido", e)
            }
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
}