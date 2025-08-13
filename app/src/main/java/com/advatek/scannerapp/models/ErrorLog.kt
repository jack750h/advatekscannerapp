package com.advatek.scannerapp.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "error_logs")
data class ErrorLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0, // Auto-generated ID

    val message: String,        // Error message or description
    val stackTrace: String?,    // Optional stack trace
    val timestamp: Long = System.currentTimeMillis(), // When it happened
    val tag: String? = null     // Optional tag/category
)

