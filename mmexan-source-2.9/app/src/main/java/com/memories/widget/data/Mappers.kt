package com.memories.widget.data

import com.memories.widget.domain.Crop
import com.memories.widget.domain.FrameStyle
import com.memories.widget.domain.Photo
import com.memories.widget.domain.PhotoFilter
import com.memories.widget.domain.PhotoMode
import com.memories.widget.domain.RotationOrder
import com.memories.widget.domain.ShapeType
import com.memories.widget.domain.TextFont
import com.memories.widget.domain.TextPlacement
import com.memories.widget.domain.TapAction
import com.memories.widget.domain.UpdateInterval
import com.memories.widget.domain.WidgetConfig
import com.memories.widget.domain.WidgetSizePreset

private inline fun <reified T : Enum<T>> String.toEnumOr(fallback: T): T =
    runCatching { enumValueOf<T>(this) }.getOrDefault(fallback)

fun WidgetEntity.toDomain(): WidgetConfig = WidgetConfig(
    id = id,
    appWidgetId = appWidgetId,
    name = name,
    isDraft = isDraft,
    photoMode = photoMode.toEnumOr(PhotoMode.GALLERY),
    shape = shape.toEnumOr(ShapeType.SQUIRCLE),
    frameStyle = frameStyle.toEnumOr(FrameStyle.SOLID),
    frameWidthDp = frameWidthDp,
    frameColor = frameColor,
    frameColor2 = frameColor2,
    shadowEnabled = shadowEnabled,
    shadowRadiusDp = shadowRadiusDp,
    filter = filter.toEnumOr(PhotoFilter.NONE),
    brightness = brightness,
    contrast = contrast,
    cornerRadiusDp = cornerRadiusDp,
    paddingDp = paddingDp,
    title = title,
    note = note,
    textEnabled = textEnabled,
    textPlacement = textPlacement.toEnumOr(TextPlacement.BOTTOM),
    showDate = showDate,
    showCounter = showCounter,
    textColor = textColor,
    plateAlpha = plateAlpha,
    font = font.toEnumOr(TextFont.SERIF),
    sticker = sticker,
    interval = UpdateInterval.entries.firstOrNull { it.minutes.toInt() == intervalMinutes } ?: UpdateInterval.HOUR_1,
    rotationOrder = rotationOrder.toEnumOr(RotationOrder.SEQUENTIAL),
    tapAction = tapAction.toEnumOr(TapAction.NEXT_PHOTO),
    currentIndex = currentIndex,
    sizePreset = sizePreset.toEnumOr(WidgetSizePreset.SMALL),
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun WidgetConfig.toEntity(): WidgetEntity = WidgetEntity(
    id = id,
    appWidgetId = appWidgetId,
    name = name,
    isDraft = isDraft,
    photoMode = photoMode.name,
    shape = shape.name,
    frameStyle = frameStyle.name,
    frameWidthDp = frameWidthDp,
    frameColor = frameColor,
    frameColor2 = frameColor2,
    shadowEnabled = shadowEnabled,
    shadowRadiusDp = shadowRadiusDp,
    filter = filter.name,
    brightness = brightness,
    contrast = contrast,
    cornerRadiusDp = cornerRadiusDp,
    paddingDp = paddingDp,
    title = title,
    note = note,
    textEnabled = textEnabled,
    textPlacement = textPlacement.name,
    showDate = showDate,
    showCounter = showCounter,
    textColor = textColor,
    plateAlpha = plateAlpha,
    font = font.name,
    sticker = sticker,
    intervalMinutes = interval.minutes.toInt(),
    rotationOrder = rotationOrder.name,
    tapAction = tapAction.name,
    currentIndex = currentIndex,
    sizePreset = sizePreset.name,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun PhotoEntity.toDomain(): Photo = Photo(
    id = id,
    widgetId = widgetId,
    path = path,
    sortIndex = sortIndex,
    takenAt = takenAt,
    crop = Crop(zoom, offsetX, offsetY, rotationQuarter)
)

fun Photo.toEntity(): PhotoEntity = PhotoEntity(
    id = id,
    widgetId = widgetId,
    path = path,
    sortIndex = sortIndex,
    takenAt = takenAt,
    zoom = crop.zoom,
    offsetX = crop.offsetX,
    offsetY = crop.offsetY,
    rotationQuarter = crop.rotationQuarter
)

fun defaultWidgetEntity(name: String, appWidgetId: Int?, isDraft: Boolean): WidgetEntity =
    WidgetConfig(name = name, appWidgetId = appWidgetId, isDraft = isDraft, updatedAt = System.currentTimeMillis())
        .toEntity()
