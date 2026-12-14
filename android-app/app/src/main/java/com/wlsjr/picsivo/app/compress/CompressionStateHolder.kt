package com.wlsjr.picsivo.app.compress

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 压缩状态持有者 — 在 HomeViewModel 和 ProgressViewModel 之间共享压缩状态
 */
@Singleton
class CompressionStateHolder @Inject constructor() {

    private val _tasks = MutableStateFlow<List<CompressionTask>>(emptyList())
    val tasks: StateFlow<List<CompressionTask>> = _tasks.asStateFlow()

    private val _results = MutableStateFlow<List<CompressionResult>>(emptyList())
    val results: StateFlow<List<CompressionResult>> = _results.asStateFlow()

    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()

    fun setTasks(taskList: List<CompressionTask>) {
        _tasks.value = taskList
        _isCompleted.value = false
    }

    fun updateTask(index: Int, task: CompressionTask) {
        _tasks.value = _tasks.value.toMutableList().apply {
            while (size <= index) add(CompressionTask(id = size.toString(), inputUri = android.net.Uri.EMPTY, inputFileName = ""))
            set(index, task)
        }
    }

    fun setResults(resultList: List<CompressionResult>) {
        _results.value = resultList
        _isCompleted.value = true
    }

    private val _selectedResultIndex = MutableStateFlow(-1)
    val selectedResultIndex: StateFlow<Int> = _selectedResultIndex.asStateFlow()

    fun setSelectedResult(index: Int) {
        _selectedResultIndex.value = index
    }

    val selectedResult: CompressionResult?
        get() = if (_selectedResultIndex.value >= 0 && _selectedResultIndex.value < _results.value.size) {
            _results.value[_selectedResultIndex.value]
        } else null

    fun reset() {
        _tasks.value = emptyList()
        _results.value = emptyList()
        _isCompleted.value = false
        _selectedResultIndex.value = -1
    }
}
