package com.actioncut.feature.editor.ui.newsalert

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import com.actioncut.feature.editor.ui.pip.AiCutoutManager
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Decides which image file a card is drawn with. */
internal object CardPhoto {

    private const val MAX_SIDE = 2048

    /**
     * A photo the user uploaded is used as it is. Only the automatic (Cricbuzz / library)
     * photo has its background removed.
     */
    suspend fun resolve(context: Context, uploadedUri: String?, autoUri: String?): String? {
        if (!uploadedUri.isNullOrBlank()) {
            return withContext(Dispatchers.IO) { localCopy(context, uploadedUri) }
        }
        if (autoUri.isNullOrBlank()) return null
        return AiCutoutManager.getOrCreateCutoutUri(
            context = context,
            imageUriStr = autoUri,
            forceRefresh = false,
            softBottomFade = false,
        ) ?: autoUri
    }

    /** The renderer reads files only, so gallery photos are copied into app storage. */
    private fun localCopy(context: Context, uriStr: String): String? = runCatching {
        val dir = File(context.filesDir, "auto_card_uploads").apply { mkdirs() }
        val file = File(dir, "${uriStr.hashCode()}.png")
        if (!file.exists() || file.length() == 0L) {
            val bitmap = decode(context, Uri.parse(uriStr)) ?: return@runCatching null
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
        }
        Uri.fromFile(file).toString()
    }.getOrNull()

    private fun decode(context: Context, uri: Uri): Bitmap? {
        if (Build.VERSION.SDK_INT >= 28) {
            // ImageDecoder also applies the camera's rotation tag.
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val longest = maxOf(info.size.width, info.size.height)
                if (longest > MAX_SIDE) {
                    decoder.setTargetSize(
                        info.size.width * MAX_SIDE / longest,
                        info.size.height * MAX_SIDE / longest,
                    )
                }
            }
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val options = BitmapFactory.Options().apply {
            inSampleSize = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / inSampleSize > MAX_SIDE) inSampleSize *= 2
        }
        return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    }
}
