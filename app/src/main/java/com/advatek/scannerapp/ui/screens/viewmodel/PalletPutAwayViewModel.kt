package com.advatek.scannerapp.ui.screens.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.advatek.scannerapp.data.dao.InventoryDAO
import com.advatek.scannerapp.utilities.InputTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


class PalletPutAwayViewModel(
    private val inventoryDAO: InventoryDAO,
    barcodeViewModel: BarcodeScannerViewModel
) : BaseViewModel(barcodeViewModel) {

    private val _activeTarget = MutableStateFlow(InputTarget.PALLET)
    val activeTarget: StateFlow<InputTarget> = _activeTarget

    private val _inventoryLocationID = MutableStateFlow("")
    val inventoryLocationID: StateFlow<String> = _inventoryLocationID

    private val _palletNumber = MutableStateFlow("")
    val palletNumber: StateFlow<String> = _palletNumber

    private val _finishScreen = MutableStateFlow(false)
    val finishScreen: StateFlow<Boolean> = _finishScreen

    init {
        // Collect scanned barcodes from BarcodeViewModel
        viewModelScope.launch {
            barcodeViewModel.scannedCode.collect { code ->
                code?.let {
                    when (_activeTarget.value) {
                        InputTarget.PALLET -> _palletNumber.value = it
                        InputTarget.LOCATION -> _inventoryLocationID.value = it
                        InputTarget.LOT -> ""
                    }
                    // Reset so the same barcode can trigger again
                    barcodeViewModel.clearScannedCode()
                }
            }
        }
    }

    fun setActiveTarget(target: InputTarget) {
        _activeTarget.value = target
    }

    fun onInventoryLocationChange(value: String) {
        _inventoryLocationID.value = value
    }

    fun onPalletNumberChange(value: String) {
        _palletNumber.value = value
    }

    fun savePallet() {
        val location = inventoryLocationID.value
        val pallet = palletNumber.value

        if (location.isBlank()) {
            _errorMessage.value = "❌ You must enter an Inventory Location ID!"
            return
        }
        if (pallet.isBlank()) {
            _errorMessage.value = "❌ You must enter a Pallet Number!"
            return
        }
        /*
        * 01-13-26 -  update to fix the issue in moving pallet to another location.
        * */
        viewModelScope.launch {

            val palletExists = withContext(Dispatchers.IO) {
                inventoryDAO.getPalletNumberCount(pallet)
            }

            if (palletExists > 0) {

                val rowsUpdated = inventoryDAO.updatePalletLocation(
                    location,
                    pallet,
                    getCurrentDateTimeAsString()
                )

                if (rowsUpdated > 0) {
                    _errorMessage.value = "✅ Pallet updated successfully!"
                    _inventoryLocationID.value = ""
                    _palletNumber.value = ""
                    _finishScreen.value = true
                } else {
                    _errorMessage.value = "❌ Failed to update pallet!"
                }

                return@launch
            }

            withContext(Dispatchers.IO) {
                inventoryDAO.insertPalletInventoryRecord(
                    location,
                    pallet,
                    getCurrentDateTimeAsString()
                )
            }

            _errorMessage.value = "✅ Pallet saved successfully!"
            _inventoryLocationID.value = ""
            _palletNumber.value = ""
            _finishScreen.value = true
        }

    }



    private fun getCurrentDateTimeAsString(): String {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        return LocalDateTime.now().format(formatter)
    }

    fun resetFinishFlag() {
        _finishScreen.value = false
    }
}
