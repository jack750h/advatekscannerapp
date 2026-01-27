package com.advatek.scannerapp.ui.screens.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.advatek.scannerapp.data.dao.OrderHeaderDAO
import com.advatek.scannerapp.models.OrderHeader

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ManageOrdersViewModel(
        private val orderHeaderDao: OrderHeaderDAO
    ) : ViewModel() {

    private val _orders = MutableStateFlow<List<OrderHeader>>(emptyList())
    val orders: StateFlow<List<OrderHeader>> = _orders

    private val _emptyTrailerOrder = MutableStateFlow<OrderHeader?>(null)
    val emptyTrailerOrder: StateFlow<OrderHeader?> = _emptyTrailerOrder

    fun loadOrders() {
        viewModelScope.launch {
            val completedOrders = orderHeaderDao.getAllOrderHeaders()
            _orders.value = completedOrders
        }
    }

    suspend fun getTrailerNumberDetails(orderID: Int): String {
        return orderHeaderDao.getTrailerNumber(orderID)
    }

    fun updateTrailerNumber(orderID: Int, trailer: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = orderHeaderDao.updateOrderTrailerNumber(orderID, trailer) > 0
            onResult(success)
        }
    }
}
