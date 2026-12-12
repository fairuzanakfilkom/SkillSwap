
package com.filkom.skillswap.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument

import com.filkom.skillswap.screens.ExchangeRequestDetailScreen
import com.filkom.skillswap.screens.ExchangeRequestListScreen
import com.filkom.skillswap.screens.SkillDiscoveryScreen
import com.filkom.skillswap.screens.SkillOfferScreen
import com.filkom.skillswap.ui.learning_session.LearningSessionEntry
import com.filkom.skillswap.ui.schedule.ScheduleFormScreen
import com.filkom.skillswap.ui.schedule.ScheduleScreen
import com.filkom.skillswap.ui.schedule.ScheduleViewModel
import com.filkom.skillswap.ui.profile.ProfileScreen
import com.filkom.skillswap.viewmodel.ExchangeRequestViewModel

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val symbol: String
) {
    data object Home : BottomNavItem("home", "Home", "⌂")
    data object Discover : BottomNavItem("discover", "Discover", "⌕")
    data object Exchange : BottomNavItem("exchange", "Exchange", "⇄")
    data object Schedule : BottomNavItem("schedule", "Schedule", "▦")
    data object LearningSession : BottomNavItem("learning_session", "Sesi", "▤")
    data object Profile : BottomNavItem("profile", "Profile", "♙")
}

@Composable
fun MainNavigation(onLogoutClick: () -> Unit) {
    val navController = rememberNavController()

    val scheduleViewModel: ScheduleViewModel = viewModel()
    val exchangeRequestViewModel: ExchangeRequestViewModel = viewModel()

    val navigationItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Discover,
        BottomNavItem.Exchange,
        BottomNavItem.Schedule,
        BottomNavItem.LearningSession,
        BottomNavItem.Profile
    )

    val backStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry.value?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                navigationItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(
                                    navController.graph.findStartDestination().id
                                ) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Text(text = item.symbol)
                        },
                        label = {
                            Text(text = item.title)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(BottomNavItem.Home.route) {
                SkillOfferScreen(
                    onLogoutClick = onLogoutClick
                )
            }

            composable(BottomNavItem.Discover.route) {
                SkillDiscoveryScreen()
            }

            // DAFTAR EXCHANGE REQUEST
            composable(BottomNavItem.Exchange.route) {
                LaunchedEffect(Unit) {
                    exchangeRequestViewModel.loadRequests()
                }

                ExchangeRequestListScreen(
                    viewModel = exchangeRequestViewModel,
                    onOpenDetail = { id ->
                        navController.navigate("exchange_detail/$id")
                    }
                )
            }

            // DETAIL EXCHANGE REQUEST
            composable(
                route = "exchange_detail/{requestId}",
                arguments = listOf(
                    navArgument("requestId") {
                        type = NavType.LongType
                    }
                )
            ) { backStackEntry ->

                val requestId = backStackEntry.arguments
                    ?.getLong("requestId") ?: return@composable

                ExchangeRequestDetailScreen(
                    requestId = requestId,
                    viewModel = exchangeRequestViewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(BottomNavItem.Schedule.route) {
                ScheduleScreen(
                    viewModel = scheduleViewModel,
                    onAddSchedule = {
                        navController.navigate("schedule_form")
                    }
                )
            }

            composable("schedule_form") {
                ScheduleFormScreen(
                    viewModel = scheduleViewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(BottomNavItem.LearningSession.route) {
                LearningSessionEntry()
            }

            // PROFILE
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                    onLogoutClick = onLogoutClick
                )
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "$title Screen")
    }
}
