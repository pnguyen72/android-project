package com.example.project.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "question_progress",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["question_id"]
        )
    ]
)
data class QuestionProgressEntity(
    @PrimaryKey
    @ColumnInfo(name = "question_id")
    val questionId: String,

    @ColumnInfo(name = "is_mastered")
    val isMastered: Boolean,

    @ColumnInfo(name = "last_attempt_epoch_ms")
    val lastAttemptEpochMs: Long = 0,
)
