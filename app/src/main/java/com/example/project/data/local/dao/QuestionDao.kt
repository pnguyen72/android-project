package com.example.project.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.project.data.local.entity.QuestionEntity

@Dao
interface QuestionDao {
    @Query(
        """
        SELECT q.*
        FROM questions q
        LEFT JOIN question_progress p ON p.question_id = q.id
        WHERE q.group_id = :groupId
          AND IFNULL(p.is_mastered, 0) = 0
        ORDER BY IFNULL(p.last_attempt_epoch_ms, 0) ASC, q.id ASC
        LIMIT 1
        """
    )
    suspend fun getNextUnmasteredQuestion(groupId: String): QuestionEntity?

    @Query("SELECT * FROM questions WHERE id = :questionId LIMIT 1")
    suspend fun getQuestionById(questionId: String): QuestionEntity?
}
