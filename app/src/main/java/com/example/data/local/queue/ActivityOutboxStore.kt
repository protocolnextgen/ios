package com.example.data.local.queue

import android.content.Context
import com.example.data.model.ActivitySampleDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ActivityOutboxStore(context: Context) {

    private val dao = SkillFlexDatabase.getInstance(context.applicationContext).activityOutboxDao()

    suspend fun enqueueSample(
        studentId: String,
        sessionId: String,
        sample: ActivitySampleDto,
        windowEndMs: Long,
        receiptGraceSeconds: Int,
        estimatedServerNowMs: Long,
    ): List<ActivitySampleDto> = withContext(Dispatchers.IO) {
        dao.deleteExpired(estimatedServerNowMs)

        val existing = dao.getForSession(studentId, sessionId).toMutableList()
        val id = "${studentId}_${sessionId}_${sample.slot}"
        val entry = ActivityOutboxEntity(
            id = id,
            studentId = studentId,
            sessionId = sessionId,
            slot = sample.slot,
            sampledAtIso = sample.sampledAt,
            signal = sample.signal,
            evidence = if (sample.signal == "activity") sample.evidence else null,
            windowEndMs = windowEndMs,
            receiptGraceSeconds = receiptGraceSeconds.coerceAtLeast(0),
            createdAtMs = estimatedServerNowMs,
        )

        val existingIdx = existing.indexOfFirst { it.slot == sample.slot }
        if (existingIdx >= 0) {
            dao.upsert(entry)
            existing[existingIdx] = entry
        } else {
            if (existing.size >= MAX_PENDING_PER_SESSION) {
                val overflowCount = existing.size - MAX_PENDING_PER_SESSION + 1
                val slotsToDrop = existing.take(overflowCount).map { it.slot }
                if (slotsToDrop.isNotEmpty()) {
                    dao.deleteSlots(studentId, sessionId, slotsToDrop)
                }
            }
            dao.upsert(entry)
        }

        dao.getForSession(studentId, sessionId).take(MAX_PENDING_PER_SESSION).map { it.toDto() }
    }

    suspend fun getPendingSamples(
        studentId: String,
        sessionId: String,
        estimatedServerNowMs: Long,
    ): List<ActivitySampleDto> = withContext(Dispatchers.IO) {
        dao.deleteExpired(estimatedServerNowMs)
        dao.getForSession(studentId, sessionId)
            .take(MAX_PENDING_PER_SESSION)
            .map { it.toDto() }
    }

    suspend fun removeSlots(
        studentId: String,
        sessionId: String,
        slots: List<Int>,
    ) = withContext(Dispatchers.IO) {
        if (slots.isEmpty()) return@withContext
        dao.deleteSlots(studentId, sessionId, slots)
    }

    suspend fun pruneExpired(estimatedServerNowMs: Long) = withContext(Dispatchers.IO) {
        dao.deleteExpired(estimatedServerNowMs)
    }

    suspend fun clearForStudent(studentId: String) = withContext(Dispatchers.IO) {
        dao.deleteForStudent(studentId)
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        dao.clearAll()
    }

    private fun ActivityOutboxEntity.toDto(): ActivitySampleDto = ActivitySampleDto(
        slot = slot,
        sampledAt = sampledAtIso,
        signal = signal,
        evidence = if (signal == "activity") evidence else null,
    )

    companion object {
        const val MAX_PENDING_PER_SESSION = 3
    }
}
