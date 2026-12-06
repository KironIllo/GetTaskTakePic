package com.kironillo.presentation.testutil

import android.graphics.Bitmap
import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.FileOutputStream

/**
 * Возвращает строку из ресурсов тестируемого приложения.
 *
 * @param resId Идентификатор строкового ресурса.
 * @param args Аргументы форматирования.
 * @return Локализованная строка.
 */
internal fun string(
    resId: Int,
    vararg args: Any,
): String = InstrumentationRegistry.getInstrumentation().targetContext.getString(resId, *args)

/**
 * Возвращает строку множественного числа из ресурсов тестируемого приложения.
 *
 * @param resId Идентификатор plurals-ресурса.
 * @param count Количество для выбора формы.
 * @return Локализованная строка.
 */
internal fun pluralString(
    resId: Int,
    count: Int,
): String =
    InstrumentationRegistry
        .getInstrumentation()
        .targetContext
        .resources
        .getQuantityString(resId, count, count)

/**
 * Создаёт временный JPEG-файл и возвращает URI для экрана проверки фотографии.
 *
 * @return URI локального файла с корректным изображением.
 */
internal fun createPhotoFile(): Uri {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    val file = File(context.cacheDir, "ui-test-${System.nanoTime()}.jpg")
    val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
    FileOutputStream(file).use { output ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
    }
    return Uri.fromFile(file)
}
