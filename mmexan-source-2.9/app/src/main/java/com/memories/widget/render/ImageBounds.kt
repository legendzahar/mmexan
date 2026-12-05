package com.memories.widget.render

import android.graphics.Bitmap
import kotlin.math.max
import kotlin.math.min

object ImageBounds {

    fun trimTransparent(source: Bitmap): Bitmap {
        if (!source.hasAlpha()) return source
        val width = source.width
        val height = source.height
        if (width < 8 || height < 8) return source

        val step = max(1, min(width, height) / 400)
        var left = width
        var top = height
        var right = -1
        var bottom = -1
        val row = IntArray(width)

        var y = 0
        while (y < height) {
            val read = runCatching { source.getPixels(row, 0, width, 0, y, width, 1) }.isSuccess
            if (!read) return source
            var x = 0
            while (x < width) {
                if ((row[x] ushr 24) > 8) {
                    if (x < left) left = x
                    if (x > right) right = x
                    if (y < top) top = y
                    if (y > bottom) bottom = y
                }
                x += step
            }
            y += step
        }

        if (right < left || bottom < top) return source

        left = (left - step).coerceAtLeast(0)
        top = (top - step).coerceAtLeast(0)
        right = (right + step).coerceAtMost(width - 1)
        bottom = (bottom + step).coerceAtMost(height - 1)

        val cropWidth = right - left + 1
        val cropHeight = bottom - top + 1
        if (cropWidth >= (width * 0.94f).toInt() && cropHeight >= (height * 0.94f).toInt()) {
            return source
        }

        val cropped = runCatching {
            Bitmap.createBitmap(source, left, top, cropWidth, cropHeight)
        }.getOrNull() ?: return source

        if (cropped !== source) source.recycle()
        return cropped
    }
}
