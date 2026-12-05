package com.memories.widget.domain

enum class PhotoMode { GALLERY, SINGLE }

enum class ShapeType { SQUARE, RECTANGLE, CIRCLE, OVAL, HEART, STAR, POLAROID, FLOWER, SQUIRCLE, BALL, SNOWFLAKE }

enum class FrameStyle { NONE, SOLID, DOUBLE, GRADIENT, FILM, GARLAND, FROST }

enum class PhotoFilter { NONE, WARM_VINTAGE, MONO, RETRO, FADE, VIGNETTE }

enum class TextFont { SANS, SERIF, MONO, CURSIVE, CONDENSED }

enum class RotationOrder { SEQUENTIAL, RANDOM }

enum class TapAction { NEXT_PHOTO, OPEN_APP }

enum class TextPlacement { TOP, CENTER, BOTTOM }

enum class WidgetSizePreset(val aspect: Float, val spanX: Int, val spanY: Int, val title: String) {
    SMALL(1f, 2, 2, "2x2"),
    MEDIUM(2f, 4, 2, "4x2"),
    LARGE(1f, 4, 4, "4x4")
}

enum class UpdateInterval(val minutes: Long, val title: String) {
    MIN_15(15, "15 мин"),
    MIN_30(30, "30 мин"),
    HOUR_1(60, "1 час"),
    DAY_1(1440, "1 день")
}

data class Crop(
    val zoom: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val rotationQuarter: Int = 0
) {
    companion object {
        val NONE = Crop()
    }
}

data class Photo(
    val id: Long = 0L,
    val widgetId: Long = 0L,
    val path: String,
    val sortIndex: Int = 0,
    val takenAt: Long? = null,
    val crop: Crop = Crop.NONE
)

data class WidgetConfig(
    val id: Long = 0L,
    val appWidgetId: Int? = null,
    val name: String = "Воспоминание",
    val isDraft: Boolean = false,
    val photoMode: PhotoMode = PhotoMode.GALLERY,
    val shape: ShapeType = ShapeType.SQUIRCLE,
    val frameStyle: FrameStyle = FrameStyle.SOLID,
    val frameWidthDp: Float = 6f,
    val frameColor: Int = 0xFFFDF8F3.toInt(),
    val frameColor2: Int = 0xFFC08A6B.toInt(),
    val shadowEnabled: Boolean = true,
    val shadowRadiusDp: Float = 12f,
    val filter: PhotoFilter = PhotoFilter.NONE,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val cornerRadiusDp: Float = 34f,
    val paddingDp: Float = 8f,
    val title: String = "",
    val note: String = "",
    val textEnabled: Boolean = false,
    val textPlacement: TextPlacement = TextPlacement.BOTTOM,
    val showDate: Boolean = true,
    val showCounter: Boolean = false,
    val textColor: Int = 0xFFFFFFFF.toInt(),
    val plateAlpha: Float = 0.35f,
    val font: TextFont = TextFont.SERIF,
    val sticker: String = "",
    val interval: UpdateInterval = UpdateInterval.HOUR_1,
    val rotationOrder: RotationOrder = RotationOrder.SEQUENTIAL,
    val tapAction: TapAction = TapAction.NEXT_PHOTO,
    val currentIndex: Int = 0,
    val sizePreset: WidgetSizePreset = WidgetSizePreset.SMALL,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun renderSignature(photo: Photo?, width: Int, height: Int): String =
        listOf(
            id, updatedAt, photo?.id ?: -1L, photo?.crop?.hashCode() ?: 0,
            width, height, hashCode()
        ).joinToString("-")
}

data class WidgetSummary(
    val config: WidgetConfig,
    val photoCount: Int
)
