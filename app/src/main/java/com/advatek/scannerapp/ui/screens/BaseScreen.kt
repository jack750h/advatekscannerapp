package com.advatek.scannerapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

//@Composable
//fun BaseScreen(
//    snackbarMessage: String?,
//    onSnackbarShown: () -> Unit,
//    content: @Composable (PaddingValues) -> Unit
//) {
//    val snackbarHostState = remember { SnackbarHostState() }
//
//    // Show snackbar whenever the message changes
//    LaunchedEffect(snackbarMessage) {
//        snackbarMessage?.let {
//            snackbarHostState.showSnackbar(it)
//            onSnackbarShown()
//        }
//    }
//
////    Scaffold(
////        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
////    ) { padding ->
////        content(padding)
////    }
//
//    Surface(modifier = Modifier.fillMaxSize()) {
//        Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) }) { padding ->
//            content(padding)
//        }
//    }
//}

@Composable
fun BaseScreen(
    snackbarMessage: String?,
    onSnackbarShown: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Show toast whenever message changes
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            onSnackbarShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        content(padding)
    }
}

