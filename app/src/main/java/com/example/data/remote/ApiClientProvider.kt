package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.SessionStore
import com.example.data.model.ActivitySampleJsonAdapter
import com.example.data.model.ApiErrorEnvelope
import com.example.security.SafeUrl
import com.squareup.moshi.Moshi
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.SSLException

class ApiException(
    val statusCode: Int,
    override val message: String,
    val code: String? = null,
) : Exception(message)

class ApiClientProvider {

    companion object {
        const val BASE_URL = "https://skillflex.in/api/"
    }

    val moshi: Moshi = Moshi.Builder()
        .add(ActivitySampleJsonAdapter())
        .build()

    private val tokenRef = AtomicReference<String?>(null)
    private val baseUrlRef = AtomicReference(SessionStore.DEFAULT_API_BASE_URL)
    private val onUnauthorizedRef = AtomicReference<(() -> Unit)?>(null)

    @Volatile
    private var cachedBaseUrl: String = ""

    @Volatile
    private var cachedApi: SkillFlexApi? = null

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val connectionSpecsForBuild = if (BuildConfig.DEBUG) {
        listOf(ConnectionSpec.MODERN_TLS, ConnectionSpec.CLEARTEXT)
    } else {
        listOf(ConnectionSpec.MODERN_TLS)
    }

    private val apiOkHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectionSpecs(connectionSpecsForBuild)
        .followRedirects(false)
        .followSslRedirects(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val original = chain.request()
            val token = tokenRef.get()
            val builder = original.newBuilder()
                .header("Accept", "application/json")
            if (!token.isNullOrBlank()) {
                builder.header("Authorization", "Bearer $token")
            }
            val response = chain.proceed(builder.build())
            val path = original.url.encodedPath
            if (response.code == 401 &&
                !path.endsWith("/auth/login") &&
                !path.endsWith("/auth/register")
            ) {
                tokenRef.set(null)
                onUnauthorizedRef.get()?.invoke()
            }
            response
        }
        .addInterceptor(loggingInterceptor)
        .build()

    // Dedicated client for signed direct PUT uploads (Cloudflare R2 / Supabase Storage).
    // Never attaches SkillFlex JWT Authorization headers — object storage validates SigV4 query params only.
    val directStorageClient: OkHttpClient = OkHttpClient.Builder()
        .connectionSpecs(connectionSpecsForBuild)
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(180, TimeUnit.SECONDS)
        .build()

    fun setToken(token: String?) {
        tokenRef.set(token?.takeIf { it.isNotBlank() })
    }

    fun getToken(): String? = tokenRef.get()

    fun setBaseUrl(rawUrl: String): String {
        val normalized = SessionStore.normalizeBaseUrl(rawUrl)
        baseUrlRef.set(normalized)
        return normalized
    }

    fun getBaseUrl(): String = baseUrlRef.get()

    fun setOnUnauthorized(listener: (() -> Unit)?) {
        onUnauthorizedRef.set(listener)
    }

    fun createService(baseUrl: String = BASE_URL): SkillFlexApi {
        val cleaned = if (BuildConfig.DEBUG) {
            baseUrl.trim().let { if (it.endsWith("/")) it else "$it/" }
        } else {
            SessionStore.normalizeBaseUrl(baseUrl, allowCleartextDebug = false)
        }
        return Retrofit.Builder()
            .baseUrl(cleaned)
            .client(apiOkHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SkillFlexApi::class.java)
    }

    fun api(): SkillFlexApi {
        val targetUrl = baseUrlRef.get()
        val existing = cachedApi
        if (existing != null && cachedBaseUrl == targetUrl) {
            return existing
        }
        synchronized(this) {
            val recheck = cachedApi
            if (recheck != null && cachedBaseUrl == targetUrl) {
                return recheck
            }
            val created = createService(targetUrl)
            cachedBaseUrl = targetUrl
            cachedApi = created
            return created
        }
    }

    fun resolveMediaUrl(rawUrl: String?): String? {
        if (rawUrl.isNullOrBlank()) return null
        val trimmed = rawUrl.trim()
        if (trimmed.contains("://") || trimmed.startsWith("javascript:", ignoreCase = true) ||
            trimmed.startsWith("file:", ignoreCase = true) ||
            trimmed.startsWith("content:", ignoreCase = true)
        ) {
            return trimmed.takeIf { SafeUrl.isSafeExternalWebUrl(it) }
        }
        val origin = getBaseUrl()
            .removeSuffix("api/")
            .trimEnd('/')
        val cleanPath = if (trimmed.startsWith("/")) trimmed else "/$trimmed"
        val resolved = "$origin$cleanPath"
        return resolved.takeIf { SafeUrl.isSafeExternalWebUrl(it) }
    }

    fun probeHealth(rawBaseUrl: String): Pair<Int, String> {
        val normalized = SessionStore.normalizeBaseUrl(rawBaseUrl)
        val request = Request.Builder()
            .url("${normalized}health")
            .header("Accept", "application/json")
            .get()
            .build()
        apiOkHttpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            return response.code to body
        }
    }

    fun toApiException(throwable: Throwable): ApiException {
        if (throwable is ApiException) return throwable
        if (throwable is HttpException) {
            val status = throwable.code()
            val rawBody = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
            val parsed = rawBody?.let {
                runCatching { moshi.adapter(ApiErrorEnvelope::class.java).fromJson(it) }.getOrNull()
            }
            val message = parsed?.error?.message?.takeIf { it.isNotBlank() }
                ?: when (status) {
                    401 -> "Your session expired. Please sign in again."
                    403 -> "You do not have permission for this action."
                    404 -> "Requested item was not found on the server."
                    in 500..599 -> "The SkillFlex server returned an error ($status). Please try again."
                    else -> "Request failed ($status)."
                }
            return ApiException(status, message, parsed?.error?.code)
        }
        if (throwable is SSLException) {
            return ApiException(
                statusCode = 0,
                message = "Secure connection could not be verified. Please check your network and try again.",
                code = "TLS_ERROR",
            )
        }
        if (throwable is IOException) {
            return ApiException(
                statusCode = 0,
                message = "Could not reach the SkillFlex server. Check your internet connection and try again.",
                code = "NETWORK_ERROR",
            )
        }
        return ApiException(
            statusCode = -1,
            message = if (BuildConfig.DEBUG) {
                throwable.message ?: "Something went wrong. Please try again."
            } else {
                "Something went wrong. Please try again."
            },
        )
    }
}
