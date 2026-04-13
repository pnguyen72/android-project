package com.example.project.data.repo

import com.example.project.data.AppDatabase
import com.example.project.data.entity.QuestionProgressEntity
import com.example.project.data.entity.StudySessionEntity

class LocalRepository(private val db: AppDatabase) {
    fun quizGroupsFlow() = db.quizGroupDao().flow()

    suspend fun nextQuestion(groupId: String) =
        db.questionDao().nextUnmasteredQuestion(groupId)

    suspend fun questionById(questionId: String) =
        db.questionDao().questionById(questionId)

    suspend fun updateProgress(progress: QuestionProgressEntity) =
        db.questionProgressDao().upsert(progress)

    suspend fun resetProgress(groupId: String) = db.questionProgressDao().reset(groupId)

    suspend fun updateSession(session: StudySessionEntity) =
        db.studySessionDao().upsert(session)

    suspend fun studySessions(epochRange: LongRange? = null) =
        db.studySessionDao().get(epochRange?.first, epochRange?.last)

    suspend fun studyTime(epochRange: LongRange) =
        db.studySessionDao().totalTime(epochRange.first, epochRange.last) ?: 0L

    suspend fun groupStudyTimes(epochRange: LongRange) =
        db.studySessionDao().groupTimes(epochRange.first, epochRange.last)

    suspend fun firstSessionEpoch() = db.studySessionDao().firstEpoch()
}
