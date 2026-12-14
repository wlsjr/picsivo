package com.wlsjr.picsivo.app.ui.history

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wlsjr.picsivo.app.ui.history.components.HistoryRecordItem
import com.wlsjr.picsivo.app.ui.theme.*
import com.wlsjr.picsivo.app.viewmodel.HistoryDateGroup
import com.wlsjr.picsivo.app.viewmodel.HistoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onRecordClick: (Long) -> Unit = {},
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val dateGroups by viewModel.dateGroups.collectAsState()
    val isMultiSelect by viewModel.isMultiSelect.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    val recordCount by viewModel.recordCount.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.saveSelectedToFolder(it) { count ->
                toastMessage = "已保存 $count 张"
            }
        }
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            kotlinx.coroutines.delay(2000)
            toastMessage = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .displayCutoutPadding()
    ) {
        // 顶部栏
        if (isMultiSelect) {
            MultiSelectTopBar(
                selectedCount = selectedIds.size,
                onCancel = { viewModel.exitMultiSelect() },
                onDelete = { showDeleteConfirm = true },
                onSave = { folderPicker.launch(null) }
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "历史记录",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                if (recordCount > 0) {
                    IconButton(onClick = { showClearConfirm = true }) {
                        Icon(Icons.Default.Delete, "清空全部", tint = TextSecondary)
                    }
                }
            }
        }

        // 内容区
        if (dateGroups.isEmpty()) {
            // 空状态
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📋", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "还没有压缩记录",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    Text(
                        "去主页压缩一张图片吧",
                        fontSize = 12.sp,
                        color = TextTertiary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = AppDimens.screenPaddingH),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                dateGroups.forEach { group ->
                    item {
                        Text(
                            group.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextTertiary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    items(group.records, key = { it.id }) { record ->
                        HistoryRecordItem(
                            record = record,
                            isMultiSelect = isMultiSelect,
                            isSelected = record.id in selectedIds,
                            onClick = {
                                if (isMultiSelect) {
                                    viewModel.toggleSelection(record.id)
                                } else {
                                    onRecordClick(record.id)
                                }
                            },
                            onLongClick = {
                                if (!isMultiSelect) {
                                    viewModel.enterMultiSelect()
                                    viewModel.toggleSelection(record.id)
                                }
                            },
                            onDelete = { viewModel.deleteRecord(record.id) }
                        )
                    }
                }
            }
        }

        // Toast 提示
        toastMessage?.let { msg ->
            LaunchedEffect(msg) {
                // Toast 显示由外部处理
            }
        }

        Spacer(modifier = Modifier.navigationBarsPadding())
    }

    // 删除确认对话框
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("确认删除") },
            text = { Text("删除此记录会将生成的文件也一并删除，确定要删除吗？") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteSelected()
                    showDeleteConfirm = false
                }) {
                    Text("删除", color = Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 清空确认对话框
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("确认清空") },
            text = { Text("将删除所有历史记录及其对应的压缩文件，此操作不可恢复。确定要清空吗？") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAll()
                    showClearConfirm = false
                }) {
                    Text("清空", color = Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun MultiSelectTopBar(
    selectedCount: Int,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onSave: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "已选择 $selectedCount 项",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onCancel) {
                Text("取消", fontSize = 12.sp, color = TextSecondary)
            }
            TextButton(onClick = onSave) {
                Text("💾另存为", fontSize = 12.sp, color = Primary)
            }
            TextButton(onClick = onDelete) {
                Text("🗑️删除", fontSize = 12.sp, color = Error)
            }
        }
    }
}
