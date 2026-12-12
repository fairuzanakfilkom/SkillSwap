
package com.filkom.skillswap.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.filkom.skillswap.data.repository.LearningSessionRepository
import com.filkom.skillswap.screens.ReviewFormScreen
import com.filkom.skillswap.ui.learning_session.LearningSessionDetailScreen
import com.filkom.skillswap.ui.learning_session.LearningSessionListScreen
import com.filkom.skillswap.ui.learning_session.LearningSessionViewModel
import com.filkom.skillswap.viewmodel.SkillReviewVM

object LearningSessionRoute {
    const val LIST = "learning_session/list"
    const val DETAIL = "learning_session/detail/{sessionId}"
    const val REVIEW = "learning_session/review/{sessionId}/{revieweeId}"

    fun detail(id: Long) = "learning_session/detail/$id"

    fun review(id: Long, revieweeId: String) =
        "learning_session/review/$id/$revieweeId"
}

fun NavGraphBuilder.learningSessionGraph(
    navController: NavHostController,
    repository: LearningSessionRepository,
    currentUserId: String
) {
    composable(LearningSessionRoute.LIST) {
        val vm: LearningSessionViewModel = viewModel(
            factory = LearningSessionViewModel.Factory(
                repository,
                currentUserId
            )
        )

        LearningSessionListScreen(vm) { id ->
            navController.navigate(LearningSessionRoute.detail(id))
        }
    }

    composable(
        route = LearningSessionRoute.DETAIL,
        arguments = listOf(
            navArgument("sessionId") {
                type = NavType.LongType
            }
        )
    ) { entry ->

        val parent = remember(entry) {
            navController.getBackStackEntry(LearningSessionRoute.LIST)
        }

        val vm: LearningSessionViewModel = viewModel(
            parent,
            factory = LearningSessionViewModel.Factory(
                repository,
                currentUserId
            )
        )

        LearningSessionDetailScreen(
            sessionId = entry.arguments?.getLong("sessionId") ?: 0L,
            viewModel = vm,
            onBack = {
                navController.popBackStack()
            },
            onReviewClick = { session ->
                val revieweeId =
                    if (currentUserId == session.teacherId) {
                        session.learnerId
                    } else {
                        session.teacherId
                    }

                navController.navigate(
                    LearningSessionRoute.review(
                        session.id,
                        revieweeId
                    )
                )
            }
        )
    }

    composable(
        route = LearningSessionRoute.REVIEW,
        arguments = listOf(
            navArgument("sessionId") {
                type = NavType.LongType
            },
            navArgument("revieweeId") {
                type = NavType.StringType
            }
        )
    ) { entry ->

        val sessionId = entry.arguments?.getLong("sessionId") ?: 0L
        val revieweeId = entry.arguments?.getString("revieweeId") ?: ""

        val reviewVM: SkillReviewVM = viewModel()

        val isSubmitting by reviewVM.isSubmitting.collectAsState()
        val errorMessage by reviewVM.errorMessage.collectAsState()

        ReviewFormScreen(
            learningSessionId = sessionId,
            reviewerId = currentUserId,
            revieweeId = revieweeId,
            isSubmitting = isSubmitting,
            errorMessage = errorMessage,
            onBack = {
                navController.popBackStack()
            },
            onSubmit = { rating, comment ->
                reviewVM.addReview(
                    learningSessionId = sessionId,
                    reviewerId = currentUserId,
                    revieweeId = revieweeId,
                    rating = rating,
                    comment = comment,
                    onSuccess = {
                        navController.popBackStack()
                    }
                )
            }
        )
    }
}
