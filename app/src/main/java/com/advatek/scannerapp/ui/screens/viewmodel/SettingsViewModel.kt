package com.advatek.scannerapp.ui.screens.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.advatek.scannerapp.data.AppDatabaseProvider
import com.advatek.scannerapp.data.ScannerDB
import com.advatek.scannerapp.network.APIClient
import com.advatek.scannerapp.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class SettingsViewModel() : ViewModel() {

    private val _apiEndpoint = MutableStateFlow<String>("")
    val apiEndpoint: StateFlow<String> = _apiEndpoint

    private val _connectionStatus = MutableStateFlow("")
    val connectionStatus: StateFlow<String> = _connectionStatus

    private val _lastSyncStatus = MutableStateFlow("Never synced")
    val lastSyncStatus: StateFlow<String> = _lastSyncStatus

    private lateinit var db: ScannerDB
    private lateinit var apiClient: APIClient
    private lateinit var context: Context

    /**
     * Initialize API endpoint. Pass Context only here.
     */
    fun init(context: Context) {
        this.context = context
        _apiEndpoint.value = RetrofitClient.getBaseUrl(context)
        db = AppDatabaseProvider.provideDatabase(context)
        apiClient = APIClient(db)
    }

    /**
     * Update API endpoint
     */
    fun updateApiEndpoint(context: Context, endpoint: String) {
        if (RetrofitClient.setBaseUrl(context, endpoint)) {
            _apiEndpoint.value = endpoint
            _connectionStatus.value = "✅ Endpoint updated"
        } else {
            _connectionStatus.value = "❌ Invalid URL format"
        }
    }

    /**
     * Test API connection
     */

    fun testApiConnection(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val endpoint = _apiEndpoint.value
            if (endpoint.isBlank()) {
                withContext(Dispatchers.Main) {
                    _connectionStatus.value = "❌ Please enter a valid endpoint"
                }
                return@launch
            }

            try {
                RetrofitClient.setBaseUrl(context, endpoint)
                val response = RetrofitClient.apiService.testConnection()

                val result = if (response.isSuccessful) {
                    "✅ Connected successfully!"
                } else {
                    "❌ Error: ${response.code()} - ${response.message()}"
                }

                withContext(Dispatchers.Main) {
                    _connectionStatus.value = result
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _connectionStatus.value = "❌ Failed: ${e.localizedMessage}"
                }
            }
        }
    }


    /**
     * Simulate data sync
     */
    fun syncData() {
        viewModelScope.launch {
            try {
                _lastSyncStatus.value = "🔄 Sync in progress..."
                //kotlinx.coroutines.delay(2000)
                val result = apiClient.syncronizeData(
                    context = context
                )
               if (result) {
                   _lastSyncStatus.value = "✅ Data sync completed!"
               } else {
                   _lastSyncStatus.value = "❌ Sync failed: Please try again."
               }
            } catch (e: Exception) {
                _lastSyncStatus.value = "❌ Sync failed: ${e.message}"
            }
        }
    }
}
