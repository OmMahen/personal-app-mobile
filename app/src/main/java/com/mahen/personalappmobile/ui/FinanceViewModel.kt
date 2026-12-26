package com.mahen.personalappmobile.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahen.personalappmobile.data.AccountRow
import com.mahen.personalappmobile.data.AccountSnapshotRow
import com.mahen.personalappmobile.data.CategoryRow
import com.mahen.personalappmobile.data.FinanceRepository
import com.mahen.personalappmobile.data.MonthRow
import com.mahen.personalappmobile.data.OverviewData
import com.mahen.personalappmobile.data.PaginationMeta
import com.mahen.personalappmobile.data.PayslipDetailResponse
import com.mahen.personalappmobile.data.PayslipRow
import com.mahen.personalappmobile.data.RecognizedOcrLine
import com.mahen.personalappmobile.data.TransactionAnalysisResponse
import com.mahen.personalappmobile.data.TransactionOcrProcessor
import com.mahen.personalappmobile.data.TransactionRow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class TransactionCaptureUiState(
    val sessionId: Int = 0,
    val isProcessingImage: Boolean = false,
    val isAnalyzing: Boolean = false,
    val error: String? = null,
    val ocrText: String? = null,
    val ocrLines: List<RecognizedOcrLine> = emptyList(),
    val analysis: TransactionAnalysisResponse? = null,
    val amount: String = "",
    val transactionDate: String = "",
    val description: String = "",
    val transactionType: String = "expense",
    val categoryId: String? = null
)

data class FinanceUiState(
    val isUnlocked: Boolean = false,
    val isBusy: Boolean = false,
    val isLoading: Boolean = false,
    val isTransactionsLoading: Boolean = false,
    val loginError: String? = null,
    val dataError: String? = null,
    val overviewAccounts: List<AccountRow> = emptyList(),
    val months: List<MonthRow> = emptyList(),
    val accounts: List<AccountRow> = emptyList(),
    val snapshots: List<AccountSnapshotRow> = emptyList(),
    val transactions: List<TransactionRow> = emptyList(),
    val transactionPagination: PaginationMeta? = null,
    val transactionOffset: Int = 0,
    val categories: List<CategoryRow> = emptyList(),
    val payroll: List<PayslipRow> = emptyList(),
    val payrollPagination: PaginationMeta? = null,
    val selectedPayslip: PayslipDetailResponse? = null,
    val isPayslipLoading: Boolean = false,
    val payslipError: String? = null,
    val transactionCapture: TransactionCaptureUiState = TransactionCaptureUiState()
)

