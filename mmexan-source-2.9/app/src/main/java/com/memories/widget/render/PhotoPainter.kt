package com.memories.widget.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import com.memories.widget.domain.Crop
import kotlin.math.max
import kotlin.math.roundToInt

object PhotoPainter {

    fun draw(canvas: Canvas, source: Bitmap, dst: RectF, crop: Crop, paint: Paint) {
        val quarter = CropMath.quarter(crop)
        val base = if (quarter == 0) source else rotate(source, quarter)
        try {
            drawCover(canvas, base, dst, crop, paint)
        } finally {
            if (base !== source) base.recycle()
        }
    }

    private fun drawCover(canvas: Canvas, bitmap: Bitmap, dst: RectF, crop: Crop, paint: Paint) {
        if (dst.width() <= 0f || dst.height() <= 0f) return
        val geometry = CropMath.geometry(bitmap, dst.width(), dst.height(), crop.copy(rotationQuarter = 0))
        if (geometry.scale <= 0f) return

        val windowW = dst.width() / geometry.scale
        val windowH = dst.height() / geometry.scale
        val centerX = bitmap.width / 2f - geometry.dx / geometry.scale
        val centerY = bitmap.height / 2f - geometry.dy / geometry.scale
        val left = (centerX - windowW / 2f).coerceIn(0f, max(0f, bitmap.width - windowW))
        val top = (centerY - windowH / 2f).coerceIn(0f, max(0f, bitmap.height - windowH))

        val src = Rect(
            left.roundToInt().coerceIn(0, bitmap.width - 1),
            top.roundToInt().coerceIn(0, bitmap.height - 1),
            0,
            0
        )
        src.right = (left + windowW).roundToInt().coerceIn(src.left + 1, bitmap.width)
        src.bottom = (top + windowH).roundToInt().coerceIn(src.top + 1, bitmap.height)

        canvas.drawBitmap(bitmap, src, dst, paint)
    }

    private fun rotate(source: Bitmap, quarter: Int): Bitmap {
        val matrix = Matrix().apply { postRotate(quarter * 90f) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }
}
