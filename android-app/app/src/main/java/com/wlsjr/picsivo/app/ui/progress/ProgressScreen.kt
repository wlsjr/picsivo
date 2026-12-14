package com.wlsjr.picsivo.app.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wlsjr.picsivo.app.compress.CompressionStatus
import com.wlsjr.picsivo.app.compress.CompressionTask
import com.wlsjr.picsivo.app.ui.progress.components.ProgressPreview
import com.wlsjr.picsivo.app.ui.progress.components.StatsCard
import com.wlsjr.picsivo.app.ui.progress.components.TaskList
import com.wlsjr.picsivo.app.ui.theme.*
import com.wlsjr.picsivo.app.viewmodel.ProgressViewModel

@Composable
fun ProgressScreen(
    onNavigateToResults: () -> Unit = {},
    onBackClick: () -> Unit = {},
    viewModel: ProgressViewModel = hiltViewModel()
) {
    val overallProgress by viewModel.overallProgress.collectAsState()
    val totalSavedBytes by viewModel.totalSavedBytes.collectAsState()
    val avgRatio by viewModel.avgCompressionRatio.collectAsState()
    val timeRemaining by viewModel.estimatedTimeRemaining.collectAsState()
    val currentTasks by viewModel.tasks.collectAsState()
    val isCompleted by viewModel.isCompleted.collectAsState()

    // 初始化
    LaunchedEffect(Unit) {
        viewModel.init()
    }

    // 完成后自动跳转
    LaunchedEffect(isCompleted) {
        if (isCompleted) {
            kotlinx.coroutines.delay(500)
            onNavigateToResults()
        }
    }

    val completedCount = currentTasks.count { it.status == CompressionStatus.COMPLETED }
    val totalCount = currentTasks.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .displayCutoutPadding()
    ) {
        // 顶部栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, "返回", tint = TextPrimary)
            }
            Text(
                "正在压缩 ($completedCount/$totalCount)",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            IconButton(onClick = { viewModel.cancel() }) {
                Icon(Icons.Default.Close, "取消", tint = Error)
            }
        }

        // 主内容区（卡片内）
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = AppDimens.screenPaddingH),
            shape = RoundedCornerShape(AppDimens.radiusLg),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. 进度预览区
                ProgressPreview(progress = overallProgress)

                // 2. 进度条
                LinearProgressIndicator(
                    progress = { overallProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Success,
                    trackColor = BorderLight
                )

                // 3. 统计卡片 2x2
                StatsCard(
                    savedBytes = totalSavedBytes,
                    timeRemaining = timeRemaining,
                    compressionRatio = avgRatio,
                    completedCount = completedCount,
                    totalCount = totalCount
                )

                // 4. 文件列表
                TaskList(
                    tasks = currentTasks,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 底部安全区
        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}
