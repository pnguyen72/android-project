package com.example.project.navigation

import android.net.Uri
import com.example.project.data.dao.QuizGroup

object AppRoutes {
    const val HOME = "home"
    const val STATS = "stats"
    const val SYNC = "sync"
    const val QUIZ = "quiz/{groupId}?groupName={groupName}"

    fun quiz(group: QuizGroup) = "quiz/${group.id}?groupName=${Uri.encode(group.name)}"
}