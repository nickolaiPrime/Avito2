package com.example.avito2.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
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
        composable<AdDetailsRoute>{ backStackEntry ->
            val route = backStackEntry.toRoute<AdDetailsRoute>()
            val adId = route.adId
            Text("Объявление №$adId")
        }
    }

}