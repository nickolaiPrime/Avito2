package com.example.avito2.data.paging

import androidx.paging.PagingSource
import com.example.avito2.data.local.dto.AdDto
import com.example.avito2.data.source.AdsDataSource
import com.example.avito2.data.source.FakeAdsDataSource
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.Test

class AdsPagingSourceTest {
    @Test
    fun firstLoadReturnsCorrectPage() = runBlocking {
        val ads = (1..50).map{n ->
            AdDto(
                id = n.toLong(),
                title = "Объявление $n",
                description = "Описание $n",
                price = 1000L,
                category = "вещь",
                imageUrls = emptyList(),
                location = "Пермь",
                createdAt = "2026-01-01"
            )
        }

        val fakeSource = FakeAdsDataSource(ads = ads)

        val pagingSource = AdsPagingSource(
            source = fakeSource,
            query = "",
            category = null
        )

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page<Int, AdDto>

        assertEquals(20, page.data.size)
        assertEquals(1L, page.data.first().id)
        assertEquals(20L, page.data.last().id)

        assertNull(page.prevKey)
        assertEquals(20, page.nextKey)
    }


    @Test
    fun secondLoadReturnsNextPage() = runBlocking {

        val ads = (1..50).map { n ->
            AdDto(
                id = n.toLong(),
                title = "Объявление $n",
                description = "Описание $n",
                price = 1000L,
                category = "авто",
                imageUrls = emptyList(),
                location = "Пермь",
                createdAt = "2026-01-01"
            )
        }

        val fakeSource = FakeAdsDataSource(ads = ads)

        val pagingSource = AdsPagingSource(
            source = fakeSource,
            query = "",
            category = null
        )

        val result = pagingSource.load(
            PagingSource.LoadParams.Append(
                key = 20,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)

        val page = result as PagingSource.LoadResult.Page<Int, AdDto>

        assertEquals(20, page.data.size)
        assertEquals(21L, page.data.first().id)
        assertEquals(40L, page.data.last().id)

        assertEquals(0, page.prevKey)
        assertEquals(40, page.nextKey)
    }

    @Test
    fun prependReturnsPrevPage() = runBlocking {

        val ads = (1..50).map { n ->
            AdDto(
                id = n.toLong(),
                title = "Объявление $n",
                description = "Описание $n",
                price = 1000L,
                category = "авто",
                imageUrls = emptyList(),
                location = "Пермь",
                createdAt = "2026-01-01"
            )
        }
        val fakeSource = FakeAdsDataSource(ads = ads)
        val pagingSource = AdsPagingSource(
            source = fakeSource,
            query = "",
            category = null
        )

        val secondResult = pagingSource.load(
            PagingSource.LoadParams.Append(
                key =20,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )
        assertTrue(secondResult is PagingSource.LoadResult.Page)

        val secondPage = secondResult as PagingSource.LoadResult.Page<Int, AdDto>

        val previousKey = secondPage.prevKey ?: error("Previous key должен существовать")


        val result = pagingSource.load(
            PagingSource.LoadParams.Prepend(
                key = previousKey,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )


        assertTrue(result is PagingSource.LoadResult.Page)

        val page = result as PagingSource.LoadResult.Page<Int, AdDto>

        assertEquals(20, page.data.size)
        assertEquals(1L, page.data.first().id)
        assertEquals(20L, page.data.last().id)

        assertNull(page.prevKey)
        assertEquals(20, page.nextKey)
    }

    @Test
    fun searchFiltersAdsByTitle() = runBlocking {
        val ads = (1..10).map{n ->
            AdDto(
                id = n.toLong(),
                title = if(n%2==0) { "Iphone $n" } else { "Samsung" },
                description = "Телефон $n",
                price = 9999L,
                category = "Телефон",
                imageUrls = emptyList(),
                location = "Пермь",
                createdAt = "2026-01-01"
            )
        }

        val fakeSource = FakeAdsDataSource(ads = ads)
        val pagingSource = AdsPagingSource(
            source = fakeSource,
            query = "Iphone",
            category = null
        )

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page<Int, AdDto>

        page.data.forEach { assertTrue(it.title.contains("Iphone", true)) }
        assertEquals(5, page.data.size)
        assertNull(page.nextKey)
        assertNull(page.prevKey)
    }

    @Test
    fun filtersAdsByCategory() = runBlocking {
        val ads = (1..10).map{n ->
            AdDto(
                id = n.toLong(),
                title = "Объявление $n",
                description = "Описание $n",
                price = 9999L,
                category = if(n%2 == 0){"Авто"} else {"Телефон"},
                imageUrls = emptyList(),
                location = "Пермь",
                createdAt = "2026-01-01"
            )
        }

        val fakeSource = FakeAdsDataSource(ads = ads)
        val pagingSource = AdsPagingSource(
            source = fakeSource,
            query = "",
            category = "Авто"
        )

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page<Int, AdDto>

        page.data.forEach { assertEquals("Авто", it.category) }
        assertEquals(5, page.data.size)
        assertNull(page.nextKey)
        assertNull(page.prevKey)
    }

    @Test
    fun emptyResultReturnsEmptyPage() = runBlocking {
        val fakeSource = FakeAdsDataSource()
        val pagingSource = AdsPagingSource(
            source = fakeSource,
            query = "",
            category = null
        )

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page<Int, AdDto>

        assertTrue(page.data.isEmpty())
        assertNull(page.nextKey)
        assertNull(page.prevKey)
    }

    @Test
    fun loadReturnsErrorWhenSourceFails() = runBlocking {
        val fakeSource = object : AdsDataSource{
            override suspend fun getAds(): List<AdDto> {
                throw IllegalStateException("Ошибка тестового источника")
            }
        }

        val pagingSource = AdsPagingSource(
            source = fakeSource,
            query = "",
            category = null
        )

        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 20,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Error)
        val error = result as PagingSource.LoadResult.Error<Int, AdDto>
        assertTrue(error.throwable is IllegalStateException)
    }

}