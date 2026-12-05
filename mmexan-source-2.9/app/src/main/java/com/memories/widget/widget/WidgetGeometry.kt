package com.memories.widget.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import com.memories.widget.domain.WidgetConfig
import com.memories.widget.domain.WidgetSizePreset
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

object WidgetGeometry {

    fun resolve(context: Context, appWidgetId: Int, config: WidgetConfig): Pair<Int, Int> {
        val options = AppWidgetManager.getInstance(context).getAppWidgetOptions(appWidgetId)
        val density = context.resources.displayMetrics.density
        val fallback = when (config.sizePreset) {
            WidgetSizePreset.SMALL -> 160f to 160f
            WidgetSizePreset.MEDIUM -> 330f to 165f
            WidgetSizePreset.LARGE -> 330f to 330f
        }
        val dpWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            .takeIf { it > 0 } ?: fallback.first.toInt()
        val dpHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
            .takeIf { it > 0 } ?: fallback.second.toInt()

        var width = dpWidth * density
        var height = dpHeight * density

        val longest = max(width, height)
        if (longest > 640f) {
            val k = 640f / longest
            width *= k
            height *= k
        }

        val pixels = width * height
        if (pixels > 400_000f) {
            val k = sqrt(400_000.0 / pixels.toDouble()).toFloat()
            width *= k
            height *= k
        }

        return width.roundToInt().coerceAtLeast(120) to height.roundToInt().coerceAtLeast(120)
    }
}
