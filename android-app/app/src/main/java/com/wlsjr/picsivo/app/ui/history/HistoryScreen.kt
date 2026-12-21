package com.wlsjr.picsivo.app.ui.history

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.BackHandler
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.wlsjr.picsivo.app.ui.history.components.HistoryRecordItem
import com.wlsjr.picsivo.app.ui.theme.*
import com.wlsjr.picsivo.app.viewmodel.HistoryDateGroup
import com.wlsjr.picsivo.app.viewmodel.HistoryViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onRecordClick: (Long) -> Unit = {},
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val dateGroups by viewModel.dateGroups.collectAsState()
    val isMultiSelect by viewModel.isMultiSelect.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    var batchAction by rememberSaveable { mutableStateOf<String?>(null) }
    var showShareConfirm by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = isMultiSelect) { viewModel.exitMultiSelect() }
    val isSaving by viewModel.isSaving.collectAsState()
    val context = LocalContext.current

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showSingleDeleteConfirm by remember { mutableStateOf<Long?>(null) }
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

    // 分享单条记录
    fun shareRecord(record: com.wlsjr.picsivo.app.data.local.CompressionRecord) {
        val file = File(record.outputPath)
        if (!file.exists()) {
            toastMessage = "文件不存在"
            return
        }
        val fileUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "分享图片"))
    }

    // 批量分享
    fun shareSelected() {
        val allRecords = dateGroups.flatMap { it.records }
        val ids = selectedIds
        val files = allRecords.filter { it.id in ids }
            .map { File(it.outputPath) }
            .filter { it.exists() }

        if (files.isEmpty()) {
            toastMessage = "没有可分享的文件"
            return
        }

        val fileUris = files.map {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", it)
        }

        val shareIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(fileUris))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "分享 ${fileUris.size} 张图片"))
        viewModel.exitMultiSelect()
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
                action = batchAction,
                onCancel = { viewModel.exitMultiSelect() },
                onDelete = { showDeleteConfirm = true },
                onSave = { folderPicker.launch(null) },
                onShare = { showShareConfirm = true }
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
                if (dateGroups.isNotEmpty()) {
                    Row {
                    IconButton(onClick = { batchAction = "share"; viewModel.enterMultiSelect() }) {
                        Icon(Icons.Default.Share, "批量分享")
                    }
                    IconButton(onClick = { batchAction = "delete"; viewModel.enterMultiSelect() }) {
                        Icon(Icons.Default.Delete, "批量删除")
                    }
                    IconButton(onClick = { showClearConfirm = true }) {
                        Text("清空", color = TextSecondary)
                    }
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
                                    batchAction = null
                                    viewModel.enterMultiSelect()
                                    viewModel.toggleSelection(record.id)
                                }
                            },
                            onDelete = { showSingleDeleteConfirm = record.id },
                            onShare = { shareRecord(record) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.navigationBarsPadding())
    }

    if (showShareConfirm) {
        AlertDialog(
            onDismissRequest = { showShareConfirm = false },
            title = { Text("确认分享") },
            text = { Text("分享选中的 ${selectedIds.size} 张图片？") },
            confirmButton = { TextButton(onClick = { showShareConfirm = false; shareSelected() }) { Text("分享") } },
            dismissButton = { TextButton(onClick = { showShareConfirm = false }) { Text("取消") } }
        )
    }
    // 批量删除确认对话框
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("确认删除") },
            text = { Text("删除选中的 ${selectedIds.size} 条记录及其生成文件？") },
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

    // 单条删除确认对话框
    showSingleDeleteConfirm?.let { recordId ->
        AlertDialog(
            onDismissRequest = { showSingleDeleteConfirm = null },
            title = { Text("确认删除") },
            text = { Text("确定要删除这条记录吗？删除后文件也会被移除。") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteRecord(recordId)
                    showSingleDeleteConfirm = null
                }) {
                    Text("删除", color = Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSingleDeleteConfirm = null }) {
                    Text("取消")
                }
            }
        )
    }

    // Toast 提示
    toastMessage?.let { msg ->
        LaunchedEffect(msg) {
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
private fun MultiSelectTopBar(
    selectedCount: Int,
    action: String?,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit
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
            if (action == null) TextButton(enabled = selectedCount > 0, onClick = onSave) {
                Text("💾另存为", fontSize = 12.sp, color = Primary)
            }
            if (action != "delete") TextButton(enabled = selectedCount > 0, onClick = onShare) {
                Text("📤分享", fontSize = 12.sp, color = Primary)
            }
            if (action != "share") TextButton(enabled = selectedCount > 0, onClick = onDelete) {
                Text("🗑️删除", fontSize = 12.sp, color = Error)
            }
        }
    }
}
