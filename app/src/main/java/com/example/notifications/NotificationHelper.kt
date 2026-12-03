package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.i18n.AppLanguage
import com.example.i18n.SkillFlexStrings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object NotificationHelper {

    const val CHANNEL_MENTOR_FEEDBACK = "mentor_feedback"
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val EXTRA_FEEDBACK_ID = "extra_feedback_id"
    const val TAB_FEEDBACK = "feedback"

    private val _feedbackRefreshEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    val feedbackRefreshEvents: SharedFlow<Unit> = _feedbackRefreshEvents.asSharedFlow()

    private val _deepLinkTabEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val deepLinkTabEvents: SharedFlow<String> = _deepLinkTabEvents.asSharedFlow()

    fun emitFeedbackRefresh() {
        _feedbackRefreshEvents.tryEmit(Unit)
    }

    fun emitDeepLinkTab(tabRoute: String) {
        _deepLinkTabEvents.tryEmit(tabRoute)
    }

    fun handleLaunchIntent(intent: Intent?) {
        if (intent == null) return
        val targetTab = intent.getStringExtra(EXTRA_OPEN_TAB)?.takeIf { it.isNotBlank() }
            ?: intent.getStringExtra("route")?.takeIf { it.isNotBlank() }
            ?: intent.getStringExtra("tab")?.takeIf { it.isNotBlank() }
        val eventType = intent.getStringExtra("type")?.lowercase()
        val hasFeedbackExtra = intent.hasExtra(EXTRA_FEEDBACK_ID) ||
            intent.hasExtra("feedbackId") ||
            intent.hasExtra("feedback_id") ||
            intent.hasExtra("submissionId") ||
            intent.hasExtra("submission_id")
        val isFeedbackNotification = targetTab == TAB_FEEDBACK ||
            hasFeedbackExtra ||
            eventType in setOf("mentor_feedback", "feedback_saved", "assessment_saved", "feedback")

        if (isFeedbackNotification) {
            emitDeepLinkTab(TAB_FEEDBACK)
            emitFeedbackRefresh()
        }
    }

    fun ensureChannels(context: Context, language: AppLanguage = AppLanguage.EN) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = manager.getNotificationChannel(CHANNEL_MENTOR_FEEDBACK)
        val channelName = SkillFlexStrings.t("notif.channel_feedback_name", language)
        val channelDesc = SkillFlexStrings.t("notif.channel_feedback_desc", language)
        if (existing == null || existing.name.toString() != channelName) {
            val channel = NotificationChannel(
                CHANNEL_MENTOR_FEEDBACK,
                channelName,
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = channelDesc
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun showMentorFeedbackNotification(
        context: Context,
        title: String,
        body: String,
        feedbackId: String? = null,
        language: AppLanguage = AppLanguage.EN,
    ) {
        ensureChannels(context, language)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_FEEDBACK)
            if (!feedbackId.isNullOrBlank()) {
                putExtra(EXTRA_FEEDBACK_ID, feedbackId)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            feedbackId?.hashCode() ?: 1001,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_MENTOR_FEEDBACK)
            .setSmallIcon(R.drawable.ic_notification_owl)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            val id = feedbackId?.hashCode() ?: (System.currentTimeMillis() and 0x7FFFFFFF).toInt()
            NotificationManagerCompat.from(context).notify(id, notification)
        }
    }
}
