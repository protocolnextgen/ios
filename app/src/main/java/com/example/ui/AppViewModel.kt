package com.example.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.activity.ActivityTargetType
import com.example.activity.ActivityTrackerController
import com.example.activity.ActivityTrackerUiState
import com.example.activity.IsoTime
import com.example.data.local.queue.ActivityOutboxStore
import com.example.data.local.queue.NetworkMonitor
import com.example.data.local.queue.PendingSubmissionEntity
import com.example.data.local.queue.SubmissionQueueManager
import com.example.data.local.queue.SubmissionSyncEvents
import com.example.data.model.BattleSummaryDto
import com.example.data.model.FeedbackItemDto
import com.example.data.model.LessonDetailResponse
import com.example.data.model.LiveClassDto
import com.example.data.model.MeResponse
import com.example.data.model.MentorPoolItemDto
import com.example.data.model.MentorSummaryDto
import com.example.data.model.RegisterRequest
import com.example.data.model.SupportMessageDto
import com.example.data.model.SwitchEventDto
import com.example.data.model.TrackDto
import com.example.data.model.WeekAssignmentDto
import com.example.data.model.WeeklyPlanDto
import com.example.data.remote.ApiException
import com.example.data.repository.SkillFlexRepository
import com.example.i18n.AppLanguage
import com.example.notifications.FcmTokenManager
import com.example.notifications.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean

sealed interface AuthUiState {
    data object Restoring : AuthUiState
    data class SignedOut(val errorMessage: String? = null) : AuthUiState
    data class SignedIn(val me: MeResponse) : AuthUiState
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val mentor: MentorSummaryDto? = null,
    val assignments: List<WeekAssignmentDto> = emptyList(),
    val error: String? = null,
)

data class LessonsUiState(
    val isLoading: Boolean = false,
    val tracks: List<TrackDto> = emptyList(),
    val error: String? = null,
)

data class LessonDetailUiState(
    val isLoading: Boolean = false,
    val lesson: LessonDetailResponse? = null,
    val error: String? = null,
)

data class LiveUiState(
    val isLoading: Boolean = false,
    val upcomingClasses: List<LiveClassDto> = emptyList(),
    val myUpcoming: List<LiveClassDto> = emptyList(),
    val myPast: List<LiveClassDto> = emptyList(),
    val recordings: List<LiveClassDto> = emptyList(),
    val error: String? = null,
)

data class LiveRoomNote(
    val id: String,
    val author: String,
    val text: String,
    val at: String,
)

data class LiveDetailUiState(
    val isLoading: Boolean = false,
    val isBusyAction: Boolean = false,
    val liveClass: LiveClassDto? = null,
    val joinedInApp: Boolean = false,
    val externalLinkOpened: Boolean = false,
    val liveNotes: List<LiveRoomNote> = emptyList(),
    val understoodCount: Int = 0,
    val markedUnderstood: Boolean = false,
    val error: String? = null,
    val actionError: String? = null,
)

data class MentorPoolUiState(
    val isLoading: Boolean = false,
    val isSwitching: Boolean = false,
    val mentors: List<MentorPoolItemDto> = emptyList(),
    val switchHistory: List<SwitchEventDto> = emptyList(),
    val error: String? = null,
    val switchError: String? = null,
)

data class FeedbackUiState(
    val isLoading: Boolean = false,
    val items: List<FeedbackItemDto> = emptyList(),
    val error: String? = null,
)

data class PlanUiState(
    val isLoading: Boolean = false,
    val plan: WeeklyPlanDto? = null,
    val emptyMessage: String? = null,
    val error: String? = null,
    val togglingIndex: Int? = null,
)

data class SupportChatUiState(
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val messages: List<SupportMessageDto> = emptyList(),
    val pendingUserMessage: String? = null,
    val saved: Boolean = true,
    val error: String? = null,
)

data class BattleSummaryUiState(
    val isLoading: Boolean = false,
    val summary: BattleSummaryDto? = null,
)

