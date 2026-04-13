package com.example.project.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.project.data.dao.QuestionDao
import com.example.project.data.dao.QuestionProgressDao
import com.example.project.data.dao.QuizGroupDao
import com.example.project.data.dao.StudySessionDao
import com.example.project.data.dao.SyncPrefDao
import com.example.project.data.entity.QuestionEntity
import com.example.project.data.entity.QuestionProgressEntity
import com.example.project.data.entity.QuizGroupEntity
import com.example.project.data.entity.StudySessionEntity
import com.example.project.data.entity.SyncPrefEntity

@Database(
    entities = [
        QuizGroupEntity::class,
        QuestionEntity::class,
        QuestionProgressEntity::class,
        StudySessionEntity::class,
        SyncPrefEntity::class,
    ],
    version = 1,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quizGroupDao(): QuizGroupDao
    abstract fun questionDao(): QuestionDao
    abstract fun questionProgressDao(): QuestionProgressDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun syncPrefDao(): SyncPrefDao

    companion object {
        fun getInstance(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "quiz.db",
            ).createFromAsset("quiz_seed.db").build()
        }
    }
}
