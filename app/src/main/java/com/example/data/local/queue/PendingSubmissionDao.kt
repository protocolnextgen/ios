package com.example.data.local.queue

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingSubmissionDao {

    @Query("SELECT * FROM pending_submissions ORDER BY createdAtMs ASC")
    fun observeAll(): Flow<List<PendingSubmissionEntity>>

    @Query("SELECT * FROM pending_submissions WHERE assignmentId = :assignmentId ORDER BY createdAtMs DESC")
    fun observeForAssignment(assignmentId: String): Flow<List<PendingSubmissionEntity>>

    @Query("SELECT * FROM pending_submissions WHERE status IN ('QUEUED', 'FAILED') ORDER BY createdAtMs ASC")
    suspend fun getPendingForUpload(): List<PendingSubmissionEntity>

    @Query("SELECT * FROM pending_submissions WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): PendingSubmissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PendingSubmissionEntity)

    @Query("DELETE FROM pending_submissions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE pending_submissions SET status = 'QUEUED', updatedAtMs = :nowMs WHERE status = 'UPLOADING'")
    suspend fun resetInProgressToQueued(nowMs: Long)

    @Query("UPDATE pending_submissions SET readyMediaId = :readyMediaId, updatedAtMs = :updatedAtMs WHERE id = :id")
    suspend fun updateMediaReady(id: String, readyMediaId: String?, updatedAtMs: Long)

    @Query(
        "UPDATE pending_submissions SET status = :status, attemptCount = :attemptCount, " +
            "lastError = :lastError, updatedAtMs = :updatedAtMs WHERE id = :id",
    )
    suspend fun updateState(
        id: String,
        status: String,
        attemptCount: Int,
        lastError: String?,
        updatedAtMs: Long,
    )
}
