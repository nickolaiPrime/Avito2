package com.example.avito2.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.avito2.data.mapper.toDomain
import com.example.avito2.data.paging.AdsPagingSource
import com.example.avito2.data.source.AdsDataSource
import com.example.avito2.domain.model.Ad
import com.example.avito2.domain.repository.AdsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val PAGE_SIZE = 20
private const val INITIAL_LOAD_SIZE = 60

class AdsRepositoryImpl(
    private val source: AdsDataSource
) : AdsRepository {

    override fun getAds(
        query: String,
        category: String?
    ): Flow<PagingData<Ad>> {

        return Pager(
            config = PagingConfig(
                pageSize = PAGE_SIZE,
                initialLoadSize = INITIAL_LOAD_SIZE,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                AdsPagingSource(
                    source = source,
                    query = query,
                    category = category,
                )
            }
        ).flow.map { pagingData ->
            pagingData.map { dto ->
                dto.toDomain()
            }
        }
    }

    override suspend fun getAdById(
        id: Long
    ): Ad? {
        return source.getAds().firstOrNull{it.id == id}?.toDomain()
    }
}