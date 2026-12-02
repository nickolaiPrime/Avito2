package com.example.avito2.data.source

import com.example.avito2.data.local.dto.AdDto

interface AdsDataSource {
    suspend fun getAds() : List<AdDto>
}