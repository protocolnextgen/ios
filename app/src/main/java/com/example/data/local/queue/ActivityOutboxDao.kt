package com.example.data.local.queue

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ActivityOutboxDao {

    @Query(
        "SELECT * FROM activity_outbox WHERE studentId = :studentId AND sessionId = :sessionId " +
            "ORDER BY slot ASC",
    )
    suspend fun getForSession(studentId: String, sessionId: String): List<ActivityOutboxEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ActivityOutboxEntity)

    @Query(
        "DELETE FROM activity_outbox WHERE studentId = :studentId AND sessionId = :sessionId AND slot IN (:slots)",
    )
    suspend fun deleteSlots(studentId: String, sessionId: String, slots: List<Int>)

    @Query(
        "DELETE FROM activity_outbox WHERE :nowMs > (windowEndMs + (CAST(receiptGraceSeconds AS INTEGER) * 1000))",
    )
    suspend fun deleteExpired(nowMs: Long)

    @Query("DELETE FROM activity_outbox WHERE studentId = :studentId")
    suspend fun deleteForStudent(studentId: String)

    @Query("DELETE FROM activity_outbox")
    suspend fun clearAll()
}
