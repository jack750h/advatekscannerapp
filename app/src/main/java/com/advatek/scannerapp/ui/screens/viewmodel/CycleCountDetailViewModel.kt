package com.advatek.scannerapp.ui.screens.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.advatek.scannerapp.data.dao.CountDetailDAO
import com.advatek.scannerapp.models.CountDetail
import com.advatek.scannerapp.models.CountHeader
import com.advatek.scannerapp.utilities.InputTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class CycleCountDetailViewModel(
    private val countDetailDao: CountDetailDAO,
    barcodeViewModel: BarcodeScannerViewModel,
    countHeaderID: String
) : ViewModel() {

    // State for headers (like batches of counts)
    val cycleCounts = mutableStateListOf<CountHeader>()

    private val _palletNumber = MutableStateFlow("")
    val palletNumber: StateFlow<String> = _palletNumber

    private var _storageBarcode = MutableStateFlow("")
    var storageBarcode: StateFlow<String> = _storageBarcode

    private var _scanLotNumber = MutableStateFlow("")
    var scanLotNumber: StateFlow<String> = _scanLotNumber

    private val _activeTarget = MutableStateFlow(InputTarget.LOT)
    val activeTarget: StateFlow<InputTarget> = _activeTarget

    // State for details (the table rows per count)
    private val _countDetails = MutableStateFlow<List<CountDetail>>(emptyList())
    val countDetails: StateFlow<List<CountDetail>> = _countDetails

    // For input fields in UI
    val lotNumber = mutableStateOf("")

    init {
        // Collect scanned barcodes from BarcodeViewModel
        viewModelScope.launch {
            barcodeViewModel.scannedCode.collect { code ->
                code?.let {
                    when (_activeTarget.value) {
                        InputTarget.PALLET -> ""
                        InputTarget.LOCATION -> ""
                        InputTarget.LOT -> _scanLotNumber.value = it
                    }
                }
                // Reset so the same barcode can trigger again
                barcodeViewModel.clearScannedCode()
            }
        }
    }


    /**
     * Add a new count header (lot-level)
     */
    fun addCountHeader() {
        if (lotNumber.value.isNotBlank()) {
            val newCount = CountHeader(
                countHeaderID = cycleCounts.size + 1, // or generated from DB
                countName = lotNumber.value,
                recordDateTime = getCurrentDateTimeAsString(),
                sent = false
            )
            cycleCounts.add(newCount)
            lotNumber.value = ""
        }
    }

    /**
     * Add a new detail row under a given header
     */
    suspend fun addCountDetail(countId: Int) {
        viewModelScope.launch {
            if (palletNumber.value.isNotBlank() && storageBarcode.value.isNotBlank()) {
                val newDetail = CountDetail(
                    countDetailID = (_countDetails.value.size + 1),
                    countHeaderID = countId,
                    palletNumber = palletNumber.value,
                    storageBarcode = storageBarcode.value,
                    recordDateTime = getCurrentDateTimeAsString(),
                    sent = false
                )

                _countDetails.value += newDetail
                countDetailDao.insertCountHeaderDetails(newDetail)
                _palletNumber.value = ""
                _storageBarcode.value = ""
            }
        }

    }

    fun onStorageBarcodeChange(value: String) {
        _storageBarcode.value = value
    }

    fun onPalletNumberChange(value: String) {
        _palletNumber.value = value
    }

    /**
     * Simulate loading from DAO (replace with repository later)
     */
    fun loadDetailsFromDb(countId: Int) {
        viewModelScope.launch {
            val details = withContext(Dispatchers.IO) {
                countDetailDao.getAllCountDetails(countId)
            }
            _countDetails.value = details
        }
    }


    private fun getCurrentDateTimeAsString(): String {
        val currentDateTime = LocalDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        return currentDateTime.format(formatter)
    }
}