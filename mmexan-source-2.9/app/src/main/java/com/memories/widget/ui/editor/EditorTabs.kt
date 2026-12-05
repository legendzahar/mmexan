package com.memories.widget.ui.editor

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.PhotoFilter
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.memories.widget.domain.FrameStyle
import com.memories.widget.domain.Photo
import com.memories.widget.domain.PhotoFilter
import com.memories.widget.domain.PhotoMode
import com.memories.widget.domain.RotationOrder
import com.memories.widget.domain.ShapeType
import com.memories.widget.domain.TapAction
import com.memories.widget.domain.TextFont
import com.memories.widget.domain.TextPlacement
import com.memories.widget.domain.UpdateInterval
import com.memories.widget.domain.WidgetConfig
import com.memories.widget.domain.WidgetSizePreset
import com.memories.widget.render.ShapePaths
import com.memories.widget.ui.BadgePill
import com.memories.widget.ui.ChoiceRow
import com.memories.widget.ui.ColorRow
import com.memories.widget.ui.EmojiRow
import com.memories.widget.ui.PaletteColors
import com.memories.widget.ui.FramePaletteColors
import com.memories.widget.ui.SectionCard
import com.memories.widget.ui.SliderRow
import com.memories.widget.ui.StickerPalette
import com.memories.widget.ui.bouncyClickable
import com.memories.widget.ui.label
import com.memories.widget.ui.rememberTick
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

private enum class EditorTab(val title: String, val icon: ImageVector) {
    PHOTOS("Фото", Icons.Outlined.PhotoLibrary),
    SHAPE("Форма", Icons.Outlined.CropSquare),
    FRAME("Рамка", Icons.Outlined.PhotoFilter),
    TEXT("Текст", Icons.Outlined.TextFields),
    SETTINGS("Ещё", Icons.Outlined.Tune)
}

