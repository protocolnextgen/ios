package com.example.notifications

import com.example.BuildConfig
import com.example.data.local.SessionStore
import com.example.data.remote.ApiClientProvider
import com.example.data.repository.SkillFlexRepository
import com.example.i18n.SkillFlexStrings
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class SkillFlexMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        serviceScope.launch {
            val sessionStore = SessionStore(applicationContext)
            val clientProvider = ApiClientProvider()
            val repository = SkillFlexRepository(sessionStore, clientProvider)
            repository.initializeFromStore()
            repository.registerFcmToken(token = token, appVersion = BuildConfig.VERSION_NAME)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        serviceScope.launch {
            val stored = runCatching { SessionStore(applicationContext).currentSession() }.getOrNull()
            val language = stored?.language ?: com.example.i18n.AppLanguage.EN

            val data = message.data
            val title = message.notification?.title?.takeIf { it.isNotBlank() }
                ?: data["title"]?.takeIf { it.isNotBlank() }
                ?: SkillFlexStrings.t("notif.default_feedback_title", language)
            val body = message.notification?.body?.takeIf { it.isNotBlank() }
                ?: data["body"]?.takeIf { it.isNotBlank() }
                ?: data["message"]?.takeIf { it.isNotBlank() }
                ?: SkillFlexStrings.t("notif.default_feedback_body", language)
            val feedbackId = data["feedbackId"]
                ?: data["feedback_id"]
                ?: data["submissionId"]
                ?: data["submission_id"]
                ?: data["assignmentId"]
                ?: data["assignment_id"]

            NotificationHelper.showMentorFeedbackNotification(
                context = applicationContext,
                title = title,
                body = body,
                feedbackId = feedbackId,
                language = language,
            )
            NotificationHelper.emitFeedbackRefresh()
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
