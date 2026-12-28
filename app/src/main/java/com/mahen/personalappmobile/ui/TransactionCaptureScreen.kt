package com.mahen.personalappmobile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mahen.personalappmobile.data.AccountRow
import com.mahen.personalappmobile.data.CategoryRow
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val transactionTypeOptions = listOf(
    "expense" to "Expense",
    "income" to "Income",
    "transfer" to "Transfer",
    "investment" to "Investment"
)

@Composable
fun TransactionCaptureScreen(
    state: TransactionCaptureUiState,
    accounts: List<AccountRow>,
    categories: List<CategoryRow>,
    onAnalyze: () -> Unit,
    onSubmit: () -> Unit,
    onAmountChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onAccountChange: (String?) -> Unit,
    onCategoryChange: (String?) -> Unit
) {
    val scrollState = rememberScrollState()
    val isSubmitted = state.submittedTransactionId != null
    val unsupportedCurrency = state.analysis?.draft?.currency
        ?.takeIf { it.isNotBlank() && !it.equals("IDR", ignoreCase = true) }
    val compatibleCategories = when (state.transactionType) {
        "income" -> categories.filter { it.categoryType == "income" }
        "expense" -> categories.filter { it.categoryType == "expense" }
        "investment" -> categories.filter { it.categoryType == "investment" }
        else -> emptyList()
    }
    val selectedCategory = compatibleCategories.firstOrNull { it.id == state.categoryId }
    val selectedAccount = accounts.firstOrNull { it.id == state.accountId }

    Column(
        modifier = Modifier.fillMaxSize().imePadding(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (state.analysis == null) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        "Capture transaction",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Share a payment screenshot to fill in the transaction details.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        "Review transaction",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Check the details before adding it to Finance.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (state.isProcessingImage || state.isAnalyzing) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.width(24.dp).height(24.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                if (state.isProcessingImage) "Reading receipt" else "Preparing transaction",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                if (state.isProcessingImage) "Extracting text on this device" else "Analyzing transaction details",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            state.error?.let { CaptureMessage(it, isError = true) }

            if (state.analysis == null && state.ocrText != null && !state.isProcessingImage) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.large
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text("Receipt ready", fontWeight = FontWeight.SemiBold)
                            Text(
                                "Image processed on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Button(
                    onClick = onAnalyze,
                    enabled = !state.isAnalyzing && state.ocrText.length in 3..12_000,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Analyze transaction")
                }
            }

            if (state.ocrText == null && state.analysis == null &&
                !state.isProcessingImage && state.error == null
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "No receipt received",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Open a payment screenshot, tap Share, then choose Personal App.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (state.analysis != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            "Transaction details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Type",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                transactionTypeOptions.forEach { (value, label) ->
                                    FilterChip(
                                        selected = state.transactionType == value,
                                        onClick = { onTypeChange(value) },
                                        enabled = !isSubmitted,
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = state.amount,
                            onValueChange = { value -> onAmountChange(value.filter(Char::isDigit)) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSubmitted,
                            label = { Text("Amount (IDR)") },
                            placeholder = { Text("0") },
                            singleLine = true,
                            visualTransformation = RupiahAmountVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        CaptureDatePickerField(
                            value = state.transactionDate,
                            enabled = !isSubmitted,
                            onDateChange = onDateChange
                        )

                        OutlinedTextField(
                            value = state.description,
                            onValueChange = onDescriptionChange,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSubmitted,
                            label = { Text("Description") },
                            placeholder = { Text("Merchant or transaction name") },
                            singleLine = true
                        )

                        if (state.transactionType != "transfer") {
                            CaptureAccountPicker(
                                accounts = accounts,
                                selected = selectedAccount,
                                enabled = !isSubmitted,
                                onSelect = onAccountChange
                            )
                            CaptureCategoryPicker(
                                categories = compatibleCategories,
                                selected = selectedCategory,
                                enabled = !isSubmitted,
                                onSelect = onCategoryChange
                            )
                        } else {
                            CaptureMessage(
                                "Transfers are not assigned to one account yet because both source and destination accounts need to be recorded.",
                                isError = false
                            )
                        }
                    }
                }
            }

            if (unsupportedCurrency != null) {
                CaptureMessage(
                    "This receipt is in $unsupportedCurrency. Only IDR transactions can be submitted right now.",
                    isError = true
                )
            }

            if (isSubmitted) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.large
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "Transaction submitted",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                "Your transaction has been added to Finance.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }

        if (state.analysis != null) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Button(
                        onClick = onSubmit,
                        enabled = !state.isSubmitting && !isSubmitted && unsupportedCurrency == null,
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.width(19.dp).height(19.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Submitting transaction")
                        } else if (isSubmitted) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Transaction submitted")
                        } else {
                            Text("Submit transaction")
                        }
                    }
                    if (!isSubmitted) {
                        Text(
                            "This will save the transaction to your Finance records.",
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private val captureDateFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())

@Composable
private fun CaptureDatePickerField(
    value: String,
    enabled: Boolean,
    onDateChange: (String) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    val currentDate = remember(value) {
        value.takeIf { it.isNotBlank() }
            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    }

    OutlinedTextField(
        value = currentDate?.format(captureDateFormatter) ?: value,
        onValueChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { showPicker = true },
        enabled = enabled,
        label = { Text("Date") },
        placeholder = { Text("Select date") },
        readOnly = true,
        singleLine = true,
        trailingIcon = {
            IconButton(
                enabled = enabled,
                onClick = { showPicker = true }
            ) {
                Icon(
                    Icons.Filled.CalendarMonth,
                    contentDescription = "Choose transaction date"
                )
            }
        }
    )

    if (showPicker) {
        val initialDate = currentDate ?: LocalDate.now()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis != null,
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onDateChange(
                                Instant.ofEpochMilli(millis)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate()
                                    .toString()
                            )
                        }
                        showPicker = false
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(
                state = pickerState,
                showModeToggle = false
            )
        }
    }
}

@Composable
private fun CaptureCategoryPicker(
    categories: List<CategoryRow>,
    selected: CategoryRow?,
    enabled: Boolean,
    onSelect: (String?) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val filteredCategories = remember(categories, searchQuery) {
        categories
            .filter { category ->
                category.name.contains(searchQuery.trim(), ignoreCase = true) ||
                    category.parent.orEmpty().contains(searchQuery.trim(), ignoreCase = true)
            }
            .sortedWith(
                compareBy<CategoryRow>(
                    { it.parent.orEmpty().lowercase() },
                    { it.name.lowercase() }
                )
            )
    }

    fun closePicker() {
        showPicker = false
        searchQuery = ""
    }

    OutlinedTextField(
        value = selected?.let { category ->
            if (category.parent.isNullOrBlank()) category.name
            else "${category.parent} / ${category.name}"
        }.orEmpty(),
        onValueChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { showPicker = true },
        enabled = enabled,
        label = { Text("Category") },
        placeholder = { Text("Choose category") },
        readOnly = true,
        singleLine = true,
        trailingIcon = {
            IconButton(
                enabled = enabled,
                onClick = { showPicker = true }
            ) {
                Icon(
                    Icons.Filled.ArrowDropDown,
                    contentDescription = "Choose category"
                )
            }
        }
    )

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { closePicker() },
            title = { Text("Choose category") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Search categories") },
                        placeholder = { Text("Name or parent category") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )

                    when {
                        categories.isEmpty() -> {
                            Text("No active categories for this transaction type.")
                        }
                        filteredCategories.isEmpty() -> {
                            Text(
                                "No matching categories.",
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 340.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(filteredCategories, key = { it.id }) { category ->
                                    val isSelected = selected?.id == category.id
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onSelect(category.id)
                                                closePicker()
                                            },
                                        shape = MaterialTheme.shapes.medium,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                category.parent
                                                    ?.takeIf { it.isNotBlank() }
                                                    ?.let { parent ->
                                                        Text(
                                                            parent,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                Text(
                                                    category.name,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = if (isSelected) {
                                                        FontWeight.SemiBold
                                                    } else {
                                                        FontWeight.Normal
                                                    }
                                                )
                                            }
                                            if (isSelected) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = "Selected",
                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { closePicker() }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun CaptureAccountPicker(
    accounts: List<AccountRow>,
    selected: AccountRow?,
    enabled: Boolean,
    onSelect: (String?) -> Unit
) {
    var isOpen by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(
            "Account",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { isOpen = true },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        selected?.name ?: "Choose an account",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        selected?.let { "${it.accountType} • ${it.currency}" }
                            ?: "Select where this money was received or spent.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose account")
            }
        }
    }

    if (isOpen) {
        AlertDialog(
            onDismissRequest = { isOpen = false },
            title = { Text("Select account") },
            text = {
                if (accounts.isEmpty()) {
                    Text("No active accounts are available. Add an account first.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(accounts, key = { it.id }) { account ->
                            val isSelected = selected?.id == account.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelect(account.id)
                                        isOpen = false
                                    },
                                shape = MaterialTheme.shapes.medium,
                                color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(account.name, style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            "${account.accountType} • ${account.currency}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { isOpen = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun CaptureMessage(text: String, isError: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large
    ) {
        Text(
            text,
            modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
