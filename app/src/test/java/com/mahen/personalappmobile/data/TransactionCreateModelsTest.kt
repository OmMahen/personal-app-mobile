package com.mahen.personalappmobile.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionCreateModelsTest {
    @Test
    fun serializesExpensePayloadWithBackendFieldNames() {
        val request = TransactionCreateRequest(
            categoryId = "123e4567-e89b-12d3-a456-426614174000",
            transactionType = "expense",
            amount = "45000",
            transactionDate = "2026-12-26",
            description = "Indomaret",
            accountId = "123e4567-e89b-12d3-a456-426614174001"
        )

        val json = Gson().toJson(request)
        val payload = Gson().fromJson(json, com.google.gson.JsonObject::class.java)

        assertEquals("expense", payload.get("transaction_type").asString)
        assertEquals("45000", payload.get("amount").asString)
        assertEquals("2026-12-26", payload.get("transaction_date").asString)
        assertEquals("Indomaret", payload.get("description").asString)
        assertEquals(
            "123e4567-e89b-12d3-a456-426614174000",
            payload.get("category_id").asString
        )
        assertEquals(
            "123e4567-e89b-12d3-a456-426614174001",
            payload.get("account_id").asString
        )
    }

    @Test
    fun transferPayloadOmitsCategoryAndCreateResponseParses() {
        val request = TransactionCreateRequest(
            categoryId = null,
            transactionType = "transfer",
            amount = "100000",
            transactionDate = "2026-12-26",
            description = "Wallet transfer"
        )
        val payload = Gson().fromJson(
            Gson().toJson(request),
            com.google.gson.JsonObject::class.java
        )

        assertFalse(payload.has("category_id"))
        assertFalse(payload.has("account_id"))

        val type = object : TypeToken<ApiEnvelope<TransactionCreateResponse>>() {}.type
        val response = Gson().fromJson<ApiEnvelope<TransactionCreateResponse>>(
            """{"data":{"id":"123e4567-e89b-12d3-a456-426614174000"},"meta":{"idempotency_replay":false}}""",
            type
        )
        assertTrue(response.data?.id?.isNotBlank() == true)
        assertEquals("123e4567-e89b-12d3-a456-426614174000", response.data?.id)
    }
}
