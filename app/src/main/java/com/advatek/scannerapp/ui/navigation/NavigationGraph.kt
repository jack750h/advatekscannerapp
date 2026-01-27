package com.advatek.scannerapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.advatek.scannerapp.AdvatekScannerApp
import com.advatek.scannerapp.ui.screens.BreakPalletScreen
import com.advatek.scannerapp.ui.screens.CountDetailsScreen
import com.advatek.scannerapp.ui.screens.CycleScreen
import com.advatek.scannerapp.ui.screens.OrderDetailsScreen
import com.advatek.scannerapp.ui.screens.OrderScreen
import com.advatek.scannerapp.ui.screens.PalletScreen
import com.advatek.scannerapp.ui.screens.SettingScreen
import com.advatek.scannerapp.ui.screens.viewmodel.BarcodeScannerViewModel
import com.advatek.scannerapp.ui.screens.viewmodel.BreakPalletViewModel
import com.advatek.scannerapp.ui.screens.viewmodel.CycleCountDetailViewModel
import com.advatek.scannerapp.ui.screens.viewmodel.CycleCountViewModel
import com.advatek.scannerapp.ui.screens.viewmodel.GenericViewModelFactory
import com.advatek.scannerapp.ui.screens.viewmodel.OrderDetailsViewModel
import com.advatek.scannerapp.ui.screens.viewmodel.PalletPutAwayViewModel
import com.advatek.scannerapp.ui.screens.viewmodel.SettingsViewModel

@Composable
fun NavigationGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    val app = LocalContext.current.applicationContext as AdvatekScannerApp
    NavHost(navController, startDestination = "pallets") {
        composable("pallets") {
            // First create the BarcodeScannerViewModel
            val barcodeViewModel: BarcodeScannerViewModel = viewModel(
                factory = GenericViewModelFactory { BarcodeScannerViewModel(app) }
            )

            val viewModel: PalletPutAwayViewModel = viewModel(
                factory = GenericViewModelFactory { PalletPutAwayViewModel(app.inventoryDAO, barcodeViewModel) }
            )

            PalletScreen(
                viewModel
            )
        }

        composable("orders") { OrderScreen(navController) }
        composable("orderDetails/{orderId}", arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val mOrderId = backStackEntry.arguments?.getString("orderId")

            val barcodeViewModel: BarcodeScannerViewModel = viewModel(
                factory = GenericViewModelFactory { BarcodeScannerViewModel(app) }
            )

            val viewModel: OrderDetailsViewModel = viewModel(
                factory = GenericViewModelFactory { OrderDetailsViewModel(app.orderPalletDetailDAO, app.orderHeaderDAO, app.palletDAO, mOrderId ?: "", barcodeViewModel) }
            )

            OrderDetailsScreen(
                navController = navController,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("cycles") { CycleScreen(
            navController = navController
        ) }
        composable("countDetails/{cycleId}", arguments = listOf(navArgument("cycleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val mCountHeaderId = backStackEntry.arguments?.getString("cycleId")

            val barcodeViewModel: BarcodeScannerViewModel = viewModel(
                factory = GenericViewModelFactory { BarcodeScannerViewModel(app) }
            )

            val viewModel: CycleCountDetailViewModel = viewModel(
                factory = GenericViewModelFactory { CycleCountDetailViewModel(app.countDetailDAO, barcodeViewModel, mCountHeaderId ?: "") }
            )

            CountDetailsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("break_pallet") {
            val context = LocalContext.current
            val barcodeViewModel: BarcodeScannerViewModel = viewModel(
                factory = GenericViewModelFactory { BarcodeScannerViewModel(app) }
            )
            val viewModel: BreakPalletViewModel = viewModel(
                factory = GenericViewModelFactory { BreakPalletViewModel(context,barcodeViewModel) }
            )
            BreakPalletScreen(
                viewModel
        ) }
        composable("settings") {

            val viewModel: SettingsViewModel = viewModel(

                factory = GenericViewModelFactory { SettingsViewModel() }
            )
            SettingScreen(viewModel) }
    }
}
