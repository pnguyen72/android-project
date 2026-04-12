package com.example.project.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.project.data.entity.StudySessionEntity

data class GroupStudyTime(val groupName: String, val time: Long)

@Dao
interface StudySessionDao {
    @Upsert
    suspend fun upsert(session: StudySessionEntity)

    @Upsert
    suspend fun upsertAll(sessions: List<StudySessionEntity>)

    @Query(
        """
        SELECT *
        FROM study_sessions
        WHERE (:startEpoch is NULL OR start_epoch >= :startEpoch)
          AND (:endEpoch is NULL OR start_epoch <= :endEpoch)
        ORDER BY start_epoch ASC
        """
    )
    // only compare with start epoch to not have to handle cross-time-boundary sessions,
    // simplify the logic
    suspend fun get(startEpoch: Long? = null, endEpoch: Long? = null): List<StudySessionEntity>

    @Query("SELECT MIN(start_epoch) FROM study_sessions")
    suspend fun getFirstEpoch(): Long?

    @Query(
        """
        SELECT SUM(end_epoch - start_epoch)
        FROM study_sessions
        WHERE start_epoch >= :startEpoch
          AND start_epoch <= :endEpoch
        """
    )
    suspend fun getTime(startEpoch: Long, endEpoch: Long): Long?

    @Query(
        """
        SELECT g.name AS groupName,
               COALESCE(SUM(s.end_epoch - s.start_epoch), 0) AS time
        FROM study_sessions s
        JOIN quiz_groups g ON g.id = s.group_id
        WHERE s.start_epoch >= :startEpoch
          AND s.start_epoch <= :endEpoch
        GROUP BY g.id
        ORDER BY time DESC, g.id ASC
        """
    )
    suspend fun getGroupTimes(startEpoch: Long, endEpoch: Long): List<GroupStudyTime>
}
