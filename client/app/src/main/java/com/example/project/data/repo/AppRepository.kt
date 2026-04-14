package com.example.project.data.repo

import com.example.project.data.AppDatabase
import com.example.project.data.entity.QuestionProgressEntity
import com.example.project.data.entity.StudySessionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class AppRepository(private val db: AppDatabase, private val externalScope: CoroutineScope) {
    val local = LocalRepository(db)
    val sync = SyncRepository(db, externalScope)

    suspend fun resetProgress(groupId: String) {
        local.resetProgress(groupId)
        externalScope.launch {
            sync.forcePush(withSessions = false)
        }
    }

    suspend fun submitAnswer(questionId: String, userAnswerTrue: Boolean): Boolean {
        val question = local.questionById(questionId) ?: return false
        val isCorrect = question.answerTrue == userAnswerTrue

        val progress = if (isCorrect) {
            QuestionProgressEntity(
                questionId = question.id,
                isMastered = true,
            )
        } else {
            QuestionProgressEntity(
                questionId = question.id,
                isMastered = false,
                lastAttemptEpoch = System.currentTimeMillis() / 1000
            )
        }
        local.updateProgress(progress)
        sync.pushProgress(progress)

        return isCorrect
    }

    suspend fun recordStudySession(startEpoch: Long, endEpoch: Long, groupId: String) {
        val session = StudySessionEntity(startEpoch, endEpoch, groupId)
        local.updateSession(session)
        sync.pushSession(session)
    }
}
