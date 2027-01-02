package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.security.BreachSeverity
import com.example.security.BreachStatus
import com.example.security.DpdpConsentState
import com.example.security.DpdpPolicy
import com.example.security.SafeDataSanitizer
import com.example.security.SecurityBreachReport
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DpdpBg = Color(0xFFF6F7FB)
private val DpdpPurple = Color(0xFF5B189A)
private val DpdpGreen = Color(0xFF059669)
private val DpdpAmber = Color(0xFFD97706)
private val DpdpRed = Color(0xFFDC2626)
private val DpdpInk = Color(0xFF1F2329)
private val DpdpMuted = Color(0xFF6B7280)

private val BreachCategories = listOf(
    "Profile Info",
    "Wallet / Coins",
    "Messages",
    "Biometric KYC",
    "Login Session",
)

/**
 * Privacy, DPDP Act 2023 Compliance Center & 72-Hour Breach Reporting Console.
 * Satisfies:
 * - §6  Manage/withdraw unbundled consent (Session Replay strictly OFF)
 * - §8(5) Security safeguard status & zero-leak audit summary
 * - §8(6) 72-Hour Breach Incident Reporting & live countdown console (Admin + User submit)
 * - §9  Age Gate & Minor protection status
 * - §11 Data Access Summary export
 * - §12 Right to Erasure (biometric data deletion)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrivacyCenterScreen(
    profile: UserProfile,
    userEmail: String,
    consentState: DpdpConsentState,
    breachReports: List<SecurityBreachReport>,
    isAdmin: Boolean,
    isBusy: Boolean,
    onUpdateConsent: (DpdpConsentState) -> Unit,
    onEraseBiometrics: () -> Unit,
    onSubmitBreachReport: (String, String, BreachSeverity, List<String>, Long, String, Boolean, () -> Unit) -> Unit,
    onUpdateBreachStatus: (String, BreachStatus, Boolean, Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(0) } // 0 = Privacy & Consent, 1 = 72h Breach Report
    var showDataSummary by remember { mutableStateOf(false) }
    var showEraseConfirm by remember { mutableStateOf(false) }
    var showReportForm by remember { mutableStateOf(false) }

    // Breach report form state
    var brTitle by remember { mutableStateOf("") }
    var brDesc by remember { mutableStateOf("") }
    var brRemediation by remember { mutableStateOf("") }
    var brSeverity by remember { mutableStateOf(BreachSeverity.HIGH) }
    var brCategories by remember { mutableStateOf(setOf("Login Session")) }
    var brAffectedCount by remember { mutableStateOf("0") }
    var brNotifyUsers by remember { mutableStateOf(false) }

    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DpdpBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("privacy_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DpdpInk)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Privacy & DPDP Center", color = DpdpInk, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Text(
                            "India DPDP Act 2023 • ${DpdpPolicy.CURRENT_POLICY_VERSION}",
                            color = DpdpMuted,
                            fontSize = 11.sp
                        )
                    }
                    Icon(Icons.Rounded.GppGood, contentDescription = "Protected", tint = DpdpGreen, modifier = Modifier.padding(end = 10.dp))
                }
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color.White,
                    contentColor = DpdpPurple,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                            color = DpdpPurple
                        )
                    }
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text("Consent & Data", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("privacy_tab_consent")
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = {
                            val activeCount = breachReports.count { it.status != BreachStatus.RESOLVED.name }
                            Text(
                                if (activeCount > 0) "72h Breach ($activeCount)" else "72h Breach",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        modifier = Modifier.testTag("privacy_tab_breach")
                    )
                }
            }
        }

        if (activeTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // DPDP Compliance Status Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(Color(0xFF4A00B8), Color(0xFF7B2FF7))))
                                .padding(16.dp)
                        ) {
                            Text("DPDP Act 2023 Protection Status", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            ComplianceCheckLine("Age Gate (§9)", if (consentState.ageVerified) if (consentState.isMinor) "Minor Protected" else "18+ Verified" else "Required")
                            ComplianceCheckLine("Security & Anti-Leak (§8(5))", "Biometrics & Ledgers Scoped • HTTPS Only")
                            ComplianceCheckLine("72h Breach Pipeline (§8(6))", "Active • Instant Reporting Ready")
                            ComplianceCheckLine("Tracking & Session Replay (§6)", "Session Replay Hard-Disabled • Opt-In Only")
                        }
                    }
                }

                // Consent Controls Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
                            Text("Manage Your Consents (§6)", color = DpdpInk, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            PrivacySwitchRow(
                                title = "Essential Account & Security",
                                subtitle = "Sign-in, fraud protection, wallet ledger & breach alerts.",
                                checked = true,
                                enabled = false,
                                onCheckedChange = {}
                            )
                            PrivacySwitchRow(
                                title = "Session Replay / Screen Recording",
                                subtitle = "Hard-disabled by app policy & Firestore rules.",
                                checked = false,
                                enabled = false,
                                onCheckedChange = {}
                            )
                            PrivacySwitchRow(
                                title = "Analytics & Crash Diagnostics",
                                subtitle = "Optional anonymized app reliability diagnostics.",
                                checked = consentState.analyticsConsent,
                                enabled = !consentState.isMinor && !isBusy,
                                onCheckedChange = { enabled ->
                                    onUpdateConsent(consentState.copy(analyticsConsent = enabled, recordedAtMs = System.currentTimeMillis()))
                                }
                            )
                            PrivacySwitchRow(
                                title = "Host Face KYC Biometric Consent",
                                subtitle = "Required before using CameraX / ML Kit host verification.",
                                checked = consentState.biometricConsent,
                                enabled = !consentState.isMinor && !isBusy,
                                onCheckedChange = { enabled ->
                                    onUpdateConsent(consentState.copy(biometricConsent = enabled, recordedAtMs = System.currentTimeMillis()))
                                }
                            )
                            PrivacySwitchRow(
                                title = "Marketing & Festival Alerts",
                                subtitle = "Optional promotional offers and PK event notices.",
                                checked = consentState.marketingConsent,
                                enabled = !consentState.isMinor && !isBusy,
                                onCheckedChange = { enabled ->
                                    onUpdateConsent(consentState.copy(marketingConsent = enabled, recordedAtMs = System.currentTimeMillis()))
                                }
                            )
                            OutlinedButton(
                                enabled = !isBusy,
                                onClick = {
                                    onUpdateConsent(
                                        consentState.copy(
                                            analyticsConsent = false,
                                            sessionReplayConsent = false,
                                            biometricConsent = false,
                                            marketingConsent = false,
                                            recordedAtMs = System.currentTimeMillis(),
                                        )
                                    )
                                },
                                border = BorderStroke(1.dp, DpdpAmber),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("privacy_withdraw_all_btn")
                            ) {
                                Text("Withdraw All Optional Consents", color = DpdpAmber, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Data Rights (§11 & §12)
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                            Text("Your Data Rights (§11 & §12)", color = DpdpInk, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Button(
                                onClick = { showDataSummary = true },
                                colors = ButtonDefaults.buttonColors(containerColor = DpdpPurple),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("privacy_export_data_btn")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("View / Copy My Data Summary (§11)", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                enabled = !isBusy,
                                onClick = { showEraseConfirm = true },
                                border = BorderStroke(1.dp, DpdpRed),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("privacy_erase_bio_btn")
                            ) {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = DpdpRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Erase My Biometric Face Data (§12)", color = DpdpRed, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                "To permanently delete your entire account, go to Profile → Settings → Delete Account.\nGrievance Officer: ${DpdpPolicy.GRIEVANCE_EMAIL}",
                                color = DpdpMuted,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        } else {
            // 72-Hour Breach Reporting & Advisory Pipeline (§8(6))
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFF7ED),
                        border = BorderStroke(1.dp, Color(0xFFFDBA74)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = DpdpAmber)
                                Text(
                                    if (isAdmin) "Admin 72h Breach Reporting Console (§8(6))" else "Report a Security Leak / Breach (§8(6))",
                                    color = Color(0xFF9A3412),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                            Text(
                                "Under DPDP §8(6), personal data breaches must be notified to the Data Protection Board and affected users within 72 hours of discovery.",
                                color = Color(0xFF7C2D12),
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                            Button(
                                onClick = { showReportForm = !showReportForm },
                                colors = ButtonDefaults.buttonColors(containerColor = DpdpRed),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("breach_toggle_form_btn")
                            ) {
                                Icon(Icons.Rounded.ReportProblem, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (showReportForm) "Hide Report Form" else "Log New Security Incident", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (showReportForm) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                                Text("Log Incident (Auto-starts 72h Timer)", color = DpdpInk, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                OutlinedTextField(
                                    value = brTitle,
                                    onValueChange = { brTitle = it },
                                    label = { Text("Incident Title") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("breach_title_input")
                                )
                                OutlinedTextField(
                                    value = brDesc,
                                    onValueChange = { brDesc = it },
                                    label = { Text("What happened? (PII auto-redacted)") },
                                    minLines = 2,
                                    maxLines = 4,
                                    modifier = Modifier.fillMaxWidth().testTag("breach_desc_input")
                                )
                                Text("Severity", color = DpdpInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BreachSeverity.entries.forEach { sev ->
                                        FilterChip(
                                            selected = brSeverity == sev,
                                            onClick = { brSeverity = sev },
                                            label = { Text(sev.label, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                Text("Affected Data Categories", color = DpdpInk, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    BreachCategories.forEach { cat ->
                                        val selected = cat in brCategories
                                        FilterChip(
                                            selected = selected,
                                            onClick = { brCategories = if (selected) brCategories - cat else brCategories + cat },
                                            label = { Text(cat, fontSize = 11.sp) },
                                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFEDE9FE))
                                        )
                                    }
                                }
                                if (isAdmin) {
                                    OutlinedTextField(
                                        value = brAffectedCount,
                                        onValueChange = { if (it.all(Char::isDigit)) brAffectedCount = it },
                                        label = { Text("Estimated Affected Users") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = brRemediation,
                                        onValueChange = { brRemediation = it },
                                        label = { Text("Remediation Steps Taken") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Publish Advisory to All Users Now", color = DpdpInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Switch(checked = brNotifyUsers, onCheckedChange = { brNotifyUsers = it })
                                    }
                                }
                                Button(
                                    enabled = !isBusy,
                                    onClick = {
                                        onSubmitBreachReport(
                                            brTitle,
                                            brDesc,
                                            brSeverity,
                                            brCategories.toList(),
                                            brAffectedCount.toLongOrNull() ?: 0L,
                                            brRemediation,
                                            isAdmin && brNotifyUsers
                                        ) {
                                            brTitle = ""
                                            brDesc = ""
                                            brRemediation = ""
                                            brNotifyUsers = false
                                            showReportForm = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DpdpPurple),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("breach_submit_btn")
                                ) {
                                    Text("Submit 72h Incident Report", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (breachReports.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFD1FAE5)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = DpdpGreen, modifier = Modifier.size(28.dp))
                                Column {
                                    Text("No Active Breach Advisories", color = DpdpInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("All systems operating normally. 72h notification pipeline is armed.", color = DpdpMuted, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else {
                    items(breachReports, key = { it.id }) { report ->
                        BreachReportCard(
                            report = report,
                            isAdmin = isAdmin,
                            onUpdateStatus = onUpdateBreachStatus
                        )
                    }
                }
            }
        }
    }

    if (showDataSummary) {
        val maskedEmail = SafeDataSanitizer.maskEmail(userEmail)
        val summaryText = buildString {
            appendLine("AS Star Fire — DPDP §11 Personal Data Summary")
            appendLine("Policy Version: ${DpdpPolicy.CURRENT_POLICY_VERSION}")
            appendLine("User ID: ${profile.displayId}")
            appendLine("Display Name: ${profile.displayName}")
            appendLine("Email (masked): $maskedEmail")
            appendLine("Age Verified: ${consentState.ageVerified} (Minor: ${consentState.isMinor})")
            appendLine("Analytics Consent: ${consentState.analyticsConsent}")
            appendLine("Session Replay: DISABLED (Policy)")
            appendLine("Biometric Face KYC: ${profile.faceVerified}")
            appendLine("Marketing Consent: ${consentState.marketingConsent}")
            appendLine("Coins Balance: ${profile.coins} | Diamonds: ${profile.diamonds}")
        }
        AlertDialog(
            onDismissRequest = { showDataSummary = false },
            title = { Text("My Data Summary (§11)", fontWeight = FontWeight.Black) },
            text = { Text(summaryText, fontSize = 12.sp, lineHeight = 18.sp) },
            confirmButton = {
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(summaryText))
                        onShowMessage("Data summary copied to clipboard.")
                        showDataSummary = false
                    }
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDataSummary = false }) { Text("Close") }
            }
        )
    }

    if (showEraseConfirm) {
        AlertDialog(
            onDismissRequest = { showEraseConfirm = false },
            title = { Text("Erase Biometric Face Data?", fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "Under DPDP §12 Right to Erasure, this permanently deletes your stored face verification vector and resets Host KYC status. You can re-verify later anytime.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showEraseConfirm = false
                        onEraseBiometrics()
                    }
                ) { Text("Erase Now", color = DpdpRed, fontWeight = FontWeight.ExtraBold) }
            },
            dismissButton = {
                TextButton(onClick = { showEraseConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ComplianceCheckLine(label: String, status: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(16.dp))
        Text(
            text = "$label: ",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
        Text(
            text = status,
            color = Color(0xFFE9D5FF),
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PrivacySwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = DpdpInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(subtitle, color = DpdpMuted, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(checkedTrackColor = DpdpPurple)
        )
    }
}

@Composable
private fun BreachReportCard(
    report: SecurityBreachReport,
    isAdmin: Boolean,
    onUpdateStatus: (String, BreachStatus, Boolean, Boolean) -> Unit,
) {
    val hoursLeft = report.remainingHours()
    val overdue = report.isOverdue()
    val sevColor = when (report.severity) {
        BreachSeverity.CRITICAL.name -> DpdpRed
        BreachSeverity.HIGH.name -> Color(0xFFEA580C)
        BreachSeverity.MEDIUM.name -> DpdpAmber
        else -> Color(0xFF2563EB)
    }
    val dateFmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.US) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, if (overdue) DpdpRed else Color(0xFFE5E7EB)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(sevColor))
                    Text(report.title, color = DpdpInk, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (overdue) DpdpRed.copy(alpha = 0.12f) else Color(0xFFFEF3C7)
                ) {
                    Text(
                        text = if (report.status == BreachStatus.RESOLVED.name) "RESOLVED"
                        else if (overdue) "72h OVERDUE"
                        else "${hoursLeft}h LEFT",
                        color = if (report.status == BreachStatus.RESOLVED.name) DpdpGreen
                        else if (overdue) DpdpRed else Color(0xFF92400E),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(report.description, color = DpdpMuted, fontSize = 12.sp)
            Text(
                text = "Status: ${report.status} • Severity: ${report.severity} • DPB Notified: ${if (report.dpbNotified) "Yes" else "No"} • Users Notified: ${if (report.usersNotified) "Yes" else "No"}",
                color = DpdpInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (report.discoveredAtMs > 0L && report.deadline72hMs > 0L) {
                Text(
                    text = "Discovered: ${dateFmt.format(Date(report.discoveredAtMs))} • 72h Deadline: ${dateFmt.format(Date(report.deadline72hMs))}",
                    color = DpdpMuted,
                    fontSize = 11.sp
                )
            }
            if (isAdmin && report.status != BreachStatus.RESOLVED.name) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (!report.usersNotified) {
                        OutlinedButton(
                            onClick = { onUpdateStatus(report.id, BreachStatus.INVESTIGATING, report.dpbNotified, true) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Notify Users", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                    Button(
                        onClick = { onUpdateStatus(report.id, BreachStatus.BOARD_NOTIFIED, true, true) },
                        colors = ButtonDefaults.buttonColors(containerColor = DpdpPurple),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Mark DPB Filed", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onUpdateStatus(report.id, BreachStatus.RESOLVED, report.dpbNotified, report.usersNotified) },
                        border = BorderStroke(1.dp, DpdpGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Resolve", color = DpdpGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
