package com.memories.widget.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.memories.widget.MemoriesApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PinResultReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val configId = intent.getLongExtra(EXTRA_CONFIG_ID, -1L)
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID || configId <= 0L) return
        PendingPin.clear(context)

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = (context.applicationContext as MemoriesApp).repository
                repository.bindToWidget(configId, appWidgetId)
                val config = repository.config(configId)
                if (config != null) {
                    WidgetScheduler.reschedule(context, config)
                    WidgetUpdater.updateWidgetId(context, appWidgetId)
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_PINNED = "com.memories.widget.PINNED"
        const val EXTRA_CONFIG_ID = "extra_config_id"
    }
}
