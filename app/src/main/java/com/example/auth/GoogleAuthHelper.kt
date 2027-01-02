package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.util.Patterns
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.security.AuthRateLimiter
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireCyan
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireTextSecondary
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
): Job? {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return null
    }
    val activity = context.findActivity() ?: run { onUnauthenticated(); return null }
    val clientId = try { context.getString(R.string.default_web_client_id) } catch (_: Exception) { onUnauthenticated(); return null }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    return scope.launch {
        try {
            val cred = withTimeoutOrNull(8_000L) {
                credentialManager.getCredential(activity, request).credential
            }
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authResult = withTimeoutOrNull(20_000L) {
                    Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                }
                if (authResult != null) onAuthSuccess() else onUnauthenticated()
            } else onUnauthenticated()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) { onUnauthenticated() }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context."); return
    }
    val clientId = try { context.getString(R.string.default_web_client_id) } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found."); return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authResult = withTimeoutOrNull(20_000L) {
                    Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                }
                if (authResult != null) {
                    onAuthSuccess()
                } else {
                    onAuthError("Sign-in timed out. Please check your internet connection and try again.")
                }
            } else {
                onAuthError("Unexpected credential type returned by Google Sign-In.")
            }
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google account available for sign-in", e)
            onAuthError("No Google account found on this device/emulator. Please add a Google account in device Settings and try again.")
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Credential Manager error (${e.type})", e)
            val detail = e.errorMessage?.toString()?.takeIf { it.isNotBlank() } ?: e.localizedMessage
            onAuthError("Google Sign-In error (${e.type}): ${detail ?: "Please check Google Play Services and try again."}")
        } catch (e: FirebaseAuthException) {
            Log.e("Auth", "Firebase Auth error (${e.errorCode})", e)
            onAuthError("Firebase Sign-In error (${e.errorCode}): ${e.localizedMessage ?: "Please try again."}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed. Please try again.")
        }
    }
}

