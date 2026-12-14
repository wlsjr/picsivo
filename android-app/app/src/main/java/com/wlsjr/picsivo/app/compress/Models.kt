package com.wlsjr.picsivo.app.compress

import android.net.Uri

/**
 * 输出格式
 */
enum class OutputFormat {
    PNG, JPEG, WEBP, AVIF, ORIGINAL
}

/**
 * 单图压缩结果
 */
data class CompressionResult(
    val inputSize: Int,
    val outputSize: Int,
    val outputBytes: ByteArray,
    val outputFormat: OutputFormat,
    val inputFileName: String = "",
    val inputUri: android.net.Uri? = null,
    val outputUri: android.net.Uri? = null,
    val inputPath: String = "",
    val processingTime: Long = 0L
) {
    /** 压缩率（负数表示缩小） */
    val compressionRatio: Float
        get() = if (inputSize > 0) (outputSize - inputSize).toFloat() / inputSize else 0f

    /** 是否缩小了 */
    val isSmaller: Boolean
        get() = outputSize < inputSize

    /** 节省的字节数 */
    val savedBytes: Int
        get() = (inputSize - outputSize).coerceAtLeast(0)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CompressionResult) return false
        return inputSize == other.inputSize &&
                outputSize == other.outputSize &&
                outputBytes.contentEquals(other.outputBytes) &&
                outputFormat == other.outputFormat
    }

    override fun hashCode(): Int {
        var result = inputSize
        result = 31 * result + outputSize
        result = 31 * result + outputBytes.contentHashCode()
        result = 31 * result + outputFormat.hashCode()
        return result
    }
}

/**
 * 压缩任务状态
 */
data class CompressionTask(
    val id: String,
    val inputUri: Uri,
    val inputFileName: String,
    val outputFormat: OutputFormat = OutputFormat.ORIGINAL,
    val status: CompressionStatus = CompressionStatus.PENDING,
    val progress: Float = 0f,
    val result: CompressionResult? = null,
    val outputUri: Uri? = null,
    val errorMessage: String? = null
)

enum class CompressionStatus {
    PENDING, COMPRESSING, COMPLETED, FAILED
}

/**
 * 压缩状态（UI 层使用）
 */
sealed class CompressionState {
    object Idle : CompressionState()
    data class Compressing(val current: Int, val total: Int) : CompressionState()
    data class Completed(val results: List<CompressionResult>) : CompressionState()
    data class Error(val message: String) : CompressionState()
}
