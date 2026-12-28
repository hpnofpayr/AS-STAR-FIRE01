package com.example.auth

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class LoginLanguage(val label: String) {
    ENGLISH("English"),
    HINGLISH("Hinglish"),
    HINDI("हिंदी"),
}

internal data class LoginCopy(
    val welcomeTo: String,
    val tagline: String,
    val continueGoogle: String,
    val createAccount: String,
    val agreePrefix: String,
    val termsLabel: String,
    val andWord: String,
    val privacyLabel: String,
    val welcomeCoins: String,
    val featureMic: String,
    val featureGifts: String,
    val featureGames: String,
    val mustAgreeError: String,
    val secureNote: String,
    val orEmailDivider: String,
    val emailTabLogin: String,
    val emailTabSignup: String,
    val emailHint: String,
    val passwordHint: String,
    val signInEmailBtn: String,
    val signUpEmailBtn: String,
    val forgotPassword: String,
    val resetSentMsg: String,
    val invalidEmailMsg: String,
    val shortPasswordMsg: String,
)

internal fun loginCopyFor(language: LoginLanguage): LoginCopy = when (language) {
    LoginLanguage.ENGLISH -> LoginCopy(
        welcomeTo = "Welcome to",
        tagline = "Connect • Chat • Explore • Enjoy",
        continueGoogle = "Continue with Google",
        createAccount = "Create New Account",
        agreePrefix = "I agree to the ",
        termsLabel = "Terms of Service",
        andWord = " and ",
        privacyLabel = "Privacy Policy",
        welcomeCoins = "1,500 Welcome Star Coins",
        featureMic = "8-Mic Rooms",
        featureGifts = "Star Gifts",
        featureGames = "Party Games",
        mustAgreeError = "Please agree to the Terms of Service and Privacy Policy to continue.",
        secureNote = "Secured Login • Single-Device 1-Year Session",
        orEmailDivider = "OR LOGIN WITH EMAIL",
        emailTabLogin = "Sign In",
        emailTabSignup = "Sign Up",
        emailHint = "Email Address",
        passwordHint = "Password (min 6 chars)",
        signInEmailBtn = "Login with Email",
        signUpEmailBtn = "Create Account with Email",
        forgotPassword = "Forgot Password?",
        resetSentMsg = "Password reset link sent to your email!",
        invalidEmailMsg = "Please enter a valid email address.",
        shortPasswordMsg = "Password must be at least 6 characters.",
    )
    LoginLanguage.HINGLISH -> LoginCopy(
        welcomeTo = "Swagat hai",
        tagline = "Connect • Chat • Explore • Enjoy",
        continueGoogle = "Google se Continue karein",
        createAccount = "Naya Account Banayein",
        agreePrefix = "Main ",
        termsLabel = "Terms of Service",
        andWord = " aur ",
        privacyLabel = "Privacy Policy",
        welcomeCoins = "1,500 Welcome Star Coins",
        featureMic = "8-Mic Rooms",
        featureGifts = "Star Gifts",
        featureGames = "Party Games",
        mustAgreeError = "Aage badhne ke liye Terms of Service aur Privacy Policy par tick karein.",
        secureNote = "Secure Login • Single-Device 1-Year Session",
        orEmailDivider = "YA EMAIL AUR PASSWORD SE",
        emailTabLogin = "Login",
        emailTabSignup = "Naya ID",
        emailHint = "Email Address",
        passwordHint = "Password (kam se kam 6 akshar)",
        signInEmailBtn = "Email se Login karein",
        signUpEmailBtn = "Email se Account banayein",
        forgotPassword = "Password bhool gaye?",
        resetSentMsg = "Password reset link aapke email par bhej diya gaya!",
        invalidEmailMsg = "Sahi email address dalein.",
        shortPasswordMsg = "Password kam se kam 6 characters ka hona chahiye.",
    )
    LoginLanguage.HINDI -> LoginCopy(
        welcomeTo = "स्वागत है",
        tagline = "जुड़ें • चैट करें • एक्सप्लोर करें • आनंद लें",
        continueGoogle = "Google से जारी रखें",
        createAccount = "नया अकाउंट बनाएं",
        agreePrefix = "मैं सहमत हूँ ",
        termsLabel = "सेवा की शर्तें",
        andWord = " और ",
        privacyLabel = "गोपनीयता नीति",
        welcomeCoins = "1,500 वेलकम स्टार कॉइन्स",
        featureMic = "8-माइक रूम",
        featureGifts = "स्टार गिफ्ट्स",
        featureGames = "पार्टी गेम्स",
        mustAgreeError = "आगे बढ़ने के लिए सेवा की शर्तों और गोपनीयता नीति से सहमत हों।",
        secureNote = "सुरक्षित लॉगिन • सिंगल-डिवाइस 1-साल सेशन",
        orEmailDivider = "या ईमेल और पासवर्ड से लॉगिन करें",
        emailTabLogin = "लॉगिन",
        emailTabSignup = "नया अकाउंट",
        emailHint = "ईमेल पता",
        passwordHint = "पासवर्ड (कम से कम 6 अक्षर)",
        signInEmailBtn = "ईमेल से लॉगिन करें",
        signUpEmailBtn = "ईमेल से अकाउंट बनाएं",
        forgotPassword = "पासवर्ड भूल गए?",
        resetSentMsg = "पासवर्ड रीसेट लिंक आपके ईमेल पर भेज दिया गया है!",
        invalidEmailMsg = "कृपया सही ईमेल पता दर्ज करें।",
        shortPasswordMsg = "पासवर्ड कम से कम 6 अक्षरों का होना चाहिए।",
    )
}

