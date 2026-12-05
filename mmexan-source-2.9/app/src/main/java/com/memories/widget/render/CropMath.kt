package com.memories.widget.render

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.RectF
import com.memories.widget.domain.Crop
import kotlin.math.max

data class CropGeometry(
    val scale: Float,
    val scaledWidth: Float,
    val scaledHeight: Float,
    val maxOffsetX: Float,
    val maxOffsetY: Float,
    val dx: Float,
    val dy: Float
)

object CropMath {

    fun quarter(crop: Crop): Int = ((crop.rotationQuarter % 4) + 4) % 4

    fun geometry(bitmap: Bitmap, dstWidth: Float, dstHeight: Float, crop: Crop): CropGeometry {
        val q = quarter(crop)
        val swapped = q % 2 == 1
        val bw = (if (swapped) bitmap.height else bitmap.width).toFloat()
        val bh = (if (swapped) bitmap.width else bitmap.height).toFloat()
        if (bw <= 0f || bh <= 0f || dstWidth <= 0f || dstHeight <= 0f) {
            return CropGeometry(1f, dstWidth, dstHeight, 0f, 0f, 0f, 0f)
        }
        val base = max(dstWidth / bw, dstHeight / bh)
        val scale = base * crop.zoom.coerceIn(1f, 6f)
        val sw = bw * scale
        val sh = bh * scale
        val maxDx = max(0f, (sw - dstWidth) / 2f)
        val maxDy = max(0f, (sh - dstHeight) / 2f)
        return CropGeometry(
            scale = scale,
            scaledWidth = sw,
            scaledHeight = sh,
            maxOffsetX = maxDx,
            maxOffsetY = maxDy,
            dx = -crop.offsetX.coerceIn(-1f, 1f) * maxDx,
            dy = -crop.offsetY.coerceIn(-1f, 1f) * maxDy
        )
    }

    fun matrix(bitmap: Bitmap, dst: RectF, crop: Crop): Matrix {
        val g = geometry(bitmap, dst.width(), dst.height(), crop)
        return Matrix().apply {
            postTranslate(-bitmap.width / 2f, -bitmap.height / 2f)
            postRotate(quarter(crop) * 90f)
            postScale(g.scale, g.scale)
            postTranslate(
                dst.centerX() - g.scaledWidth / 2f + g.dx,
                dst.centerY() - g.scaledHeight / 2f + g.dy
            )
        }
    }
}
