package com.wlsjr.picsivo.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CompressionRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: CompressionRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<CompressionRecord>): List<Long>

    @Update
    suspend fun update(record: CompressionRecord)

    @Delete
    suspend fun delete(record: CompressionRecord)

    @Query("DELETE FROM compression_records WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM compression_records")
    suspend fun deleteAll()

    @Query("SELECT * FROM compression_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<CompressionRecord>>

    @Query("SELECT * FROM compression_records WHERE id = :id")
    suspend fun getRecordById(id: Long): CompressionRecord?

    @Query("SELECT * FROM compression_records ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentRecords(limit: Int): Flow<List<CompressionRecord>>

    @Query("SELECT SUM(originalSize - compressedSize) FROM compression_records WHERE timestamp >= :sinceTimestamp")
    fun getTotalSavedSince(sinceTimestamp: Long): Flow<Long?>

    @Query("SELECT COUNT(*) FROM compression_records")
    fun getRecordCount(): Flow<Int>

    @Query("SELECT * FROM compression_records WHERE timestamp BETWEEN :startOfDay AND :endOfDay ORDER BY timestamp DESC")
    fun getRecordsByDay(startOfDay: Long, endOfDay: Long): Flow<List<CompressionRecord>>

    @Query("SELECT * FROM compression_records ORDER BY timestamp DESC")
    suspend fun getAllRecordsOnce(): List<CompressionRecord>

    @Query("SELECT COUNT(*) FROM compression_records")
    suspend fun getRecordCountOnce(): Int
}
