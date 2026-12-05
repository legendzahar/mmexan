package com.memories.widget.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.memories.widget.render.ImageBounds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID
import kotlin.math.max

class PhotoStore(context: Context) {

    private val appContext = context.applicationContext
    private val photosDir: File = File(appContext.filesDir, "photos").apply { mkdirs() }

    data class Imported(val path: String, val takenAt: Long?)

    suspend fun import(uri: Uri): Imported? = withContext(Dispatchers.IO) {
        val decoded = decodeSampled(uri, MAX_SIDE) ?: return@withContext null
        val bitmap = runCatching { ImageBounds.trimTransparent(decoded) }.getOrElse { decoded }
        val file = File(photosDir, "${UUID.randomUUID()}.jpg")
        try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
        } catch (t: Throwable) {
            file.delete()
            return@withContext null
        } finally {
            bitmap.recycle()
        }
        Imported(file.absolutePath, readTakenAt(uri))
    }

    suspend fun importAsset(assetPath: String): Imported? = withContext(Dispatchers.IO) {
        val decoded = runCatching {
            appContext.assets.open(assetPath).use { BitmapFactory.decodeStream(it) }
        }.getOrNull() ?: return@withContext null
        val bitmap = runCatching { ImageBounds.trimTransparent(decoded) }.getOrElse { decoded }
        val file = File(photosDir, "${UUID.randomUUID()}.jpg")
        try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
        } catch (t: Throwable) {
            file.delete()
            return@withContext null
        } finally {
            bitmap.recycle()
        }
        Imported(file.absolutePath, null)
    }

    fun demoAssets(): List<String> = runCatching {
        appContext.assets.list("demo")?.sorted().orEmpty()
    }.getOrDefault(emptyList())

    suspend fun copy(path: String): String = withContext(Dispatchers.IO) {
        val src = File(path)
        if (!src.exists()) return@withContext path
        val dst = File(photosDir, "${UUID.randomUUID()}.jpg")
        runCatching { src.copyTo(dst, overwrite = true) }
        if (dst.exists()) dst.absolutePath else path
    }

    suspend fun deleteIfUnreferenced(path: String, photoDao: PhotoDao) = withContext(Dispatchers.IO) {
        if (photoDao.countByPath(path) == 0) {
            runCatching { File(path).delete() }
        }
    }

    suspend fun deleteFiles(paths: List<String>) = withContext(Dispatchers.IO) {
        paths.forEach { runCatching { File(it).delete() } }
    }

    private fun decodeSampled(uri: Uri, maxSide: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        appContext.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        val longest = max(bounds.outWidth, bounds.outHeight)
        while (longest / (sample * 2) >= maxSide) sample *= 2
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return appContext.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    }

    private fun readTakenAt(uri: Uri): Long? = runCatching {
        appContext.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            val raw = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                ?: exif.getAttribute(ExifInterface.TAG_DATETIME)
                ?: return@use null
            val format = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US)
            format.parse(raw)?.time
        }
    }.getOrNull()

    companion object {
        private const val MAX_SIDE = 1600
    }
}
