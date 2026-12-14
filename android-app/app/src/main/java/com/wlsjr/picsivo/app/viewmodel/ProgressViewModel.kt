package com.wlsjr.picsivo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wlsjr.picsivo.app.compress.CompressionStateHolder
import com.wlsjr.picsivo.app.compress.CompressionStatus
import com.wlsjr.picsivo.app.compress.CompressionTask
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val stateHolder: CompressionStateHolder
) : ViewModel() {

    // 从共享状态读取（已经是 StateFlow）
    val tasks: StateFlow<List<CompressionTask>> = stateHolder.tasks
    val results = stateHolder.results
    val isCompleted = stateHolder.isCompleted

    private val _overallProgress = MutableStateFlow(0f)
    val overallProgress: StateFlow<Float> = _overallProgress

    private val _totalSavedBytes = MutableStateFlow(0L)
    val totalSavedBytes: StateFlow<Long> = _totalSavedBytes

    private val _avgCompressionRatio = MutableStateFlow(0f)
    val avgCompressionRatio: StateFlow<Float> = _avgCompressionRatio

    private val _estimatedTimeRemaining = MutableStateFlow("即将完成")
    val estimatedTimeRemaining: StateFlow<String> = _estimatedTimeRemaining

    private val _isCancelled = MutableStateFlow(false)
    val isCancelled: StateFlow<Boolean> = _isCancelled

    private var startTimeMs: Long = 0L
    private var estimatedTimeMs: Long = 0L
    private var timeUpdateJob: Job? = null

    fun init() {
        startTimeMs = System.currentTimeMillis()
        startTimeUpdateJob()
        observeTasks()
    }

    private fun observeTasks() {
        viewModelScope.launch {
            tasks.collect { taskList ->
                val completed = taskList.count { it.status == CompressionStatus.COMPLETED }
                val total = taskList.size
                if (total > 0) {
                    _overallProgress.value = completed.toFloat() / total
                }
                updateStats(taskList)
            }
        }
    }

    fun cancel() {
        _isCancelled.value = true
        timeUpdateJob?.cancel()
    }

    private fun updateStats(taskList: List<CompressionTask>) {
        val completedTasks = taskList.filter { it.status == CompressionStatus.COMPLETED && it.result != null }
        if (completedTasks.isEmpty()) return

        val totalSaved = completedTasks.sumOf { (it.result?.savedBytes ?: 0).toLong() }
        _totalSavedBytes.value = totalSaved

        val avgRatio = completedTasks.map { it.result?.compressionRatio ?: 0f }.average().toFloat()
        _avgCompressionRatio.value = avgRatio

        val elapsed = System.currentTimeMillis() - startTimeMs
        val completedCount = completedTasks.size
        val totalCount = taskList.size
        if (completedCount > 0 && completedCount < totalCount) {
            val avgTimePerTask = elapsed.toDouble() / completedCount
            val remainingTasks = totalCount - completedCount
            estimatedTimeMs = (avgTimePerTask * remainingTasks).toLong()
        } else {
            estimatedTimeMs = 0L
        }
    }

    private fun startTimeUpdateJob() {
        timeUpdateJob?.cancel()
        timeUpdateJob = viewModelScope.launch {
            while (true) {
                _estimatedTimeRemaining.value = formatTime(estimatedTimeMs)
                delay(1000)
            }
        }
    }

    private fun formatTime(ms: Long): String {
        if (ms <= 0) return "即将完成"
        val seconds = ms / 1000
        return when {
            seconds < 60 -> "${seconds}秒"
            seconds < 3600 -> "${seconds / 60}分${seconds % 60}秒"
            else -> "${seconds / 3600}时${(seconds % 3600) / 60}分"
        }
    }
}
