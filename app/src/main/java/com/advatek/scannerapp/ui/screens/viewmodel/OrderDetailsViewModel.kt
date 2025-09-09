package com.advatek.scannerapp.ui.screens.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.advatek.scannerapp.data.dao.OrderHeaderDAO
import com.advatek.scannerapp.data.dao.OrderPalletDetailDAO
import com.advatek.scannerapp.models.OrderPalletDetail
import com.advatek.scannerapp.utilities.InputTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrderDetailsViewModel(
    private val orderPalletDetail: OrderPalletDetailDAO,
    private val orderHeader: OrderHeaderDAO,
    private val orderId: String,
    barcodeViewModel: BarcodeScannerViewModel
) : BaseViewModel(barcodeViewModel) {
    private val _orderPalletDetails = MutableStateFlow<List<OrderPalletDetail>>(emptyList())
    val orderPalletDetails: StateFlow<List<OrderPalletDetail>> = _orderPalletDetails

//    private val _errorMessage = MutableStateFlow<String?>(null)
//    val errorMessage: StateFlow<String?> = _errorMessage

    private val _activeTarget = MutableStateFlow(InputTarget.PALLET)
    val activeTarget: StateFlow<InputTarget> = _activeTarget

    private val _palletNumber = MutableStateFlow("")
    val palletNumber: StateFlow<String> = _palletNumber

    init {
        // Collect scanned barcodes from BarcodeViewModel
        loadPalletDetails()
        viewModelScope.launch {
            barcodeViewModel.scannedCode.collect { code ->
                code?.let {
                    when (_activeTarget.value) {
                        InputTarget.PALLET -> _palletNumber.value = it
                        InputTarget.LOCATION -> ""
                        InputTarget.LOT -> null
                    }
                    // Reset so the same barcode can trigger again
                    barcodeViewModel.clearScannedCode()
                }
            }
        }
    }

    private fun loadPalletDetails() {
        viewModelScope.launch(Dispatchers.IO) {
            val details = orderPalletDetail.getAllOrderPalletDetails(orderId.toInt())
            _orderPalletDetails.value = details
        }
    }

    fun scanPallet(palletNumber: String) {
        if (palletNumber.isBlank()) {
            _errorMessage.value = "You must enter a Pallet Number!"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            if (orderPalletDetail.doesPalletBelongToOrder(palletNumber, orderId.toInt()) == 0) {
                _errorMessage.value = "This pallet does not belong to this Order!"
                return@launch
            }

            if (orderPalletDetail.hasPalletBeenScanned(palletNumber, orderId.toInt()) > 0) {
                _errorMessage.value = "This pallet was already scanned!"
                return@launch
            }

            orderPalletDetail.updateScannedStatus(palletNumber, orderId.toInt())
            _palletNumber.value = ""
            loadPalletDetails()
        }
    }

    suspend fun markComplete(): Boolean {
        val result = orderHeader.markAsComplete(orderId.toInt()) > 0
        if (result) {
            _errorMessage.value = "Order Completed!"
        }
        return result
    }

    fun onPalletNumberChange(value: String) {
        _palletNumber.value = value
    }

}