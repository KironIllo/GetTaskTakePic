package com.kironillo.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlin.math.roundToInt

internal class UploadPhotoCache(private val context: Context) {
    private val lock = Mutex()

    suspend fun prepare(uri: Uri): File = withContext(Dispatchers.IO) {
        lock.withLock {
            val directory = File(context.cacheDir, "upload-jpeg-v1")
            if (!directory.isDirectory && !directory.mkdirs()) throw IOException("Cannot create photo cache")
            val digest = MessageDigest.getInstance("SHA-256").digest(uri.toString().toByteArray())
            val target = File(directory, digest.joinToString("") { "%02x".format(it) } + ".jpg")
            if (!target.isFile || target.length() == 0L) {
                val temporary = File.createTempFile("photo-", ".tmp", directory)
                try {
                    encode(uri, temporary)
                    if (!temporary.renameTo(target)) throw IOException("Cannot store prepared photo")
                } finally {
                    temporary.delete()
                }
            }
            val now = System.currentTimeMillis()
            target.setLastModified(now)
            directory.listFiles()?.forEach { file ->
                if (file != target && now - file.lastModified() > RETENTION_MS) file.delete()
            }
            target
        }
    }

    suspend fun discard(file: File) = withContext(Dispatchers.IO) {
        lock.withLock { file.delete() }
    }

    private fun encode(uri: Uri, destination: File) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open(uri).use { BitmapFactory.decodeStream(it, null, bounds) }
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        if (minOf(bounds.outWidth, bounds.outHeight) <= 0) throw IOException("Cannot decode photo dimensions")
        var sample = 1
        while (longest / sample / 2 >= MAX_SIDE) sample *= 2
        val orientation = open(uri).use { input ->
            ExifInterface(input).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }
        val bitmap = open(uri).use { input ->
            BitmapFactory.decodeStream(input, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: throw IOException("Cannot decode photo")
        try {
            val factor = minOf(1f, MAX_SIDE.toFloat() / maxOf(bitmap.width, bitmap.height))
            val scaled = Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * factor).roundToInt().coerceAtLeast(1),
                (bitmap.height * factor).roundToInt().coerceAtLeast(1),
                true,
            )
            try {
                val normalized = Bitmap.createBitmap(scaled, 0, 0, scaled.width, scaled.height, transform(orientation), true)
                try {
                    destination.outputStream().use {
                        if (!normalized.compress(Bitmap.CompressFormat.JPEG, 82, it)) throw IOException("Cannot encode JPEG")
                    }
                } finally {
                    if (normalized !== scaled) normalized.recycle()
                }
            } finally {
                if (scaled !== bitmap) scaled.recycle()
            }
        } finally {
            bitmap.recycle()
        }
    }

    private fun open(uri: Uri) = context.contentResolver.openInputStream(uri)
        ?: throw IOException("Cannot open photo")

    private fun transform(orientation: Int): Matrix = Matrix().apply {
        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { setRotate(90f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> { setRotate(270f); postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(270f)
        }
    }

    private companion object {
        const val MAX_SIDE = 1600
        const val RETENTION_MS = 24 * 60 * 60 * 1000L
    }
}
