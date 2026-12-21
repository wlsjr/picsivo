package com.wlsjr.picsivo.app.ui.detail

import com.wlsjr.picsivo.app.compress.DetailDebug
import com.wlsjr.picsivo.app.compress.CompressionResult
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import com.wlsjr.picsivo.app.ui.detail.components.DetailDataCard
import com.wlsjr.picsivo.app.ui.detail.components.SliderComparison
import com.wlsjr.picsivo.app.ui.theme.*
import com.wlsjr.picsivo.app.viewmodel.DetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer

@Composable
fun ImageDetailScreen(
    recordId: String = "0",
    onBackClick: () -> Unit = {},
    viewModel: DetailViewModel = hiltViewModel()
) {
    val selectedResult by viewModel.selectedResult.collectAsState()
    val recordInfo by viewModel.recordInfo.collectAsState()
    val originalMissing by viewModel.originalMissing.collectAsState()
    val originalMissingReason by viewModel.originalMissingReason.collectAsState()
    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var compressedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(recordId) {
        DetailDebug.log("route=$recordId") { "parsing" }
        when {
            recordId.startsWith("h") -> {
                // 历史记录 ID
                val id = recordId.substring(1).toLongOrNull()
                if (id != null) {
                    viewModel.loadFromRecordId(id)
                }
            }
            recordId.startsWith("r") -> {
                // 结果页索引
                val index = recordId.substring(1).toIntOrNull() ?: 0
                viewModel.loadFromResultIndex(index)
            }
            else -> {
                // 兼容旧格式（纯数字）
                val id = recordId.toLongOrNull()
                if (id != null && id > 0) {
                    viewModel.loadFromRecordId(id)
                } else {
                    val index = recordId.toIntOrNull() ?: 0
                    viewModel.loadFromResultIndex(index)
                }
            }
        }
    }

    LaunchedEffect(selectedResult) {
        originalBitmap = null
        compressedBitmap = null

        val result = selectedResult ?: run {
            DetailDebug.log("route=${recordId.toLongOrNull()}") { "effect selected=null, decode skipped, placeholder=true" }
            return@LaunchedEffect
        }
        DetailDebug.result("effect", result)

        withContext(Dispatchers.IO) {
            // 加载原图
            result.inputUri?.let { uri ->
                runCatching {
                    originalBitmap = decodeBitmapFromUri(context, uri, result, "input")
                }.onFailure { e ->
                    DetailDebug.failure(result, "input URI", e)
                }
            }
            // 加载压缩图 - 优先 URI，失败则用 outputBytes
            result.outputUri?.let { uri ->
                runCatching {
                    compressedBitmap = decodeBitmapFromUri(context, uri, result, "output")
                }.onFailure { e ->
                    DetailDebug.failure(result, "output URI", e)
                    // 备用方案：使用 outputBytes 直接解码
                    if (result.outputBytes.isNotEmpty()) {
                        runCatching { compressedBitmap = decodeBitmapFromBytes(result) }.onFailure { e -> DetailDebug.failure(result, "output bytes", e) }
                    }
                }
            }
            // 如果压缩图 URI 为空但有 outputBytes，直接用 bytes
            if (compressedBitmap == null && result.outputBytes.isNotEmpty()) {
                runCatching { compressedBitmap = decodeBitmapFromBytes(result) }.onFailure { e -> DetailDebug.failure(result, "output bytes", e) }
            }
        }
        DetailDebug.trace(result) {
            "final input=${DetailDebug.size(originalBitmap)} output=${DetailDebug.size(compressedBitmap)} placeholder=${originalBitmap == null && compressedBitmap == null}"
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, "返回", tint = TextPrimary)
            }
            Text(
                "图片对比",
                fontSize = 16.sp,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            // 另存为按钮
            IconButton(
                onClick = {
                    val result = selectedResult ?: return@IconButton
                    if (result.outputUri != null) {
                        saveToPictures(
                            context,
                            result.outputUri,
                            result.inputFileName ?: "image",
                            result.outputFormat
                        )
                    } else if (result.outputBytes.isNotEmpty()) {
                        saveBytesToPictures(
                            context,
                            result.outputBytes,
                            result.inputFileName ?: "image",
                            result.outputFormat
                        )
                    } else {
                        Toast.makeText(context, "无可用数据", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Icon(Icons.Default.Save, "另存为", tint = Primary)
            }
            // 分享按钮
            IconButton(
                onClick = {
                    selectedResult?.outputUri?.let { uri ->
                        shareFile(context, uri)
                    }
                }
            ) {
                Icon(Icons.Default.Share, "分享", tint = Primary)
            }
        }

        // 主内容
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppDimens.screenPaddingH),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 对比区域
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AppDimens.radiusLg),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Box {
                        SliderComparison(
                            originalBitmap = originalBitmap,
                            compressedBitmap = compressedBitmap
                        )
                        // 原图缺失占位提示
                        if (originalMissing) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(Color.Black.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    originalMissingReason.ifEmpty { "原图已被删除或位置改变" },
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    modifier = Modifier.align(Alignment.Center)
                                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    // 缩放提示
                    Text(
                        "双指缩放 · 双击切换 1x/2x",
                        fontSize = 11.sp,
                        color = TextTertiary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            // 元数据卡片
            if (recordInfo != null) {
                DetailDataCard(
                    fileName = recordInfo!!.inputFileName,
                    originalSize = recordInfo!!.originalSize,
                    compressedSize = recordInfo!!.compressedSize,
                    format = recordInfo!!.format,
                    qualityScore = recordInfo!!.qualityScore,
                    processingTime = recordInfo!!.processingTime,
                    inputPath = recordInfo!!.inputPath,
                    outputPath = recordInfo!!.outputPath,
                    timestamp = recordInfo!!.timestamp
                )
            } else {
                DetailDataCard(
                    result = selectedResult,
                    inputPath = selectedResult?.inputUri?.path ?: "",
                    outputPath = selectedResult?.outputUri?.path ?: ""
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}

private fun saveToPictures(context: Context, uri: Uri, fileName: String, outputFormat: com.wlsjr.picsivo.app.compress.OutputFormat?) {
    try {
        val ext = when (outputFormat) {
            com.wlsjr.picsivo.app.compress.OutputFormat.AVIF -> "avif"
            com.wlsjr.picsivo.app.compress.OutputFormat.WEBP -> "webp"
            com.wlsjr.picsivo.app.compress.OutputFormat.JPEG -> "jpg"
            com.wlsjr.picsivo.app.compress.OutputFormat.PNG -> "png"
            else -> fileName.substringAfterLast(".", "png")
        }
        val baseName = fileName.substringBeforeLast(".")
        val mimeType = when (outputFormat) {
            com.wlsjr.picsivo.app.compress.OutputFormat.AVIF -> "image/avif"
            com.wlsjr.picsivo.app.compress.OutputFormat.WEBP -> "image/webp"
            com.wlsjr.picsivo.app.compress.OutputFormat.JPEG -> "image/jpeg"
            com.wlsjr.picsivo.app.compress.OutputFormat.PNG -> "image/png"
            else -> "image/*"
        }

        // 读取源文件内容到内存
        val sourceBytes = if (uri.scheme == "file") {
            File(uri.path ?: "").readBytes()
        } else {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: throw Exception("无法读取源文件")
        }

        if (sourceBytes.isEmpty()) {
            Toast.makeText(context, "源文件为空", Toast.LENGTH_SHORT).show()
            return
        }

        // 使用 MediaStore 保存到公共 Pictures/PicSivo 目录
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "${baseName}_saved.$ext")
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PicSivo")
        }

        val resolver = context.contentResolver
        val targetUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: throw Exception("无法创建目标文件")

        resolver.openOutputStream(targetUri)?.use { output ->
            output.write(sourceBytes)
            output.flush()
        }

        // 验证写入成功
        val resolver2 = context.contentResolver
        resolver2.openInputStream(targetUri)?.use { input ->
            val savedSize = input.available()
            if (savedSize == 0) {
                resolver2.delete(targetUri, null, null)
                Toast.makeText(context, "保存失败：文件为空", Toast.LENGTH_SHORT).show()
                return
            }
        }

        Toast.makeText(context, "已保存到相册 ($ext, ${sourceBytes.size} bytes)", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "保存失败：${e.message}", Toast.LENGTH_LONG).show()
    }
}

private fun saveBytesToPictures(context: Context, bytes: ByteArray, fileName: String, outputFormat: com.wlsjr.picsivo.app.compress.OutputFormat?) {
    try {
        if (bytes.isEmpty()) {
            Toast.makeText(context, "数据为空", Toast.LENGTH_SHORT).show()
            return
        }

        val ext = when (outputFormat) {
            com.wlsjr.picsivo.app.compress.OutputFormat.AVIF -> "avif"
            com.wlsjr.picsivo.app.compress.OutputFormat.WEBP -> "webp"
            com.wlsjr.picsivo.app.compress.OutputFormat.JPEG -> "jpg"
            com.wlsjr.picsivo.app.compress.OutputFormat.PNG -> "png"
            else -> fileName.substringAfterLast(".", "png")
        }
        val baseName = fileName.substringBeforeLast(".")
        val mimeType = when (outputFormat) {
            com.wlsjr.picsivo.app.compress.OutputFormat.AVIF -> "image/avif"
            com.wlsjr.picsivo.app.compress.OutputFormat.WEBP -> "image/webp"
            com.wlsjr.picsivo.app.compress.OutputFormat.JPEG -> "image/jpeg"
            com.wlsjr.picsivo.app.compress.OutputFormat.PNG -> "image/png"
            else -> "image/*"
        }

        // 使用 MediaStore 保存到公共 Pictures/PicSivo 目录
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "${baseName}_saved.$ext")
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PicSivo")
        }

        val resolver = context.contentResolver
        val targetUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: throw Exception("无法创建目标文件")

        resolver.openOutputStream(targetUri)?.use { output ->
            output.write(bytes)
            output.flush()
        }

        // 验证写入成功
        val resolver2 = context.contentResolver
        resolver2.openInputStream(targetUri)?.use { input ->
            val savedSize = input.available()
            if (savedSize == 0) {
                resolver2.delete(targetUri, null, null)
                Toast.makeText(context, "保存失败：文件为空", Toast.LENGTH_SHORT).show()
                return
            }
        }

        Toast.makeText(context, "已保存到相册 ($ext, ${bytes.size} bytes)", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "保存失败：${e.message}", Toast.LENGTH_LONG).show()
    }
}

private fun shareFile(context: Context, uri: Uri) {
    try {
        val file = if (uri.scheme == "file") File(uri.path ?: "") else null
        val shareUri = if (file != null) {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } else {
            uri
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, shareUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "分享图片"))
    } catch (e: Exception) {
        Toast.makeText(context, "分享失败", Toast.LENGTH_SHORT).show()
    }
}

private fun decodeBitmapFromUri(context: Context, uri: Uri, result: CompressionResult, side: String): Bitmap? {
    DetailDebug.trace(result) { "$side URI open/source ${DetailDebug.safe(uri)}" }
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        // API 28+: 使用 ImageDecoder 支持 AVIF/WebP
        val source = if (uri.scheme == "file") {
            ImageDecoder.createSource(File(uri.path ?: ""))
        } else {
            ImageDecoder.createSource(context.contentResolver, uri)
        }
        DetailDebug.trace(result) { "$side ImageDecoder before (opens source)" }
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            DetailDebug.trace(result) { "$side header=${info.size}" }
            decoder.setTargetSampleSize(4)
        }.also { DetailDebug.trace(result) { "$side ImageDecoder after=${DetailDebug.size(it)}" } }
    } else {
        // API 24-27: 使用 BitmapFactory（仅支持 PNG/JPEG/BMP/GIF）
        val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
        val stream = if (uri.scheme == "file") {
            File(uri.path ?: "").inputStream()
        } else {
            context.contentResolver.openInputStream(uri)
        }
        DetailDebug.trace(result) { "$side streamNull=${stream == null}" }
        stream?.use { BitmapFactory.decodeStream(it, null, opts) }.also { DetailDebug.trace(result) { "$side decoded=${DetailDebug.size(it)}" } }
    }
}

/**
 * 从字节数组解码 Bitmap（备用方案，支持 AVIF/WebP）
 */
private fun decodeBitmapFromBytes(result: CompressionResult): Bitmap? {
    val side = "output bytes"
    val bytes = result.outputBytes
    DetailDebug.result("decodeBitmapFromBytes", result)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        // API 28+: 使用 ImageDecoder 支持 AVIF/WebP
        val source = ImageDecoder.createSource(ByteBuffer.wrap(bytes))
        DetailDebug.trace(result) { "$side ImageDecoder before (opens source)" }
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            DetailDebug.trace(result) { "$side header=${info.size}" }
            decoder.setTargetSampleSize(4)
        }.also { DetailDebug.trace(result) { "$side ImageDecoder after=${DetailDebug.size(it)}" } }
    } else {
        // API 24-27: 使用 BitmapFactory（仅支持 PNG/JPEG/BMP/GIF）
        val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts).also { DetailDebug.trace(result) { "$side decoded=${DetailDebug.size(it)}" } }
    }
}
