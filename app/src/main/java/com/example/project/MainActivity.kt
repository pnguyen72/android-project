package com.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.project.data.local.AppDatabase
import com.example.project.data.local.AppRepository
import com.example.project.navigation.AppNavHost
import com.example.project.navigation.BottomNavBar
import com.example.project.navigation.QuizBottomNavBar
import com.example.project.ui.theme.ProjectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjectTheme {
                val repo = remember { AppRepository(AppDatabase.getInstance(applicationContext)) }

                val navController = rememberNavController()
                val backStackEntry = navController.currentBackStackEntryAsState().value
                val currentRoute = backStackEntry?.destination?.route
                val isQuizRoute = currentRoute?.startsWith("quiz/") == true

                Scaffold(
                    modifier = Modifier.fillMaxSize(), bottomBar = {
                        if (isQuizRoute) {
                            QuizBottomNavBar(navController = navController)
                        } else {
                            BottomNavBar(navController = navController)
                        }
                    }) { innerPadding ->
                    AppNavHost(
                        navController = navController,
                        innerPadding = innerPadding,
                        repo = repo
                    )
                }
            }
        }
    }
}