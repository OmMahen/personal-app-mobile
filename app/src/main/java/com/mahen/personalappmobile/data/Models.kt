package com.mahen.personalappmobile.data

import com.google.gson.annotations.SerializedName

data class ApiEnvelope<T>(
    val data: T? = null,
    val meta: ApiMeta? = null
)

data class ApiMeta(
    val pagination: PaginationMeta? = null
)

data class PaginationMeta(
    val limit: Int = 0,
    val offset: Int = 0,
    val total: Int = 0
)

data class UnlockRequest(val password: String)

data class UnlockResponse(val success: Boolean = false)

data class ApiErrorEnvelope(
    val error: ApiError? = null,
    val message: String? = null
)

data class ApiError(
    val code: String? = null,
    val message: String? = null
)

data class OverviewData(
    val accounts: List<AccountRow> = emptyList(),
    val months: List<MonthRow> = emptyList()
)

data class AccountRow(
    val id: String,
    val name: String,
    @SerializedName("account_type") val accountType: String,
    val currency: String = "IDR",
    @SerializedName("is_active") val isActive: Boolean = true,
    val balance: String? = null,
    @SerializedName("snapshot_date") val snapshotDate: String? = null,
    @SerializedName("annual_interest_rate") val annualInterestRate: String? = null
)

data class AccountSnapshotRow(
    @SerializedName("account_id") val accountId: String,
    @SerializedName("snapshot_date") val snapshotDate: String,
    val balance: String
)

data class MonthRow(
    val month: String,
    val income: String,
    val expense: String
)

data class TransactionRow(
    val id: String,
    @SerializedName("transaction_date") val transactionDate: String,
    @SerializedName("transaction_type") val transactionType: String,
    val description: String? = null,
    val category: String? = null,
    val amount: String,
    @SerializedName("account_id") val accountId: String? = null,
    @SerializedName("account_name") val accountName: String? = null
)

data class CategoryRow(
    val id: String,
    val name: String,
    @SerializedName("category_type") val categoryType: String,
    val parent: String? = null
)

data class PayslipRow(
    val id: String,
    @SerializedName("payroll_code") val payrollCode: String? = null,
    val period: String,
    val type: String,
    val net: String,
    @SerializedName("total_allowance") val totalAllowance: String,
    @SerializedName("total_deduction") val totalDeduction: String,
    @SerializedName("transaction_id") val transactionId: String? = null
)

data class PayslipDetailResponse(
    val payslip: PayslipDetail? = null,
    val items: List<PayslipItem> = emptyList()
)

data class PayslipDetail(
    val id: String,
    @SerializedName("payroll_code") val payrollCode: String? = null,
    val period: String,
    val type: String,
    val net: String,
    @SerializedName("transaction_id") val transactionId: String? = null
)

data class PayslipItem(
    val id: String,
    val category: String,
    val name: String,
    val amount: String
)

data class TransactionCreateRequest(
    @SerializedName("category_id") val categoryId: String?,
    @SerializedName("transaction_type") val transactionType: String,
    val amount: String,
    @SerializedName("transaction_date") val transactionDate: String,
    val description: String?,
    @SerializedName("account_id") val accountId: String? = null
)

data class TransactionCreateResponse(
    val id: String
)
data class TransactionAnalysisRequest(
    @SerializedName("ocr_text") val ocrText: String
)

data class TransactionAnalysisResponse(
    val provider: String? = null,
    val model: String? = null,
    val draft: TransactionAnalysisDraftResponse? = null,
    @SerializedName("available_categories") val availableCategories: List<CategoryRow> = emptyList()
)

data class TransactionAnalysisDraftResponse(
    val transaction: TransactionAnalysisTransaction? = null,
    @SerializedName("suggested_category") val suggestedCategory: CategoryRow? = null,
    val currency: String? = null,
    val confidence: TransactionAnalysisConfidence? = null,
    val evidence: TransactionAnalysisEvidence? = null,
    val warnings: List<String> = emptyList()
)

data class TransactionAnalysisTransaction(
    @SerializedName("transaction_type") val transactionType: String? = null,
    val amount: Double? = null,
    @SerializedName("transaction_date") val transactionDate: String? = null,
    val description: String? = null,
    @SerializedName("category_id") val categoryId: String? = null
)

data class TransactionAnalysisConfidence(
    @SerializedName("transaction_type") val transactionType: String? = null,
    val amount: String? = null,
    @SerializedName("transaction_date") val transactionDate: String? = null,
    val description: String? = null,
    val category: String? = null
)

data class TransactionAnalysisEvidence(
    val amount: String? = null,
    @SerializedName("transaction_date") val transactionDate: String? = null,
    val description: String? = null
)
