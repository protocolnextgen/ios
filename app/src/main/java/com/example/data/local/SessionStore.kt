package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.i18n.AppLanguage
import com.example.security.CryptoBox
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.net.URI

private val Context.skillFlexDataStore by preferencesDataStore(name = "skillflex_session")

data class StoredSession(
    val token: String?,
    val cachedMeJson: String?,
    val baseUrl: String,
    val language: AppLanguage,
    val hasExplicitLanguage: Boolean,
    val owlFractionX: Float,
    val owlFractionY: Float,
)

class SessionStore(private val context: Context) {

    companion object {
        // Canonical production API URL (skillflex.in 308-redirects to www.skillflex.in;
        // using www directly avoids OkHttp dropping Authorization headers on cross-host redirects).
        const val DEFAULT_API_BASE_URL = "https://www.skillflex.in/api/"
        const val WEB_DASHBOARD_URL = "https://www.skillflex.in/"

        private val KEY_TOKEN = stringPreferencesKey("jwt_token")
        private val KEY_CACHED_ME = stringPreferencesKey("cached_me_json")
        private val KEY_BASE_URL = stringPreferencesKey("api_base_url")
        private val KEY_LANGUAGE = stringPreferencesKey("ui_language")
        private val KEY_OWL_X = floatPreferencesKey("owl_fraction_x")
        private val KEY_OWL_Y = floatPreferencesKey("owl_fraction_y")
        private val KEY_FCM_TOKEN = stringPreferencesKey("fcm_device_token")

        fun normalizeBaseUrl(
            raw: String,
            allowCleartextDebug: Boolean = BuildConfig.DEBUG,
        ): String {
            var cleaned = raw.trim()
            if (cleaned.isEmpty()) return DEFAULT_API_BASE_URL
            if (!cleaned.startsWith("http://", ignoreCase = true) &&
                !cleaned.startsWith("https://", ignoreCase = true)
            ) {
                cleaned = "https://$cleaned"
            }
            // In production builds, strictly require HTTPS and trusted skillflex.in hosts
            // so Bearer tokens can never be redirected to cleartext or third-party endpoints.
            if (!allowCleartextDebug) {
                if (cleaned.startsWith("http://", ignoreCase = true)) {
                    cleaned = "https://" + cleaned.substring(7)
                }
                val parsed = runCatching { URI(cleaned) }.getOrNull()
                val host = parsed?.host?.lowercase()
                val isTrustedHost = host == "skillflex.in" ||
                    (host != null && host.endsWith(".skillflex.in"))
                if (!isTrustedHost || !parsed.rawUserInfo.isNullOrEmpty()) {
                    return DEFAULT_API_BASE_URL
                }
            }
            // Upgrade apex skillflex.in to canonical www.skillflex.in so Bearer tokens survive
            // without a 308 cross-host redirect.
            cleaned = cleaned.replace(
                Regex("^https?://skillflex\\.in(/|$)", RegexOption.IGNORE_CASE),
                "https://www.skillflex.in$1",
            )
            if (!cleaned.endsWith("/")) {
                cleaned += "/"
            }
            if (!cleaned.endsWith("/api/")) {
                cleaned += "api/"
            }
            return cleaned
        }
    }

    val sessionFlow: Flow<StoredSession> = context.skillFlexDataStore.data.map { prefs ->
        val savedLang = prefs[KEY_LANGUAGE]
        val decryptedToken = CryptoBox.decrypt(prefs[KEY_TOKEN])?.takeIf { it.isNotBlank() }
        val decryptedMe = CryptoBox.decrypt(prefs[KEY_CACHED_ME])?.takeIf { it.isNotBlank() }
        StoredSession(
            token = decryptedToken,
            cachedMeJson = decryptedMe,
            baseUrl = normalizeBaseUrl(prefs[KEY_BASE_URL] ?: DEFAULT_API_BASE_URL),
            language = AppLanguage.fromCode(savedLang),
            hasExplicitLanguage = savedLang != null,
            owlFractionX = (prefs[KEY_OWL_X] ?: 1f).coerceIn(0f, 1f),
            owlFractionY = (prefs[KEY_OWL_Y] ?: 1f).coerceIn(0f, 1f),
        )
    }

    suspend fun currentSession(): StoredSession = sessionFlow.first()

    suspend fun saveToken(token: String?) {
        context.skillFlexDataStore.edit { prefs ->
            if (token.isNullOrBlank()) {
                prefs.remove(KEY_TOKEN)
            } else {
                prefs[KEY_TOKEN] = CryptoBox.encrypt(token)
            }
        }
    }

    suspend fun saveCachedMeJson(meJson: String?) {
        context.skillFlexDataStore.edit { prefs ->
            if (meJson.isNullOrBlank()) {
                prefs.remove(KEY_CACHED_ME)
            } else {
                prefs[KEY_CACHED_ME] = CryptoBox.encrypt(meJson)
            }
        }
    }

    suspend fun saveBaseUrl(url: String): String {
        val normalized = normalizeBaseUrl(url)
        context.skillFlexDataStore.edit { prefs ->
            prefs[KEY_BASE_URL] = normalized
        }
        return normalized
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.skillFlexDataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.code
        }
    }

    suspend fun saveOwlPosition(fractionX: Float, fractionY: Float) {
        context.skillFlexDataStore.edit { prefs ->
            prefs[KEY_OWL_X] = fractionX.coerceIn(0f, 1f)
            prefs[KEY_OWL_Y] = fractionY.coerceIn(0f, 1f)
        }
    }

    suspend fun saveFcmToken(token: String?) {
        context.skillFlexDataStore.edit { prefs ->
            if (token.isNullOrBlank()) {
                prefs.remove(KEY_FCM_TOKEN)
            } else {
                prefs[KEY_FCM_TOKEN] = CryptoBox.encrypt(token)
            }
        }
    }

    suspend fun getFcmToken(): String? {
        val prefs = context.skillFlexDataStore.data.first()
        return CryptoBox.decrypt(prefs[KEY_FCM_TOKEN])?.takeIf { it.isNotBlank() }
    }

    suspend fun clearAuth() {
        context.skillFlexDataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_CACHED_ME)
        }
    }
}
