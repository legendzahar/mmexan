package com.memories.widget.ui

import com.memories.widget.domain.FrameStyle
import com.memories.widget.domain.PhotoFilter
import com.memories.widget.domain.PhotoMode
import com.memories.widget.domain.RotationOrder
import com.memories.widget.domain.ShapeType
import com.memories.widget.domain.TapAction
import com.memories.widget.domain.TextFont
import com.memories.widget.domain.TextPlacement
import com.memories.widget.domain.UpdateInterval
import com.memories.widget.domain.WidgetSizePreset

fun PhotoMode.label(): String = when (this) {
    PhotoMode.GALLERY -> "Галерея"
    PhotoMode.SINGLE -> "Одно фото"
}

fun ShapeType.label(): String = when (this) {
    ShapeType.SQUARE -> "Квадрат"
    ShapeType.RECTANGLE -> "Прямоугольник"
    ShapeType.CIRCLE -> "Круг"
    ShapeType.OVAL -> "Овал"
    ShapeType.HEART -> "Сердце"
    ShapeType.STAR -> "Звезда"
    ShapeType.POLAROID -> "Полароид"
    ShapeType.FLOWER -> "Цветок"
    ShapeType.SQUIRCLE -> "Скруглённый"
    ShapeType.BALL -> "Ёлочный шар"
    ShapeType.SNOWFLAKE -> "Снежинка"
}

fun FrameStyle.label(): String = when (this) {
    FrameStyle.NONE -> "Без рамки"
    FrameStyle.SOLID -> "Цветная"
    FrameStyle.DOUBLE -> "Двойная"
    FrameStyle.GRADIENT -> "Градиент"
    FrameStyle.FILM -> "Плёнка"
    FrameStyle.GARLAND -> "Гирлянда"
    FrameStyle.FROST -> "Иней"
}

fun PhotoFilter.label(): String = when (this) {
    PhotoFilter.NONE -> "Без фильтра"
    PhotoFilter.WARM_VINTAGE -> "Тёплый винтаж"
    PhotoFilter.MONO -> "Ч/б"
    PhotoFilter.RETRO -> "Ретро"
    PhotoFilter.FADE -> "Выцветший"
    PhotoFilter.VIGNETTE -> "Виньетка"
}

fun TextFont.label(): String = when (this) {
    TextFont.SANS -> "Sans"
    TextFont.SERIF -> "Serif"
    TextFont.MONO -> "Mono"
    TextFont.CURSIVE -> "Cursive"
    TextFont.CONDENSED -> "Condensed"
}

fun RotationOrder.label(): String = when (this) {
    RotationOrder.SEQUENTIAL -> "По очереди"
    RotationOrder.RANDOM -> "Случайно"
}

fun TapAction.label(): String = when (this) {
    TapAction.NEXT_PHOTO -> "Следующее фото"
    TapAction.OPEN_APP -> "Открыть снимок"
}

fun TextPlacement.label(): String = when (this) {
    TextPlacement.TOP -> "Сверху"
    TextPlacement.CENTER -> "По центру"
    TextPlacement.BOTTOM -> "Снизу"
}

val StickerPalette: List<String> = listOf("", "❤️", "✨", "🌻", "🎞️", "📷", "🌙", "⭐", "🍃", "🕊️", "🎀")
