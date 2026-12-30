package com.example.security

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs

/**
 * Persistent rate limiter for auth, sign-up, password reset, and OTP flows.
 * Stores attempt timestamps in app-private SharedPreferences so restarting the app
 * does not reset active lockouts. Server-side Firebase Auth throttling remains active too.
 */
class AuthRateLimiter private constructor(
    private val store: KeyValueStore,
    private val clockMs: () -> Long = { System.currentTimeMillis() },
) {
    interface KeyValueStore {
        fun getString(key: String, default: String): String
        fun getLong(key: String, default: Long): Long
        fun put(key: String, value: String)
        fun putLong(key: String, value: Long)
        fun remove(key: String)
    }

    private class PrefsStore(private val prefs: SharedPreferences) : KeyValueStore {
        override fun getString(key: String, default: String): String = prefs.getString(key, default).orEmpty()
        override fun getLong(key: String, default: Long): Long = prefs.getLong(key, default)
        override fun put(key: String, value: String) {
            prefs.edit().putString(key, value).apply()
        }
        override fun putLong(key: String, value: Long) {
            prefs.edit().putLong(key, value).apply()
        }
        override fun remove(key: String) {
            prefs.edit().remove(key).apply()
        }
    }

    data class LimitStatus(
        val allowed: Boolean,
        val retryAfterSeconds: Long = 0L,
        val remainingAttempts: Int = 0,
        val message: String? = null,
    )

    companion object {
        private const val PREFS_NAME = "starfire_security_limits"
        private const val WINDOW_MS = 15L * 60L * 1000L // 15 minutes
        const val MAX_LOGIN_ATTEMPTS = 5
        const val MAX_RESET_ATTEMPTS = 3
        const val RESET_COOLDOWN_MS = 60L * 1000L // 60 seconds between OTP/reset emails
        private val LOCKOUT_LADDER_SECONDS = longArrayOf(30L, 120L, 300L, 900L)

        fun fromContext(context: Context): AuthRateLimiter {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return AuthRateLimiter(PrefsStore(prefs))
        }

        /** Test-only factory using an in-memory backing store and injectable clock. */
        internal fun forTesting(clockMs: () -> Long = { System.currentTimeMillis() }): AuthRateLimiter {
            val strings = mutableMapOf<String, String>()
            val longs = mutableMapOf<String, Long>()
            val store = object : KeyValueStore {
                override fun getString(key: String, default: String): String = strings[key] ?: default
                override fun getLong(key: String, default: Long): Long = longs[key] ?: default
                override fun put(key: String, value: String) { strings[key] = value }
                override fun putLong(key: String, value: Long) { longs[key] = value }
                override fun remove(key: String) { strings.remove(key); longs.remove(key) }
            }
            return AuthRateLimiter(store, clockMs)
        }
    }

    private fun readRecentTimestamps(action: String, now: Long): MutableList<Long> {
        val raw = store.getString("ts_$action", "")
        if (raw.isBlank()) return mutableListOf()
        return raw.split(',')
            .mapNotNull { it.toLongOrNull() }
            .filter { now - it in 0L..WINDOW_MS }
            .toMutableList()
    }

    private fun writeTimestamps(action: String, list: List<Long>) {
        store.put("ts_$action", list.joinToString(","))
    }

    fun checkAllowed(action: String, maxAttempts: Int = MAX_LOGIN_ATTEMPTS): LimitStatus {
        val now = clockMs()
        val lockedUntil = store.getLong("lock_$action", 0L)
        if (lockedUntil > now) {
            val waitSec = ((lockedUntil - now) + 999L) / 1000L
            return LimitStatus(
                allowed = false,
                retryAfterSeconds = waitSec,
                remainingAttempts = 0,
                message = "Too many attempts. Please wait ${waitSec}s before trying again."
            )
        }
        val recent = readRecentTimestamps(action, now)
        if (recent.size >= maxAttempts) {
            val strikes = store.getLong("strikes_$action", 0L).toInt().coerceAtLeast(0)
            val lockSec = LOCKOUT_LADDER_SECONDS[strikes.coerceAtMost(LOCKOUT_LADDER_SECONDS.lastIndex)]
            store.putLong("lock_$action", now + lockSec * 1000L)
            store.putLong("strikes_$action", (strikes + 1).toLong())
            return LimitStatus(
                allowed = false,
                retryAfterSeconds = lockSec,
                remainingAttempts = 0,
                message = "Rate limit reached. Locked for ${lockSec}s to protect your account."
            )
        }
        return LimitStatus(
            allowed = true,
            retryAfterSeconds = 0L,
            remainingAttempts = (maxAttempts - recent.size).coerceAtLeast(0),
        )
    }

    fun recordFailure(action: String, maxAttempts: Int = MAX_LOGIN_ATTEMPTS): LimitStatus {
        val now = clockMs()
        val recent = readRecentTimestamps(action, now)
        recent.add(now)
        writeTimestamps(action, recent)
        if (recent.size >= maxAttempts) {
            val strikes = store.getLong("strikes_$action", 0L).toInt().coerceAtLeast(0)
            val lockSec = LOCKOUT_LADDER_SECONDS[strikes.coerceAtMost(LOCKOUT_LADDER_SECONDS.lastIndex)]
            store.putLong("lock_$action", now + lockSec * 1000L)
            store.putLong("strikes_$action", (strikes + 1).toLong())
            return LimitStatus(
                allowed = false,
                retryAfterSeconds = lockSec,
                remainingAttempts = 0,
                message = "Too many failed attempts. Locked for ${lockSec}s to protect your account."
            )
        }
        return LimitStatus(
            allowed = true,
            remainingAttempts = (maxAttempts - recent.size).coerceAtLeast(0),
        )
    }

    /** Records an OTP / password reset request and enforces both per-request cooldown and window cap. */
    fun recordResetOrOtpRequest(action: String = "password_reset"): LimitStatus {
        val now = clockMs()
        val status = checkAllowed(action, MAX_RESET_ATTEMPTS)
        if (!status.allowed) return status
        val recent = readRecentTimestamps(action, now)
        recent.add(now)
        writeTimestamps(action, recent)
        store.putLong("lock_$action", now + RESET_COOLDOWN_MS)
        return LimitStatus(
            allowed = true,
            retryAfterSeconds = RESET_COOLDOWN_MS / 1000L,
            remainingAttempts = (MAX_RESET_ATTEMPTS - recent.size).coerceAtLeast(0),
        )
    }

    fun reset(action: String) {
        store.remove("ts_$action")
        store.remove("lock_$action")
        store.remove("strikes_$action")
    }
}

