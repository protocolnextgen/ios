package com.example.data.local.queue

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "activity_outbox",
    indices = [Index(value = ["studentId", "sessionId", "slot"], unique = true)],
)
data class ActivityOutboxEntity(
    @PrimaryKey
    val id: String,
    val studentId: String,
    val sessionId: String,
    val slot: Int,
    val sampledAtIso: String,
    val signal: String,
    val evidence: String? = null,
    val windowEndMs: Long,
    val receiptGraceSeconds: Int,
    val createdAtMs: Long,
)