class AppViewModel(
    val application: Application,
    val repository: SkillFlexRepository,
    val queueManager: SubmissionQueueManager,
) : ViewModel() {

    private val appContext = application.applicationContext

    private val activityOutboxStore = ActivityOutboxStore(appContext)
    private val activityTracker = ActivityTrackerController(
        context = appContext,
        scope = viewModelScope,
        repository = repository,
        outboxStore = activityOutboxStore,
    )
    val activityTrackerState: StateFlow<ActivityTrackerUiState> = activityTracker.uiState

    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Restoring)
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _lessonsState = MutableStateFlow(LessonsUiState())
    val lessonsState: StateFlow<LessonsUiState> = _lessonsState.asStateFlow()

    private val _lessonDetailState = MutableStateFlow(LessonDetailUiState())
    val lessonDetailState: StateFlow<LessonDetailUiState> = _lessonDetailState.asStateFlow()

    private val _liveState = MutableStateFlow(LiveUiState())
    val liveState: StateFlow<LiveUiState> = _liveState.asStateFlow()

    private val _liveDetailState = MutableStateFlow(LiveDetailUiState())
    val liveDetailState: StateFlow<LiveDetailUiState> = _liveDetailState.asStateFlow()

    private val _mentorPoolState = MutableStateFlow(MentorPoolUiState())
    val mentorPoolState: StateFlow<MentorPoolUiState> = _mentorPoolState.asStateFlow()

    private val _feedbackState = MutableStateFlow(FeedbackUiState())
    val feedbackState: StateFlow<FeedbackUiState> = _feedbackState.asStateFlow()

    private val _planState = MutableStateFlow(PlanUiState())
    val planState: StateFlow<PlanUiState> = _planState.asStateFlow()

    private val _supportState = MutableStateFlow(SupportChatUiState())
    val supportState: StateFlow<SupportChatUiState> = _supportState.asStateFlow()

    private val _battleState = MutableStateFlow(BattleSummaryUiState())
    val battleState: StateFlow<BattleSummaryUiState> = _battleState.asStateFlow()

    private val _owlPosition = MutableStateFlow(1f to 1f)
    val owlPosition: StateFlow<Pair<Float, Float>> = _owlPosition.asStateFlow()

    val pendingSubmissions: StateFlow<List<PendingSubmissionEntity>> = queueManager.pendingSubmissionsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val isOnline: StateFlow<Boolean> = NetworkMonitor.observeOnlineState(appContext)
        .stateIn(viewModelScope, SharingStarted.Eagerly, NetworkMonitor.isOnline(appContext))

    private val activeStudentJobs = CopyOnWriteArrayList<Job>()
    private val handlingUnauthorized = AtomicBoolean(false)

    @Volatile
    private var lastForegroundRefreshMs: Long = System.currentTimeMillis()

    init {
        repository.setUnauthorizedHandler {
            if (handlingUnauthorized.compareAndSet(false, true)) {
                viewModelScope.launch {
                    try {
                        cancelActiveStudentJobs()
                        activityTracker.clearAllOutboxOnLogout()
                        repository.clearSession()
                        _authState.value = AuthUiState.SignedOut(errorMessage = null)
                        clearStudentData()
                    } finally {
                        handlingUnauthorized.set(false)
                    }
                }
            }
        }
        observeConnectivityAndSync()
        observeFeedbackNotifications()
        restoreSession()
    }

    private fun observeConnectivityAndSync() {
        viewModelScope.launch {
            isOnline.collect { online ->
                activityTracker.onConnectivityChanged(online)
                if (online && _authState.value is AuthUiState.SignedIn && pendingSubmissions.value.isNotEmpty()) {
                    queueManager.scheduleSync(replaceExisting = true)
                }
            }
        }
        viewModelScope.launch {
            SubmissionSyncEvents.completedAssignments.collect {
                if ((_authState.value as? AuthUiState.SignedIn)?.me?.role == "student") {
                    loadHome()
                    loadFeedback()
                }
            }
        }
    }

    private fun observeFeedbackNotifications() {
        viewModelScope.launch {
            NotificationHelper.feedbackRefreshEvents.collect {
                if ((_authState.value as? AuthUiState.SignedIn)?.me?.role == "student") {
                    loadHome()
                    loadFeedback()
                    loadPlan()
                }
            }
        }
    }

    fun onAppForegrounded() {
        if ((_authState.value as? AuthUiState.SignedIn)?.me?.role != "student") return
        val now = System.currentTimeMillis()
        if (now - lastForegroundRefreshMs >= 20_000L) {
            lastForegroundRefreshMs = now
            loadHome()
            loadFeedback()
            loadPlan()
        }
        if (isOnline.value && pendingSubmissions.value.isNotEmpty()) {
            queueManager.scheduleSync(replaceExisting = false)
        }
    }

    private fun syncFcmAndPendingQueue() {
        viewModelScope.launch {
            FcmTokenManager.syncTokenWithBackend(appContext, repository)
        }
        if (isOnline.value && pendingSubmissions.value.isNotEmpty()) {
            queueManager.scheduleSync(replaceExisting = false)
        }
    }

    fun retryPendingSubmission(id: String) {
        viewModelScope.launch {
            queueManager.retryItem(id)
        }
    }

    fun retryAllPendingSubmissions() {
        viewModelScope.launch {
            queueManager.retryAll()
        }
    }

    fun deletePendingSubmission(id: String) {
        viewModelScope.launch {
            queueManager.deletePendingItem(id)
        }
    }

    private fun trackStudentJob(block: suspend () -> Unit): Job {
        lateinit var job: Job
        job = viewModelScope.launch {
            try {
                block()
            } finally {
                activeStudentJobs.remove(job)
            }
        }
        activeStudentJobs.add(job)
        return job
    }

    private fun cancelActiveStudentJobs() {
        activeStudentJobs.forEach { it.cancel() }
        activeStudentJobs.clear()
    }

    fun updateOwlPosition(fractionX: Float, fractionY: Float) {
        val clamped = fractionX.coerceIn(0f, 1f) to fractionY.coerceIn(0f, 1f)
        _owlPosition.value = clamped
        viewModelScope.launch {
            repository.saveOwlPosition(clamped.first, clamped.second)
        }
    }

    fun restoreSession() {
        viewModelScope.launch {
            val stored = repository.initializeFromStore()
            _language.value = stored.language
            _owlPosition.value = stored.owlFractionX to stored.owlFractionY

            if (stored.token.isNullOrBlank()) {
                _authState.value = AuthUiState.SignedOut()
                return@launch
            }

            val cachedMe = repository.parseCachedMe(stored)
            if (cachedMe != null) {
                applyDefaultLanguageIfUnset(cachedMe, stored.hasExplicitLanguage)
                _authState.value = AuthUiState.SignedIn(cachedMe)
                if (cachedMe.role == "student") {
                    refreshAllStudentData()
                }
            } else {
                _authState.value = AuthUiState.Restoring
            }

            repository.fetchMe().fold(
                onSuccess = { freshMe ->
                    applyDefaultLanguageIfUnset(freshMe, stored.hasExplicitLanguage)
                    _authState.value = AuthUiState.SignedIn(freshMe)
                    syncFcmAndPendingQueue()
                    if (cachedMe == null && freshMe.role == "student") {
                        refreshAllStudentData()
                    }
                },
                onFailure = { err ->
                    val apiErr = err as? ApiException
                    if (apiErr?.statusCode == 401) {
                        repository.clearSession()
                        _authState.value = AuthUiState.SignedOut(errorMessage = null)
                        clearStudentData()
                    } else if (cachedMe == null) {
                        _authState.value = AuthUiState.SignedOut(
                            errorMessage = err.message ?: "Could not restore session.",
                        )
                    }
                    // When cachedMe != null and error is transient (offline / 5xx), keep user signed in.
                },
            )
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            _authState.value = AuthUiState.SignedOut(errorMessage = null)
            val stored = repository.initializeFromStore()
            repository.signIn(email, password).fold(
                onSuccess = { me ->
                    applyDefaultLanguageIfUnset(me, stored.hasExplicitLanguage)
                    _authState.value = AuthUiState.SignedIn(me)
                    syncFcmAndPendingQueue()
                    if (me.role == "student") {
                        refreshAllStudentData()
                    }
                },
                onFailure = { err ->
                    _authState.value = AuthUiState.SignedOut(
                        errorMessage = err.message ?: "Sign in failed.",
                    )
                },
            )
            _authBusy.value = false
        }
    }

    fun registerStudent(
        name: String,
        email: String,
        password: String,
        orgSlug: String,
        preferredLanguages: List<AppLanguage>,
        consentVideoRecording: Boolean,
        guardianName: String?,
        guardianEmail: String?,
    ) {
        viewModelScope.launch {
            _authBusy.value = true
            _authState.value = AuthUiState.SignedOut(errorMessage = null)
            val langs = preferredLanguages.ifEmpty { listOf(AppLanguage.EN) }.map { it.code }
            val request = RegisterRequest(
                name = name.trim(),
                email = email.trim(),
                password = password,
                role = "student",
                preferredLanguages = langs,
                orgSlug = orgSlug.trim(),
                consentVideoRecording = consentVideoRecording,
                guardianName = guardianName?.trim()?.takeIf { it.isNotEmpty() },
                guardianEmail = guardianEmail?.trim()?.takeIf { it.isNotEmpty() },
            )
            repository.register(request).fold(
                onSuccess = { me ->
                    val primaryLang = preferredLanguages.firstOrNull() ?: AppLanguage.EN
                    setLanguage(primaryLang)
                    _authState.value = AuthUiState.SignedIn(me)
                    syncFcmAndPendingQueue()
                    if (me.role == "student") {
                        refreshAllStudentData()
                    }
                },
                onFailure = { err ->
                    _authState.value = AuthUiState.SignedOut(
                        errorMessage = err.message ?: "Could not create account.",
                    )
                },
            )
            _authBusy.value = false
        }
    }

    fun signOut() {
        viewModelScope.launch {
            cancelActiveStudentJobs()
            activityTracker.clearAllOutboxOnLogout()
            runCatching { repository.unregisterFcmToken() }
            repository.clearSession()
            _authState.value = AuthUiState.SignedOut()
            clearStudentData()
        }
    }

    fun setLanguage(newLanguage: AppLanguage) {
        if (_language.value == newLanguage) return
        _language.value = newLanguage
        viewModelScope.launch {
            repository.updateLanguage(newLanguage)
            NotificationHelper.ensureChannels(appContext, newLanguage)
            if ((_authState.value as? AuthUiState.SignedIn)?.me?.role == "student") {
                loadLessons()
            }
        }
    }

    fun refreshAllStudentData() {
        loadHome()
        loadLessons()
        loadFeedback()
        loadPlan()
    }

    fun loadHome() {
        trackStudentJob {
            _homeState.update { it.copy(isLoading = true, error = null) }
            val weekDeferred = viewModelScope.async { repository.fetchMyWeek() }
            val mentorDeferred = viewModelScope.async { repository.fetchMyMentor() }

            val weekResult = weekDeferred.await()
            val mentorResult = mentorDeferred.await()

            weekResult.fold(
                onSuccess = { assignments ->
                    _homeState.value = HomeUiState(
                        isLoading = false,
                        mentor = mentorResult.getOrNull()?.mentor,
                        assignments = assignments,
                        error = null,
                    )
                },
                onFailure = { err ->
                    _homeState.update {
                        it.copy(
                            isLoading = false,
                            mentor = mentorResult.getOrNull()?.mentor ?: it.mentor,
                            error = err.message ?: "Could not load your weekly assignments.",
                        )
                    }
                },
            )
        }
    }

    fun loadLessons() {
        trackStudentJob {
            _lessonsState.update { it.copy(isLoading = true, error = null) }
            repository.fetchTracks(_language.value).fold(
                onSuccess = { tracks ->
                    _lessonsState.value = LessonsUiState(isLoading = false, tracks = tracks)
                },
                onFailure = { err ->
                    _lessonsState.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Could not load lessons.",
                        )
                    }
                },
            )
        }
    }

    fun loadLessonDetail(lessonId: String) {
        trackStudentJob {
            _lessonDetailState.value = LessonDetailUiState(isLoading = true)
            repository.fetchLessonDetail(lessonId, _language.value).fold(
                onSuccess = { detail ->
                    _lessonDetailState.value = LessonDetailUiState(isLoading = false, lesson = detail)
                },
                onFailure = { err ->
                    _lessonDetailState.value = LessonDetailUiState(
                        isLoading = false,
                        error = err.message ?: "Could not load lesson details.",
                    )
                },
            )
        }
    }

    // Live Lectures & Recordings
    fun loadLiveClasses(skillFilter: String?, languageFilter: String?) {
        trackStudentJob {
            _liveState.update { it.copy(isLoading = true, error = null) }
            val upcomingDeferred = viewModelScope.async { repository.fetchLiveClasses(skillFilter, languageFilter) }
            val mineDeferred = viewModelScope.async { repository.fetchMyLiveClasses() }
            val recDeferred = viewModelScope.async { repository.fetchLiveRecordings(skillFilter, languageFilter) }

            val upcomingRes = upcomingDeferred.await()
            val mineRes = mineDeferred.await()
            val recRes = recDeferred.await()

            val firstError = upcomingRes.exceptionOrNull()
                ?: mineRes.exceptionOrNull()
                ?: recRes.exceptionOrNull()

            _liveState.update { prev ->
                prev.copy(
                    isLoading = false,
                    upcomingClasses = upcomingRes.getOrElse { prev.upcomingClasses },
                    myUpcoming = mineRes.getOrNull()?.upcoming ?: prev.myUpcoming,
                    myPast = mineRes.getOrNull()?.past ?: prev.myPast,
                    recordings = recRes.getOrElse { prev.recordings },
                    error = firstError?.message,
                )
            }
        }
    }

    fun loadLiveClassDetail(classId: String) {
        trackStudentJob {
            _liveDetailState.update { prev ->
                if (prev.liveClass?.id == classId) {
                    prev.copy(isLoading = true, error = null, actionError = null)
                } else {
                    LiveDetailUiState(isLoading = true)
                }
            }
            repository.fetchLiveClassDetail(classId).fold(
                onSuccess = { cls ->
                    _liveDetailState.update { prev ->
                        val sameClass = prev.liveClass?.id == cls.id
                        prev.copy(
                            isLoading = false,
                            isBusyAction = false,
                            liveClass = cls,
                            joinedInApp = if (sameClass) prev.joinedInApp else false,
                            externalLinkOpened = if (sameClass) prev.externalLinkOpened else false,
                            liveNotes = if (sameClass) prev.liveNotes else emptyList(),
                            understoodCount = if (sameClass) prev.understoodCount else 0,
                            markedUnderstood = if (sameClass) prev.markedUnderstood else false,
                            error = null,
                        )
                    }
                },
                onFailure = { err ->
                    _liveDetailState.update { prev ->
                        prev.copy(
                            isLoading = false,
                            isBusyAction = false,
                            error = err.message ?: "Could not load lecture details.",
                        )
                    }
                },
            )
        }
    }

    fun registerForLiveClass(classId: String) {
        viewModelScope.launch {
            _liveDetailState.update { it.copy(isBusyAction = true, actionError = null) }
            repository.registerForLiveClass(classId).fold(
                onSuccess = {
                    loadLiveClassDetail(classId)
                    loadLiveClasses(null, null)
                },
                onFailure = { err ->
                    _liveDetailState.update {
                        it.copy(isBusyAction = false, actionError = err.message ?: "Could not register.")
                    }
                },
            )
        }
    }

    fun unregisterForLiveClass(classId: String) {
        viewModelScope.launch {
            _liveDetailState.update { it.copy(isBusyAction = true, actionError = null) }
            repository.unregisterForLiveClass(classId).fold(
                onSuccess = {
                    loadLiveClassDetail(classId)
                    loadLiveClasses(null, null)
                },
                onFailure = { err ->
                    _liveDetailState.update {
                        it.copy(isBusyAction = false, actionError = err.message ?: "Could not cancel seat.")
                    }
                },
            )
        }
    }

    fun joinLiveClass(classId: String, onOpenJoinUrl: (String) -> Unit) {
        viewModelScope.launch {
            _liveDetailState.update { it.copy(isBusyAction = true, actionError = null) }
            repository.joinLiveClass(classId).fold(
                onSuccess = { res ->
                    val externalUrl = res.joinUrl?.takeIf { it.isNotBlank() }
                    if (externalUrl != null) {
                        _liveDetailState.update {
                            it.copy(
                                isBusyAction = false,
                                joinedInApp = false,
                                externalLinkOpened = true,
                            )
                        }
                        onOpenJoinUrl(externalUrl)
                    } else {
                        _liveDetailState.update {
                            it.copy(
                                isBusyAction = false,
                                joinedInApp = true,
                                externalLinkOpened = false,
                            )
                        }
                        startClassActivityTracking(classId)
                    }
                    loadLiveClassDetail(classId)
                },
                onFailure = { err ->
                    _liveDetailState.update {
                        it.copy(isBusyAction = false, actionError = err.message ?: "Could not open room.")
                    }
                },
            )
        }
    }

    fun leaveInAppLiveRoom() {
        if (_liveDetailState.value.joinedInApp) {
            _liveDetailState.update { it.copy(joinedInApp = false) }
        }
        if (activityTrackerState.value.targetType == ActivityTargetType.CLASS) {
            activityTracker.stopSession(clearState = true)
        }
    }

    fun addLiveRoomNote(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val author = (_authState.value as? AuthUiState.SignedIn)?.me?.name
            ?.takeIf { it.isNotBlank() } ?: "You"
        val note = LiveRoomNote(
            id = "${System.currentTimeMillis()}_${_liveDetailState.value.liveNotes.size}",
            author = author,
            text = text,
            at = IsoTime.formatUtcIso(System.currentTimeMillis()),
        )
        _liveDetailState.update { prev ->
            prev.copy(liveNotes = prev.liveNotes + note)
        }
        recordActivityLearningInteraction()
    }

    fun markLiveLectureUnderstood() {
        _liveDetailState.update { prev ->
            prev.copy(
                understoodCount = prev.understoodCount + 1,
                markedUnderstood = true,
            )
        }
        recordActivityLearningInteraction()
    }

    fun startLessonActivityTracking(lessonId: String) {
        val studentId = currentStudentId()
        if (studentId.isBlank() || lessonId.isBlank()) return
        activityTracker.startOrResumeSession(
            studentId = studentId,
            targetType = ActivityTargetType.LESSON,
            targetId = lessonId,
        )
    }

    fun startClassActivityTracking(classId: String) {
        val studentId = currentStudentId()
        if (studentId.isBlank() || classId.isBlank()) return
        activityTracker.startOrResumeSession(
            studentId = studentId,
            targetType = ActivityTargetType.CLASS,
            targetId = classId,
        )
    }

    fun setActivityScreenForeground(active: Boolean) {
        activityTracker.onForegroundChanged(active)
    }

    fun recordActivityPlayerProgress() {
        activityTracker.recordPlayerProgress()
    }

    fun recordActivityLearningInteraction() {
        activityTracker.recordLearningInteraction()
    }

    fun finishCurrentActivitySession() {
        activityTracker.recordLearningInteraction()
        activityTracker.finishSession()
    }

    fun stopActivityTracking() {
        activityTracker.stopSession(clearState = true)
    }

    private fun currentStudentId(): String {
        val me = (_authState.value as? AuthUiState.SignedIn)?.me ?: return ""
        return me.student?.id?.takeIf { it.isNotBlank() } ?: me.id
    }

    fun reportRecordingProgress(classId: String, watchedSeconds: Int) {
        viewModelScope.launch {
            repository.updateLiveRecordingProgress(classId, watchedSeconds)
        }
    }

    // Mentor Switch & Pool
    fun loadMentorHistory() {
        viewModelScope.launch {
            repository.fetchMentorSwitchHistory().onSuccess { events ->
                _mentorPoolState.update { it.copy(switchHistory = events) }
            }
        }
    }

    fun loadMentors(language: String? = null, skill: String? = null, query: String? = null) {
        viewModelScope.launch {
            _mentorPoolState.update { it.copy(isLoading = true, error = null) }
            repository.fetchMentors(language, skill, query).fold(
                onSuccess = { mentors ->
                    _mentorPoolState.update { it.copy(isLoading = false, mentors = mentors) }
                },
                onFailure = { err ->
                    _mentorPoolState.update {
                        it.copy(isLoading = false, error = err.message ?: "Could not load mentors.")
                    }
                },
            )
        }
    }

    fun switchMentor(
        toMentorId: String,
        reasonCode: String,
        note: String?,
        onSuccess: () -> Unit,
    ) {
        viewModelScope.launch {
            _mentorPoolState.update { it.copy(isSwitching = true, switchError = null) }
            repository.switchMentor(toMentorId, reasonCode, note).fold(
                onSuccess = {
                    _mentorPoolState.update { it.copy(isSwitching = false, switchError = null) }
                    loadHome()
                    loadMentorHistory()
                    onSuccess()
                },
                onFailure = { err ->
                    _mentorPoolState.update {
                        it.copy(
                            isSwitching = false,
                            switchError = err.message ?: "Could not switch mentor right now.",
                        )
                    }
                },
            )
        }
    }

    fun clearMentorSwitchError() {
        _mentorPoolState.update { it.copy(switchError = null) }
    }

    // Feedback & Plan
    fun loadFeedback() {
        trackStudentJob {
            _feedbackState.update { it.copy(isLoading = true, error = null) }
            repository.fetchMyFeedback().fold(
                onSuccess = { items ->
                    _feedbackState.value = FeedbackUiState(isLoading = false, items = items)
                },
                onFailure = { err ->
                    _feedbackState.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Could not load mentor feedback.",
                        )
                    }
                },
            )
        }
    }

    fun loadPlan() {
        trackStudentJob {
            _planState.update { it.copy(isLoading = true, error = null) }
            repository.fetchCurrentPlan().fold(
                onSuccess = { response ->
                    _planState.value = PlanUiState(
                        isLoading = false,
                        plan = response.plan,
                        emptyMessage = response.message,
                    )
                },
                onFailure = { err ->
                    _planState.update {
                        it.copy(
                            isLoading = false,
                            error = err.message ?: "Could not load weekly plan.",
                        )
                    }
                },
            )
        }
    }

    fun togglePlanItem(planId: String, index: Int, done: Boolean) {
        viewModelScope.launch {
            _planState.update { it.copy(togglingIndex = index, error = null) }
            repository.togglePlanItem(planId, index, done).fold(
                onSuccess = { updatedItems ->
                    _planState.update { state ->
                        state.copy(
                            plan = state.plan?.copy(items = updatedItems),
                            togglingIndex = null,
                        )
                    }
                },
                onFailure = { err ->
                    _planState.update {
                        it.copy(
                            togglingIndex = null,
                            error = err.message ?: "Could not update task.",
                        )
                    }
                },
            )
        }
    }

    // AI Support & Fun Time Battles
    fun loadSupportHistory() {
        viewModelScope.launch {
            _supportState.update { it.copy(isLoading = true, error = null) }
            repository.fetchSupportHistory().fold(
                onSuccess = { res ->
                    _supportState.update { it.copy(isLoading = false, messages = res.messages) }
                },
                onFailure = { err ->
                    _supportState.update {
                        it.copy(isLoading = false, error = err.message ?: "Could not load support chat.")
                    }
                },
            )
        }
    }

    fun sendSupportMessage(rawMessage: String) {
        val text = rawMessage.trim()
        if (text.isEmpty() || _supportState.value.isSending) return
        viewModelScope.launch {
            _supportState.update {
                it.copy(isSending = true, pendingUserMessage = text, error = null)
            }
            repository.sendSupportMessage(text).fold(
                onSuccess = { res ->
                    _supportState.update { it.copy(isSending = false, pendingUserMessage = null, saved = res.saved) }
                    loadSupportHistory()
                },
                onFailure = { err ->
                    _supportState.update {
                        it.copy(
                            isSending = false,
                            pendingUserMessage = null,
                            error = err.message ?: "Support could not reply just now.",
                        )
                    }
                },
            )
        }
    }

    fun loadBattleSummary() {
        viewModelScope.launch {
            _battleState.update { it.copy(isLoading = true) }
            repository.fetchBattleSummary().fold(
                onSuccess = { summary ->
                    _battleState.value = BattleSummaryUiState(isLoading = false, summary = summary)
                },
                onFailure = {
                    _battleState.update { it.copy(isLoading = false) }
                },
            )
        }
    }

    fun recordBattleAttempt(mode: String, score: Int, total: Int, durationSeconds: Int) {
        viewModelScope.launch {
            repository.recordBattleAttempt(mode, score, total, durationSeconds)
            loadBattleSummary()
        }
    }

    private suspend fun applyDefaultLanguageIfUnset(me: MeResponse, hasExplicitLanguage: Boolean) {
        if (hasExplicitLanguage) return
        val firstCode = me.student?.preferredLanguages?.firstOrNull()
            ?: me.mentor?.languages?.firstOrNull()
        if (!firstCode.isNullOrBlank()) {
            val lang = AppLanguage.fromCode(firstCode)
            _language.value = lang
            repository.updateLanguage(lang)
        }
    }

    private fun clearStudentData() {
        _homeState.value = HomeUiState()
        _lessonsState.value = LessonsUiState()
        _lessonDetailState.value = LessonDetailUiState()
        _liveState.value = LiveUiState()
        _liveDetailState.value = LiveDetailUiState()
        _mentorPoolState.value = MentorPoolUiState()
        _feedbackState.value = FeedbackUiState()
        _planState.value = PlanUiState()
        _supportState.value = SupportChatUiState()
        _battleState.value = BattleSummaryUiState()
    }

    class Factory(
        private val application: Application,
        private val repository: SkillFlexRepository,
        private val queueManager: SubmissionQueueManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(application, repository, queueManager) as T
        }
    }
}
