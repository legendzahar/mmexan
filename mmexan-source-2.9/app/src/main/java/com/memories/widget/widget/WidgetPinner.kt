package com.memories.widget.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.RemoteViews
import com.memories.widget.R

object WidgetPinner {

    fun isSupported(context: Context): Boolean =
        AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported

    fun requestPin(activity: Activity, configId: Long, preview: Bitmap? = null): Boolean {
        val manager = AppWidgetManager.getInstance(activity)
        if (!manager.isRequestPinAppWidgetSupported) return false
        val provider = ComponentName(activity, MemoriesWidgetReceiver::class.java)
        val callbackIntent = Intent(activity, PinResultReceiver::class.java).apply {
            action = PinResultReceiver.ACTION_PINNED
            putExtra(PinResultReceiver.EXTRA_CONFIG_ID, configId)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val successCallback = PendingIntent.getBroadcast(activity, configId.toInt(), callbackIntent, flags)
        val extras = Bundle().apply {
            putInt(PinResultReceiver.EXTRA_CONFIG_ID, configId.toInt())
            if (preview != null) {
                val remoteViews = RemoteViews(activity.packageName, R.layout.widget_pin_preview).apply {
                    setImageViewBitmap(R.id.pin_preview_image, preview)
                }
                putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, remoteViews)
            }
        }
        PendingPin.remember(activity, configId)
        return runCatching {
            manager.requestPinAppWidget(provider, extras, successCallback)
        }.getOrDefault(false)
    }
}
