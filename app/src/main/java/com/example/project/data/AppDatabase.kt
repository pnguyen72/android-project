package com.example.project.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.project.data.dao.QuestionDao
import com.example.project.data.dao.QuestionProgressDao
import com.example.project.data.dao.QuizGroupDao
import com.example.project.data.dao.StudySessionDao
import com.example.project.data.entity.QuestionEntity
import com.example.project.data.entity.QuestionProgressEntity
import com.example.project.data.entity.QuizGroupEntity
import com.example.project.data.entity.StudySessionEntity

@Database(
    entities = [
        QuizGroupEntity::class,
        QuestionEntity::class,
        QuestionProgressEntity::class,
        StudySessionEntity::class,
    ],
    version = 1,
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
