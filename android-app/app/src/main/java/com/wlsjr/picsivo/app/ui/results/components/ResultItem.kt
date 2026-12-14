package com.wlsjr.picsivo.app.ui.results.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wlsjr.picsivo.app.compress.CompressionResult
import com.wlsjr.picsivo.app.ui.theme.*

@Composable
fun ResultItem(
    result: CompressionResult,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(AppDimens.radiusMd),
        color = CardSurface,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 格式标签
            Text(
                result.outputFormat.name,
                fontSize = 10.sp,
                color = TextTertiary,
                modifier = Modifier.wrapContentWidth()
            )

            Spacer(modifier = Modifier.width(10.dp))

            // 文件名 + 大小 + 路径
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    result.inputFileName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    "${formatFileSize(result.inputSize)} → ${formatFileSize(result.outputSize)}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextTertiary
                )
                val inputPath = result.inputPath
                val outputPath = result.outputUri?.path ?: ""
                val pathText = if (inputPath.isNotEmpty() && outputPath.isNotEmpty()) {
                    "$inputPath → $outputPath"
                } else if (inputPath.isNotEmpty()) {
                    inputPath
                } else if (outputPath.isNotEmpty()) {
                    outputPath
                } else {
                    "路径未知"
                }
                Text(
                    pathText,
                    fontSize = 10.sp,
                    color = TextTertiary,
                    maxLines = 2
                )
            }

            // 压缩率
            Text(
                "${(result.compressionRatio * 100).toInt()}%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = if (result.isSmaller) Success else TextSecondary
            )
        }
    }
}
