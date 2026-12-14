package com.wlsjr.picsivo.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wlsjr.picsivo.app.ui.theme.*

@Composable
fun CompressOnlyCard(
    imageCount: Int,
    onCompressClick: () -> Unit,
    isCtaEnabled: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppDimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp)
        ) {
            // 压缩说明
            Row(
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(PrimaryLight, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        "自动最优",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "保持 PNG/JPEG 原格式",
                    fontSize = 11.sp,
                    color = TextTertiary
                )
            }

            Text(
                "自动为每张图选择最佳参数，在保证视觉质量的前提下获得最小文件体积。",
                fontSize = 12.sp,
                color = TextTertiary,
                lineHeight = 16.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // 压缩按钮
            Button(
                onClick = onCompressClick,
                enabled = isCtaEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppDimens.buttonHeight),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    disabledContainerColor = Disabled,
                    disabledContentColor = DisabledText
                ),
                shape = RoundedCornerShape(AppDimens.radiusMd)
            ) {
                Text(
                    if (imageCount > 0) "开始压缩（$imageCount 张）" else "开始压缩",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
