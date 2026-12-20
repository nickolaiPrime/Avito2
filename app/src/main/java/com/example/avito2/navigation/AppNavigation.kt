package com.example.avito2.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.avito2.presentation.ad_details.AdDetailsScreen
import com.example.avito2.presentation.ad_details.AdDetailsViewModel
import com.example.avito2.presentation.feed.FeedScreen
import com.example.avito2.presentation.feed.FeedViewModel
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

@Serializable
data object FeedRoute

@Serializable
data class AdDetailsRoute(
    val adId: Long
)
@Composable
fun AppNavigation(){

    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = FeedRoute,
    ){
        composable<FeedRoute>{
            FeedScreen(viewModel = koinViewModel<FeedViewModel>(), onAdClick = { adId ->
                navController.navigate(AdDetailsRoute(adId))
            })
        }
        composable<AdDetailsRoute>{
            val viewModel = koinViewModel<AdDetailsViewModel>()
            val uiState = viewModel.uiState.collectAsStateWithLifecycle()
            AdDetailsScreen(uiState = uiState.value, onBackClick = {navController.popBackStack()}, onRetryClick = viewModel::retry)
        }
    }

}