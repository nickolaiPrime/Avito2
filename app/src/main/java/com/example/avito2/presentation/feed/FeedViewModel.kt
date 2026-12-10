
package com.example.avito2.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.avito2.domain.repository.AdsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.FlowPreview

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class FeedViewModel(
    private val repository: AdsRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val debounceSearchQuery = searchQuery
        .debounce(300)
        .onStart { emit(searchQuery.value) }
        .distinctUntilChanged()

    private val selectedCategory = MutableStateFlow<String?>(null)

    val ads = combine(
        debounceSearchQuery,
        selectedCategory
    ) { query, category ->
        query to category
    }.flatMapLatest { (query, category) ->
        repository.getAds(query, category)
    }.cachedIn(viewModelScope)

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateCategory(category: String?) {
        selectedCategory.value = category
    }
}
