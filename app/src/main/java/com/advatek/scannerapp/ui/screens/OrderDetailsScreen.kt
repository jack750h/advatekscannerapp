package com.advatek.scannerapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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


@Composable
fun OrderDetailsScreen(
    navController: NavController,
    viewModel: OrderDetailsViewModel = viewModel(),
    onBack: () -> Unit
) {
    val palletDetails by viewModel.orderPalletDetails.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val palletNumber by viewModel.palletNumber.collectAsState()

    val coroutineScope = rememberCoroutineScope()

    val palletFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Request focus & show keyboard when composable first appears
    LaunchedEffect(Unit) {
        palletFocusRequester.requestFocus()
        keyboardController?.show()
    }


    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(top = 60.dp),
            //contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                OutlinedTextField(
                    value = palletNumber,
                    onValueChange = { viewModel.onPalletNumberChange(it) },
                    label = { Text("Scan Pallet Number") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(palletFocusRequester),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Done // or Next, depending on your flow
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            // Optionally handle submit immediately when user presses enter
                            keyboardController?.hide()
                            // e.g. call a function in your ViewModel

                        }
                    )
                )

                Spacer(modifier = Modifier.height(1.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()  // important: row takes the full width
                        .padding(1.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(onClick = {
                        viewModel.scanPallet(palletNumber)
                    }) {
                        Text("Save")
                    }


                    Button(onClick = {
                        coroutineScope.launch {
                            val success = viewModel.markComplete()
                            if (success) {
                                navController.popBackStack()
                            }
                        }

                    }) {
                        Text("Mark Complete")
                    }
                }

                Spacer(modifier = Modifier.height(1.dp))

                // Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Gray)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Pallet #", color = Color.White)
                    Text("Location", color = Color.White)
                    Text("Status", color = Color.White)
                }

                // Table Rows
                LazyColumn {
                    items(palletDetails) { detail ->
                        OrderPalletRow(detail)
                    }
                }
            }

            ShowToast(errorMessage)
        }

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