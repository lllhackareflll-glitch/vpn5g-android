package com.v2ray.ang.handler.vpn5g

import com.v2ray.ang.AppConfig
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Per-user cumulative GB usage sync (v1.1.42, item 3).
 *
 * Ownership: this object owns ONLY the usage REST transport to the
 * `vpn5g_usage` table. [Vpn5gVolumeStore] remains the counter's source of
 * truth (the :daemon speed job writes it, the UI reads it), and
 * [Vpn5gSubscriptionStatus] owns the subscription row — the restore hook
 * there only merges the fetched server bytes into
 * `volumeUsedServerBytes`, which `ensureGrant` already seeds from.
 * The server value is a restore baseline only: max-merged, never blindly
 * overwritten, and only for the CURRENT grant key (a new grant starts a
 * new row, so a new plan never inherits the old grant's bytes).
 *
 * Transport is raw OkHttp + anon key + user JWT, the same pattern as
 * [Vpn5gSubscriptionStatus.fetchOwnRow] (no supabase-kt library). RLS on
 * the table restricts every row to its own JWT email; the anon key alone
 * reads nothing. Every call is best-effort and fail-open: a failure
 * returns null/false and never throws, so a sync problem can never block
 * connect/disconnect/startup.
 */
object Vpn5gUsageSync {

    private val JSON = "application/json; charset=utf-8".toMediaType()
    private const val TIMEOUT_MS = 15_000L

    /** Cumulative server bytes for [grantKey], or null on any failure / no row. */
    suspend fun fetchUsage(
        session: Vpn5gAuthService.Vpn5gAuthSession,
        grantKey: String,
    ): Long? = withContext(Dispatchers.IO) {
        val email = session.email?.takeIf { it.isNotBlank() } ?: return@withContext null
        if (grantKey.isBlank()) return@withContext null
        val token = Vpn5gAuthService.freshSession(session)?.accessToken
            ?: session.accessToken
        if (token.isNullOrBlank()) return@withContext null
        try {
            val url = Vpn5gAuthConfig.SUPABASE_URL.trimEnd('/') +
                "/rest/v1/vpn5g_usage" +
                "?select=used_bytes" +
                "&email=eq.${URLEncoder.encode(email, "UTF-8")}" +
                "&grant_key=eq.${URLEncoder.encode(grantKey, "UTF-8")}" +
                "&limit=1"
            val request = Request.Builder()
                .url(url)
                .header("apikey", Vpn5gAuthConfig.SUPABASE_ANON_KEY)
                .header("Authorization", "Bearer $token")
                .get()
                .build()
            client().newCall(request).execute().use { response ->
                if (response.code !in 200..299) {
                    LogUtil.e(
                        AppConfig.TAG,
                        "Vpn5gUsageSync: fetch usage HTTP ${response.code}",
                    )
                    return@withContext null
                }
                parseUsageBytes(response.body?.string().orEmpty())
            }
        } catch (e: Exception) {
            LogUtil.e(AppConfig.TAG, "Vpn5gUsageSync: fetch usage failed", e)
            null
        }
    }

    /**
     * Reports the local counter for [grantKey] (upsert on
     * (email, grant_key)). True on HTTP 2xx, false on any failure —
     * the caller never blocks on this. The server keeps the max of
     * what it has and what is sent: the app sends
     * `max(local, lastFetchedServer)` so a report can never move the
     * stored value backwards.
     */
    suspend fun reportUsage(
        session: Vpn5gAuthService.Vpn5gAuthSession,
        grantKey: String,
        usedBytes: Long,
    ): Boolean = withContext(Dispatchers.IO) {
        val email = session.email?.takeIf { it.isNotBlank() } ?: return@withContext false
        if (grantKey.isBlank() || usedBytes < 0L) return@withContext false
        val token = Vpn5gAuthService.freshSession(session)?.accessToken
            ?: session.accessToken
        if (token.isNullOrBlank()) return@withContext false
        try {
            val body = "{\"email\":\"${jsonEscape(email)}\"," +
                "\"grant_key\":\"${jsonEscape(grantKey)}\"," +
                "\"used_bytes\":$usedBytes}"
            val request = Request.Builder()
                .url(
                    Vpn5gAuthConfig.SUPABASE_URL.trimEnd('/') +
                        "/rest/v1/vpn5g_usage?on-conflict=email,grant_key"
                )
                .header("apikey", Vpn5gAuthConfig.SUPABASE_ANON_KEY)
                .header("Authorization", "Bearer $token")
                .header("Prefer", "resolution=merge-duplicates")
                .post(body.toRequestBody(JSON))
                .build()
            client().newCall(request).execute().use { response ->
                if (response.code !in 200..299) {
                    LogUtil.e(
                        AppConfig.TAG,
                        "Vpn5gUsageSync: report usage HTTP ${response.code}",
                    )
                    return@withContext false
                }
                true
            }
        } catch (e: Exception) {
            LogUtil.e(AppConfig.TAG, "Vpn5gUsageSync: report usage failed", e)
            false
        }
    }

    /**
     * Parses the `used_bytes` of the first row in a PostgREST array body
     * (`[{"used_bytes":123}]`); null for an empty array, a missing field,
     * or a malformed body. Pure, JVM-tested.
     */
    fun parseUsageBytes(body: String): Long? {
        val trimmed = body.trim()
        if (trimmed.isEmpty() || trimmed == "[]") return null
        return Regex("\"used_bytes\"\\s*:\\s*([0-9]+)")
            .find(trimmed)?.groupValues?.get(1)?.toLongOrNull()
    }

    /**
     * Restore merge (pure, JVM-tested): the larger of the local seed and
     * the server value wins; null when neither side has a value — the
     * caller then leaves the counter at 0, as before.
     */
    fun mergeUsageBytes(localBytes: Long?, serverBytes: Long?): Long? {
        if (localBytes == null && serverBytes == null) return null
        return maxOf(localBytes ?: 0L, serverBytes ?: 0L)
    }

    private fun jsonEscape(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")

    private fun client(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(TIMEOUT_MS, TimeUnit.MILLISECONDS)
        .readTimeout(TIMEOUT_MS, TimeUnit.MILLISECONDS)
        .build()
}
