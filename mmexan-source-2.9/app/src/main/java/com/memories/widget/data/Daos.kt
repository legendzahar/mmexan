package com.memories.widget.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WidgetDao {

    @Query(
        "SELECT w.*, (SELECT COUNT(*) FROM photos p WHERE p.widgetId = w.id) AS photoCount " +
            "FROM widgets w WHERE w.isDraft = 0 ORDER BY w.createdAt DESC"
    )
    fun observeSummaries(): Flow<List<WidgetWithCount>>

    @Query("SELECT * FROM widgets WHERE id = :id")
    fun observeEntity(id: Long): Flow<WidgetEntity?>

    @Query("SELECT * FROM widgets WHERE id = :id")
    suspend fun get(id: Long): WidgetEntity?

    @Query("SELECT * FROM widgets WHERE appWidgetId = :appWidgetId LIMIT 1")
    suspend fun getByAppWidgetId(appWidgetId: Int): WidgetEntity?

    @Query("SELECT * FROM widgets WHERE appWidgetId IS NOT NULL")
    suspend fun withWidgets(): List<WidgetEntity>

    @Query(
        "SELECT * FROM widgets WHERE appWidgetId IS NULL AND isDraft = 0 " +
            "AND EXISTS (SELECT 1 FROM photos p WHERE p.widgetId = widgets.id) " +
            "ORDER BY updatedAt DESC"
    )
    suspend fun unboundWithPhotos(): List<WidgetEntity>

    @Query(
        "SELECT * FROM widgets WHERE isDraft = 0 " +
            "AND EXISTS (SELECT 1 FROM photos p WHERE p.widgetId = widgets.id) " +
            "ORDER BY updatedAt DESC"
    )
    suspend fun allWithPhotos(): List<WidgetEntity>

    @Insert
    suspend fun insert(entity: WidgetEntity): Long

    @Update
    suspend fun update(entity: WidgetEntity)

    @Delete
    suspend fun delete(entity: WidgetEntity)

    @Query("DELETE FROM widgets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE widgets SET currentIndex = :index, updatedAt = :now WHERE id = :id")
    suspend fun setCurrentIndex(id: Long, index: Int, now: Long)

    @Query("UPDATE widgets SET appWidgetId = NULL WHERE appWidgetId = :appWidgetId")
    suspend fun clearBinding(appWidgetId: Int)

    @Query("UPDATE widgets SET appWidgetId = :appWidgetId WHERE id = :id")
    suspend fun bind(id: Long, appWidgetId: Int)
}

@Dao
interface PhotoDao {

    @Query("SELECT * FROM photos WHERE widgetId = :widgetId ORDER BY sortIndex ASC, id ASC")
    fun observe(widgetId: Long): Flow<List<PhotoEntity>>

    @Query("SELECT * FROM photos WHERE widgetId = :widgetId ORDER BY sortIndex ASC, id ASC")
    suspend fun list(widgetId: Long): List<PhotoEntity>

    @Query("SELECT * FROM photos WHERE id = :id")
    suspend fun get(id: Long): PhotoEntity?

    @Query("SELECT * FROM photos WHERE path = :path LIMIT 1")
    suspend fun findByPath(path: String): PhotoEntity?

    @Query("SELECT COUNT(*) FROM photos WHERE widgetId = :widgetId")
    suspend fun count(widgetId: Long): Int

    @Query("SELECT COUNT(*) FROM photos WHERE path = :path")
    suspend fun countByPath(path: String): Int

    @Insert
    suspend fun insert(entity: PhotoEntity): Long

    @Update
    suspend fun update(entity: PhotoEntity)

    @Delete
    suspend fun delete(entity: PhotoEntity)

    @Query("UPDATE photos SET sortIndex = :index WHERE id = :id")
    suspend fun setSortIndex(id: Long, index: Int)

    @Query("DELETE FROM photos WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM photos WHERE widgetId = :widgetId")
    suspend fun deleteForWidget(widgetId: Long)
}
