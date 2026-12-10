package com.example.avito2.presentation.feed

import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()


    @Test
    fun searchDebouncesRapidInput() = runTest {
        val queryList = mutableListOf<Pair<String, String?>>()
        val repository = FakeAdsRepository(queryList = queryList)
        val viewModel = FeedViewModel(repository)

        backgroundScope.launch {
            viewModel.ads.collect {}
        }

        runCurrent()
        assertEquals(listOf("" to null), queryList)

        viewModel.updateSearchQuery("i")
        runCurrent()
        advanceTimeBy(100)
        assertEquals(listOf("" to null), queryList)

        viewModel.updateSearchQuery("ip")
        runCurrent()
        advanceTimeBy(100)
        assertEquals(listOf("" to null), queryList)

        viewModel.updateSearchQuery("iph")
        runCurrent()
        advanceTimeBy(100)
        assertEquals(listOf("" to null), queryList)

        viewModel.updateSearchQuery("iphone")
        runCurrent()
        assertEquals(listOf("" to null), queryList)

        advanceTimeBy(299)
        runCurrent()
        assertEquals(listOf("" to null), queryList)

        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf("" to null,"iphone" to null), queryList)
    }

    @Test
    fun categoryChangeIsNotDebounced() = runTest {
        val queryList = mutableListOf<Pair<String, String?>>()
        val repository = FakeAdsRepository(queryList = queryList)
        val viewModel = FeedViewModel(repository)

        backgroundScope.launch {
            viewModel.ads.collect {}
        }

        runCurrent()
        assertEquals(listOf("" to null), queryList)

        viewModel.updateSearchQuery("iphone")
        runCurrent()
        advanceTimeBy(100)
        assertEquals(listOf("" to null), queryList)

        viewModel.updateCategory("Авто")
        runCurrent()
        assertEquals(listOf("" to null, "" to "Авто"), queryList)

        advanceTimeBy(200)
        runCurrent()
        assertEquals(listOf("" to null, "" to "Авто", "iphone" to "Авто"), queryList)
    }
}