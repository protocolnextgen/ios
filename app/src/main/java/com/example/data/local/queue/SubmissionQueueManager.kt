package com.example.data.local.queue

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

class SubmissionQueueManager(private val context: Context) {

    private val appContext = context.applicationContext
    private val dao = SkillFlexDatabase.getInstance(appContext).pendingSubmissionDao()
    private val queueDir: File
        get() = File(appContext.filesDir, QUEUE_DIR_NAME).apply { mkdirs() }

    val pendingSubmissionsFlow: Flow<List<PendingSubmissionEntity>> = dao.observeAll()

    fun observeForAssignment(assignmentId: String): Flow<List<PendingSubmissionEntity>> =
        dao.observeForAssignment(assignmentId)

    fun isQueuedStorageFile(file: File): Boolean {
        val parent = runCatching { file.canonicalFile.parentFile }.getOrNull() ?: return false
        val targetDir = runCatching { queueDir.canonicalFile }.getOrNull() ?: return false
        return parent == targetDir
    }

    suspend fun enqueueRecording(
        assignmentId: String,
        assignmentTitle: String,
        sourceVideoFile: File,
        durationSeconds: Int,
        note: String?,
        readyMediaId: String?,
        lastError: String? = null,
    ): PendingSubmissionEntity = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        val persistedFile = File(queueDir, "submission_$id.mp4")

        if (sourceVideoFile.canonicalPath != persistedFile.canonicalPath) {
            sourceVideoFile.copyTo(persistedFile, overwrite = true)
            runCatching { sourceVideoFile.delete() }
        }

        val now = System.currentTimeMillis()
        val entity = PendingSubmissionEntity(
            id = id,
            assignmentId = assignmentId,
            assignmentTitle = assignmentTitle.ifBlank { assignmentId },
            videoFilePath = persistedFile.absolutePath,
            durationSeconds = durationSeconds.coerceAtLeast(1),
            note = note?.trim()?.takeIf { it.isNotEmpty() },
            readyMediaId = readyMediaId?.takeIf { it.isNotBlank() },
            status = PendingSubmissionStatus.QUEUED,
            attemptCount = 0,
            lastError = lastError,
            createdAtMs = now,
            updatedAtMs = now,
        )
        dao.upsert(entity)
        scheduleSync(replaceExisting = false)
        entity
    }

    fun scheduleSync(replaceExisting: Boolean = false) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<SubmissionUploadWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        val policy = if (replaceExisting) {
            ExistingWorkPolicy.REPLACE
        } else {
            ExistingWorkPolicy.APPEND_OR_REPLACE
        }

        WorkManager.getInstance(appContext)
            .enqueueUniqueWork(UNIQUE_WORK_NAME, policy, request)
    }

    suspend fun retryItem(id: String) = withContext(Dispatchers.IO) {
        val item = dao.getById(id) ?: return@withContext
        dao.updateState(
            id = item.id,
            status = PendingSubmissionStatus.QUEUED,
            attemptCount = 0,
            lastError = null,
            updatedAtMs = System.currentTimeMillis(),
        )
        scheduleSync(replaceExisting = true)
    }

    suspend fun retryAll() = withContext(Dispatchers.IO) {
        val pending = dao.getPendingForUpload()
        if (pending.isEmpty()) return@withContext
        val now = System.currentTimeMillis()
        pending.forEach { item ->
            dao.updateState(
                id = item.id,
                status = PendingSubmissionStatus.QUEUED,
                attemptCount = 0,
                lastError = null,
                updatedAtMs = now,
            )
        }
        scheduleSync(replaceExisting = true)
    }

    suspend fun deletePendingItem(id: String) = withContext(Dispatchers.IO) {
        val item = dao.getById(id) ?: return@withContext
        runCatching { File(item.videoFilePath).delete() }
        dao.deleteById(id)
    }

    companion object {
        private const val QUEUE_DIR_NAME = "pending_submissions"
        private const val UNIQUE_WORK_NAME = "skillflex_submission_upload_queue"
    }
}
