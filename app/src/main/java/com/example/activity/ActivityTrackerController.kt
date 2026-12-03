package com.example.activity

import android.content.Context
import android.os.PowerManager
import android.os.SystemClock
import com.example.data.local.queue.ActivityOutboxStore
import com.example.data.local.queue.NetworkMonitor
import com.example.data.model.ActivitySampleDto
import com.example.data.model.ActivitySessionDto
import com.example.data.remote.ApiException
import com.example.data.repository.SkillFlexRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.random.Random

enum class ActivityTrackerStatus {
    READY,
    RECORDING,
    RETRYING,
    FINALIZING,
    COMPLETED,
    INSUFFICIENT_OBSERVATION,
}

enum class ActivityTargetType {
    LESSON,
    CLASS,
}

data class ActivityTrackerUiState(
    val isVisible: Boolean = false,
    val isGatedOff: Boolean = false,
    val targetType: ActivityTargetType? = null,
    val targetId: String? = null,
    val sessionId: String? = null,
    val status: ActivityTrackerStatus = ActivityTrackerStatus.READY,
    val expectedCount: Int = 0,
    val deliveredCount: Int = 0,
    val observedCount: Int = 0,
    val unconfirmedCount: Int = 0,
    val pendingOutboxCount: Int = 0,
    val coverageReason: String? = null,
)

internal data class ActivitySignalSelection(
    val signal: String,
    val evidence: String?,
)

