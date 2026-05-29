package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_logs")
data class SyncLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val eventType: String, // "PUSH_RECEIVED", "SYNC_STARTED", "SYNC_COMPLETED", "REMOTE_UPDATE"
    val actorName: String, // "Sarah K.", "David L.", "Cloud Sync", "Me"
    val details: String
)