@Composable
fun EditorPanel(
    modifier: Modifier = Modifier,
    config: WidgetConfig,
    photos: List<Photo>,
    importing: Boolean,
    onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit,
    onPick: () -> Unit,
    onDemo: () -> Unit,
    onPhotoClick: (Photo) -> Unit
) {
    val tick = rememberTick()
    var tab by remember { mutableIntStateOf(0) }

    fun select(index: Int) {
        if (index != tab && index in EditorTab.entries.indices) {
            tick()
            tab = index
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = EditorTab.entries[tab].title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${tab + 1} / ${EditorTab.entries.size}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TabRow(
            selectedTabIndex = tab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            EditorTab.entries.forEachIndexed { index, editorTab ->
                Tab(
                    selected = tab == index,
                    onClick = { select(index) },
                    icon = { Icon(editorTab.icon, contentDescription = editorTab.title) }
                )
            }
        }

        AnimatedContent(
            targetState = tab,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(initialScale = 0.97f)) togetherWith fadeOut(tween(140))
            },
            label = "editorTab",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(page) {
                        var total = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { total = 0f },
                            onDragEnd = {
                                if (total < -90f) select(page + 1)
                                else if (total > 90f) select(page - 1)
                            },
                            onHorizontalDrag = { _, dragAmount -> total += dragAmount }
                        )
                    }
            ) {
                when (EditorTab.entries[page]) {
                    EditorTab.PHOTOS -> PhotosTab(config, photos, importing, onUpdate, onPick, onDemo, onPhotoClick)
                    EditorTab.SHAPE -> ShapeTab(config, onUpdate)
                    EditorTab.FRAME -> FrameTab(config, onUpdate)
                    EditorTab.TEXT -> TextTab(config, onUpdate)
                    EditorTab.SETTINGS -> SettingsTab(config, onUpdate)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhotosTab(
    config: WidgetConfig,
    photos: List<Photo>,
    importing: Boolean,
    onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit,
    onPick: () -> Unit,
    onDemo: () -> Unit,
    onPhotoClick: (Photo) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ChoiceRow(
            items = PhotoMode.entries,
            selected = config.photoMode,
            label = { it.label() },
            onSelect = { mode -> onUpdate { it.copy(photoMode = mode) } }
        )
        Text(
            text = if (config.photoMode == PhotoMode.GALLERY)
                "Все выбранные снимки будут меняться по таймеру."
            else
                "Строго один снимок, без автосмены.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (photos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Пока нет фотографий",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                photos.forEachIndexed { index, photo ->
                    Box {
                        PhotoThumb(
                            path = photo.path,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onPhotoClick(photo) }
                        )
                        BadgePill(
                            text = "${index + 1}",
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(5.dp)
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .bouncyClickable(enabled = !importing, onClick = onPick)
        ) {
            Row(
                modifier = Modifier.padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
                Text(if (importing) "  Импорт…" else "  Добавить фото")
            }
        }
        Text(
            "Снимки копируются в приложение и сжимаются до 1600 px — оригинал в галерее можно удалить, виджет не сломается.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(
            onClick = onDemo,
            enabled = !importing,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Добавить демо-фото из приложения")
        }
    }
}

@Composable
private fun PhotoThumb(path: String, modifier: Modifier = Modifier) {
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
            .data(java.io.File(path))
            .crossfade(true)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,
        loading = { com.memories.widget.ui.SkeletonBlock(Modifier.fillMaxSize()) },
        error = { com.memories.widget.ui.SkeletonBlock(Modifier.fillMaxSize()) }
    )
}

@Composable
private fun ShapeTab(config: WidgetConfig, onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ShapeCarousel(selected = config.shape) { shape -> onUpdate { it.copy(shape = shape) } }

        SectionCard("Размер по умолчанию", "На рабочем столе виджет можно растянуть — он перерисуется") {
            ChoiceRow(
                items = WidgetSizePreset.entries,
                selected = config.sizePreset,
                label = { "${it.title} · ${it.spanX}×${it.spanY}" },
                onSelect = { preset -> onUpdate { it.copy(sizePreset = preset) } }
            )
        }

        SectionCard("Геометрия") {
            if (config.shape == ShapeType.SQUIRCLE) {
                SliderRow(
                    label = "Скругление",
                    value = config.cornerRadiusDp,
                    range = 0f..80f,
                    valueText = "${config.cornerRadiusDp.toInt()} dp",
                    onChange = { value -> onUpdate { it.copy(cornerRadiusDp = value) } }
                )
            }
            SliderRow(
                label = "Отступ от края",
                value = config.paddingDp,
                range = 0f..24f,
                valueText = "${config.paddingDp.toInt()} dp",
                onChange = { value -> onUpdate { it.copy(paddingDp = value) } }
            )
        }
    }
}

@Composable
private fun FrameTab(config: WidgetConfig, onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionCard("Рамка") {
            ChoiceRow(
                items = FrameStyle.entries,
                selected = config.frameStyle,
                label = { it.label() },
                onSelect = { style -> onUpdate { it.copy(frameStyle = style) } }
            )
            if (config.frameStyle != FrameStyle.NONE && config.frameStyle != FrameStyle.FILM) {
                SliderRow(
                    label = "Толщина",
                    value = config.frameWidthDp,
                    range = 0f..20f,
                    valueText = String.format(Locale.US, "%.0f dp", config.frameWidthDp),
                    onChange = { value -> onUpdate { it.copy(frameWidthDp = value) } }
                )
                Text("Цвет", style = MaterialTheme.typography.bodyMedium)
                ColorRow(
                    colors = FramePaletteColors,
                    selected = config.frameColor,
                    onSelect = { color -> onUpdate { it.copy(frameColor = color) } }
                )
                Text(
                    "Первый кружок — цвет из обоев (Material You).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (config.frameStyle == FrameStyle.GRADIENT || config.frameStyle == FrameStyle.DOUBLE) {
                    Text("Второй цвет", style = MaterialTheme.typography.bodyMedium)
                    ColorRow(
                        colors = FramePaletteColors,
                        selected = config.frameColor2,
                        onSelect = { color -> onUpdate { it.copy(frameColor2 = color) } }
                    )
                }
            }
        }

        SectionCard("Тень") {
            SwitchRow(
                title = "Тень под фотографией",
                checked = config.shadowEnabled,
                onChange = { value -> onUpdate { it.copy(shadowEnabled = value) } }
            )
            if (config.shadowEnabled) {
                SliderRow(
                    label = "Размер тени",
                    value = config.shadowRadiusDp,
                    range = 0f..36f,
                    valueText = "${config.shadowRadiusDp.toInt()} dp",
                    onChange = { value -> onUpdate { it.copy(shadowRadiusDp = value) } }
                )
            }
        }

        SectionCard("Фильтр") {
            ChoiceRow(
                items = PhotoFilter.entries,
                selected = config.filter,
                label = { it.label() },
                onSelect = { filter -> onUpdate { it.copy(filter = filter) } }
            )
            SliderRow(
                label = "Яркость",
                value = config.brightness,
                range = -0.35f..0.35f,
                valueText = String.format(Locale.US, "%+.2f", config.brightness),
                onChange = { value -> onUpdate { it.copy(brightness = value) } }
            )
            SliderRow(
                label = "Контраст",
                value = config.contrast,
                range = 0.5f..1.6f,
                valueText = String.format(Locale.US, "%.2f", config.contrast),
                onChange = { value -> onUpdate { it.copy(contrast = value) } }
            )
        }
    }
}