class ActivityTrackerController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val repository: SkillFlexRepository,
    private val outboxStore: ActivityOutboxStore,
    private val clockProvider: () -> Long = { SystemClock.elapsedRealtime() },
    private val interactiveCheck: () -> Boolean = {
        val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        pm?.isInteractive != false
    },
) {
    private val appContext = context.applicationContext

    private val _uiState = MutableStateFlow(ActivityTrackerUiState())
    val uiState: StateFlow<ActivityTrackerUiState> = _uiState.asStateFlow()

    private var currentStudentId: String = ""
    private var activeSession: ActivitySessionDto? = null
    private var serverNowBaseMs: Long = 0L
    private var localElapsedAtServerSyncMs: Long = 0L
    private var anchorAtMs: Long = 0L
    private var effectiveStartAtMs: Long = 0L
    private var effectiveEndAtMs: Long = 0L
    private var nextSlot: Int = 0

    private var isScreenResumed: Boolean = false
    private var lastPlayerProgressElapsedMs: Long = 0L
    private var lastLearningInteractionElapsedMs: Long = 0L
    private var consecutiveFailures: Int = 0

    private var startJob: Job? = null
    private var timerJob: Job? = null
    private var retryJob: Job? = null

    fun startOrResumeSession(
        studentId: String,
        targetType: ActivityTargetType,
        targetId: String,
    ) {
        if (studentId.isBlank() || targetId.isBlank()) return

        val existing = _uiState.value
        val sameTarget = existing.targetType == targetType &&
            existing.targetId == targetId &&
            currentStudentId == studentId

        if (sameTarget && (existing.isGatedOff || activeSession != null || startJob?.isActive == true)) {
            return
        }

        stopSession(clearState = false)
        currentStudentId = studentId
        lastPlayerProgressElapsedMs = 0L
        lastLearningInteractionElapsedMs = 0L
        consecutiveFailures = 0

        _uiState.value = ActivityTrackerUiState(
            isVisible = true,
            isGatedOff = false,
            targetType = targetType,
            targetId = targetId,
            status = ActivityTrackerStatus.READY,
        )

        startJob = scope.launch {
            val result = when (targetType) {
                ActivityTargetType.LESSON -> repository.startActivitySessionForLesson(targetId)
                ActivityTargetType.CLASS -> repository.startActivitySessionForClass(targetId)
            }
            result.fold(
                onSuccess = { dto ->
                    applySessionDto(dto, preserveGated = false)
                    val pending = outboxStore.getPendingSamples(
                        studentId = studentId,
                        sessionId = dto.sessionId,
                        estimatedServerNowMs = estimateServerNowMs(),
                    )
                    _uiState.update { it.copy(pendingOutboxCount = pending.size) }
                    if (pending.isNotEmpty() && NetworkMonitor.isOnline(appContext)) {
                        flushOutbox(dto)
                    }
                    if (isScreenResumed && !isTerminalSessionState(dto.state)) {
                        startSamplingLoop()
                    }
                },
                onFailure = { err ->
                    val status = (err as? ApiException)?.statusCode ?: -1
                    if (status == 403) {
                        // Feature gated off for environment/cohort — disable silently without blocking
                        activeSession = null
                        _uiState.value = ActivityTrackerUiState(
                            isVisible = false,
                            isGatedOff = true,
                            targetType = targetType,
                            targetId = targetId,
                        )
                    } else {
                        // Keep UI non-blocking and neutral if session init had a transient network error
                        _uiState.update {
                            it.copy(
                                isVisible = true,
                                status = if (status == 0 || status == 429 || status >= 500) {
                                    ActivityTrackerStatus.RETRYING
                                } else {
                                    ActivityTrackerStatus.READY
                                },
                            )
                        }
                    }
                },
            )
        }
    }

    fun onForegroundChanged(resumed: Boolean) {
        isScreenResumed = resumed
        val session = activeSession
        if (resumed) {
            if (session == null) {
                val st = _uiState.value
                if (!st.isGatedOff && st.targetType != null && !st.targetId.isNullOrBlank() &&
                    currentStudentId.isNotBlank() && startJob?.isActive != true &&
                    st.status != ActivityTrackerStatus.COMPLETED &&
                    st.status != ActivityTrackerStatus.INSUFFICIENT_OBSERVATION
                ) {
                    startOrResumeSession(currentStudentId, st.targetType, st.targetId)
                }
                return
            }
            if (!isTerminalSessionState(session.state)) {
                startSamplingLoop()
                scope.launch {
                    val pending = outboxStore.getPendingSamples(
                        studentId = currentStudentId,
                        sessionId = session.sessionId,
                        estimatedServerNowMs = estimateServerNowMs(),
                    )
                    if (pending.isNotEmpty() && NetworkMonitor.isOnline(appContext)) {
                        flushOutbox(session)
                    }
                }
            }
        } else {
            timerJob?.cancel()
            timerJob = null
            retryJob?.cancel()
            retryJob = null
        }
    }

    fun onConnectivityChanged(isOnline: Boolean) {
        val session = activeSession ?: return
        if (isOnline && isScreenResumed && !_uiState.value.isGatedOff &&
            !isTerminalSessionState(session.state)
        ) {
            scope.launch {
                val pending = outboxStore.getPendingSamples(
                    studentId = currentStudentId,
                    sessionId = session.sessionId,
                    estimatedServerNowMs = estimateServerNowMs(),
                )
                if (pending.isNotEmpty()) {
                    flushOutbox(session)
                }
            }
        }
    }

    fun recordPlayerProgress() {
        lastPlayerProgressElapsedMs = clockProvider()
    }

    fun recordLearningInteraction() {
        lastLearningInteractionElapsedMs = clockProvider()
    }

    fun finishSession() {
        val session = activeSession ?: return
        val st = _uiState.value
        if (st.isGatedOff || isTerminalSessionState(session.state)) return

        timerJob?.cancel()
        timerJob = null
        retryJob?.cancel()
        retryJob = null

        scope.launch {
            _uiState.update { it.copy(status = ActivityTrackerStatus.FINALIZING) }
            val pending = outboxStore.getPendingSamples(
                studentId = currentStudentId,
                sessionId = session.sessionId,
                estimatedServerNowMs = estimateServerNowMs(),
            )
            if (pending.isNotEmpty() && NetworkMonitor.isOnline(appContext)) {
                flushOutbox(session)
            }
            repository.finishActivitySession(session.sessionId).fold(
                onSuccess = { finalDto ->
                    applySessionDto(finalDto, preserveGated = true)
                },
                onFailure = {
                    refreshSummary()
                },
            )
        }
    }

    fun refreshSummary() {
        val session = activeSession ?: return
        if (_uiState.value.isGatedOff) return
        scope.launch {
            repository.getActivitySession(session.sessionId).onSuccess { dto ->
                applySessionDto(dto, preserveGated = true)
            }
        }
    }

    fun stopSession(clearState: Boolean = true) {
        startJob?.cancel()
        startJob = null
        timerJob?.cancel()
        timerJob = null
        retryJob?.cancel()
        retryJob = null
        activeSession = null
        if (clearState) {
            currentStudentId = ""
            lastPlayerProgressElapsedMs = 0L
            lastLearningInteractionElapsedMs = 0L
            consecutiveFailures = 0
            _uiState.value = ActivityTrackerUiState()
        }
    }

    fun clearAllOutboxOnLogout() {
        stopSession(clearState = true)
        scope.launch {
            outboxStore.clearAll()
        }
    }

    private fun startSamplingLoop() {
        val session = activeSession ?: return
        if (_uiState.value.isGatedOff || isTerminalSessionState(session.state)) return
        if (timerJob?.isActive == true) return

        timerJob = scope.launch {
            while (isActive && isScreenResumed) {
                val active = activeSession ?: break
                if (isTerminalSessionState(active.state)) break

                val intervalMs = active.intervalSeconds.coerceAtLeast(1) * 1000L
                val lateToleranceMs = active.lateToleranceSeconds.coerceAtLeast(0) * 1000L
                val nowServerMs = estimateServerNowMs()

                // Advance slot to the earliest slot whose late tolerance window has not already expired
                var dueMs = slotDueServerMs(active, nextSlot)
                while (nowServerMs > dueMs + lateToleranceMs) {
                    nextSlot += 1
                    dueMs = slotDueServerMs(active, nextSlot)
                    if (effectiveEndAtMs > 0L && dueMs > effectiveEndAtMs + lateToleranceMs) {
                        break
                    }
                }

                if (effectiveEndAtMs > 0L && dueMs > effectiveEndAtMs + lateToleranceMs) {
                    refreshSummary()
                    break
                }

                val waitMs = (dueMs - nowServerMs).coerceAtLeast(0L)
                if (waitMs > 0L) {
                    delay(waitMs)
                }

                if (!isActive || !isScreenResumed || !interactiveCheck()) {
                    // Never fabricate a sample when backgrounded or screen-off; leave window unconfirmed.
                    break
                }

                val sampleNowServerMs = estimateServerNowMs()
                val windowEndMs = dueMs + lateToleranceMs
                if (sampleNowServerMs <= windowEndMs &&
                    (effectiveStartAtMs <= 0L || dueMs >= effectiveStartAtMs)
                ) {
                    captureAndDispatchSlot(
                        session = active,
                        slot = nextSlot,
                        sampledServerMs = sampleNowServerMs,
                        windowEndMs = windowEndMs,
                    )
                }
                nextSlot += 1
            }
        }
    }

    private suspend fun captureAndDispatchSlot(
        session: ActivitySessionDto,
        slot: Int,
        sampledServerMs: Long,
        windowEndMs: Long,
    ) {
        val nowElapsed = clockProvider()
        val classification = classifySignal(
            nowElapsedMs = nowElapsed,
            lastPlayerProgressElapsedMs = lastPlayerProgressElapsedMs,
            lastLearningInteractionElapsedMs = lastLearningInteractionElapsedMs,
        )
        val sample = ActivitySampleDto(
            slot = slot,
            sampledAt = IsoTime.formatUtcIso(sampledServerMs),
            signal = classification.signal,
            evidence = classification.evidence,
        )

        val pending = outboxStore.enqueueSample(
            studentId = currentStudentId,
            sessionId = session.sessionId,
            sample = sample,
            windowEndMs = windowEndMs,
            receiptGraceSeconds = session.receiptGraceSeconds,
            estimatedServerNowMs = sampledServerMs,
        )
        _uiState.update { it.copy(pendingOutboxCount = pending.size) }

        if (NetworkMonitor.isOnline(appContext)) {
            flushOutbox(session)
        } else {
            _uiState.update { it.copy(status = ActivityTrackerStatus.RETRYING) }
        }
    }

    private suspend fun flushOutbox(session: ActivitySessionDto) {
        val nowServerMs = estimateServerNowMs()
        val pending = outboxStore.getPendingSamples(
            studentId = currentStudentId,
            sessionId = session.sessionId,
            estimatedServerNowMs = nowServerMs,
        )
        if (pending.isEmpty()) {
            _uiState.update { it.copy(pendingOutboxCount = 0) }
            return
        }

        val batch = pending.take(ActivityOutboxStore.MAX_PENDING_PER_SESSION)
        repository.sendActivityCheckpoints(session.sessionId, batch).fold(
            onSuccess = { resp ->
                consecutiveFailures = 0
                retryJob?.cancel()
                retryJob = null

                IsoTime.parseUtcMillis(resp.serverNow)?.let { parsed ->
                    serverNowBaseMs = parsed
                    localElapsedAtServerSyncMs = clockProvider()
                }

                val handledSlots = resp.results.map { it.slot }.ifEmpty { batch.map { it.slot } }
                outboxStore.removeSlots(currentStudentId, session.sessionId, handledSlots)

                val remaining = outboxStore.getPendingSamples(
                    studentId = currentStudentId,
                    sessionId = session.sessionId,
                    estimatedServerNowMs = estimateServerNowMs(),
                )
                _uiState.update {
                    it.copy(
                        pendingOutboxCount = remaining.size,
                        status = if (isTerminalSessionState(session.state)) {
                            it.status
                        } else {
                            ActivityTrackerStatus.RECORDING
                        },
                    )
                }
                refreshSummary()
            },
            onFailure = { err ->
                val status = (err as? ApiException)?.statusCode ?: -1
                when {
                    status == 403 -> {
                        outboxStore.clearForStudent(currentStudentId)
                        timerJob?.cancel()
                        retryJob?.cancel()
                        activeSession = null
                        _uiState.update {
                            it.copy(
                                isVisible = false,
                                isGatedOff = true,
                                pendingOutboxCount = 0,
                            )
                        }
                    }

                    status in listOf(400, 401, 404, 410, 422) -> {
                        // Terminal 4xx error — drop invalid/expired samples cleanly
                        outboxStore.removeSlots(
                            currentStudentId,
                            session.sessionId,
                            batch.map { it.slot },
                        )
                        val remaining = outboxStore.getPendingSamples(
                            studentId = currentStudentId,
                            sessionId = session.sessionId,
                            estimatedServerNowMs = estimateServerNowMs(),
                        )
                        _uiState.update { it.copy(pendingOutboxCount = remaining.size) }
                    }

                    else -> {
                        // Network, HTTP 429, or 5xx — keep in outbox and retry with exponential backoff + jitter
                        _uiState.update { it.copy(status = ActivityTrackerStatus.RETRYING) }
                        scheduleBackoffRetry(session)
                    }
                }
            },
        )
    }

    private fun scheduleBackoffRetry(session: ActivitySessionDto) {
        if (!isScreenResumed || retryJob?.isActive == true) return
        retryJob = scope.launch {
            consecutiveFailures += 1
            val exponent = (consecutiveFailures - 1).coerceIn(0, 5)
            val baseDelayMs = min(60_000L, 2_000L shl exponent)
            val jitterMs = Random.nextLong(250L, 1_250L)
            delay(baseDelayMs + jitterMs)
            if (isScreenResumed && NetworkMonitor.isOnline(appContext)) {
                flushOutbox(session)
            }
        }
    }

    private fun applySessionDto(dto: ActivitySessionDto, preserveGated: Boolean) {
        activeSession = dto
        val nowElapsed = clockProvider()
        val parsedServerNow = IsoTime.parseUtcMillis(dto.serverNow) ?: System.currentTimeMillis()
        serverNowBaseMs = parsedServerNow
        localElapsedAtServerSyncMs = nowElapsed
        anchorAtMs = IsoTime.parseUtcMillis(dto.anchorAt) ?: parsedServerNow
        effectiveStartAtMs = IsoTime.parseUtcMillis(dto.effectiveStartAt) ?: anchorAtMs
        effectiveEndAtMs = IsoTime.parseUtcMillis(dto.effectiveEndAt) ?: 0L

        if (nextSlot < dto.firstEligibleSlot) {
            nextSlot = dto.firstEligibleSlot
        }

        val expected = dto.resolvedExpectedCount()
        val delivered = dto.resolvedDeliveredCount()
        val observed = dto.resolvedObservedCount()
        val unconfirmed = dto.resolvedUnconfirmedCount()
        val reason = dto.resolvedCoverageReason()

        val uiStatus = when {
            isTerminalSessionState(dto.state) -> {
                if (expected == 0 || reason.equals("insufficient_observation", ignoreCase = true)) {
                    ActivityTrackerStatus.INSUFFICIENT_OBSERVATION
                } else {
                    ActivityTrackerStatus.COMPLETED
                }
            }
            dto.state.equals("finalizing", ignoreCase = true) -> ActivityTrackerStatus.FINALIZING
            _uiState.value.pendingOutboxCount > 0 && consecutiveFailures > 0 -> ActivityTrackerStatus.RETRYING
            else -> ActivityTrackerStatus.RECORDING
        }

        _uiState.update { prev ->
            prev.copy(
                isVisible = if (preserveGated && prev.isGatedOff) false else true,
                sessionId = dto.sessionId,
                status = uiStatus,
                expectedCount = expected,
                deliveredCount = delivered,
                observedCount = observed,
                unconfirmedCount = unconfirmed,
                coverageReason = reason,
            )
        }
    }

    private fun estimateServerNowMs(): Long {
        if (serverNowBaseMs <= 0L) return System.currentTimeMillis()
        val delta = (clockProvider() - localElapsedAtServerSyncMs).coerceAtLeast(0L)
        return serverNowBaseMs + delta
    }

    companion object {
        const val ACTIVITY_WINDOW_MS = 60_000L

        internal fun slotDueServerMs(session: ActivitySessionDto, slot: Int): Long {
            val anchorMs = IsoTime.parseUtcMillis(session.anchorAt) ?: 0L
            return slotDueServerMs(
                anchorAtMs = anchorMs,
                slot = slot,
                intervalSeconds = session.intervalSeconds,
                phaseSeconds = session.phaseSeconds,
            )
        }

        internal fun slotDueServerMs(
            anchorAtMs: Long,
            slot: Int,
            intervalSeconds: Int,
            phaseSeconds: Int,
        ): Long {
            return anchorAtMs +
                (slot.toLong() * intervalSeconds.coerceAtLeast(1) * 1000L) +
                (phaseSeconds.coerceAtLeast(0) * 1000L)
        }

        internal fun classifySignal(
            nowElapsedMs: Long,
            lastPlayerProgressElapsedMs: Long,
            lastLearningInteractionElapsedMs: Long,
        ): ActivitySignalSelection {
            if (lastPlayerProgressElapsedMs > 0L &&
                (nowElapsedMs - lastPlayerProgressElapsedMs) in 0L..ACTIVITY_WINDOW_MS
            ) {
                return ActivitySignalSelection(signal = "activity", evidence = "player_progress")
            }
            if (lastLearningInteractionElapsedMs > 0L &&
                (nowElapsedMs - lastLearningInteractionElapsedMs) in 0L..ACTIVITY_WINDOW_MS
            ) {
                return ActivitySignalSelection(signal = "activity", evidence = "learning_interaction")
            }
            return ActivitySignalSelection(signal = "connected_only", evidence = null)
        }

        private fun isTerminalSessionState(state: String): Boolean {
            return state.lowercase() in setOf("completed", "closed", "ended", "finalized")
        }
    }
}
