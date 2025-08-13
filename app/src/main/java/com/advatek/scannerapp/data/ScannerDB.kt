package com.advatek.scannerapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.advatek.scannerapp.data.dao.ErrorLogDao
import com.advatek.scannerapp.models.ErrorLog

@Database(
    [ErrorLog::class],
    version = 1,
    exportSchema = false
)

abstract class ScannerDB : RoomDatabase() {
    //DAO setups
    abstract fun errorLogDao(): ErrorLogDao
    companion object {
        @Volatile
        private var INSTANCE: ScannerDB? = null

        fun getDatabase(context: Context): ScannerDB {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ScannerDB::class.java,
                    "scanner_db"
                )
                    .fallbackToDestructiveMigration(false)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
