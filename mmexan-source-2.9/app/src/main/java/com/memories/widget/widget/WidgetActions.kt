package com.memories.widget.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.ActionCallback
import com.memories.widget.MemoriesApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NextPhotoAction : ActionCallback {

    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        withContext(Dispatchers.IO) {
            val appContext = context.applicationContext
            val repository = (appContext as MemoriesApp).repository
            val manager = GlanceAppWidgetManager(appContext)
            val appWidgetId = manager.getAppWidgetId(glanceId)
            val config = repository.configForWidget(appWidgetId) ?: return@withContext
            val photos = repository.photos(config.id)
            if (photos.size < 2) return@withContext
            val next = PhotoRotation.nextIndex(photos.size, config.currentIndex, config.rotationOrder)
            repository.setCurrentIndex(config.id, next)
            MemoriesWidget().update(appContext, glanceId)
        }
    }
}
