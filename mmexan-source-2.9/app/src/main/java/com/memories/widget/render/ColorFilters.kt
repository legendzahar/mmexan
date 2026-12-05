package com.memories.widget.render

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import com.memories.widget.domain.PhotoFilter
import com.memories.widget.domain.WidgetConfig

object ColorFilters {

    fun create(config: WidgetConfig): ColorMatrixColorFilter = ColorMatrixColorFilter(build(config))

    fun build(config: WidgetConfig): ColorMatrix {
        val matrix = ColorMatrix()
        when (config.filter) {
            PhotoFilter.NONE -> Unit
            PhotoFilter.MONO -> matrix.setSaturation(0f)
            PhotoFilter.RETRO -> {
                matrix.setSaturation(0.55f)
                matrix.postConcat(warm(0.07f))
                matrix.postConcat(contrast(1.06f))
            }
            PhotoFilter.WARM_VINTAGE -> {
                matrix.setSaturation(0.84f)
                matrix.postConcat(warm(0.11f))
                matrix.postConcat(contrast(1.05f))
            }
            PhotoFilter.FADE -> {
                matrix.setSaturation(0.88f)
                matrix.postConcat(contrast(0.86f))
            }
            PhotoFilter.VIGNETTE -> {
                matrix.postConcat(contrast(1.04f))
            }
        }
        if (config.contrast != 1f) matrix.postConcat(contrast(config.contrast.coerceIn(0.4f, 1.8f)))
        if (config.brightness != 0f) matrix.postConcat(brightness(config.brightness.coerceIn(-0.4f, 0.4f)))
        return matrix
    }

    private fun warm(amount: Float): ColorMatrix = ColorMatrix(
        floatArrayOf(
            1f + amount, 0f, 0f, 0f, 0f,
            0f, 1f + amount * 0.25f, 0f, 0f, 0f,
            0f, 0f, 1f - amount, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )

    private fun contrast(value: Float): ColorMatrix {
        val translate = (1f - value) * 127.5f
        return ColorMatrix(
            floatArrayOf(
                value, 0f, 0f, 0f, translate,
                0f, value, 0f, 0f, translate,
                0f, 0f, value, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
    }

    private fun brightness(value: Float): ColorMatrix {
        val shift = value * 255f
        return ColorMatrix(
            floatArrayOf(
                1f, 0f, 0f, 0f, shift,
                0f, 1f, 0f, 0f, shift,
                0f, 0f, 1f, 0f, shift,
                0f, 0f, 0f, 1f, 0f
            )
        )
    }
}
