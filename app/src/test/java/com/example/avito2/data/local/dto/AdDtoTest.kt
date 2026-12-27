package com.example.avito2.data.local.dto

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test


class AdDtoTest {
    @Test
    fun deserializesSellerPhoneWhenPresent() {
        val json = """
    {
        "id": 1,
        "title": "iPhone 15",
        "description": "Отличное состояние",
        "price": 50000,
        "category": "Электроника",
        "imageUrls": [],
        "location": "Пермь",
        "createdAt": "2026-01-01",
        "sellerPhone": "+12025550100"
    }
        """.trimIndent()

        val result = Json.decodeFromString<AdDto>(json)
        assertEquals("+12025550100", result.sellerPhone)
    }

    @Test
    fun defaultsSellerPhoneToNullWhenMissing(){
        val json = """
    {
        "id": 1,
        "title": "iPhone 15",
        "description": "Отличное состояние",
        "price": 50000,
        "category": "Электроника",
        "imageUrls": [],
        "location": "Пермь",
        "createdAt": "2026-01-01"
    }
        """.trimIndent()

        val result = Json.decodeFromString<AdDto>(json)
        assertNull(result.sellerPhone)
    }
}