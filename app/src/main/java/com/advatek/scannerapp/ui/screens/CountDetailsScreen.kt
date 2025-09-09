package com.advatek.scannerapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.advatek.scannerapp.models.CountDetail
import com.advatek.scannerapp.ui.screens.viewmodel.CycleCountDetailViewModel
import com.advatek.scannerapp.ui.screens.viewmodel.CycleCountViewModel

@Composable
fun CountDetailsScreen(
    viewModel: CycleCountDetailViewModel = viewModel(),
    onBack: () -> Unit
) {
    val countDetails by viewModel.countDetails.collectAsState() // Flow or LiveData in ViewModel
    var storageBarcode by remember { mutableStateOf("") }
    var palletNumber by remember { mutableStateOf("") }

    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(top = 60.dp),
            //contentAlignment = Alignment.Center
        ) {
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Cycle Count Details",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                // Input fields
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = palletNumber,
                    onValueChange = { palletNumber = it },
                    label = { Text("Pallet Number") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = storageBarcode,
                    onValueChange = { storageBarcode = it },
                    label = { Text("Storage Barcode") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Save button
                Button(
                    onClick = {
                        if (palletNumber.isNotEmpty() && storageBarcode.isNotEmpty()) {
//                    viewModel.insertCountDetail(
//                        countId,
//                        storageBarcode,
//                        palletNumber
//                    )
//                    palletNumber = ""
//                    storageBarcode = ""
                        } else {
                            // Show error (could be Snackbar/Alert)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.LightGray)
                        .border(1.dp, Color.Black)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Pallet Number", modifier = Modifier.weight(1f))
                    Text("Storage Barcode", modifier = Modifier.weight(1f))
                }

                // Table body
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    items(countDetails) { detail: CountDetail ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(detail.palletNumber ?: "", modifier = Modifier.weight(1f))
                            Text(detail.storageBarcode ?: "", modifier = Modifier.weight(1f))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))


            }

        }
    }
}