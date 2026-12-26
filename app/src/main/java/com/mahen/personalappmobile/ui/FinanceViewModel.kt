package com.mahen.personalappmobile.ui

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
import com.mahen.personalappmobile.data.TransactionRow
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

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
    val payslipError: String? = null
)

class FinanceViewModel(
    private val repository: FinanceRepository = FinanceRepository()
) : ViewModel() {
    private val _state = MutableStateFlow(FinanceUiState())
    val state = _state.asStateFlow()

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

    private fun readableError(error: Throwable, forLogin: Boolean = false): String {
        return when (error) {
            is HttpException -> when (error.code()) {
                400 -> if (forLogin) "The app rejected the unlock request." else "The request was not valid."
                401 -> if (forLogin) "Incorrect password." else "Your session expired. Unlock the app again."
                403 -> "The server rejected this request."
                404 -> "The requested record could not be found."
                503 -> "The finance database is not available on the backend."
                else -> "The server returned an error (\${error.code()})."
            }
            is IOException -> "Could not reach the backend. Check that the Personal App server is running."
            else -> error.message?.takeIf { it.isNotBlank() } ?: "Something went wrong."
        }
    }
}
