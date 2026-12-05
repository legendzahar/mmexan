package com.memories.widget.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.memories.widget.domain.Photo
import com.memories.widget.domain.WidgetConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object RenderCache {

    private const val FOLDER = "widget_render"

    private fun directory(context: Context): File =
        File(context.cacheDir, FOLDER).apply { mkdirs() }

    fun file(context: Context, config: WidgetConfig, photo: Photo?, width: Int, height: Int): File {
        val key = config.renderSignature(photo, width, height).hashCode().toString()
        return File(directory(context), "$key.png")
    }

    suspend fun render(
        context: Context,
        config: WidgetConfig,
        photo: Photo?,
        width: Int,
        height: Int
    ): Bitmap? = withContext(Dispatchers.Default) {
        val target = file(context, config, photo, width, height)
        if (target.exists() && target.length() > 0L) {
            BitmapFactory.decodeFile(target.absolutePath)?.let { return@withContext it }
        }
        val rendered = runCatching { WidgetRenderer.render(context, config, photo, width, height) }.getOrNull()
            ?: return@withContext null
        runCatching {
            FileOutputStream(target).use { out ->
                rendered.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        }
        rendered
    }

    suspend fun prune(context: Context) = withContext(Dispatchers.IO) {
        val cutoff = System.currentTimeMillis() - 3L * 24L * 60L * 60L * 1000L
        directory(context).listFiles()?.forEach { file ->
            if (file.lastModified() < cutoff) runCatching { file.delete() }
        }
    }
}
