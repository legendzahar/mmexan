package com.memories.widget.ui.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddToHomeScreen
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.memories.widget.MemoriesApp
import com.memories.widget.domain.Photo
import com.memories.widget.domain.WidgetConfig
import com.memories.widget.render.WidgetRenderer
import com.memories.widget.ui.SkeletonBlock
import com.memories.widget.ui.bouncyClickable
import com.memories.widget.ui.editor.PreviewStage
import com.memories.widget.ui.findActivity
import com.memories.widget.widget.WidgetPinner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    configId: Long,
    onDone: () -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val app = context.applicationContext as MemoriesApp
    val scope = rememberCoroutineScope()

    var config by remember { mutableStateOf<WidgetConfig?>(null) }
    var photo by remember { mutableStateOf<Photo?>(null) }
    var photoCount by remember { mutableStateOf(-1) }
    var pinFailed by remember { mutableStateOf(false) }

    LaunchedEffect(configId) {
        config = app.repository.config(configId)
        val photos = app.repository.photos(configId)
        photo = photos.firstOrNull()
        photoCount = photos.size
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Виджет сохранён", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    TextButton(onClick = onDone) { Text("Закрыть") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            config?.let { current ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    PreviewStage(
                        config = current,
                        photo = photo,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    )
                }
                Text(
                    "id: $configId · фото: $photoCount · файл: ${if (photo?.let { java.io.File(it.path).exists() } == true) "ок" else "нет"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } ?: SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = RoundedCornerShape(26.dp)
            )

            if (photoCount == 0) {
                Text(
                    "В конфигурации нет фотографий — вернитесь в конструктор и добавьте их.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            Text(
                "Остался один шаг",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Нажмите кнопку — Android предложит поставить виджет на главный экран.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .bouncyClickable {
                        val targetActivity = activity
                        if (targetActivity == null) {
                            pinFailed = true
                        } else {
                            scope.launch {
                                val preview = config?.let { current ->
                                    withContext(Dispatchers.Default) {
                                        runCatching {
                                            WidgetRenderer.render(
                                                app,
                                                current,
                                                photo,
                                                480,
                                                (480 / current.sizePreset.aspect).toInt().coerceAtLeast(240)
                                            )
                                        }.getOrNull()
                                    }
                                }
                                if (!WidgetPinner.requestPin(targetActivity, configId, preview)) {
                                    pinFailed = true
                                }
                            }
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.AddToHomeScreen, contentDescription = null)
                    Text("  Установить на экран")
                }
            }

            if (pinFailed) {
                Text(
                    "Системное окно недоступно на этом лаунчере — добавьте виджет вручную.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            ManualSteps()

            TextButton(onClick = onEdit) { Text("Вернуться в конструктор") }
            TextButton(onClick = onDone) { Text("Готово") }
        }
    }
}

@Composable
private fun ManualSteps() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Если лаунчер не поддерживает",
                style = MaterialTheme.typography.titleSmall
            )
            Step(1, "Долго нажмите на свободное место рабочего стола")
            Step(2, "Выберите «Виджеты» и найдите «Воспоминания»")
            Step(3, "Перетащите виджет и растяните до нужного размера")
        }
    }
}

@Composable
private fun Step(number: Int, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "$number",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}
