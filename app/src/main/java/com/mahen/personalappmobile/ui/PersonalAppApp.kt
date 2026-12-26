
package com.mahen.personalappmobile.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class AppDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val destinations = listOf(
    AppDestination("overview", "Overview", Icons.Filled.Dashboard),
    AppDestination("accounts", "Accounts", Icons.Filled.AccountBalanceWallet),
    AppDestination("transactions", "Activity", Icons.Filled.SwapHoriz),
    AppDestination("payroll", "Payroll", Icons.Filled.ReceiptLong)
)

@Composable
fun PersonalAppApp(financeViewModel: FinanceViewModel = viewModel()) {
    val state by financeViewModel.state.collectAsStateWithLifecycle()
    if (!state.isUnlocked) {
        UnlockScreen(
            isBusy = state.isBusy,
            error = state.loginError,
            onUnlock = financeViewModel::unlock
        )
    } else {
        FinanceShell(
            state = state,
            onRefresh = financeViewModel::refresh,
            onLock = financeViewModel::lock,
            onLoadTransactions = financeViewModel::loadTransactions,
            onLoadPayslip = financeViewModel::loadPayslip
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinanceShell(
    state: FinanceUiState,
    onRefresh: () -> Unit,
    onLock: () -> Unit,
    onLoadTransactions: (Int, String?, String?, String?) -> Unit,
    onLoadPayslip: (String) -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "overview"
    val isDetail = route.startsWith("payslip/")
    val selectedRoute = if (isDetail) "payroll" else route
    val title = when (selectedRoute) {
        "accounts" -> "Accounts"
        "transactions" -> "Transactions"
        "payroll" -> "Payroll"
        else -> "Overview"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("Personal App", style = MaterialTheme.typography.titleMedium)
                        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    if (isDetail) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                    }
                    androidx.compose.material3.TextButton(onClick = onLock) {
                        Text("Lock")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            if (!isDetail) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    destinations.forEach { destination ->
                        NavigationBarItem(
                            selected = selectedRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo("overview") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "overview",
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            composable("overview") {
                OverviewScreen(state = state, onRefresh = onRefresh)
            }
            composable("accounts") {
                AccountsScreen(state = state)
            }
            composable("transactions") {
                TransactionsScreen(state = state, onLoadTransactions = onLoadTransactions)
            }
            composable("payroll") {
                PayrollScreen(
                    state = state,
                    onOpenPayslip = { id ->
                        navController.navigate("payslip/" + Uri.encode(id))
                    }
                )
            }
            composable(
                route = "payslip/{payslipId}",
                arguments = listOf(navArgument("payslipId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("payslipId").orEmpty()
                LaunchedEffect(id) { if (id.isNotBlank()) onLoadPayslip(id) }
                PayslipDetailScreen(state = state)
            }
        }
    }
}
