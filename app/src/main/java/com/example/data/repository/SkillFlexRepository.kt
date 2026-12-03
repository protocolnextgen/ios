package com.example.data.repository

import com.example.data.local.SessionStore
import com.example.data.local.StoredSession
import com.example.data.model.ActivityCheckpointsRequest
import com.example.data.model.ActivityCheckpointsResponse
import com.example.data.model.ActivitySampleDto
import com.example.data.model.ActivitySessionDto
import com.example.data.model.AssignmentDetailResponse
import com.example.data.model.CompleteMediaRequest
import com.example.data.model.CreateMediaRequest
import com.example.data.model.CreateSubmissionRequest
import com.example.data.model.CreateSubmissionResponse
import com.example.data.model.CurrentPlanResponse
import com.example.data.model.FeedbackItemDto
import com.example.data.model.HealthResponse
import com.example.data.model.JoinLiveClassResponse
import com.example.data.model.LessonDetailResponse
import com.example.data.model.LoginRequest
import com.example.data.model.MeResponse
import com.example.data.model.MyMentorResponse
import com.example.data.model.PlanItemDto
import com.example.data.model.RegisterRequest
import com.example.data.model.StartClassActivityRequest
import com.example.data.model.StartLessonActivityRequest
import com.example.data.model.TogglePlanItemRequest
import com.example.data.model.TrackDto
import com.example.data.model.WeekAssignmentDto
import com.example.data.remote.ApiClientProvider
import com.example.data.remote.ApiException
import com.example.data.remote.ProgressRequestBody
import com.example.i18n.AppLanguage
import com.example.security.SafeUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.Request
import java.io.File

enum class UploadStage {
    RESERVING,
    UPLOADING_BYTES,
    COMPLETING_MEDIA,
    CREATING_SUBMISSION,
}

data class HealthCheckResult(
    val url: String,
    val httpCode: Int,
    val parsed: HealthResponse?,
    val rawBody: String,
)

