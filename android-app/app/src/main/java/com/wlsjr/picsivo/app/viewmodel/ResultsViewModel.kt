package com.wlsjr.picsivo.app.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wlsjr.picsivo.app.compress.CompressionStateHolder
import com.wlsjr.picsivo.app.compress.FileStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResultsViewModel @Inject constructor(
    private val application: Application,
    private val stateHolder: CompressionStateHolder,
    private val fileStorage: FileStorage
) : ViewModel() {
    val results = stateHolder.results

    fun selectResult(index: Int) {
        stateHolder.setSelectedResult(index)
    }

    fun saveAllResults(onDone: (Int) -> Unit) {
        viewModelScope.launch {
            val resultsList = stateHolder.results.value
            var savedCount = 0
            for (result in resultsList) {
                try {
                    fileStorage.saveToGallery(result, result.inputFileName)
                    savedCount++
                } catch (e: Exception) {
                    // 继续保存其他文件
                }
            }
            onDone(savedCount)
        }
    }
}
