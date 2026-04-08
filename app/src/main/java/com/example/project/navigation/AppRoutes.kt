package com.example.project.navigation

import android.net.Uri

object AppRoutes {
    const val HOME = "home"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val QUIZ = "quiz/{groupId}?groupName={groupName}"

    fun quiz(groupId: String, groupName: String): String {
        val encodedName = Uri.encode(groupName)
        return "quiz/$groupId?groupName=$encodedName"
    }
}

data class BottomDestination(
    val route: String,
    val label: String
)

val bottomDestinations = listOf(
    BottomDestination(
        route = AppRoutes.HOME,
        label = "Home"
    ),
    BottomDestination(
        route = AppRoutes.STATS,
        label = "Stats"
    ),
    BottomDestination(
        route = AppRoutes.SETTINGS,
        label = "Settings"
    )
)
