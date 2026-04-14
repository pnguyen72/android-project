package com.example.project.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.project.data.repo.AppRepository
import com.example.project.ui.home.HomeScreen
import com.example.project.ui.quiz.QuizScreen
import com.example.project.ui.stats.StatsScreen
import com.example.project.ui.sync.SyncScreen

data class Destination(val route: String, val label: String, val icon: @Composable () -> Unit)

val destinations = listOf(
    Destination(AppRoutes.HOME, "Home") {
        Icon(Icons.Filled.Home, null)
    },
    Destination(AppRoutes.STATS, "Stats") {
        Icon(Icons.Filled.BarChart, null)
    },
    Destination(AppRoutes.SYNC, "Sync") {
        Icon(Icons.Filled.Sync, null)
    },
)

@Composable
fun MainNavBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    NavigationBar {
        destinations.forEach {
            NavigationBarItem(
                selected = currentRoute == it.route,
                icon = it.icon,
                label = { Text(it.label) },
                onClick = {
                    navController.navigate(it.route) {
                        popUpTo(AppRoutes.HOME)
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}

@Composable
fun QuizNavBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val groupName = backStackEntry?.arguments?.getString("groupName").orEmpty()
    NavigationBar {
        NavigationBarItem(
            selected = false,
            icon = destinations.first().icon,
            label = { Text("Home") },
            onClick = navController::popBackStack
        )
        NavigationBarItem(
            selected = true,
            icon = { Icon(Icons.Filled.Quiz, null) },
            label = { Text(groupName) },
            onClick = { /* Already on the quiz screen, so do nothing on click */ },
        )
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    innerPadding: PaddingValues,
    repo: AppRepository,
) {
    NavHost(navController, startDestination = AppRoutes.HOME) {
        composable(route = AppRoutes.HOME) {
            HomeScreen(innerPadding, repo) {
                navController.navigate(
                    AppRoutes.quiz(it.id, it.name)
                )
            }
        }

        composable(
            route = AppRoutes.QUIZ,
            arguments = listOf(
                navArgument("groupId") { type = NavType.StringType },
                navArgument("groupName") { type = NavType.StringType },
            ),
        ) {
            val groupId = it.arguments?.getString("groupId")
            val groupName = it.arguments?.getString("groupName")
            if (groupId != null && groupName != null) {
                QuizScreen(innerPadding, groupId, groupName, repo) {
                    navController.popBackStack()
                }
            }
        }

        composable(route = AppRoutes.STATS) {
            StatsScreen(innerPadding, repo.local)
        }

        composable(route = AppRoutes.SYNC) {
            SyncScreen(innerPadding, repo.sync)
        }
    }
}
