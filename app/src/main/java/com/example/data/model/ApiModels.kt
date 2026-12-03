package com.example.data.model

import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.ToJson

@JsonClass(generateAdapter = true)
data class ApiErrorEnvelope(
    val error: ApiErrorBody? = null,
)

@JsonClass(generateAdapter = true)
data class ApiErrorBody(
    val message: String? = null,
    val code: String? = null,
)

@JsonClass(generateAdapter = true)
data class HealthResponse(
    val ok: Boolean = false,
    val db: String? = null,
    val mediaProvider: String? = null,
    val env: String? = null,
    val serverless: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String,
)

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String = "student",
    val preferredLanguages: List<String>,
    val orgSlug: String? = null,
    val consentVideoRecording: Boolean = true,
    val guardianName: String? = null,
    val guardianEmail: String? = null,
)

@JsonClass(generateAdapter = true)
data class BasicUserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
)

@JsonClass(generateAdapter = true)
data class AuthTokenResponse(
    val token: String,
    val user: BasicUserDto? = null,
)

@JsonClass(generateAdapter = true)
data class OrgDto(
    val id: String,
    val name: String,
)

@JsonClass(generateAdapter = true)
data class StudentProfileDto(
    val id: String,
    val preferredLanguages: List<String> = emptyList(),
    val cohort: String? = null,
)

