package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.security.DpdpAgeCalculator
import com.example.security.DpdpConsentState
import com.example.security.DpdpPolicy
import com.example.security.ParentalConsentStatus

private val GateBgTop = Color(0xFF140926)
private val GateBgBottom = Color(0xFF23113E)
private val GateCard = Color(0xFF25163F)
private val GateGold = Color(0xFFFFCA28)
private val GatePurple = Color(0xFF9C4DFF)
private val GateGreen = Color(0xFF10B981)
private val GateDanger = Color(0xFFEF4444)
private val GateTextMuted = Color(0xFFC8BDD9)

private enum class GateStep { AGE_CHECK, MINOR_GUARD, CONSENT }

/**
 * Blocking India DPDP Act 2023 Onboarding Gate:
 * - §9: Hard Age Gate & Verifiable Parental Consent protection for minors (< 18 years).
 * - §6: Explicit, unbundled consent with zero pre-ticked tracking/session replay switches.
 */
@Composable
fun DpdpGateScreen(
    userId: String,
    existingState: DpdpConsentState,
    isBusy: Boolean,
    onSaveConsent: (DpdpConsentState) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember(existingState.ageVerified, existingState.isMinor) {
        mutableStateOf(
            when {
                existingState.isMinorBlocked -> GateStep.MINOR_GUARD
                existingState.ageVerified && !existingState.isMinor && !existingState.consentAccepted -> GateStep.CONSENT
                else -> GateStep.AGE_CHECK
            }
        )
    }

    var dayInput by remember { mutableStateOf("") }
    var monthInput by remember { mutableStateOf("") }
    var yearInput by remember { mutableStateOf("") }
    var ageError by remember { mutableStateOf<String?>(null) }

    var verifiedBirthYear by remember { mutableStateOf(existingState.birthYear) }
    var verifiedBirthMonth by remember { mutableStateOf(existingState.birthMonth) }

    // Minor Parental Consent fields (§9)
    var guardianName by remember { mutableStateOf(existingState.guardianName) }
    var guardianEmail by remember { mutableStateOf(existingState.guardianEmail) }
    var parentConfirmed by remember { mutableStateOf(false) }
    var minorError by remember { mutableStateOf<String?>(null) }

    // DPDP §6 Explicit Consent switches — ALL optional switches OFF by default!
    var corePolicyAccepted by remember { mutableStateOf(false) }
    var analyticsConsent by remember { mutableStateOf(false) }
    var biometricConsent by remember { mutableStateOf(false) }
    var marketingConsent by remember { mutableStateOf(false) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(GateBgTop, GateBgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(GateGold, Color(0xFFFF8F00))))
            ) {
                Icon(
                    imageVector = when (step) {
                        GateStep.MINOR_GUARD -> Icons.Rounded.ChildCare
                        GateStep.CONSENT -> Icons.Rounded.PrivacyTip
                        GateStep.AGE_CHECK -> Icons.Rounded.Shield
                    },
                    contentDescription = "DPDP Safety Shield",
                    tint = Color(0xFF281700),
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = when (step) {
                    GateStep.AGE_CHECK -> "Age Verification (DPDP §9)"
                    GateStep.MINOR_GUARD -> "Under-18 Protection Active"
                    GateStep.CONSENT -> "Your Privacy & Consent (DPDP §6)"
                },
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when (step) {
                    GateStep.AGE_CHECK -> "AS Star Fire complies with India's DPDP Act 2023. Please enter your date of birth before continuing."
                    GateStep.MINOR_GUARD -> "Accounts under 18 are strictly restricted from tracking, ads, voice rooms, face KYC, and real-money features without verifiable parental consent."
                    GateStep.CONSENT -> "No hidden tracking or session replay. Optional permissions are OFF by default — choose only what you allow."
                },
                color = GateTextMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )
            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = GateCard,
                border = BorderStroke(1.dp, GatePurple.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(20.dp)
                ) {
                    when (step) {
                        GateStep.AGE_CHECK -> {
                            Text(
                                "Enter Date of Birth",
                                color = GateGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = dayInput,
                                    onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) dayInput = it; ageError = null },
                                    label = { Text("DD") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = gateFieldColors(),
                                    modifier = Modifier.weight(1f).testTag("dpdp_dob_day")
                                )
                                OutlinedTextField(
                                    value = monthInput,
                                    onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) monthInput = it; ageError = null },
                                    label = { Text("MM") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = gateFieldColors(),
                                    modifier = Modifier.weight(1f).testTag("dpdp_dob_month")
                                )
                                OutlinedTextField(
                                    value = yearInput,
                                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) yearInput = it; ageError = null },
                                    label = { Text("YYYY") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = gateFieldColors(),
                                    modifier = Modifier.weight(1.4f).testTag("dpdp_dob_year")
                                )
                            }
                            Text(
                                "We only store verification status & birth year/month for age compliance — never sold or shared.",
                                color = GateTextMuted,
                                fontSize = 11.sp
                            )
                            if (ageError != null) {
                                Text(ageError.orEmpty(), color = GateDanger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val d = dayInput.toIntOrNull() ?: -1
                                    val m = monthInput.toIntOrNull() ?: -1
                                    val y = yearInput.toIntOrNull() ?: -1
                                    val age = DpdpAgeCalculator.calculateAgeYears(y, m, d)
                                    if (age < 0 || age > 120) {
                                        ageError = "Please enter a valid date of birth (DD / MM / YYYY)."
                                    } else {
                                        verifiedBirthYear = y
                                        verifiedBirthMonth = m
                                        if (age < DpdpPolicy.MINIMUM_ADULT_AGE) {
                                            step = GateStep.MINOR_GUARD
                                        } else {
                                            step = GateStep.CONSENT
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GateGold, contentColor = Color(0xFF281700)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("dpdp_age_continue_btn")
                            ) {
                                Text("Verify Age & Continue", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                        }

                        GateStep.MINOR_GUARD -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GateDanger.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, GateDanger.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Block, contentDescription = null, tint = GateDanger)
                                    Text(
                                        "Zero tracking, zero session replay, zero ads, and no financial or face KYC processing for minors (§9).",
                                        color = Color(0xFFFECACA),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            if (existingState.isMinorBlocked && existingState.guardianEmail.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = GateGold.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, GateGold.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        "Parental verification request is PENDING for ${existingState.guardianEmail}. Access stays locked until verified by our Grievance Officer.",
                                        color = Color(0xFFFFECB3),
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = guardianName,
                                onValueChange = { guardianName = it; minorError = null },
                                label = { Text("Parent / Legal Guardian Name") },
                                singleLine = true,
                                colors = gateFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("dpdp_guardian_name")
                            )
                            OutlinedTextField(
                                value = guardianEmail,
                                onValueChange = { guardianEmail = it; minorError = null },
                                label = { Text("Parent / Guardian Email") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                colors = gateFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("dpdp_guardian_email")
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = parentConfirmed,
                                    onCheckedChange = { parentConfirmed = it; minorError = null },
                                    colors = CheckboxDefaults.colors(checkedColor = GateGold, checkmarkColor = Color(0xFF281700)),
                                    modifier = Modifier.testTag("dpdp_parent_confirm_cb")
                                )
                                Text(
                                    "I am the Parent/Guardian requesting restricted minor account review under DPDP §9.",
                                    color = GateTextMuted,
                                    fontSize = 12.sp
                                )
                            }
                            if (minorError != null) {
                                Text(minorError.orEmpty(), color = GateDanger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                enabled = !isBusy,
                                onClick = {
                                    when {
                                        guardianName.trim().length < 2 -> minorError = "Enter parent/guardian name."
                                        !DpdpAgeCalculator.isValidGuardianEmail(guardianEmail) -> minorError = "Enter a valid parent/guardian email."
                                        !parentConfirmed -> minorError = "Please confirm the parental consent checkbox."
                                        else -> {
                                            onSaveConsent(
                                                DpdpConsentState(
                                                    userId = userId,
                                                    policyVersion = DpdpPolicy.CURRENT_POLICY_VERSION,
                                                    ageVerified = true,
                                                    birthYear = verifiedBirthYear,
                                                    birthMonth = verifiedBirthMonth,
                                                    isMinor = true,
                                                    parentalConsentStatus = ParentalConsentStatus.PENDING_VERIFICATION.name,
                                                    guardianName = guardianName.trim(),
                                                    guardianEmail = guardianEmail.trim(),
                                                    consentAccepted = false,
                                                    analyticsConsent = false,
                                                    sessionReplayConsent = false,
                                                    biometricConsent = false,
                                                    marketingConsent = false,
                                                    recordedAtMs = System.currentTimeMillis(),
                                                )
                                            )
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GateGold, contentColor = Color(0xFF281700)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("dpdp_submit_parent_btn")
                            ) {
                                Text("Request Parental Review", fontWeight = FontWeight.ExtraBold)
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                border = BorderStroke(1.dp, GateDanger.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dpdp_minor_signout_btn")
                            ) {
                                Text("Exit & Sign Out", color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold)
                            }
                        }

                        GateStep.CONSENT -> {
                            ConsentToggleRow(
                                title = "Essential Account & Security",
                                subtitle = "Required for sign-in, fraud protection, wallet ledger & 72h breach notices.",
                                checked = true,
                                enabled = false,
                                tag = "dpdp_toggle_essential",
                                onCheckedChange = {}
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GateGreen.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, GateGreen.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = GateGreen, modifier = Modifier.size(18.dp))
                                    Text(
                                        "Session Replay & Screen Recording: DISABLED (Zero hidden tracking)",
                                        color = Color(0xFFA7F3D0),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            ConsentToggleRow(
                                title = "Optional Analytics & Diagnostics",
                                subtitle = "Help improve crash stability. OFF by default; withdraw anytime.",
                                checked = analyticsConsent,
                                enabled = true,
                                tag = "dpdp_toggle_analytics",
                                onCheckedChange = { analyticsConsent = it }
                            )
                            ConsentToggleRow(
                                title = "Host Face KYC Biometric Consent",
                                subtitle = "Only processed if you choose to verify as a Room Host (1 Face = 1 ID).",
                                checked = biometricConsent,
                                enabled = true,
                                tag = "dpdp_toggle_biometric",
                                onCheckedChange = { biometricConsent = it }
                            )
                            ConsentToggleRow(
                                title = "Event & Offer Notifications",
                                subtitle = "Receive optional promotions & PK festival updates.",
                                checked = marketingConsent,
                                enabled = true,
                                tag = "dpdp_toggle_marketing",
                                onCheckedChange = { marketingConsent = it }
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Checkbox(
                                    checked = corePolicyAccepted,
                                    onCheckedChange = { corePolicyAccepted = it },
                                    colors = CheckboxDefaults.colors(checkedColor = GateGold, checkmarkColor = Color(0xFF281700)),
                                    modifier = Modifier.testTag("dpdp_accept_policy_cb")
                                )
                                Text(
                                    "I confirm I am 18+ and accept the DPDP Privacy Notice (${DpdpPolicy.CURRENT_POLICY_VERSION}). I can withdraw consent or erase my data anytime in Privacy Center.",
                                    color = GateTextMuted,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }
                            Button(
                                enabled = corePolicyAccepted && !isBusy,
                                onClick = {
                                    onSaveConsent(
                                        DpdpConsentState(
                                            userId = userId,
                                            policyVersion = DpdpPolicy.CURRENT_POLICY_VERSION,
                                            ageVerified = true,
                                            birthYear = verifiedBirthYear,
                                            birthMonth = verifiedBirthMonth,
                                            isMinor = false,
                                            parentalConsentStatus = ParentalConsentStatus.NOT_REQUIRED.name,
                                            consentAccepted = true,
                                            analyticsConsent = analyticsConsent,
                                            sessionReplayConsent = false,
                                            biometricConsent = biometricConsent,
                                            marketingConsent = marketingConsent,
                                            recordedAtMs = System.currentTimeMillis(),
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GateGold,
                                    contentColor = Color(0xFF281700),
                                    disabledContainerColor = GateGold.copy(alpha = 0.3f)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("dpdp_save_consent_btn")
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Preferences & Enter", fontWeight = FontWeight.ExtraBold)
                            }
                            TextButton(
                                onClick = {
                                    onSaveConsent(
                                        DpdpConsentState(
                                            userId = userId,
                                            policyVersion = DpdpPolicy.CURRENT_POLICY_VERSION,
                                            ageVerified = true,
                                            birthYear = verifiedBirthYear,
                                            birthMonth = verifiedBirthMonth,
                                            isMinor = false,
                                            parentalConsentStatus = ParentalConsentStatus.NOT_REQUIRED.name,
                                            consentAccepted = true,
                                            analyticsConsent = false,
                                            sessionReplayConsent = false,
                                            biometricConsent = false,
                                            marketingConsent = false,
                                            recordedAtMs = System.currentTimeMillis(),
                                        )
                                    )
                                },
                                enabled = !isBusy,
                                modifier = Modifier.align(Alignment.CenterHorizontally).testTag("dpdp_essential_only_btn")
                            ) {
                                Text("Continue with Essential Only (All Optional OFF)", color = GateGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Grievance Officer: ${DpdpPolicy.GRIEVANCE_EMAIL}",
                color = GateTextMuted.copy(alpha = 0.75f),
                fontSize = 11.sp,
                style = MaterialTheme.typography.bodySmall
            )
            TextButton(onClick = onSignOut) {
                Text("Sign out", color = GateTextMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ConsentToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = GateTextMuted, fontSize = 11.sp, lineHeight = 14.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF281700),
                checkedTrackColor = GateGold,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFF473761)
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun gateFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = GateGold,
    unfocusedBorderColor = GatePurple.copy(alpha = 0.5f),
    focusedLabelColor = GateGold,
    unfocusedLabelColor = GateTextMuted,
    cursorColor = GateGold,
)
