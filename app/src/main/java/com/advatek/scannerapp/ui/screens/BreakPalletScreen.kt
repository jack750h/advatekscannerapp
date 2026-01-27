package com.advatek.scannerapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.advatek.scannerapp.ui.screens.viewmodel.BreakPalletViewModel
import kotlinx.coroutines.launch

@Composable
fun BreakPalletScreen(viewModel: BreakPalletViewModel = viewModel()) {
    val errorMessage by viewModel.errorMessage.collectAsState()
    val context = LocalContext.current

    val palletFocusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    BaseScreen(
        snackbarMessage = errorMessage,
        onSnackbarShown = { viewModel.clearError() }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(vertical = 60.dp),
            contentAlignment = Alignment.TopCenter
        ) {

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(0.9f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Break Pallet",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                OutlinedTextField(
                    value = viewModel.hostPallet.value,
                    onValueChange = { viewModel.onHostPalletChanged(it) },
                    label = { Text("Host Pallet") },
                    modifier = Modifier
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(5.dp))

                // Quantity TextField
                OutlinedTextField(
                    value = viewModel.quantity.value,
                    onValueChange = { viewModel.onQuantityChanged(it) },
                    label = { Text("Quantity to Remove") },
                    modifier = Modifier
                        .fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(15.dp))

                // Break Pallet Button
                Button(
                    onClick = {
                        //viewModel.breakPallet()
                        coroutineScope.launch {
                            viewModel.didBreakPallet()
                        }
                              },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Break Pallet")
                }
            }

        }

    }
}