/**
 * Cryptographic HMAC-SHA256 webhook signature verifier with constant-time comparison
 * and replay-attack timestamp validation.
 *
 * Security note: NEVER embed a production webhook signing secret inside an Android APK.
 * Payment gateways and webhooks must verify signatures on your trusted backend server
 * (e.g., Firebase Cloud Functions) before crediting coins or approving withdrawals.
 */
object WebhookSignatureVerifier {
    private const val HMAC_SHA256 = "HmacSHA256"
    const val DEFAULT_MAX_SKEW_SECONDS = 300L // 5 minutes

    sealed class VerifyResult {
        data object Valid : VerifyResult()
        data class Invalid(val reason: String) : VerifyResult()
    }

    fun computeSignatureHex(secret: String, payload: String, timestampSeconds: Long? = null): String {
        val mac = Mac.getInstance(HMAC_SHA256)
        mac.init(SecretKeySpec(secret.toByteArray(Charsets.UTF_8), HMAC_SHA256))
        val signedBody = if (timestampSeconds != null) "$timestampSeconds.$payload" else payload
        return mac.doFinal(signedBody.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }

    /**
     * Verifies a webhook payload against an expected HMAC-SHA256 signature.
     * Supports raw hex and prefixed "sha256=<hex>" headers. Fails closed on any missing input.
     */
    fun verify(
        secret: String,
        payload: String,
        signatureHeader: String?,
        timestampHeaderSeconds: Long? = null,
        nowEpochSeconds: Long = System.currentTimeMillis() / 1000L,
        maxSkewSeconds: Long = DEFAULT_MAX_SKEW_SECONDS,
    ): VerifyResult {
        if (secret.isBlank() || secret.length < 16) {
            return VerifyResult.Invalid("Webhook signing secret missing or too weak.")
        }
        val cleanSig = signatureHeader?.trim()
            ?.removePrefix("sha256=")
            ?.removePrefix("SHA256=")
            ?.lowercase()
            .orEmpty()
        if (cleanSig.length != 64 || !cleanSig.all { it in '0'..'9' || it in 'a'..'f' }) {
            return VerifyResult.Invalid("Malformed or missing webhook signature.")
        }
        if (timestampHeaderSeconds != null) {
            val skew = abs(nowEpochSeconds - timestampHeaderSeconds)
            if (skew > maxSkewSeconds) {
                return VerifyResult.Invalid("Webhook timestamp outside allowed window (${skew}s).")
            }
        }
        val expectedHex = computeSignatureHex(secret, payload, timestampHeaderSeconds)
        val matched = MessageDigest.isEqual(
            expectedHex.toByteArray(Charsets.UTF_8),
            cleanSig.toByteArray(Charsets.UTF_8),
        )
        return if (matched) VerifyResult.Valid else VerifyResult.Invalid("Signature mismatch.")
    }
}

/**
 * Redacts PII and validates external URLs to minimize data exposure in logs,
 * error payloads, and WebView/intent entry points.
 */
object SafeDataSanitizer {
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val BEARER_OR_TOKEN_REGEX = Regex("(?i)(bearer\\s+|token=|id_token=|api_key=)[A-Za-z0-9._\\-+/=]+")
    private val SECRET_KEY_PATTERN = Regex("(AIza[0-9A-Za-z_\\-]{20,}|sk-[0-9A-Za-z]{16,}|ghp_[0-9A-Za-z]{20,}|BEGIN [A-Z ]*PRIVATE KEY)")

