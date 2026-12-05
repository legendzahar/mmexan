package com.memories.widget.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Spark(
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val spin: Float,
    val delay: Float,
    val star: Boolean
)

@Composable
fun StarBurst(
    center: Offset,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(center) {
        progress.animateTo(1f, tween(2400, easing = LinearEasing))
        onFinished()
    }
    val palette = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.secondary,
        Color(0xFFFFD54F),
        Color(0xFFFFF3C4)
    )
    val sparks = remember(center) {
        List(54) { index ->
            val angle = (Random.nextFloat() * 2f * PI.toFloat()).toDouble()
            val speed = 200f + Random.nextFloat() * 920f
            Spark(
                vx = cos(angle).toFloat() * speed,
                vy = sin(angle).toFloat() * speed - 240f,
                radius = 6f + Random.nextFloat() * 16f,
                color = palette[index % palette.size],
                spin = -240f + Random.nextFloat() * 480f,
                delay = Random.nextFloat() * 0.12f,
                star = Random.nextFloat() > 0.2f
            )
        }
    }
    Canvas(modifier) {
        val p = progress.value
        sparks.forEach { spark ->
            val t = ((p - spark.delay) / (1f - spark.delay)).coerceIn(0f, 1f)
            if (t <= 0f) return@forEach
            val x = center.x + spark.vx * t
            val y = center.y + spark.vy * t + 760f * t * t
            val alpha = (1f - t * t).coerceIn(0f, 1f)
            val radius = spark.radius * (1f - 0.35f * t)
            if (spark.star) {
                rotate(degrees = spark.spin * t, pivot = Offset(x, y)) {
                    drawPath(starPath(x, y, radius), spark.color.copy(alpha = alpha))
                }
            } else {
                drawCircle(
                    color = spark.color.copy(alpha = alpha),
                    radius = radius * 0.32f,
                    center = Offset(x, y)
                )
            }
        }
    }
}

private fun starPath(cx: Float, cy: Float, radius: Float): Path {
    val path = Path()
    val points = 5
    val inner = radius * 0.44f
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) radius else inner
        val angle = (-PI / 2 + i * PI / points).toFloat()
        val x = cx + r * cos(angle)
        val y = cy + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
