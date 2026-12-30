package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CameraFront
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.FaceVerificationRepository
import com.example.data.FaceVerifyOutcome
import com.example.data.UserProfile
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldCard
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipObsidianBackdrop
import com.example.ui.components.VipTextMuted
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

@androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
@Composable
fun FaceVerificationScreen(
    profile: UserProfile?,
    repository: FaceVerificationRepository,
    requireForHostingHint: Boolean = false,
    onVerifiedSuccess: (FaceVerifyOutcome.Verified) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionDenied = !granted
    }

    var guideText by remember { mutableStateOf("अपना चेहरा गोल फ्रेम के बीच में रखें") }
    var isFaceReady by remember { mutableStateOf(false) }
    var steadyFrames by remember { mutableIntStateOf(0) }
    var isSubmitting by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf<FaceVerifyOutcome?>(null) }
    var scanSessionKey by remember { mutableIntStateOf(0) }

    fun resetScanner() {
        outcome = null
        steadyFrames = 0
        isFaceReady = false
        isSubmitting = false
        guideText = "अपना चेहरा गोल फ्रेम के बीच में रखें"
        scanSessionKey += 1
    }

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("face_verify_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = VipGoldHighlight
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Face Verification (Host KYC)",
                        style = MaterialTheme.typography.titleMedium,
                        color = VipGoldHighlight,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "1 Face = 1 Host / User ID Security",
                        style = MaterialTheme.typography.bodySmall,
                        color = VipTextMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (profile?.faceVerified == true) StarFireEmerald.copy(alpha = 0.2f) else VipGoldBright.copy(alpha = 0.16f),
                    border = BorderStroke(
                        1.dp,
                        if (profile?.faceVerified == true) StarFireEmerald else VipGoldBright
                    )
                ) {
                    Text(
                        text = if (profile?.faceVerified == true) "✓ Verified" else "Required",
                        color = if (profile?.faceVerified == true) StarFireEmerald else VipGoldHighlight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (requireForHostingHint && profile?.faceVerified != true) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VipGoldBright.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, VipGoldBright.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Security,
                            contentDescription = "Security Notice",
                            tint = VipGoldHighlight,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Host बनने या Live Room खोलने से पहले Face Verification ज़रूरी है। एक चेहरे से सिर्फ एक ही ID लॉगिन हो सकती है।",
                            color = Color.White,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Camera or Permission Card
            when {
                !hasCameraPermission -> {
                    VipGoldCard(contentPadding = 20.dp) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = VipGoldBright.copy(alpha = 0.15f),
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.CameraFront,
                                        contentDescription = "Camera Permission",
                                        tint = VipGoldHighlight,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Camera Permission Required",
                                style = MaterialTheme.typography.titleMedium,
                                color = VipGoldHighlight,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (permissionDenied) {
                                    "Camera permission denied. Please allow camera access to complete face verification and protect your account."
                                } else {
                                    "We use your front camera on-device to verify your face. Only encrypted geometric ratios are stored — no raw photo is uploaded."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = VipTextMuted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            VipGoldButton(
                                text = "Allow Camera",
                                testTag = "face_verify_allow_camera_button",
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }
                            )
                        }
                    }
                }

                outcome != null -> {
                    val currentOutcome = outcome
                    if (currentOutcome != null) {
                        FaceResultCard(
                            outcome = currentOutcome,
                            onContinue = {
                                val ok = currentOutcome as? FaceVerifyOutcome.Verified
                                if (ok != null) onVerifiedSuccess(ok) else onBack()
                            },
                            onRetry = ::resetScanner
                        )
                    }
                }

                else -> {
                    // Live CameraX + ML Kit Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(370.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        FaceCameraPreview(
                            sessionKey = scanSessionKey,
                            isPaused = isSubmitting || outcome != null,
                            onGuideUpdate = { text, ready, count ->
                                guideText = text
                                isFaceReady = ready
                                steadyFrames = count
                            },
                            onFaceCaptured = { signature, hash ->
                                val safeProfile = profile
                                if (safeProfile == null) {
                                    outcome = FaceVerifyOutcome.Error("Profile loading. Please try again.")
                                    return@FaceCameraPreview
                                }
                                if (isSubmitting || outcome != null) return@FaceCameraPreview
                                isSubmitting = true
                                guideText = "वेरीफाई हो रहा है..."
                                scope.launch {
                                    val result = repository.verifyAndBindFace(safeProfile, signature, hash)
                                    isSubmitting = false
                                    outcome = result
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Oval Guide Overlay
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeColor = when {
                                isSubmitting -> VipGoldHighlight
                                isFaceReady -> StarFireEmerald
                                else -> VipGoldBright.copy(alpha = 0.85f)
                            }
                            val ovalW = size.width * 0.64f
                            val ovalH = size.height * 0.72f
                            val left = (size.width - ovalW) / 2f
                            val top = (size.height - ovalH) / 2f
                            drawOval(
                                color = strokeColor,
                                topLeft = Offset(left, top),
                                size = androidx.compose.ui.geometry.Size(ovalW, ovalH),
                                style = Stroke(width = 6f)
                            )
                        }

                        // Status Pill inside Bottom of Preview
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xCC0D0A06),
                            border = BorderStroke(
                                1.dp,
                                if (isFaceReady) StarFireEmerald else VipGoldBright.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp, start = 16.dp, end = 16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(
                                        color = VipGoldHighlight,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        Icons.Rounded.FaceRetouchingNatural,
                                        contentDescription = "Face Guide",
                                        tint = if (isFaceReady) StarFireEmerald else VipGoldHighlight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isFaceReady && !isSubmitting) "$guideText ($steadyFrames/3)" else guideText,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 1 Face = 1 ID Rules Card
            VipGoldCard(contentPadding = 14.dp) {
                Text(
                    text = "Face Verification Rules",
                    style = MaterialTheme.typography.titleSmall,
                    color = VipGoldHighlight,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• 1 फेस से सिर्फ 1 ही ID वेरीफाई और लॉगिन हो सकती है।\n" +
                        "• दूसरी ID पर वही चेहरा लगाने की कोशिश ऑटोमेटिक ब्लॉक होगी।\n" +
                        "• Host बनने और Voice Room चलाने के लिए यह वेरिफिकेशन अनिवार्य है।\n" +
                        "• आपकी कोई भी फोटो सर्वर पर सेव नहीं होती (only encrypted ratio hash).",
                    style = MaterialTheme.typography.bodySmall,
                    color = VipTextMuted,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Current ID: ${profile?.displayId ?: "—"}",
                        color = VipGoldBright,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (profile?.faceVerified == true) "Face Locked ✓" else "Not Linked",
                        color = if (profile?.faceVerified == true) StarFireEmerald else VipTextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FaceResultCard(
    outcome: FaceVerifyOutcome,
    onContinue: () -> Unit,
    onRetry: () -> Unit,
) {
    val (icon, tint, title, body) = when (outcome) {
        is FaceVerifyOutcome.Verified -> Quad(
            Icons.Rounded.CheckCircle,
            StarFireEmerald,
            if (outcome.alreadyBoundToMe) "Face Matched ✓" else "Verification Complete ✓",
            outcome.message
        )
        is FaceVerifyOutcome.BlockedDuplicate -> Quad(
            Icons.Rounded.Block,
            StarFireCoral,
            "Duplicate Face Blocked",
            "${outcome.message}\n\nLinked Account: ${outcome.existingName} (ID: ${outcome.existingDisplayId})"
        )
        is FaceVerifyOutcome.Mismatch -> Quad(
            Icons.Rounded.WarningAmber,
            VipGoldBright,
            "Face Mismatch",
            outcome.message
        )
        is FaceVerifyOutcome.Error -> Quad(
            Icons.Rounded.WarningAmber,
            StarFireCoral,
            "Verification Error",
            outcome.message
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = VipCardDarkElevated,
        border = BorderStroke(1.5.dp, tint.copy(alpha = 0.85f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(22.dp)
        ) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(60.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = tint,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(18.dp))
            if (outcome is FaceVerifyOutcome.Verified) {
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StarFireEmerald,
                        contentColor = Color(0xFF062116)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("face_verify_done_button")
                ) {
                    Text("Continue", fontWeight = FontWeight.Black)
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onRetry,
                        border = BorderStroke(1.dp, VipGoldBright),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("face_verify_retry_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Retry", tint = VipGoldHighlight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Try Again", color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onContinue,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VipGoldDeep,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("face_verify_close_button")
                    ) {
                        Text("Close", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@androidx.camera.core.ExperimentalGetImage
@Composable
private fun FaceCameraPreview(
    sessionKey: Int,
    isPaused: Boolean,
    onGuideUpdate: (String, Boolean, Int) -> Unit,
    onFaceCaptured: (List<Double>, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val detector = remember {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .setMinFaceSize(0.22f)
            .build()
        FaceDetection.getClient(options)
    }

    val capturedFlag = remember(sessionKey) { AtomicBoolean(false) }
    val steadyCounter = remember(sessionKey) { intArrayOf(0) }
    val lastAnalyzedMs = remember { longArrayOf(0L) }

    DisposableEffect(lifecycleOwner, sessionKey) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var boundProvider: ProcessCameraProvider? = null

        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                boundProvider = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val resolutionSelector = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(320, 240),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    )
                    .build()

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setResolutionSelector(resolutionSelector)
                    .build()

                analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                    val now = System.currentTimeMillis()
                    if (isPaused || capturedFlag.get() || now - lastAnalyzedMs[0] < 220L) {
                        imageProxy.close()
                        return@setAnalyzer
                    }
                    lastAnalyzedMs[0] = now

                    val mediaImage = imageProxy.image
                    if (mediaImage == null) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                    detector.process(image)
                        .addOnSuccessListener(mainExecutor) { faces ->
                            if (capturedFlag.get() || isPaused) return@addOnSuccessListener
                            when {
                                faces.isEmpty() -> {
                                    steadyCounter[0] = 0
                                    onGuideUpdate("अपना चेहरा गोल फ्रेम के बीच में रखें", false, 0)
                                }
                                faces.size > 1 -> {
                                    steadyCounter[0] = 0
                                    onGuideUpdate("सिर्फ एक ही चेहरा कैमरा में होना चाहिए", false, 0)
                                }
                                else -> {
                                    val face = faces[0]
                                    val yaw = abs(face.headEulerAngleY)
                                    val roll = abs(face.headEulerAngleZ)
                                    val leftOpen = face.leftEyeOpenProbability ?: 1f
                                    val rightOpen = face.rightEyeOpenProbability ?: 1f

                                    when {
                                        yaw > 18f || roll > 15f -> {
                                            steadyCounter[0] = 0
                                            onGuideUpdate("सीधा कैमरे की ओर देखें", false, 0)
                                        }
                                        leftOpen < 0.35f || rightOpen < 0.35f -> {
                                            steadyCounter[0] = 0
                                            onGuideUpdate("आँखें खुली रखें और रोशनी में आएं", false, 0)
                                        }
                                        else -> {
                                            val pair = FaceVerificationRepository.computeFaceSignatureAndHash(face)
                                            if (pair == null) {
                                                steadyCounter[0] = 0
                                                onGuideUpdate("चेहरा थोड़ा पास लाएं", false, 0)
                                            } else {
                                                steadyCounter[0] += 1
                                                val count = steadyCounter[0]
                                                onGuideUpdate("बिल्कुल सही! स्थिर रहें...", true, count.coerceAtMost(3))
                                                if (count >= 3 && capturedFlag.compareAndSet(false, true)) {
                                                    onFaceCaptured(pair.first, pair.second)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        .addOnFailureListener(mainExecutor) {
                            onGuideUpdate("कैमरा स्कैन रिफ्रेश हो रहा है...", false, 0)
                        }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                }

                val selector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
            } catch (_: Exception) {
                onGuideUpdate("कैमरा उपलब्ध नहीं है।", false, 0)
            }
        }
        cameraProviderFuture.addListener(listener, mainExecutor)

        onDispose {
            try {
                boundProvider?.unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            detector.close()
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
