package com.memories.widget

import android.app.Application
import com.memories.widget.data.AppDatabase
import com.memories.widget.data.PhotoStore
import com.memories.widget.data.WidgetRepository
import com.memories.widget.ui.SettingsStore
import com.memories.widget.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MemoriesApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy { AppDatabase.get(this) }

    val repository: WidgetRepository by lazy {
        WidgetRepository(database.widgetDao(), database.photoDao(), PhotoStore(this))
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        SettingsStore.init(this)
        appScope.launch {
            runCatching { WidgetUpdater.updateAll(this@MemoriesApp) }
        }
    }

    companion object {
        lateinit var instance: MemoriesApp
            private set
    }
}
