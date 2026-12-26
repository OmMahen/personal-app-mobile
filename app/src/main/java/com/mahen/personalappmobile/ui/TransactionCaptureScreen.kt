package com.mahen.personalappmobile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.mahen.personalappmobile.data.CategoryRow

private val transactionTypeOptions = listOf(
    "expense" to "Expense",
    "income" to "Income",
    "transfer" to "Transfer",
    "investment" to "Investment"
)

@Composable
fun TransactionCaptureScreen(
    state: TransactionCaptureUiState,
    categories: List<CategoryRow>,
    onAnalyze: () -> Unit,
    onAmountChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onCategoryChange: (String?) -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Capture transaction", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Share a payment screenshot here. Text is extracted on this device; the image is not uploaded or saved.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (state.isProcessingImage) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator()
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Reading image", fontWeight = FontWeight.SemiBold)
                        Text("ML Kit is extracting text and line positions on-device.")
                    }
                }
            }
        }

        state.error?.let { CaptureMessage(it, isError = true) }

        state.ocrText?.let { ocrText ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("OCR complete", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${state.ocrLines.size} text lines · ${ocrText.length} characters",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                "On-device",
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    var showOcr by remember(state.sessionId) { mutableStateOf(false) }
                    TextButton(onClick = { showOcr = !showOcr }) {
                        Text(if (showOcr) "Hide extracted text" else "Preview extracted text and layout")
                    }
                    if (showOcr) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                ocrText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (state.ocrLines.isNotEmpty()) {
                                HorizontalDivider()
                                Text("Recognized lines", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                state.ocrLines.take(80).forEach { line ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(line.text, style = MaterialTheme.typography.bodySmall)
                                        val position = listOfNotNull(
                                            line.left?.let { "x $it" },
                                            line.top?.let { "y $it" },
                                            line.confidence?.let { "${(it * 100).toInt()}% confidence" }
                                        ).joinToString(" · ")
                                        if (position.isNotBlank()) {
                                            Text(
                                                position,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                if (state.ocrLines.size > 80) {
                                    Text("Showing the first 80 lines.", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    if (ocrText.length > 12_000) {
                        CaptureMessage(
                            "This image contains more than 12,000 characters. Share a cropped screenshot or a clearer single transaction.",
                            isError = true
                        )
                    }

                    Button(
                        onClick = onAnalyze,
                        enabled = !state.isAnalyzing && ocrText.length in 3..12_000,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (state.isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.height(18.dp).width(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Analyzing…")
                        } else {
                            Text("Analyze with AI")
                        }
                    }
                    Text(
                        "Only the extracted text is sent to your configured backend AI provider. No transaction is saved.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        state.analysis?.let { analysis ->
            val draft = analysis.draft
            val transaction = draft?.transaction
            val confidence = draft?.confidence
            val evidence = draft?.evidence
            val compatibleCategories = when (state.transactionType) {
                "income" -> categories.filter { it.categoryType == "income" }
                "expense" -> categories.filter { it.categoryType == "expense" }
                "investment" -> categories.filter { it.categoryType == "investment" }
                else -> emptyList()
            }
            val selectedCategory = compatibleCategories.firstOrNull { it.id == state.categoryId }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Review extracted transaction", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            listOfNotNull(analysis.provider, analysis.model).joinToString(" · ").ifBlank { "AI analysis" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text("Transaction type", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        transactionTypeOptions.forEach { (value, label) ->
                            FilterChip(
                                selected = state.transactionType == value,
                                onClick = { onTypeChange(value) },
                                label = { Text(label) }
                            )
                        }
                    }
                    ConfidenceHint(
                        "Type",
                        confidence?.transactionType,
                        missing = transaction?.transactionType.isNullOrBlank()
                    )

                    OutlinedTextField(
                        value = state.amount,
                        onValueChange = onAmountChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Amount (IDR)") },
                        placeholder = { Text("e.g. 45000") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        supportingText = {
                            ConfidenceHint("Amount", confidence?.amount, evidence?.amount, state.amount.isBlank())
                        }
                    )

                    OutlinedTextField(
                        value = state.transactionDate,
                        onValueChange = onDateChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Transaction date") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        supportingText = {
                            ConfidenceHint(
                                "Date",
                                confidence?.transactionDate,
                                evidence?.transactionDate,
                                state.transactionDate.isBlank()
                            )
                        }
                    )

                    OutlinedTextField(
                        value = state.description,
                        onValueChange = onDescriptionChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Description / merchant") },
                        singleLine = true,
                        supportingText = {
                            ConfidenceHint(
                                "Description",
                                confidence?.description,
                                evidence?.description,
                                state.description.isBlank()
                            )
                        }
                    )

                    if (state.transactionType == "transfer") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(
                                "Transfers do not use a category.",
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    } else {
                        CaptureCategoryPicker(
                            categories = compatibleCategories,
                            selected = selectedCategory,
                            onSelect = onCategoryChange
                        )
                        ConfidenceHint(
                            "Category",
                            confidence?.category,
                            missing = selectedCategory == null
                        )
                    }

                    if (!draft?.currency.isNullOrBlank()) {
                        Text(
                            "Currency detected: ${draft.currency}. The current transaction API stores IDR only.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (!draft?.warnings.isNullOrEmpty()) {
                        HorizontalDivider()
                        Text("Please review", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        draft.warnings.forEach { warning ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("•", color = MaterialTheme.colorScheme.error)
                                Text(warning, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            Text(
                "This is an editable draft only. Saving a transaction is not part of this step.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (state.ocrText == null && !state.isProcessingImage && state.error == null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("No image received", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Open a payment screenshot in Gallery or another app, tap Share, then choose Personal App.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CaptureCategoryPicker(
    categories: List<CategoryRow>,
    selected: CategoryRow?,
    onSelect: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selected?.let { category ->
                if (category.parent.isNullOrBlank()) category.name else "${category.parent} / ${category.name}"
            }.orEmpty(),
            onValueChange = {},
            modifier = Modifier.fillMaxWidth().clickable { expanded = true },
            label = { Text("Category") },
            placeholder = { Text("Choose category") },
            readOnly = true,
            singleLine = true
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(category.name)
                            category.parent?.takeIf { it.isNotBlank() }?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                    onClick = {
                        onSelect(category.id)
                        expanded = false
                    }
                )
            }
        }
    }
    if (categories.isEmpty()) {
        Text(
            "No active category matches this transaction type.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun ConfidenceHint(
    field: String,
    confidence: String?,
    evidence: String? = null,
    missing: Boolean = false
) {
    val isLow = confidence.equals("low", ignoreCase = true) || missing
    val isMedium = confidence.equals("medium", ignoreCase = true)
    val color = when {
        isLow -> MaterialTheme.colorScheme.error
        isMedium -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }
    val status = when {
        missing -> "Missing — enter or choose a value"
        isLow -> "Low confidence — verify this value"
        isMedium -> "Medium confidence — please verify"
        confidence.equals("high", ignoreCase = true) -> "High confidence"
        else -> "Review this value"
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            "$field · $status",
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
        evidence?.takeIf { it.isNotBlank() }?.let {
            Text(
                "Evidence: “$it”",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CaptureMessage(text: String, isError: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium
    ) {
        Text(
            text,
            modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
