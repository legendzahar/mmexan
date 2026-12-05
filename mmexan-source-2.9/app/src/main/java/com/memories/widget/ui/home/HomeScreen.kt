package com.memories.widget.ui.home

import android.graphics.Bitmap
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AddToHomeScreen
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.memories.widget.MemoriesApp
import com.memories.widget.domain.PhotoMode
import com.memories.widget.domain.WidgetSummary
import com.memories.widget.render.WidgetRenderer
import com.memories.widget.ui.BadgePill
import com.memories.widget.ui.DissolveStyle
import com.memories.widget.ui.PinHelpDialog
import com.memories.widget.ui.Preloader
import com.memories.widget.ui.SettingsStore
import com.memories.widget.ui.SkeletonBlock
import com.memories.widget.ui.SnowBurst
import com.memories.widget.ui.Snowfall
import com.memories.widget.ui.bouncyClickable
import com.memories.widget.ui.findActivity
import com.memories.widget.ui.label
import com.memories.widget.ui.rememberTick
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val DISSOLVE_DURATION = 3000
private val DissolveEasing = CubicBezierEasing(0.35f, 0f, 0.15f, 1f)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onCreate: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenPhoto: (Long) -> Unit,
    onSettings: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val widgets by vm.widgets.collectAsStateWithLifecycle()
    val loaded by vm.loaded.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    val holiday = SettingsStore.holidayActive
    val centers = remember { mutableStateMapOf<Long, Offset>() }
    var burstCenter by remember { mutableStateOf<Offset?>(null) }
    var showPinHelp by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<WidgetSummary?>(null) }
    var deletingId by remember { mutableStateOf<Long?>(null) }
    var pendingBurst by remember { mutableStateOf<Offset?>(null) }

    LaunchedEffect(widgets) {
        val id = deletingId
        if (id != null && widgets.none { it.config.id == id }) deletingId = null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeHeader(
                count = widgets.size,
                onSettings = onSettings
            )
        },
        floatingActionButton = {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                tonalElevation = 0.dp,
                shadowElevation = 10.dp,
                modifier = Modifier.bouncyClickable(onClick = onCreate)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 17.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        if (holiday) Icons.Outlined.AcUnit else Icons.Default.Add,
                        contentDescription = null
                    )
                    Text("Новое воспоминание", style = MaterialTheme.typography.titleMedium)
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (holiday) {
                Snowfall(modifier = Modifier.fillMaxSize())
            }
            AnimatedContent(
                targetState = loaded,
                transitionSpec = {
                    (fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 14 }) togetherWith fadeOut(tween(220))
                },
                label = "boot",
                modifier = Modifier.fillMaxSize()
            ) { ready ->
                when {
                    !ready -> Preloader()
                    widgets.isEmpty() -> EmptyState(Modifier.padding(padding))
                    else -> LazyColumn(
                        modifier = Modifier
                            .padding(padding)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 116.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(widgets, key = { it.config.id }) { summary ->
                            WidgetCard(
                                summary = summary,
                                modifier = Modifier.animateItem(),
                                deleting = deletingId == summary.config.id,
                                actionsEnabled = deletingId == null,
                                onDissolved = {
                                    pendingBurst?.let { burstCenter = it }
                                    pendingBurst = null
                                    vm.delete(summary.config.id)
                                },
                                onBounds = { centers[summary.config.id] = it },
                                onEdit = { onEdit(summary.config.id) },
                                onDuplicate = { vm.duplicate(summary.config.id) },
                                onDelete = {
                                    pendingBurst = centers[summary.config.id]
                                    deleteTarget = summary
                                },
                                onPin = {
                                    val activity = context.findActivity() ?: return@WidgetCard
                                    vm.pin(activity, summary.config.id) { showPinHelp = true }
                                },
                                onOpenPhoto = {
                                    vm.openFirstPhoto(summary.config.id) { photoId -> onOpenPhoto(photoId) }
                                }
                            )
                        }
                    }
                }
            }
            burstCenter?.let { center ->
                SnowBurst(
                    center = center,
                    modifier = Modifier.fillMaxSize(),
                    onFinished = { burstCenter = null }
                )
            }
        }
    }

    if (showPinHelp) {
        PinHelpDialog(onDismiss = { showPinHelp = false })
    }

    deleteTarget?.let { target ->
        AlertDialog(
            shape = RoundedCornerShape(32.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            onDismissRequest = { deleteTarget = null },
            title = { Text("Удалить воспоминание?") },
            text = {
                Text(
                    "«${target.config.name}» растворится через три секунды и удалится вместе с фотографиями. " +
                        "Если виджет уже стоит на рабочем столе, удалите его вручную."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        deletingId = target.config.id
                        deleteTarget = null
                    }
                ) { Text("Растворить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun HomeHeader(count: Int, onSettings: () -> Unit) {
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val tick = rememberTick()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawCircle(
                    color = primaryContainer.copy(alpha = 0.6f),
                    radius = size.width * 0.62f,
                    center = Offset(size.width * 0.98f, -size.height * 0.55f)
                )
                drawCircle(
                    color = tertiaryContainer.copy(alpha = 0.45f),
                    radius = size.width * 0.4f,
                    center = Offset(size.width * 0.04f, size.height * 1.35f)
                )
            }
            .statusBarsPadding()
            .padding(start = 22.dp, end = 18.dp, top = 14.dp, bottom = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "mmexan",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Мои виджеты",
                    style = MaterialTheme.typography.headlineLarge
                )
            }
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    .bouncyClickable(onClick = {
                        tick()
                        onSettings()
                    }),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = "Настройки",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (count == 0) "Тёплые кадры, формы и подписи — на рабочем столе"
            else "$count ${plural(count, "воспоминание", "воспоминания", "воспоминаний")} · фото, формы и подписи",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun plural(count: Int, one: String, few: String, many: String): String {
    val mod100 = count % 100
    val mod10 = count % 10
    return when {
        mod100 in 11..14 -> many
        mod10 == 1 -> one
        mod10 in 2..4 -> few
        else -> many
    }
}

@Composable
private fun WidgetCard(
    summary: WidgetSummary,
    modifier: Modifier = Modifier,
    deleting: Boolean,
    actionsEnabled: Boolean,
    onDissolved: () -> Unit,
    onBounds: (Offset) -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onPin: () -> Unit,
    onOpenPhoto: () -> Unit
) {
    val config = summary.config
    val tick = rememberTick()
    val style = SettingsStore.dissolve
    val dissolve = remember { Animatable(0f) }

    LaunchedEffect(deleting, style) {
        if (!deleting) {
            dissolve.snapTo(0f)
            return@LaunchedEffect
        }
        if (style == DissolveStyle.INSTANT) {
            onDissolved()
            return@LaunchedEffect
        }
        dissolve.animateTo(1f, tween(DISSOLVE_DURATION, easing = DissolveEasing))
        onDissolved()
    }

    val d = dissolve.value
    val cardAlpha: Float
    val scale: Float
    val lift: Float
    val tilt: Float
    val blurRadius: Float
    when (style) {
        DissolveStyle.DISSOLVE -> {
            val fadeStart = 0.45f
            cardAlpha = if (d <= fadeStart) 1f else (1f - (d - fadeStart) / (1f - fadeStart)).coerceIn(0f, 1f)
            scale = 1f - 0.16f * d
            lift = 26f * d
            tilt = -1.8f * d
            blurRadius = 12f * d * d
        }
        DissolveStyle.SHRINK -> {
            cardAlpha = (1f - d * d).coerceIn(0f, 1f)
            scale = 1f - 0.94f * d
            lift = 0f
            tilt = 14f * d
            blurRadius = 2f * d
        }
        DissolveStyle.FLY_AWAY -> {
            val fadeStart = 0.2f
            cardAlpha = if (d <= fadeStart) 1f else (1f - (d - fadeStart) / (1f - fadeStart)).coerceIn(0f, 1f)
            scale = 1f - 0.08f * d
            lift = 320f * d
            tilt = -7f * d
            blurRadius = 7f * d * d
        }
        DissolveStyle.INSTANT -> {
            cardAlpha = if (deleting) 0f else 1f
            scale = 1f
            lift = 0f
            tilt = 0f
            blurRadius = 0f
        }
    }

    val modeBadge = if (config.photoMode == PhotoMode.SINGLE) "1 фото"
    else if (summary.photoCount == 0) "Нет фото" else "Альбом: ${summary.photoCount}"
    val intervalBadge = if (config.photoMode == PhotoMode.SINGLE) "без смены" else config.interval.title

    Card(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { onBounds(it.boundsInRoot().center) }
            .graphicsLayer {
                this.alpha = cardAlpha
                scaleX = scale
                scaleY = scale
                translationY = -lift.dp.toPx()
                rotationZ = tilt
            }
            .blur(radius = blurRadius.dp),
        shape = RoundedCornerShape(30.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Box(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
                .aspectRatio(config.sizePreset.aspect)
                .clip(RoundedCornerShape(24.dp))
        ) {
            WidgetThumb(
                summary = summary,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(enabled = !deleting) {
                        tick()
                        onOpenPhoto()
                    }
            )
            if (SettingsStore.holidayActive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(26.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.32f), Color.Transparent)
                            )
                        )
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                BadgePill(modeBadge)
            }
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                BadgePill(
                    text = intervalBadge,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }
        }

        Column(
            modifier = Modifier.padding(start = 18.dp, end = 14.dp, top = 10.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = config.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1
                    )
                    Text(
                        text = "${summary.photoCount} фото · ${config.shape.label()} · ${config.sizePreset.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .clickable(enabled = actionsEnabled && !deleting) {
                            tick()
                            onEdit()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = "Изменить",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .bouncyClickable(enabled = actionsEnabled && !deleting, onClick = onPin)
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("На экран", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .clickable(enabled = actionsEnabled && !deleting) {
                            tick()
                            onDuplicate()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.ContentCopy,
                        contentDescription = "Дублировать",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f))
                        .clickable(enabled = actionsEnabled && !deleting) {
                            tick()
                            onDelete()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WidgetThumb(summary: WidgetSummary, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val app = context.applicationContext as MemoriesApp
    var bitmap by remember(summary.config.id, summary.config.updatedAt) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(summary.config.id, summary.config.updatedAt) {
        bitmap = withContext(Dispatchers.Default) {
            val photo = app.repository.photos(summary.config.id).firstOrNull()
            val width = 900
            val height = (width / summary.config.sizePreset.aspect).toInt().coerceAtLeast(240)
            runCatching { WidgetRenderer.render(context, summary.config, photo, width, height) }.getOrNull()
        }
    }

    Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        val frame = bitmap
        if (frame == null) {
            SkeletonBlock(modifier = Modifier.fillMaxSize())
        } else {
            Image(
                bitmap = frame.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun SkeletonList(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(2) {
            Column {
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    shape = RoundedCornerShape(30.dp)
                )
                Spacer(Modifier.height(12.dp))
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(20.dp)
                )
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(14.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(132.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Text(
            "Пока пусто",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 24.dp)
        )
        Text(
            "Соберите первое воспоминание: фото, форма, рамка и подпись. " +
                "Потом поставьте его на главный экран одним касанием.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 10.dp)
        )

    }
}
