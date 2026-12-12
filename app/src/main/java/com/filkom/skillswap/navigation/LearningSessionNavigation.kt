package com.filkom.skillswap.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.filkom.skillswap.data.repository.LearningSessionRepository
import com.filkom.skillswap.ui.learning_session.LearningSessionDetailScreen
import com.filkom.skillswap.ui.learning_session.LearningSessionListScreen
import com.filkom.skillswap.ui.learning_session.LearningSessionViewModel

object LearningSessionRoute {
    const val LIST = "learning_session/list"
    const val DETAIL = "learning_session/detail/{sessionId}"
    fun detail(id: Long) = "learning_session/detail/$id"
}

/**
 * Daftarkan di NavGraph.kt utama:
 *   learningSessionGraph(navController, repository, currentUserId)
 */
fun NavGraphBuilder.learningSessionGraph(
    navController: NavHostController,
    repository: LearningSessionRepository,
    currentUserId: String
) {
    composable(LearningSessionRoute.LIST) {
        val vm: LearningSessionViewModel = viewModel(
            factory = LearningSessionViewModel.Factory(repository, currentUserId)
        )
        LearningSessionListScreen(vm) { id -> navController.navigate(LearningSessionRoute.detail(id)) }
    }
    composable(
        LearningSessionRoute.DETAIL,
        arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
    ) { entry ->
        // ViewModel dibagi dengan layar list lewat back stack entry
        val parent = remember(entry) { navController.getBackStackEntry(LearningSessionRoute.LIST) }
        val vm: LearningSessionViewModel = viewModel(
            parent,
            factory = LearningSessionViewModel.Factory(repository, currentUserId)
        )
        LearningSessionDetailScreen(
            sessionId = entry.arguments?.getLong("sessionId") ?: 0L,
            viewModel = vm,
            onBack = { navController.popBackStack() }
        )
    }
}
