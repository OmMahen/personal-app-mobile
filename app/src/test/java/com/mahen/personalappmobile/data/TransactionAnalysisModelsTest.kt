package com.mahen.personalappmobile.data

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class TransactionAnalysisModelsTest {
    @Test
    fun parsesTheBackendAnalysisEnvelopeAndActiveCategories() {
        val json = """
            {
              "provider": "google",
              "model": "gemini-3.5-flash-lite",
              "draft": {
                "transaction": {
                  "transaction_type": "expense",
                  "amount": 45000,
                  "transaction_date": "2026-12-25",
                  "description": "Indomaret",
                  "category_id": "123e4567-e89b-12d3-a456-426614174000"
                },
                "suggested_category": {
                  "id": "123e4567-e89b-12d3-a456-426614174000",
                  "name": "Groceries",
                  "category_type": "expense",
                  "parent": "Daily"
                },
                "currency": "IDR",
                "confidence": {
                  "transaction_type": "high",
                  "amount": "high",
                  "transaction_date": "medium",
                  "description": "high",
                  "category": "high"
                },
                "evidence": {
                  "amount": "Rp45.000",
                  "transaction_date": "25/12/2026",
                  "description": "Indomaret"
                },
                "warnings": []
              },
              "available_categories": [
                {
                  "id": "123e4567-e89b-12d3-a456-426614174000",
                  "name": "Groceries",
                  "category_type": "expense",
                  "parent": "Daily"
                }
              ]
            }
        """.trimIndent()

        val response = Gson().fromJson(json, TransactionAnalysisResponse::class.java)

        assertEquals("google", response.provider)
        assertEquals("gemini-3.5-flash-lite", response.model)
        assertNotNull(response.draft)
        assertEquals("expense", response.draft?.transaction?.transactionType)
        assertEquals(45000.0, response.draft?.transaction?.amount ?: 0.0, 0.0)
        assertEquals("IDR", response.draft?.currency)
        assertEquals("high", response.draft?.confidence?.amount)
        assertEquals("Rp45.000", response.draft?.evidence?.amount)
        assertEquals("123e4567-e89b-12d3-a456-426614174000", response.draft?.suggestedCategory?.id)
        assertEquals("Daily", response.availableCategories.single().parent)
    }
}
