package com.example.project.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.project.data.entity.QuestionEntity

@Dao
interface QuestionDao {
    @Query(
        """
        SELECT q.*
        FROM questions q
        LEFT JOIN question_progress p ON p.question_id = q.id
        WHERE q.group_id = :groupId
          AND IFNULL(p.is_mastered, 0) = 0
        ORDER BY IFNULL(p.last_attempt_epoch, 0) ASC
        LIMIT 1
        """
    )
    suspend fun nextUnmasteredQuestion(groupId: String): QuestionEntity?

    @Query("SELECT * FROM questions WHERE id = :questionId LIMIT 1")
    suspend fun questionById(questionId: String): QuestionEntity?
}
