package com.example.project.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class GroupSummaryRow(
    val id: String,
    val name: String,
    val description: String,
    val totalCount: Int,
    val masteredCount: Int
)

@Dao
interface QuizGroupDao {
    @Query(
        """
        SELECT
            g.id AS id,
            g.name AS name,
            g.description AS description,
            COUNT(q.id) AS totalCount,
            COALESCE(SUM(CASE WHEN p.is_mastered = 1 THEN 1 ELSE 0 END), 0) AS masteredCount
        FROM quiz_groups g
        LEFT JOIN questions q ON q.group_id = g.id
        LEFT JOIN question_progress p ON p.question_id = q.id
        GROUP BY g.id, g.name, g.description
        ORDER BY g.name ASC
        """
    )
    fun observeGroupSummaries(): Flow<List<GroupSummaryRow>>
}
