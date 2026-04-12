package com.example.project.data

import com.example.project.data.entity.QuestionProgressEntity
import com.example.project.data.entity.StudySessionEntity

class AppRepository(private val db: AppDatabase) {
    fun quizGroupsFlow() = db.quizGroupDao().flow()

    suspend fun getNextUnmasteredQuestion(groupId: String) =
        db.questionDao().getNextUnmasteredQuestion(groupId)

    suspend fun submitAnswer(questionId: String, userAnswerTrue: Boolean): Boolean {
        val question = db.questionDao().getQuestionById(questionId) ?: return false
        val isCorrect = question.answerTrue == userAnswerTrue

        if (isCorrect) {
            db.questionProgressDao().upsert(
                QuestionProgressEntity(
                    questionId = question.id,
                    isMastered = true,
                )
            )
        } else {
            db.questionProgressDao().upsert(
                QuestionProgressEntity(
                    questionId = question.id,
                    isMastered = false,
                    lastAttemptTime = System.currentTimeMillis()
                )
            )
        }

        return isCorrect
    }

    suspend fun resetProgress(groupId: String) {
        db.questionProgressDao().clearGroup(groupId)
    }

    suspend fun recordStudySession(startEpoch: Long, endEpoch: Long, groupId: String) {
        db.studySessionDao().upsert(
            StudySessionEntity(
                startEpoch = startEpoch, endEpoch = endEpoch, groupId = groupId,
            )
        )
    }

    suspend fun getStudySessions(epochRange: LongRange? = null) =
        db.studySessionDao().getSessions(epochRange?.first, epochRange?.last)

    suspend fun getStudyTime(epochRange: LongRange) =
        db.studySessionDao().getTime(epochRange.first, epochRange.last) ?: 0L

    suspend fun getGroupStudyTimes(epochRange: LongRange) =
        db.studySessionDao().getGroupTimes(epochRange.first, epochRange.last)

    suspend fun getFirstSessionEpoch() = db.studySessionDao().getFirstSessionEpoch()
}
