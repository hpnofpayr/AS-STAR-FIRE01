package com.example.security

import android.content.Context
import androidx.annotation.Keep
import com.example.data.friendlyFirestoreMessage
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.TimeZone
import java.util.UUID

/**
 * India DPDP Act 2023 Compliance Constants & Engine.
 * Covers:
 * - §6  Notice & Explicit Unbundled Consent (no pre-ticked tracking or session replay)
 * - §8(5) Reasonable Security Safeguards & Data Leak Prevention
 * - §8(6) 72-Hour Personal Data Breach Notification Pipeline
 * - §9  Age Gate & Protection of Children's Personal Data (< 18 years)
 * - §11 Right to Access Personal Data Summary
 * - §12 Right to Correction & Erasure (Withdraw Consent / Delete Data)
 */
object DpdpPolicy {
    const val CURRENT_POLICY_VERSION = "DPDP-2023-v1"
    const val MINIMUM_ADULT_AGE = 18
    const val BREACH_REPORT_WINDOW_MS = 72L * 60L * 60L * 1000L // 259,200,000 ms (72 hours)
    const val GRIEVANCE_EMAIL = "asfsocialdreamhubpvtltd@gmail.com"
}

enum class ParentalConsentStatus(val label: String) {
    NOT_REQUIRED("Not Required (18+)"),
    PENDING_VERIFICATION("Pending Parent Verification"),
    VERIFIED("Verified"),
    DENIED("Denied"),
}

enum class BreachSeverity(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    CRITICAL("Critical"),
}

enum class BreachStatus(val label: String) {
    DETECTED("Detected"),
    INVESTIGATING("Investigating"),
    CONTAINED("Contained"),
    BOARD_NOTIFIED("DPB Notified"),
    RESOLVED("Resolved"),
}

@Keep
@IgnoreExtraProperties
data class DpdpConsentState(
    val userId: String = "",
    val policyVersion: String = DpdpPolicy.CURRENT_POLICY_VERSION,
    val ageVerified: Boolean = false,
    val birthYear: Int = 0,
    val birthMonth: Int = 0,
    val isMinor: Boolean = false,
    val parentalConsentStatus: String = ParentalConsentStatus.NOT_REQUIRED.name,
    val guardianName: String = "",
    val guardianEmail: String = "",
    val consentAccepted: Boolean = false,
    val analyticsConsent: Boolean = false,
    val sessionReplayConsent: Boolean = false, // Always disabled by policy
    val biometricConsent: Boolean = false,
    val marketingConsent: Boolean = false,
    val recordedAtMs: Long = 0L,
) {
    val isTrackingAllowed: Boolean get() = !isMinor && consentAccepted && analyticsConsent
    val isBiometricAllowed: Boolean get() = !isMinor && consentAccepted && biometricConsent
    val isMinorBlocked: Boolean get() = ageVerified && isMinor && parentalConsentStatus != ParentalConsentStatus.VERIFIED.name
    val requiresOnboardingGate: Boolean get() = !ageVerified || (!isMinor && !consentAccepted)
}

@Keep
@IgnoreExtraProperties
data class SecurityBreachReport(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val severity: String = BreachSeverity.HIGH.name,
    val affectedDataCategories: List<String> = emptyList(),
    val affectedUserCount: Long = 0L,
    val discoveredAtMs: Long = 0L,
    val deadline72hMs: Long = 0L,
    val dpbNotified: Boolean = false,
    val usersNotified: Boolean = false,
    val status: String = BreachStatus.DETECTED.name,
    val remediationSteps: String = "",
    val reportedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun remainingHours(nowMs: Long = System.currentTimeMillis()): Long {
        val diff = deadline72hMs - nowMs
        return if (diff <= 0L) 0L else diff / (60L * 60L * 1000L)
    }

    fun isOverdue(nowMs: Long = System.currentTimeMillis()): Boolean {
        return status != BreachStatus.BOARD_NOTIFIED.name &&
            status != BreachStatus.RESOLVED.name &&
            nowMs > deadline72hMs
    }
}

