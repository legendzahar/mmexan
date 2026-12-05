package com.memories.widget.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.memories.widget.MainActivity
import com.memories.widget.MemoriesApp
import com.memories.widget.R
import com.memories.widget.domain.Photo
import com.memories.widget.domain.TapAction
import com.memories.widget.domain.WidgetConfig
import com.memories.widget.render.RenderCache

class MemoriesWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appContext = context.applicationContext
        val repository = (appContext as MemoriesApp).repository
        val manager = GlanceAppWidgetManager(context)
        val appWidgetId = manager.getAppWidgetId(id)

        var created = false
        var config = repository.configForWidget(appWidgetId)

        if (config == null) {
            val pending = PendingPin.take(appContext)?.let { repository.config(it) }
            if (pending != null) {
                repository.bindToWidget(pending.id, appWidgetId)
                config = repository.config(pending.id)
            } else {
                config = repository.config(repository.createForWidget(appWidgetId))
            }
            created = true
        }

        var current = config ?: return
        var photos = repository.photos(current.id)

        if (photos.isEmpty()) {
            val alive = AppWidgetManager.getInstance(appContext)
                .getAppWidgetIds(ComponentName(appContext, MemoriesWidgetReceiver::class.java))
                .toSet()
            val candidate = repository.allWithPhotos().firstOrNull { option ->
                option.id != current.id && (option.appWidgetId == null || option.appWidgetId !in alive)
            }
            if (candidate != null) {
                repository.bindToWidget(candidate.id, appWidgetId)
                repository.config(candidate.id)?.let { current = it }
                photos = repository.photos(current.id)
            }
        }

        if (created) {
            WidgetScheduler.reschedule(appContext, current)
        }

        val count = photos.size
        val index = if (count == 0) 0 else current.currentIndex.mod(count)
        val photo = photos.getOrNull(index)
        val (width, height) = WidgetGeometry.resolve(context, appWidgetId, current)
        val image = RenderCache.render(context, current, photo, width, height)

        provideContent {
            WidgetContent(current, photo, count, image, appWidgetId)
        }
    }
}

@Composable
private fun WidgetContent(
    config: WidgetConfig,
    photo: Photo?,
    photoCount: Int,
    image: Bitmap?,
    appWidgetId: Int
) {
    val context = LocalContext.current
    val tapNext = config.tapAction == TapAction.NEXT_PHOTO
    val openIntent = openIntent(context, appWidgetId, photo?.id)

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .clickable(
                if (tapNext) actionRunCallback<NextPhotoAction>() else actionStartActivity(openIntent)
            ),
        contentAlignment = Alignment.TopEnd
    ) {
        if (image != null) {
            Image(
                provider = ImageProvider(image),
                contentDescription = config.title.ifBlank { "Воспоминание" },
                contentScale = ContentScale.FillBounds,
                modifier = GlanceModifier.fillMaxSize()
            )
        } else {
            Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (photoCount == 0) "Нет фото в конфигурации" else "Фото не загрузилось",
                    style = TextStyle(color = ColorProvider(0xFFB9B2C0.toInt()))
                )
            }
        }

        if (photoCount > 1) {
            Box(
                modifier = GlanceModifier
                    .padding(8.dp)
                    .size(26.dp)
                    .background(ImageProvider(R.drawable.bg_badge))
                    .clickable(
                        if (tapNext) actionStartActivity(openIntent) else actionRunCallback<NextPhotoAction>()
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (tapNext) "↗" else "⟳",
                    style = TextStyle(color = ColorProvider(0xFFFFFFFF.toInt()), fontSize = 13.sp)
                )
            }
        }
    }
}

private fun openIntent(context: Context, appWidgetId: Int, photoId: Long?): Intent =
    Intent(context, MainActivity::class.java).apply {
        action = MainActivity.ACTION_OPEN_FROM_WIDGET
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(MainActivity.EXTRA_WIDGET_ID, appWidgetId)
        if (photoId != null) putExtra(MainActivity.EXTRA_PHOTO_ID, photoId)
    }