/**
 * Full-bleed midnight purple & gold concert stage backdrop inspired by the AS Star Fire login mockup.
 * Renders glowing top spotlights, side stage pillars, subtle floating dust sparks, and bottom flame ribbons.
 */
@Composable
internal fun LoginStageBackdrop(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "loginStagePulse")
    val glowPulse by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glowPulse"
    )
    val drift by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "musicDrift"
    )

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF050403))) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.bg_royal_gold_arch),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Translucent dark purple-black stage veil so both the golden palace arch and spotlights shine
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color(0xFF14052B).copy(alpha = 0.28f),
                0.35f to Color(0xFF120426).copy(alpha = 0.34f),
                0.65f to Color(0xFF0B0318).copy(alpha = 0.48f),
                1f to Color(0xFF05020C).copy(alpha = 0.56f),
            )
        )

        // Central spotlight glow behind the AS Star Fire emblem
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF9C27B0).copy(alpha = 0.42f * glowPulse),
                    Color(0xFF6A1B9A).copy(alpha = 0.22f * glowPulse),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.24f),
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.5f, h * 0.24f)
        )

        // Diagonal stage spotlights sweeping down from ceiling
        val leftBeam = Path().apply {
            moveTo(w * 0.14f, 0f)
            lineTo(w * 0.31f, 0f)
            lineTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.10f, h * 0.44f)
            close()
        }
        drawPath(
            path = leftBeam,
            brush = Brush.verticalGradient(
                0f to Color(0xFFDA70FF).copy(alpha = 0.26f * glowPulse),
                1f to Color.Transparent,
                startY = 0f,
                endY = h * 0.44f
            )
        )
        val rightBeam = Path().apply {
            moveTo(w * 0.69f, 0f)
            lineTo(w * 0.86f, 0f)
            lineTo(w * 0.90f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.44f)
            close()
        }
        drawPath(
            path = rightBeam,
            brush = Brush.verticalGradient(
                0f to Color(0xFFD580FF).copy(alpha = 0.24f * glowPulse),
                1f to Color.Transparent,
                startY = 0f,
                endY = h * 0.44f
            )
        )

        // Subtle dark stage pillars flanking both sides with warm gold edge highlights
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF210A42), Color(0xFF0E031E))),
            topLeft = Offset(0f, h * 0.28f),
            size = Size(w * 0.085f, h * 0.72f)
        )
        drawLine(
            color = Color(0xFFFFC107).copy(alpha = 0.25f),
            start = Offset(w * 0.085f, h * 0.29f),
            end = Offset(w * 0.085f, h * 0.92f),
            strokeWidth = 2.5f
        )
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF210A42), Color(0xFF0E031E))),
            topLeft = Offset(w * 0.915f, h * 0.28f),
            size = Size(w * 0.085f, h * 0.72f)
        )
        drawLine(
            color = Color(0xFFFFC107).copy(alpha = 0.25f),
            start = Offset(w * 0.915f, h * 0.29f),
            end = Offset(w * 0.915f, h * 0.92f),
            strokeWidth = 2.5f
        )

        // Warm golden flame energy ribbons curling around bottom corners
        val bottomLeftFlame = Path().apply {
            moveTo(0f, h * 0.86f)
            quadraticTo(w * 0.14f, h * 0.92f, w * 0.34f, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = bottomLeftFlame,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFB300).copy(alpha = 0.38f * glowPulse), Color(0xFFFF6D00).copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * 0.04f, h * 0.97f),
                radius = w * 0.48f
            )
        )
        val bottomRightFlame = Path().apply {
            moveTo(w, h * 0.86f)
            quadraticTo(w * 0.86f, h * 0.92f, w * 0.66f, h)
            lineTo(w, h)
            close()
        }
        drawPath(
            path = bottomRightFlame,
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFB300).copy(alpha = 0.38f * glowPulse), Color(0xFFFF6D00).copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * 0.96f, h * 0.97f),
                radius = w * 0.48f
            )
        )

        // Bottom sweeping gold light arcs
        drawArc(
            brush = Brush.horizontalGradient(listOf(Color(0xFFFFE57F), Color(0xFFFF9800), Color.Transparent)),
            startAngle = 200f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(-w * 0.18f, h * 0.88f),
            size = Size(w * 0.62f, h * 0.24f),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
        drawArc(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFF9800), Color(0xFFFFE57F))),
            startAngle = 270f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(w * 0.56f, h * 0.88f),
            size = Size(w * 0.62f, h * 0.24f),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )

        // Shimmering ambient stars & gold dust specks
        val specks = listOf(
            Triple(0.08f, 0.16f, 2.5f), Triple(0.18f, 0.10f, 3.2f), Triple(0.84f, 0.15f, 2.8f),
            Triple(0.92f, 0.23f, 3.5f), Triple(0.12f, 0.34f, 2.2f), Triple(0.89f, 0.38f, 2.6f),
            Triple(0.24f, 0.46f, 2.0f), Triple(0.76f, 0.44f, 2.4f), Triple(0.06f, 0.72f, 2.8f),
            Triple(0.94f, 0.76f, 2.4f), Triple(0.50f, 0.96f, 3.0f),
        )
        specks.forEachIndexed { idx, (fx, fy, r) ->
            val yOffset = if (idx % 2 == 0) drift else -drift
            drawCircle(
                color = if (idx % 3 == 0) Color(0xFFFFE57F).copy(alpha = 0.75f * glowPulse)
                else Color(0xFFE0B3FF).copy(alpha = 0.6f * glowPulse),
                radius = r,
                center = Offset(w * fx, h * fy + yOffset)
            )
        }
        }
    }
}

