package com.finance.android.presentation.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Дашборд") },
                    label = { Text("Дашборд") },
                    selected = currentDestination?.route == Screen.Dashboard.route,
                    onClick = { navController.navigate(Screen.Dashboard.route) }
                )

                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Транзакции") },
                    label = { Text("Транзакции") },
                    selected = currentDestination?.route == Screen.Transactions.route,
                    onClick = { navController.navigate(Screen.Transactions.route) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Sms, contentDescription = "Парсинг SMS") },
                    label = { Text("SMS") },
                    selected = currentDestination?.route == Screen.ParseSms.route,
                    onClick = { navController.navigate(Screen.ParseSms.route) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) { DashboardScreen() }
            composable(Screen.Transactions.route) { TransactionsScreen() }
            composable(Screen.ParseSms.route) { ParseSmsScreen() }
        }
    }
}

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Transactions : Screen("transactions")
    object ParseSms : Screen("parse_sms")
}