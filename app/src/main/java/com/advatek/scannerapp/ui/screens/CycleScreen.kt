package com.advatek.scannerapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.advatek.scannerapp.models.CountHeader
import com.advatek.scannerapp.ui.screens.viewmodel.CycleCountViewModel
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.advatek.scannerapp.AdvatekScannerApp
import com.advatek.scannerapp.ui.screens.viewmodel.GenericViewModelFactory
import com.advatek.scannerapp.ui.screens.viewmodel.ManageOrdersViewModel
import kotlinx.coroutines.launch

@Composable
fun CycleScreen(navController: NavController) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(WindowInsets.systemBars.asPaddingValues())
    ) {
        val app = LocalContext.current.applicationContext as AdvatekScannerApp
        val context = LocalContext.current
        val coroutineScope = rememberCoroutineScope()
        val viewModel: CycleCountViewModel = viewModel(
            factory = GenericViewModelFactory { CycleCountViewModel(
                app.countHeaderDAO,
            ) }
        )
        LaunchedEffect(Unit) {
            viewModel.init(context)
        }
        Scaffold { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding), // respect Scaffold inner padding
                contentAlignment = Alignment.Center
            ) {
                CycleCountScreen(
                    viewModel,
                    onRowClick = {
                        coroutineScope.launch {
                            //val orderId = viewModel.getTrailerNumberDetails(it.orderID)
                            navController.navigate("countDetails/${it.countHeaderID}")
                        }
                    }
                )
            }

        }

    }
}

@Composable
fun CycleCountScreen(
    viewModel: CycleCountViewModel = viewModel(),
    onRowClick: (CountHeader) -> Unit   // new param
) {
    val countHeader by viewModel.countHeader
    val cycleCounts = viewModel.cycleCounts
    val context = LocalContext.current



    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(0.9f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Cycle Counts",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Top TextField
        OutlinedTextField(
            value = countHeader,
            onValueChange = { viewModel.countHeader.value = it },
            label = { Text("Enter Count Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Create Count Button
        Button(
            onClick = { viewModel.addCountHeader(
                context = context
            ) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Count")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Gray)
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Lot Number", color = Color.White)
            Text("Created At", color = Color.White)
        }

        // Table List (with click support)
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(
                cycleCounts
            ) { count ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable { onRowClick(count) },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(count.countName)
                    Text(count.recordDateTime)
                }
                Divider()
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

    }
}
