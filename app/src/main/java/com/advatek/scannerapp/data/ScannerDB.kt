package com.advatek.scannerapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.advatek.scannerapp.data.dao.CountDetailDAO
import com.advatek.scannerapp.data.dao.CountHeaderDAO
import com.advatek.scannerapp.data.dao.ErrorLogDao
import com.advatek.scannerapp.data.dao.InventoryDAO
import com.advatek.scannerapp.data.dao.OrderDetailDAO
import com.advatek.scannerapp.data.dao.OrderHeaderDAO
import com.advatek.scannerapp.data.dao.OrderPalletDetailDAO
import com.advatek.scannerapp.data.dao.PalletDAO
import com.advatek.scannerapp.data.dao.ProductDAO
import com.advatek.scannerapp.models.CountDetail
import com.advatek.scannerapp.models.CountHeader
import com.advatek.scannerapp.models.ErrorLog
import com.advatek.scannerapp.models.Inventory
import com.advatek.scannerapp.models.OrderDetail
import com.advatek.scannerapp.models.OrderHeader
import com.advatek.scannerapp.models.OrderPalletDetail
import com.advatek.scannerapp.models.Pallet
import com.advatek.scannerapp.models.Product

@Database(
    [
        ErrorLog::class,
        Inventory::class,
        CountDetail::class,
        CountHeader::class,
        OrderHeader::class,
        OrderDetail::class,
        OrderPalletDetail::class,
        Pallet::class,
        Product::class
    ],
    version = 2,
    exportSchema = false
)

abstract class ScannerDB : RoomDatabase() {
    //DAO setups
    abstract fun errorLogDao(): ErrorLogDao
    abstract fun inventoryDao(): InventoryDAO
    abstract fun orderHeaderDao(): OrderHeaderDAO
    abstract fun orderDetailDao(): OrderDetailDAO
    abstract fun ordePalletDetailDao(): OrderPalletDetailDAO
    abstract fun countHeaderDao(): CountHeaderDAO
    abstract fun countDetailDao(): CountDetailDAO
    abstract fun palletDao(): PalletDAO
    abstract fun productDao(): ProductDAO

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

object AppDatabaseProvider {
    fun provideDatabase(context: Context): ScannerDB {
        return ScannerDB.getDatabase(context.applicationContext)
    }
}