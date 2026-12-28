package com.wlsjr.picsivo.app.ui.detail.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wlsjr.picsivo.app.compress.CompressionResult
import com.wlsjr.picsivo.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

/**
 * 元数据卡片 — 使用实际压缩结果数据
 */
@Composable
fun DetailDataCard(
    result: CompressionResult?,
    processingTime: String = "未知",
    inputPath: String = "",
    outputPath: String = "",
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppDimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DetailRow("文件名", result?.inputFileName ?: "未知")
            DetailRow("原始大小", formatBytes(result?.inputSize ?: 0))
            DetailRow("压缩后", formatBytes(result?.outputSize ?: 0))
            DetailRow(
                "压缩率",
                "${(result?.compressionRatio ?: 0f) * 100}%",
                isGreen = (result?.isSmaller == true)
            )
            DetailRow("输出格式", result?.outputFormat?.name ?: "未知")
            DetailRow("画质评分", "—")
            DetailRow("处理时间", processingTime)

            // 路径信息
            PathRow("原图路径", inputPath.ifEmpty { "路径未知" })
            PathRow("目标路径", outputPath.ifEmpty { "路径未知" })
        }
    }
}

/**
 * 元数据卡片 — 从历史记录数据构建（含路径信息）
 */
@Composable
fun DetailDataCard(
    fileName: String,
    originalSize: Long,
    compressedSize: Long,
    format: String,
    qualityScore: Int,
    processingTime: Long,
    inputPath: String = "",
    outputPath: String = "",
    timestamp: Long = 0,
    modifier: Modifier = Modifier
) {
    val ratio = if (originalSize > 0) (compressedSize - originalSize).toFloat() / originalSize else 0f
    val isSmaller = compressedSize < originalSize

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppDimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DetailRow("文件名", fileName.ifEmpty { "未知" })
            DetailRow("原始大小", formatBytesLong(originalSize))
            DetailRow("压缩后", formatBytesLong(compressedSize))
            DetailRow(
                "压缩率",
                "${(ratio * 100).toInt()}.0%",
                isGreen = isSmaller
            )
            DetailRow("输出格式", format.ifEmpty { "未知" })
            DetailRow("画质评分", if (qualityScore > 0) "$qualityScore/100" else "—")
            DetailRow("处理时间", if (processingTime > 0) "${processingTime}ms" else "未知")
            DetailRow("生成时间", formatTimestamp(timestamp))

            // 路径信息
            PathRow("原图路径", inputPath)
            PathRow("目标路径", outputPath)
        }
    }
}

@Composable
private fun PathRow(label: String, path: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            fontSize = 10.sp,
            color = TextTertiary,
            modifier = Modifier.padding(bottom = 2.dp)
        )
        val displayText = if (path.isEmpty()) "路径未知" else path
        Text(
            displayText,
            fontSize = 10.sp,
            color = TextSecondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String, isGreen: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            fontSize = 12.sp,
            color = TextSecondary
        )
        Text(
            value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            color = if (isGreen) Success else TextPrimary
        )
    }
}

private fun formatBytes(bytes: Int): String {
    return when {
        bytes < 1024 -> "${bytes}B"
        bytes < 1024 * 1024 -> "${bytes / 1024}KB"
        else -> String.format("%.1fMB", bytes / (1024.0 * 1024.0))
    }
}

private fun formatBytesLong(bytes: Long): String {
    return when {
        bytes < 1024 -> "${bytes}B"
        bytes < 1024 * 1024 -> "${bytes / 1024}KB"
        else -> String.format("%.1fMB", bytes / (1024.0 * 1024.0))
    }
}

private fun formatTimestamp(timestamp: Long): String {
    if (timestamp <= 0) return "未知"
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
