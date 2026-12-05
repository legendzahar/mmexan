package com.memories.widget.render

import android.content.Context
import android.os.Build

object DynamicAccent {

    const val WALLPAPER = 0

    fun isWallpaper(color: Int): Boolean = color == WALLPAPER

    fun resolve(context: Context, color: Int): Int {
        if (color != WALLPAPER) return color
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return runCatching { context.getColor(android.R.color.system_accent1_500) }
                .getOrDefault(0xFFFFFFFF.toInt())
        }
        return 0xFFFFFFFF.toInt()
    }
}
