package com.educacion.domangame.utils

import android.content.Context
import androidx.annotation.DrawableRes

object ImageHelper {

    /**
     * Obtiene el ID del recurso drawable de forma segura.
     */
    @DrawableRes
    fun getImageResourceId(context: Context, imageName: String): Int {
        val resourceId = context.resources.getIdentifier(
            imageName,
            "drawable",
            context.packageName
        )

        return if (resourceId != 0) {
            resourceId
        } else {
            android.R.drawable.ic_menu_gallery
        }
    }

    /**
     * Verifica si un drawable existe
     */
    fun drawableExists(context: Context, imageName: String): Boolean {
        val resourceId = context.resources.getIdentifier(
            imageName,
            "drawable",
            context.packageName
        )
        return resourceId != 0
    }
}