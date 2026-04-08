package com.example.project.data.repository

import androidx.room.withTransaction
import com.example.project.data.local.AppDatabase
import com.example.project.data.local.entity.QuestionProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class GroupSummary(
    val id: String,
    val name: String,
    val description: String,
    val totalQuestions: Int,
    val masteredQuestions: Int
) {
    val remainingQuestions: Int
        get() = (totalQuestions - masteredQuestions).coerceAtLeast(0)
}

class QuizRepository(private val db: AppDatabase) {
    fun observeGroupSummaries(): Flow<List<GroupSummary>> {
        return db.quizGroupDao().observeGroupSummaries().map { rows ->
            rows.map { row ->
                GroupSummary(
                    id = row.id,
                    name = row.name,
                    description = row.description,
                    totalQuestions = row.totalCount,
                    masteredQuestions = row.masteredCount
                )
            }
        }
    }

    suspend fun submitAnswer(questionId: String, userAnswerTrue: Boolean): Boolean {
        val question = db.questionDao().getQuestionById(questionId) ?: return false
        val isCorrect = question.answerTrue == userAnswerTrue

        if (isCorrect) {
            db.questionProgressDao().upsert(
                QuestionProgressEntity(
                    questionId = question.id,
                    groupId = question.groupId,
                    isMastered = true,
                )
            )
        }

        return isCorrect
    }

    suspend fun resetGroupProgress(groupId: String) {
        db.withTransaction {
            db.questionProgressDao().clearByGroup(groupId)
        }
    }
}
