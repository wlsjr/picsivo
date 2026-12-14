package com.wlsjr.picsivo.app.ui.detail.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wlsjr.picsivo.app.ui.theme.*

/**
 * 滑块对比组件 — 等尺寸双图叠加 + 拖拽滑块 + 双指缩放 + 双击
 */
@Composable
fun SliderComparison(
    originalBitmap: Bitmap?,
    compressedBitmap: Bitmap?,
    modifier: Modifier = Modifier
) {
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var sliderPosition by remember { mutableFloatStateOf(0.5f) }

    // 缩放状态
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .clipToBounds()
            .background(BorderLight)
            .onSizeChanged { containerSize = it }
            .pointerInput(containerSize) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.5f, 5f)
                    if (scale > 1f) {
                        offset = (offset + pan).let { newOffset ->
                            val maxOffset = (scale - 1f) * containerSize.width / 2
                            Offset(
                                newOffset.x.coerceIn(-maxOffset, maxOffset),
                                newOffset.y.coerceIn(-maxOffset, maxOffset)
                            )
                        }
                    } else {
                        offset = Offset.Zero
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        scale = if (scale > 1f) 1f else 2f
                        if (scale <= 1f) offset = Offset.Zero
                    }
                )
            }
            .pointerInput(containerSize) {
                detectHorizontalDragGestures { change, _ ->
                    val newX = change.position.x / containerSize.width
                    sliderPosition = newX.coerceIn(0f, 1f)
                    change.consume()
                }
            }
    ) {
        if (containerSize.width > 0) {
            val sliderX = sliderPosition * containerSize.width

            // 右侧：压缩后图片（全屏，带缩放变换）
            if (compressedBitmap != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    withTransform({
                        translate(offset.x, offset.y)
                        scale(scale, scale)
                    }) {
                        drawImage(
                            compressedBitmap.asImageBitmap(),
                            dstSize = IntSize(size.width.toInt(), size.height.toInt())
                        )
                    }
                }
            }

            // 左侧：原图（裁剪到滑块位置，带缩放变换）
            if (originalBitmap != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    withTransform({
                        translate(offset.x, offset.y)
                        scale(scale, scale)
                    }) {
                        val clipWidth = sliderX
                        clipRect(left = 0f, top = 0f, right = clipWidth, bottom = size.height) {
                            drawImage(
                                originalBitmap.asImageBitmap(),
                                dstSize = IntSize(size.width.toInt(), size.height.toInt())
                            )
                        }
                    }
                }
            }

            // 无图片时的占位
            if (originalBitmap == null && compressedBitmap == null) {
                Text(
                    "滑块对比（暂无图片）",
                    color = TextTertiary,
                    fontSize = 14.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // 滑块分割线（不受缩放影响）
            val sliderOffsetDp = with(density) { (sliderX - 1).toDp() }
            Canvas(
                modifier = Modifier
                    .offset(x = sliderOffsetDp)
                    .width(2.dp)
                    .fillMaxHeight()
            ) {
                drawRect(color = Color.White, size = size)
            }

            // 缩放倍数角标
            if (scale > 1f) {
                Text(
                    "${"%.1f".format(scale)}x",
                    fontSize = 11.sp,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            // 左标签
            Text(
                "原图",
                fontSize = 11.sp,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(Color(0xFF3B82F6).copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )

            // 右标签
            Text(
                "压缩后",
                fontSize = 11.sp,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(Color(0xFF10B981).copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
