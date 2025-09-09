package com.advatek.scannerapp.ui.screens.viewmodel

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.advatek.scannerapp.data.AppDatabaseProvider
import com.advatek.scannerapp.data.ScannerDB
import com.advatek.scannerapp.data.dao.CountDetailDAO
import com.advatek.scannerapp.data.dao.CountHeaderDAO
import com.advatek.scannerapp.data.dao.OrderHeaderDAO
import com.advatek.scannerapp.models.CountHeader
import com.advatek.scannerapp.models.CountDetail
import com.advatek.scannerapp.network.APIClient
import com.advatek.scannerapp.network.RetrofitClient
import com.advatek.scannerapp.utilities.InputTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class CycleCountViewModel(
    private val countHeaderDAO: CountHeaderDAO,
    ) : ViewModel() {

    // State for headers (like batches of counts)
    val cycleCounts = mutableStateListOf<CountHeader>()

    private var _scanLotNumber = MutableStateFlow("")
    var scanLotNumber: StateFlow<String> = _scanLotNumber

    private val _activeTarget = MutableStateFlow(InputTarget.LOT)
    val activeTarget: StateFlow<InputTarget> = _activeTarget

    // State for details (the table rows per count)
    private val _countDetails = MutableStateFlow<List<CountDetail>>(emptyList())
    val countDetails: StateFlow<List<CountDetail>> = _countDetails

    // For input fields in UI
    val countHeader = mutableStateOf("")

    private lateinit var db: ScannerDB
    private lateinit var apiClient: APIClient
    private lateinit var context: Context


    fun init(context: Context) {
        this.context = context
        db = AppDatabaseProvider.provideDatabase(context)
        apiClient = APIClient(db)
        loadCountHeaders()
    }


    /**
     * Add a new count header (lot-level)
     */
    fun addCountHeader(context: Context) {
        if (countHeader.value.isNotBlank()) {
            val newCount = CountHeader(
                countHeaderID = cycleCounts.size + 1, // or generated from DB
                countName = countHeader.value,
                recordDateTime = getCurrentDateTimeAsString(),
                sent = false
            )

            viewModelScope.launch {
                val success = apiClient.addCycleCount(context, newCount)

                if (success) {
                    // Add to UI list and mark as sent
                    cycleCounts.add(newCount.copy(sent = true))
                } else {
                    // Add locally but mark as unsent (offline mode)
                    cycleCounts.add(newCount.copy(sent = false))
                }

                countHeader.value = ""
            }
        }
    }

    /**
     * Load all count header
     */
    private fun loadCountHeaders() {

        viewModelScope.launch(Dispatchers.IO) {
            cycleCounts.clear()
            val headers = countHeaderDAO.getAllCountHeaders()
            headers.forEach {
                cycleCounts.add(it)
            }
        }
    }


    /**
     * Simulate loading from DAO (replace with repository later)
     */
//    fun loadDetailsFromDb(countId: Int) {
//        viewModelScope.launch {
//            val details = withContext(Dispatchers.IO) {
//                countDetailDao.getAllCountDetails(countId)
//            }
//            _countDetails.value = details
//        }
//    }


    private fun getCurrentDateTimeAsString(): String {
        val currentDateTime = LocalDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        return currentDateTime.format(formatter)
    }
}