package com.filkom.skillswap.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.filkom.skillswap.ui.skill_discovery.*

@Composable
fun SkillSwapNavGraph() {
    val nav = rememberNavController()
    // satu ViewModel dibagi ke ketiga screen
    val vm: SkillDiscoveryViewModel = viewModel()

    NavHost(navController = nav, startDestination = "categories") {
        composable("categories") {
            CategoryListScreen(vm) { id -> nav.navigate("search/$id") }
        }
        composable("search/{categoryId}") { entry ->
            val id = entry.arguments?.getString("categoryId")
            SearchResultScreen(
                vm = vm,
                categoryId = id,
                onOfferClick = { offerId -> nav.navigate("offer/$offerId") },
                onBack = { nav.popBackStack() }
            )
        }
        composable("offer/{offerId}") { entry ->
            val offerId = entry.arguments?.getString("offerId") ?: ""
            OfferDetailScreen(vm, offerId) { nav.popBackStack() }
        }
    }
}