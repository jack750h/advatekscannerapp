package com.advatek.scannerapp.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.advatek.scannerapp.models.OrderHeader
import com.advatek.scannerapp.ui.screens.viewmodel.ManageOrdersViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ManageOrdersScreen(
    viewModel: ManageOrdersViewModel = viewModel(),
    onOrderSelected: (OrderHeader) -> Unit
) {
    val orders by viewModel.orders.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadOrders()
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(0.9f), // optional: limit width for large screens
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Manage Orders",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (orders.isEmpty()) {
            Text("No orders found.")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // Table header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Gray)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Order ID", color = Color.White)
                        Text("Date", color = Color.White)
                    }
                }

                // Table rows
                items(orders) { order ->
                    val formattedDate = order.recordDateTime.split(" ").get(0)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOrderSelected(order) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(order.orderID.toString())
                        Text(formattedDate)
                    }
                }
            }
        }
    }
}