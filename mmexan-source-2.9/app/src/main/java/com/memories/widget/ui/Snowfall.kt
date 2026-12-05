package com.memories.widget.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Flake(
    val x: Float,
    val radius: Float,
    val speed: Float,
    val offset: Float,
    val drift: Float,
    val phase: Float
)

@Composable
fun Snowfall(
    modifier: Modifier = Modifier,
    count: Int = 42,
    color: Color = Color.White
) {
    val transition = rememberInfiniteTransition(label = "snowfall")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowfallTime"
    )
    val flakes = remember(count) {
        List(count) {
            Flake(
                x = Random.nextFloat(),
                radius = 1.2f + Random.nextFloat() * 3.4f,
                speed = 0.35f + Random.nextFloat() * 0.65f,
                offset = Random.nextFloat(),
                drift = 0.02f + Random.nextFloat() * 0.06f,
                phase = Random.nextFloat() * 2f * PI.toFloat()
            )
        }
    }

    Canvas(modifier = modifier) {
        flakes.forEach { flake ->
            val y = ((time * flake.speed + flake.offset) % 1f) * (size.height + 60f) - 30f
            val x = flake.x * size.width +
                sin((time * 4f * PI + flake.phase)).toFloat() * flake.drift * size.width
            drawCircle(
                color = color.copy(alpha = 0.55f),
                radius = flake.radius,
                center = Offset(x, y)
            )
        }
    }
}

private data class BurstParticle(
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color,
    val delay: Float
)

@Composable
fun SnowBurst(
    center: Offset,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(center) {
        progress.animateTo(1f, tween(900, easing = LinearEasing))
        onFinished()
    }
    val particles = remember(center) {
        List(72) {
            val angle = (Random.nextFloat() * 2f * PI.toFloat()).toDouble()
            val speed = 160f + Random.nextFloat() * 620f
            BurstParticle(
                vx = cos(angle).toFloat() * speed,
                vy = sin(angle).toFloat() * speed - 280f,
                radius = 1.5f + Random.nextFloat() * 3.5f,
                color = if (Random.nextBoolean()) Color.White else Color(0xFFBFE4FF),
                delay = Random.nextFloat() * 0.08f
            )
        }
    }

    Canvas(modifier = modifier) {
        val p = progress.value
        particles.forEach { particle ->
            val t = ((p - particle.delay) / (1f - particle.delay)).coerceIn(0f, 1f)
            if (t <= 0f) return@forEach
            val x = center.x + particle.vx * t
            val y = center.y + particle.vy * t + 900f * t * t
            drawCircle(
                color = particle.color.copy(alpha = (1f - t).coerceIn(0f, 1f)),
                radius = particle.radius * (1f - 0.3f * t),
                center = Offset(x, y)
            )
        }
    }
}
