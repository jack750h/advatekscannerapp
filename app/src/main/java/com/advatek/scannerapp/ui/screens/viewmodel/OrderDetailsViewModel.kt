package com.advatek.scannerapp.ui.screens.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.advatek.scannerapp.data.dao.OrderHeaderDAO
import com.advatek.scannerapp.data.dao.OrderPalletDetailDAO
import com.advatek.scannerapp.data.dao.PalletDAO
import com.advatek.scannerapp.models.OrderHeader
import com.advatek.scannerapp.models.OrderPalletDetail
import com.advatek.scannerapp.models.ProductWithPallets
import com.advatek.scannerapp.utilities.InputTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrderDetailsViewModel(
    private val orderPalletDetail: OrderPalletDetailDAO,
    private val orderHeader: OrderHeaderDAO,
    private val pallet: PalletDAO,
    private val orderId: String,
    barcodeViewModel: BarcodeScannerViewModel
) : BaseViewModel(barcodeViewModel) {

//    private val _orderPalletDetails = MutableStateFlow<List<OrderPalletDetail>>(emptyList())
//    val orderPalletDetails: StateFlow<List<OrderPalletDetail>> = _orderPalletDetails

//    private val _errorMessage = MutableStateFlow<String?>(null)
//    val errorMessage: StateFlow<String?> = _errorMessage

    private val _activeTarget = MutableStateFlow(InputTarget.PALLET)
    val activeTarget: StateFlow<InputTarget> = _activeTarget

    private val _palletNumber = MutableStateFlow("")
    val palletNumber: StateFlow<String> = _palletNumber

    private val _orderHeader = MutableStateFlow<OrderHeader?>(null)
    val order: StateFlow<OrderHeader?> = _orderHeader

    private val _orderPalletDetails = MutableStateFlow<List<OrderPalletDetail>>(emptyList())
    val orderPalletDetails: StateFlow<List<OrderPalletDetail>> = _orderPalletDetails

    private val _groupedPallets = MutableStateFlow<List<ProductWithPallets>>(emptyList())
    val groupedPallets: StateFlow<List<ProductWithPallets>> = _groupedPallets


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

//    private fun loadPalletDetails() {
//        viewModelScope.launch(Dispatchers.IO) {
//            val details = orderPalletDetail.getAllOrderPalletDetails(orderId.toInt())
//            _orderPalletDetails.value = details
//
//            _orderHeader.value = orderHeader.getOrderHeader(orderId.toInt())
//        }
//    }


//    private fun loadPalletDetails() {
//        viewModelScope.launch(Dispatchers.IO) {
//            val joinedList = orderPalletDetail.getOrderPalletsWithProduct(orderId.toInt())
//
//            val grouped = joinedList
//                .groupBy { it.productID to it.productName }
//                .map { (key, pallets) ->
//                    val (productID, productName) = key
//                    val totalCaseQuantity = pallets.sumOf { it.caseQuantity ?: 0 }
//
//                    ProductWithPallets(
//                        productID = productID,
//                        productName = productName,
//                        pallets = pallets,
//                        totalCaseQuantity = totalCaseQuantity
//                    )
//                }
//
//            _groupedPallets.value = grouped
//            _orderHeader.value = orderHeader.getOrderHeader(orderId.toInt())
//
//            grouped.forEach {
//                Log.d("JOIN_DEBUG", "ProductID: ${it.productID} | Product: ${it.productName} | Total Cases: ${it.totalCaseQuantity}")
//            }
//        }
//    }

    private fun loadPalletDetails() {
        viewModelScope.launch(Dispatchers.IO) {
            val joinedList = orderPalletDetail.getOrderPalletsWithProduct(orderId.toInt())

            val grouped = joinedList
                .groupBy { it.productID }
                .map { (productID, pallets) ->
                    val totalCaseQty = pallets.sumOf { it.caseQuantity ?: 0 }
                    ProductWithPallets(
                        productID = productID,
                        productName = pallets.firstOrNull()?.productName ?: "",
                        pallets = pallets,
                        totalCaseQuantity = totalCaseQty
                    )
                }

            // ✅ Must set a *new instance* so Compose sees a state change
            _groupedPallets.value = grouped.toList()
            _orderHeader.value = orderHeader.getOrderHeader(orderId.toInt())
        }
    }




//    fun scanPallet(palletNumber: String) {
//        if (palletNumber.isBlank()) {
//            _errorMessage.value = "You must enter a Pallet Number!"
//            return
//        }
//
//        viewModelScope.launch(Dispatchers.IO) {
//            if (orderPalletDetail.doesPalletBelongToOrder(palletNumber, orderId.toInt()) == 0) {
//                _errorMessage.value = "This pallet does not belong to this Order!"
//                return@launch
//            }
//
//            if (orderPalletDetail.hasPalletBeenScanned(palletNumber, orderId.toInt()) > 0) {
//                _errorMessage.value = "This pallet was already scanned!"
//                return@launch
//            }
//
//            orderPalletDetail.updateScannedStatus(palletNumber, orderId.toInt())
//            _palletNumber.value = ""
//            loadPalletDetails()
//        }
//    }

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

            // ✅ give the DB a moment to persist
            delay(100)

            _palletNumber.value = ""

            // ✅ force reload from DB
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