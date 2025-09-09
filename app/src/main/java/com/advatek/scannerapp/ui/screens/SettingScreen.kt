package com.advatek.scannerapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.advatek.scannerapp.ui.screens.viewmodel.SettingsViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.ui.platform.LocalContext
import com.advatek.scannerapp.AdvatekScannerApp

@Composable
fun SettingScreen(viewModel: SettingsViewModel = viewModel()) {
    val context = LocalContext.current
    val app = LocalContext.current.applicationContext as AdvatekScannerApp
    // Initialize API endpoint once
    LaunchedEffect(Unit) {
        viewModel.init(context)
    }


    var isEditable by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }



    val correctPin = "70909" // 🔑 TODO: store securely (Keystore, EncryptedSharedPreferences, etc.)

    val apiEndpoint by viewModel.apiEndpoint.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val lastSyncStatus by viewModel.lastSyncStatus.collectAsState()

    var inputEndpoint by remember { mutableStateOf(apiEndpoint) }
    var initialized by remember { mutableStateOf(false) }

    // Initialize only once
    LaunchedEffect(apiEndpoint) {
        if (!initialized) {
            inputEndpoint = apiEndpoint
            initialized = true
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 20.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(WindowInsets.systemBars.asPaddingValues())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = inputEndpoint,
                onValueChange = { inputEndpoint = it },
                label = { Text("URL") },
                modifier = Modifier.fillMaxWidth(),
                enabled = isEditable,
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = {
                        if (!isEditable) {
                            showPinDialog = true
                        } else {
                            isEditable = false // user can lock it manually
                        }
                    }) {
                        Icon(
                            imageVector = if (isEditable) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = if (isEditable) "Unlocked" else "Locked"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { isEditable = false } // lock again after Done
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Update button (visible only when unlocked)
                if (isEditable) {
                    Button(onClick = { viewModel.updateApiEndpoint(context, inputEndpoint) }) {
                        Text("Update API")
                    }
                }

                Button(onClick = { viewModel.testApiConnection(context) }) {
                    Text("Test")
                }
                Button(onClick = { viewModel.syncData() }) {
                    Text("Synchronize")
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Show current API and statuses
            Text("📡 Current Server: $apiEndpoint", style = MaterialTheme.typography.bodyMedium)
            Text("🔍 Connection Status: $connectionStatus", style = MaterialTheme.typography.bodyMedium)
            Text("📂 Last Sync: $lastSyncStatus", style = MaterialTheme.typography.bodyMedium)
        }
    }

    // Secure PIN Code Dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false; pinError = null; pinInput = "" },
            title = { Text("Enter PIN") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            pinInput = it
                            pinError = null // clear error while typing
                        },
                        label = { Text("PIN Code") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = pinError != null,
                        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (pinInput == correctPin) {
                                    isEditable = true
                                    showPinDialog = false
                                    pinInput = ""
                                    pinError = null
                                } else {
                                    pinError = "Incorrect PIN"
                                    pinInput = ""
                                }
                            }
                        )
                    )

                    if (pinError != null) {
                        Text(
                            text = pinError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput == correctPin) {
                            isEditable = true
                            showPinDialog = false
                            pinInput = ""
                            pinError = null
                        } else {
                            pinError = "Incorrect PIN"
                            pinInput = ""
                        }
                    }
                ) {
                    Text("Unlock")
                }
            },
            dismissButton = {
                Button(onClick = { showPinDialog = false; pinError = null; pinInput = "" }) {
                    Text("Cancel")
                }
            }
        )
    }
}
