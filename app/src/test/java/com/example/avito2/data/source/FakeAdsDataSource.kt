package com.example.avito2.data.source

import com.example.avito2.data.local.dto.AdDto

class FakeAdsDataSource(
    private val ads: List<AdDto> = emptyList(),
    private val failure : Throwable? = null
) : AdsDataSource {
    override suspend fun getAds(): List<AdDto> {
        failure?.let { throw it }
        return ads
    }
}