package com.example.avito2.di

import com.example.avito2.data.local.JsonAdsDataSource
import com.example.avito2.data.repository.AdsRepositoryImpl
import com.example.avito2.data.source.AdsDataSource
import com.example.avito2.domain.repository.AdsRepository
import com.example.avito2.presentation.ad_details.AdDetailsViewModel
import com.example.avito2.presentation.feed.FeedViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<AdsDataSource> { JsonAdsDataSource(androidContext()) }
    single<AdsRepository>{ AdsRepositoryImpl(get()) }
    viewModel{ FeedViewModel(get()) }
    viewModel { AdDetailsViewModel(get(), get()) }
}