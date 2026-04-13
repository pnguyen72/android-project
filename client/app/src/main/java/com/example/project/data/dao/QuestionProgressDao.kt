package com.example.project.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.project.data.entity.QuestionProgressEntity

@Dao
interface QuestionProgressDao {
    @Upsert
    suspend fun upsert(progress: QuestionProgressEntity)

    @Upsert
    suspend fun upsertAll(progressList: List<QuestionProgressEntity>)

    @Query("SELECT * FROM question_progress")
    suspend fun get(): List<QuestionProgressEntity>

    @Query(
        """
        DELETE FROM question_progress
        WHERE question_id IN (
            SELECT id
            FROM questions
            WHERE group_id = :groupId
        )
        """
    )
    suspend fun reset(groupId: String)
}
