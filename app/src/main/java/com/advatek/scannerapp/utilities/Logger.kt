package com.advatek.scannerapp.utilities

import android.content.Context
import androidx.room.Room
import com.advatek.scannerapp.data.ScannerDB
import com.advatek.scannerapp.data.dao.ErrorLogDao
import com.advatek.scannerapp.models.ErrorLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object Logger {

    private lateinit var dao: ErrorLogDao

    fun init(context: Context) {
        val db = ScannerDB.getDatabase(context)
        dao = db.errorLogDao()
    }


    fun logError(message: String, throwable: Throwable? = null, tag: String? = null) {
        if (!::dao.isInitialized) {
            throw IllegalStateException("Logger not initialized. Call Logger.init(context) first.")
        }

        val stackTrace = throwable?.stackTraceToString()
        val log = ErrorLog(
            message = message,
            stackTrace = stackTrace,
            tag = tag
        )

        CoroutineScope(Dispatchers.IO).launch {
            dao.insertLog(log)
        }
    }

    fun logInfo(message: String, tag: String? = null) {
        logError(message, null, tag)
    }
}
