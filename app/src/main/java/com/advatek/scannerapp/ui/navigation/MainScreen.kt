package com.advatek.scannerapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import com.advatek.scannerapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem("Pallet", "pallets", Icons.Default.Warehouse),
        BottomNavItem("Orders", "orders", Icons.Default.List),
        BottomNavItem("Cycles", "cycles", Icons.Default.Refresh),
        BottomNavItem("Break Pallet", "break_pallet", ImageVector.vectorResource(id = R.drawable.ic_break_pallet)),
        BottomNavItem("Settings", "settings", Icons.Default.Settings)
    )

    // Observe the current route
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Show back button only on the "orderDetails" screen
    val routesWithBackButton = listOf(
        "orderDetails/{orderId}",
        "countDetails/{cycleId}"
    )

    val showBackButton = currentRoute in routesWithBackButton

    Scaffold(
        topBar = {
            CenteredTopAppBar(showBackButton, onBackClick = {
                navController.popBackStack()
            })
        },
        bottomBar = {
            BottomNavigationBar(navController, items)
        }
    ) { innerPadding ->
        NavigationGraph(navController, Modifier.padding(innerPadding))
    }
}

