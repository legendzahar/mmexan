package com.memories.widget.render

import android.graphics.Path
import android.graphics.RectF
import com.memories.widget.domain.ShapeType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

object ShapePaths {

    fun build(shape: ShapeType, rect: RectF, cornerRadius: Float): Path = when (shape) {
        ShapeType.SQUARE -> roundRect(squareIn(rect), 0f)
        ShapeType.RECTANGLE -> roundRect(rect, cornerRadius.coerceAtMost(min(rect.width(), rect.height()) * 0.12f))
        ShapeType.CIRCLE -> Path().apply {
            addCircle(rect.centerX(), rect.centerY(), min(rect.width(), rect.height()) / 2f, Path.Direction.CW)
        }
        ShapeType.OVAL -> Path().apply { addOval(rect, Path.Direction.CW) }
        ShapeType.SQUIRCLE -> superEllipse(rect, 4f)
        ShapeType.HEART -> heart(squareIn(rect))
        ShapeType.STAR -> star(squareIn(rect), 5)
        ShapeType.FLOWER -> flower(squareIn(rect), 6)
        ShapeType.POLAROID -> roundRect(rect, cornerRadius.coerceAtMost(12f))
        ShapeType.BALL -> roundRect(squareIn(rect), min(rect.width(), rect.height()) / 2f)
        ShapeType.SNOWFLAKE -> star(squareIn(rect), 6, 0.56f)
    }

    fun squareIn(rect: RectF): RectF {
        val side = min(rect.width(), rect.height())
        val cx = rect.centerX()
        val cy = rect.centerY()
        return RectF(cx - side / 2f, cy - side / 2f, cx + side / 2f, cy + side / 2f)
    }

    private fun roundRect(rect: RectF, radius: Float): Path = Path().apply {
        addRoundRect(rect, radius, radius, Path.Direction.CW)
    }

    private fun superEllipse(rect: RectF, n: Float): Path {
        val path = Path()
        val cx = rect.centerX()
        val cy = rect.centerY()
        val a = rect.width() / 2f
        val b = rect.height() / 2f
        val steps = 160
        for (i in 0..steps) {
            val t = 2.0 * PI * i / steps
            val ct = cos(t)
            val st = sin(t)
            val x = cx + a * Math.signum(ct).toFloat() * abs(ct).toFloat().pow(2f / n)
            val y = cy + b * Math.signum(st).toFloat() * abs(st).toFloat().pow(2f / n)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    private fun heart(rect: RectF): Path {
        val w = rect.width()
        val h = rect.height()
        val x = rect.left
        val y = rect.top
        return Path().apply {
            moveTo(x + w * 0.50f, y + h * 0.96f)
            cubicTo(x + w * 0.10f, y + h * 0.66f, x + w * 0.00f, y + h * 0.30f, x + w * 0.18f, y + h * 0.14f)
            cubicTo(x + w * 0.33f, y + h * 0.02f, x + w * 0.46f, y + h * 0.10f, x + w * 0.50f, y + h * 0.24f)
            cubicTo(x + w * 0.54f, y + h * 0.10f, x + w * 0.67f, y + h * 0.02f, x + w * 0.82f, y + h * 0.14f)
            cubicTo(x + w * 1.00f, y + h * 0.30f, x + w * 0.90f, y + h * 0.66f, x + w * 0.50f, y + h * 0.96f)
            close()
        }
    }

    private fun star(rect: RectF, points: Int, innerFactor: Float = 0.44f): Path {
        val path = Path()
        val cx = rect.centerX()
        val cy = rect.centerY()
        val outer = min(rect.width(), rect.height()) / 2f
        val inner = outer * innerFactor
        val step = PI / points
        for (i in 0 until points * 2) {
            val angle = -PI / 2 + i * step
            val r = if (i % 2 == 0) outer else inner
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    private fun flower(rect: RectF, petals: Int): Path {
        val path = Path()
        val cx = rect.centerX()
        val cy = rect.centerY()
        val radius = min(rect.width(), rect.height()) / 2f
        val steps = 320
        for (i in 0..steps) {
            val t = 2.0 * PI * i / steps
            val r = radius * (0.72f + 0.28f * cos(petals * t).toFloat())
            val x = cx + (r * cos(t)).toFloat()
            val y = cy + (r * sin(t)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }
}
