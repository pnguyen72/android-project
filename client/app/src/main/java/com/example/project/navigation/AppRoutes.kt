package com.example.project.navigation

import android.net.Uri

object AppRoutes {
    const val HOME = "home"
    const val STATS = "stats"
    const val SYNC = "sync"
    const val QUIZ = "quiz/{groupId}?groupName={groupName}"

    fun quiz(groupId: String, groupName: String): String {
        val encodedName = Uri.encode(groupName)
        return "quiz/$groupId?groupName=$encodedName"
    }
}