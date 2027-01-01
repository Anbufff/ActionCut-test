package com.actioncut.feature.editor.ui.preview

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.actioncut.core.model.Clip
import com.actioncut.core.model.Keyframes
import com.actioncut.core.model.PipAnimations
import kotlin.math.roundToInt

/** Bouncing highlight arrows: drag to move, pinch to resize, tap to select. */
@Composable
internal fun ArrowLayer(
    arrows: List<Clip>,
    playheadMs: Long,
    onSelect: (String) -> Unit,
    onMove: (String, Float, Float) -> Unit,
    onScale: (String, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()

        arrows.filter { it.contains(playheadMs) }.forEach { clip ->
            key(clip.id) {
                val bitmap = remember(clip.mediaUri) {
                    clip.mediaUri?.let { BitmapFactory.decodeFile(Uri.parse(it).path) }?.asImageBitmap()
                } ?: ImageBitmap(1, 1)
                val shown = Keyframes.propsAt(clip, playheadMs - clip.timelineStartMs).transform
                val current by rememberUpdatedState(clip.copy(transform = shown))
                val select by rememberUpdatedState(onSelect)
                val move by rememberUpdatedState(onMove)
                val resize by rememberUpdatedState(onScale)

                val side = minOf(w, h) * shown.scale
                val pull = PipAnimations.bounce(playheadMs - clip.timelineStartMs) *
                    PipAnimations.BOUNCE_AMOUNT * side
                val left = w / 2f + shown.offsetX / 2f * w - side / 2f -
                    clip.pipAnimation.dirX * pull
                val top = h / 2f + shown.offsetY / 2f * h - side / 2f -
                    clip.pipAnimation.dirY * pull
                val sideDp = with(LocalDensity.current) { side.toDp() }

                Image(
                    bitmap = bitmap,
                    contentDescription = "Arrow",
                    modifier = Modifier
                        .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
                        .size(sideDp)
                        .pointerInput(clip.id) { detectTapGestures { select(current.id) } }
                        .pointerInput(clip.id, w, h) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val c = current
                                select(c.id)
                                if (zoom != 1f) resize(c.id, c.transform.scale * zoom)
                                move(
                                    c.id,
                                    c.transform.offsetX + pan.x / (w / 2f),
                                    c.transform.offsetY + pan.y / (h / 2f),
                                )
                            }
                        },
                )
            }
        }
    }
}
