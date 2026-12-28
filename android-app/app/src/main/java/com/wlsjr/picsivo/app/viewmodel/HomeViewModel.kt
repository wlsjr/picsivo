package com.wlsjr.picsivo.app.viewmodel

import com.wlsjr.picsivo.app.compress.DetailDebug
import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wlsjr.picsivo.app.compress.CompressionManager
import com.wlsjr.picsivo.app.compress.CompressionState
import com.wlsjr.picsivo.app.compress.CompressionResult
import com.wlsjr.picsivo.app.compress.CompressionTask
import com.wlsjr.picsivo.app.compress.CompressionStateHolder
import com.wlsjr.picsivo.app.compress.FileStorage
import com.wlsjr.picsivo.app.compress.OutputFormat
import com.wlsjr.picsivo.app.data.local.CompressionRecord
import com.wlsjr.picsivo.app.data.local.CompressionRecordDao
import com.wlsjr.picsivo.app.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val application: Application,
    private val compressionManager: CompressionManager,
    private val fileStorage: FileStorage,
    private val stateHolder: CompressionStateHolder,
    private val recordDao: CompressionRecordDao,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _selectedImages = MutableStateFlow<List<Uri>>(emptyList())
    val selectedImages: StateFlow<List<Uri>> = _selectedImages.asStateFlow()

    private val _compressionState = MutableStateFlow<CompressionState>(CompressionState.Idle)
    val compressionState: StateFlow<CompressionState> = _compressionState.asStateFlow()

    private val _tasks = MutableStateFlow<List<CompressionTask>>(emptyList())
    val tasks: StateFlow<List<CompressionTask>> = _tasks.asStateFlow()

    private val _results = MutableStateFlow<List<CompressionResult>>(emptyList())
    val results: StateFlow<List<CompressionResult>> = _results.asStateFlow()

    fun onImagesSelected(uris: List<Uri>) {
        _selectedImages.value = uris
        _compressionState.value = CompressionState.Idle
        _results.value = emptyList()
        _tasks.value = emptyList()
        stateHolder.reset()
    }

    fun clearImages() {
        _selectedImages.value = emptyList()
        _compressionState.value = CompressionState.Idle
        _results.value = emptyList()
        _tasks.value = emptyList()
        stateHolder.reset()
    }

    fun canStartCompression(): Boolean = _selectedImages.value.isNotEmpty()

    fun startCompression() {
        val uris = _selectedImages.value
        if (uris.isEmpty()) return

        // 清除旧结果，防止格式错乱
        stateHolder.reset()

        // 持久化 URI 权限
        persistUriPermissions(uris)

        // 缓存原图到 app 内部目录（避免 content:// URI 权限过期）
        val cacheDir = File(application.cacheDir, "originals")
        cacheDir.mkdirs()

        viewModelScope.launch {
            _compressionState.value = CompressionState.Compressing(0, uris.size)
            val startTime = System.currentTimeMillis()

            val uriPairs = uris.mapIndexed { index, uri ->
                val fileName = getFileName(uri, index)
                // 缓存原图到内部目录（文件名加索引前缀防冲突）
                val cacheFile = File(cacheDir, "${index}_$fileName")
                if (!cacheFile.exists()) {
                    runCatching {
                        application.contentResolver.openInputStream(uri)?.use { input ->
                            cacheFile.outputStream().use { output -> input.copyTo(output) }
                        }
                    }
                }
                val cachedPath = cacheFile.absolutePath
                Triple(uri, fileName, cachedPath)
            }

            // 初始化任务列表到共享状态
            val initialTasks = uriPairs.mapIndexed { index, triple ->
                CompressionTask(
                    id = index.toString(),
                    inputUri = triple.first,
                    inputFileName = triple.second,
                    outputFormat = OutputFormat.ORIGINAL
                )
            }
            stateHolder.setTasks(initialTasks)
            _tasks.value = initialTasks

            val compressPairs = uriPairs.map { it.first to it.second }
            val results = compressionManager.batchCompress(
                uris = compressPairs,
                outputFormat = OutputFormat.ORIGINAL,
                onTaskProgress = { index, task ->
                    stateHolder.updateTask(index, task)
                    _tasks.value = stateHolder.tasks.value
                    _compressionState.value = CompressionState.Compressing(index + 1, uris.size)
                }
            )

            // 保存所有结果并设置 outputUri 和 inputPath
            val savedResults = results.mapIndexed { index, result ->
                DetailDebug.result("batch.return[$index]", result)
                try {
                    val outputUri = fileStorage.saveCompressedFile(result, result.inputFileName)
                    val inputPath = uriPairs.getOrNull(index)?.third ?: ""
                    result.copy(outputUri = outputUri, inputPath = inputPath).also { DetailDebug.result("copy", it) }
                } catch (e: Exception) {
                    val inputPath = uriPairs.getOrNull(index)?.third ?: ""
                    DetailDebug.failure(result, "save", e)
                    result.copy(inputPath = inputPath).also { DetailDebug.result("copy.failedSave", it) }
                }
            }

            // 写入历史记录
            val keepHistory = settingsRepository.keepHistory.first()
            if (keepHistory) {
                val elapsed = System.currentTimeMillis() - startTime
                for ((i, result) in savedResults.withIndex()) {
                    val outputPath = result.outputUri?.path ?: ""
                    val absolutePath = uriPairs.getOrNull(i)?.third ?: ""
                    val record = CompressionRecord(
                        inputPath = absolutePath,
                        outputPath = outputPath,
                        inputFileName = result.inputFileName,
                        originalSize = result.inputSize.toLong(),
                        compressedSize = result.outputSize.toLong(),
                        format = result.outputFormat.name,
                        qualityScore = 0, // TODO: 接入实际 SSIMULACRA2 评分
                        processingTime = elapsed / savedResults.size,
                        taskType = "COMPRESS"
                    )
                    recordDao.insert(record)
                }
            }

            stateHolder.setResults(savedResults)
            stateHolder.results.value.forEachIndexed { i, r -> DetailDebug.result("list[$i]", r) }
            _results.value = savedResults
            _compressionState.value = CompressionState.Completed(savedResults)
        }
    }

    private fun getFileName(uri: Uri, index: Int): String {
        return try {
            if (uri.scheme == "file") {
                java.io.File(uri.path ?: "").name
            } else {
                val cursor = application.contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex >= 0) it.getString(nameIndex) else "image_$index"
                    } else {
                        "image_$index"
                    }
                } ?: "image_$index"
            }
        } catch (e: Exception) {
            "image_$index"
        }
    }

    private fun persistUriPermissions(uris: List<Uri>) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        for (uri in uris) {
            if (uri.scheme == "content") {
                try {
                    application.contentResolver.takePersistableUriPermission(uri, flags)
                } catch (e: Exception) {
                    // 权限已持久化或不可持久化，忽略
                }
            }
        }
    }
}
