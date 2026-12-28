package com.mahen.personalappmobile.ui

import android.net.Uri
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private data class AppDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val destinations = listOf(
    AppDestination("overview", "Overview", Icons.Filled.Dashboard),
    AppDestination("accounts", "Accounts", Icons.Filled.AccountBalanceWallet),
    AppDestination("transactions", "Activity", Icons.Filled.SwapHoriz),
    AppDestination("payroll", "Payroll", Icons.AutoMirrored.Filled.ReceiptLong)
)

@Composable
private fun DestinationContainer(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        content()
    }
}

@Composable
fun PersonalAppApp(
    sharedImageUri: Uri? = null,
    onSharedImageConsumed: (Uri) -> Unit = {},
    financeViewModel: FinanceViewModel = viewModel()
) {
    val state by financeViewModel.state.collectAsStateWithLifecycle()
    val applicationContext = LocalContext.current.applicationContext

    LaunchedEffect(sharedImageUri, state.isUnlocked) {
        val imageUri = sharedImageUri
        if (imageUri != null && state.isUnlocked) {
            financeViewModel.processSharedImage(applicationContext, imageUri)
            onSharedImageConsumed(imageUri)
        }
    }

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
            onLoadPayslip = financeViewModel::loadPayslip,
            onAnalyzeCapture = financeViewModel::analyzeTransactionCapture,
            onSubmitCapture = financeViewModel::submitTransaction,
            onCaptureAmountChange = financeViewModel::updateCaptureAmount,
            onCaptureDateChange = financeViewModel::updateCaptureDate,
            onCaptureDescriptionChange = financeViewModel::updateCaptureDescription,
            onCaptureTypeChange = financeViewModel::updateCaptureType,
            onCaptureAccountChange = financeViewModel::updateCaptureAccount,
            onCaptureCategoryChange = financeViewModel::updateCaptureCategory,
            onClearCapture = financeViewModel::clearTransactionCapture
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
    onLoadPayslip: (String) -> Unit,
    onAnalyzeCapture: () -> Unit,
    onSubmitCapture: () -> Unit,
    onCaptureAmountChange: (String) -> Unit,
    onCaptureDateChange: (String) -> Unit,
    onCaptureDescriptionChange: (String) -> Unit,
    onCaptureTypeChange: (String) -> Unit,
    onCaptureAccountChange: (String?) -> Unit,
    onCaptureCategoryChange: (String?) -> Unit,
    onClearCapture: () -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "overview"
    val isCapture = route == "transaction-capture"
    val isDetail = route.startsWith("payslip/") || isCapture
    val selectedRoute = if (isDetail) "payroll" else route
    val title = when {
        isCapture -> "Transaction capture"
        selectedRoute == "accounts" -> "Accounts"
        selectedRoute == "transactions" -> "Transactions"
        selectedRoute == "payroll" -> "Payroll"
        else -> "Overview"
    }

    LaunchedEffect(state.transactionCapture.sessionId) {
        if (state.transactionCapture.sessionId > 0) {
            navController.navigate("transaction-capture") {
                launchSingleTop = true
            }
        }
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
                        IconButton(onClick = {
                            if (isCapture) onClearCapture()
                            navController.popBackStack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (!isCapture) {
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                        }
                        androidx.compose.material3.TextButton(onClick = onLock) {
                            Text("Lock")
                        }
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
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        ) {
            composable("overview") {
                DestinationContainer {
                    OverviewScreen(state = state, onRefresh = onRefresh)
                }
            }
            composable("accounts") {
                DestinationContainer {
                    AccountsScreen(state = state)
                }
            }
            composable("transactions") {
                DestinationContainer {
                    TransactionsScreen(state = state, onLoadTransactions = onLoadTransactions)
                }
            }
            composable("payroll") {
                DestinationContainer {
                    PayrollScreen(
                        state = state,
                        onOpenPayslip = { id ->
                            navController.navigate("payslip/" + Uri.encode(id))
                        }
                    )
                }
            }
            composable(
                route = "payslip/{payslipId}",
                arguments = listOf(navArgument("payslipId") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("payslipId").orEmpty()
                LaunchedEffect(id) { if (id.isNotBlank()) onLoadPayslip(id) }
                DestinationContainer {
                    PayslipDetailScreen(state = state)
                }
            }
            composable("transaction-capture") {
                val captureCategories = state.transactionCapture.analysis
                    ?.availableCategories
                    ?.takeIf { it.isNotEmpty() }
                    ?: state.categories
                DestinationContainer {
                    TransactionCaptureScreen(
                        state = state.transactionCapture,
                        accounts = state.accounts.filter { it.isActive && it.currency.equals("IDR", ignoreCase = true) },
                        categories = captureCategories,
                        onAnalyze = onAnalyzeCapture,
                        onSubmit = onSubmitCapture,
                        onAmountChange = onCaptureAmountChange,
                        onDateChange = onCaptureDateChange,
                        onDescriptionChange = onCaptureDescriptionChange,
                        onTypeChange = onCaptureTypeChange,
                        onAccountChange = onCaptureAccountChange,
                        onCategoryChange = onCaptureCategoryChange
                    )
                }
            }
        }
    }
}
