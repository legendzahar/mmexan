package com.memories.widget.ui.editor

import android.app.WallpaperManager
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.memories.widget.domain.Photo
import com.memories.widget.domain.WidgetConfig
import com.memories.widget.render.WidgetRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun LivePreview(
    config: WidgetConfig,
    photo: Photo?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val aspect = config.sizePreset.aspect
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    val signature = remember(config, photo) {
        config.renderSignature(photo, 900, (900 / aspect).toInt())
    }

    LaunchedEffect(signature) {
        delay(140)
        val width = 900
        val height = (width / aspect).toInt().coerceAtLeast(240)
        bitmap = withContext(Dispatchers.Default) {
            runCatching { WidgetRenderer.render(context, config, photo, width, height) }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(aspect)
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        AnimatedContent(
            targetState = bitmap,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.97f)) togetherWith fadeOut(tween(160))
            },
            label = "previewFrame",
            modifier = Modifier.fillMaxSize()
        ) { frame ->
            if (frame != null) {
                Image(
                    bitmap = frame.asImageBitmap(),
                    contentDescription = "Предпросмотр виджета",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun PreviewStage(
    config: WidgetConfig,
    photo: Photo?,
    modifier: Modifier = Modifier
) {
    val wallpaper = rememberWallpaper()

    Box(modifier = modifier) {
        if (wallpaper != null) {
            Image(
                bitmap = wallpaper.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            DesktopBackdrop(Modifier.fillMaxSize())
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.16f))
        )

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.72f)
                .shadow(22.dp, RoundedCornerShape(24.dp))
        ) {
            LivePreview(config = config, photo = photo, modifier = Modifier.fillMaxWidth())
        }

        Text(
            text = "Предпросмотр на рабочем столе",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        )
    }
}

@Composable
private fun rememberWallpaper(): Bitmap? {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(Unit) {
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                val drawable = WallpaperManager.getInstance(context).drawable ?: return@runCatching null
                drawable.toBitmap(width = 720, height = 1280)
            }.getOrNull()
        }
    }
    return bitmap
}

@Composable
private fun DesktopBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF342C3B), Color(0xFF16121C))))
        val columns = 4
        val rows = 6
        val gap = 10.dp.toPx()
        val cell = (size.width - gap * (columns + 1)) / columns
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.055f),
                    topLeft = Offset(gap + column * (cell + gap), gap + row * (cell + gap)),
                    size = Size(cell, cell),
                    cornerRadius = CornerRadius(cell * 0.22f)
                )
            }
        }
    }
}
