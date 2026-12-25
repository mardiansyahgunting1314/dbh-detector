package com.treemonitoring.measure

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlin.math.max

private const val KEPT_LONG_SIDE = 2048
private const val SEARCH_WIDTH = 640

/** An upright photo kept by the app, with the trunk's edges when they were found. */
data class TreePhoto(val file: File, val width: Int, val height: Int, val edges: Edges?)

/** The focal length the camera noted in the photo, in mm. */
fun notedFocalMm(raw: File): Double? =
    ExifInterface(raw.path).getAttributeDouble(ExifInterface.TAG_FOCAL_LENGTH, 0.0).takeIf { it > 0 }

/** Keeps the raw still upright and at most 2048 px, finds the trunk, and deletes the raw file. */
fun keepPhoto(context: Context, raw: File): TreePhoto {
    try {
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(raw.path, size)
        val longSide = max(size.outWidth, size.outHeight)
        if (longSide <= 0) throw IOException("unreadable photo")
        var sample = 1
        while (longSide / (sample * 2) >= KEPT_LONG_SIDE) sample *= 2
        val decoded = BitmapFactory.decodeFile(raw.path, BitmapFactory.Options().apply { inSampleSize = sample })
            ?: throw IOException("unreadable photo")
        val scale = minOf(1f, KEPT_LONG_SIDE.toFloat() / max(decoded.width, decoded.height))
        val turn = Matrix().apply {
            postScale(scale, scale)
            postRotate(ExifInterface(raw.path).rotationDegrees.toFloat())
        }
        val upright = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, turn, true)
        val file = File(File(context.filesDir, "photos").apply { mkdirs() }, "${UUID.randomUUID()}.jpg")
        file.outputStream().use { upright.compress(Bitmap.CompressFormat.JPEG, 85, it) }

        val small = Bitmap.createScaledBitmap(
            upright, SEARCH_WIDTH, max(20, SEARCH_WIDTH * upright.height / upright.width), true
        )
        val pixels = IntArray(small.width * small.height)
        small.getPixels(pixels, 0, small.width, 0, 0, small.width, small.height)
        return TreePhoto(file, upright.width, upright.height, findTrunk(pixels, small.width, small.height))
    } finally {
        raw.delete()
    }
}
