package com.example.project.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_pref")
data class SyncPrefEntity(
    @ColumnInfo(name = "secret")
    val secret: String,

    @PrimaryKey
    val id: Int = 0 // Ensure at most one row
)
