package com.kironillo.data.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class UploadPhotoCacheTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val cache = UploadPhotoCache(context)

    @Test
    fun encodesJpegPreservesRatioAndReusesPreparedFile() = runBlocking {
        val source = File.createTempFile("upload-source", ".png", context.cacheDir)
        val bitmap = Bitmap.createBitmap(3200, 1800, Bitmap.Config.ARGB_8888)
        val random = kotlin.random.Random(42)
        val row = IntArray(bitmap.width)
        repeat(bitmap.height) { y ->
            row.indices.forEach { x -> row[x] = random.nextInt() or (0xff shl 24) }
            bitmap.setPixels(row, 0, bitmap.width, 0, y, bitmap.width, 1)
        }
        source.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        bitmap.recycle()
        val uri = Uri.fromFile(source)
        try {
            val jpeg = cache.prepare(uri)
            try {
                assertDimensions(jpeg, 1600, 900)
                Log.i("UploadPhotoCacheTest", "PNG ${source.length()} bytes -> JPEG ${jpeg.length()} bytes")
                assertTrue(jpeg.length() < source.length())
                assertTrue(source.delete())
                assertEquals(jpeg, cache.prepare(uri))
                cache.discard(jpeg)
                assertTrue(!jpeg.exists())
            } finally {
                jpeg.delete()
            }
        } finally {
            source.delete()
        }
        Unit
    }

    @Test
    fun appliesExifRotation() = runBlocking {
        val source = File.createTempFile("upload-exif", ".jpg", context.cacheDir)
        try {
            val bitmap = Bitmap.createBitmap(400, 200, Bitmap.Config.ARGB_8888)
            source.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it)) }
            bitmap.recycle()
            ExifInterface(source.absolutePath).apply {
                setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
                saveAttributes()
            }
            val jpeg = cache.prepare(Uri.fromFile(source))
            try {
                assertDimensions(jpeg, 200, 400)
                Log.i("UploadPhotoCacheTest", "EXIF JPEG ${source.length()} bytes -> JPEG ${jpeg.length()} bytes")
            } finally {
                jpeg.delete()
            }
        } finally {
            source.delete()
        }
        Unit
    }

    @Test
    fun rejectsCorruptFile() = runBlocking {
        val source = File.createTempFile("upload-invalid", ".jpg", context.cacheDir)
        try {
            source.writeText("not a picture")
            try {
                cache.prepare(Uri.fromFile(source))
                fail("Expected an IOException")
            } catch (_: IOException) {
                // Expected for an undecodable image.
            }
        } finally {
            source.delete()
        }
        Unit
    }

    private fun assertDimensions(file: File, width: Int, height: Int) {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, options)
        assertEquals("image/jpeg", options.outMimeType)
        assertEquals(width, options.outWidth)
        assertEquals(height, options.outHeight)
    }
}
