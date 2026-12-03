package com.example.data.remote

import com.example.data.model.ActivityCheckpointsRequest
import com.example.data.model.ActivityCheckpointsResponse
import com.example.data.model.ActivitySessionDto
import com.example.data.model.AssignmentDetailResponse
import com.example.data.model.AuthTokenResponse
import com.example.data.model.BattleSummaryResponse
import com.example.data.model.BrowseMentorsResponse
import com.example.data.model.CompleteMediaRequest
import com.example.data.model.CompleteMediaResponse
import com.example.data.model.CreateMediaRequest
import com.example.data.model.CreateSubmissionRequest
import com.example.data.model.CreateSubmissionResponse
import com.example.data.model.CurrentPlanResponse
import com.example.data.model.FeedbackListResponse
import com.example.data.model.HealthResponse
import com.example.data.model.JoinLiveClassResponse
import com.example.data.model.LessonDetailResponse
import com.example.data.model.LiveClassDetailResponse
import com.example.data.model.LiveClassesResponse
import com.example.data.model.LiveMyClassesResponse
import com.example.data.model.LiveRecordingsResponse
import com.example.data.model.LoginRequest
import com.example.data.model.MeResponse
import com.example.data.model.MediaTicketResponse
import com.example.data.model.MyMentorResponse
import com.example.data.model.MyWeekResponse
import com.example.data.model.OkResponse
import com.example.data.model.RecordBattleAttemptRequest
import com.example.data.model.RecordingProgressRequest
import com.example.data.model.RegisterFcmTokenRequest
import com.example.data.model.RegisterRequest
import com.example.data.model.SendSupportMessageRequest
import com.example.data.model.SendSupportMessageResponse
import com.example.data.model.StartClassActivityRequest
import com.example.data.model.StartLessonActivityRequest
import com.example.data.model.SupportHistoryResponse
import com.example.data.model.SwitchHistoryResponse
import com.example.data.model.SwitchMentorRequest
import com.example.data.model.SwitchMentorResponse
import com.example.data.model.TogglePlanItemRequest
import com.example.data.model.TogglePlanItemResponse
import com.example.data.model.TracksResponse
import com.example.data.model.UnregisterFcmTokenRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface SkillFlexApi {

    @GET("health")
    suspend fun getHealth(): Response<HealthResponse>

    @GET("health")
    suspend fun health(): HealthResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthTokenResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthTokenResponse

    @GET("auth/me")
    suspend fun me(): MeResponse

    // Mentorship
    @GET("mentorship/me")
    suspend fun myMentor(): MyMentorResponse

    @GET("mentorship/mentors")
    suspend fun browseMentors(
        @Query("language") language: String? = null,
        @Query("skill") skill: String? = null,
        @Query("q") q: String? = null,
    ): BrowseMentorsResponse

    @POST("mentorship/switch")
    suspend fun switchMentor(@Body request: SwitchMentorRequest): SwitchMentorResponse

    @GET("mentorship/history")
    suspend fun mentorSwitchHistory(): SwitchHistoryResponse

    // Curriculum
    @GET("curriculum/tracks")
    suspend fun tracks(@Query("language") language: String): TracksResponse

    @GET("curriculum/lessons/{id}")
    suspend fun lessonDetail(
        @Path("id") lessonId: String,
        @Query("language") language: String,
    ): LessonDetailResponse

    @GET("curriculum/assignments/{id}")
    suspend fun assignmentDetail(@Path("id") assignmentId: String): AssignmentDetailResponse

    @GET("curriculum/my-week")
    suspend fun myWeek(): MyWeekResponse

    // Media & Submissions
    @POST("media")
    suspend fun reserveMedia(@Body request: CreateMediaRequest): MediaTicketResponse

    @POST("media/{id}/complete")
    suspend fun completeMedia(
        @Path("id") mediaId: String,
        @Body request: CompleteMediaRequest,
    ): CompleteMediaResponse

    @Multipart
    @POST("media/{id}/upload")
    suspend fun uploadMediaDirect(
        @Path("id") mediaId: String,
        @Part file: MultipartBody.Part,
    ): CompleteMediaResponse

    @POST("submissions")
    suspend fun createSubmission(@Body request: CreateSubmissionRequest): CreateSubmissionResponse

    // Feedback & Plans
    @GET("feedback/mine")
    suspend fun myFeedback(): FeedbackListResponse

    @GET("plans/current")
    suspend fun currentPlan(): CurrentPlanResponse

    @PATCH("plans/{id}/items/{index}")
    suspend fun togglePlanItem(
        @Path("id") planId: String,
        @Path("index") index: Int,
        @Body request: TogglePlanItemRequest,
    ): TogglePlanItemResponse

    // Live Lectures & Recordings
    @GET("live/classes")
    suspend fun liveClasses(
        @Query("skill") skill: String? = null,
        @Query("language") language: String? = null,
    ): LiveClassesResponse

    @GET("live/my-classes")
    suspend fun liveMyClasses(): LiveMyClassesResponse

    @GET("live/recordings")
    suspend fun liveRecordings(
        @Query("skill") skill: String? = null,
        @Query("language") language: String? = null,
    ): LiveRecordingsResponse

    @GET("live/classes/{id}")
    suspend fun liveClassDetail(@Path("id") classId: String): LiveClassDetailResponse

    @POST("live/classes/{id}/register")
    suspend fun registerLiveClass(@Path("id") classId: String): OkResponse

    @DELETE("live/classes/{id}/register")
    suspend fun unregisterLiveClass(@Path("id") classId: String): OkResponse

    @POST("live/classes/{id}/join")
    suspend fun joinLiveClass(@Path("id") classId: String): JoinLiveClassResponse

    @POST("live/recordings/{id}/progress")
    suspend fun updateRecordingProgress(
        @Path("id") classId: String,
        @Body request: RecordingProgressRequest,
    ): OkResponse

    // Study Buddy AI Support
    @GET("support/history")
    suspend fun supportHistory(): SupportHistoryResponse

    @POST("support/chat")
    suspend fun sendSupportMessage(@Body request: SendSupportMessageRequest): SendSupportMessageResponse

    // Fun Time Effort Battles
    @GET("battles/summary")
    suspend fun battleSummary(): BattleSummaryResponse

    @POST("battles/attempts")
    suspend fun recordBattleAttempt(@Body request: RecordBattleAttemptRequest): OkResponse

    // Push Notifications (FCM Device Registration)
    @POST("notifications/fcm-token")
    suspend fun registerFcmToken(@Body request: RegisterFcmTokenRequest): OkResponse

    @POST("notifications/fcm-token/unregister")
    suspend fun unregisterFcmToken(@Body request: UnregisterFcmTokenRequest): OkResponse

    // Four-Minute Learning Activity & Attendance Tracker
    @POST("activity/sessions")
    suspend fun startLessonActivitySession(@Body request: StartLessonActivityRequest): ActivitySessionDto

    @POST("activity/sessions")
    suspend fun startClassActivitySession(@Body request: StartClassActivityRequest): ActivitySessionDto

    @POST("activity/sessions/{sessionId}/checkpoints")
    suspend fun sendActivityCheckpoints(
        @Path("sessionId") sessionId: String,
        @Body request: ActivityCheckpointsRequest,
    ): ActivityCheckpointsResponse

    @GET("activity/sessions/{sessionId}")
    suspend fun getActivitySession(@Path("sessionId") sessionId: String): ActivitySessionDto

    @POST("activity/sessions/{sessionId}/finish")
    suspend fun finishActivitySession(@Path("sessionId") sessionId: String): ActivitySessionDto
}
