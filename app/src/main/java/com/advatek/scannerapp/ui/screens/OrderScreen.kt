package com.advatek.scannerapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.advatek.scannerapp.AdvatekScannerApp
import com.advatek.scannerapp.models.OrderHeader
import com.advatek.scannerapp.ui.screens.viewmodel.GenericViewModelFactory
import com.advatek.scannerapp.ui.screens.viewmodel.ManageOrdersViewModel
import com.advatek.scannerapp.ui.screens.viewmodel.PalletPutAwayViewModel
import kotlinx.coroutines.launch

@Composable
fun OrderScreen(navController: NavController) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(WindowInsets.systemBars.asPaddingValues())
    ) {
        val app = LocalContext.current.applicationContext as AdvatekScannerApp
        val coroutineScope = rememberCoroutineScope()
        val viewModel: ManageOrdersViewModel = viewModel(
            factory = GenericViewModelFactory { ManageOrdersViewModel(app.orderHeaderDAO) }
        )
        // 🔑 State to control dialog visibility
        var showDialogForOrder by remember { mutableStateOf<OrderHeader?>(null) }
        Scaffold { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding), // respect Scaffold inner padding
                contentAlignment = Alignment.Center
            ) {
                ManageOrdersScreen(
                    viewModel,
                    onOrderSelected = {
                        // Decide what to do with the order
                        // e.g., navigate to another screen
                        // navController.navigate("orderDetails/${order.orderID}")
                        coroutineScope.launch {
                            //val orderId = viewModel.getTrailerNumberDetails(it.orderID)
                            //check trailerNumber
                            val hasTrailerNumber = viewModel.getTrailerNumberDetails(it.orderID)
                            if (hasTrailerNumber.isNotEmpty()) {
                                navController.navigate("orderDetails/${it.orderID.toString()}")
                            } else {
                                showDialogForOrder = it
                            }

                        }
                    }
                )

                if (showDialogForOrder != null) {
                    EmptyTrailerDialog(
                        order = showDialogForOrder,
                        onConfirm = { newTrailerNumber ->
                            viewModel.updateTrailerNumber(
                                showDialogForOrder!!.orderID,
                                newTrailerNumber
                            ) { success ->
                                if (success) {
                                    navController.navigate("orderDetails/${showDialogForOrder!!.orderID}")
                                }
                                showDialogForOrder = null
                            }
                        },
                        onDismiss = {
                            showDialogForOrder = null
                        }
                    )
                }
            }

        }

    }
}

@Composable
fun EmptyTrailerDialog(
    order: OrderHeader?,
    onConfirm: (String) -> Unit, // pass the entered trailer number
    onDismiss: () -> Unit
) {
    if (order != null) {
        var trailerNumber by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text("Missing Trailer Number")
            },
            text = {
                Column {
                    Text("Order ${order.orderID} has an empty trailer number. Please enter it below:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = trailerNumber,
                        onValueChange = { trailerNumber = it },
                        label = { Text("Trailer Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (trailerNumber.isNotBlank()) {
                            onConfirm(trailerNumber)
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        )
    }
}
