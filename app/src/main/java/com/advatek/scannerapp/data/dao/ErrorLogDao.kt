package com.advatek.scannerapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.advatek.scannerapp.models.ErrorLog
import kotlinx.coroutines.flow.Flow

@Dao
interface ErrorLogDao {

    // Insert a single log entry
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(errorLog: ErrorLog)

    // Insert multiple log entries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(errorLogs: List<ErrorLog>)

    // Get all logs (newest first)
    @Query("SELECT * FROM error_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ErrorLog>>

    // Get logs by tag/category
    @Query("SELECT * FROM error_logs WHERE tag = :tag ORDER BY timestamp DESC")
    fun getLogsByTag(tag: String): Flow<List<ErrorLog>>

    // Delete a specific log
    @Query("DELETE FROM error_logs WHERE id = :id")
    suspend fun deleteLog(id: Long)

    // Delete all logs
    @Query("DELETE FROM error_logs")
    suspend fun clearLogs()
}
