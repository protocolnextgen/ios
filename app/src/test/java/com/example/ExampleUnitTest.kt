package com.example

import com.example.activity.ActivityTrackerController
import com.example.activity.IsoTime
import com.example.data.local.SessionStore
import com.example.data.model.ActivityCheckpointsRequest
import com.example.data.model.ActivitySampleDto
import com.example.data.model.ActivitySessionDto
import com.example.data.model.JoinLiveClassResponse
import com.example.data.model.LiveClassDto
import com.example.data.model.StartClassActivityRequest
import com.example.data.model.StartLessonActivityRequest
import com.example.data.remote.ApiClientProvider
import com.example.data.remote.SkillFlexApi
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import com.example.security.SafeUrl
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class ExampleUnitTest {

    @Test
    fun normalizeBaseUrl_upgradesApexDomainAndAppendsApi() {
        assertEquals(
            "https://www.skillflex.in/api/",
            SessionStore.normalizeBaseUrl("https://skillflex.in"),
        )
        assertEquals(
            "https://www.skillflex.in/api/",
            SessionStore.normalizeBaseUrl("https://skillflex.in/api/"),
        )
        assertEquals(
            "http://10.0.2.2:4000/api/",
            SessionStore.normalizeBaseUrl("http://10.0.2.2:4000", allowCleartextDebug = true),
        )
    }

    @Test
    fun normalizeBaseUrl_enforcesHttpsAndTrustedSkillFlexHostInRelease() {
        assertEquals(
            SessionStore.DEFAULT_API_BASE_URL,
            SessionStore.normalizeBaseUrl("http://10.0.2.2:4000", allowCleartextDebug = false),
        )
        assertEquals(
            SessionStore.DEFAULT_API_BASE_URL,
            SessionStore.normalizeBaseUrl("https://attacker.example.com/api/", allowCleartextDebug = false),
        )
        assertEquals(
            SessionStore.DEFAULT_API_BASE_URL,
            SessionStore.normalizeBaseUrl("https://evil.com@www.skillflex.in/api/", allowCleartextDebug = false),
        )
        assertEquals(
            "https://www.skillflex.in/api/",
            SessionStore.normalizeBaseUrl("http://skillflex.in", allowCleartextDebug = false),
        )
    }

    @Test
    fun safeUrl_blocksDangerousSchemesAndCleartextInRelease() {
        assertFalse(SafeUrl.isSafeExternalWebUrl("javascript:alert(1)", allowHttpInDebug = false))
        assertFalse(SafeUrl.isSafeExternalWebUrl("file:///etc/passwd", allowHttpInDebug = false))
        assertFalse(SafeUrl.isSafeExternalWebUrl("content://com.example.provider/secret", allowHttpInDebug = false))
        assertFalse(SafeUrl.isSafeExternalWebUrl("intent://scan/#Intent;scheme=zxing;end", allowHttpInDebug = false))
        assertFalse(SafeUrl.isSafeExternalWebUrl("https://attacker.com@www.skillflex.in", allowHttpInDebug = false))
        assertFalse(SafeUrl.isSafeExternalWebUrl("http://meet.skillflex.in/room", allowHttpInDebug = false))
        assertTrue(SafeUrl.isSafeExternalWebUrl("https://meet.google.com/abc-defg-hij", allowHttpInDebug = false))
    }

    @Test
    fun resolveMediaUrl_handlesAbsoluteAndRelativePaths() {
        val provider = ApiClientProvider()
        provider.setBaseUrl("https://www.skillflex.in/api/")
        assertEquals(
            "https://r2.example.com/signed.mp4",
            provider.resolveMediaUrl("https://r2.example.com/signed.mp4"),
        )
        assertEquals(
            "https://www.skillflex.in/api/media/123/blob",
            provider.resolveMediaUrl("/api/media/123/blob"),
        )
        assertEquals(
            null,
            provider.resolveMediaUrl("javascript:alert(1)"),
        )
    }

    @Test
    fun toApiException_sanitizesTlsExceptionDetails() {
        val provider = ApiClientProvider()
        val apiErr = provider.toApiException(
            javax.net.ssl.SSLHandshakeException("Pin failure for internal.host.example:10.0.0.5"),
        )
        assertEquals("TLS_ERROR", apiErr.code)
        assertFalse(apiErr.message.contains("internal.host.example"))
        assertFalse(apiErr.message.contains("10.0.0.5"))
    }

    @Test
    fun apiClientProvider_createsRetrofitServiceForSkillFlexBaseUrlAndParsesHealth() = runTest {
        val provider = ApiClientProvider()
        assertEquals("https://skillflex.in/api/", ApiClientProvider.BASE_URL)
        assertNotNull(provider.createService(ApiClientProvider.BASE_URL))

        var capturedUrl = ""
        val fakeClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedUrl = req.url.toString()
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(
                        """{"ok":true,"db":"up","mediaProvider":"r2","env":"production","serverless":true}"""
                            .toResponseBody("application/json".toMediaType()),
                    )
                    .build()
            }
            .build()

        val api = Retrofit.Builder()
            .baseUrl(ApiClientProvider.BASE_URL)
            .client(fakeClient)
            .addConverterFactory(MoshiConverterFactory.create(provider.moshi))
            .build()
            .create(SkillFlexApi::class.java)

        val healthRes = api.getHealth()
        assertEquals("https://skillflex.in/api/health", capturedUrl)
        assertTrue(healthRes.isSuccessful)
        assertEquals(true, healthRes.body()?.ok)
        assertEquals("up", healthRes.body()?.db)
        assertEquals("r2", healthRes.body()?.mediaProvider)
    }

    @Test
    fun skillFlexStrings_supportsEnglishHindiMarathi() {
        assertEquals("Home", SkillFlexStrings.t("nav.home", AppLanguage.EN))
        assertEquals("होम", SkillFlexStrings.t("nav.home", AppLanguage.HI))
        assertEquals("होम", SkillFlexStrings.t("nav.home", AppLanguage.MR))

        val mrPlan = SkillFlexStrings.translatePlanTitle(
            "Practise Clarity — record one 60-second take this week",
            AppLanguage.MR,
        )
        assertTrue(mrPlan.contains("स्पष्टता"))
        assertEquals("लाइव", SkillFlexStrings.t("nav.live", AppLanguage.HI))
        assertEquals("लाइव्ह", SkillFlexStrings.t("nav.live", AppLanguage.MR))
        assertEquals("STUDY BUDDY", SkillFlexStrings.t("mascot.study_buddy", AppLanguage.EN))

        val keysToCheck = listOf(
            "auth.toggle_password",
            "auth.err_empty_credentials",
            "auth.err_invalid_email",
            "auth.err_name_short",
            "auth.err_college_empty",
            "auth.err_password_short",
            "auth.err_consent_required",
            "auth.err_guardian_required",
            "live.join_link_error",
            "mascot.reset_pos",
            "mascot.close",
            "support.send",
            "fun.correct",
            "fun.incorrect",
            "record.loading_assignment",
            "record.preview_unavailable",
            "record.preview_unavailable_body",
            "record.no_camera",
            "record.camera_start_failed",
            "record.camera_initializing",
            "record.error_storage",
            "record.error_inactive",
            "record.error_generic",
            "record.interrupted",
            "record.offline_saved_title",
            "record.offline_saved_body",
            "record.queued_banner",
            "record.save_offline_btn",
            "queue.section_title",
            "queue.subtitle",
            "queue.status_queued",
            "queue.status_uploading",
            "queue.status_failed",
            "queue.retry_all",
            "queue.retry_now",
            "queue.remove",
            "queue.waiting_network",
            "notif.channel_feedback_name",
            "notif.channel_feedback_desc",
            "notif.default_feedback_title",
            "notif.default_feedback_body",
            "live.register_to_join",
            "live.join_skillflex",
            "live.external_opened_notice",
            "live.room_badge",
            "live.live_stage_title",
            "live.live_stage_sub",
            "live.mark_understood",
            "live.qa_notes_title",
            "live.qa_notes_hint",
            "live.qa_notes_send",
            "live.qa_notes_empty",
            "live.leave_room",
            "lesson.finish_session",
            "activity.title",
            "activity.notice",
            "activity.status_ready",
            "activity.status_recording",
            "activity.status_retrying",
            "activity.status_finalizing",
            "activity.status_completed",
            "activity.status_insufficient",
            "launch.subtitle",
            "launch.get_started",
            "launch.opening_workspace",
            "exit_dialog.title",
            "exit_dialog.body",
            "exit_dialog.confirm",
            "exit_dialog.stay",
        )
        keysToCheck.forEach { key ->
            val enVal = SkillFlexStrings.t(key, AppLanguage.EN)
            val hiVal = SkillFlexStrings.t(key, AppLanguage.HI)
            val mrVal = SkillFlexStrings.t(key, AppLanguage.MR)
            assertTrue("Missing EN for $key", enVal != key && enVal.isNotBlank())
            assertTrue("Missing HI for $key", hiVal != key && hiVal != enVal && hiVal.isNotBlank())
            assertTrue("Missing MR for $key", mrVal != key && mrVal != enVal && mrVal.isNotBlank())
        }

        assertEquals(
            "Learn at your pace, with your mentor.",
            SkillFlexStrings.t("launch.subtitle", AppLanguage.EN),
        )
        assertEquals(
            "Get started",
            SkillFlexStrings.t("launch.get_started", AppLanguage.EN),
        )
        assertEquals(
            "During this SkillFlex session, we check for learning activity about every four minutes. Your mentor may review the session summary. If your connection drops or you leave the screen, some checks may be unconfirmed.",
            SkillFlexStrings.t("activity.notice", AppLanguage.EN),
        )
        assertEquals(
            "Meeting link opened · Participation needs verification",
            SkillFlexStrings.t("live.external_opened_notice", AppLanguage.EN),
        )
    }

    @Test
    fun funTimeContent_translatesPromptsOptionsAndTipsAcrossLanguages() {
        val allBanks = com.example.i18n.FunTimeContent.spellingBank +
            com.example.i18n.FunTimeContent.sentenceBank +
            com.example.i18n.FunTimeContent.softSkillsBank

        allBanks.forEach { q ->
            val enPrompt = q.prompt.get(AppLanguage.EN)
            val hiPrompt = q.prompt.get(AppLanguage.HI)
            val mrPrompt = q.prompt.get(AppLanguage.MR)
            assertTrue(enPrompt.isNotBlank() && hiPrompt != enPrompt && mrPrompt != enPrompt)

            val enTip = q.tip.get(AppLanguage.EN)
            val hiTip = q.tip.get(AppLanguage.HI)
            val mrTip = q.tip.get(AppLanguage.MR)
            assertTrue(enTip.isNotBlank() && hiTip != enTip && mrTip != enTip)
        }

        com.example.i18n.FunTimeContent.softSkillsBank.forEach { q ->
            val enOpts = q.options(AppLanguage.EN)
            val hiOpts = q.options(AppLanguage.HI)
            val mrOpts = q.options(AppLanguage.MR)
            assertEquals(enOpts.size, hiOpts.size)
            assertEquals(enOpts.size, mrOpts.size)
            assertTrue(enOpts != hiOpts)
            assertTrue(enOpts != mrOpts)
        }
    }

    @Test
    fun cachedMeResponse_roundTripsWithMoshi() {
        val provider = ApiClientProvider()
        val adapter = provider.moshi.adapter(com.example.data.model.MeResponse::class.java)
        val original = com.example.data.model.MeResponse(
            id = "stu_1",
            name = "Rahul Patil",
            email = "rahul@student.avcoe.in",
            role = "student",
            org = com.example.data.model.OrgDto(id = "org_1", name = "AVCOE"),
            student = com.example.data.model.StudentProfileDto(
                id = "sp_1",
                preferredLanguages = listOf("en", "mr"),
                cohort = "TY Comp",
            ),
        )
        val json = adapter.toJson(original)
        val decoded = adapter.fromJson(json)
        assertEquals(original, decoded)
    }

    @Test
    fun registerFcmTokenRequest_roundTripsWithMoshi() {
        val provider = ApiClientProvider()
        val adapter = provider.moshi.adapter(com.example.data.model.RegisterFcmTokenRequest::class.java)
        val req = com.example.data.model.RegisterFcmTokenRequest(
            token = "fcm_token_sample_123",
            platform = "android",
            appVersion = "1.0",
        )
        val json = adapter.toJson(req)
        assertTrue(json.contains("\"token\":\"fcm_token_sample_123\""))
        assertEquals(req, adapter.fromJson(json))
    }

    @Test
    fun r2AndSupabaseUrls_areAcceptedAndResolvedSafely() {
        val r2PresignedPut = "https://skillflex-media.1234567890abcdef.r2.cloudflarestorage.com/submissions/take_1.mp4?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=key%2F20261201%2Fauto%2Fs3%2Faws4_request&X-Amz-Date=20261201T000000Z&X-Amz-Expires=900&X-Amz-SignedHeaders=host&X-Amz-Signature=deadbeef"
        val r2PublicCdn = "https://media.skillflex.in/lessons/intro-en.mp4"
        val supabaseSignedUrl = "https://abcdefghijklmnop.supabase.co/storage/v1/object/upload/sign/submissions/take_1.mp4?token=eyJhbGciOiJIUzI1NiJ9.payload.sig"

        assertTrue(SafeUrl.isSafeExternalWebUrl(r2PresignedPut, allowHttpInDebug = false))
        assertTrue(SafeUrl.isSafeExternalWebUrl(r2PublicCdn, allowHttpInDebug = false))
        assertTrue(SafeUrl.isSafeExternalWebUrl(supabaseSignedUrl, allowHttpInDebug = false))

        val provider = ApiClientProvider()
        provider.setBaseUrl("https://www.skillflex.in/api/")
        assertEquals(r2PresignedPut, provider.resolveMediaUrl(r2PresignedPut))
        assertEquals(r2PublicCdn, provider.resolveMediaUrl(r2PublicCdn))
        assertEquals(supabaseSignedUrl, provider.resolveMediaUrl(supabaseSignedUrl))
    }

    @Test
    fun liveClassDto_andJoinResponse_inferIsInAppFromJoinUrl() {
        val provider = ApiClientProvider()
        val liveAdapter = provider.moshi.adapter(LiveClassDto::class.java)
        val inAppJson = """
            {
              "id": "cls_1",
              "title": "Group Discussion Practice",
              "status": "live",
              "scheduledAt": "2026-12-03T10:00:00Z",
              "durationMinutes": 45,
              "capacity": 30,
              "seatsTaken": 12,
              "seatsLeft": 18,
              "mentor": { "id": "m_1", "name": "Aarti Rao" },
              "canJoin": true,
              "isRegistered": true
            }
        """.trimIndent()
        val inApp = liveAdapter.fromJson(inAppJson)!!
        assertTrue(inApp.isInApp)
        assertEquals(null, inApp.attendedAt)

        val externalJson = """
            {
              "id": "cls_2",
              "title": "External Meet",
              "status": "live",
              "scheduledAt": "2026-12-03T11:00:00Z",
              "durationMinutes": 45,
              "capacity": 30,
              "seatsTaken": 10,
              "seatsLeft": 20,
              "mentor": { "id": "m_1", "name": "Aarti Rao" },
              "joinUrl": "https://meet.google.com/abc-defg-hij",
              "canJoin": true,
              "isRegistered": true,
              "attendedAt": "2026-12-03T11:05:00Z"
            }
        """.trimIndent()
        val external = liveAdapter.fromJson(externalJson)!!
        assertFalse(external.isInApp)
        assertEquals("2026-12-03T11:05:00Z", external.attendedAt)

        val joinAdapter = provider.moshi.adapter(JoinLiveClassResponse::class.java)
        val joinInApp = joinAdapter.fromJson("""{"joinUrl":null,"isInApp":true}""")!!
        assertTrue(joinInApp.isInApp)
        assertEquals(null, joinInApp.joinUrl)

        val joinExt = joinAdapter.fromJson("""{"joinUrl":"https://meet.google.com/xyz-abcd-efg"}""")!!
        assertFalse(joinExt.isInApp)
        assertEquals("https://meet.google.com/xyz-abcd-efg", joinExt.joinUrl)
    }

    @Test
    fun activityTrackerSerialization_omitsEvidenceWhenConnectedOnly() {
        val provider = ApiClientProvider()
        val checkpointsAdapter = provider.moshi.adapter(ActivityCheckpointsRequest::class.java)

        val request = ActivityCheckpointsRequest(
            version = 1,
            samples = listOf(
                ActivitySampleDto(
                    slot = 0,
                    sampledAt = "2026-12-03T10:05:30Z",
                    signal = "activity",
                    evidence = "player_progress",
                ),
                ActivitySampleDto(
                    slot = 1,
                    sampledAt = "2026-12-03T10:09:30Z",
                    signal = "connected_only",
                    evidence = "player_progress",
                ),
            ),
        )
        val json = checkpointsAdapter.toJson(request)
        assertTrue(json.contains("\"version\":1"))
        assertTrue(json.contains("\"evidence\":\"player_progress\""))
        // Ensure connected_only sample omits the evidence key completely
        val connectedSegment = json.substringAfter("\"connected_only\"")
        assertFalse(connectedSegment.contains("\"evidence\""))

        val lessonStartAdapter = provider.moshi.adapter(StartLessonActivityRequest::class.java)
        val lessonReqJson = lessonStartAdapter.toJson(StartLessonActivityRequest(lessonId = "les_123"))
        assertTrue(lessonReqJson.contains("\"lessonId\":\"les_123\""))
        assertFalse(lessonReqJson.contains("classId"))

        val classStartAdapter = provider.moshi.adapter(StartClassActivityRequest::class.java)
        val classReqJson = classStartAdapter.toJson(StartClassActivityRequest(classId = "cls_456"))
        assertTrue(classReqJson.contains("\"classId\":\"cls_456\""))
        assertFalse(classReqJson.contains("lessonId"))
    }

    @Test
    fun isoTime_andActivitySchedulingAndSignalRules_workCorrectly() {
        val anchorMs = IsoTime.parseUtcMillis("2026-12-03T10:00:00Z")!!
        val withMillis = IsoTime.parseUtcMillis("2026-12-03T10:00:00.456Z")!!
        assertEquals(anchorMs + 456L, withMillis)
        assertEquals("2026-12-03T10:00:00Z", IsoTime.formatUtcIso(anchorMs))

        val session = ActivitySessionDto(
            sessionId = "sess_1",
            serverNow = "2026-12-03T10:00:10Z",
            anchorAt = "2026-12-03T10:00:00Z",
            effectiveStartAt = "2026-12-03T10:00:00Z",
            effectiveEndAt = "2026-12-03T10:45:00Z",
            intervalSeconds = 240,
            phaseSeconds = 30,
            lateToleranceSeconds = 30,
            receiptGraceSeconds = 120,
            firstEligibleSlot = 0,
            state = "active",
        )
        assertEquals(anchorMs + 30_000L, ActivityTrackerController.slotDueServerMs(session, 0))
        assertEquals(anchorMs + 270_000L, ActivityTrackerController.slotDueServerMs(session, 1))

        val now = 1_000_000L
        val playerActive = ActivityTrackerController.classifySignal(
            nowElapsedMs = now,
            lastPlayerProgressElapsedMs = now - 25_000L,
            lastLearningInteractionElapsedMs = now - 5_000L,
        )
        assertEquals("activity", playerActive.signal)
        assertEquals("player_progress", playerActive.evidence)

        val interactionActive = ActivityTrackerController.classifySignal(
            nowElapsedMs = now,
            lastPlayerProgressElapsedMs = now - 75_000L,
            lastLearningInteractionElapsedMs = now - 15_000L,
        )
        assertEquals("activity", interactionActive.signal)
        assertEquals("learning_interaction", interactionActive.evidence)

        val connectedOnly = ActivityTrackerController.classifySignal(
            nowElapsedMs = now,
            lastPlayerProgressElapsedMs = now - 65_000L,
            lastLearningInteractionElapsedMs = now - 90_000L,
        )
        assertEquals("connected_only", connectedOnly.signal)
        assertEquals(null, connectedOnly.evidence)
    }
}
