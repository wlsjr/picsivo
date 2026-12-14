package com.wlsjr.picsivo.app.ui.results

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wlsjr.picsivo.app.ui.results.components.ResultItem
import com.wlsjr.picsivo.app.ui.results.components.SummaryCard
import com.wlsjr.picsivo.app.ui.theme.*
import com.wlsjr.picsivo.app.viewmodel.ResultsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    onImageClick: (Int) -> Unit = {},
    onBackToHome: () -> Unit = {},
    viewModel: ResultsViewModel = hiltViewModel()
) {
    val results by viewModel.results.collectAsState()
    var showSaveDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // TopAppBar
        TopAppBar(
            title = {
                Text(
                    "压缩结果",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBackToHome) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = TextPrimary)
                }
            },
            actions = {
                IconButton(onClick = { showSaveDialog = true }) {
                    Icon(Icons.Default.Save, "保存全部", tint = Primary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = AppBackground,
                titleContentColor = TextPrimary
            )
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(14.dp)
        ) {
            // 1. 总结卡片
            SummaryCard(results = results)

            Spacer(modifier = Modifier.height(6.dp))

            // 2. 结果列表
            if (results.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(results) { index, result ->
                        ResultItem(
                            result = result,
                            onClick = {
                                viewModel.selectResult(index)
                                onImageClick(index)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 3. 返回首页按钮
            TextButton(
                onClick = onBackToHome,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("← 返回首页", color = TextSecondary)
            }

            // 底部安全区
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }

    // 保存确认对话框
    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("保存全部图片") },
            text = { Text("是否保存全部图片到 Pictures/PicSivo 目录？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSaveDialog = false
                        viewModel.saveAllResults { count ->
                            Toast.makeText(context, "已保存 $count 张图片", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("确认", color = Primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}
