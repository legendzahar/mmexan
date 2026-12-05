package com.memories.widget.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.text.TextPaint
import android.text.TextUtils
import com.memories.widget.domain.FrameStyle
import com.memories.widget.domain.Photo
import com.memories.widget.domain.PhotoFilter
import com.memories.widget.domain.ShapeType
import com.memories.widget.domain.TextPlacement
import com.memories.widget.domain.WidgetConfig
import kotlin.math.max
import kotlin.math.min

object WidgetRenderer {

    fun render(context: Context, config: WidgetConfig, photo: Photo?, width: Int, height: Int): Bitmap {
        val w = width.coerceAtLeast(64)
        val h = height.coerceAtLeast(64)
        val output = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val density = context.resources.displayMetrics.density
        val minSide = min(w, h).toFloat()

        val padding = (config.paddingDp * density).coerceIn(0f, minSide * 0.18f)
        val frameWidth = (config.frameWidthDp * density).coerceIn(0f, minSide * 0.10f)
        val inner = RectF(padding, padding, w - padding, h - padding)
        if (inner.width() < 8f || inner.height() < 8f) return output

        val polaroid = config.shape == ShapeType.POLAROID
        val film = config.frameStyle == FrameStyle.FILM && !polaroid
        val bandHeight = if (polaroid) {
            if (config.textEnabled) max(inner.height() * 0.22f, 46f * density) else 10f * density
        } else 0f
        val filmBand = if (film) minSide * 0.07f else 0f

        val photoRect = if (polaroid) {
            RectF(
                inner.left + frameWidth + 4f * density,
                inner.top + frameWidth + 6f * density,
                inner.right - frameWidth - 4f * density,
                inner.bottom - bandHeight
            )
        } else {
            RectF(inner.left, inner.top + filmBand, inner.right, inner.bottom - filmBand)
        }
        if (photoRect.width() < 8f || photoRect.height() < 8f) return output

        val photoPath = if (polaroid) {
            Path().apply { addRoundRect(photoRect, 3f * density, 3f * density, Path.Direction.CW) }
        } else {
            ShapePaths.build(config.shape, photoRect, config.cornerRadiusDp * density)
        }

        val frameColor = DynamicAccent.resolve(context, config.frameColor)
        val frameColor2 = DynamicAccent.resolve(context, config.frameColor2)
        val shadowFill = if (config.frameStyle == FrameStyle.NONE) Color.WHITE else frameColor

        when {
            polaroid -> {
                val cardPath = Path().apply { addRoundRect(inner, 8f * density, 8f * density, Path.Direction.CW) }
                if (config.shadowEnabled) drawShadow(canvas, cardPath, config, density, Color.WHITE)
                canvas.drawPath(cardPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
            }
            film -> {
                val basePath = Path().apply { addRoundRect(inner, 6f * density, 6f * density, Path.Direction.CW) }
                if (config.shadowEnabled) drawShadow(canvas, basePath, config, density, 0xFF141118.toInt())
                canvas.drawPath(basePath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF141118.toInt() })
            }
            config.shadowEnabled -> drawShadow(canvas, photoPath, config, density, shadowFill)
        }

        if (config.shape == ShapeType.BALL) {
            val capWidth = photoRect.width() * 0.16f
            val capHeight = photoRect.height() * 0.06f
            val capRect = RectF(
                photoRect.centerX() - capWidth / 2f,
                photoRect.top - capHeight * 0.55f,
                photoRect.centerX() + capWidth / 2f,
                photoRect.top + capHeight
            )
            canvas.drawRoundRect(
                capRect,
                capHeight * 0.45f,
                capHeight * 0.45f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFC9A227.toInt() }
            )
        }

