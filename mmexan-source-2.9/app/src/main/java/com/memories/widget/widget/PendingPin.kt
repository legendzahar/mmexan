package com.memories.widget.widget

import android.content.Context

object PendingPin {

    private const val PREFS = "widget_pin"
    private const val KEY_ID = "pending_config_id"
    private const val KEY_AT = "pending_config_at"
    private const val TTL_MS = 15 * 60 * 1000L

    fun remember(context: Context, configId: Long) {
        prefs(context).edit()
            .putLong(KEY_ID, configId)
            .putLong(KEY_AT, System.currentTimeMillis())
            .apply()
    }

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
    }

    fun take(context: Context): Long? {
        val prefs = prefs(context)
        val id = prefs.getLong(KEY_ID, -1L)
        val at = prefs.getLong(KEY_AT, 0L)
        if (id <= 0L) return null
        prefs.edit().clear().apply()
        if (System.currentTimeMillis() - at > TTL_MS) return null
        return id
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
