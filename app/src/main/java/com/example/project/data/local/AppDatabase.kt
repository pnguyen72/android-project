package com.example.project.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.project.data.local.dao.QuestionDao
import com.example.project.data.local.dao.QuestionProgressDao
import com.example.project.data.local.dao.QuizGroupDao
import com.example.project.data.local.dao.StudySessionDao
import com.example.project.data.local.entity.QuestionEntity
import com.example.project.data.local.entity.QuestionProgressEntity
import com.example.project.data.local.entity.QuizGroupEntity
import com.example.project.data.local.entity.StudySessionEntity

@Database(
    entities = [
        QuizGroupEntity::class,
        QuestionEntity::class,
        QuestionProgressEntity::class,
        StudySessionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quizGroupDao(): QuizGroupDao
    abstract fun questionDao(): QuestionDao
    abstract fun questionProgressDao(): QuestionProgressDao
    abstract fun studySessionDao(): StudySessionDao

    companion object {
        fun getInstance(ctx: Context): AppDatabase {
            return Room.databaseBuilder(
                ctx.applicationContext,
                AppDatabase::class.java,
                "quiz.db",
            )
                .createFromAsset("quiz_seed.db")
                .build()
        }
    }
}