/**
 * Glowing elliptical purple & gold stage podium ring beneath the AS Star Fire emblem.
 */
@Composable
internal fun StagePodiumGlow(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Soft purple reflection pool on floor
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFB44CFF).copy(alpha = 0.55f), Color(0xFF6A1B9A).copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.52f
            ),
            topLeft = Offset(0f, 0f),
            size = Size(w, h)
        )
        // Outer golden rim
        drawOval(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFFB300), Color(0xFFFFF1A8), Color(0xFFFFB300), Color.Transparent)),
            topLeft = Offset(w * 0.04f, h * 0.14f),
            size = Size(w * 0.92f, h * 0.72f),
            style = Stroke(width = 3.5f)
        )
        // Inner neon magenta ring
        drawOval(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFE040FB), Color(0xFFF3E5F5), Color(0xFFE040FB), Color.Transparent)),
            topLeft = Offset(w * 0.13f, h * 0.24f),
            size = Size(w * 0.74f, h * 0.52f),
            style = Stroke(width = 4.5f)
        )
    }
}

/**
 * Top-right translucent pill selector for English / Hinglish / Hindi login copy.
 */
@Composable
internal fun LoginLanguagePill(
    selected: LoginLanguage,
    onSelected: (LoginLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xFF1E0B38).copy(alpha = 0.82f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(50))
                .clickable { expanded = true }
                .testTag("login_language_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(selected.label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(2.dp))
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Select language", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color(0xFF230F42),
        ) {
            LoginLanguage.entries.forEach { lang ->
                DropdownMenuItem(
                    text = {
                        Text(
                            lang.label,
                            color = if (lang == selected) Color(0xFFFFE57F) else Color.White,
                            fontWeight = if (lang == selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelected(lang)
                    }
                )
            }
        }
    }
}

/**
 * Clean colorful Google "G" badge drawn with Canvas arcs for the login pill button.
 */
@Composable
internal fun GoogleGIcon(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CircleShape)
            .background(Color.White)
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.68f)) {
            val stroke = size.minDimension * 0.23f
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(inset, inset)

            // Red top arc
            drawArc(Color(0xFFEA4335), 215f, 105f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
            // Yellow left arc
            drawArc(Color(0xFFFBBC05), 145f, 75f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
            // Green bottom arc
            drawArc(Color(0xFF34A853), 40f, 110f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
            // Blue right arc
            drawArc(Color(0xFF4285F4), -8f, 55f, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
            // Blue horizontal crossbar
            drawLine(
                color = Color(0xFF4285F4),
                start = Offset(size.width * 0.50f, size.height * 0.50f),
                end = Offset(size.width - inset * 0.25f, size.height * 0.50f),
                strokeWidth = stroke,
                cap = StrokeCap.Butt
            )
        }
    }
}

/**
 * Clean in-app Terms of Service / Privacy Policy dialog triggered from the login agreement links.
 */
@Composable
internal fun LoginPolicyDialog(
    isPrivacy: Boolean,
    onDismiss: () -> Unit,
) {
    val title = if (isPrivacy) "Privacy Policy" else "Terms of Service"
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1F0C3A),
        titleContentColor = Color(0xFFFFE57F),
        textContentColor = Color(0xFFEADFFF),
        title = { Text(title, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isPrivacy) {
                    Text(
                        "• Google Account Info: AS Star Fire uses Google Sign-In via Firebase Authentication to securely store your display name, email, and profile photo.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Device & Session Security: Your login session is bound to one active device for up to 1 year to protect your coins, diamonds, and management roles.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Mic & Camera Permissions: Microphone is used only inside live voice rooms, and camera is used only when you choose optional Face Verification.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Data Control: You may sign out anytime from your Profile or contact Support for account assistance.",
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text(
                        "• Respectful Voice Rooms: Harassment, spam, abusive audio, or impersonating Official/Admin/Manager staff is strictly prohibited.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Star Coins & Diamonds: Virtual coins, gifts, VIP perks, and frames are in-app digital items managed by official policies.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Authorized Resellers Only: Only deal with verified Coin Sellers listed inside the official Reseller Center.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Enforcement: Accounts violating AS Star Fire rules may be muted, kicked, or suspended by authorized admins.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it", color = Color(0xFFFFE57F), fontWeight = FontWeight.Bold)
            }
        }
    )
}
