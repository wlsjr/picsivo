package com.wlsjr.picsivo.app.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wlsjr.picsivo.app.compress.CompressionResult
import com.wlsjr.picsivo.app.data.local.CompressionRecord
import com.wlsjr.picsivo.app.data.local.CompressionRecordDao
import com.wlsjr.picsivo.app.data.local.PicsivoDatabase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class HistoryDateGroup(
    val label: String,
    val records: List<CompressionRecord>
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val application: Application,
    private val dao: CompressionRecordDao
) : ViewModel() {

    private val _isMultiSelect = MutableStateFlow(false)
    val isMultiSelect: StateFlow<Boolean> = _isMultiSelect.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedIds: StateFlow<Set<Long>> = _selectedIds.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    val dateGroups: StateFlow<List<HistoryDateGroup>> = dao.getAllRecords()
        .map { records -> records.filter { it.taskType == "COMPRESS" } }
        .map { records -> groupByDate(records) }
        .distinctUntilChanged()
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _recordCount = MutableStateFlow(0)
    val recordCount: StateFlow<Int> = _recordCount.asStateFlow()

    fun enterMultiSelect() {
        _isMultiSelect.value = true
    }

    fun exitMultiSelect() {
        _isMultiSelect.value = false
        _selectedIds.value = emptySet()
    }

    fun toggleSelection(id: Long) {
        val current = _selectedIds.value.toMutableSet()
        if (id in current) current.remove(id) else current.add(id)
        _selectedIds.value = current
    }

    fun selectAll() {
        viewModelScope.launch {
            val all = dao.getAllRecordsOnce()
            _selectedIds.value = all.map { it.id }.toSet()
        }
    }

    fun deleteSelected() {
        val ids = _selectedIds.value
        if (ids.isEmpty()) return
        viewModelScope.launch {
            // 先删除文件，再删数据库记录
            val records = ids.mapNotNull { dao.getRecordById(it) }
            deleteOutputFiles(records)
            dao.deleteByIds(ids.toList())
            updateRecordCount()
            exitMultiSelect()
        }
    }

    fun deleteRecord(id: Long) {
        viewModelScope.launch {
            val record = dao.getRecordById(id)
            if (record != null) {
                deleteOutputFile(record)
            }
            dao.deleteByIds(listOf(id))
            updateRecordCount()
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            val records = dao.getAllRecordsOnce()
            deleteOutputFiles(records)
            dao.deleteAll()
            updateRecordCount()
        }
    }

    private fun deleteOutputFile(record: CompressionRecord) {
        try {
            val file = java.io.File(record.outputPath)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
        }
    }

    private fun deleteOutputFiles(records: List<CompressionRecord>) {
        for (record in records) {
            deleteOutputFile(record)
        }
    }

    fun saveSelectedToFolder(folderUri: Uri, onDone: (Int) -> Unit) {
        val ids = _selectedIds.value
        if (ids.isEmpty()) return
        _isSaving.value = true
        viewModelScope.launch {
            val records = ids.mapNotNull { dao.getRecordById(it) }
            var savedCount = 0
            val resolver = application.contentResolver
            for (record in records) {
                try {
                    val inputFile = java.io.File(record.outputPath)
                    if (!inputFile.exists()) continue
                    val fileName = inputFile.name
                    val targetUri = Uri.withAppendedPath(folderUri, fileName)
                    resolver.openOutputStream(targetUri)?.use { out ->
                        inputFile.inputStream().use { input ->
                            input.copyTo(out)
                        }
                    }
                    savedCount++
                } catch (_: Exception) {
                }
            }
            _isSaving.value = false
            exitMultiSelect()
            onDone(savedCount)
        }
    }

    suspend fun getRecordById(id: Long): CompressionRecord? = dao.getRecordById(id)

    /**
     * 获取文件 Uri 用于分享（通过 outputPath）
     */
    fun getFileUri(outputPath: String): Uri? {
        val file = java.io.File(outputPath)
        return if (file.exists()) Uri.fromFile(file) else null
    }

    /**
     * 获取选中记录的文件 Uri 列表（用于批量分享）
     */
    fun getSelectedFileUris(records: List<CompressionRecord>): List<Uri> {
        val ids = _selectedIds.value
        return records.filter { it.id in ids }
            .mapNotNull { getFileUri(it.outputPath) }
    }

    /**
     * 从 CompressionResult 写入历史记录
     */
    suspend fun saveResult(result: CompressionResult, outputPath: String, processingTime: Long = 0L) {
        val record = CompressionRecord(
            inputPath = result.inputUri?.toString() ?: "",
            outputPath = outputPath,
            inputFileName = result.inputFileName,
            originalSize = result.inputSize.toLong(),
            compressedSize = result.outputSize.toLong(),
            format = result.outputFormat.name,
            qualityScore = 0, // TODO: 接入实际 SSIMULACRA2 评分
            processingTime = processingTime
        )
        dao.insert(record)
        updateRecordCount()
    }

    private fun updateRecordCount() {
        viewModelScope.launch(Dispatchers.IO) {
            _recordCount.value = dao.getRecordCountOnce()
        }
    }

    private fun groupByDate(records: List<CompressionRecord>): List<HistoryDateGroup> {
        if (records.isEmpty()) return emptyList()

        val now = System.currentTimeMillis()
        val todayStart = getStartOfDay(now)
        val yesterdayStart = todayStart - 86_400_000L

        val today = mutableListOf<CompressionRecord>()
        val yesterday = mutableListOf<CompressionRecord>()
        val earlier = mutableListOf<CompressionRecord>()

        for (record in records) {
            when {
                record.timestamp >= todayStart -> today.add(record)
                record.timestamp >= yesterdayStart -> yesterday.add(record)
                else -> earlier.add(record)
            }
        }

        return buildList {
            if (today.isNotEmpty()) add(HistoryDateGroup("今天", today))
            if (yesterday.isNotEmpty()) add(HistoryDateGroup("昨天", yesterday))
            if (earlier.isNotEmpty()) add(HistoryDateGroup("更早", earlier))
        }
    }

    private fun getStartOfDay(timestamp: Long): Long {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
