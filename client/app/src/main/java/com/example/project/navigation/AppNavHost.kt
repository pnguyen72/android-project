package com.example.project.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

data class BottomDestination(val route: String, val label: String)

@Composable
fun BottomNavBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar {
        listOf(
            BottomDestination(AppRoutes.HOME, "Home"),
            BottomDestination(AppRoutes.STATS, "Stats"),
            BottomDestination(AppRoutes.SYNC, "Sync"),
        ).forEach {
            NavigationBarItem(
                selected = currentRoute == it.route,
                icon = { Text("") },
                label = { Text(it.label) },
                onClick = {
                    navController.navigate(it.route) {
                        popUpTo(AppRoutes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}

@Composable
fun QuizBottomNavBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val groupName = backStackEntry?.arguments?.getString("groupName").orEmpty()
    NavigationBar {
        NavigationBarItem(
            selected = false,
            icon = { Text("") },
            label = { Text("Home") },
            onClick = {
                navController.navigate(AppRoutes.HOME) {
                    popUpTo(AppRoutes.HOME)
                }
            },
        )
        NavigationBarItem(
            selected = true,
            icon = { Text("") },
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
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId")
            val groupName = backStackEntry.arguments?.getString("groupName")
            if (groupId == null || groupName == null) {
                LaunchedEffect(Unit) { navController.popBackStack() }
                return@composable
            }
            QuizScreen(innerPadding, groupId, groupName, repo) {
                navController.popBackStack(route = AppRoutes.HOME, inclusive = false)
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
