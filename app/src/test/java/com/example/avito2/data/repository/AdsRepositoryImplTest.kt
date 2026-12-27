package com.example.avito2.data.repository

import com.example.avito2.data.local.dto.AdDto
import com.example.avito2.data.source.FakeAdsDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

private val ad1 = AdDto(
    id = 1,
    title = "ad1",
    description = "ad1",
    price = 1L,
    category = "ad1",
    imageUrls = emptyList(),
    location = "perm",
    createdAt = "2026-01-01",
    sellerPhone = "+12025550100"
)

private val ad2 = AdDto(
    id = 2,
    title = "ad2",
    description = "ad2",
    price = 1L,
    category = "ad2",
    imageUrls = emptyList(),
    location = "perm",
    createdAt = "2026-01-01",
    sellerPhone = "+12025550101"
)

private val ads = listOf(ad1, ad2)

class AdsRepositoryImplTest {
    @Test
    fun getAdByIdReturnsMatchingAd() = runTest {

        val fakeSource = FakeAdsDataSource(ads)

        val repository = AdsRepositoryImpl(fakeSource)
        val result = repository.getAdById(2L)

        assertEquals(2L, result?.id)
        assertEquals("ad2", result?.title)
        assertEquals("+12025550101", result?.sellerPhone)
    }

    @Test
    fun getAdByIdReturnsNullWhenAdNotFound() = runTest {

        val fakeSource = FakeAdsDataSource(ads)

        val repository = AdsRepositoryImpl(fakeSource)
        val result = repository.getAdById(99L)

        assertNull(result)
    }

    @Test
    fun getAdByIdReturnsNullWhenSourceIsEmpty() = runTest {

        val fakeSource = FakeAdsDataSource()
        val repository = AdsRepositoryImpl(fakeSource)

        val result = repository.getAdById(2L)

        assertNull(result)
    }

    @Test(expected = IOException::class)
    fun getAdByIdPropagatesSourceException() = runTest {

        val fakeSource = FakeAdsDataSource(failure = IOException("Test error"))
        val repository = AdsRepositoryImpl(fakeSource)

        repository.getAdById(2L)
    }
}