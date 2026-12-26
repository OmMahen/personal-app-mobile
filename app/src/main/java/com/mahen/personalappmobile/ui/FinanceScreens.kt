
package com.mahen.personalappmobile.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.mahen.personalappmobile.data.*
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

private val idLocale = Locale.forLanguageTag("id-ID")

private fun money(value: String?, code: String = "IDR"): String {
    val amount = value?.toDoubleOrNull() ?: 0.0
    return try {
        NumberFormat.getCurrencyInstance(idLocale).apply {
            maximumFractionDigits = if (code == "IDR") 0 else 2
            currency = java.util.Currency.getInstance(code)
        }.format(amount)
    } catch (_: Throwable) {
        code + " " + NumberFormat.getNumberInstance(idLocale).format(amount)
    }
}

private fun formatDate(value: String?): String {
    if (value.isNullOrBlank()) return "—"
    return try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value.take(10)) ?: return value
        SimpleDateFormat("d MMM yyyy", idLocale).format(date)
    } catch (_: Throwable) { value.take(10) }
}

private fun formatPeriod(value: String?): String {
    if (value.isNullOrBlank()) return "—"
    return try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value.take(10)) ?: return value
        SimpleDateFormat("MMMM yyyy", idLocale).format(date)
    } catch (_: Throwable) { value.take(7) }
}

