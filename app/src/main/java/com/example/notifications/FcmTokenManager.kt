package com.example.notifications

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.data.repository.SkillFlexRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object FcmTokenManager {

    private const val TAG = "FcmTokenManager"

    fun isFirebaseConfigured(context: Context): Boolean {
        return runCatching {
            FirebaseApp.getApps(context.applicationContext).isNotEmpty() ||
                FirebaseApp.initializeApp(context.applicationContext) != null
        }.getOrDefault(false)
    }

    suspend fun fetchCurrentToken(context: Context): String? {
        if (!isFirebaseConfigured(context)) {
            if (BuildConfig.DEBUG) {
                Log.i(TAG, "FirebaseApp is not configured yet (add app/google-services.json to enable FCM).")
            }
            return null
        }
        return suspendCancellableCoroutine { cont ->
            runCatching {
                FirebaseMessaging.getInstance().token
                    .addOnCompleteListener { task ->
                        if (cont.isActive) {
                            if (task.isSuccessful) {
                                cont.resume(task.result)
                            } else {
                                if (BuildConfig.DEBUG) {
                                    Log.w(TAG, "Failed to retrieve FCM token", task.exception)
                                }
                                cont.resume(null)
                            }
                        }
                    }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    suspend fun syncTokenWithBackend(context: Context, repository: SkillFlexRepository) {
        val token = fetchCurrentToken(context) ?: return
        repository.registerFcmToken(
            token = token,
            appVersion = BuildConfig.VERSION_NAME,
        )
    }
}
