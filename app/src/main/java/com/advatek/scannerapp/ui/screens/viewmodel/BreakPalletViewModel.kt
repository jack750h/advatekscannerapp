package com.advatek.scannerapp.ui.screens.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.lifecycle.viewModelScope
import com.advatek.scannerapp.data.AppDatabaseProvider
import com.advatek.scannerapp.data.ScannerDB
import com.advatek.scannerapp.models.PalletRequest
import com.advatek.scannerapp.network.APIClient
import com.advatek.scannerapp.utilities.InputTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BreakPalletViewModel(
    private val context: Context,
    barcodeViewModel: BarcodeScannerViewModel
) : BaseViewModel(barcodeViewModel) {

    private val _hostPallet = mutableStateOf("")
    val hostPallet: State<String> = _hostPallet

    private val _quantity = mutableStateOf("")
    val quantity: State<String> = _quantity

    private val _palletNumber = MutableStateFlow("")
    val palletNumber: StateFlow<String> = _palletNumber

    private val db: ScannerDB by lazy {
        AppDatabaseProvider.provideDatabase(context)
    }

    private val apiClient: APIClient by lazy {
        APIClient(db)
    }

//    private lateinit var db: ScannerDB
//    private lateinit var apiClient: APIClient
//    private lateinit var context: Context

    init {
//        db = AppDatabaseProvider.provideDatabase(context)
//        apiClient = APIClient(db)
        // Collect scanned barcodes from BarcodeViewModel
        viewModelScope.launch {
            barcodeViewModel.scannedCode.collect { code ->
                if (code != null) {
                    _hostPallet.value = code
                    // Reset so the same barcode can trigger again
                    barcodeViewModel.clearScannedCode()
                }
            }

        }
    }

//    fun init(context: Context) {
//        this.context = context
//        db = AppDatabaseProvider.provideDatabase(context)
//        apiClient = APIClient(db)
//    }


    // Update Host Pallet
    fun onHostPalletChanged(newValue: String) {
        _hostPallet.value = newValue
    }

    // Update Quantity
    fun onQuantityChanged(newValue: String) {
        _quantity.value = newValue
    }

    // Handle button action
    fun breakPallet() {
        val qty = quantity.value
        val pallet = hostPallet.value

        if (qty.isBlank()) {
            _errorMessage.value = "❌ You must enter a quantity!"
            return
        }
        if (pallet.isBlank()) {
            _errorMessage.value = "❌ You must enter a Pallet Number!"
            return
        }

        viewModelScope.launch {

            withContext(Dispatchers.IO) {
                val success = apiClient.breakPallet(context, PalletRequest(0,pallet,qty.toInt(), true))

                if (success) {
                    _errorMessage.value = "✅ Pallet updated successfully!"

                } else {
                    _errorMessage.value = "❌ Something went wrong. Please try again."
                }
            }

            // ✅ Success
            _errorMessage.value = "✅ Pallet updated successfully!"

            // 🔄 Clear fields
            _quantity.value = ""
            _hostPallet.value = ""

        }
    }

    suspend fun didBreakPallet(): Boolean {
        val pallet = db.palletDao().getPalletByPalletNumber(_hostPallet.value)

        if (pallet == null) {
            _errorMessage.value = "❌ Pallet not found."
            return false
        }

        // Subtract quantity
        val palletQty = pallet.caseQuantity - _quantity.value.toInt()

        // Run update
        val rowsUpdated = db.palletDao().breakPallet(
            palletId = pallet.palletID,
            palletNumber =  pallet.palletNumber,
            caseQuantity = palletQty,
            reprint = true
        )

        return if (rowsUpdated > 0) {
            _errorMessage.value = "✅ Pallet updated successfully!"
            // 🔄 Clear fields
            _quantity.value = ""
            _hostPallet.value = ""
            true
        } else {
            _errorMessage.value = "❌ Something went wrong. Please try again."
            false
        }
    }

}