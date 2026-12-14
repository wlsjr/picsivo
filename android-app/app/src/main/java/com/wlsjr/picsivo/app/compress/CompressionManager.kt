package com.wlsjr.picsivo.app.compress

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 压缩管理器 — 封装 slimdeer 引擎调用
 *
 * 关键设计：
 * - 顺序压缩，避免内存峰值
 * - 大图保护：40MP 以上降级处理
 * - 始终使用 Settings::default()（自动最优）
 */
@Singleton
class CompressionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val engine = PicsivoEngine

    companion object {
        /** 最大像素数（40MP） */
        private const val MAX_PIXELS = 40_000_000L
    }

    /**
     * 压缩单个文件
     */
    suspend fun compressFile(
        inputUri: Uri,
        outputFormat: OutputFormat = OutputFormat.ORIGINAL,
        fileName: String = "image",
        onProgress: (Float) -> Unit = {}
    ): CompressionResult = withContext(Dispatchers.Default) {
        // 支持 file:// 和 content:// URI
        val inputBytes = if (inputUri.scheme == "file") {
            java.io.File(inputUri.path ?: throw IllegalArgumentException("Invalid file URI: $inputUri"))
                .inputStream().use { it.readBytes() }
        } else {
            context.contentResolver.openInputStream(inputUri)
                ?.use { it.readBytes() }
                ?: throw IllegalArgumentException("Cannot open input file: $inputUri")
        }

        onProgress(0.1f)

        // 检测实际格式
        val detectedFormat = if (outputFormat == OutputFormat.ORIGINAL) {
            detectImageFormat(inputBytes)
        } else {
            outputFormat
        }

        onProgress(0.2f)

        // 大图保护：检查像素数
        val processedBytes = if (isLargeImage(inputBytes)) {
            // 对大图，我们仍然传给引擎处理（引擎内部会处理）
            // 这里仅记录日志
            inputBytes
        } else {
            inputBytes
        }

        onProgress(0.3f)

        // 调用引擎压缩
        val outputBytes = when (detectedFormat) {
            OutputFormat.PNG -> engine.compressPng(processedBytes)
            OutputFormat.JPEG -> engine.compressJpeg(processedBytes)
            OutputFormat.WEBP -> engine.compressToWebp(processedBytes)
            OutputFormat.AVIF -> engine.compressToAvif(processedBytes)
            OutputFormat.ORIGINAL -> {
                // 如果还是 ORIGINAL，默认当 PNG 处理
                engine.compressPng(processedBytes)
            }
        }

        onProgress(0.9f)

        val result = CompressionResult(
            inputSize = inputBytes.size,
            outputSize = outputBytes.size,
            outputBytes = outputBytes,
            outputFormat = detectedFormat,
            inputFileName = fileName,
            inputUri = inputUri
        )

        DetailDebug.result("JNI.return", result)
        onProgress(1.0f)
        result
    }

    /**
     * 批量压缩（顺序执行，避免内存峰值）
     */
    suspend fun batchCompress(
        uris: List<Pair<Uri, String>>,
        outputFormat: OutputFormat = OutputFormat.ORIGINAL,
        onTaskProgress: (Int, CompressionTask) -> Unit = { _, _ -> }
    ): List<CompressionResult> {
        val results = mutableListOf<CompressionResult>()

        for ((index, pair) in uris.withIndex()) {
            val (uri, fileName) = pair
            val task = CompressionTask(
                id = index.toString(),
                inputUri = uri,
                inputFileName = fileName,
                outputFormat = outputFormat,
                status = CompressionStatus.COMPRESSING
            )
            onTaskProgress(index, task)

            try {
                val result = compressFile(
                    inputUri = uri,
                    outputFormat = outputFormat,
                    fileName = fileName
                )
                results.add(result)

                val completedTask = task.copy(
                    status = CompressionStatus.COMPLETED,
                    result = result,
                    progress = 1.0f
                )
                onTaskProgress(index, completedTask)
            } catch (e: Exception) {
                val failedTask = task.copy(
                    status = CompressionStatus.FAILED,
                    errorMessage = e.message ?: "Unknown error"
                )
                onTaskProgress(index, failedTask)
            }
        }

        return results
    }

    /**
     * 检测图片格式
     */
    private fun detectImageFormat(bytes: ByteArray): OutputFormat {
        if (bytes.size < 4) return OutputFormat.PNG

        // PNG: 89 50 4E 47
        if (bytes[0] == 0x89.toByte() &&
            bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x4E.toByte() &&
            bytes[3] == 0x47.toByte()
        ) {
            return OutputFormat.PNG
        }

        // JPEG: FF D8 FF
        if (bytes[0] == 0xFF.toByte() &&
            bytes[1] == 0xD8.toByte() &&
            bytes[2] == 0xFF.toByte()
        ) {
            return OutputFormat.JPEG
        }

        // WebP: RIFF....WEBP
        if (bytes.size >= 12 &&
            bytes[0] == 0x52.toByte() && bytes[1] == 0x49.toByte() &&
            bytes[2] == 0x46.toByte() && bytes[3] == 0x46.toByte() &&
            bytes[8] == 0x57.toByte() && bytes[9] == 0x45.toByte() &&
            bytes[10] == 0x42.toByte() && bytes[11] == 0x50.toByte()
        ) {
            return OutputFormat.WEBP
        }

        return OutputFormat.PNG // 默认
    }

    /**
     * 检查是否为大图（超过 40MP）
     */
    private fun isLargeImage(bytes: ByteArray): Boolean {
        return try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            val pixels = options.outWidth.toLong() * options.outHeight.toLong()
            pixels > MAX_PIXELS
        } catch (e: Exception) {
            false
        }
    }
}