class FinanceViewModel(
    private val repository: FinanceRepository = FinanceRepository()
) : ViewModel() {
    private val _state = MutableStateFlow(FinanceUiState())
    val state = _state.asStateFlow()
    private var nextCaptureSessionId = 0

    fun unlock(password: String) {
        if (password.isBlank()) {
            _state.update { it.copy(loginError = "Enter your app password.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true, loginError = null) }
            try {
                repository.unlock(password)
                _state.update { it.copy(isUnlocked = true, isBusy = false, loginError = null) }
                loadAll()
            } catch (error: Throwable) {
                repository.clearSession()
                _state.update {
                    it.copy(
                        isBusy = false,
                        isUnlocked = false,
                        loginError = readableError(error, forLogin = true)
                    )
                }
            }
        }
    }

    fun lock() {
        viewModelScope.launch {
            try {
                repository.lock()
            } catch (_: Throwable) {
                // Always discard the local session, even when the network is unavailable.
            } finally {
                repository.clearSession()
                _state.value = FinanceUiState()
            }
        }
    }

    fun refresh() {
        if (_state.value.isUnlocked) {
            viewModelScope.launch { loadAll() }
        }
    }

    fun processSharedImage(context: Context, imageUri: Uri) {
        if (!_state.value.isUnlocked) return

        val sessionId = ++nextCaptureSessionId
        _state.update {
            it.copy(
                transactionCapture = TransactionCaptureUiState(
                    sessionId = sessionId,
                    isProcessingImage = true
                )
            )
        }

        viewModelScope.launch {
            try {
                val result = TransactionOcrProcessor().recognize(context, imageUri)
                _state.update { current ->
                    current.copy(
                        transactionCapture = current.transactionCapture.copy(
                            isProcessingImage = false,
                            error = if (result.text.isBlank()) {
                                "No readable text was found. Try a clearer screenshot."
                            } else {
                                null
                            },
                            ocrText = result.text.takeIf { it.isNotBlank() },
                            ocrLines = result.lines
                        )
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                _state.update { current ->
                    current.copy(
                        transactionCapture = current.transactionCapture.copy(
                            isProcessingImage = false,
                            error = readableOcrError(error),
                            ocrText = null,
                            ocrLines = emptyList()
                        )
                    )
                }
            }
        }
    }

    fun analyzeTransactionCapture() {
        val text = _state.value.transactionCapture.ocrText?.trim().orEmpty()
        if (text.length < 3 || !_state.value.isUnlocked) return

        viewModelScope.launch {
            _state.update {
                it.copy(
                    transactionCapture = it.transactionCapture.copy(
                        isAnalyzing = true,
                        error = null
                    )
                )
            }
            try {
                val response = repository.analyzeTransaction(text)
                val transaction = response.draft?.transaction
                val initialCategoryId =
                    transaction?.categoryId ?: response.draft?.suggestedCategory?.id
                _state.update { current ->
                    current.copy(
                        transactionCapture = current.transactionCapture.copy(
                            isAnalyzing = false,
                            error = null,
                            analysis = response,
                            amount = transaction?.amount?.let(::formatAmount).orEmpty(),
                            transactionDate = transaction?.transactionDate.orEmpty(),
                            description = transaction?.description.orEmpty(),
                            transactionType = transaction?.transactionType
                                ?.takeIf { type -> type in TRANSACTION_TYPES }
                                ?: "expense",
                            categoryId = initialCategoryId
                        )
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                handleSessionError(error)
                _state.update { current ->
                    current.copy(
                        transactionCapture = current.transactionCapture.copy(
                            isAnalyzing = false,
                            error = readableCaptureError(error)
                        )
                    )
                }
            }
        }
    }

    fun updateCaptureAmount(value: String) {
        _state.update { it.copy(transactionCapture = it.transactionCapture.copy(amount = value)) }
    }

    fun updateCaptureDate(value: String) {
        _state.update { it.copy(transactionCapture = it.transactionCapture.copy(transactionDate = value)) }
    }

    fun updateCaptureDescription(value: String) {
        _state.update { it.copy(transactionCapture = it.transactionCapture.copy(description = value)) }
    }

    fun updateCaptureType(value: String) {
        if (value !in TRANSACTION_TYPES) return
        _state.update { current ->
            val capture = current.transactionCapture
            val categories = capture.analysis?.availableCategories?.takeIf { it.isNotEmpty() }
                ?: current.categories
            val currentCategory = categories.firstOrNull { it.id == capture.categoryId }
            val keepCategory = value != "transfer" && currentCategory?.categoryType == value
            current.copy(
                transactionCapture = capture.copy(
                    transactionType = value,
                    categoryId = if (keepCategory) capture.categoryId else null
                )
            )
        }
    }

    fun updateCaptureCategory(value: String?) {
        _state.update {
            it.copy(transactionCapture = it.transactionCapture.copy(categoryId = value))
        }
    }

    fun clearTransactionCapture() {
        _state.update { it.copy(transactionCapture = TransactionCaptureUiState()) }
    }

    private suspend fun loadAll() {
        _state.update { it.copy(isLoading = true, dataError = null) }
        try {
            val loaded = coroutineScope {
                val overview = async { repository.overview() }
                val accounts = async { repository.accounts() }
                val history = async { repository.accountHistory() }
                val transactions = async { repository.transactions(25, 0, null, null, null) }
                val categories = async { repository.categories() }
                val payroll = async { repository.payroll() }
                listOf(
                    overview.await(),
                    accounts.await(),
                    history.await(),
                    transactions.await(),
                    categories.await(),
                    payroll.await()
                )
            }
            val overview = loaded[0] as OverviewData
            @Suppress("UNCHECKED_CAST")
            val accounts = loaded[1] as List<AccountRow>
            @Suppress("UNCHECKED_CAST")
            val history = loaded[2] as List<AccountSnapshotRow>
            @Suppress("UNCHECKED_CAST")
            val transactions = loaded[3] as Pair<List<TransactionRow>, PaginationMeta?>
            @Suppress("UNCHECKED_CAST")
            val categories = loaded[4] as List<CategoryRow>
            @Suppress("UNCHECKED_CAST")
            val payroll = loaded[5] as Pair<List<PayslipRow>, PaginationMeta?>

            _state.update {
                it.copy(
                    isLoading = false,
                    dataError = null,
                    overviewAccounts = overview.accounts,
                    months = overview.months,
                    accounts = accounts,
                    snapshots = history,
                    transactions = transactions.first,
                    transactionPagination = transactions.second,
                    transactionOffset = 0,
                    categories = categories,
                    payroll = payroll.first,
                    payrollPagination = payroll.second
                )
            }
        } catch (error: Throwable) {
            handleSessionError(error)
            _state.update {
                it.copy(
                    isLoading = false,
                    dataError = readableError(error)
                )
            }
        }
    }

    fun loadTransactions(
        offset: Int = 0,
        type: String? = null,
        category: String? = null,
        query: String? = null
    ) {
        if (!_state.value.isUnlocked) return
        viewModelScope.launch {
            _state.update { it.copy(isTransactionsLoading = true, dataError = null) }
            try {
                val result = repository.transactions(25, offset, type, category, query)
                _state.update {
                    it.copy(
                        isTransactionsLoading = false,
                        transactions = result.first,
                        transactionPagination = result.second,
                        transactionOffset = offset
                    )
                }
            } catch (error: Throwable) {
                handleSessionError(error)
                _state.update {
                    it.copy(
                        isTransactionsLoading = false,
                        dataError = readableError(error)
                    )
                }
            }
        }
    }

    fun loadPayslip(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(isPayslipLoading = true, payslipError = null, selectedPayslip = null) }
            try {
                val detail = repository.payslip(id)
                _state.update {
                    it.copy(isPayslipLoading = false, selectedPayslip = detail, payslipError = null)
                }
            } catch (error: Throwable) {
                handleSessionError(error)
                _state.update {
                    it.copy(isPayslipLoading = false, payslipError = readableError(error))
                }
            }
        }
    }

    private fun handleSessionError(error: Throwable) {
        if (error is HttpException && error.code() == 401) {
            repository.clearSession()
            _state.update {
                it.copy(
                    isUnlocked = false,
                    loginError = "Your session expired. Unlock the app again."
                )
            }
        }
    }

    private fun readableOcrError(error: Throwable): String = when (error) {
        is IOException -> error.message ?: "Could not read the shared image."
        else -> error.message?.takeIf { it.isNotBlank() }
            ?: "Could not read this image. Try sharing it again."
    }

    private fun readableCaptureError(error: Throwable): String = when (error) {
        is HttpException -> when (error.code()) {
            400 -> "The server could not analyze this OCR text. Check the extracted text and try again."
            401 -> "Your app session expired. Unlock the app and try again."
            403 -> "The server rejected this request. Check that the backend is running on the configured address."
            503 -> "The AI service is unavailable. Check the backend provider and API key, then retry."
            else -> "The backend returned an error (${error.code()})."
        }
        is IOException -> "Could not reach the backend. Check that it is running on localhost:3000."
        else -> error.message?.takeIf { it.isNotBlank() } ?: "AI analysis failed. Please retry."
    }

    private fun readableError(error: Throwable, forLogin: Boolean = false): String {
        return when (error) {
            is HttpException -> when (error.code()) {
                400 -> if (forLogin) "The app rejected the unlock request." else "The request was not valid."
                401 -> if (forLogin) "Incorrect password." else "Your session expired. Unlock the app again."
                403 -> "The server rejected this request."
                404 -> "The requested record could not be found."
                503 -> "The finance database is not available on the backend."
                else -> "The server returned an error (${error.code()})."
            }
            is IOException -> "Could not reach the backend. Check that the Personal App server is running."
            else -> error.message?.takeIf { it.isNotBlank() } ?: "Something went wrong."
        }
    }

    private fun formatAmount(value: Double): String =
        value.toBigDecimal().stripTrailingZeros().toPlainString()

    private companion object {
        val TRANSACTION_TYPES = setOf("expense", "income", "transfer", "investment")
    }
}
