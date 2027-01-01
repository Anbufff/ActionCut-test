package com.actioncut.feature.editor.ui.newsalert

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.actioncut.feature.editor.ui.pip.AiCutoutManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun AutoCardPreviewDialog(
    entry: AutoCardEntry,
    photoUri: String?,
    position: Int,
    total: Int,
    backgroundKey: String,
    onShow: (Int) -> Unit,
    onDismiss: () -> Unit,
    onPickPhoto: () -> Unit,
    onNextDesign: () -> Unit,
    onApplyPhotoToAll: () -> Unit,
    onApplyDesignToAll: () -> Unit,
    onResetPhotos: () -> Unit,
) {
    val context = LocalContext.current

    // Same cutout + renderer steps as the final export, so the preview matches it.
    val preview by produceState<Bitmap?>(null, entry, photoUri, backgroundKey) {
        value = null
        value = withContext(Dispatchers.IO) {
            runCatching {
                val cutout = photoUri?.let {
                    AiCutoutManager.getOrCreateCutoutUri(
                        context = context,
                        imageUriStr = it,
                        forceRefresh = false,
                        softBottomFade = false,
                    ) ?: it
                }
                val full = AutoCardRenderer.renderCardBitmap(context, entry, cutout)
                Bitmap.createScaledBitmap(full, 960, 540, true).also { full.recycle() }
            }.getOrNull()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF1B1B20),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(enabled = position > 0, onClick = { onShow(position - 1) }) {
                        Text("‹ Prev")
                    }
                    Text("${position + 1} / $total", color = Color.White, fontSize = 13.sp)
                    TextButton(enabled = position < total - 1, onClick = { onShow(position + 1) }) {
                        Text("Next ›")
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black),
                    contentAlignment = Alignment.Center,
                ) {
                    val bmp = preview
                    if (bmp == null) {
                        CircularProgressIndicator(color = Color(0xFF00E5FF))
                    } else {
                        Image(bmp.asImageBitmap(), "Card preview", Modifier.fillMaxWidth())
                    }
                }

                PreviewButtonRow(
                    "Photo மாற்று" to onPickPhoto,
                    "Photo → Apply All" to onApplyPhotoToAll,
                )
                PreviewButtonRow(
                    AutoCardRenderer.layoutName(entry.layoutIdx) + " ⟳" to onNextDesign,
                    "Design → Apply All" to onApplyDesignToAll,
                )
                PreviewButtonRow(
                    "Reset Photos" to onResetPhotos,
                    "Done" to onDismiss,
                )
            }
        }
    }
}

@Composable
private fun PreviewButtonRow(vararg buttons: Pair<String, () -> Unit>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        buttons.forEach { (label, onClick) ->
            OutlinedButton(
                onClick = onClick,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(label, color = Color.White, fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}
