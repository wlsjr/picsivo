package com.wlsjr.picsivo.app.ui.settings

import android.content.Context
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wlsjr.picsivo.app.data.repository.SettingsRepository
import com.wlsjr.picsivo.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsRepository: SettingsRepository
) {
    val notificationsEnabled by settingsRepository.notificationsEnabled.collectAsState(initial = true)
    val fileNaming by settingsRepository.fileNaming.collectAsState(initial = "append_suffix")
    val context = LocalContext.current

    // 文件统计数据
    var outputDirPath by remember { mutableStateOf("") }
    var fileCount by remember { mutableIntStateOf(0) }
    var totalSize by remember { mutableLongStateOf(0L) }

    val scope = rememberCoroutineScope()

    // 加载文件统计
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val picsivoDir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "PicSivo")
            outputDirPath = picsivoDir.absolutePath
            if (picsivoDir.exists()) {
                val files = picsivoDir.listFiles()?.toList() ?: emptyList()
                fileCount = files.size
                totalSize = files.sumOf { it.length() }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .displayCutoutPadding()
    ) {
        // 顶部标题
        Text(
            "设置",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppDimens.screenPaddingH),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. 通知设置
            SettingsSection(title = "通知设置") {
                SettingsSwitchItem(
                    title = "压缩完成通知",
                    subtitle = "压缩完成后发送通知",
                    checked = notificationsEnabled,
                    onCheckedChange = { scope.launch { settingsRepository.setNotificationsEnabled(it) } }
                )
            }

            // 2. 文件管理（统计信息）
            SettingsSection(title = "文件管理") {
                SettingsInfoItem("输出目录", outputDirPath.ifEmpty { "加载中..." }, maxLines = 2)
                SettingsInfoItem("文件数量", "$fileCount 个")
                SettingsInfoItem("总大小", formatFileSize(totalSize))
            }

            // 3. 文件命名
            SettingsSection(title = "文件命名") {
                val namingOptions = listOf(
                    "append_suffix" to "追加 _compressed",
                    "timestamp" to "时间戳"
                )
                Column(modifier = Modifier.selectableGroup()) {
                    namingOptions.forEach { (value, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = fileNaming == value,
                                    role = Role.RadioButton,
                                    onClick = { scope.launch { settingsRepository.setFileNaming(value) } }
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = fileNaming == value,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = Primary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, fontSize = 13.sp, color = TextPrimary)
                        }
                    }
                }
            }

            // 4. 关于
            SettingsSection(title = "关于") {
                SettingsInfoItem("版本", "1.0.0")
                SettingsInfoItem("引擎", "来源于开源引擎 MIT/BSD/Apache")
                SettingsInfoItem("隐私", "所有图片在本地处理，不上传任何数据")
                SettingsInfoItem("联系我们", "850268145@qq.com")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSurface, RoundedCornerShape(AppDimens.radiusLg))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            title,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextTertiary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        content()
    }
}

@Composable
private fun SettingsSwitchItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
            Text(subtitle, fontSize = 11.sp, color = TextTertiary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Primary, checkedTrackColor = PrimaryLight)
        )
    }
}

@Composable
private fun SettingsInfoItem(label: String, value: String, maxLines: Int = 1) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(end = 8.dp))
        Text(
            value,
            fontSize = 13.sp,
            color = TextPrimary,
            fontWeight = FontWeight.Medium,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun formatFileSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
}