        canvas.save()
        canvas.clipPath(photoPath)
        val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val source = photo?.let { PhotoLoader.load(it.path, photoRect) }
        if (source != null && photo != null) {
            photoPaint.colorFilter = ColorFilters.create(config)
            PhotoPainter.draw(canvas, source, photoRect, photo.crop, photoPaint)
            photoPaint.colorFilter = null
            if (config.filter == PhotoFilter.VIGNETTE || config.filter == PhotoFilter.WARM_VINTAGE) {
                drawVignette(canvas, photoRect)
            }
        } else {
            val empty = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFB9B2C0.toInt()
                textSize = minSide * 0.062f
                textAlign = Paint.Align.CENTER
                typeface = TextTools.typeface(config.font)
                setShadowLayer(4f * density, 0f, 1f * density, 0x99000000.toInt())
            }
            canvas.drawText(
                if (photo == null) "Добавьте фото" else "Файл фото не найден",
                photoRect.centerX(),
                photoRect.centerY(),
                empty
            )
        }
        canvas.restore()
        source?.recycle()

        if (film) drawFilmSprockets(canvas, inner, filmBand, density)

        if (!film && config.frameStyle != FrameStyle.NONE) {
            drawFrame(
                canvas = canvas,
                path = photoPath,
                config = config,
                thickness = frameWidth,
                density = density,
                color1 = frameColor,
                color2 = frameColor2
            )
        }

        val captionArea = if (polaroid) {
            RectF(
                inner.left + 6f * density,
                inner.bottom - bandHeight + 4f * density,
                inner.right - 6f * density,
                inner.bottom - 6f * density
            )
        } else {
            RectF(photoRect.left, photoRect.top, photoRect.right, photoRect.bottom)
        }
        if (config.textEnabled) {
            drawCaption(canvas, config, photo, captionArea, polaroid, minSide, density)
        }

        if (config.textEnabled && config.sticker.isNotBlank()) {
            val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = minSide * 0.155f
                textAlign = Paint.Align.CENTER
                setShadowLayer(5f * density, 0f, 2f * density, 0xAA000000.toInt())
            }
            canvas.drawText(
                config.sticker,
                photoRect.right - minSide * 0.11f,
                photoRect.top + minSide * 0.17f,
                stickerPaint
            )
        }

        return output
    }

    private fun drawShadow(canvas: Canvas, path: Path, config: WidgetConfig, density: Float, fill: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fill
            setShadowLayer(max(1f, config.shadowRadiusDp * density), 0f, 4f * density, 0x4D000000)
        }
        canvas.drawPath(path, paint)
    }

    private fun drawVignette(canvas: Canvas, rect: RectF) {
        val radius = max(rect.width(), rect.height()) * 0.78f
        val shader = RadialGradient(
            rect.centerX(),
            rect.centerY(),
            radius,
            intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, 0x73000000),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(rect, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader })
    }

    private fun drawFrame(
        canvas: Canvas,
        path: Path,
        config: WidgetConfig,
        thickness: Float,
        density: Float,
        color1: Int,
        color2: Int
    ) {
        if (thickness <= 0.5f) return
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = thickness
        }
        when (config.frameStyle) {
            FrameStyle.SOLID -> {
                paint.color = color1
                canvas.drawPath(path, paint)
            }
            FrameStyle.DOUBLE -> {
                paint.color = color2
                canvas.drawPath(path, paint)
                paint.color = color1
                paint.strokeWidth = thickness * 0.55f
                canvas.drawPath(path, paint)
            }
            FrameStyle.GRADIENT -> {
                val bounds = RectF()
                path.computeBounds(bounds, true)
                paint.shader = LinearGradient(
                    bounds.left, bounds.top, bounds.right, bounds.bottom,
                    color1, color2, Shader.TileMode.CLAMP
                )
                canvas.drawPath(path, paint)
            }
            FrameStyle.GARLAND -> {
                paint.color = 0xFF2F6B4F.toInt()
                paint.strokeWidth = thickness * 0.45f
                canvas.drawPath(path, paint)

                val measure = PathMeasure(path, false)
                val length = measure.length
                if (length > 0f) {
                    val step = (length / 26f).coerceAtLeast(10f * density)
                    val colors = intArrayOf(
                        0xFFF08A3C.toInt(),
                        0xFFE7C34A.toInt(),
                        0xFFC0394A.toInt(),
                        0xFF6FBF8F.toInt()
                    )
                    val position = FloatArray(2)
                    val dot = Paint(Paint.ANTI_ALIAS_FLAG)
                    val radius = (thickness * 0.7f).coerceAtLeast(2f * density)
                    var distance = 0f
                    var index = 0
                    while (distance <= length) {
                        measure.getPosTan(distance, position, null)
                        dot.color = colors[index % colors.size]
                        canvas.drawCircle(position[0], position[1], radius, dot)
                        distance += step
                        index++
                    }
                }
            }
            FrameStyle.FROST -> {
                paint.color = 0xE6FFFFFF.toInt()
                paint.strokeWidth = thickness
                canvas.drawPath(path, paint)
                paint.color = 0x66BFE4FF.toInt()
                paint.strokeWidth = thickness * 0.45f
                canvas.drawPath(path, paint)
            }
            FrameStyle.FILM, FrameStyle.NONE -> Unit
        }
    }

    private fun drawFilmSprockets(canvas: Canvas, inner: RectF, band: Float, density: Float) {
        val holeHeight = band * 0.40f
        val holeWidth = holeHeight * 1.25f
        val gap = holeWidth * 0.85f
        val top = inner.top + band / 2f
        val bottom = inner.bottom - band / 2f
        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF3EFE6.toInt() }
        var x = inner.left + gap
        while (x + holeWidth <= inner.right - gap / 2f) {
            canvas.drawRoundRect(
                x, top - holeHeight / 2f, x + holeWidth, top + holeHeight / 2f,
                holeHeight * 0.3f, holeHeight * 0.3f, holePaint
            )
            canvas.drawRoundRect(
                x, bottom - holeHeight / 2f, x + holeWidth, bottom + holeHeight / 2f,
                holeHeight * 0.3f, holeHeight * 0.3f, holePaint
            )
            x += holeWidth + gap
        }
    }

    private fun drawCaption(
        canvas: Canvas,
        config: WidgetConfig,
        photo: Photo?,
        area: RectF,
        polaroid: Boolean,
        minSide: Float,
        density: Float
    ) {
        val entries = ArrayList<Pair<String, Float>>()
        if (config.title.isNotBlank()) entries += config.title to 1f
        if (config.showDate) photo?.takenAt?.let { entries += TextTools.formatDate(it) to 0.62f }
        if (config.showCounter) photo?.takenAt?.let { millis ->
            TextTools.since(millis)?.let { entries += it to 0.58f }
        }
        if (config.note.isNotBlank()) entries += config.note to 0.55f
        if (entries.isEmpty() || area.height() < 6f) return

        val baseSize = if (polaroid) {
            (area.height() * 0.30f).coerceIn(8f * density, 28f * density)
        } else {
            (minSide * 0.072f).coerceIn(8f * density, 26f * density)
        }

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = TextTools.typeface(config.font)
            color = config.textColor
            textAlign = Paint.Align.CENTER
            setShadowLayer(3f * density, 0f, 1f * density, 0xC0000000.toInt())
        }

        val lineHeights = entries.map { baseSize * it.second * 1.28f }
        val rawTotal = lineHeights.sum()
        val available = area.height() * if (polaroid) 0.96f else 0.58f
        val factor = if (rawTotal > available && rawTotal > 0f) available / rawTotal else 1f
        val total = rawTotal * factor

        val left = area.left + 6f * density
        val right = area.right - 6f * density
        val top = if (polaroid) area.top else when (config.textPlacement) {
            TextPlacement.TOP -> area.top + 6f * density
            TextPlacement.CENTER -> area.centerY() - total / 2f
            TextPlacement.BOTTOM -> area.bottom - total - 4f * density
        }
        val bottom = top + total

        if (!polaroid) {
            val alpha = (config.plateAlpha.coerceIn(0f, 1f) * 255).toInt()
            if (alpha > 0) {
                canvas.drawRoundRect(
                    left, top - 6f * density, right, bottom + 4f * density,
                    12f * density, 12f * density,
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(alpha, 0, 0, 0) }
                )
            }
        }

        var y = top
        entries.forEachIndexed { index, entry ->
            paint.textSize = baseSize * entry.second * factor
            paint.isFakeBoldText = entry.second == 1f
            val maxWidth = (right - left - 10f * density).coerceAtLeast(10f)
            val text = TextUtils.ellipsize(entry.first, paint, maxWidth, TextUtils.TruncateAt.END).toString()
            val baseline = y - paint.fontMetrics.ascent
            canvas.drawText(text, area.centerX(), baseline, paint)
            y += lineHeights[index] * factor
        }
    }
}

object PhotoLoader {

    fun load(path: String, destination: RectF): Bitmap? {
        if (!java.io.File(path).exists()) return null
        val target = max(destination.width(), destination.height()).toInt().coerceAtLeast(96)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        val longest = max(bounds.outWidth, bounds.outHeight)
        while (longest / (sample * 2) >= target * 2) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return runCatching { BitmapFactory.decodeFile(path, options) }
            .getOrNull()
            ?: runCatching {
                BitmapFactory.decodeFile(path, BitmapFactory.Options().apply {
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                })
            }.getOrNull()
    }
}
