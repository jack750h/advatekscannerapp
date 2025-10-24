package com.advatek.scannerapp.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.advatek.scannerapp.models.OrderPalletDetail
import com.advatek.scannerapp.ui.common.ShowToast
import com.advatek.scannerapp.ui.screens.viewmodel.OrderDetailsViewModel
import kotlinx.coroutines.launch

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun OrderDetailsScreen(
    navController: NavController,
    viewModel: OrderDetailsViewModel = viewModel(),
    onBack: () -> Unit
) {
    val palletDetails by viewModel.orderPalletDetails.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val palletNumber by viewModel.palletNumber.collectAsState()
    val groupedPallets by viewModel.groupedPallets.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 75.dp, start = 16.dp, end = 16.dp, bottom = 120.dp)
    ) {

        // === Header Section ===
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {

            // Row 1: Order # + Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order #: ${viewModel.order.value?.orderID ?: ""}",
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = { viewModel.scanPallet(palletNumber) },
                    modifier = Modifier
                        .width(120.dp) // Fixed equal width
                ) {
                    Text("Save")
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Row 2: PO # + Complete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PO #: ${viewModel.order.value?.pO_Number ?: ""}",
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        coroutineScope.launch {
                            val success = viewModel.markComplete()
                            if (success) navController.popBackStack()
                        }
                    },
                    modifier = Modifier
                        .width(120.dp) // Same width as Save button
                ) {
                    Text("Complete")
                }
            }
        }

        // === Pallet Input ===
        OutlinedTextField(
            value = palletNumber,
            onValueChange = { viewModel.onPalletNumberChange(it) },
            label = { Text("Scan Pallet Number") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() })
        )

        // === Scrollable Pallet List ===
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f, fill = true)
                .padding(vertical = 8.dp)
        ) {
            items(groupedPallets) { group ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8F8F8), shape = RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Text("Product ID: ${group.productID}", fontWeight = FontWeight.SemiBold, color = Color.Black)
                    Text(group.productName, color = Color.DarkGray)
                    Text("Case count: ${group.totalCaseQuantity}", color = Color.Black)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Gray)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Pallet #", color = Color.White)
                        Text("Location", color = Color.White)
                        Text("Status", color = Color.White)
                    }

                    group.pallets.forEachIndexed { index, pallet ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(pallet.palletNumber)
                            Text(pallet.inventoryLocationID)
                            Text(if (pallet.scanned) "✅" else "❌")
                        }
                        if (index < group.pallets.lastIndex) {
                            Divider(color = Color.LightGray, thickness = 1.dp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        ShowToast(errorMessage)
    }
}


@Composable
fun OrderPalletRow(detail: OrderPalletDetail) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {


        Text(detail.palletNumber)
        Text(detail.inventoryLocationID)
        Text(
            text = if (detail.scanned) "✅" else "❌",
            fontSize = 16.sp
        )
    }
}