@Composable
fun UnlockScreen(isBusy: Boolean, error: String?, onUnlock: (String) -> Unit) {
    var password by rememberSaveable { mutableStateOf("") }
    var visible by rememberSaveable { mutableStateOf(false) }
    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Surface(Modifier.size(58.dp), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.AccountBalanceWallet, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Welcome back", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Unlock your personal workspace.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            ElevatedCard(shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("App password") },
                        singleLine = true,
                        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { visible = !visible }) {
                                Icon(if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, if (visible) "Hide password" else "Show password")
                            }
                        },
                        isError = error != null
                    )
                    if (error != null) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = { onUnlock(password) },
                        enabled = !isBusy && password.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isBusy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        else {
                            Icon(Icons.Filled.Lock, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Unlock workspace")
                        }
                    }
                }
            }
            Text("Your session is secured by the Personal App backend.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun OverviewScreen(state: FinanceUiState, onRefresh: () -> Unit) {
    val grouped = state.overviewAccounts.filter { it.isActive && it.balance != null }.groupBy { it.currency.ifBlank { "IDR" } }.toSortedMap()
    val income = state.months.sumOf { it.income.toDoubleOrNull() ?: 0.0 }
    val expense = state.months.sumOf { it.expense.toDoubleOrNull() ?: 0.0 }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item { SectionHeader("Your money, at a glance", "A clear view of your accounts and cash flow.") }
        item {
            ElevatedCard(shape = RoundedCornerShape(22.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountBalance, null, tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
                        Spacer(Modifier.width(8.dp))
                        Text("TOTAL BALANCE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f), fontWeight = FontWeight.SemiBold)
                    }
                    if (grouped.isEmpty()) Text("—", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimary)
                    grouped.forEach { (currency, rows) ->
                        Text(money(rows.sumOf { it.balance?.toDoubleOrNull() ?: 0.0 }.toString(), currency), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                    Text("${state.overviewAccounts.count { it.isActive }} active accounts", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(Modifier.weight(1f), "6-month income", money(income.toString()), Icons.Filled.ArrowDownward, MaterialTheme.colorScheme.secondary)
                MetricCard(Modifier.weight(1f), "6-month expense", money(expense.toString()), Icons.Filled.ArrowUpward, MaterialTheme.colorScheme.error)
            }
        }
        item { SectionHeader("Cash flow", "Income and expenses over the last six months") }
        item {
            ElevatedCard(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        LegendDot("Income", MaterialTheme.colorScheme.secondary)
                        LegendDot("Expense", MaterialTheme.colorScheme.error)
                    }
                    if (state.months.isNotEmpty()) {
                        MultiLineChart(
                            listOf(
                                state.months.map { it.income.toFloatOrNull() ?: 0f } to MaterialTheme.colorScheme.secondary,
                                state.months.map { it.expense.toFloatOrNull() ?: 0f } to MaterialTheme.colorScheme.error
                            ),
                            Modifier.fillMaxWidth().height(170.dp)
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            state.months.forEach { Text(it.month.take(3), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    } else EmptyHint("No cash-flow history is available.")
                }
            }
        }
        item { SectionHeader("Accounts", "Latest balances across your active accounts") }
        if (state.overviewAccounts.none { it.isActive }) item { EmptyHint("No active accounts were returned by the finance API.") }
        else items(state.overviewAccounts.filter { it.isActive }.take(5), key = { it.id }) { AccountCard(it) }
        item {
            TextButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
                Text(if (state.isLoading) "Refreshing…" else "Refresh data")
            }
            state.dataError?.let { ErrorHint(it) }
        }
    }
}

@Composable
fun AccountsScreen(state: FinanceUiState) {
    var currency by rememberSaveable { mutableStateOf("IDR") }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    val currencies = state.accounts.filter { it.isActive }.map { it.currency }.distinct().sorted()
    val selectedCurrency = if (currencies.contains(currency)) currency else currencies.firstOrNull() ?: "IDR"
    val accounts = state.accounts.filter { it.isActive && it.currency == selectedCurrency }.sortedByDescending { it.balance?.toDoubleOrNull() ?: 0.0 }
    val total = accounts.sumOf { it.balance?.toDoubleOrNull() ?: 0.0 }
    val selected = accounts.firstOrNull { it.id == selectedId } ?: accounts.firstOrNull()
    val history = selected?.let { a -> state.snapshots.filter { it.accountId == a.id }.sortedBy { it.snapshotDate } }.orEmpty()

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionHeader("Accounts", "Track balances and historical changes.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                currencies.forEach { code -> FilterChip(selectedCurrency == code, onClick = { currency = code; selectedId = null }, label = { Text(code) }) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(Modifier.weight(1f), "Current balance", money(total.toString(), selectedCurrency), Icons.Filled.Wallet, MaterialTheme.colorScheme.primary)
                MetricCard(Modifier.weight(1f), "Active accounts", accounts.size.toString(), Icons.Filled.AccountBalance, MaterialTheme.colorScheme.secondary)
            }
        }
        item { SectionHeader("Balance distribution", "Share of active $selectedCurrency accounts") }
        item {
            ElevatedCard(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (accounts.isEmpty()) EmptyHint("No active accounts in this currency.")
                    accounts.forEach { account ->
                        val amount = account.balance?.toDoubleOrNull() ?: 0.0
                        val share = if (total > 0) (amount / total).toFloat().coerceIn(0f, 1f) else 0f
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(account.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text("${(share * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            LinearProgressIndicator(progress = { share }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape))
                            Text(money(account.balance, selectedCurrency), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        item { SectionHeader("Balance history", "Choose an account to inspect recorded snapshots") }
        item {
            var expanded by remember { mutableStateOf(false) }
            Box {
                AssistChip(onClick = { expanded = true }, label = { Text(selected?.name ?: "Select account") }, leadingIcon = { Icon(Icons.Filled.CreditCard, null) })
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    accounts.forEach { account ->
                        DropdownMenuItem(text = { Text(account.name) }, onClick = { selectedId = account.id; expanded = false })
                    }
                }
            }
        }
        item {
            ElevatedCard(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (history.isEmpty()) EmptyHint("No balance snapshots are available for this account.")
                    else {
                        SingleLineChart(history.map { it.balance.toFloatOrNull() ?: 0f }, Modifier.fillMaxWidth().height(150.dp))
                        Text("${formatDate(history.first().snapshotDate)} – ${formatDate(history.last().snapshotDate)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { SectionHeader("All accounts", "Active and inactive accounts") }
        items(state.accounts, key = { it.id }) { AccountCard(it) }
        item { state.dataError?.let { ErrorHint(it) } }
    }
}

@Composable
fun TransactionsScreen(state: FinanceUiState, onLoadTransactions: (Int, String?, String?, String?) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("All") }
    var category by rememberSaveable { mutableStateOf("All") }
    var page by rememberSaveable { mutableStateOf(0) }
    val total = state.transactionPagination?.total ?: state.transactions.size
    val pages = maxOf(1, (total + 24) / 25)

    LaunchedEffect(query, type, category, page) {
        delay(350)
        onLoadTransactions(page * 25, type.takeUnless { it == "All" }, category.takeUnless { it == "All" }, query.trim().takeIf { it.isNotEmpty() })
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionHeader("Transactions", "Browse and filter your recent activity.") }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it; page = 0 },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Search description") },
                leadingIcon = { Icon(Icons.Filled.Search, null) }
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "expense", "income").forEach { option ->
                    FilterChip(type == option, onClick = { type = option; page = 0 }, label = { Text(if (option == "All") "All types" else option.replaceFirstChar { it.uppercase() }) })
                }
            }
        }
        item {
            var expanded by remember { mutableStateOf(false) }
            Box {
                AssistChip(onClick = { expanded = true }, label = { Text(if (category == "All") "All categories" else category) })
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(text = { Text("All categories") }, onClick = { category = "All"; page = 0; expanded = false })
                    state.categories.forEach { item -> DropdownMenuItem(text = { Text(item.name) }, onClick = { category = item.name; page = 0; expanded = false }) }
                }
            }
        }
        if (state.isTransactionsLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        if (state.transactions.isEmpty() && !state.isTransactionsLoading) item { EmptyHint("No transactions match these filters.") }
        items(state.transactions, key = { it.id }) { TransactionCard(it) }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Page ${page + 1} of $pages • $total records", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row {
                    IconButton(enabled = page > 0, onClick = { page-- }) { Icon(Icons.Filled.ChevronLeft, "Previous page") }
                    IconButton(enabled = page + 1 < pages, onClick = { page++ }) { Icon(Icons.Filled.ChevronRight, "Next page") }
                }
            }
            state.dataError?.let { ErrorHint(it) }
        }
    }
}

@Composable
fun PayrollScreen(state: FinanceUiState, onOpenPayslip: (String) -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("All") }
    val latest = state.payroll.filter { it.type == "monthly" }.maxByOrNull { it.period }
    val history = state.payroll.filter { it.type == "monthly" }.sortedBy { it.period }
    val filtered = state.payroll.filter { row ->
        (type == "All" || row.type == type) &&
            listOf(row.period, row.payrollCode.orEmpty(), row.type).joinToString(" ").contains(search, ignoreCase = true)
    }.sortedByDescending { it.period }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionHeader("Payroll", "Your payslips, earnings, deductions and take-home pay.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(Modifier.weight(1f), "Allowance", latest?.let { money(it.totalAllowance) } ?: "—", Icons.Filled.Payments, MaterialTheme.colorScheme.secondary)
                MetricCard(Modifier.weight(1f), "Deduction", latest?.let { money(it.totalDeduction) } ?: "—", Icons.Filled.CreditCard, MaterialTheme.colorScheme.error)
            }
        }
        item {
            ElevatedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("LATEST TAKE-HOME PAY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(latest?.let { money(it.net) } ?: "—", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(latest?.let { formatPeriod(it.period) } ?: "No monthly payslip yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }
        item { SectionHeader("Monthly THP growth", "Monthly payroll only; THR and bonuses are excluded.") }
        item {
            ElevatedCard(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (history.isEmpty()) EmptyHint("No monthly payroll history is available.")
                    else {
                        SingleLineChart(history.map { it.net.toFloatOrNull() ?: 0f }, Modifier.fillMaxWidth().height(150.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatPeriod(history.first().period), style = MaterialTheme.typography.labelSmall)
                            Text(formatPeriod(history.last().period), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        item { SectionHeader("Payslips", "${filtered.size} of ${state.payroll.size} records") }
        item {
            OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Search period or payroll code") }, leadingIcon = { Icon(Icons.Filled.Search, null) })
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("All", "monthly", "thr", "bonus").forEach { option ->
                    FilterChip(type == option, onClick = { type = option }, label = { Text(if (option == "All") "All" else option.uppercase()) })
                }
            }
        }
        if (filtered.isEmpty()) item { EmptyHint("No payslips match your search.") }
        items(filtered, key = { it.id }) { row -> PayslipCard(row) { onOpenPayslip(row.id) } }
        item { state.dataError?.let { ErrorHint(it) } }
    }
}

@Composable
fun PayslipDetailScreen(state: FinanceUiState) {
    val detail = state.selectedPayslip
    val payslip = detail?.payslip
    if (state.isPayslipLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    if (payslip == null) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyHint(state.payslipError ?: "Payslip details are unavailable.")
        }
        return
    }
    val earnings = detail.items.filter { it.category == "allowance" || it.category == "tax_allowance" }
    val deductions = detail.items.filter { it.category == "deduction" || it.category == "tax" }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionHeader(formatPeriod(payslip.period), "Payroll code: ${payslip.payrollCode ?: "—"}") }
        item {
            ElevatedCard(shape = RoundedCornerShape(20.dp), colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("TAKE-HOME PAY", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
                    Text(money(payslip.net), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    Text(payslip.type.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
                }
            }
        }
        item { PayslipItemsCard("Earnings", earnings) }
        item { PayslipItemsCard("Deductions", deductions) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Net take-home pay", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(money(payslip.net), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PayslipItemsCard(title: String, items: List<PayslipItem>) {
    ElevatedCard(shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            val groups = if (title == "Earnings") listOf("allowance" to "ALLOWANCE", "tax_allowance" to "TAX ALLOWANCE") else listOf("deduction" to "OTHER DEDUCTIONS", "tax" to "TAX")
            groups.forEach { (category, label) ->
                val rows = items.filter { it.category == category }
                if (rows.isNotEmpty()) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    rows.forEach { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Text(item.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.width(10.dp))
                            Text(money(item.amount), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            if (items.isEmpty()) EmptyHint("No line items in this section.")
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MetricCard(modifier: Modifier, label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: androidx.compose.ui.graphics.Color) {
    ElevatedCard(modifier, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(icon, null, tint = tint)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AccountCard(account: AccountRow) {
    ElevatedCard(shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(42.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Filled.AccountBalance, null, tint = MaterialTheme.colorScheme.secondary) }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(account.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text("${account.accountType} • ${account.currency} • ${if (account.isActive) "Active" else "Inactive"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Updated ${formatDate(account.snapshotDate)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Text(money(account.balance, account.currency), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TransactionCard(row: TransactionRow) {
    val income = row.transactionType.equals("income", true)
    ElevatedCard(shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(42.dp), shape = CircleShape, color = if (income) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(if (income) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward, null, tint = if (income) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(row.description?.takeIf { it.isNotBlank() } ?: "Transaction", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${row.category ?: "Uncategorized"} • ${formatDate(row.transactionDate)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Text((if (income) "+" else "−") + money(row.amount), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (income) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun PayslipCard(row: PayslipRow, onClick: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(formatPeriod(row.period), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(row.type.uppercase(), Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
            Text(row.payrollCode ?: "Payroll record", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Allowance", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(money(row.totalAllowance), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Take-home pay", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(money(row.net), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MultiLineChart(series: List<Pair<List<Float>, androidx.compose.ui.graphics.Color>>, modifier: Modifier) {
    val grid = MaterialTheme.colorScheme.outlineVariant
    val maxValue = series.flatMap { it.first }.maxOrNull()?.coerceAtLeast(1f) ?: 1f
    Canvas(modifier) {
        val pad = 10.dp.toPx()
        val w = size.width - pad * 2
        val h = size.height - pad * 2
        repeat(4) { i ->
            val y = pad + h * i / 3f
            drawLine(grid, Offset(pad, y), Offset(size.width - pad, y), 1.dp.toPx())
        }
        series.forEach { (values, color) ->
            if (values.isNotEmpty()) {
                val points = values.mapIndexed { index, value ->
                    Offset(if (values.size == 1) size.width / 2 else pad + w * index / (values.size - 1), pad + h * (1f - value / maxValue))
                }
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(path, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                points.forEach { drawCircle(color, 4.dp.toPx(), it) }
            }
        }
    }
}

@Composable
private fun SingleLineChart(values: List<Float>, modifier: Modifier) {
    val line = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier) {
        if (values.isEmpty()) return@Canvas
        val min = values.minOrNull() ?: 0f
        val max = values.maxOrNull() ?: 1f
        val span = (max - min).coerceAtLeast(1f)
        val pad = 10.dp.toPx()
        val w = size.width - pad * 2
        val h = size.height - pad * 2
        repeat(3) { i ->
            val y = pad + h * i / 2f
            drawLine(grid, Offset(pad, y), Offset(size.width - pad, y), 1.dp.toPx())
        }
        val points = values.mapIndexed { index, value ->
            Offset(if (values.size == 1) size.width / 2 else pad + w * index / (values.size - 1), pad + h * (1f - (value - min) / span))
        }
        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(path, line, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
        points.forEach { drawCircle(line, 4.dp.toPx(), it) }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .55f), shape = RoundedCornerShape(16.dp)) {
        Text(text, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ErrorHint(text: String) {
    Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.errorContainer.copy(alpha = .45f), shape = RoundedCornerShape(14.dp)) {
        Text(text, Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
    }
}

@PreviewScreenSizes
@Composable
fun PersonalAppOverviewPreview() {
    val sample = FinanceUiState(
        isUnlocked = true,
        overviewAccounts = listOf(
            AccountRow("demo-1", "Demo Wallet", "bank", "IDR", true, "3850000", "2026-12-25"),
            AccountRow("demo-2", "Savings Pocket", "savings", "IDR", true, "18400000", "2026-12-25"),
            AccountRow("demo-3", "Investment Fund", "investment", "IDR", true, "7650000", "2026-12-25")
        ),
        months = listOf(
            MonthRow("Jul 2026", "9200000", "3150000"),
            MonthRow("Aug 2026", "9200000", "3480000"),
            MonthRow("Sep 2026", "9450000", "3260000"),
            MonthRow("Oct 2026", "9450000", "3720000"),
            MonthRow("Nov 2026", "9450000", "3380000"),
            MonthRow("Dec 2026", "9600000", "3910000")
        )
    )
    PersonalAppTheme { OverviewScreen(sample, onRefresh = {}) }
}

@Preview(showBackground = true)
@Composable
fun UnlockScreenPreview() {
    PersonalAppTheme { UnlockScreen(false, null, onUnlock = {}) }
}

private fun previewFinanceState(): FinanceUiState {
    val accounts = listOf(
        AccountRow("demo-1", "Demo Wallet", "bank", "IDR", true, "3850000", "2026-12-25"),
        AccountRow("demo-2", "Savings Pocket", "savings", "IDR", true, "18400000", "2026-12-25"),
        AccountRow("demo-3", "Investment Fund", "investment", "IDR", true, "7650000", "2026-12-25"),
        AccountRow("demo-4", "Travel Vault", "savings", "IDR", false, "2750000", "2026-11-30")
    )
    val payslips = listOf(
        PayslipRow("demo-pay-1", "DEMO-PAY-2026-11", "2026-11-30", "monthly", "8400000", "1350000", "475000"),
        PayslipRow("demo-pay-2", "DEMO-PAY-2026-10", "2026-10-31", "monthly", "8350000", "1325000", "465000"),
        PayslipRow("demo-pay-3", "DEMO-THR-2026", "2026-03-15", "thr", "8400000", "8400000", "0"),
        PayslipRow("demo-pay-4", "DEMO-BONUS-2026", "2026-12-20", "bonus", "16000000", "16000000", "0")
    )
    return FinanceUiState(
        isUnlocked = true,
        overviewAccounts = accounts.take(3),
        months = listOf(
            MonthRow("Jul 2026", "9200000", "3150000"),
            MonthRow("Aug 2026", "9200000", "3480000"),
            MonthRow("Sep 2026", "9450000", "3260000"),
            MonthRow("Oct 2026", "9450000", "3720000"),
            MonthRow("Nov 2026", "9450000", "3380000"),
            MonthRow("Dec 2026", "9600000", "3910000")
        ),
        accounts = accounts,
        snapshots = listOf(
            AccountSnapshotRow("demo-2", "2026-07-01", "13200000"),
            AccountSnapshotRow("demo-2", "2026-08-01", "14150000"),
            AccountSnapshotRow("demo-2", "2026-09-01", "14800000"),
            AccountSnapshotRow("demo-2", "2026-10-01", "15650000"),
            AccountSnapshotRow("demo-2", "2026-11-01", "17200000"),
            AccountSnapshotRow("demo-2", "2026-12-25", "18400000")
        ),
        transactions = listOf(
            TransactionRow("demo-tx-1", "2026-12-25", "expense", "Groceries", "Food", "285000"),
            TransactionRow("demo-tx-2", "2026-12-24", "income", "Monthly salary", "Salary", "8400000"),
            TransactionRow("demo-tx-3", "2026-12-23", "expense", "Public transport", "Transport", "95000"),
            TransactionRow("demo-tx-4", "2026-12-22", "expense", "Internet", "Utilities", "120000")
        ),
        transactionPagination = PaginationMeta(25, 0, 48),
        categories = listOf(
            CategoryRow("demo-cat-1", "Food", "expense"),
            CategoryRow("demo-cat-2", "Transport", "expense"),
            CategoryRow("demo-cat-3", "Salary", "income"),
            CategoryRow("demo-cat-4", "Utilities", "expense")
        ),
        payroll = payslips,
        payrollPagination = PaginationMeta(100, 0, payslips.size),
        selectedPayslip = PayslipDetailResponse(
            payslip = PayslipDetail("demo-pay-1", "DEMO-PAY-2026-11", "2026-11-30", "monthly", "8400000"),
            items = listOf(
                PayslipItem("demo-item-1", "allowance", "Position allowance", "900000"),
                PayslipItem("demo-item-2", "tax_allowance", "Tax allowance", "450000"),
                PayslipItem("demo-item-3", "tax", "Income tax", "325000"),
                PayslipItem("demo-item-4", "deduction", "Insurance contribution", "150000")
            )
        )
    )
}

@Preview(showBackground = true, name = "Accounts")
@Composable
fun PersonalAppAccountsPreview() {
    PersonalAppTheme { AccountsScreen(previewFinanceState()) }
}

@Preview(showBackground = true, name = "Transactions")
@Composable
fun PersonalAppTransactionsPreview() {
    PersonalAppTheme { TransactionsScreen(previewFinanceState(), onLoadTransactions = { _, _, _, _ -> }) }
}

@Preview(showBackground = true, name = "Payroll")
@Composable
fun PersonalAppPayrollPreview() {
    PersonalAppTheme { PayrollScreen(previewFinanceState(), onOpenPayslip = {}) }
}

@Preview(showBackground = true, name = "Payslip details")
@Composable
fun PersonalAppPayslipPreview() {
    PersonalAppTheme { PayslipDetailScreen(previewFinanceState()) }
}