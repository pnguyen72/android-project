package com.example.project.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "group_id")
    val groupId: String,

    @ColumnInfo(name = "started_at_epoch_ms")
    val startedAtEpochMs: Long,

    @ColumnInfo(name = "ended_at_epoch_ms")
    val endedAtEpochMs: Long
)
