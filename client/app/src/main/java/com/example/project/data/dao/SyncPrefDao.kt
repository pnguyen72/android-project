package com.example.project.data.dao

import androidx.room.Dao
import androidx.room.Upsert
import androidx.room.Query
import com.example.project.data.entity.SyncPrefEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncPrefDao {
    @Query("SELECT secret FROM sync_pref WHERE id = 0")
    suspend fun secret(): String?

    @Query("SELECT secret FROM sync_pref WHERE id = 0")
    fun secretFlow(): Flow<String?>

    @Upsert
    suspend fun upsert(pref: SyncPrefEntity)

    @Query("DELETE FROM sync_pref")
    suspend fun delete()
}
