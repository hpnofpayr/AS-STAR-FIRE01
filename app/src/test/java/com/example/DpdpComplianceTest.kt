package com.example

import com.example.security.BreachStatus
import com.example.security.DpdpAgeCalculator
import com.example.security.DpdpConsentState
import com.example.security.DpdpPolicy
import com.example.security.ParentalConsentStatus
import com.example.security.SecurityBreachReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DpdpComplianceTest {

    private fun utcMillis(year: Int, month: Int, day: Int): Long {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun ageGate_blocksUnder18_andAllows18Plus() {
        val now = utcMillis(2026, 12, 30)
        // 17 years, 364 days old -> minor
        assertTrue(DpdpAgeCalculator.isMinor(2008, 12, 31, now))
        assertEquals(17, DpdpAgeCalculator.calculateAgeYears(2008, 12, 31, now))
        // Exactly 18 years old -> adult
        assertFalse(DpdpAgeCalculator.isMinor(2008, 12, 30, now))
        assertEquals(18, DpdpAgeCalculator.calculateAgeYears(2008, 12, 30, now))
        // Invalid future DOB -> rejected (-1)
        assertEquals(-1, DpdpAgeCalculator.calculateAgeYears(2030, 1, 1, now))
    }

    @Test
    fun guardianEmail_validatesProperly() {
        assertTrue(DpdpAgeCalculator.isValidGuardianEmail("parent@example.com"))
        assertFalse(DpdpAgeCalculator.isValidGuardianEmail("not-an-email"))
        assertFalse(DpdpAgeCalculator.isValidGuardianEmail(""))
    }

    @Test
    fun consentDefaults_failClosed_andDisableSessionReplay() {
        val defaults = DpdpConsentState()
        assertTrue(defaults.requiresOnboardingGate)
        assertFalse(defaults.analyticsConsent)
        assertFalse(defaults.sessionReplayConsent)
        assertFalse(defaults.biometricConsent)
        assertFalse(defaults.marketingConsent)
        assertFalse(defaults.isTrackingAllowed)
        assertFalse(defaults.isBiometricAllowed)
    }

    @Test
    fun minorState_blocksTrackingAndBiometrics() {
        val minor = DpdpConsentState(
            userId = "u1",
            ageVerified = true,
            isMinor = true,
            parentalConsentStatus = ParentalConsentStatus.PENDING_VERIFICATION.name,
            consentAccepted = true,
            analyticsConsent = true,
            biometricConsent = true,
        )
        assertTrue(minor.isMinorBlocked)
        assertFalse(minor.isTrackingAllowed)
        assertFalse(minor.isBiometricAllowed)
    }

    @Test
    fun breachReport_enforces72HourDeadlineAndOverdueCheck() {
        val discovered = 1_000_000_000L
        val deadline = discovered + DpdpPolicy.BREACH_REPORT_WINDOW_MS
        val report = SecurityBreachReport(
            id = "br_test",
            title = "Test incident",
            discoveredAtMs = discovered,
            deadline72hMs = deadline,
            status = BreachStatus.DETECTED.name,
        )
        assertEquals(24L, report.remainingHours(discovered + 48L * 60L * 60L * 1000L))
        assertFalse(report.isOverdue(discovered + 71L * 60L * 60L * 1000L))
        assertTrue(report.isOverdue(discovered + 73L * 60L * 60L * 1000L))

        val resolved = report.copy(status = BreachStatus.RESOLVED.name)
        assertFalse(resolved.isOverdue(discovered + 100L * 60L * 60L * 1000L))
    }
}