@Composable
private fun TextTab(config: WidgetConfig, onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionCard("Подписи", "По умолчанию виджет чистый — только фотография") {
            SwitchRow(
                title = "Добавить подпись / дату",
                checked = config.textEnabled,
                onChange = { enabled -> onUpdate { it.copy(textEnabled = enabled) } }
            )
            AnimatedVisibility(visible = config.textEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = config.title,
                        onValueChange = { value -> onUpdate { it.copy(title = value) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Заголовок") }
                    )
                    OutlinedTextField(
                        value = config.note,
                        onValueChange = { value -> onUpdate { it.copy(note = value) } },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        label = { Text("Заметка") }
                    )
                    Text("Выравнивание", style = MaterialTheme.typography.bodyMedium)
                    ChoiceRow(
                        items = TextPlacement.entries,
                        selected = config.textPlacement,
                        label = { it.label() },
                        onSelect = { placement -> onUpdate { it.copy(textPlacement = placement) } }
                    )
                    SwitchRow(
                        title = "Дата съёмки из EXIF",
                        checked = config.showDate,
                        onChange = { value -> onUpdate { it.copy(showDate = value) } }
                    )
                    SwitchRow(
                        title = "Счётчик «Прошло X дней»",
                        checked = config.showCounter,
                        onChange = { value -> onUpdate { it.copy(showCounter = value) } }
                    )
                }
            }
        }

        AnimatedVisibility(visible = config.textEnabled) {
            SectionCard("Оформление") {
                Text("Шрифт", style = MaterialTheme.typography.bodyMedium)
                ChoiceRow(
                    items = TextFont.entries,
                    selected = config.font,
                    label = { it.label() },
                    onSelect = { font -> onUpdate { it.copy(font = font) } }
                )
                Text("Цвет текста", style = MaterialTheme.typography.bodyMedium)
                ColorRow(
                    colors = PaletteColors,
                    selected = config.textColor,
                    onSelect = { color -> onUpdate { it.copy(textColor = color) } }
                )
                SliderRow(
                    label = "Плашка под текстом",
                    value = config.plateAlpha,
                    range = 0f..1f,
                    valueText = "${(config.plateAlpha * 100).toInt()} %",
                    onChange = { value -> onUpdate { it.copy(plateAlpha = value) } }
                )
                Text("Стикер", style = MaterialTheme.typography.bodyMedium)
                EmojiRow(
                    emojis = StickerPalette,
                    selected = config.sticker,
                    onSelect = { emoji -> onUpdate { it.copy(sticker = emoji) } }
                )
            }
        }
    }
}

@Composable
private fun SettingsTab(config: WidgetConfig, onUpdate: ((WidgetConfig) -> WidgetConfig) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionCard("Название") {
            OutlinedTextField(
                value = config.name,
                onValueChange = { value -> onUpdate { it.copy(name = value) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Как назвать виджет") }
            )
        }

        SectionCard(
            "Показ",
            if (config.photoMode == PhotoMode.SINGLE) "Для одного фото автосмена отключена" else "WorkManager работает без запущенного приложения"
        ) {
            Text("Интервал", style = MaterialTheme.typography.bodyMedium)
            ChoiceRow(
                items = UpdateInterval.entries,
                selected = config.interval,
                label = { it.title },
                onSelect = { interval -> onUpdate { it.copy(interval = interval) } }
            )
            Text("Порядок", style = MaterialTheme.typography.bodyMedium)
            ChoiceRow(
                items = RotationOrder.entries,
                selected = config.rotationOrder,
                label = { it.label() },
                onSelect = { order -> onUpdate { it.copy(rotationOrder = order) } }
            )
            Text("Действие по тапу", style = MaterialTheme.typography.bodyMedium)
            ChoiceRow(
                items = TapAction.entries,
                selected = config.tapAction,
                label = { it.label() },
                onSelect = { action -> onUpdate { it.copy(tapAction = action) } }
            )
        }

        Text(
            "Второе действие всегда доступно на маленькой кнопке в углу виджета.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ShapeCarousel(selected: ShapeType, onSelect: (ShapeType) -> Unit) {
    val tick = rememberTick()
    LazyRow(
        contentPadding = PaddingValues(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(ShapeType.entries, key = { it.name }) { shape ->
            val isSelected = shape == selected
            val scale by animateFloatAsState(if (isSelected) 1f else 0.95f, label = "shapeScale")
            Column(
                modifier = Modifier
                    .width(78.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable {
                        if (!isSelected) tick()
                        onSelect(shape)
                    }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ShapeGlyph(
                    shape = shape,
                    modifier = Modifier.size(32.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = shape.label(),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ShapeGlyph(shape: ShapeType, modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val rect = android.graphics.RectF(2f, 2f, size.width - 2f, size.height - 2f)
        val path = ShapePaths.build(shape, rect, size.minDimension * 0.22f)
        drawPath(path.asComposePath(), color = color, style = Fill)
    }
}

@Composable
private fun SwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val tick = rememberTick()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = { value ->
                tick()
                onChange(value)
            }
        )
    }
}
