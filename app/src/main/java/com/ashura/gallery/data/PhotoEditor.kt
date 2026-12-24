package com.ashura.gallery.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class PhotoFilter(val label: String) {
    NONE("Original"),
    BW("B&W"),
    SEPIA("Sepia"),
    WARM("Warm"),
    COOL("Cool"),
    BRIGHT("Bright")
}

data class EditState(
    val rotation: Int = 0,
    val flipH: Boolean = false,
    val flipV: Boolean = false,
    val filter: PhotoFilter = PhotoFilter.NONE
)

suspend fun Context.exportEdited(source: Uri, edit: EditState): Uri? = withContext(Dispatchers.IO) {
    runCatching {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, opts) }
        var sample = 1
        while (opts.outWidth / sample > 2048 || opts.outHeight / sample > 2048) sample *= 2
        val bmp = contentResolver.openInputStream(source)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return@runCatching null

        val matrix = Matrix().apply {
            postRotate(edit.rotation.toFloat())
            postScale(if (edit.flipH) -1f else 1f, if (edit.flipV) -1f else 1f)
        }
        val transformed = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)

        val out = Bitmap.createBitmap(transformed.width, transformed.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint()
        val cm = ColorMatrix()
        when (edit.filter) {
            PhotoFilter.NONE -> {}
            PhotoFilter.BW -> cm.setSaturation(0f)
            PhotoFilter.SEPIA -> cm.set(floatArrayOf(
                0.393f, 0.769f, 0.189f, 0f, 0f,
                0.349f, 0.686f, 0.168f, 0f, 0f,
                0.272f, 0.534f, 0.131f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ))
            PhotoFilter.WARM -> cm.setScale(1.15f, 1.0f, 0.85f, 1f)
            PhotoFilter.COOL -> cm.setScale(0.85f, 1.0f, 1.15f, 1f)
            PhotoFilter.BRIGHT -> cm.set(floatArrayOf(
                1.2f, 0f, 0f, 0f, 15f,
                0f, 1.2f, 0f, 0f, 15f,
                0f, 0f, 1.2f, 0f, 15f,
                0f, 0f, 0f, 1f, 0f
            ))
        }
        if (edit.filter != PhotoFilter.NONE) paint.colorFilter = ColorMatrixColorFilter(cm)
        canvas.drawBitmap(transformed, 0f, 0f, paint)

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "edited_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/AshuraGallery")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val target = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching null
        contentResolver.openOutputStream(target)?.use { out.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear(); values.put(MediaStore.Images.Media.IS_PENDING, 0)
            contentResolver.update(target, values, null, null)
        }
        target
    }.getOrNull()
}
