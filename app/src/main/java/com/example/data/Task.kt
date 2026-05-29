package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // "Work", "Personal", "Urgent", "Team", "Home"
    val priority: String, // "Low", "Medium", "High", "Critical"
    val dueDate: Long,
    val isCompleted: Boolean = false,
    val assignedTo: String = "Me", // "Me", "Sarah K.", "David L."
    val isDirty: Boolean = false, // True if modified locally but not synced
    val lastSyncTime: Long = 0L, // Timestamp of last remote sync, 0 if never synced
    val createdAt: Long = System.currentTimeMillis(),
    val remoteId: String = UUID.randomUUID().toString() // Keeps track with server
)
