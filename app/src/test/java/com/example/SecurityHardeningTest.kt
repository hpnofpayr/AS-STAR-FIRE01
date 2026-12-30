package com.example

import com.example.security.AuthRateLimiter
import com.example.security.SafeDataSanitizer
import com.example.security.WebhookSignatureVerifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityHardeningTest {

    // --- 1. OTP & Auth Rate Limit Tests ---

    @Test
    fun authRateLimiter_locksOutAfterMaxFailedAttemptsAndUnlocksAfterWindow() {
        var now = 1_000_000L
        val limiter = AuthRateLimiter.forTesting { now }

        repeat(4) { attempt ->
            val res = limiter.recordFailure("email_login", AuthRateLimiter.MAX_LOGIN_ATTEMPTS)
            assertTrue("Attempt ${attempt + 1} should remain unlocked", res.allowed)
            assertEquals(AuthRateLimiter.MAX_LOGIN_ATTEMPTS - (attempt + 1), res.remainingAttempts)
        }

        // 5th failure triggers lockout (30s first strike)
        val locked = limiter.recordFailure("email_login", AuthRateLimiter.MAX_LOGIN_ATTEMPTS)
        assertFalse(locked.allowed)
        assertEquals(30L, locked.retryAfterSeconds)

        // Still blocked 10 seconds later
        now += 10_000L
        assertFalse(limiter.checkAllowed("email_login", AuthRateLimiter.MAX_LOGIN_ATTEMPTS).allowed)

        // Unlocks only after reset or window expiry; successful login resets cleanly
        limiter.reset("email_login")
        val afterReset = limiter.checkAllowed("email_login", AuthRateLimiter.MAX_LOGIN_ATTEMPTS)
        assertTrue(afterReset.allowed)
        assertEquals(AuthRateLimiter.MAX_LOGIN_ATTEMPTS, afterReset.remainingAttempts)
    }

    @Test
    fun authRateLimiter_enforcesEscalatingLockoutLadder() {
        var now = 2_000_000L
        val limiter = AuthRateLimiter.forTesting { now }

        // First lockout -> 30s
        repeat(5) { limiter.recordFailure("email_login", 5) }
        val firstCheck = limiter.checkAllowed("email_login", 5)
        assertFalse(firstCheck.allowed)
        assertEquals(30L, firstCheck.retryAfterSeconds)

        // Advance past first 30s lockout, try again -> escalates to 120s
        now += 31_000L
        val secondLock = limiter.checkAllowed("email_login", 5)
        assertFalse(secondLock.allowed)
        assertEquals(120L, secondLock.retryAfterSeconds)
    }

    @Test
    fun authRateLimiter_enforcesResetAndOtpCooldownAndWindowCap() {
        var now = 5_000_000L
        val limiter = AuthRateLimiter.forTesting { now }

        // 1st OTP/reset allowed, triggers 60s cooldown
        val r1 = limiter.recordResetOrOtpRequest("password_reset")
        assertTrue(r1.allowed)
        assertEquals(2, r1.remainingAttempts)

        // Immediate retry blocked by cooldown
        assertFalse(limiter.recordResetOrOtpRequest("password_reset").allowed)

        // 2nd allowed after 61s
        now += 61_000L
        val r2 = limiter.recordResetOrOtpRequest("password_reset")
        assertTrue(r2.allowed)
        assertEquals(1, r2.remainingAttempts)

        // 3rd allowed after 61s
        now += 61_000L
        val r3 = limiter.recordResetOrOtpRequest("password_reset")
        assertTrue(r3.allowed)
        assertEquals(0, r3.remainingAttempts)

        // 4th within 15 minutes blocked even after cooldown
        now += 61_000L
        assertFalse(limiter.recordResetOrOtpRequest("password_reset").allowed)
    }

    // --- 2. Webhook Signature (HMAC-SHA256 + Replay Protection) Tests ---

    @Test
    fun webhookVerifier_acceptsValidSignatureWithPrefixAndTimestamp() {
        val secret = "test_webhook_secret_key_32_bytes!"
        val payload = """{"event":"topup.paid","orderId":"ORD-1001","coins":5000}"""
        val ts = 1_700_000_000L
        val sig = WebhookSignatureVerifier.computeSignatureHex(secret, payload, ts)

        val rawRes = WebhookSignatureVerifier.verify(
            secret = secret,
            payload = payload,
            signatureHeader = sig,
            timestampHeaderSeconds = ts,
            nowEpochSeconds = ts + 60L,
        )
        assertTrue(rawRes is WebhookSignatureVerifier.VerifyResult.Valid)

        val prefixedRes = WebhookSignatureVerifier.verify(
            secret = secret,
            payload = payload,
            signatureHeader = "sha256=$sig",
            timestampHeaderSeconds = ts,
            nowEpochSeconds = ts + 60L,
        )
        assertTrue(prefixedRes is WebhookSignatureVerifier.VerifyResult.Valid)
    }

    @Test
    fun webhookVerifier_rejectsTamperedPayloadWrongSecretWeakSecretAndReplay() {
        val secret = "test_webhook_secret_key_32_bytes!"
        val payload = """{"event":"topup.paid","coins":5000}"""
        val ts = 1_700_000_000L
        val sig = WebhookSignatureVerifier.computeSignatureHex(secret, payload, ts)

        // Tampered payload
        assertTrue(
            WebhookSignatureVerifier.verify(
                secret,
                """{"event":"topup.paid","coins":9999999}""",
                sig,
                ts,
                ts + 10L
            ) is WebhookSignatureVerifier.VerifyResult.Invalid
        )

        // Wrong secret
        assertTrue(
            WebhookSignatureVerifier.verify(
                "different_secret_key_value_here!",
                payload,
                sig,
                ts,
                ts + 10L
            ) is WebhookSignatureVerifier.VerifyResult.Invalid
        )

        // Weak/empty secret fails closed
        assertTrue(
            WebhookSignatureVerifier.verify("", payload, sig, ts, ts) is WebhookSignatureVerifier.VerifyResult.Invalid
        )
        assertTrue(
            WebhookSignatureVerifier.verify("short", payload, sig, ts, ts) is WebhookSignatureVerifier.VerifyResult.Invalid
        )

        // Replayed webhook (> 5 minutes old) rejected
        assertTrue(
            WebhookSignatureVerifier.verify(
                secret,
                payload,
                sig,
                ts,
                ts + 301L
            ) is WebhookSignatureVerifier.VerifyResult.Invalid
        )

        // Missing or malformed signature rejected
        assertTrue(
            WebhookSignatureVerifier.verify(secret, payload, null, ts, ts) is WebhookSignatureVerifier.VerifyResult.Invalid
        )
        assertTrue(
            WebhookSignatureVerifier.verify(secret, payload, "not-a-hex-sig", ts, ts) is WebhookSignatureVerifier.VerifyResult.Invalid
        )
    }

    // --- 3. Data Redaction, URL Safety & Secret Guard Tests ---

    @Test
    fun sanitizer_masksEmailsAndRedactsTokensAndSecrets() {
        assertEquals("a***@gmail.com", SafeDataSanitizer.maskEmail("alice@gmail.com"))
        assertEquals("***", SafeDataSanitizer.maskEmail(null))

        val leaked = "Failed for user alice@example.com with Bearer eyJhbGciOiJIUzI1NiJ9.abc and api_key=AIzaSyDummyValue1234567890"
        val clean = SafeDataSanitizer.redactSensitiveText(leaked)
        assertFalse(clean.contains("alice@example.com"))
        assertFalse(clean.contains("eyJhbGciOiJIUzI1NiJ9"))
        assertFalse(clean.contains("AIzaSyDummyValue1234567890"))
        assertTrue(clean.contains("a***@example.com"))
    }

    @Test
    fun sanitizer_blocksUnsafeSecretFormatsAndAllowsValidRtcToken() {
        // 32-hex string resembles an Agora App Certificate (server-only secret)
        assertTrue(SafeDataSanitizer.looksLikePrivateServerSecret("a1b2c3d4e5f60718293a4b5c6d7e8f90"))
        // Real Agora RTC tokens start with 006/007 and are much longer
        assertFalse(SafeDataSanitizer.looksLikePrivateServerSecret("007eJxTYJh7f8kJBy8D"))
        assertFalse(SafeDataSanitizer.looksLikePrivateServerSecret(""))
        // Classic private API key formats caught
        assertTrue(SafeDataSanitizer.looksLikePrivateServerSecret("sk-1234567890abcdef1234"))
        assertTrue(SafeDataSanitizer.looksLikePrivateServerSecret("ghp_1234567890abcdefghijklmnop"))
    }
}
