package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.StarFireCoral
import com.google.firebase.Firebase
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import coil.Coil
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private val SettingsGold = Color(0xFFE5B53A)
private val SettingsCardBg = Color(0xFFFFFDF7)
private val SettingsInk = Color(0xFF1F1604)
private val SettingsMuted = Color(0xFF6B5D3F)
private val SettingsDanger = Color(0xFFD32F2F)

@Composable
internal fun ProfileSettingsDialog(
    displayId: String,
    notifEnabled: Boolean,
    soundEnabled: Boolean,
    onNotifChanged: (Boolean) -> Unit,
    onSoundChanged: (Boolean) -> Unit,
    onOpenEditProfile: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser = remember { Firebase.auth.currentUser }
    val userEmail = currentUser?.email.orEmpty()
    var hasPasswordProvider by remember {
        mutableStateOf(
            currentUser?.providerData?.any { it.providerId == EmailAuthProvider.PROVIDER_ID } == true
        )
    }

    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var passwordBusy by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var passwordSuccess by remember { mutableStateOf<String?>(null) }

    var activeInfoDialog by remember { mutableStateOf<SettingsInfoType?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var deleteConfirmInput by remember { mutableStateOf("") }
    var deleteBusy by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }

    fun saveAccountPassword() {
        val user = Firebase.auth.currentUser ?: run {
            passwordError = "Please sign in again first."
            return
        }
        val email = user.email.orEmpty()
        if (email.isBlank()) {
            passwordError = "No Gmail/Email address is linked to this account."
            return
        }
        if (newPassword.length < 6) {
            passwordError = "Password must be at least 6 characters."
            passwordSuccess = null
            return
        }
        if (newPassword != confirmPassword) {
            passwordError = "Both passwords do not match."
            passwordSuccess = null
            return
        }
        passwordError = null
        passwordSuccess = null
        passwordBusy = true
        scope.launch {
            try {
                withTimeoutOrNull(20_000L) {
                    if (hasPasswordProvider) {
                        user.updatePassword(newPassword).await()
                    } else {
                        val cred = EmailAuthProvider.getCredential(email, newPassword)
                        user.linkWithCredential(cred).await()
                        hasPasswordProvider = true
                    }
                } ?: throw IllegalStateException("Request timed out. Please check your internet.")
                passwordBusy = false
                passwordSuccess = if (hasPasswordProvider) {
                    "Password saved! You can now log in directly with $email and this password."
                } else {
                    "Password updated successfully!"
                }
                newPassword = ""
                confirmPassword = ""
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseAuthRecentLoginRequiredException) {
                passwordBusy = false
                passwordError = "For security, please Log Out and sign in again once, then set your password."
            } catch (e: FirebaseAuthException) {
                passwordBusy = false
                passwordError = when (e.errorCode) {
                    "ERROR_PROVIDER_ALREADY_LINKED" -> {
                        hasPasswordProvider = true
                        "Password login is already linked. Tap Save again to update it."
                    }
                    "ERROR_OPERATION_NOT_ALLOWED" ->
                        "Enable Email/Password inside Firebase Console → Authentication → Sign-in method."
                    "ERROR_WEAK_PASSWORD" -> "Please choose a stronger password (at least 6 characters)."
                    else -> e.localizedMessage ?: "Could not save password (${e.errorCode})."
                }
            } catch (e: Exception) {
                passwordBusy = false
                passwordError = e.localizedMessage ?: "Could not save password."
            }
        }
    }

    fun sendResetLink() {
        val email = Firebase.auth.currentUser?.email.orEmpty()
        if (email.isBlank()) {
            passwordError = "No email address found for this account."
            return
        }
        passwordError = null
        passwordSuccess = null
        passwordBusy = true
        scope.launch {
            try {
                withTimeoutOrNull(15_000L) {
                    Firebase.auth.sendPasswordResetEmail(email).await()
                }
                passwordBusy = false
                passwordSuccess = "Password reset link sent to $email!"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                passwordBusy = false
                passwordError = e.localizedMessage ?: "Failed to send password reset email."
            }
        }
    }

    fun permanentlyDeleteAccount() {
        val user = Firebase.auth.currentUser ?: run {
            deleteError = "Not signed in."
            return
        }
        deleteBusy = true
        deleteError = null
        scope.launch {
            try {
                val uid = user.uid
                val dbId = context.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                // Remove user profile document first while auth token is still active
                runCatching { db.collection("users").document(uid).delete().await() }
                // Delete Firebase Auth account permanently
                withTimeoutOrNull(20_000L) {
                    user.delete().await()
                } ?: throw IllegalStateException("Request timed out. Please check your internet.")
                runCatching {
                    CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                }
                deleteBusy = false
                showDeleteConfirm = false
                onDismiss()
                onShowMessage("Your account has been permanently deleted.")
                onSignOut()
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseAuthRecentLoginRequiredException) {
                deleteBusy = false
                deleteError = "For security, please Log Out and sign in again, then delete your account."
            } catch (e: Exception) {
                deleteBusy = false
                deleteError = e.localizedMessage ?: "Could not delete account right now."
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SettingsCardBg,
            border = BorderStroke(1.8.dp, SettingsGold),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 680.dp)
                .testTag("profile_settings_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF4CC))
                        .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
                ) {
                    Column {
                        Text("Settings", style = MaterialTheme.typography.titleLarge, color = SettingsInk, fontWeight = FontWeight.Black)
                        Text("ID: $displayId · Security & Account", fontSize = 11.sp, color = SettingsMuted)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("settings_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Settings", tint = SettingsInk)
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // 1. Account & Password Section (for Gmail / Email direct login)
                    SettingsSectionTitle("Account & Login Password")
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFEED282)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Email, contentDescription = "Email", tint = Color(0xFFB57C00), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = userEmail.ifBlank { "No email linked" },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SettingsInk
                                    )
                                    Text(
                                        text = if (hasPasswordProvider) "Password login active ✓" else "Gmail connected · Set a password for direct login",
                                        fontSize = 10.sp,
                                        color = if (hasPasswordProvider) Color(0xFF0E7A4A) else SettingsMuted
                                    )
                                }
                            }

                            val fieldColors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFC98D00),
                                unfocusedBorderColor = Color(0xFFE5CFA0),
                                focusedTextColor = SettingsInk,
                                unfocusedTextColor = SettingsInk,
                                focusedLabelColor = Color(0xFF8C5D00),
                                unfocusedLabelColor = SettingsMuted,
                                focusedContainerColor = Color(0xFFFFFCF3),
                                unfocusedContainerColor = Color(0xFFFFFCF3),
                            )

                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it; passwordError = null; passwordSuccess = null },
                                label = { Text(if (hasPasswordProvider) "New Password" else "Set Login Password", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFB57C00), modifier = Modifier.size(18.dp)) },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (showPassword) "Hide password" else "Show password",
                                            tint = SettingsMuted
                                        )
                                    }
                                },
                                singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("settings_new_password_input")
                            )

                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; passwordError = null; passwordSuccess = null },
                                label = { Text("Confirm Password", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFB57C00), modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("settings_confirm_password_input")
                            )

                            if (passwordError != null) {
                                Text(passwordError ?: "", color = SettingsDanger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            if (passwordSuccess != null) {
                                Text(passwordSuccess ?: "", color = Color(0xFF0E7A4A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { saveAccountPassword() },
                                enabled = !passwordBusy,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE5A500), contentColor = Color(0xFF2B1400)),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_save_password_button")
                            ) {
                                if (passwordBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color(0xFF2B1400), strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = if (hasPasswordProvider) "Update Password" else "Set Password for Gmail Login",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            TextButton(
                                onClick = { sendResetLink() },
                                enabled = !passwordBusy,
                                modifier = Modifier.align(Alignment.End).testTag("settings_reset_password_link")
                            ) {
                                Icon(Icons.Rounded.LockReset, contentDescription = null, tint = Color(0xFF8C5D00), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Send Reset Link to Email", color = Color(0xFF8C5D00), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // 2. Preferences Section
                    SettingsSectionTitle("App Preferences")
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFEED282)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Notifications, contentDescription = null, tint = Color(0xFFB57C00), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Notifications", color = SettingsInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Switch(
                                    checked = notifEnabled,
                                    onCheckedChange = onNotifChanged,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFE5A500))
                                )
                            }
                            HorizontalDivider(color = Color(0xFFF5E6B8))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color(0xFFB57C00), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Sound & Vibration", color = SettingsInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Switch(
                                    checked = soundEnabled,
                                    onCheckedChange = onSoundChanged,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFE5A500))
                                )
                            }
                            HorizontalDivider(color = Color(0xFFF5E6B8))
                            SettingsLinkRow(Icons.Rounded.Edit, "Edit Profile Info", "Name, avatar, bio, country", "settings_edit_profile") {
                                onDismiss()
                                onOpenEditProfile()
                            }
                            HorizontalDivider(color = Color(0xFFF5E6B8))
                            SettingsLinkRow(Icons.Rounded.CleaningServices, "Clear Cache", "Free temporary data", "settings_clear_cache") {
                                scope.launch {
                                    val freedKb = withContext(Dispatchers.IO) {
                                        runCatching {
                                            Coil.imageLoader(context).memoryCache?.clear()
                                            @Suppress("OPT_IN_USAGE")
                                            Coil.imageLoader(context).diskCache?.clear()
                                            val before = dirSizeBytes(context.cacheDir)
                                            context.cacheDir?.listFiles()?.forEach { it.deleteRecursively() }
                                            val after = dirSizeBytes(context.cacheDir)
                                            ((before - after).coerceAtLeast(0L)) / 1024L
                                        }.getOrDefault(0L)
                                    }
                                    val label = if (freedKb >= 1024L) {
                                        "Cache cleared (${String.format("%.1f", freedKb / 1024.0)} MB freed)."
                                    } else {
                                        "Cache cleared ($freedKb KB freed)."
                                    }
                                    onShowMessage(label)
                                }
                            }
                        }
                    }

                    // 3. About & Legal Section
                    SettingsSectionTitle("About & Policies")
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFEED282)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                            SettingsLinkRow(
                                Icons.Rounded.Info,
                                "About AS Star Fire",
                                "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                "settings_about"
                            ) { activeInfoDialog = SettingsInfoType.ABOUT }
                            HorizontalDivider(color = Color(0xFFF5E6B8))
                            SettingsLinkRow(
                                Icons.Rounded.Description,
                                "Terms of Service",
                                "Usage rules & virtual items",
                                "settings_terms"
                            ) { activeInfoDialog = SettingsInfoType.TERMS }
                            HorizontalDivider(color = Color(0xFFF5E6B8))
                            SettingsLinkRow(
                                Icons.Rounded.Policy,
                                "Privacy Policy",
                                "Account & data protection",
                                "settings_privacy"
                            ) { activeInfoDialog = SettingsInfoType.PRIVACY }
                        }
                    }

                    // 4. Logout & Permanent Delete Account
                    SettingsSectionTitle("Session & Danger Zone")
                    Button(
                        onClick = {
                            onDismiss()
                            onSignOut()
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = StarFireCoral, contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Log Out (Sign Out)", fontWeight = FontWeight.ExtraBold)
                    }

                    OutlinedButton(
                        onClick = {
                            deleteConfirmInput = ""
                            deleteError = null
                            showDeleteConfirm = true
                        },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.4.dp, SettingsDanger),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_delete_account_button")
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = SettingsDanger, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Delete Account Permanently", color = SettingsDanger, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }

    // Sub-dialog: About / Terms / Privacy
    activeInfoDialog?.let { kind ->
        AlertDialog(
            onDismissRequest = { activeInfoDialog = null },
            containerColor = SettingsCardBg,
            title = {
                Text(
                    text = when (kind) {
                        SettingsInfoType.ABOUT -> "About AS Star Fire"
                        SettingsInfoType.TERMS -> "Terms of Service"
                        SettingsInfoType.PRIVACY -> "Privacy Policy"
                    },
                    color = SettingsInk,
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState())
                ) {
                    when (kind) {
                        SettingsInfoType.ABOUT -> {
                            Text("AS Star Fire", fontWeight = FontWeight.ExtraBold, color = Color(0xFF8C5D00), fontSize = 16.sp)
                            Text("Version: ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})", fontSize = 12.sp, color = SettingsInk)
                            Text(
                                "Live social audio party rooms, royal gifting, CP & Family spaces, VIP/SVIP clubs, mini-games, and verified host KYC.",
                                fontSize = 12.sp,
                                color = SettingsMuted
                            )
                            Text("Official Support: asfsocialdreamhubpvtltd@gmail.com", fontSize = 11.sp, color = SettingsInk, fontWeight = FontWeight.SemiBold)
                        }
                        SettingsInfoType.TERMS -> {
                            Text("• Respectful voice rooms: Harassment, spam, abusive audio, or impersonating Official/Admin staff is prohibited.", fontSize = 12.sp, color = SettingsInk)
                            Text("• Coins, Diamonds & VIP/SVIP items are digital in-app items governed by official policies.", fontSize = 12.sp, color = SettingsInk)
                            Text("• Only recharge through official Reseller Center dealers listed in the app.", fontSize = 12.sp, color = SettingsInk)
                            Text("• Violations may result in mute, room removal, or account suspension.", fontSize = 12.sp, color = SettingsInk)
                        }
                        SettingsInfoType.PRIVACY -> {
                            Text("• Your Google/Gmail and password credentials are protected via Firebase Authentication.", fontSize = 12.sp, color = SettingsInk)
                            Text("• Private 1:1 messages and personal notifications are isolated strictly to their intended users.", fontSize = 12.sp, color = SettingsInk)
                            Text("• Microphone is used only in live voice rooms; camera is used only during optional Face Verification.", fontSize = 12.sp, color = SettingsInk)
                            Text("• You may permanently delete your profile and account anytime from Settings → Delete Account Permanently.", fontSize = 12.sp, color = SettingsInk)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeInfoDialog = null }) {
                    Text("OK", color = Color(0xFF8C5D00), fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }

    // Two-step confirmation: Permanent Account Deletion
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { if (!deleteBusy) showDeleteConfirm = false },
            containerColor = SettingsCardBg,
            title = { Text("Delete Account Permanently?", color = SettingsDanger, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "This permanently removes your AS Star Fire profile (ID: $displayId), login credentials, and access. This action cannot be undone.",
                        fontSize = 12.sp,
                        color = SettingsInk
                    )
                    OutlinedTextField(
                        value = deleteConfirmInput,
                        onValueChange = { deleteConfirmInput = it; deleteError = null },
                        label = { Text("Type DELETE to confirm", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("delete_account_confirm_input")
                    )
                    if (deleteError != null) {
                        Text(deleteError ?: "", color = SettingsDanger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { permanentlyDeleteAccount() },
                    enabled = !deleteBusy && deleteConfirmInput.trim().equals("DELETE", ignoreCase = true),
                    colors = ButtonDefaults.buttonColors(containerColor = SettingsDanger, contentColor = Color.White),
                    modifier = Modifier.testTag("delete_account_final_button")
                ) {
                    if (deleteBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Delete Forever", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { if (!deleteBusy) showDeleteConfirm = false }) {
                    Text("Cancel", color = SettingsInk)
                }
            }
        )
    }
}

private enum class SettingsInfoType { ABOUT, TERMS, PRIVACY }

@Composable
private fun SettingsSectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.8.sp,
        color = Color(0xFF8C5D00),
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFF4CC))
                .border(1.dp, Color(0xFFEED282), CircleShape)
        ) {
            Icon(icon, contentDescription = title, tint = Color(0xFF9E6B00), modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.sp, color = SettingsInk, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 11.sp, color = SettingsMuted)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFFC59318))
    }
}

private fun dirSizeBytes(dir: java.io.File?): Long {
    if (dir == null || !dir.exists()) return 0L
    if (dir.isFile) return dir.length()
    return dir.listFiles()?.sumOf { dirSizeBytes(it) } ?: 0L
}
