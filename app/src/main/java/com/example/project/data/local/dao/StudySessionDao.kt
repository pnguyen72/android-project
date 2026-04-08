package com.example.project.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.project.data.local.entity.StudySessionEntity

@Dao
interface StudySessionDao {
    @Insert
    suspend fun insert(session: StudySessionEntity)

    @Query(
        """
        SELECT *
        FROM study_sessions
        WHERE started_at_epoch_ms >= :startEpochMs
          AND ended_at_epoch_ms <= :endEpochMs
        ORDER BY started_at_epoch_ms DESC
        """
    )
    suspend fun getSessionsInRange(startEpochMs: Long, endEpochMs: Long): List<StudySessionEntity>
}
