package com.wlsjr.picsivo.app.viewmodel

import com.wlsjr.picsivo.app.compress.DetailDebug
import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wlsjr.picsivo.app.compress.CompressionResult
import com.wlsjr.picsivo.app.compress.CompressionStateHolder
import com.wlsjr.picsivo.app.compress.OutputFormat
import com.wlsjr.picsivo.app.data.local.CompressionRecordDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val application: Application,
    private val stateHolder: CompressionStateHolder,
    private val recordDao: CompressionRecordDao
) : ViewModel() {

    private val _selectedResult = MutableStateFlow<CompressionResult?>(null)
    val selectedResult: StateFlow<CompressionResult?> = _selectedResult

    private val _recordInfo = MutableStateFlow<RecordInfo?>(null)
    val recordInfo: StateFlow<RecordInfo?> = _recordInfo

    private val _originalMissing = MutableStateFlow(false)
    val originalMissing: StateFlow<Boolean> = _originalMissing.asStateFlow()

    private val _originalMissingReason = MutableStateFlow("")
    val originalMissingReason: StateFlow<String> = _originalMissingReason.asStateFlow()

    data class RecordInfo(
        val id: Long,
        val inputFileName: String,
        val originalSize: Long,
        val compressedSize: Long,
        val format: String,
        val qualityScore: Int,
        val processingTime: Long,
        val outputPath: String,
        val inputPath: String,
        val timestamp: Long = 0
    )

    fun loadFromResultIndex(index: Int) {
        val result = stateHolder.results.value.getOrNull(index)
        if (result == null) DetailDebug.log("route=$index") { "result missing" }
        if (result != null) {
            DetailDebug.result("navigate[$index]", result)
            _selectedResult.value = result
            _originalMissing.value = false
            stateHolder.setSelectedResult(index)
        }
    }

    fun loadFromRecordId(recordId: Long) {
        viewModelScope.launch {
            val record = recordDao.getRecordById(recordId)
            if (record == null) DetailDebug.log("route=$recordId") { "history record missing" }
            if (record != null) {
                _recordInfo.value = RecordInfo(
                    id = record.id,
                    inputFileName = record.inputFileName,
                    originalSize = record.originalSize,
                    compressedSize = record.compressedSize,
                    format = record.format,
                    qualityScore = record.qualityScore,
                    processingTime = record.processingTime,
                    outputPath = record.outputPath,
                    inputPath = record.inputPath,
                    timestamp = record.timestamp
                )

                val outputFile = File(record.outputPath)
                val outputExists = outputFile.exists()

                val id = DetailDebug.id(record.inputFileName, record.originalSize, record.compressedSize)
                DetailDebug.log(id) { "history[$recordId] input=${DetailDebug.safe(Uri.parse(record.inputPath))} outputExists=$outputExists" }

                // 加载压缩图
                var compressedBitmap: Bitmap? = null
                if (outputExists) {
                    compressedBitmap = loadBitmapFromFile(outputFile, id, "output")
                }

                // 加载原图（无论输出文件是否存在都尝试）
                var originalBitmap: Bitmap? = null
                if (record.inputPath.isNotEmpty()) {
                    originalBitmap = loadBitmapFromFile(File(record.inputPath), id, "input")
                    if (originalBitmap == null && record.inputPath.startsWith("content://")) {
                        originalBitmap = loadBitmapFromUri(Uri.parse(record.inputPath), id)
                    }
                }

                // 设置原图缺失状态
                if (record.inputPath.isEmpty()) {
                    _originalMissing.value = true
                    _originalMissingReason.value = "原图未记录"
                } else if (originalBitmap == null) {
                    _originalMissing.value = true
                    _originalMissingReason.value = "原图已被删除或位置改变"
                } else {
                    _originalMissing.value = false
                    _originalMissingReason.value = ""
                }

                // 构建 CompressionResult（即使输出文件不存在也构建，只是 outputBytes 为空）
                val outputBytes = if (outputExists) {
                    runCatching { outputFile.readBytes() }.getOrDefault(byteArrayOf())
                } else {
                    byteArrayOf()
                }

                _selectedResult.value = CompressionResult(
                    inputSize = record.originalSize.toInt(),
                    outputSize = record.compressedSize.toInt(),
                    outputBytes = outputBytes,
                    outputFormat = try { OutputFormat.valueOf(record.format) } catch (_: Exception) { OutputFormat.ORIGINAL },
                    inputFileName = record.inputFileName,
                    inputUri = if (originalBitmap != null) parseInputUri(record.inputPath) else null,
                    outputUri = if (outputExists) Uri.fromFile(outputFile) else null,
                    processingTime = record.processingTime
                ).also { DetailDebug.result("history.rebuilt", it) }
            }
        }
    }

    private fun loadBitmapFromFile(file: File, id: String, side: String): Bitmap? {
        DetailDebug.log(id) { "history $side open file decode" }
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // API 28+: 使用 ImageDecoder 支持 AVIF/WebP
                val source = ImageDecoder.createSource(file)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.setTargetSampleSize(4)
                }
            } else {
                // API 24-27: 使用 BitmapFactory（仅支持 PNG/JPEG/BMP/GIF）
                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                BitmapFactory.decodeFile(file.absolutePath, opts)
            }
        }.onFailure { DetailDebug.error(id, "history $side file", it) }
            .getOrNull().also { DetailDebug.log(id) { "history $side file=${DetailDebug.size(it)}" } }
    }

    private fun loadBitmapFromUri(uri: Uri, id: String): Bitmap? {
        return runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            DetailDebug.log(id) { "history input open stream" }
            val stream = if (uri.scheme == "file") {
                File(uri.path ?: return@runCatching null).inputStream()
            } else {
                application.contentResolver.openInputStream(uri) ?: return@runCatching null
            }
            DetailDebug.log(id) { "history input stream decode" }
            stream.use { BitmapFactory.decodeStream(it, null, opts) }
        }.onFailure { DetailDebug.error(id, "history input stream", it) }
            .getOrNull().also { DetailDebug.log(id) { "history input stream=${DetailDebug.size(it)}" } }
    }

    /**
     * 解析原图 URI：content:// 直接解析，file:// 或绝对路径用 Uri.fromFile
     */
    private fun parseInputUri(inputPath: String): Uri? {
        return when {
            inputPath.startsWith("content://") -> Uri.parse(inputPath)
            inputPath.startsWith("file://") -> Uri.parse(inputPath)
            inputPath.isNotEmpty() -> Uri.fromFile(File(inputPath))
            else -> null
        }
    }

    fun refresh() {
        _selectedResult.value = stateHolder.selectedResult
        _originalMissing.value = false
    }
}
