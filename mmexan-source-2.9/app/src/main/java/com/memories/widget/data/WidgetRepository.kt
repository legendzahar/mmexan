package com.memories.widget.data

import android.net.Uri
import com.memories.widget.domain.Crop
import com.memories.widget.domain.Photo
import com.memories.widget.domain.WidgetConfig
import com.memories.widget.domain.WidgetSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WidgetRepository(
    private val widgetDao: WidgetDao,
    private val photoDao: PhotoDao,
    private val photoStore: PhotoStore
) {

    fun observeSummaries(): Flow<List<WidgetSummary>> =
        widgetDao.observeSummaries().map { rows ->
            rows.map { WidgetSummary(it.widget.toDomain(), it.photoCount) }
        }

    fun observePhotos(widgetId: Long): Flow<List<Photo>> =
        photoDao.observe(widgetId).map { list -> list.map { it.toDomain() } }

    suspend fun config(id: Long): WidgetConfig? = widgetDao.get(id)?.toDomain()

    suspend fun configForWidget(appWidgetId: Int): WidgetConfig? =
        widgetDao.getByAppWidgetId(appWidgetId)?.toDomain()

    suspend fun configsWithWidgets(): List<WidgetConfig> = widgetDao.withWidgets().map { it.toDomain() }

    suspend fun unboundWithPhotos(): List<WidgetConfig> =
        widgetDao.unboundWithPhotos().map { it.toDomain() }

    suspend fun allWithPhotos(): List<WidgetConfig> =
        widgetDao.allWithPhotos().map { it.toDomain() }

    suspend fun photos(widgetId: Long): List<Photo> = photoDao.list(widgetId).map { it.toDomain() }

    suspend fun photo(id: Long): Photo? = photoDao.get(id)?.toDomain()

    suspend fun createDraft(): Long =
        widgetDao.insert(defaultWidgetEntity(name = "Новое воспоминание", appWidgetId = null, isDraft = true))

    suspend fun createForWidget(appWidgetId: Int): Long =
        widgetDao.insert(defaultWidgetEntity(name = "Воспоминание", appWidgetId = appWidgetId, isDraft = false))

    suspend fun save(config: WidgetConfig): Long {
        val entity = config.copy(updatedAt = System.currentTimeMillis()).toEntity()
        return if (config.id == 0L) {
            widgetDao.insert(entity)
        } else {
            widgetDao.update(entity)
            config.id
        }
    }

    suspend fun addPhotos(widgetId: Long, uris: List<Uri>): Int {
        var index = photoDao.count(widgetId)
        var added = 0
        uris.forEach { uri ->
            val imported = photoStore.import(uri) ?: return@forEach
            photoDao.insert(
                PhotoEntity(
                    widgetId = widgetId,
                    path = imported.path,
                    sortIndex = index,
                    takenAt = imported.takenAt
                )
            )
            index++
            added++
        }
        return added
    }

    suspend fun addDemoPhotos(widgetId: Long): Int {
        var index = photoDao.count(widgetId)
        var added = 0
        photoStore.demoAssets().forEach { asset ->
            val imported = photoStore.importAsset(asset) ?: return@forEach
            photoDao.insert(
                PhotoEntity(
                    widgetId = widgetId,
                    path = imported.path,
                    sortIndex = index,
                    takenAt = null
                )
            )
            index++
            added++
        }
        return added
    }

    suspend fun removePhoto(photo: Photo) {
        photoDao.deleteById(photo.id)
        photoStore.deleteIfUnreferenced(photo.path, photoDao)
        normalizeOrder(photo.widgetId)
    }

    suspend fun movePhoto(widgetId: Long, photoId: Long, delta: Int) {
        val list = photoDao.list(widgetId).toMutableList()
        val index = list.indexOfFirst { it.id == photoId }
        if (index < 0) return
        val target = (index + delta).coerceIn(0, list.lastIndex)
        if (target == index) return
        val moved = list.removeAt(index)
        list.add(target, moved)
        list.forEachIndexed { i, entity -> photoDao.setSortIndex(entity.id, i) }
    }

    suspend fun updateCrop(photoId: Long, crop: Crop) {
        val entity = photoDao.get(photoId) ?: return
        photoDao.update(
            entity.copy(
                zoom = crop.zoom,
                offsetX = crop.offsetX,
                offsetY = crop.offsetY,
                rotationQuarter = crop.rotationQuarter
            )
        )
    }

    suspend fun setCurrentIndex(widgetId: Long, index: Int) =
        widgetDao.setCurrentIndex(widgetId, index, System.currentTimeMillis())

    suspend fun reassignPhotos(fromId: Long, toId: Long) {
        if (fromId == toId || fromId <= 0L || toId <= 0L) return
        photoDao.list(fromId).forEach { photo ->
            photoDao.update(photo.copy(widgetId = toId))
        }
    }

    suspend fun attachPhotosByPath(widgetId: Long, paths: List<String>): Int {
        var attached = 0
        paths.forEach { path ->
            val row = photoDao.findByPath(path) ?: return@forEach
            if (row.widgetId != widgetId) {
                photoDao.update(row.copy(widgetId = widgetId))
                attached++
            }
        }
        return attached
    }

    suspend fun duplicate(widgetId: Long): Long {
        val source = widgetDao.get(widgetId) ?: return -1L
        val now = System.currentTimeMillis()
        val newId = widgetDao.insert(
            source.copy(
                id = 0L,
                appWidgetId = null,
                name = "${source.name} (копия)",
                isDraft = false,
                createdAt = now,
                updatedAt = now
            )
        )
        photoDao.list(widgetId).forEach { photo ->
            photoDao.insert(
                photo.copy(
                    id = 0L,
                    widgetId = newId,
                    path = photoStore.copy(photo.path)
                )
            )
        }
        return newId
    }

    suspend fun delete(widgetId: Long) {
        val paths = photoDao.list(widgetId).map { it.path }
        widgetDao.deleteById(widgetId)
        val orphan = paths.filter { photoDao.countByPath(it) == 0 }.distinct()
        photoStore.deleteFiles(orphan)
    }

    suspend fun discardDraft(widgetId: Long) {
        val entity = widgetDao.get(widgetId) ?: return
        if (entity.isDraft) delete(widgetId)
    }

    suspend fun bindToWidget(widgetId: Long, appWidgetId: Int) {
        val existing = widgetDao.getByAppWidgetId(appWidgetId)
        if (existing != null && existing.id != widgetId) {
            widgetDao.clearBinding(appWidgetId)
            if (photoDao.count(existing.id) == 0) {
                widgetDao.deleteById(existing.id)
            }
        }
        widgetDao.bind(widgetId, appWidgetId)
    }

    suspend fun unbindWidget(appWidgetId: Int) = widgetDao.clearBinding(appWidgetId)

    private suspend fun normalizeOrder(widgetId: Long) {
        photoDao.list(widgetId).forEachIndexed { index, entity -> photoDao.setSortIndex(entity.id, index) }
    }
}