class SkillFlexRepository(
    private val sessionStore: SessionStore,
    private val clientProvider: ApiClientProvider,
) {

    val sessionFlow: Flow<StoredSession> = sessionStore.sessionFlow

    fun setUnauthorizedHandler(onUnauthorized: () -> Unit) {
        clientProvider.setOnUnauthorized(onUnauthorized)
    }

    suspend fun initializeFromStore(): StoredSession {
        val stored = sessionStore.currentSession()
        clientProvider.setBaseUrl(stored.baseUrl)
        clientProvider.setToken(stored.token)
        return stored
    }

    suspend fun updateBaseUrl(rawUrl: String): String {
        val normalized = sessionStore.saveBaseUrl(rawUrl)
        clientProvider.setBaseUrl(normalized)
        return normalized
    }

    suspend fun updateLanguage(language: AppLanguage) {
        sessionStore.saveLanguage(language)
    }

    suspend fun clearSession() {
        clientProvider.setToken(null)
        sessionStore.clearAuth()
    }

    fun parseCachedMe(stored: StoredSession): MeResponse? {
        val raw = stored.cachedMeJson ?: return null
        return runCatching {
            clientProvider.moshi.adapter(MeResponse::class.java).fromJson(raw)
        }.getOrNull()
    }

    suspend fun saveOwlPosition(fractionX: Float, fractionY: Float) {
        sessionStore.saveOwlPosition(fractionX, fractionY)
    }

    private suspend fun persistMeCache(me: MeResponse) {
        val json = runCatching {
            clientProvider.moshi.adapter(MeResponse::class.java).toJson(me)
        }.getOrNull()
        sessionStore.saveCachedMeJson(json)
    }

    fun resolveMediaUrl(url: String?): String? = clientProvider.resolveMediaUrl(url)

    suspend fun testHealth(rawUrl: String): Result<HealthCheckResult> = withContext(Dispatchers.IO) {
        try {
            val normalized = SessionStore.normalizeBaseUrl(rawUrl)
            val response = clientProvider.createService(normalized).getHealth()
            val parsed = response.body()
            val rawBody = if (response.isSuccessful) {
                parsed?.toString().orEmpty()
            } else {
                response.errorBody()?.string().orEmpty()
            }
            Result.success(
                HealthCheckResult(
                    url = "${normalized}health",
                    httpCode = response.code(),
                    parsed = parsed,
                    rawBody = rawBody,
                ),
            )
        } catch (t: Throwable) {
            Result.failure(clientProvider.toApiException(t))
        }
    }

    suspend fun signIn(email: String, password: String): Result<MeResponse> = safeApiCall {
        val loginRes = clientProvider.api().login(LoginRequest(email.trim(), password))
        clientProvider.setToken(loginRes.token)
        sessionStore.saveToken(loginRes.token)
        val me = clientProvider.api().me()
        persistMeCache(me)
        me
    }

    suspend fun register(request: RegisterRequest): Result<MeResponse> = safeApiCall {
        val res = clientProvider.api().register(request)
        clientProvider.setToken(res.token)
        sessionStore.saveToken(res.token)
        val me = clientProvider.api().me()
        persistMeCache(me)
        me
    }

    suspend fun fetchMe(): Result<MeResponse> = safeApiCall {
        val me = clientProvider.api().me()
        persistMeCache(me)
        me
    }

    suspend fun fetchMyMentor(): Result<MyMentorResponse> = safeApiCall {
        clientProvider.api().myMentor()
    }

    suspend fun fetchMyWeek(): Result<List<WeekAssignmentDto>> = safeApiCall {
        clientProvider.api().myWeek().assignments
    }

    suspend fun fetchTracks(language: AppLanguage): Result<List<TrackDto>> = safeApiCall {
        clientProvider.api().tracks(language.code).tracks
    }

    suspend fun fetchLessonDetail(lessonId: String, language: AppLanguage): Result<LessonDetailResponse> =
        safeApiCall {
            val detail = clientProvider.api().lessonDetail(lessonId, language.code)
            detail.copy(playbackUrl = clientProvider.resolveMediaUrl(detail.playbackUrl))
        }

    suspend fun fetchAssignmentDetail(assignmentId: String): Result<AssignmentDetailResponse> = safeApiCall {
        val detail = clientProvider.api().assignmentDetail(assignmentId)
        detail.copy(
            mySubmission = detail.mySubmission?.copy(
                playbackUrl = clientProvider.resolveMediaUrl(detail.mySubmission.playbackUrl),
            ),
        )
    }

    suspend fun fetchMyFeedback(): Result<List<FeedbackItemDto>> = safeApiCall {
        clientProvider.api().myFeedback().feedback.map { item ->
            item.copy(playbackUrl = clientProvider.resolveMediaUrl(item.playbackUrl))
        }
    }

    suspend fun fetchCurrentPlan(): Result<CurrentPlanResponse> = safeApiCall {
        clientProvider.api().currentPlan()
    }

    suspend fun togglePlanItem(planId: String, index: Int, done: Boolean): Result<List<PlanItemDto>> =
        safeApiCall {
            clientProvider.api().togglePlanItem(planId, index, TogglePlanItemRequest(done)).items
        }

    // Mentorship Pool & Free Switching
    suspend fun fetchMentors(
        language: String? = null,
        skill: String? = null,
        query: String? = null,
    ): Result<List<com.example.data.model.MentorPoolItemDto>> = safeApiCall {
        clientProvider.api().browseMentors(
            language = language?.takeIf { it.isNotBlank() },
            skill = skill?.takeIf { it.isNotBlank() },
            q = query?.trim()?.takeIf { it.isNotEmpty() },
        ).mentors
    }

    suspend fun switchMentor(
        toMentorId: String,
        reasonCode: String,
        note: String?,
    ): Result<com.example.data.model.SwitchMentorResponse> = safeApiCall {
        clientProvider.api().switchMentor(
            com.example.data.model.SwitchMentorRequest(
                toMentorId = toMentorId,
                reasonCode = reasonCode,
                note = note?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
    }

    suspend fun fetchMentorSwitchHistory(): Result<List<com.example.data.model.SwitchEventDto>> = safeApiCall {
        clientProvider.api().mentorSwitchHistory().events
    }

    // Live Lectures & Recordings
    suspend fun fetchLiveClasses(
        skill: String? = null,
        language: String? = null,
    ): Result<List<com.example.data.model.LiveClassDto>> = safeApiCall {
        clientProvider.api().liveClasses(
            skill = skill?.takeIf { it.isNotBlank() },
            language = language?.takeIf { it.isNotBlank() },
        ).classes
    }

    suspend fun fetchMyLiveClasses(): Result<com.example.data.model.LiveMyClassesResponse> = safeApiCall {
        clientProvider.api().liveMyClasses()
    }

    suspend fun fetchLiveRecordings(
        skill: String? = null,
        language: String? = null,
    ): Result<List<com.example.data.model.LiveClassDto>> = safeApiCall {
        clientProvider.api().liveRecordings(
            skill = skill?.takeIf { it.isNotBlank() },
            language = language?.takeIf { it.isNotBlank() },
        ).recordings.map { cls ->
            cls.copy(recordingPlaybackUrl = clientProvider.resolveMediaUrl(cls.recordingPlaybackUrl))
        }
    }

    suspend fun fetchLiveClassDetail(classId: String): Result<com.example.data.model.LiveClassDto> = safeApiCall {
        val cls = clientProvider.api().liveClassDetail(classId).liveClass
        cls.copy(recordingPlaybackUrl = clientProvider.resolveMediaUrl(cls.recordingPlaybackUrl))
    }

    suspend fun registerForLiveClass(classId: String): Result<Unit> = safeApiCall {
        clientProvider.api().registerLiveClass(classId)
        Unit
    }

    suspend fun unregisterForLiveClass(classId: String): Result<Unit> = safeApiCall {
        clientProvider.api().unregisterLiveClass(classId)
        Unit
    }

    suspend fun joinLiveClass(classId: String): Result<JoinLiveClassResponse> = safeApiCall {
        clientProvider.api().joinLiveClass(classId)
    }

    suspend fun updateLiveRecordingProgress(classId: String, watchedSeconds: Int): Result<Unit> = safeApiCall {
        clientProvider.api().updateRecordingProgress(
            classId,
            com.example.data.model.RecordingProgressRequest(watchedSeconds = watchedSeconds.coerceAtLeast(0)),
        )
        Unit
    }

    // Study Buddy AI Support
    suspend fun fetchSupportHistory(): Result<com.example.data.model.SupportHistoryResponse> = safeApiCall {
        clientProvider.api().supportHistory()
    }

    suspend fun sendSupportMessage(message: String): Result<com.example.data.model.SendSupportMessageResponse> =
        safeApiCall {
            clientProvider.api().sendSupportMessage(
                com.example.data.model.SendSupportMessageRequest(message.trim()),
            )
        }

    // Fun Time Battles
    suspend fun fetchBattleSummary(): Result<com.example.data.model.BattleSummaryDto> = safeApiCall {
        clientProvider.api().battleSummary().summary
    }

    suspend fun recordBattleAttempt(
        mode: String,
        score: Int,
        total: Int,
        durationSeconds: Int,
    ): Result<Unit> = safeApiCall {
        clientProvider.api().recordBattleAttempt(
            com.example.data.model.RecordBattleAttemptRequest(
                mode = mode,
                score = score,
                total = total,
                durationSeconds = durationSeconds.coerceAtLeast(1),
            ),
        )
        Unit
    }

    suspend fun registerFcmToken(token: String, appVersion: String?): Result<Unit> = safeApiCall {
        val trimmed = token.trim()
        if (trimmed.isEmpty()) return@safeApiCall Unit
        sessionStore.saveFcmToken(trimmed)
        if (!clientProvider.getToken().isNullOrBlank()) {
            clientProvider.api().registerFcmToken(
                com.example.data.model.RegisterFcmTokenRequest(
                    token = trimmed,
                    platform = "android",
                    appVersion = appVersion,
                ),
            )
        }
        Unit
    }

    suspend fun unregisterFcmToken(): Result<Unit> = safeApiCall {
        val savedToken = sessionStore.getFcmToken()
        if (!savedToken.isNullOrBlank() && !clientProvider.getToken().isNullOrBlank()) {
            clientProvider.api().unregisterFcmToken(
                com.example.data.model.UnregisterFcmTokenRequest(token = savedToken),
            )
        }
        Unit
    }

    suspend fun startActivitySessionForLesson(lessonId: String): Result<ActivitySessionDto> = safeApiCall {
        clientProvider.api().startLessonActivitySession(StartLessonActivityRequest(lessonId = lessonId))
    }

    suspend fun startActivitySessionForClass(classId: String): Result<ActivitySessionDto> = safeApiCall {
        clientProvider.api().startClassActivitySession(StartClassActivityRequest(classId = classId))
    }

    suspend fun sendActivityCheckpoints(
        sessionId: String,
        samples: List<ActivitySampleDto>,
    ): Result<ActivityCheckpointsResponse> = safeApiCall {
        clientProvider.api().sendActivityCheckpoints(
            sessionId = sessionId,
            request = ActivityCheckpointsRequest(
                version = 1,
                samples = samples.take(3),
            ),
        )
    }

    suspend fun getActivitySession(sessionId: String): Result<ActivitySessionDto> = safeApiCall {
        clientProvider.api().getActivitySession(sessionId)
    }

    suspend fun finishActivitySession(sessionId: String): Result<ActivitySessionDto> = safeApiCall {
        clientProvider.api().finishActivitySession(sessionId)
    }

    /**
     * Matches apps/web/src/features/submit/RecordPage.tsx + apps/api/src/modules/media/routes.ts:
     * 1. POST /api/media -> reserves MediaAsset row & gets presigned R2/Supabase PUT URL (or local path)
     * 2. Signed URL (http/https): direct streaming PUT without JWT, then POST /api/media/:id/complete
     *    Relative URL (local dev): multipart POST /api/media/:id/upload
     * 3. POST /api/submissions -> attaches ready mediaId + optional note to assignment
     *
     * Supports retrying without re-uploading if media was already marked ready (alreadyReadyMediaId).
     */
    suspend fun uploadAndSubmitRecording(
        assignmentId: String,
        videoFile: File,
        durationSeconds: Int,
        note: String?,
        alreadyReadyMediaId: String?,
        onStageChanged: (UploadStage) -> Unit,
        onUploadProgress: (Int) -> Unit,
        onMediaReady: (String) -> Unit,
    ): Result<CreateSubmissionResponse> = withContext(Dispatchers.IO) {
        try {
            if (!videoFile.exists() || videoFile.length() <= 0L) {
                return@withContext Result.failure(
                    ApiException(-1, "Recorded video file is missing or empty. Please record again."),
                )
            }
            val safeDuration = durationSeconds.coerceAtLeast(1)
            val contentType = "video/mp4"
            val readyMediaId: String

            if (!alreadyReadyMediaId.isNullOrBlank()) {
                readyMediaId = alreadyReadyMediaId
            } else {
                onStageChanged(UploadStage.RESERVING)
                val ticket = clientProvider.api().reserveMedia(
                    CreateMediaRequest(
                        kind = "submission_video",
                        durationSeconds = safeDuration,
                        contentType = contentType,
                    ),
                )

                onStageChanged(UploadStage.UPLOADING_BYTES)
                val isSignedDirectUrl = ticket.uploadUrl.startsWith("http://", ignoreCase = true) ||
                    ticket.uploadUrl.startsWith("https://", ignoreCase = true)

                if (isSignedDirectUrl) {
                    if (!SafeUrl.isSafeExternalWebUrl(ticket.uploadUrl)) {
                        throw ApiException(
                            statusCode = -1,
                            message = "Blocked insecure upload destination URL.",
                            code = "UNSAFE_UPLOAD_URL",
                        )
                    }
                    val signedContentType = ticket.headers?.entries
                        ?.firstOrNull { it.key.equals("content-type", ignoreCase = true) }
                        ?.value
                        ?.takeIf { it.isNotBlank() }
                        ?: contentType

                    val body = ProgressRequestBody(
                        file = videoFile,
                        contentTypeString = signedContentType,
                        onProgress = { written, total ->
                            val pct = ((written * 100L) / total.coerceAtLeast(1L)).toInt().coerceIn(0, 100)
                            onUploadProgress(pct)
                        },
                    )
                    val requestBuilder = Request.Builder()
                        .url(ticket.uploadUrl)
                        .put(body)
                        .header("Content-Type", signedContentType)

                    ticket.headers?.forEach { (k, v) ->
                        if (!k.equals("authorization", ignoreCase = true) &&
                            !k.equals("content-length", ignoreCase = true) &&
                            !k.equals("content-type", ignoreCase = true)
                        ) {
                            requestBuilder.header(k, v)
                        }
                    }

                    clientProvider.directStorageClient.newCall(requestBuilder.build()).execute().use { resp ->
                        if (!resp.isSuccessful) {
                            throw ApiException(
                                statusCode = resp.code,
                                message = "Video upload to storage failed (${resp.code}). Your recording is saved — tap Retry upload.",
                                code = "STORAGE_UPLOAD_FAILED",
                            )
                        }
                    }

                    onStageChanged(UploadStage.COMPLETING_MEDIA)
                    clientProvider.api().completeMedia(
                        mediaId = ticket.mediaId,
                        request = CompleteMediaRequest(
                            sizeBytes = videoFile.length(),
                            durationSeconds = safeDuration,
                        ),
                    )
                } else {
                    val body = ProgressRequestBody(
                        file = videoFile,
                        contentTypeString = contentType,
                        onProgress = { written, total ->
                            val pct = ((written * 100L) / total.coerceAtLeast(1L)).toInt().coerceIn(0, 100)
                            onUploadProgress(pct)
                        },
                    )
                    val part = MultipartBody.Part.createFormData("file", "take.mp4", body)
                    clientProvider.api().uploadMediaDirect(ticket.mediaId, part)
                }

                readyMediaId = ticket.mediaId
                onMediaReady(readyMediaId)
            }

            onStageChanged(UploadStage.CREATING_SUBMISSION)
            val trimmedNote = note?.trim()?.takeIf { it.isNotEmpty() }
            val submission = clientProvider.api().createSubmission(
                CreateSubmissionRequest(
                    assignmentId = assignmentId,
                    mediaId = readyMediaId,
                    note = trimmedNote,
                ),
            )
            Result.success(submission)
        } catch (t: Throwable) {
            Result.failure(clientProvider.toApiException(t))
        }
    }

    private suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> = withContext(Dispatchers.IO) {
        try {
            Result.success(block())
        } catch (t: Throwable) {
            Result.failure(clientProvider.toApiException(t))
        }
    }
}
