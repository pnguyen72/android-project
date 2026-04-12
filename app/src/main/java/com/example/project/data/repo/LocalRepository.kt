package com.example.project.data.repo

import com.example.project.data.AppDatabase
import com.example.project.data.entity.QuestionProgressEntity
import com.example.project.data.entity.StudySessionEntity

class LocalRepository(private val db: AppDatabase) {
    fun quizGroupsFlow() = db.quizGroupDao().flow()

    suspend fun getNextQuestion(groupId: String) =
        db.questionDao().getNextUnmasteredQuestion(groupId)

    suspend fun getQuestionById(questionId: String) =
        db.questionDao().getQuestionById(questionId)

    suspend fun updateProgress(progress: QuestionProgressEntity) =
        db.questionProgressDao().upsert(progress)

    suspend fun resetProgress(groupId: String) = db.questionProgressDao().reset(groupId)

    suspend fun updateSession(session: StudySessionEntity) =
        db.studySessionDao().upsert(session)

    suspend fun getStudySessions(epochRange: LongRange? = null) =
        db.studySessionDao().get(epochRange?.first, epochRange?.last)

    suspend fun getStudyTime(epochRange: LongRange) =
        db.studySessionDao().getTime(epochRange.first, epochRange.last) ?: 0L

    suspend fun getGroupStudyTimes(epochRange: LongRange) =
        db.studySessionDao().getGroupTimes(epochRange.first, epochRange.last)

    suspend fun getFirstSessionEpoch() = db.studySessionDao().getFirstEpoch()
}
