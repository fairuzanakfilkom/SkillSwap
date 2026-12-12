package com.filkom.skillswap.navigation


import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.filkom.skillswap.screens.ExchangeRequestDetailScreen
import com.filkom.skillswap.screens.ExchangeRequestListScreen
import com.filkom.skillswap.viewmodel.ExchangeRequestViewModel


object ExchangeRequestRoutes {
    const val GRAPH = "exchange_request_graph"
    const val LIST = "exchange_request_list"
    const val DETAIL = "exchange_request_detail/{requestId}"

    fun detail(requestId: Long) = "exchange_request_detail/$requestId"
}

/**
 * Pasang di NavHost:
 *
 *   NavHost(navController, startDestination = "...") {
 *       exchangeRequestGraph(navController)
 *   }
 *
 * Lalu buka fitur ini dengan navController.navigate(ExchangeRequestRoutes.GRAPH).
 * ViewModel dipakai bersama oleh halaman daftar & detail (scope: nested graph).
 */
fun NavGraphBuilder.exchangeRequestGraph(navController: NavHostController) {
    navigation(
        startDestination = ExchangeRequestRoutes.LIST,
        route = ExchangeRequestRoutes.GRAPH
    ) {
        composable(ExchangeRequestRoutes.LIST) { entry ->
            val viewModel = sharedViewModel(navController, entry)
            ExchangeRequestListScreen(
                viewModel = viewModel,
                onOpenDetail = { id -> navController.navigate(ExchangeRequestRoutes.detail(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = ExchangeRequestRoutes.DETAIL,
            arguments = listOf(navArgument("requestId") { type = NavType.LongType })
        ) { entry ->
            val viewModel = sharedViewModel(navController, entry)
            val requestId = entry.arguments?.getLong("requestId") ?: return@composable
            ExchangeRequestDetailScreen(
                requestId = requestId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun sharedViewModel(
    navController: NavHostController,
    entry: NavBackStackEntry
): ExchangeRequestViewModel {
    val parentEntry = remember(entry) {
        navController.getBackStackEntry(ExchangeRequestRoutes.GRAPH)
    }
    return viewModel(parentEntry)
}
