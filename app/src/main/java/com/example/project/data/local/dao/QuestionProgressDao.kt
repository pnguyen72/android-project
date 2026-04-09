package com.example.project.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.project.data.local.entity.QuestionProgressEntity

@Dao
interface QuestionProgressDao {
    @Upsert
    suspend fun upsert(progress: QuestionProgressEntity)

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
    suspend fun clearByGroup(groupId: String)
}
