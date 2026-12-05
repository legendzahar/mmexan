package com.memories.widget.ui.viewer

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.memories.widget.MemoriesApp
import com.memories.widget.domain.Photo
import com.memories.widget.render.TextTools
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PhotoViewerScreen(photoId: Long, onClose: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as MemoriesApp

    var photos by remember { mutableStateOf<List<Photo>>(emptyList()) }
    var index by remember { mutableIntStateOf(0) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(photoId) {
        val photo = app.repository.photo(photoId) ?: return@LaunchedEffect
        val list = app.repository.photos(photo.widgetId)
        photos = list
        index = list.indexOfFirst { it.id == photoId }.coerceAtLeast(0)
    }

    LaunchedEffect(photos, index) {
        val photo = photos.getOrNull(index) ?: return@LaunchedEffect
        bitmap = withContext(Dispatchers.IO) {
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            runCatching { BitmapFactory.decodeFile(photo.path, options) }.getOrNull()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
            }
            Text(
                "Воспоминание",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Box(modifier = Modifier.padding(12.dp))
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            photos.getOrNull(index)?.takenAt?.let { millis ->
                Text(TextTools.formatDate(millis), color = Color.White, style = MaterialTheme.typography.bodyMedium)
            }
            if (photos.size > 1) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(onClick = { index = (index - 1 + photos.size).mod(photos.size) }) {
                        Icon(Icons.Outlined.ChevronLeft, contentDescription = "Предыдущее", tint = Color.White)
                    }
                    Text(
                        "${index + 1} / ${photos.size}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                    IconButton(onClick = { index = (index + 1).mod(photos.size) }) {
                        Icon(Icons.Outlined.ChevronRight, contentDescription = "Следующее", tint = Color.White)
                    }
                }
            }
        }
    }
}
