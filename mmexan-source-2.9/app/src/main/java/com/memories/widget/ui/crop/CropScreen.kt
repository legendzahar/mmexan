package com.memories.widget.ui.crop

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.RotateLeft
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.memories.widget.MemoriesApp
import com.memories.widget.domain.Crop
import com.memories.widget.domain.ShapeType
import com.memories.widget.domain.WidgetConfig
import com.memories.widget.render.CropMath
import com.memories.widget.render.ShapePaths
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropScreen(widgetId: Long, photoId: Long, onDone: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = context.applicationContext as MemoriesApp
    val scope = rememberCoroutineScope()

    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var config by remember { mutableStateOf<WidgetConfig?>(null) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offX by remember { mutableFloatStateOf(0f) }
    var offY by remember { mutableFloatStateOf(0f) }
    var rotation by remember { mutableIntStateOf(0) }

    LaunchedEffect(photoId) {
        val photo = app.repository.photo(photoId)
        config = app.repository.config(widgetId)
        if (photo != null) {
            zoom = photo.crop.zoom
            offX = photo.crop.offsetX
            offY = photo.crop.offsetY
            rotation = photo.crop.rotationQuarter
            bitmap = withContext(Dispatchers.IO) {
                runCatching { BitmapFactory.decodeFile(photo.path) }
                    .getOrNull()
                    ?.let { com.memories.widget.render.ImageBounds.trimTransparent(it) }
            }
        }
    }

    val aspect = config?.sizePreset?.aspect ?: 1f
    val shape = config?.shape ?: ShapeType.SQUIRCLE
    val radius = config?.cornerRadiusDp ?: 34f
    val density = androidx.compose.ui.platform.LocalDensity.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Кадрирование") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        scope.launch {
                            app.repository.updateCrop(photoId, Crop(zoom, offX, offY, rotation))
                            onDone()
                        }
                    }) { Text("Готово") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                val bmp = bitmap
                if (bmp == null) {
                    com.memories.widget.ui.MorphLoadingIndicator(modifier = Modifier.size(72.dp))
                } else {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(bmp, rotation) {
                                detectTransformGestures { _, pan, zoomChange, _ ->
                                    val newZoom = (zoom * zoomChange).coerceIn(1f, 5f)
                                    val geometry = CropMath.geometry(
                                        bmp,
                                        size.width.toFloat(),
                                        size.height.toFloat(),
                                        Crop(newZoom, 0f, 0f, rotation)
                                    )
                                    val nextX = if (geometry.maxOffsetX > 0f)
                                        (offX - pan.x / geometry.maxOffsetX).coerceIn(-1f, 1f) else 0f
                                    val nextY = if (geometry.maxOffsetY > 0f)
                                        (offY - pan.y / geometry.maxOffsetY).coerceIn(-1f, 1f) else 0f
                                    zoom = newZoom
                                    offX = nextX
                                    offY = nextY
                                }
                            }
                    ) {
                        val dst = RectF(0f, 0f, size.width, size.height)
                        val crop = Crop(zoom, offX, offY, rotation)
                        val matrix = CropMath.matrix(bmp, dst, crop)
                        drawIntoCanvas { canvas ->
                            val native = canvas.nativeCanvas
                            val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
                            native.save()
                            native.clipRect(dst)
                            com.memories.widget.render.PhotoPainter.draw(native, bmp, dst, crop, paint)
                            native.restore()

                            val path = ShapePaths.build(shape, dst, radius * density.density)
                            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                style = Paint.Style.STROKE
                                strokeWidth = 3f * density.density
                                color = android.graphics.Color.WHITE
                                alpha = 210
                            }
                            native.drawPath(path, stroke)
                        }
                    }
                }
            }

            Text(
                "Зум и панорамирование жестами, поворот — кнопками. " +
                    "Белая линия показывает, какая часть снимка попадёт в форму виджета.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { rotation = (rotation + 3) % 4 }) {
                    Icon(Icons.Outlined.RotateLeft, contentDescription = "Повернуть влево")
                }
                IconButton(onClick = { rotation = (rotation + 1) % 4 }) {
                    Icon(Icons.Outlined.RotateRight, contentDescription = "Повернуть вправо")
                }
                TextButton(onClick = {
                    zoom = 1f
                    offX = 0f
                    offY = 0f
                }) { Text("Сбросить") }
            }
        }
    }
}