fun signOutFromStarFire(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try { credentialManager.clearCredentialState(ClearCredentialStateRequest()) }
            catch (e: Exception) { Log.w("Auth", "Failed to clear credential state: ${e.message}") }
            finally { Firebase.auth.signOut(); onSignOutComplete() }
        }
    }
}

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var infoText by remember { mutableStateOf<String?>(null) }
    var selectedLanguage by remember { mutableStateOf(LoginLanguage.ENGLISH) }
    var acceptedTerms by remember { mutableStateOf(true) }
    var policyDialogIsPrivacy by remember { mutableStateOf<Boolean?>(null) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }

    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isSignUpMode by remember { mutableStateOf(false) }

    val copy = loginCopyFor(selectedLanguage)
    val rateLimiter = remember(context) { AuthRateLimiter.fromContext(context) }

    fun launchEmailAuth() {
        if (!acceptedTerms) {
            errorText = copy.mustAgreeError
            infoText = null
            return
        }
        val email = emailInput.trim()
        val pass = passwordInput
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            errorText = copy.invalidEmailMsg
            infoText = null
            return
        }
        if (pass.length < 6) {
            errorText = copy.shortPasswordMsg
            infoText = null
            return
        }
        val limitKey = if (isSignUpMode) "email_signup" else "email_login"
        val limitCheck = rateLimiter.checkAllowed(limitKey, AuthRateLimiter.MAX_LOGIN_ATTEMPTS)
        if (!limitCheck.allowed) {
            errorText = limitCheck.message
            infoText = null
            return
        }
        autoSignInJob?.cancel()
        autoSignInJob = null
        errorText = null
        infoText = null
        isLoading = true
        scope.launch {
            try {
                val res = withTimeoutOrNull(20_000L) {
                    if (isSignUpMode) {
                        Firebase.auth.createUserWithEmailAndPassword(email, pass).await()
                    } else {
                        Firebase.auth.signInWithEmailAndPassword(email, pass).await()
                    }
                }
                if (res != null) {
                    rateLimiter.reset(limitKey)
                    if (isSignUpMode) {
                        runCatching { res.user?.sendEmailVerification()?.await() }
                    }
                    isLoading = false
                    onAuthSuccess()
                } else {
                    isLoading = false
                    errorText = "Request timed out. Please check your internet connection."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: FirebaseAuthException) {
                val afterFail = rateLimiter.recordFailure(limitKey, AuthRateLimiter.MAX_LOGIN_ATTEMPTS)
                isLoading = false
                errorText = if (!afterFail.allowed) {
                    afterFail.message
                } else when (e.errorCode) {
                    "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" ->
                        "Incorrect email or password. (${afterFail.remainingAttempts} attempt(s) left)"
                    "ERROR_USER_NOT_FOUND" ->
                        "Incorrect email or password. (${afterFail.remainingAttempts} attempt(s) left)"
                    "ERROR_EMAIL_ALREADY_IN_USE" -> "This email is already registered. Switch to Sign In."
                    "ERROR_OPERATION_NOT_ALLOWED" -> "Enable Email/Password sign-in inside Firebase Console → Authentication → Sign-in method."
                    "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Please wait a moment and try again."
                    else -> e.localizedMessage ?: "Authentication failed (${e.errorCode})."
                }
            } catch (e: Exception) {
                rateLimiter.recordFailure(limitKey, AuthRateLimiter.MAX_LOGIN_ATTEMPTS)
                isLoading = false
                errorText = e.localizedMessage ?: "Email sign-in failed. Please try again."
            }
        }
    }

    fun launchPasswordReset() {
        val email = emailInput.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            errorText = copy.invalidEmailMsg
            infoText = null
            return
        }
        val resetLimit = rateLimiter.recordResetOrOtpRequest("password_reset")
        if (!resetLimit.allowed) {
            errorText = resetLimit.message
            infoText = null
            return
        }
        errorText = null
        infoText = null
        isLoading = true
        scope.launch {
            try {
                withTimeoutOrNull(15_000L) {
                    Firebase.auth.sendPasswordResetEmail(email).await()
                }
                isLoading = false
                infoText = copy.resetSentMsg
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                isLoading = false
                errorText = e.localizedMessage ?: "Could not send password reset email."
            }
        }
    }

    fun launchGoogleAuth() {
        if (!acceptedTerms) {
            errorText = copy.mustAgreeError
            infoText = null
            return
        }
        autoSignInJob?.cancel()
        autoSignInJob = null
        errorText = null
        infoText = null
        val manager = try {
            CredentialManager.create(context)
        } catch (e: Exception) {
            Log.e("Auth", "CredentialManager initialization failed", e)
            errorText = "Google Sign-In service is unavailable on this device: ${e.localizedMessage ?: "Play Services missing."}"
            return
        }
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = manager,
            onAuthSuccess = { isLoading = false; onAuthSuccess() },
            onAuthError = { msg -> isLoading = false; errorText = msg },
            scope = scope,
            onAuthCancelled = {
                isLoading = false
                errorText = "Sign-in was cancelled or no Google account is ready on this device. Please select a Google account and try again."
            }
        )
    }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(800)
        if (!isLoading && errorText == null) {
            val manager = try { CredentialManager.create(context) } catch (e: Exception) {
                Log.w("Auth", "CredentialManager unavailable for auto sign-in", e)
                null
            }
            if (manager != null) {
                autoSignInJob = attemptAutoSignIn(
                    context = context,
                    credentialManager = manager,
                    onAuthSuccess = onAuthSuccess,
                    onUnauthenticated = {},
                    scope = scope,
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LoginStageBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 12.dp)
                .widthIn(max = 500.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Language Pill Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LoginLanguagePill(
                    selected = selectedLanguage,
                    onSelected = { selectedLanguage = it }
                )
            }

            // Hero Stage: Floating AS Star Fire Emblem + Music Notes + Glowing Stage Podium
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                Icon(
                    Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color(0xFFFFD978).copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 12.dp, y = 44.dp)
                        .rotate(-18f)
                        .size(26.dp)
                )
                Icon(
                    Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color(0xFFFFD978).copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-10).dp, y = 52.dp)
                        .rotate(16f)
                        .size(24.dp)
                )
                StagePodiumGlow(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(0.96f)
                        .height(74.dp)
                )
                com.example.ui.components.LocalDrawableImage(
                    resId = R.drawable.img_login_emblem,
                    contentDescription = "AS Star Fire Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(268.dp)
                        .offset(y = (-12).dp)
                )
            }

            // Welcome Title Block matching mockup
            Text(
                text = copy.welcomeTo,
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.8.dp)
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFFD54F))))
                )
                Text(
                    text = "  AS STAR FIRE  ",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFF5B8), Color(0xFFFFD54F), Color(0xFFFF9800)))
                    ),
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.8.dp)
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFFD54F), Color.Transparent)))
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = copy.tagline,
                color = Color(0xFFF3E8FF),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Error banner if needed
            if (errorText != null) {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("auth_error_banner")
                ) {
                    Text(
                        text = errorText ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFC1D1),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            // Success / Info banner (e.g., Password Reset Sent)
            if (infoText != null) {
                Surface(
                    color = Color(0xFF153B29).copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFF69F0AE).copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("auth_info_banner")
                ) {
                    Text(
                        text = infoText ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB9F6CA),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            // Primary Glossy Pill: Continue with Google (real CredentialManager auth)
            Surface(
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.8.dp, Brush.horizontalGradient(listOf(Color(0xFFFFE57F), Color(0xFFFFB74D), Color(0xFFFFE57F)))),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFFFFDF7), Color(0xFFFFF4DC), Color(0xFFFFDFAA))
                        )
                    )
                    .clickable(enabled = !isLoading) { launchGoogleAuth() }
                    .testTag("google_sign_in_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp)
                ) {
                    GoogleGIcon(modifier = Modifier.size(34.dp))
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color(0xFF3E2200), strokeWidth = 2.4.dp)
                    } else {
                        Text(
                            text = copy.continueGoogle,
                            color = Color(0xFF1F1205),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF3E2200),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Divider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Box(modifier = Modifier.weight(1f).height(1.dp).background(Color(0xFFFFE57F).copy(alpha = 0.35f)))
                Text(
                    text = "  ${copy.orEmailDivider}  ",
                    color = Color(0xFFFFE57F),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Box(modifier = Modifier.weight(1f).height(1.dp).background(Color(0xFFFFE57F).copy(alpha = 0.35f)))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Email & Password Login / Signup Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1A0933).copy(alpha = 0.88f),
                border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(Color(0xFFFFD54F).copy(alpha = 0.55f), Color(0xFFCE93D8).copy(alpha = 0.45f), Color(0xFFFFD54F).copy(alpha = 0.55f)))),
                modifier = Modifier.fillMaxWidth().testTag("email_auth_card")
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(false to copy.emailTabLogin, true to copy.emailTabSignup).forEach { (signUpFlag, label) ->
                            val active = isSignUpMode == signUpFlag
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) Color(0xFFFFD54F) else Color(0xFF2D1754),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        isSignUpMode = signUpFlag
                                        errorText = null
                                        infoText = null
                                    }
                                    .testTag(if (signUpFlag) "email_tab_signup" else "email_tab_login")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(
                                        text = label,
                                        color = if (active) Color(0xFF2B1400) else Color(0xFFEADFFF),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFD54F),
                        unfocusedBorderColor = Color(0xFF6B4BA3),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFFFFE57F),
                        unfocusedLabelColor = Color(0xFFCBB2EE),
                        cursorColor = Color(0xFFFFD54F),
                        focusedContainerColor = Color(0xFF230E45).copy(alpha = 0.7f),
                        unfocusedContainerColor = Color(0xFF230E45).copy(alpha = 0.55f),
                    )

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it; errorText = null },
                        label = { Text(copy.emailHint, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = "Email", tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("email_input")
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it; errorText = null },
                        label = { Text(copy.passwordHint, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = "Password", tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = Color(0xFFEADFFF)
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("password_input")
                    )

                    if (!isSignUpMode) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            TextButton(
                                onClick = { launchPasswordReset() },
                                enabled = !isLoading,
                                modifier = Modifier.testTag("forgot_password_button")
                            ) {
                                Text(copy.forgotPassword, color = Color(0xFFFFE57F), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Button(
                        onClick = { launchEmailAuth() },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFC107),
                            contentColor = Color(0xFF2B1400)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("email_auth_submit_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFF2B1400), strokeWidth = 2.2.dp)
                        } else {
                            Text(
                                text = if (isSignUpMode) copy.signUpEmailBtn else copy.signInEmailBtn,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Compact Feature Highlights matching the royal purple-gold theme
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AuthFeaturePill(Icons.Rounded.Mic, copy.featureMic, StarFireGold, Modifier.weight(1f))
                AuthFeaturePill(Icons.Rounded.CardGiftcard, copy.featureGifts, StarFireCoral, Modifier.weight(1f))
                AuthFeaturePill(Icons.Rounded.Casino, copy.featureGames, StarFireCyan, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF28124D).copy(alpha = 0.85f),
                border = BorderStroke(1.dp, StarFireGold.copy(alpha = 0.55f)),
            ) {
                Text(
                    text = "★ ${copy.welcomeCoins}",
                    color = Color(0xFFFFE57F),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Terms & Privacy Policy Agreement Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable {
                            acceptedTerms = !acceptedTerms
                            if (acceptedTerms && errorText == copy.mustAgreeError) errorText = null
                        }
                        .testTag("login_terms_checkbox")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(
                                if (acceptedTerms) Brush.linearGradient(listOf(Color(0xFFFFE57F), StarFireFlame))
                                else Brush.linearGradient(listOf(Color(0xFF332057), Color(0xFF332057)))
                            )
                    ) {
                        if (acceptedTerms) {
                            Icon(Icons.Rounded.Check, contentDescription = "Agreed", tint = Color(0xFF2B1400), modifier = Modifier.size(15.dp))
                        }
                    }
                }

                Text(copy.agreePrefix, color = Color(0xFFE0D4F7), fontSize = 12.sp)
                Text(
                    text = copy.termsLabel,
                    color = Color(0xFFFFE57F),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clickable { policyDialogIsPrivacy = false }
                        .padding(vertical = 8.dp)
                )
                Text(copy.andWord, color = Color(0xFFE0D4F7), fontSize = 12.sp)
                Text(
                    text = copy.privacyLabel,
                    color = Color(0xFFFFE57F),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clickable { policyDialogIsPrivacy = true }
                        .padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bottom Glowing Golden CTA: Create New Account >
            Button(
                onClick = {
                    isSignUpMode = true
                    if (emailInput.isNotBlank() && passwordInput.length >= 6) {
                        launchEmailAuth()
                    } else {
                        launchGoogleAuth()
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.8.dp, Color(0xFFFFF2B2)),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color(0xFF2B1400)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFFB300), Color(0xFFFFE57F), Color(0xFFFFB300))
                        )
                    )
                    .testTag("create_account_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color(0xFF2B1400), strokeWidth = 2.4.dp)
                } else {
                    Text(
                        text = copy.createAccount,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF2B1400)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF2B1400),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = copy.secureNote,
                style = MaterialTheme.typography.bodySmall,
                color = StarFireTextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        policyDialogIsPrivacy?.let { isPrivacy ->
            LoginPolicyDialog(
                isPrivacy = isPrivacy,
                onDismiss = { policyDialogIsPrivacy = null }
            )
        }
    }
}

@Composable
private fun AuthFeaturePill(icon: ImageVector, label: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF1E0B38).copy(alpha = 0.85f),
        border = BorderStroke(1.dp, StarFireGold.copy(alpha = 0.45f)),
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f))
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
        }
    }
}
