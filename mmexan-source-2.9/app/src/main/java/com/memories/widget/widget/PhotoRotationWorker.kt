package com.memories.widget.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.memories.widget.MemoriesApp
import com.memories.widget.domain.PhotoMode
import com.memories.widget.domain.RotationOrder
import com.memories.widget.render.RenderCache
import kotlin.random.Random

object PhotoRotation {
    fun nextIndex(size: Int, current: Int, order: RotationOrder): Int {
        if (size <= 1) return 0
        return when (order) {
            RotationOrder.SEQUENTIAL -> (current + 1).mod(size)
            RotationOrder.RANDOM -> {
                var candidate = Random.nextInt(size)
                var attempts = 0
                while (candidate == current.mod(size) && attempts < 24) {
                    candidate = Random.nextInt(size)
                    attempts++
                }
                if (candidate == current.mod(size)) (current + 1).mod(size) else candidate
            }
        }
    }
}

class PhotoRotationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val configId = inputData.getLong(WidgetScheduler.KEY_CONFIG_ID, -1L)
        if (configId <= 0L) return Result.success()
        val repository = (applicationContext as MemoriesApp).repository
        val config = repository.config(configId) ?: return Result.success()
        if (config.photoMode != PhotoMode.GALLERY) return Result.success()
        val photos = repository.photos(configId)
        if (photos.size < 2) return Result.success()
        val next = PhotoRotation.nextIndex(photos.size, config.currentIndex, config.rotationOrder)
        repository.setCurrentIndex(configId, next)
        WidgetUpdater.updateConfig(applicationContext, configId)
        RenderCache.prune(applicationContext)
        return Result.success()
    }
}