    fun maskEmail(email: String?): String {
        val raw = email?.trim().orEmpty()
        val at = raw.indexOf('@')
        if (at <= 0 || at >= raw.lastIndex) return "***"
        val local = raw.substring(0, at)
        val domain = raw.substring(at + 1)
        val prefix = local.take(1)
        return "${prefix}***@$domain"
    }

    fun redactSensitiveText(input: String?): String {
        if (input.isNullOrBlank()) return ""
        return input
            .replace(EMAIL_REGEX) { maskEmail(it.value) }
            .replace(BEARER_OR_TOKEN_REGEX, "$1[REDACTED]")
            .replace(SECRET_KEY_PATTERN, "[SECRET_REDACTED]")
    }

    fun isSafeHttpsUrl(rawUrl: String?): Boolean {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isBlank()) return false
        val lower = trimmed.lowercase()
        if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("file:") || lower.startsWith("content:")) {
            return false
        }
        return try {
            val uri = Uri.parse(trimmed)
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    /** Detects whether a value looks like a private server secret accidentally placed in client config. */
    fun looksLikePrivateServerSecret(value: String?): Boolean {
        val raw = value?.trim().orEmpty()
        if (raw.isBlank()) return false
        if (SECRET_KEY_PATTERN.containsMatchIn(raw)) return true
        // 32-hex strings are often Agora App Certificates rather than RTC tokens (006/007...).
        return raw.length == 32 && raw.all { it in '0'..'9' || it.lowercaseChar() in 'a'..'f' }
    }
}
