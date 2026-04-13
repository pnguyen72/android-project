package com.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.project.data.AppDatabase
import com.example.project.data.repo.AppRepository
import com.example.project.navigation.AppNavHost
import com.example.project.navigation.BottomNavBar
import com.example.project.navigation.QuizBottomNavBar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val db = remember { AppDatabase.getInstance(applicationContext) }
            val externalScope = remember { CoroutineScope(Dispatchers.IO) }
            val repo = remember { AppRepository(db, externalScope) }

            val navController = rememberNavController()
            val backStackEntry = navController.currentBackStackEntryAsState().value
            val currentRoute = backStackEntry?.destination?.route
            val isQuizRoute = currentRoute?.startsWith("quiz/") == true


            val colorScheme = if (isSystemInDarkTheme()) {
                dynamicDarkColorScheme(LocalContext.current)
            } else {
                dynamicLightColorScheme(LocalContext.current)
            }
            MaterialTheme(colorScheme) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (isQuizRoute) QuizBottomNavBar(navController)
                        else BottomNavBar(navController)
                    },
                ) { innerPadding ->
                    AppNavHost(navController, innerPadding, repo)
                }
            }
        }
    }
}