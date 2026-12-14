package com.wlsjr.picsivo.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "compression_records")
data class CompressionRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val inputPath: String,
    val outputPath: String,
    val inputFileName: String = "",
    val originalSize: Long,
    val compressedSize: Long,
    val format: String,
    val qualityScore: Int,
    val processingTime: Long = 0L,
    val taskType: String = "COMPRESS",
    val timestamp: Long = System.currentTimeMillis()
) {
    val compressionRatio: Float
        get() = if (originalSize > 0) (compressedSize - originalSize).toFloat() / originalSize else 0f

    val savedBytes: Long
        get() = (originalSize - compressedSize).coerceAtLeast(0)

    val isSmaller: Boolean
        get() = compressedSize < originalSize
}
