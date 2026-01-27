package com.advatek.scannerapp

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.advatek.scannerapp.data.ScannerDB
import com.advatek.scannerapp.utilities.BarcodeScannerHelper
import com.advatek.scannerapp.utilities.Logger
import com.advatek.scannerapp.utilities.Utilities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdvatekScannerApp: Application() {
    private val handler = Handler(Looper.getMainLooper())  // Handler for scheduling
    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    val database by lazy { ScannerDB.getDatabase(this) }
    val inventoryDAO by lazy { database.inventoryDao() }
    val orderHeaderDAO by lazy { database.orderHeaderDao() }
    val orderDetailDAO by lazy { database.orderDetailDao() }
    val orderPalletDetailDAO by lazy { database.ordePalletDetailDao() }
    val countHeaderDAO by lazy { database.countHeaderDao() }
    val countDetailDAO by lazy { database.countDetailDao() }
    val palletDAO by lazy { database.palletDao() }
    val productDAO by lazy { database.productDao() }
    
    companion object {
        lateinit var database: ScannerDB
            private set
        lateinit var instance: AdvatekScannerApp
            private set
    }

    private val apiRunnable = object : Runnable {
        override fun run() {
            coroutineScope.launch {
                //important data syncronization
            }
            handler.postDelayed(this, 5 * 60 * 1000) // Schedule next run in 5 minutes
        }
    }

    private val minimalDataSync = object : Runnable {
        override fun run() {
            coroutineScope.launch {
                //method for minimal sync data
            }
            handler.postDelayed(this, 15 * 60 * 1000) // Schedule next run in 15 minutes
        }
    }

    override fun onCreate() {
        super.onCreate()
        //database = ScannerDB.getDatabase(applicationContext)
        Utilities.init(this)
        BarcodeScannerHelper.initialize(this)
        Logger.init(this)
        //FirebaseApp.initializeApp(this)
        //FirebaseCrashlytics.getInstance().log("Crashlytics initialized")
        instance = this
        Log.d("App Application Class", "Application class is initialized")
        if (isFirstLaunch()) {
            coroutineScope.launch {
                initialDataSync()
            }
        } else {
            handler.post(apiRunnable)
            handler.post(minimalDataSync)
        }

    }

    suspend fun initialDataSyncFromFragment() {
        initialDataSync()
    }

    private fun isFirstLaunch(): Boolean {
        val prefs: SharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isFirstLaunch = prefs.getBoolean("isFirstLaunch", true)

        if (isFirstLaunch) {
            prefs.edit().putBoolean("isFirstLaunch", false).apply()
        }

        return isFirstLaunch
    }

    private suspend fun syncData() {
        withContext(Dispatchers.IO) {
            println("API called")
            //Utils.syncData(applicationContext, database)
        }
    }

    private suspend fun initialDataSync() {
        withContext(Dispatchers.IO) {
            println("Retrieve initial data called")
            minimalDataSync()
            syncData()

        }
    }

    private suspend fun minimalDataSync() {
        withContext(Dispatchers.IO) {
            println("Retrieve initial data called")
            //Utilities.minimalSyncData(applicationContext, database)
        }
    }
}