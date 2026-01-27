package com.advatek.scannerapp.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.advatek.scannerapp.ui.screens.viewmodel.PalletPutAwayViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.unit.dp
import com.advatek.scannerapp.utilities.ConfirmationDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import com.advatek.scannerapp.utilities.InputTarget
import com.advatek.scannerapp.ui.common.ShowToast

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun PalletScreen(
    viewModel: PalletPutAwayViewModel = viewModel(),
) {

    val inventoryLocationID by viewModel.inventoryLocationID.collectAsState()
    val palletNumber by viewModel.palletNumber.collectAsState()

    val errorMessage by viewModel.errorMessage.collectAsState()
    val finishScreen by viewModel.finishScreen.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    val message by viewModel.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Create a focus requester for the inventory location textfield
    val inventoryFocusRequester = remember { FocusRequester() }
    val palletFocusRequester = remember { FocusRequester() }

    // Show toast whenever errorMessage changes
    ShowToast(errorMessage)

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError() // reset after showing
        }
    }


    LaunchedEffect(palletNumber) {
        if (palletNumber.isNotBlank()) {
            // wait for composition before requesting focus
            inventoryFocusRequester.requestFocus()
        }
    }


    BaseScreen(
        snackbarMessage = errorMessage,
        onSnackbarShown = { viewModel.clearError() }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(vertical = 50.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(0.9f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Pallet Put Away",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                OutlinedTextField(
                    value = palletNumber,
                    onValueChange = { viewModel.onPalletNumberChange(it) },
                    label = { Text("Pallet Number") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(palletFocusRequester)
                        .onFocusChanged { focus ->
                            if (focus.isFocused) {
                                viewModel.setActiveTarget(InputTarget.PALLET)
                            }
                        },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = inventoryLocationID,
                    onValueChange = { viewModel.onInventoryLocationChange(it) },
                    label = { Text("Inventory Location ID") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(inventoryFocusRequester)
                        .onFocusChanged { focus ->
                            if (focus.isFocused) {
                                viewModel.setActiveTarget(InputTarget.LOCATION)
                            }
                        },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.savePallet()
                        palletFocusRequester.requestFocus()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save")
                }
            }
        }
    }
}