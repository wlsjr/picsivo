package com.wlsjr.picsivo.app.compress

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 文件存储 — 保存压缩结果
 */
@Singleton
class FileStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /**
     * 保存压缩后的文件到 app-specific 目录
     * 返回保存后的文件 Uri
     */
    suspend fun saveCompressedFile(
        result: CompressionResult,
        originalFileName: String
    ): Uri = withContext(Dispatchers.IO) {
        DetailDebug.result("save.before", result)
        val extension = when (result.outputFormat) {
            OutputFormat.PNG -> "png"
            OutputFormat.JPEG -> "jpg"
            OutputFormat.WEBP -> "webp"
            OutputFormat.AVIF -> "avif"
            OutputFormat.ORIGINAL -> "png"
        }

        val baseName = originalFileName.substringBeforeLast(".")
        val outputFileName = "${baseName}_compressed.$extension"

        // 保存到 app-specific 外部存储目录
        val outputDir = getOutputDirectory()
        val outputFile = File(outputDir, outputFileName)

        // 确保目录存在
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }

        FileOutputStream(outputFile).use { fos ->
            fos.write(result.outputBytes)
            fos.flush()
        }

        Uri.fromFile(outputFile).also { uri ->
            DetailDebug.trace(result) { "save.after disk=${outputFile.length()} uri=${DetailDebug.safe(uri)}" }
        }
    }

    /**
     * 保存到系统相册（MediaStore），Android 10+ 使用
     */
    suspend fun saveToGallery(
        result: CompressionResult,
        originalFileName: String
    ): Uri? = withContext(Dispatchers.IO) {
        val extension = when (result.outputFormat) {
            OutputFormat.PNG -> "png"
            OutputFormat.JPEG -> "jpg"
            OutputFormat.WEBP -> "webp"
            OutputFormat.AVIF -> "avif"
            OutputFormat.ORIGINAL -> "png"
        }

        val mimeType = when (result.outputFormat) {
            OutputFormat.PNG -> "image/png"
            OutputFormat.JPEG -> "image/jpeg"
            OutputFormat.WEBP -> "image/webp"
            OutputFormat.AVIF -> "image/avif"
            OutputFormat.ORIGINAL -> "image/png"
        }

        val baseName = originalFileName.substringBeforeLast(".")
        val outputFileName = "${baseName}_compressed.$extension"

        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, outputFileName)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PicSivo")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return@withContext null

        resolver.openOutputStream(uri)?.use { outputStream ->
            outputStream.write(result.outputBytes)
            outputStream.flush()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.clear()
            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
        }

        uri
    }

    /**
     * 获取 app 专属输出目录
     */
    private fun getOutputDirectory(): File {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "PicSivo")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * 清理旧的压缩文件（保留最近 100 个）
     */
    suspend fun cleanupOldFiles(keepCount: Int = 100) = withContext(Dispatchers.IO) {
        val dir = getOutputDirectory()
        val files = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: return@withContext
        if (files.size > keepCount) {
            files.drop(keepCount).forEach { it.delete() }
        }
    }
}
