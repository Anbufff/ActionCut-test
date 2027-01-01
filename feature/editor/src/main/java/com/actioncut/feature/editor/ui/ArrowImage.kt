package com.actioncut.feature.editor.ui.arrow

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.net.Uri
import com.actioncut.core.model.PipAnimation
import java.io.File
import java.io.FileOutputStream

/** Draws the TV-style highlight arrow as a transparent PNG, one file per direction. */
internal object ArrowImage {

    private const val SIZE = 512

    fun uri(context: Context, direction: PipAnimation): String {
        val dir = File(context.filesDir, "arrows").apply { mkdirs() }
        val file = File(dir, "${direction.name.lowercase()}.png")
        if (!file.exists() || file.length() == 0L) {
            val bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            // The shape below points down; turn it towards the wanted direction.
            val degrees = when (direction) {
                PipAnimation.BOUNCE_LEFT -> 90f
                PipAnimation.BOUNCE_UP -> 180f
                PipAnimation.BOUNCE_RIGHT -> 270f
                else -> 0f
            }
            canvas.rotate(degrees, SIZE / 2f, SIZE / 2f)
            val path = Path().apply {
                moveTo(186f, 40f)
                lineTo(326f, 40f)
                lineTo(326f, 260f)
                lineTo(438f, 260f)
                lineTo(256f, 472f)
                lineTo(74f, 260f)
                lineTo(186f, 260f)
                close()
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeJoin = Paint.Join.ROUND
                strokeWidth = 44f
                color = Color.WHITE
            }
            canvas.drawPath(path, paint)
            paint.style = Paint.Style.FILL
            paint.color = 0xFFFFD600.toInt()
            canvas.drawPath(path, paint)
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
        }
        return Uri.fromFile(file).toString()
    }
}
