package com.memories.widget.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "widgets")
data class WidgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val appWidgetId: Int? = null,
    val name: String,
    val isDraft: Boolean = false,
    val photoMode: String,
    val shape: String,
    val frameStyle: String,
    val frameWidthDp: Float,
    val frameColor: Int,
    val frameColor2: Int,
    val shadowEnabled: Boolean,
    val shadowRadiusDp: Float,
    val filter: String,
    val brightness: Float,
    val contrast: Float,
    val cornerRadiusDp: Float,
    val paddingDp: Float,
    val title: String,
    val note: String,
    val textEnabled: Boolean,
    val textPlacement: String,
    val showDate: Boolean,
    val showCounter: Boolean,
    val textColor: Int,
    val plateAlpha: Float,
    val font: String,
    val sticker: String,
    val intervalMinutes: Int,
    val rotationOrder: String,
    val tapAction: String,
    val currentIndex: Int,
    val sizePreset: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "photos",
    foreignKeys = [
        ForeignKey(
            entity = WidgetEntity::class,
            parentColumns = ["id"],
            childColumns = ["widgetId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("widgetId"), Index("path")]
)
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val widgetId: Long,
    val path: String,
    val sortIndex: Int,
    val takenAt: Long?,
    val zoom: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val rotationQuarter: Int = 0
)

data class WidgetWithCount(
    @androidx.room.Embedded val widget: WidgetEntity,
    val photoCount: Int
)
