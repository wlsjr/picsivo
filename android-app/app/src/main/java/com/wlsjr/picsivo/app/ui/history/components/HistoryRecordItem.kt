package com.wlsjr.picsivo.app.ui.history.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wlsjr.picsivo.app.data.local.CompressionRecord
import com.wlsjr.picsivo.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryRecordItem(
    record: CompressionRecord,
    isMultiSelect: Boolean = false,
    isSelected: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    onDelete: () -> Unit = {},
    onShare: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AppDimens.radiusMd))
            .clickable(onClick = onClick),
        color = CardSurface,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 多选复选框
            if (isMultiSelect) {
                IconButton(
                    onClick = { /* handled by parent */ },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = if (isSelected) "已选择" else "未选择",
                        tint = if (isSelected) Primary else Border,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            // 格式标签
            Text(
                record.format,
                fontSize = 10.sp,
                color = TextTertiary,
                modifier = Modifier.wrapContentWidth()
            )

            Spacer(modifier = Modifier.width(8.dp))

            // 任务类型标签（统一显示"压缩"）
            Box(
                modifier = Modifier
                    .background(Primary.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    "压缩",
                    fontSize = 9.sp,
                    color = Primary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            // 文件名 + 大小 + 时间
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    record.inputFileName.ifEmpty { "图片" },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    "${formatBytes(record.originalSize)} → ${formatBytes(record.compressedSize)}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextTertiary
                )
                Text(
                    formatTimestamp(record.timestamp),
                    fontSize = 10.sp,
                    color = TextTertiary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // 压缩率
            Text(
                "${(record.compressionRatio * 100).toInt()}%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = if (record.isSmaller) Success else TextSecondary
            )

            // 操作按钮（仅在非多选模式显示）
            if (!isMultiSelect) {
                Spacer(modifier = Modifier.width(4.dp))
                // 分享按钮
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "分享",
                        tint = Primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                // 删除按钮
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Text("🗑", fontSize = 14.sp)
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "${bytes}B"
    bytes < 1024 * 1024 -> "${bytes / 1024}KB"
    else -> String.format("%.1fMB", bytes / (1024.0 * 1024.0))
}

private fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0) return "未知"
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
