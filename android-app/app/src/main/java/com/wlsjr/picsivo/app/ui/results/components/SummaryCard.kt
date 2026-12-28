package com.wlsjr.picsivo.app.ui.results.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wlsjr.picsivo.app.compress.CompressionResult
import com.wlsjr.picsivo.app.ui.theme.*

@Composable
fun SummaryCard(
    results: List<CompressionResult>,
    onSaveAllClick: () -> Unit = {},
    onShareAllClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val totalInput = results.sumOf { it.inputSize }
    val totalOutput = results.sumOf { it.outputSize }
    val savingsPercent = if (totalInput > 0) ((1f - totalOutput.toFloat() / totalInput.toFloat()) * 100).toInt() else 0
    val qualityScore: Int? = null // TODO: calculate from actual SSIM scores

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppDimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 大号压缩率
            Text(
                "-$savingsPercent%",
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = Success,
                lineHeight = 48.sp
            )
            Text("总体积缩减", fontSize = 13.sp, color = TextSecondary)

            Spacer(modifier = Modifier.height(10.dp))

            // 前后大小对比
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BorderLight, RoundedCornerShape(AppDimens.radiusMd))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        formatFileSize(totalInput),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = TextPrimary
                    )
                    Text("压缩前", fontSize = 10.sp, color = TextTertiary)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(SuccessLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = Success,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        formatFileSize(totalOutput),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Success
                    )
                    Text("压缩后", fontSize = 10.sp, color = TextTertiary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 画质评分条
            qualityScore?.let { QualityBar(score = it) }
        }
    }
}

@Composable
fun QualityBar(score: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("画质评分", fontSize = 12.sp, color = TextSecondary)
            Text(
                "$score / 100",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Primary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { score / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = Primary,
            trackColor = BorderLight
        )
    }
}

fun formatFileSize(bytes: Int): String {
    return when {
        bytes < 1024 -> "${bytes}B"
        bytes < 1024 * 1024 -> "${bytes / 1024}KB"
        else -> String.format("%.1fMB", bytes / (1024.0 * 1024.0))
    }
}
