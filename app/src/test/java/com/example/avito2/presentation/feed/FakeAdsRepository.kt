package com.example.avito2.presentation.feed

import androidx.paging.PagingData
import com.example.avito2.domain.model.Ad
import com.example.avito2.domain.repository.AdsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeAdsRepository(private val queryList : MutableList<Pair<String,String?>>) : AdsRepository {
    override fun getAds(query: String, category: String?): Flow<PagingData<Ad>> {
        queryList.add(query to category)
        return flowOf(PagingData.empty<Ad>())
    }

    override suspend fun getAdById(id: Long): Ad? {
        TODO("Not yet implemented")
    }
}