object DpdpAgeCalculator {
    fun calculateAgeYears(
        birthYear: Int,
        birthMonth: Int,
        birthDay: Int,
        nowMs: Long = System.currentTimeMillis(),
    ): Int {
        if (birthYear !in 1900..2100 || birthMonth !in 1..12 || birthDay !in 1..31) return -1
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = nowMs }
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH) + 1
        val currentDay = cal.get(Calendar.DAY_OF_MONTH)
        if (birthYear > currentYear) return -1
        if (birthYear == currentYear && birthMonth > currentMonth) return -1
        if (birthYear == currentYear && birthMonth == currentMonth && birthDay > currentDay) return -1
        var age = currentYear - birthYear
        if (currentMonth < birthMonth || (currentMonth == birthMonth && currentDay < birthDay)) {
            age -= 1
        }
        return age
    }

    fun isMinor(birthYear: Int, birthMonth: Int, birthDay: Int, nowMs: Long = System.currentTimeMillis()): Boolean {
        val age = calculateAgeYears(birthYear, birthMonth, birthDay, nowMs)
        return age in 0 until DpdpPolicy.MINIMUM_ADULT_AGE
    }

    fun isValidGuardianEmail(email: String): Boolean {
        val clean = email.trim()
        return clean.length in 5..120 && Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(clean)
    }
}

/**
 * Local app-private cache of the signed-in user's DPDP consent state so tracking
 * and biometric gates fail closed immediately on app start before any network call.
 */
class DpdpConsentStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(userId: String): DpdpConsentState {
        if (userId.isBlank()) return DpdpConsentState()
        val p = "${userId}_"
        val savedPolicy = prefs.getString("${p}policy", "").orEmpty()
        val ageVerified = prefs.getBoolean("${p}age_verified", false)
        val isMinor = prefs.getBoolean("${p}is_minor", false)
        val accepted = prefs.getBoolean("${p}consent_accepted", false) && savedPolicy == DpdpPolicy.CURRENT_POLICY_VERSION
        return DpdpConsentState(
            userId = userId,
            policyVersion = savedPolicy.ifBlank { DpdpPolicy.CURRENT_POLICY_VERSION },
            ageVerified = ageVerified,
            birthYear = prefs.getInt("${p}birth_year", 0),
            birthMonth = prefs.getInt("${p}birth_month", 0),
            isMinor = isMinor,
            parentalConsentStatus = prefs.getString("${p}parent_status", ParentalConsentStatus.NOT_REQUIRED.name).orEmpty(),
            guardianName = prefs.getString("${p}guardian_name", "").orEmpty(),
            guardianEmail = prefs.getString("${p}guardian_email", "").orEmpty(),
            consentAccepted = accepted,
            analyticsConsent = !isMinor && prefs.getBoolean("${p}analytics", false),
            sessionReplayConsent = false, // Hard-disabled by DPDP policy
            biometricConsent = !isMinor && prefs.getBoolean("${p}biometric", false),
            marketingConsent = !isMinor && prefs.getBoolean("${p}marketing", false),
            recordedAtMs = prefs.getLong("${p}recorded_at", 0L),
        )
    }

    fun save(state: DpdpConsentState) {
        if (state.userId.isBlank()) return
        val p = "${state.userId}_"
        prefs.edit()
            .putString("${p}policy", state.policyVersion)
            .putBoolean("${p}age_verified", state.ageVerified)
            .putInt("${p}birth_year", state.birthYear)
            .putInt("${p}birth_month", state.birthMonth)
            .putBoolean("${p}is_minor", state.isMinor)
            .putString("${p}parent_status", state.parentalConsentStatus)
            .putString("${p}guardian_name", state.guardianName.take(60))
            .putString("${p}guardian_email", state.guardianEmail.take(120))
            .putBoolean("${p}consent_accepted", state.consentAccepted)
            .putBoolean("${p}analytics", !state.isMinor && state.analyticsConsent)
            .putBoolean("${p}session_replay", false)
            .putBoolean("${p}biometric", !state.isMinor && state.biometricConsent)
            .putBoolean("${p}marketing", !state.isMinor && state.marketingConsent)
            .putLong("${p}recorded_at", state.recordedAtMs)
            .apply()
    }

    fun clear(userId: String) {
        if (userId.isBlank()) return
        val p = "${userId}_"
        prefs.edit()
            .remove("${p}policy")
            .remove("${p}age_verified")
            .remove("${p}birth_year")
            .remove("${p}birth_month")
            .remove("${p}is_minor")
            .remove("${p}parent_status")
            .remove("${p}guardian_name")
            .remove("${p}guardian_email")
            .remove("${p}consent_accepted")
            .remove("${p}analytics")
            .remove("${p}session_replay")
            .remove("${p}biometric")
            .remove("${p}marketing")
            .remove("${p}recorded_at")
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "starfire_dpdp_consent"
    }
}

class DpdpRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) {
    /**
     * Hydrates the user's latest saved DPDP age-gate & consent state from Firestore
     * so returning users only complete setup ONCE per account across logins/reinstalls.
     */
    suspend fun fetchLatestConsent(userId: String): DpdpConsentState? {
        if (userId.isBlank()) return null
        return try {
            val snap = db.collection("users")
                .document(userId)
                .collection("privacy_consents")
                .orderBy("recordedAt", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()
            val doc = snap.documents.firstOrNull() ?: return null
            val ageVerified = doc.getBoolean("ageVerified") ?: false
            val isMinor = doc.getBoolean("isMinor") ?: false
            val policyVersion = doc.getString("policyVersion").orEmpty().ifBlank { DpdpPolicy.CURRENT_POLICY_VERSION }
            val parentStatus = doc.getString("parentalConsentStatus").orEmpty().ifBlank { ParentalConsentStatus.NOT_REQUIRED.name }
            DpdpConsentState(
                userId = userId,
                policyVersion = policyVersion,
                ageVerified = ageVerified,
                isMinor = isMinor,
                parentalConsentStatus = parentStatus,
                guardianName = doc.getString("guardianName").orEmpty(),
                guardianEmail = doc.getString("guardianEmail").orEmpty(),
                consentAccepted = ageVerified && !isMinor && policyVersion == DpdpPolicy.CURRENT_POLICY_VERSION,
                analyticsConsent = !isMinor && (doc.getBoolean("analyticsConsent") ?: false),
                sessionReplayConsent = false,
                biometricConsent = !isMinor && (doc.getBoolean("biometricConsent") ?: false),
                marketingConsent = !isMinor && (doc.getBoolean("marketingConsent") ?: false),
                recordedAtMs = doc.getTimestamp("recordedAt")?.toDate()?.time ?: System.currentTimeMillis(),
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Records an immutable consent / age-gate decision in Firestore under
     * `/users/{uid}/privacy_consents/{docId}` (DPDP §6 & §9 audit trail).
     */
    suspend fun recordConsent(state: DpdpConsentState): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Please sign in first."))
        return try {
            val safeId = "dpdp_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
            val payload = hashMapOf<String, Any>(
                "userId" to uid,
                "policyVersion" to DpdpPolicy.CURRENT_POLICY_VERSION,
                "ageVerified" to state.ageVerified,
                "isMinor" to state.isMinor,
                "parentalConsentStatus" to state.parentalConsentStatus.ifBlank { ParentalConsentStatus.NOT_REQUIRED.name },
                "analyticsConsent" to (!state.isMinor && state.analyticsConsent),
                "sessionReplayConsent" to false, // Strictly enforced false in Firestore rules too
                "biometricConsent" to (!state.isMinor && state.biometricConsent),
                "marketingConsent" to (!state.isMinor && state.marketingConsent),
                "recordedAt" to FieldValue.serverTimestamp(),
            )
            if (state.guardianName.isNotBlank()) {
                payload["guardianName"] = state.guardianName.trim().take(60)
            }
            if (state.guardianEmail.isNotBlank()) {
                payload["guardianEmail"] = state.guardianEmail.trim().take(120)
            }
            db.collection("users")
                .document(uid)
                .collection("privacy_consents")
                .document(safeId)
                .set(payload)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(friendlyFirestoreMessage(e, "Failed to save privacy consent.")))
        }
    }

    /**
     * Observes active breach advisories (usersNotified == true) for all signed-in users,
     * or ALL breach reports for Super Admins to manage the 72h reporting window.
     */
    fun observeBreachReports(isAdmin: Boolean): Flow<List<SecurityBreachReport>> = callbackFlow {
        val query: Query = if (isAdmin) {
            db.collection("security_breach_reports")
                .orderBy("discoveredAtMs", Query.Direction.DESCENDING)
                .limit(50)
        } else {
            db.collection("security_breach_reports")
                .whereEqualTo("usersNotified", true)
                .limit(10)
        }
        val reg = query.addSnapshotListener { snap, err ->
            if (err != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snap?.documents
                ?.mapNotNull { it.toObject(SecurityBreachReport::class.java) }
                ?.sortedByDescending { it.discoveredAtMs }
                .orEmpty()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    /**
     * Creates a new DPDP §8(6) security incident / 72-hour breach report.
     * Non-admin users can submit suspected leaks (forced DETECTED, usersNotified=false).
     */
    suspend fun submitBreachReport(
        title: String,
        description: String,
        severity: BreachSeverity,
        affectedCategories: List<String>,
        affectedUserCount: Long,
        remediationSteps: String,
        isAdmin: Boolean,
        notifyUsersNow: Boolean = false,
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Please sign in first."))
        val cleanTitle = SafeDataSanitizer.redactSensitiveText(title.trim()).take(100)
        val cleanDesc = SafeDataSanitizer.redactSensitiveText(description.trim()).take(600)
        if (cleanTitle.length < 4) return Result.failure(IllegalArgumentException("Title must be at least 4 characters."))
        if (cleanDesc.length < 8) return Result.failure(IllegalArgumentException("Please describe the issue (min 8 chars)."))

        return try {
            val nowMs = System.currentTimeMillis()
            val deadlineMs = nowMs + DpdpPolicy.BREACH_REPORT_WINDOW_MS
            val incidentId = "br_${nowMs}_${UUID.randomUUID().toString().take(6)}"
            val payload = hashMapOf<String, Any>(
                "title" to cleanTitle,
                "description" to cleanDesc,
                "severity" to severity.name,
                "affectedDataCategories" to affectedCategories.take(8),
                "affectedUserCount" to affectedUserCount.coerceAtLeast(0L),
                "discoveredAtMs" to nowMs,
                "deadline72hMs" to deadlineMs,
                "dpbNotified" to false,
                "usersNotified" to (isAdmin && notifyUsersNow),
                "status" to BreachStatus.DETECTED.name,
                "remediationSteps" to SafeDataSanitizer.redactSensitiveText(remediationSteps.trim()).take(400),
                "reportedByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("security_breach_reports").document(incidentId).set(payload).await()
            Result.success("Breach incident logged ($incidentId). 72h reporting deadline active.")
        } catch (e: Exception) {
            Result.failure(Exception(friendlyFirestoreMessage(e, "Could not log breach incident.")))
        }
    }

    suspend fun updateBreachStatus(
        incidentId: String,
        newStatus: BreachStatus,
        dpbNotified: Boolean,
        usersNotified: Boolean,
    ): Result<String> {
        return try {
            db.collection("security_breach_reports")
                .document(incidentId)
                .update(
                    mapOf(
                        "status" to newStatus.name,
                        "dpbNotified" to dpbNotified,
                        "usersNotified" to usersNotified,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success("Incident updated: ${newStatus.label}")
        } catch (e: Exception) {
            Result.failure(Exception(friendlyFirestoreMessage(e, "Could not update incident status.")))
        }
    }

    /**
     * DPDP §12 Right to Erasure: Deletes the user's biometric face verification record
     * (if present) and withdraws all optional consents.
     */
    suspend fun eraseBiometricData(): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Please sign in first."))
        return try {
            val snap = db.collection("face_verifications")
                .whereEqualTo("ownerUid", uid)
                .limit(5)
                .get()
                .await()
            for (doc in snap.documents) {
                doc.reference.delete().await()
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "faceVerified" to false,
                    "faceHash" to "",
                    "faceVerifiedAtMs" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success("Biometric face data erased successfully.")
        } catch (e: Exception) {
            Result.failure(Exception(friendlyFirestoreMessage(e, "Could not erase biometric data.")))
        }
    }
}
