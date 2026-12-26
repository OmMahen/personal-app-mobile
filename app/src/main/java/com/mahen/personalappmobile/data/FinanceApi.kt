package com.mahen.personalappmobile.data

import com.mahen.personalappmobile.BuildConfig
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface FinanceApi {
    @POST("api/lock/unlock")
    suspend fun unlock(@Body request: UnlockRequest): UnlockResponse

    @POST("api/lock")
    suspend fun lock(): UnlockResponse

    @GET("api/finance/overview")
    suspend fun overview(): ApiEnvelope<OverviewData>

    @GET("api/finance/accounts")
    suspend fun accounts(@Query("active") active: Boolean? = null): ApiEnvelope<List<AccountRow>>

    @GET("api/finance/accounts/history")
    suspend fun accountHistory(): ApiEnvelope<List<AccountSnapshotRow>>

    @GET("api/finance/transactions")
    suspend fun transactions(
        @Query("limit") limit: Int = 25,
        @Query("offset") offset: Int = 0,
        @Query("type") type: String? = null,
        @Query("category") category: String? = null,
        @Query("q") query: String? = null
    ): ApiEnvelope<List<TransactionRow>>

    @GET("api/finance/categories")
    suspend fun categories(): ApiEnvelope<List<CategoryRow>>

    @GET("api/finance/payroll")
    suspend fun payroll(
        @Query("limit") limit: Int = 100,
        @Query("offset") offset: Int = 0
    ): ApiEnvelope<List<PayslipRow>>

    @GET("api/finance/payroll/{id}")
    suspend fun payslip(@Path("id") id: String): ApiEnvelope<PayslipDetailResponse>

    @POST("api/finance/transactions")
    suspend fun createTransaction(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: TransactionCreateRequest
    ): ApiEnvelope<TransactionCreateResponse>
    @POST("api/finance/transaction-capture/analyze")
    suspend fun analyzeTransaction(@Body request: TransactionAnalysisRequest): ApiEnvelope<TransactionAnalysisResponse>


}

/**
 * Session cookies are intentionally memory-only.
 * The app password and the HttpOnly app-lock cookie are never written to disk.
 */
class MemorySessionCookieJar : CookieJar {
    private val lock = Any()
    private val storedCookies = mutableListOf<Cookie>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        synchronized(lock) {
            cookies.forEach { incoming ->
                storedCookies.removeAll { existing ->
                    existing.name == incoming.name &&
                        existing.domain == incoming.domain &&
                        existing.path == incoming.path
                }
                if (!incoming.expiresAt.let { it <= System.currentTimeMillis() }) {
                    storedCookies.add(incoming)
                }
            }
            storedCookies.removeAll { it.expiresAt <= System.currentTimeMillis() }
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        synchronized(lock) {
            storedCookies.removeAll { it.expiresAt <= System.currentTimeMillis() }
            return storedCookies.filter { it.matches(url) }
        }
    }

    fun clear() {
        synchronized(lock) {
            storedCookies.clear()
        }
    }
}

object ApiContainer {
    val cookieJar = MemorySessionCookieJar()

    val api: FinanceApi by lazy {
        val client = OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FinanceApi::class.java)
    }
}

class FinanceRepository(
    private val api: FinanceApi = ApiContainer.api
) {
    suspend fun unlock(password: String) {
        val result = api.unlock(UnlockRequest(password))
        check(result.success) { "The app could not create a session." }
    }

    suspend fun lock() {
        api.lock()
    }

    suspend fun overview() = api.overview().data
        ?: error("The server returned an empty overview response.")

    suspend fun accounts() = api.accounts().data
        ?: error("The server returned an empty accounts response.")

    suspend fun accountHistory() = api.accountHistory().data
        ?: error("The server returned an empty account history response.")

    suspend fun transactions(
        limit: Int,
        offset: Int,
        type: String?,
        category: String?,
        query: String?
    ): Pair<List<TransactionRow>, PaginationMeta?> {
        val response = api.transactions(limit, offset, type, category, query)
        return (response.data ?: emptyList()) to response.meta?.pagination
    }

    suspend fun categories() = api.categories().data
        ?: error("The server returned an empty categories response.")

    suspend fun payroll(): Pair<List<PayslipRow>, PaginationMeta?> {
        val response = api.payroll(limit = 100, offset = 0)
        return (response.data ?: emptyList()) to response.meta?.pagination
    }

    suspend fun payslip(id: String) = api.payslip(id).data
        ?: error("The server returned an empty payslip response.")

    suspend fun createTransaction(
        idempotencyKey: String,
        request: TransactionCreateRequest
    ): TransactionCreateResponse =
        api.createTransaction(idempotencyKey, request).data
            ?: error("The server returned an empty transaction response.")
    suspend fun analyzeTransaction(ocrText: String): TransactionAnalysisResponse =
        api.analyzeTransaction(TransactionAnalysisRequest(ocrText)).data
            ?: error("The server returned an empty transaction analysis response.")

    fun clearSession() = ApiContainer.cookieJar.clear()
}
