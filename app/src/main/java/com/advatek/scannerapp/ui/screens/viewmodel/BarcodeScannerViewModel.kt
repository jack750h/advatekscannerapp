package com.advatek.scannerapp.ui.screens.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.advatek.scannerapp.utilities.BarcodeScannerHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class BarcodeScannerViewModel(application: Application) : AndroidViewModel(application) {
    private val _scannedCode = MutableStateFlow<String?>(null)
    val scannedCode: StateFlow<String?> = _scannedCode

    init {
        // Initialize scanner once when ViewModel is created
        BarcodeScannerHelper.initialize(application)

        // Set callback for scanned data
        BarcodeScannerHelper.setScanCallback { code ->
            _scannedCode.value = code
        }
    }

    fun startScanning() = BarcodeScannerHelper.startScanning()
    fun stopScanning() = BarcodeScannerHelper.stopScanning()

    override fun onCleared() {
        super.onCleared()
        BarcodeScannerHelper.release()
    }

    fun clearScannedCode() {
        _scannedCode.value = null
    }
}