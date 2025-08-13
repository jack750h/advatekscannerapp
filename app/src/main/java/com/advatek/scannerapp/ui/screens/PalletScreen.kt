package com.advatek.scannerapp.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.advatek.scannerapp.ui.navigation.CenteredTopAppBar

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun PalletScreen() {
//    Scaffold(
//        topBar = {
//            CenteredTopAppBar() // No back button
//        }
//    ) {
//
//    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Text(text = "Pallet View", style = MaterialTheme.typography.headlineMedium)
    }
}