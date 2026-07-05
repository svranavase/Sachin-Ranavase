package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PriorityLevel {
    P1_CRITICAL, // 🔴
    P2_HIGH,     // 🟡
    P3_MEDIUM,   // 🔵
    P4_LOW       // 🟢
}

enum class TaskStatus {
    NOT_STARTED,
    IN_PROGRESS,
    UNDER_REVIEW,
    COMPLETED,
    BLOCKED
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val taskName: String,
    val department: String,
    val taskOwner: String,
    val reviewer: String,
    val priority: PriorityLevel,
    val status: TaskStatus,
    val tentativeDateOfCompletion: Long, // timestamp
    val completionRating: Int? = null // 1 to 5 stars, null if not rated
)
