package com.memories.widget.widget

import android.content.Context
import com.memories.widget.MemoriesApp
import com.memories.widget.domain.PhotoMode
import com.memories.widget.domain.WidgetConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object WidgetScheduler {

    const val KEY_CONFIG_ID = "config_id"
    private const val TAG = "photo_rotation"

    private fun workName(configId: Long) = "photo_rotation_$configId"

    suspend fun reschedule(context: Context, config: WidgetConfig) = withContext(Dispatchers.IO) {
        val manager = WorkManager.getInstance(context.applicationContext)
        manager.cancelUniqueWork(workName(config.id))
        if (config.photoMode != PhotoMode.GALLERY) return@withContext
        val request = PeriodicWorkRequestBuilder<PhotoRotationWorker>(
            config.interval.minutes, TimeUnit.MINUTES
        )
            .setInputData(workDataOf(KEY_CONFIG_ID to config.id))
            .setConstraints(
                Constraints.Builder()
                    .setRequiresBatteryNotLow(true)
                    .build()
            )
            .addTag(TAG)
            .build()
        manager.enqueueUniquePeriodicWork(
            workName(config.id),
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancel(context: Context, configId: Long) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(workName(configId))
    }

    fun cancelAll(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelAllWorkByTag(TAG)
    }

    suspend fun rescheduleAll(context: Context) = withContext(Dispatchers.IO) {
        val repository = (context.applicationContext as MemoriesApp).repository
        repository.configsWithWidgets().forEach { reschedule(context, it) }
    }
}
