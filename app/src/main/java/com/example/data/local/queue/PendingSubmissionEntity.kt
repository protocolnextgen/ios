package com.example.data.local.queue

import androidx.room.Entity
import androidx.room.PrimaryKey

object PendingSubmissionStatus {
    const val QUEUED = "QUEUED"
    const val UPLOADING = "UPLOADING"
    const val FAILED = "FAILED"
}

@Entity(tableName = "pending_submissions")
data class PendingSubmissionEntity(
    @PrimaryKey
    val id: String,
    val assignmentId: String,
    val assignmentTitle: String,
    val videoFilePath: String,
    val durationSeconds: Int,
    val note: String? = null,
    val readyMediaId: String? = null,
    val status: String = PendingSubmissionStatus.QUEUED,
    val attemptCount: Int = 0,
    val lastError: String? = null,
    val createdAtMs: Long,
    val updatedAtMs: Long,
)
