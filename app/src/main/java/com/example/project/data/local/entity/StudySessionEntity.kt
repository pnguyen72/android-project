package com.example.project.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "study_sessions",
    indices = [Index(value = ["group_id"])],
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "group_id")
    val groupId: String,

    @ColumnInfo(name = "start_epoch")
    val startEpoch: Long,

    @ColumnInfo(name = "end_epoch")
    val endEpoch: Long
) {
    val seconds: Long
        get() = endEpoch - startEpoch
}