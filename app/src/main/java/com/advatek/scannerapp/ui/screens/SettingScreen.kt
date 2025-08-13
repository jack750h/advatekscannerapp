package com.advatek.scannerapp.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun SettingScreen() {
    Surface(modifier = Modifier.fillMaxSize()) {
        Text(text = "Settings View", style = MaterialTheme.typography.headlineMedium)
    }
}