package com.memories.widget.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.memories.widget.MemoriesApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object WidgetUpdater {

    suspend fun updateConfig(context: Context, configId: Long) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val repository = (appContext as MemoriesApp).repository
        val manager = GlanceAppWidgetManager(appContext)
        val widget = MemoriesWidget()
        manager.getGlanceIds(MemoriesWidget::class.java).forEach { glanceId ->
            runCatching {
                val appWidgetId = manager.getAppWidgetId(glanceId)
                val bound = repository.configForWidget(appWidgetId)
                if (bound?.id == configId) {
                    widget.update(appContext, glanceId)
                }
            }
        }
    }

    suspend fun updateAll(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            val appContext = context.applicationContext
            val manager = GlanceAppWidgetManager(appContext)
            val widget = MemoriesWidget()
            manager.getGlanceIds(MemoriesWidget::class.java).forEach { glanceId ->
                widget.update(appContext, glanceId)
            }
        }
        Unit
    }

    suspend fun updateWidgetId(context: Context, appWidgetId: Int) = withContext(Dispatchers.IO) {
        runCatching {
            val glanceId = GlanceAppWidgetManager(context.applicationContext).getGlanceIdBy(appWidgetId)
            MemoriesWidget().update(context.applicationContext, glanceId)
        }
        Unit
    }
}