@JsonClass(generateAdapter = true)
data class MentorProfileDto(
    val id: String,
    val headline: String? = null,
    val bio: String? = null,
    val languages: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class MeResponse(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val org: OrgDto? = null,
    val student: StudentProfileDto? = null,
    val mentor: MentorProfileDto? = null,
)

@JsonClass(generateAdapter = true)
data class MentorSummaryDto(
    val id: String,
    val name: String,
    val headline: String? = null,
    val bio: String? = null,
    val languages: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class MyMentorResponse(
    val since: String? = null,
    val mentor: MentorSummaryDto? = null,
)

@JsonClass(generateAdapter = true)
data class RefDto(
    val id: String,
    val title: String,
)

@JsonClass(generateAdapter = true)
data class RubricCriterionDto(
    val key: String,
    val label: String,
    val max: Int = 5,
)

@JsonClass(generateAdapter = true)
data class TracksResponse(
    val tracks: List<TrackDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class TrackDto(
    val id: String,
    val slug: String,
    val title: String,
    val description: String? = null,
    val modules: List<ModuleDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class ModuleDto(
    val id: String,
    val title: String,
    val summary: String? = null,
    val lessons: List<LessonListItemDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class LessonListItemDto(
    val id: String,
    val title: String,
    val summary: String? = null,
    val durationSeconds: Int? = null,
    val availableLanguages: List<String> = emptyList(),
    val playbackUrl: String? = null,
)

@JsonClass(generateAdapter = true)
data class LessonSubmissionSummaryDto(
    val id: String,
    val status: String,
    val hasFeedback: Boolean = false,
    val feedbackId: String? = null,
)

@JsonClass(generateAdapter = true)
data class LessonAssignmentDto(
    val id: String,
    val title: String,
    val brief: String,
    val maxDurationSeconds: Int = 120,
    val rubric: List<RubricCriterionDto> = emptyList(),
    val mySubmission: LessonSubmissionSummaryDto? = null,
)

@JsonClass(generateAdapter = true)
data class LessonDetailResponse(
    val id: String,
    val title: String,
    val summary: String? = null,
    val durationSeconds: Int? = null,
    val track: RefDto,
    val module: RefDto,
    val availableLanguages: List<String> = emptyList(),
    val playbackUrl: String? = null,
    val assignments: List<LessonAssignmentDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class AssignmentSubmissionSummaryDto(
    val id: String,
    val status: String,
    val submittedAt: String? = null,
    val playbackUrl: String? = null,
    val hasFeedback: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class AssignmentDetailResponse(
    val id: String,
    val title: String,
    val brief: String,
    val maxDurationSeconds: Int = 120,
    val rubric: List<RubricCriterionDto> = emptyList(),
    val lesson: RefDto,
    val mySubmission: AssignmentSubmissionSummaryDto? = null,
)

@JsonClass(generateAdapter = true)
data class MyWeekResponse(
    val assignments: List<WeekAssignmentDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class WeekAssignmentDto(
    val id: String,
    val title: String,
    val brief: String,
    val maxDurationSeconds: Int = 120,
    val lesson: RefDto,
    val track: String,
    val status: String = "not_started",
    val submissionId: String? = null,
    val hasFeedback: Boolean = false,
    val rubricScores: Map<String, Double>? = null,
)

@JsonClass(generateAdapter = true)
data class CreateMediaRequest(
    val kind: String = "submission_video",
    val durationSeconds: Int? = null,
    val contentType: String? = null,
)

@JsonClass(generateAdapter = true)
data class MediaTicketResponse(
    val mediaId: String,
    val uploadUrl: String,
    val headers: Map<String, String>? = null,
    val provider: String? = null,
)

@JsonClass(generateAdapter = true)
data class CompleteMediaRequest(
    val sizeBytes: Long? = null,
    val durationSeconds: Int? = null,
)

@JsonClass(generateAdapter = true)
data class CompleteMediaResponse(
    val ok: Boolean = false,
    val mediaId: String,
    val status: String,
    val playbackUrl: String? = null,
)

@JsonClass(generateAdapter = true)
data class CreateSubmissionRequest(
    val assignmentId: String,
    val mediaId: String,
    val note: String? = null,
)

@JsonClass(generateAdapter = true)
data class CreateSubmissionResponse(
    val id: String,
    val status: String,
    val submittedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class FeedbackListResponse(
    val feedback: List<FeedbackItemDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class FeedbackItemDto(
    val id: String,
    val at: String,
    val mentor: String,
    val assignment: String,
    val assignmentId: String,
    val lesson: RefDto,
    val submissionId: String,
    val playbackUrl: String? = null,
    val rubric: List<RubricCriterionDto> = emptyList(),
    val rubricScores: Map<String, Double> = emptyMap(),
    val freeform: String,
    val strengths: String? = null,
    val nextStep: String? = null,
)

@JsonClass(generateAdapter = true)
data class CurrentPlanResponse(
    val plan: WeeklyPlanDto? = null,
    val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class WeeklyPlanDto(
    val id: String,
    val weekOf: String,
    val items: List<PlanItemDto> = emptyList(),
    val sourceFeedbackIds: List<String> = emptyList(),
    val model: String? = null,
    val derivedFromHumanFeedback: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class PlanItemDto(
    val title: String,
    val why: String,
    val sourceFeedbackId: String,
    val done: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class TogglePlanItemRequest(
    val done: Boolean,
)

@JsonClass(generateAdapter = true)
data class TogglePlanItemResponse(
    val ok: Boolean = false,
    val items: List<PlanItemDto> = emptyList(),
)

// ---------------------------------------------------------------------------
// Mentorship Pool & Free Mentor Switching
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class MentorPoolItemDto(
    val id: String,
    val name: String,
    val headline: String? = null,
    val bio: String? = null,
    val languages: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
    val hasCapacity: Boolean = false,
    val spare: Int = 0,
)

@JsonClass(generateAdapter = true)
data class BrowseMentorsResponse(
    val mentors: List<MentorPoolItemDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class SwitchMentorRequest(
    val toMentorId: String,
    val reasonCode: String,
    val note: String? = null,
)

@JsonClass(generateAdapter = true)
data class SwitchedMentorDto(
    val id: String,
    val name: String,
    val headline: String? = null,
)

@JsonClass(generateAdapter = true)
data class SwitchMentorResponse(
    val ok: Boolean = false,
    val mentor: SwitchedMentorDto? = null,
)

@JsonClass(generateAdapter = true)
data class SwitchEventDto(
    val id: String,
    val at: String,
    val from: String? = null,
    val to: String,
    val reasonCode: String,
    val reasonLabel: String,
    val note: String? = null,
)

@JsonClass(generateAdapter = true)
data class SwitchHistoryResponse(
    val events: List<SwitchEventDto> = emptyList(),
)

// ---------------------------------------------------------------------------
// Live Lectures & Recordings
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class LiveClassMentorDto(
    val id: String,
    val name: String,
    val headline: String? = null,
)

@JsonClass(generateAdapter = true)
data class LiveClassDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val skill: String? = null,
    val language: String = "en",
    val status: String = "scheduled",
    val scheduledAt: String,
    val durationMinutes: Int = 45,
    val capacity: Int = 50,
    val seatsTaken: Int = 0,
    val seatsLeft: Int = 0,
    val isFull: Boolean = false,
    val mentor: LiveClassMentorDto,
    val joinOpensAt: String? = null,
    val joinClosesAt: String? = null,
    val canJoin: Boolean = false,
    val joinBlockedReason: String? = null,
    val joinUrl: String? = null,
    val isInApp: Boolean = (joinUrl == null),
    val isRegistered: Boolean = false,
    val attendedAt: String? = null,
    val startedAt: String? = null,
    val endedAt: String? = null,
    val hasRecording: Boolean = false,
    val recordingPublishedAt: String? = null,
    val recordingPlaybackUrl: String? = null,
    val recordingDurationSeconds: Int? = null,
    val watchedSeconds: Int = 0,
    val completedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class LiveClassesResponse(
    val classes: List<LiveClassDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class LiveMyClassesResponse(
    val upcoming: List<LiveClassDto> = emptyList(),
    val past: List<LiveClassDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class LiveRecordingsResponse(
    val recordings: List<LiveClassDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class LiveClassDetailResponse(
    @com.squareup.moshi.Json(name = "class")
    val liveClass: LiveClassDto,
)

@JsonClass(generateAdapter = true)
data class OkResponse(
    val ok: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class JoinLiveClassResponse(
    val joinUrl: String? = null,
    val isInApp: Boolean = (joinUrl == null),
)

@JsonClass(generateAdapter = true)
data class RecordingProgressRequest(
    val watchedSeconds: Int,
)

// ---------------------------------------------------------------------------
// AI Support (Study Buddy Help Chat)
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class SupportMessageDto(
    val id: String,
    val sender: String,
    val body: String,
    val at: String,
)

@JsonClass(generateAdapter = true)
data class SupportHistoryResponse(
    val messages: List<SupportMessageDto> = emptyList(),
    val engine: String? = null,
)

@JsonClass(generateAdapter = true)
data class SendSupportMessageRequest(
    val message: String,
)

@JsonClass(generateAdapter = true)
data class SendSupportMessageResponse(
    val reply: String,
    val engine: String? = null,
    val saved: Boolean = true,
)

// ---------------------------------------------------------------------------
// Fun Time Battles (Client-judged effort counters)
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class RecordBattleAttemptRequest(
    val mode: String,
    val score: Int,
    val total: Int,
    val durationSeconds: Int,
)

@JsonClass(generateAdapter = true)
data class BattleByModeDto(
    val spelling: Int = 0,
    val sentence: Int = 0,
    val quiz: Int = 0,
)

@JsonClass(generateAdapter = true)
data class BattleSummaryDto(
    val rounds: Int = 0,
    val wins: Int = 0,
    val best: Int = 0,
    val byMode: BattleByModeDto = BattleByModeDto(),
    val note: String? = null,
)

@JsonClass(generateAdapter = true)
data class BattleSummaryResponse(
    val summary: BattleSummaryDto,
)

// ---------------------------------------------------------------------------
// Push Notifications (Firebase Cloud Messaging)
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class RegisterFcmTokenRequest(
    val token: String,
    val platform: String = "android",
    val appVersion: String? = null,
)

@JsonClass(generateAdapter = true)
data class UnregisterFcmTokenRequest(
    val token: String,
)

// ---------------------------------------------------------------------------
// Four-Minute Learning Activity & Attendance Tracker
// ---------------------------------------------------------------------------

@JsonClass(generateAdapter = true)
data class StartLessonActivityRequest(
    val lessonId: String,
)

@JsonClass(generateAdapter = true)
data class StartClassActivityRequest(
    val classId: String,
)

@JsonClass(generateAdapter = true)
data class ActivitySessionSummaryDto(
    val expectedCount: Int = 0,
    val deliveredCount: Int = 0,
    val observedCount: Int = 0,
    val unconfirmedCount: Int = 0,
    val coverageReason: String? = null,
)

@JsonClass(generateAdapter = true)
data class ActivitySessionDto(
    val sessionId: String,
    val serverNow: String,
    val anchorAt: String,
    val effectiveStartAt: String,
    val effectiveEndAt: String,
    val intervalSeconds: Int = 240,
    val phaseSeconds: Int = 0,
    val lateToleranceSeconds: Int = 30,
    val receiptGraceSeconds: Int = 120,
    val firstEligibleSlot: Int = 0,
    val state: String = "active",
    val expectedCount: Int? = null,
    val deliveredCount: Int? = null,
    val observedCount: Int? = null,
    val unconfirmedCount: Int? = null,
    val coverageReason: String? = null,
    val summary: ActivitySessionSummaryDto? = null,
) {
    fun resolvedExpectedCount(): Int = summary?.expectedCount ?: expectedCount ?: 0
    fun resolvedDeliveredCount(): Int = summary?.deliveredCount ?: deliveredCount ?: 0
    fun resolvedObservedCount(): Int = summary?.observedCount ?: observedCount ?: 0
    fun resolvedUnconfirmedCount(): Int = summary?.unconfirmedCount ?: unconfirmedCount ?: 0
    fun resolvedCoverageReason(): String? = summary?.coverageReason ?: coverageReason
}

data class ActivitySampleDto(
    val slot: Int,
    val sampledAt: String,
    val signal: String,
    val evidence: String? = null,
)

class ActivitySampleJsonAdapter {
    @FromJson
    fun fromJson(reader: JsonReader): ActivitySampleDto {
        var slot = 0
        var sampledAt = ""
        var signal = "connected_only"
        var evidence: String? = null
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "slot" -> slot = reader.nextInt()
                "sampledAt" -> sampledAt = reader.nextString()
                "signal" -> signal = reader.nextString()
                "evidence" -> evidence = if (reader.peek() == JsonReader.Token.NULL) {
                    reader.nextNull<String?>()
                } else {
                    reader.nextString()
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return ActivitySampleDto(
            slot = slot,
            sampledAt = sampledAt,
            signal = signal,
            evidence = if (signal == "activity") evidence else null,
        )
    }

    @ToJson
    fun toJson(writer: JsonWriter, value: ActivitySampleDto) {
        writer.beginObject()
        writer.name("slot").value(value.slot)
        writer.name("sampledAt").value(value.sampledAt)
        writer.name("signal").value(value.signal)
        if (value.signal == "activity" && !value.evidence.isNullOrBlank()) {
            writer.name("evidence").value(value.evidence)
        }
        writer.endObject()
    }
}

@JsonClass(generateAdapter = true)
data class ActivityCheckpointsRequest(
    val version: Int = 1,
    val samples: List<ActivitySampleDto>,
)

@JsonClass(generateAdapter = true)
data class ActivityCheckpointResultDto(
    val slot: Int,
    val result: String,
)

@JsonClass(generateAdapter = true)
data class ActivityCheckpointsResponse(
    val sessionId: String,
    val serverNow: String,
    val results: List<ActivityCheckpointResultDto> = emptyList(),
)
