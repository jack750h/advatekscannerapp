package com.advatek.scannerapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.advatek.scannerapp.ui.screens.CycleScreen
import com.advatek.scannerapp.ui.screens.OrderScreen
import com.advatek.scannerapp.ui.screens.PalletScreen
import com.advatek.scannerapp.ui.screens.SettingScreen

@Composable
fun NavigationGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(navController, startDestination = "pallets", modifier = modifier) {
        composable("pallets") { PalletScreen() }
        composable("orders") { OrderScreen() }
        composable("cycles") { CycleScreen() }
        composable("settings") { SettingScreen() }
    }
}
