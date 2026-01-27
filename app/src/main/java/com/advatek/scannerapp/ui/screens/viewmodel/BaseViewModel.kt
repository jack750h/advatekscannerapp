package com.advatek.scannerapp.ui.screens.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

open class BaseViewModel(
    private val barcodeViewModel: BarcodeScannerViewModel
) : ViewModel() {

    val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun showError(message: String) {
        _errorMessage.value = message
    }

    fun clearError() {
        _errorMessage.value = null
    }


    val scannedCode: StateFlow<String?> get() = barcodeViewModel.scannedCode
    fun startScanning() = barcodeViewModel.startScanning()
    fun stopScanning() = barcodeViewModel.stopScanning()
}

