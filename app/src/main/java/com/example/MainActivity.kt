package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.DeviceSessionManager
import com.example.auth.signOutFromStarFire
import com.example.data.AdminManagementRepository
import com.example.data.CoinTradingRepository
import com.example.data.FaceVerificationRepository
import com.example.data.ManagementRepository
import com.example.data.RoomSystemRepository
import com.example.data.SocialAppRepository
import com.example.data.StarFireRepository
import com.example.data.appLabelsFor
import com.example.ui.components.RivaGoldBottomBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import com.example.data.ProfileModuleRepository
import com.example.ui.screens.AdminAssetManagementScreen
import com.example.ui.screens.AdminContentStudioScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.security.BreachStatus
import com.example.security.DpdpConsentStore
import com.example.security.DpdpRepository
import com.example.ui.screens.AudioRoomListScreen
import com.example.ui.screens.CoinSellerWithdrawalScreen
import com.example.ui.screens.CoinTradingScreen
import com.example.ui.screens.CpRelationshipScreen
import com.example.ui.screens.DpdpGateScreen
import com.example.ui.screens.PrivacyCenterScreen
import com.example.ui.viewmodel.CoinTradingViewModel
import com.example.ui.screens.CreateRoomScreen
import com.example.ui.screens.CreateRoomSheetContent
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.FaceVerificationScreen
import com.example.ui.screens.FamilyModuleScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.ManagerPanelScreen
import com.example.ui.screens.MomentsScreen
import com.example.ui.screens.MusicLibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RankingsScreen
import com.example.ui.screens.ResellersScreen
import com.example.ui.screens.RivaHomeScreen
import com.example.ui.screens.RivaInboxScreen
import com.example.ui.screens.RivaMomentsScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.screens.VipScreen
import com.example.ui.screens.VoiceRoomScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.state.MainTab
import com.example.ui.state.ProfileSubScreen
import com.example.ui.state.UiState
import com.example.ui.theme.ASStarFireTheme
import com.example.ui.theme.StageBgDeep
import com.example.ui.theme.StarFireBg
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireTextPrimary
import com.example.ui.viewmodel.AdminManagementViewModel
import com.example.ui.viewmodel.ManagementViewModel
import com.example.ui.viewmodel.ProfileModuleViewModel
import com.example.ui.viewmodel.RoomDetailViewModel
import com.example.ui.viewmodel.RoomSystemViewModel
import com.example.ui.viewmodel.SocialAppViewModel
import com.example.ui.viewmodel.StarFireViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.material3.CircularProgressIndicator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val OWNER_ADMIN_EMAILS = setOf(
    "asfsocialdreamhubpvtltd@gmail.com",
    "hpnofpayr@gmail.com",
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT,
            ),
        )
        setContent {
            ASStarFireTheme {
                StarFireAppRoot()
            }
        }
    }
}

private data class StartupDeps(
    val auth: FirebaseAuth,
    val db: FirebaseFirestore,
    val localDeviceId: String,
    val initialUser: FirebaseUser?,
    val dpdpStore: DpdpConsentStore,
    val initialDpdpConsent: com.example.security.DpdpConsentState?,
)

@Composable
private fun StarFireAppRoot() {
    val context = LocalContext.current
    var startupDeps by remember { mutableStateOf<StartupDeps?>(null) }
    var startupError by remember { mutableStateOf<String?>(null) }
    var retryCount by remember { mutableStateOf(0) }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(null) }

    // Commit Frame 0 & initial SurfaceSyncGroup cleanly before any disk I/O or SDK init
    LaunchedEffect(retryCount) {
        withFrameNanos { }
        withFrameNanos { }
        startupError = null
        val appContext = context.applicationContext
        val result = withContext(Dispatchers.IO) {
            runCatching {
                if (FirebaseApp.getApps(appContext).isEmpty()) {
                    FirebaseApp.initializeApp(appContext)
                }
                check(FirebaseApp.getApps(appContext).isNotEmpty()) {
                    "Firebase config (app/google-services.json) is missing in this APK. Build with google-services.json and debug.keystore.base64."
                }
                val auth = Firebase.auth
                val dbId = appContext.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                val deviceId = DeviceSessionManager.getOrCreateDeviceId(appContext)
                val dpdpStore = DpdpConsentStore(appContext)
                val user = auth.currentUser
                val initialConsent = user?.uid?.let { dpdpStore.load(it) }
                StartupDeps(
                    auth = auth,
                    db = db,
                    localDeviceId = deviceId,
                    initialUser = user,
                    dpdpStore = dpdpStore,
                    initialDpdpConsent = initialConsent,
                )
            }
        }
        result.onSuccess { deps ->
            currentUser = deps.initialUser
            startupDeps = deps
        }.onFailure { err ->
            Log.e("StarFireApp", "Startup initialization failed", err)
            startupError = err.localizedMessage ?: "Failed to initialize app services. Please retry."
        }
    }

    val deps = startupDeps
    if (deps == null) {
        // Pure zero-bitmap Frame 0 splash so SurfaceSyncGroup completes well under 16ms
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color(0xFF140B24), Color(0xFF0A060E), Color(0xFF050403))
                    )
                )
        ) {
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .background(StarFireCoral, RoundedCornerShape(22.dp))
                ) {
                    Text(
                        text = "AS",
                        style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "AS Star Fire",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = StarFireGold,
                    fontWeight = FontWeight.ExtraBold
                )
                val errMsg = startupError
                if (errMsg != null) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF3E1028),
                        border = BorderStroke(1.dp, StarFireCoral),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        androidx.compose.foundation.layout.Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = errMsg,
                                color = Color.White,
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { retryCount += 1 },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StarFireGold,
                                    contentColor = Color(0xFF2B1800)
                                ),
                                modifier = Modifier.testTag("startup_retry_button")
                            ) {
                                Text("Retry", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
        return
    }

    DisposableEffect(deps.auth) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        deps.auth.addAuthStateListener(listener)
        onDispose { deps.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = deps.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedStarFireApp(
                firestoreDb = deps.db,
                localDeviceId = deps.localDeviceId,
                currentUserId = user.uid,
                currentUserEmail = user.email.orEmpty(),
                isEmailVerified = user.isEmailVerified,
                initialDisplayName = user.displayName ?: "Star Guest",
                initialAvatarUrl = user.photoUrl?.toString().orEmpty(),
                dpdpStore = deps.dpdpStore,
                preloadedDpdpConsent = deps.initialDpdpConsent?.takeIf { it.userId == user.uid },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedStarFireApp(
    firestoreDb: FirebaseFirestore,
    localDeviceId: String,
    currentUserId: String,
    currentUserEmail: String,
    isEmailVerified: Boolean,
    initialDisplayName: String,
    initialAvatarUrl: String,
    dpdpStore: DpdpConsentStore,
    preloadedDpdpConsent: com.example.security.DpdpConsentState?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val isSuperAdmin = remember(currentUserEmail, isEmailVerified) {
        isEmailVerified && currentUserEmail.trim().lowercase() in OWNER_ADMIN_EMAILS
    }
    val dpdpRepo = remember(firestoreDb) { DpdpRepository(firestoreDb, Firebase.auth) }
    var dpdpConsent by remember(currentUserId) {
        mutableStateOf(preloadedDpdpConsent ?: com.example.security.DpdpConsentState(userId = currentUserId))
    }
    var dpdpHydrating by remember(currentUserId) {
        mutableStateOf(preloadedDpdpConsent == null || preloadedDpdpConsent.requiresOnboardingGate)
    }
    var dpdpBusy by remember { mutableStateOf(false) }

    // Off-main-thread local + one-time cloud hydration BEFORE instantiating 7 ViewModels / Firestore listeners
    LaunchedEffect(currentUserId, dpdpRepo, dpdpStore) {
        if (dpdpHydrating) {
            val localState = withContext(Dispatchers.IO) { dpdpStore.load(currentUserId) }
            if (!localState.requiresOnboardingGate) {
                dpdpConsent = localState
                dpdpHydrating = false
            } else {
                val cloudState = dpdpRepo.fetchLatestConsent(currentUserId)
                if (cloudState != null) {
                    withContext(Dispatchers.IO) { dpdpStore.save(cloudState) }
                    dpdpConsent = cloudState
                } else {
                    dpdpConsent = localState
                }
                dpdpHydrating = false
            }
        }
    }

    if (dpdpHydrating) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color(0xFF140B24), Color(0xFF0A060E), Color(0xFF050403))
                    )
                )
        ) {
            androidx.compose.material3.CircularProgressIndicator(color = StarFireGold)
        }
        return
    }

    if (dpdpConsent.requiresOnboardingGate || dpdpConsent.isMinorBlocked) {
        DpdpGateScreen(
            userId = currentUserId,
            existingState = dpdpConsent,
            isBusy = dpdpBusy,
            onSaveConsent = { nextState ->
                dpdpBusy = true
                dpdpConsent = nextState
                scope.launch {
                    withContext(Dispatchers.IO) { dpdpStore.save(nextState) }
                    val res = dpdpRepo.recordConsent(nextState)
                    dpdpBusy = false
                    res.onFailure { err ->
                        snackbarHostState.showSnackbar(err.message ?: "Saved locally; cloud sync pending.")
                    }
                }
            },
            onSignOut = {
                signOutFromStarFire(
                    credentialManager = CredentialManager.create(context),
                    scope = scope
                )
            }
        )
        return
    }

    val mainViewModel: StarFireViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                StarFireViewModel(
                    repository = StarFireRepository(firestoreDb),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    initialAvatarUrl = initialAvatarUrl,
                    localDeviceId = localDeviceId,
                )
            }
        }
    )

    val profileViewModel: ProfileModuleViewModel = viewModel(
        key = "profile_mod_$currentUserId",
        factory = viewModelFactory {
            initializer {
                ProfileModuleViewModel(
                    repo = ProfileModuleRepository(firestoreDb, Firebase.auth),
                    currentUserId = currentUserId,
                    isSuperAdmin = isSuperAdmin,
                    onFeedback = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
            }
        }
    )

    val socialViewModel: SocialAppViewModel = viewModel(
        key = "social_mod_$currentUserId",
        factory = viewModelFactory {
            initializer {
                SocialAppViewModel(
                    repo = SocialAppRepository(firestoreDb, Firebase.auth),
                    currentUserId = currentUserId,
                    isSuperAdmin = isSuperAdmin,
                    onFeedback = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
            }
        }
    )

    val roomSystemViewModel: RoomSystemViewModel = viewModel(
        key = "room_sys_$currentUserId",
        factory = viewModelFactory {
            initializer {
                RoomSystemViewModel(
                    repo = RoomSystemRepository(firestoreDb, Firebase.auth),
                    currentUserId = currentUserId,
                    onFeedback = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
            }
        }
    )

    val adminMgmtViewModel: AdminManagementViewModel = viewModel(
        key = "admin_mgmt_${currentUserId}_$isSuperAdmin",
        factory = viewModelFactory {
            initializer {
                AdminManagementViewModel(
                    repo = AdminManagementRepository(firestoreDb, Firebase.auth),
                    isSuperAdmin = isSuperAdmin,
                    onFeedback = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
            }
        }
    )

    val managementViewModel: ManagementViewModel = viewModel(
        key = "mgmt_sys_${currentUserId}_$isSuperAdmin",
        factory = viewModelFactory {
            initializer {
                ManagementViewModel(
                    repo = ManagementRepository(firestoreDb, Firebase.auth),
                    currentUserId = currentUserId,
                    isSuperAdmin = isSuperAdmin,
                    onFeedback = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                )
            }
        }
    )

    val coinTradingViewModel: CoinTradingViewModel = viewModel(
        key = "coin_trading_${currentUserId}_$isSuperAdmin",
        factory = CoinTradingViewModel.Factory(
            repo = CoinTradingRepository(firestoreDb, Firebase.auth),
            currentUserId = currentUserId,
            isAdmin = isSuperAdmin
        )
    )

    val profileState by mainViewModel.profileState.collectAsStateWithLifecycle()
    val sessionRegistered by mainViewModel.sessionRegistered.collectAsStateWithLifecycle()
    val liveRoomsState by mainViewModel.liveRoomsState.collectAsStateWithLifecycle()
    val roomRankFrames by mainViewModel.roomRankFrames.collectAsStateWithLifecycle()
    val isBusy by mainViewModel.isBusy.collectAsStateWithLifecycle()
    val profileSyncing by mainViewModel.profileSyncing.collectAsStateWithLifecycle()
    val modBusy by profileViewModel.isBusy.collectAsStateWithLifecycle()
    val socialBusy by socialViewModel.isBusy.collectAsStateWithLifecycle()
    val appLanguage by socialViewModel.language.collectAsStateWithLifecycle()
    val banners by socialViewModel.banners.collectAsStateWithLifecycle()
    val following by socialViewModel.following.collectAsStateWithLifecycle()
    val friendRequests by socialViewModel.friendRequests.collectAsStateWithLifecycle()
    val notifications by socialViewModel.notifications.collectAsStateWithLifecycle()
    val labels = remember(appLanguage) { appLabelsFor(appLanguage) }
    val faceVerifyRepo = remember(firestoreDb) { FaceVerificationRepository(firestoreDb, Firebase.auth) }
    val breachReports by remember(dpdpRepo, isSuperAdmin) {
        dpdpRepo.observeBreachReports(isSuperAdmin)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val profile = (profileState as? UiState.Success)?.data
    val profileErrorMsg = (profileState as? UiState.Error)?.message

    LaunchedEffect(profile?.familyId) {
        profileViewModel.bindActiveFamilyId(profile?.familyId.orEmpty())
    }

    var hasTriggeredKick by remember(currentUserId) { mutableStateOf(false) }

    // Single-Device Login & 1-Year Session Expiry Enforcement
    LaunchedEffect(sessionRegistered, profile?.activeDeviceId, profile?.sessionValidUntilMs) {
        if (!sessionRegistered || profile == null || hasTriggeredKick) return@LaunchedEffect
        val remoteDevice = profile.activeDeviceId
        val expiryMs = profile.sessionValidUntilMs
        val isDeviceMismatch = remoteDevice.isNotBlank() && remoteDevice != localDeviceId
        val isExpired = expiryMs > 0L && System.currentTimeMillis() > expiryMs
        if (!isDeviceMismatch && !isExpired) return@LaunchedEffect
        // Brief guard so a stale pre-write snapshot right after login never kicks out the active device
        kotlinx.coroutines.delay(1500L)
        val latestProfile = (mainViewModel.profileState.value as? UiState.Success)?.data ?: return@LaunchedEffect
        when {
            latestProfile.activeDeviceId.isNotBlank() && latestProfile.activeDeviceId != localDeviceId -> {
                hasTriggeredKick = true
                snackbarHostState.showSnackbar("Signed out: this account logged in on another device.")
                signOutFromStarFire(
                    credentialManager = CredentialManager.create(context),
                    scope = scope
                )
            }
            latestProfile.sessionValidUntilMs > 0L && System.currentTimeMillis() > latestProfile.sessionValidUntilMs -> {
                hasTriggeredKick = true
                snackbarHostState.showSnackbar("Your 1-year session expired. Please sign in again.")
                signOutFromStarFire(
                    credentialManager = CredentialManager.create(context),
                    scope = scope
                )
            }
        }
    }

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var activeRoomId by remember { mutableStateOf<String?>(null) }
    var activeProfileSubScreen by remember { mutableStateOf<ProfileSubScreen?>(null) }
    var walletInitialTab by remember { mutableStateOf("COINS") }
    var showCreateRoomSheet by remember { mutableStateOf(false) }
    var pendingCreateAfterFaceVerify by remember { mutableStateOf<Boolean?>(null) }
    var readNoticeIds by remember(currentUserId) { mutableStateOf(emptySet<String>()) }

    val unreadMessagesCount = remember(friendRequests, notifications, currentUserId) {
        val pendingReqs = friendRequests.count { it.toUserId == currentUserId && it.status == "PENDING" }
        val unreadNotifs = notifications.count { !it.read && it.userId == currentUserId }
        pendingReqs + unreadNotifs
    }

    LaunchedEffect(mainViewModel) {
        mainViewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(coinTradingViewModel) {
        coinTradingViewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val showMessage: (String) -> Unit = remember {
        { msg ->
            scope.launch { snackbarHostState.showSnackbar(msg) }
        }
    }

    val openOrCreateMyRoom: (Boolean) -> Unit = { useSheet ->
        val existingRoom = (liveRoomsState as? UiState.Success)?.data
            ?.firstOrNull { it.hostId == currentUserId && it.status == "LIVE" }
        if (profile?.faceVerified != true && !isSuperAdmin) {
            if (!dpdpConsent.isBiometricAllowed) {
                activeProfileSubScreen = ProfileSubScreen.PRIVACY_CENTER
                showMessage("Host Face KYC ke liye pehle Privacy Center mein Biometric Consent ON karein (DPDP §6).")
            } else {
                pendingCreateAfterFaceVerify = useSheet
                activeProfileSubScreen = ProfileSubScreen.FACE_VERIFY
                showMessage("Host बनने से पहले Face Verification ज़रूरी है (1 Face = 1 ID)")
            }
        } else if (existingRoom != null && !isSuperAdmin) {
            showMessage("Entering your room: ${existingRoom.title}")
            activeRoomId = existingRoom.id
        } else if (isSuperAdmin) {
            // Super Admin can create multiple rooms freely
            if (useSheet) {
                showCreateRoomSheet = true
            } else {
                activeProfileSubScreen = ProfileSubScreen.CREATE_ROOM
            }
        } else {
            // One-time room creation: reactivate any existing ENDED room instead of creating duplicates
            mainViewModel.findAndReactivateMyRoom { existingId ->
                if (!existingId.isNullOrBlank()) {
                    showMessage("Opening your room!")
                    activeRoomId = existingId
                } else if (useSheet) {
                    showCreateRoomSheet = true
                } else {
                    activeProfileSubScreen = ProfileSubScreen.CREATE_ROOM
                }
            }
        }
    }

    val currentRoomId = activeRoomId
    val currentSubScreen = activeProfileSubScreen
    if (currentRoomId != null) {
        val roomId = currentRoomId
        key(roomId) {
            val roomViewModel: RoomDetailViewModel = viewModel(
                key = "${currentUserId}_room_$roomId",
                factory = viewModelFactory {
                    initializer {
                        RoomDetailViewModel(
                            repository = StarFireRepository(firestoreDb),
                            roomId = roomId,
                            currentUserId = currentUserId,
                            voiceEngine = com.example.audio.AgoraVoiceEngine(context.applicationContext),
                        )
                    }
                }
            )
            Scaffold(
                containerColor = StageBgDeep,
                snackbarHost = {
                    StarFireSnackbarHost(snackbarHostState)
                }
            ) { _ ->
                val sharedMusicTracks by adminMgmtViewModel.sharedMusicTracks.collectAsStateWithLifecycle()
                val currentRoomRank = remember(liveRoomsState, roomId) {
                    val ranked = (liveRoomsState as? UiState.Success)?.data.orEmpty()
                        .sortedByDescending { it.totalGiftValue * 10L + it.activeCount }
                    val idx = ranked.indexOfFirst { it.id == roomId }
                    if (idx in 0..2) idx + 1 else 0
                }
                VoiceRoomScreen(
                    viewModel = roomViewModel,
                    userProfile = profile,
                    roomSystemViewModel = roomSystemViewModel,
                    followedIds = remember(following) { following.map { it.targetHostId }.toSet() },
                    sharedMusicTracks = sharedMusicTracks,
                    roomRank = currentRoomRank,
                    roomRankFrames = roomRankFrames,
                    onOpenMusicLibrary = {
                        activeRoomId = null
                        activeProfileSubScreen = ProfileSubScreen.MUSIC_LIBRARY
                    },
                    onToggleFollow = socialViewModel::toggleFollow,
                    onOpenRecharge = {
                        activeRoomId = null
                        activeProfileSubScreen = ProfileSubScreen.WALLET
                    },
                    onBack = { activeRoomId = null },
                    onShowMessage = showMessage
                )
            }
        }
    } else if (currentSubScreen != null) {
        val subScreen = currentSubScreen
        Scaffold(
            containerColor = StarFireBg,
            snackbarHost = {
                StarFireSnackbarHost(snackbarHostState)
            }
        ) { _ ->
            when (subScreen) {
                ProfileSubScreen.STORE -> {
                    val pubAssets by profileViewModel.publicAssets.collectAsStateWithLifecycle()
                    val invItems by profileViewModel.inventory.collectAsStateWithLifecycle()
                    StoreScreen(
                        profile = profile,
                        isBusy = isBusy || modBusy,
                        adminPublishedAssets = pubAssets,
                        inventory = invItems,
                        onSelectFrame = mainViewModel::selectFrame,
                        onSelectTag = mainViewModel::selectTag,
                        onSelectBadge = mainViewModel::selectBadge,
                        onSelectTheme = mainViewModel::selectThemeItem,
                        onSelectSpecialId = mainViewModel::selectSpecialId,
                        onPurchaseAsset = { asset -> profileViewModel.purchaseExtendedAsset(profile, asset) },
                        onToggleEquipInventory = { entry, eq -> profileViewModel.toggleEquipInventory(profile, entry, eq) },
                        onOpenInventory = { activeProfileSubScreen = ProfileSubScreen.INVENTORY },
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.VIP -> VipScreen(
                    profile = profile,
                    isBusy = isBusy || modBusy,
                    profileSyncing = profileSyncing,
                    onRetryProfile = mainViewModel::retryProfileInit,
                    onOpenWallet = { activeProfileSubScreen = ProfileSubScreen.WALLET },
                    onActivateTier = { tier, cb -> profileViewModel.activateMembership(profile, tier, cb) },
                    onBack = { activeProfileSubScreen = null }
                )
                ProfileSubScreen.WALLET -> {
                    val giftHistoryState by mainViewModel.giftHistoryState.collectAsStateWithLifecycle()
                    val withdrawalsState by mainViewModel.withdrawalsState.collectAsStateWithLifecycle()
                    val topUpsState by mainViewModel.topUpsState.collectAsStateWithLifecycle()
                    val verifiedResellersState by mainViewModel.verifiedResellersState.collectAsStateWithLifecycle()
                    val paymentMethods by profileViewModel.paymentMethods.collectAsStateWithLifecycle()
                    val safeProfile = profile ?: com.example.data.UserProfile()
                    WalletScreen(
                        profile = safeProfile,
                        giftHistoryState = giftHistoryState,
                        withdrawalsState = withdrawalsState,
                        topUpsState = topUpsState,
                        isBusy = isBusy || modBusy,
                        unreadMessagesCount = unreadMessagesCount,
                        paymentMethods = paymentMethods,
                        verifiedResellersState = verifiedResellersState,
                        isAdmin = isSuperAdmin,
                        onAddPaymentMethod = { type, label, handle, cb ->
                            profileViewModel.addPaymentMethod(
                                method = com.example.data.WithdrawalMethod.safeValueOf(type),
                                label = label,
                                handle = handle,
                                onDone = cb
                            )
                        },
                        onDeletePaymentMethod = profileViewModel::deletePaymentMethod,
                        onClaimDailyBonus = { mainViewModel.claimDailyBonus() },
                        onSubmitTopUp = { pkg, method, note, dId, dName, cb ->
                            mainViewModel.submitTopUp(pkg, method, note, dId, dName, cb)
                        },
                        onOpenResellers = { activeProfileSubScreen = ProfileSubScreen.RESELLERS },
                        onExchange = { pkg, cb ->
                            mainViewModel.exchangeDiamonds(pkg)
                            cb()
                        },
                        onSubmitWithdrawal = { amount, method, handle, dId, dName, cb ->
                            mainViewModel.submitWithdrawal(amount, method, handle, dId, dName, cb)
                        },
                        onCancelWithdrawal = mainViewModel::cancelWithdrawal,
                        onObserveDealerChat = mainViewModel::observeDealerChat,
                        onSendDealerChat = { dId, text, msgType, cb ->
                            mainViewModel.sendDealerChatMessage(
                                dealerId = dId,
                                senderName = safeProfile.displayName,
                                text = text,
                                msgType = msgType,
                                onDone = cb
                            )
                        },
                        onShowMessage = showMessage,
                        onOpenAdminDealers = {
                            if (isSuperAdmin) activeProfileSubScreen = ProfileSubScreen.ADMIN_PANEL
                        },
                        onOpenCoinSellerWithdrawal = {
                            activeProfileSubScreen = ProfileSubScreen.COIN_SELLER_WITHDRAWAL
                        },
                        initialTab = walletInitialTab,
                        onSelectTab = { tab ->
                            activeProfileSubScreen = null
                            currentTab = tab
                        },
                        onBack = {
                            walletInitialTab = "COINS"
                            activeProfileSubScreen = null
                        }
                    )
                }
                ProfileSubScreen.RESELLERS -> {
                    val verifiedResellersState by mainViewModel.verifiedResellersState.collectAsStateWithLifecycle()
                    val myResellerAppsState by mainViewModel.myResellerAppsState.collectAsStateWithLifecycle()
                    val safeProfile = profile ?: com.example.data.UserProfile()
                    ResellersScreen(
                        verifiedState = verifiedResellersState,
                        myAppsState = myResellerAppsState,
                        isBusy = isBusy,
                        profile = safeProfile,
                        onSubmitApplication = mainViewModel::submitResellerApplication,
                        onDeleteApplication = mainViewModel::deleteResellerApplication,
                        onOpenTopUp = {
                            walletInitialTab = "COINS"
                            activeProfileSubScreen = ProfileSubScreen.WALLET
                        },
                        onOpenCashWithdraw = {
                            walletInitialTab = "CASH"
                            activeProfileSubScreen = ProfileSubScreen.WALLET
                        },
                        onObserveDealerChat = mainViewModel::observeDealerChat,
                        onSendDealerChat = { dId, text, msgType, cb ->
                            mainViewModel.sendDealerChatMessage(
                                dealerId = dId,
                                senderName = safeProfile.displayName,
                                text = text,
                                msgType = msgType,
                                onDone = cb
                            )
                        },
                        onSubmitTopUp = { pkg, method, note, dId, dName, cb ->
                            mainViewModel.submitTopUp(pkg, method, note, dId, dName, cb)
                        },
                        onSubmitWithdrawal = { amount, method, handle, dId, dName, cb ->
                            mainViewModel.submitWithdrawal(amount, method, handle, dId, dName, cb)
                        },
                        onShowMessage = showMessage,
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.COIN_TRADING -> {
                    val safeProfile = profile ?: com.example.data.UserProfile()
                    val verifiedResellersState by mainViewModel.verifiedResellersState.collectAsStateWithLifecycle()
                    val mySellerListing = (verifiedResellersState as? UiState.Success)?.data
                        ?.firstOrNull { it.ownerId == currentUserId }
                    val pickerUsers by coinTradingViewModel.pickerUsers.collectAsStateWithLifecycle()
                    val tradingLogs by coinTradingViewModel.tradingLogs.collectAsStateWithLifecycle()
                    val incomingWithdrawals by coinTradingViewModel.incomingWithdrawals.collectAsStateWithLifecycle()
                    val tradingBusy by coinTradingViewModel.isBusy.collectAsStateWithLifecycle()
                    CoinTradingScreen(
                        profile = safeProfile,
                        usersForPicker = pickerUsers,
                        tradingLogs = tradingLogs,
                        incomingWithdrawals = incomingWithdrawals,
                        sellerListingId = mySellerListing?.id.orEmpty(),
                        isBusy = tradingBusy || isBusy,
                        onTransferCoins = { recipient, amount, onDone ->
                            coinTradingViewModel.transferCoins(
                                senderProfile = safeProfile,
                                recipient = recipient,
                                amount = amount,
                                sellerListingId = mySellerListing?.id.orEmpty(),
                                onSuccess = onDone
                            )
                        },
                        onRespondWithdrawal = { request, accept ->
                            coinTradingViewModel.respondWithdrawalRequest(request, accept)
                        },
                        onShowMessage = showMessage,
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.COIN_SELLER_WITHDRAWAL -> {
                    val safeProfile = profile ?: com.example.data.UserProfile()
                    val verifiedResellersState by mainViewModel.verifiedResellersState.collectAsStateWithLifecycle()
                    val sellers = (verifiedResellersState as? UiState.Success)?.data.orEmpty()
                    val withdrawalsState by mainViewModel.withdrawalsState.collectAsStateWithLifecycle()
                    val history = (withdrawalsState as? UiState.Success)?.data.orEmpty()
                    val tradingBusy by coinTradingViewModel.isBusy.collectAsStateWithLifecycle()
                    CoinSellerWithdrawalScreen(
                        profile = safeProfile,
                        sellers = sellers,
                        withdrawalHistory = history,
                        isBusy = tradingBusy || isBusy,
                        onSubmit = { seller, diamondsAmount, method, paymentLabel, accountHandle, onDone ->
                            coinTradingViewModel.submitCoinSellerWithdrawal(
                                profile = safeProfile,
                                seller = seller,
                                diamondsAmount = diamondsAmount,
                                method = method,
                                paymentLabel = paymentLabel,
                                accountHandle = accountHandle,
                                onSuccess = onDone
                            )
                        },
                        onShowMessage = showMessage,
                        onBack = { activeProfileSubScreen = ProfileSubScreen.WALLET }
                    )
                }
                ProfileSubScreen.PRIVACY_CENTER -> {
                    val safeProfile = profile ?: com.example.data.UserProfile()
                    PrivacyCenterScreen(
                        profile = safeProfile,
                        userEmail = currentUserEmail,
                        consentState = dpdpConsent,
                        breachReports = breachReports,
                        isAdmin = isSuperAdmin,
                        isBusy = dpdpBusy || isBusy,
                        onUpdateConsent = { nextState ->
                            dpdpBusy = true
                            dpdpStore.save(nextState)
                            dpdpConsent = nextState
                            scope.launch {
                                val res = dpdpRepo.recordConsent(nextState)
                                dpdpBusy = false
                                res.onSuccess { showMessage("Privacy preferences saved (DPDP §6).") }
                                    .onFailure { showMessage(it.message ?: "Saved locally.") }
                            }
                        },
                        onEraseBiometrics = {
                            dpdpBusy = true
                            scope.launch {
                                val res = dpdpRepo.eraseBiometricData()
                                val updated = dpdpConsent.copy(biometricConsent = false, recordedAtMs = System.currentTimeMillis())
                                dpdpStore.save(updated)
                                dpdpConsent = updated
                                dpdpBusy = false
                                res.onSuccess { showMessage(it) }
                                    .onFailure { showMessage(it.message ?: "Erasure failed.") }
                            }
                        },
                        onSubmitBreachReport = { title, desc, sev, cats, count, rem, notifyNow, onDone ->
                            dpdpBusy = true
                            scope.launch {
                                val res = dpdpRepo.submitBreachReport(
                                    title = title,
                                    description = desc,
                                    severity = sev,
                                    affectedCategories = cats,
                                    affectedUserCount = count,
                                    remediationSteps = rem,
                                    isAdmin = isSuperAdmin,
                                    notifyUsersNow = notifyNow
                                )
                                dpdpBusy = false
                                res.onSuccess {
                                    showMessage(it)
                                    onDone()
                                }.onFailure { showMessage(it.message ?: "Could not submit incident report.") }
                            }
                        },
                        onUpdateBreachStatus = { id, status, dpbNotified, usersNotified ->
                            dpdpBusy = true
                            scope.launch {
                                val res = dpdpRepo.updateBreachStatus(id, status, dpbNotified, usersNotified)
                                dpdpBusy = false
                                res.onSuccess { showMessage(it) }
                                    .onFailure { showMessage(it.message ?: "Could not update status.") }
                            }
                        },
                        onShowMessage = showMessage,
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.EVENTS -> EventsScreen(
                    profile = profile,
                    onBack = { activeProfileSubScreen = null }
                )
                ProfileSubScreen.RANKINGS -> {
                    val leaderboardState by mainViewModel.leaderboardState.collectAsStateWithLifecycle()
                    RankingsScreen(
                        leaderboardState = leaderboardState,
                        currentUserId = currentUserId,
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.MOMENTS -> {
                    val momentsState by mainViewModel.momentsState.collectAsStateWithLifecycle()
                    BackHandler { activeProfileSubScreen = null }
                    MomentsScreen(
                        momentsState = momentsState,
                        currentUserId = currentUserId,
                        isBusy = isBusy,
                        onCreateMoment = mainViewModel::createMoment,
                        onToggleLike = mainViewModel::toggleLikeMoment,
                        onDeleteMoment = mainViewModel::deleteMoment
                    )
                }
                ProfileSubScreen.CP_HUB -> {
                    val leaderboardState by mainViewModel.leaderboardState.collectAsStateWithLifecycle()
                    val cpRequests by profileViewModel.cpRequests.collectAsStateWithLifecycle()
                    val cpRels by profileViewModel.cpRelationships.collectAsStateWithLifecycle()
                    CpRelationshipScreen(
                        profile = profile,
                        leaderboardState = leaderboardState,
                        cpRequests = cpRequests,
                        cpRelationships = cpRels,
                        isBusy = modBusy,
                        onSendCpRequest = { target, msg, done -> profileViewModel.sendCpRequest(profile, target, msg, done) },
                        onRespondRequest = { req, accept -> profileViewModel.respondCpRequest(profile, req, accept) },
                        onUnbindCp = { rel -> profileViewModel.unbindCp(profile, rel) },
                        onSendCpGift = { rel, cost -> profileViewModel.sendCpGift(profile, rel, cost) },
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.FAMILY_HUB -> {
                    val families by profileViewModel.families.collectAsStateWithLifecycle()
                    val members by profileViewModel.familyMembers.collectAsStateWithLifecycle()
                    val messages by profileViewModel.familyMessages.collectAsStateWithLifecycle()
                    FamilyModuleScreen(
                        profile = profile,
                        families = families,
                        members = members,
                        messages = messages,
                        isBusy = modBusy,
                        onCreateFamily = { name, notice, emoji, done -> profileViewModel.createFamily(profile, name, notice, emoji, done) },
                        onJoinFamily = { fam -> profileViewModel.joinFamily(profile, fam) },
                        onLeaveFamily = { profileViewModel.leaveFamily(profile) },
                        onUpdateNotice = profileViewModel::updateFamilyNotice,
                        onPromoteMember = profileViewModel::promoteFamilyMember,
                        onSendChat = profileViewModel::sendFamilyMessage,
                        onContribute = { fam, coins -> profileViewModel.contributeToFamily(profile, fam, coins) },
                        onClaimTask = { fam, task -> profileViewModel.claimFamilyTask(profile, fam, task) },
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.ADMIN_PANEL -> {
                    if (!isSuperAdmin) {
                        LaunchedEffect(Unit) {
                            activeProfileSubScreen = null
                            snackbarHostState.showSnackbar("Admin Panel is restricted to the owner account.")
                        }
                    } else {
                        val leaderboardState by mainViewModel.leaderboardState.collectAsStateWithLifecycle()
                        val momentsState by mainViewModel.momentsState.collectAsStateWithLifecycle()
                        val verifiedResellersState by mainViewModel.verifiedResellersState.collectAsStateWithLifecycle()
                        val myResellerAppsState by mainViewModel.myResellerAppsState.collectAsStateWithLifecycle()
                        val giftHistoryState by mainViewModel.giftHistoryState.collectAsStateWithLifecycle()
                        val withdrawalsState by mainViewModel.withdrawalsState.collectAsStateWithLifecycle()
                        val topUpsState by mainViewModel.topUpsState.collectAsStateWithLifecycle()
                        val allManagerMembers by adminMgmtViewModel.allManagerMembers.collectAsStateWithLifecycle()
                        val allResellers by adminMgmtViewModel.allResellers.collectAsStateWithLifecycle()
                        val allWithdrawals by adminMgmtViewModel.allWithdrawals.collectAsStateWithLifecycle()
                        val allTopUps by adminMgmtViewModel.allTopUps.collectAsStateWithLifecycle()
                        val reports by socialViewModel.reports.collectAsStateWithLifecycle()
                        val mgmtPolicy by managementViewModel.policy.collectAsStateWithLifecycle()
                        val mgmtWithdrawals by managementViewModel.managementWithdrawals.collectAsStateWithLifecycle()
                        AdminPanelScreen(
                            currentProfile = profile,
                            leaderboardState = leaderboardState,
                            roomsState = liveRoomsState,
                            momentsState = momentsState,
                            verifiedResellersState = if (allResellers.isNotEmpty()) UiState.Success(allResellers) else verifiedResellersState,
                            myResellerAppsState = myResellerAppsState,
                            giftHistoryState = giftHistoryState,
                            withdrawalsState = if (allWithdrawals.isNotEmpty()) UiState.Success(allWithdrawals) else withdrawalsState,
                            topUpsState = if (allTopUps.isNotEmpty()) UiState.Success(allTopUps) else topUpsState,
                            reports = reports,
                            allManagerMembersCount = allManagerMembers.size,
                            onOpenEvents = { activeProfileSubScreen = ProfileSubScreen.EVENTS },
                            onOpenStore = { activeProfileSubScreen = ProfileSubScreen.STORE },
                            onOpenVip = { activeProfileSubScreen = ProfileSubScreen.VIP },
                            onOpenWallet = { activeProfileSubScreen = ProfileSubScreen.WALLET },
                            onOpenResellers = { activeProfileSubScreen = ProfileSubScreen.RESELLERS },
                            onOpenContentStudio = { activeProfileSubScreen = ProfileSubScreen.ADMIN_CONTENT },
                            onOpenManagerPanel = { activeProfileSubScreen = ProfileSubScreen.MANAGER_PANEL },
                            onOpenMusicLibrary = { activeProfileSubScreen = ProfileSubScreen.MUSIC_LIBRARY },
                            onOpenAssetStudio = { activeProfileSubScreen = ProfileSubScreen.ADMIN_ASSETS },
                            onSendOfficialBroadcast = { title, body, category, onDone ->
                                socialViewModel.sendOfficialNotice(title, body, category, onDone)
                            },
                            onSendManagerNotice = { title, body, country, onDone ->
                                socialViewModel.sendManagerNotice(title, body, country, onDone)
                            },
                            roomRankFrames = roomRankFrames,
                            onSaveRankFrames = { top1, top2, top3, onDone ->
                                mainViewModel.saveRoomRankFrames(top1, top2, top3, onDone)
                            },
                            onUpdateUser = adminMgmtViewModel::updateUserByAdmin,
                            onPromoteUser = adminMgmtViewModel::promoteUserToManager,
                            onEnterRoom = { roomId ->
                                activeProfileSubScreen = null
                                activeRoomId = roomId
                            },
                            onCloseRoom = adminMgmtViewModel::closeRoom,
                            onApproveTopUp = adminMgmtViewModel::approveTopUp,
                            onRejectTopUp = adminMgmtViewModel::rejectTopUp,
                            onApproveWithdrawal = adminMgmtViewModel::approveWithdrawal,
                            onRejectWithdrawal = adminMgmtViewModel::rejectWithdrawal,
                            onUpdateResellerStatus = adminMgmtViewModel::updateResellerStatus,
                            onDeleteReseller = adminMgmtViewModel::deleteReseller,
                            onSaveCoinDealer = adminMgmtViewModel::saveCoinDealer,
                            onResolveReport = socialViewModel::resolveReport,
                            onDeleteMoment = adminMgmtViewModel::deleteMoment,
                            managerMembers = allManagerMembers,
                            managementPolicy = mgmtPolicy,
                            managementWithdrawals = mgmtWithdrawals,
                            onSaveManagementPolicy = managementViewModel::savePolicy,
                            onUpdateMemberPermissions = managementViewModel::updateMemberPermissions,
                            onReplaceMemberIdentity = managementViewModel::replaceMemberIdentity,
                            onDeleteManagerMember = mainViewModel::deleteManagerMember,
                            onResolveMgmtWithdrawal = managementViewModel::resolveWithdrawal,
                            onRemoveMemberAndTransfer = managementViewModel::removeMemberAndTransferTeam,
                            onAssignRoleToIdentity = managementViewModel::assignRoleToIdentity,
                            onShowMessage = showMessage,
                            onBack = { activeProfileSubScreen = null }
                        )
                    }
                }
                ProfileSubScreen.MANAGER_PANEL -> {
                    val leaderboardState by mainViewModel.leaderboardState.collectAsStateWithLifecycle()
                    val managerMembersState by mainViewModel.managerMembersState.collectAsStateWithLifecycle()
                    val allManagerMembers by adminMgmtViewModel.allManagerMembers.collectAsStateWithLifecycle()
                    val adminBusy by adminMgmtViewModel.isBusy.collectAsStateWithLifecycle()
                    val mgmtPolicy by managementViewModel.policy.collectAsStateWithLifecycle()
                    val mgmtWithdrawals by managementViewModel.managementWithdrawals.collectAsStateWithLifecycle()
                    val mgmtBusy by managementViewModel.isBusy.collectAsStateWithLifecycle()
                    val effectiveMembersState = if (isSuperAdmin) UiState.Success(allManagerMembers) else managerMembersState
                    ManagerPanelScreen(
                        currentProfile = profile,
                        leaderboardState = leaderboardState,
                        roomsState = liveRoomsState,
                        membersState = effectiveMembersState,
                        isBusy = isBusy || adminBusy || mgmtBusy,
                        isOwnerAdmin = isSuperAdmin,
                        policy = mgmtPolicy,
                        managementWithdrawals = mgmtWithdrawals,
                        onCreateMember = { name, role, region, targetCoins, onDone ->
                            mainViewModel.createManagerMember(name, role, region, targetCoins, onDone = onDone)
                        },
                        onCreateHierarchyMember = managementViewModel::createHierarchyMember,
                        onGiftHostCoins = managementViewModel::recordHostGiftCoins,
                        onRequestWithdrawal = managementViewModel::requestWithdrawal,
                        onSettle10Days = managementViewModel::settleCycle10Days,
                        onResetMonthlyCoins = managementViewModel::resetMonthlyCoins,
                        onRemoveMemberAndTransfer = managementViewModel::removeMemberAndTransferTeam,
                        onAssignRoleToIdentity = managementViewModel::assignRoleToIdentity,
                        onToggleActive = mainViewModel::toggleManagerMemberActive,
                        onDeleteMember = mainViewModel::deleteManagerMember,
                        onPromoteUser = adminMgmtViewModel::promoteUserToManager,
                        onSendManagerNotice = { title, body, country, onDone ->
                            socialViewModel.sendManagerNotice(title, body, country, onDone)
                        },
                        onShowMessage = showMessage,
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.EDIT_PROFILE -> EditProfileScreen(
                    profile = profile,
                    isBusy = modBusy,
                    onSave = profileViewModel::updateFullProfile,
                    onBack = { activeProfileSubScreen = null }
                )
                ProfileSubScreen.INVENTORY -> {
                    val invItems by profileViewModel.inventory.collectAsStateWithLifecycle()
                    InventoryScreen(
                        profile = profile,
                        inventory = invItems,
                        isBusy = modBusy,
                        onToggleEquip = { entry, eq -> profileViewModel.toggleEquipInventory(profile, entry, eq) },
                        onOpenStore = { activeProfileSubScreen = ProfileSubScreen.STORE },
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.ADMIN_ASSETS -> {
                    if (!isSuperAdmin) {
                        LaunchedEffect(Unit) {
                            activeProfileSubScreen = null
                            snackbarHostState.showSnackbar("Admin Asset Studio is restricted to the owner account.")
                        }
                    } else {
                        val allAssets by profileViewModel.adminAllAssets.collectAsStateWithLifecycle()
                        val auditLogs by profileViewModel.auditLogs.collectAsStateWithLifecycle()
                        AdminAssetManagementScreen(
                            assets = allAssets,
                            auditLogs = auditLogs,
                            isBusy = modBusy,
                            onPublishAsset = profileViewModel::publishAsset,
                            onToggleActive = profileViewModel::toggleAssetActive,
                            onDeleteAsset = profileViewModel::deleteAsset,
                            onBack = { activeProfileSubScreen = null }
                        )
                    }
                }
                ProfileSubScreen.CREATE_ROOM -> {
                    val roomSettings by roomSystemViewModel.settings.collectAsStateWithLifecycle()
                    val roomSysBusy by roomSystemViewModel.isBusy.collectAsStateWithLifecycle()
                    CreateRoomScreen(
                        profile = profile,
                        approvedSeatLayouts = roomSettings.approvedSeatLayouts.map { it.toInt() },
                        allowInviteOnlyRooms = roomSettings.allowInviteOnlyRooms,
                        isBusy = roomSysBusy,
                        onCreate = { req ->
                            roomSystemViewModel.createFullRoom(req, profile) { roomId ->
                                activeProfileSubScreen = null
                                activeRoomId = roomId
                            }
                        },
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.GAMES_HUB -> {
                    BackHandler { activeProfileSubScreen = null }
                    GamesHubScreen(
                        profile = profile,
                        onRecordRound = mainViewModel::recordGameRound
                    )
                }
                ProfileSubScreen.ADMIN_CONTENT -> {
                    if (!isSuperAdmin) {
                        LaunchedEffect(Unit) {
                            activeProfileSubScreen = null
                            snackbarHostState.showSnackbar("Admin Content Studio is restricted to the owner account.")
                        }
                    } else {
                        val dynamicEvents by socialViewModel.events.collectAsStateWithLifecycle()
                        val reports by socialViewModel.reports.collectAsStateWithLifecycle()
                        val roomSettings by roomSystemViewModel.settings.collectAsStateWithLifecycle()
                        val roomSysBusy by roomSystemViewModel.isBusy.collectAsStateWithLifecycle()
                        AdminContentStudioScreen(
                            banners = banners,
                            events = dynamicEvents,
                            reports = reports,
                            isBusy = socialBusy || roomSysBusy,
                            onSaveBanner = socialViewModel::saveBanner,
                            onDeleteBanner = socialViewModel::deleteBanner,
                            onCreateEvent = socialViewModel::createEvent,
                            onSendOfficialNotice = { title, body, onDone ->
                                socialViewModel.sendOfficialNotice(title, body, "ALL", onDone)
                            },
                            onResolveReport = socialViewModel::resolveReport,
                            roomSettings = roomSettings,
                            onSaveRoomSettings = roomSystemViewModel::saveSettings,
                            onBack = { activeProfileSubScreen = null }
                        )
                    }
                }
                ProfileSubScreen.MUSIC_LIBRARY -> {
                    val sharedMusicTracks by adminMgmtViewModel.sharedMusicTracks.collectAsStateWithLifecycle()
                    val adminBusy by adminMgmtViewModel.isBusy.collectAsStateWithLifecycle()
                    MusicLibraryScreen(
                        sharedTracks = sharedMusicTracks,
                        currentUserName = profile?.displayName ?: initialDisplayName,
                        isAdmin = isSuperAdmin,
                        isBusy = adminBusy,
                        onAddSharedTrack = { title, artist, url, category, onDone ->
                            adminMgmtViewModel.addSharedMusicTrack(
                                title = title,
                                artist = artist,
                                url = url,
                                category = category,
                                addedByName = profile?.displayName ?: initialDisplayName,
                                onDone = onDone
                            )
                        },
                        onDeleteSharedTrack = adminMgmtViewModel::deleteSharedMusicTrack,
                        onShowMessage = showMessage,
                        onBack = { activeProfileSubScreen = null }
                    )
                }
                ProfileSubScreen.FACE_VERIFY -> FaceVerificationScreen(
                    profile = profile,
                    repository = faceVerifyRepo,
                    requireForHostingHint = pendingCreateAfterFaceVerify != null,
                    onVerifiedSuccess = { outcome ->
                        showMessage(outcome.message)
                        val pendingUseSheet = pendingCreateAfterFaceVerify
                        pendingCreateAfterFaceVerify = null
                        if (pendingUseSheet != null) {
                            val existingRoom = (liveRoomsState as? UiState.Success)?.data
                                ?.firstOrNull { it.hostId == currentUserId && it.status == "LIVE" }
                            if (existingRoom != null) {
                                activeProfileSubScreen = null
                                activeRoomId = existingRoom.id
                            } else if (pendingUseSheet) {
                                activeProfileSubScreen = null
                                showCreateRoomSheet = true
                            } else {
                                activeProfileSubScreen = ProfileSubScreen.CREATE_ROOM
                            }
                        } else {
                            activeProfileSubScreen = null
                        }
                    },
                    onBack = {
                        pendingCreateAfterFaceVerify = null
                        activeProfileSubScreen = null
                    }
                )
            }
        }
    } else {
        BackHandler(enabled = currentTab != MainTab.HOME) {
            currentTab = MainTab.HOME
        }
        Scaffold(
            containerColor = StarFireBg,
            snackbarHost = {
                StarFireSnackbarHost(snackbarHostState)
            },
            bottomBar = {
                RivaGoldBottomBar(
                    currentTab = currentTab,
                    labels = labels,
                    unreadInboxCount = unreadMessagesCount,
                    onSelectTab = { currentTab = it },
                    onCreateClick = { openOrCreateMyRoom(false) }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StarFireBg)
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tab_content"
                ) { tab ->
                    when (tab) {
                        MainTab.HOME -> {
                            val leaderboardState by mainViewModel.leaderboardState.collectAsStateWithLifecycle()
                            RivaHomeScreen(
                                profile = profile,
                                labels = labels,
                                language = appLanguage,
                                onToggleLanguage = socialViewModel::toggleLanguage,
                                roomsState = liveRoomsState,
                                leaderboardState = leaderboardState,
                                banners = banners,
                                following = following,
                                unreadInboxCount = unreadMessagesCount,
                                onOpenRoom = { activeRoomId = it },
                                onOpenEvents = { activeProfileSubScreen = ProfileSubScreen.EVENTS },
                                onOpenRankings = { activeProfileSubScreen = ProfileSubScreen.RANKINGS },
                                onOpenCpHub = { activeProfileSubScreen = ProfileSubScreen.CP_HUB },
                                onOpenInbox = { currentTab = MainTab.MESSAGES },
                                onOpenGames = { activeProfileSubScreen = ProfileSubScreen.GAMES_HUB },
                                onOpenCreateRoom = { openOrCreateMyRoom(false) },
                                onRefresh = mainViewModel::retryProfileInit,
                                isAdmin = isSuperAdmin,
                                onOpenAdminPanel = { if (isSuperAdmin) activeProfileSubScreen = ProfileSubScreen.ADMIN_PANEL },
                                onOpenMusicLibrary = { activeProfileSubScreen = ProfileSubScreen.MUSIC_LIBRARY },
                                verifyRoomPassword = roomSystemViewModel::verifyPassword,
                                roomRankFrames = roomRankFrames
                            )
                        }
                        MainTab.MOMENTS -> {
                            val momentsState by mainViewModel.momentsState.collectAsStateWithLifecycle()
                            val activeMomentComments by socialViewModel.activeMomentComments.collectAsStateWithLifecycle()
                            RivaMomentsScreen(
                                profile = profile,
                                momentsState = momentsState,
                                following = following,
                                activeComments = activeMomentComments,
                                isBusy = isBusy || socialBusy,
                                onCreateMoment = mainViewModel::createMoment,
                                onToggleLike = mainViewModel::toggleLikeMoment,
                                onDeleteMoment = mainViewModel::deleteMoment,
                                onToggleFollow = socialViewModel::toggleFollow,
                                onBindComments = socialViewModel::bindCommentMoment,
                                onAddComment = socialViewModel::addComment,
                                onReportPost = { targetId, reason -> socialViewModel.report("MOMENT", targetId, reason) },
                                onShowMessage = showMessage
                            )
                        }
                        MainTab.AUDIO -> AudioRoomListScreen(
                            roomsState = liveRoomsState,
                            onOpenRoom = { activeRoomId = it },
                            onHostRoom = { openOrCreateMyRoom(false) },
                            onBackToHome = { currentTab = MainTab.HOME }
                        )
                        MainTab.GAME -> GamesHubScreen(
                            profile = profile,
                            onRecordRound = mainViewModel::recordGameRound
                        )
                        MainTab.MESSAGES -> {
                            val leaderboardState by mainViewModel.leaderboardState.collectAsStateWithLifecycle()
                            val giftHistoryState by mainViewModel.giftHistoryState.collectAsStateWithLifecycle()
                            val directMessages by socialViewModel.directMessages.collectAsStateWithLifecycle()
                            RivaInboxScreen(
                                profile = profile,
                                leaderboardState = leaderboardState,
                                giftHistoryState = giftHistoryState,
                                directMessages = directMessages,
                                friendRequests = friendRequests,
                                notifications = notifications,
                                onSendFriendRequest = { target -> socialViewModel.sendFriendRequest(profile, target) },
                                onRespondFriendRequest = socialViewModel::respondFriendRequest,
                                onSendMessage = socialViewModel::sendDirectMessage,
                                onReactMessage = socialViewModel::reactDirectMessage,
                                onDeleteMessage = socialViewModel::deleteDirectMessage,
                                onReportMessage = { msgId, reason -> socialViewModel.report("DIRECT_MESSAGE", msgId, reason) },
                                isAdmin = isSuperAdmin
                            )
                        }
                        MainTab.PROFILE -> {
                            val giftHistoryState by mainViewModel.giftHistoryState.collectAsStateWithLifecycle()
                            val verifiedResellersState by mainViewModel.verifiedResellersState.collectAsStateWithLifecycle()
                            val isCoinSeller = (verifiedResellersState as? UiState.Success)?.data
                                ?.any { it.ownerId == currentUserId } == true
                            ProfileScreen(
                                profile = profile,
                                giftHistoryState = giftHistoryState,
                                isBusy = isBusy,
                                profileSyncing = profileSyncing,
                                friendsCount = friendRequests.count { it.status == "ACCEPTED" },
                                followingCount = following.size,
                                onRetryProfile = mainViewModel::retryProfileInit,
                                onClaimDailyBonus = mainViewModel::claimDailyBonus,
                                onUpdateProfile = mainViewModel::updateProfile,
                                onSelectFrame = mainViewModel::selectFrame,
                                onOpenStore = { activeProfileSubScreen = ProfileSubScreen.STORE },
                                onOpenVip = { activeProfileSubScreen = ProfileSubScreen.VIP },
                                onOpenWallet = { activeProfileSubScreen = ProfileSubScreen.WALLET },
                                onOpenResellers = { activeProfileSubScreen = ProfileSubScreen.RESELLERS },
                                onOpenEvents = { activeProfileSubScreen = ProfileSubScreen.EVENTS },
                                onOpenRanks = { activeProfileSubScreen = ProfileSubScreen.RANKINGS },
                                onOpenMoments = { activeProfileSubScreen = ProfileSubScreen.MOMENTS },
                                onOpenCp = { activeProfileSubScreen = ProfileSubScreen.CP_HUB },
                                onOpenFamily = { activeProfileSubScreen = ProfileSubScreen.FAMILY_HUB },
                                onOpenAdminPanel = { if (isSuperAdmin) activeProfileSubScreen = ProfileSubScreen.ADMIN_PANEL },
                                onOpenManagerPanel = { activeProfileSubScreen = ProfileSubScreen.MANAGER_PANEL },
                                onOpenEditProfile = { activeProfileSubScreen = ProfileSubScreen.EDIT_PROFILE },
                                onOpenInventory = { activeProfileSubScreen = ProfileSubScreen.INVENTORY },
                                onOpenAdminAssets = { if (isSuperAdmin) activeProfileSubScreen = ProfileSubScreen.ADMIN_ASSETS },
                                onOpenHostRoom = { openOrCreateMyRoom(true) },
                                onOpenFaceVerify = {
                                    if (!dpdpConsent.isBiometricAllowed) {
                                        activeProfileSubScreen = ProfileSubScreen.PRIVACY_CENTER
                                        showMessage("Biometric consent required before Face KYC (DPDP §6).")
                                    } else {
                                        pendingCreateAfterFaceVerify = null
                                        activeProfileSubScreen = ProfileSubScreen.FACE_VERIFY
                                    }
                                },
                                onOpenCoinTrading = { activeProfileSubScreen = ProfileSubScreen.COIN_TRADING },
                                isCoinSeller = isCoinSeller,
                                onOpenPrivacyCenter = { activeProfileSubScreen = ProfileSubScreen.PRIVACY_CENTER },
                                onBackToHome = { currentTab = MainTab.HOME },
                                isAdmin = isSuperAdmin,
                                onShowMessage = showMessage,
                                onSignOut = {
                                    signOutFromStarFire(
                                        credentialManager = CredentialManager.create(context),
                                        scope = scope
                                    )
                                }
                            )
                        }
                    }
                }
                val activeAdvisory = remember(breachReports) {
                    breachReports.firstOrNull {
                        it.usersNotified && it.status != BreachStatus.RESOLVED.name
                    }
                }
                if (activeAdvisory != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF7F1D1D),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = if (profileErrorMsg != null) 64.dp else 6.dp)
                            .fillMaxWidth()
                            .clickable { activeProfileSubScreen = ProfileSubScreen.PRIVACY_CENTER }
                            .testTag("dpdp_breach_advisory_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Security Advisory: ${activeAdvisory.title} — Tap for details",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "VIEW",
                                color = Color(0xFFFDE68A),
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
                if (profileErrorMsg != null) {
                    ProfileSyncBanner(
                        message = profileErrorMsg,
                        isRetrying = profileSyncing,
                        onRetry = mainViewModel::retryProfileInit,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Allow launching Create Room sheet directly from Audio tab too
        if (showCreateRoomSheet && currentTab != MainTab.HOME) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showCreateRoomSheet = false },
                sheetState = sheetState,
                containerColor = com.example.ui.theme.StarFireSurface,
                contentColor = StarFireTextPrimary
            ) {
                CreateRoomSheetContent(
                    isBusy = isBusy,
                    onSubmit = { title, category, themeKey, announcement ->
                        mainViewModel.createRoom(title, category, themeKey, announcement, isAdmin = isSuperAdmin) { newRoomId ->
                            showCreateRoomSheet = false
                            activeRoomId = newRoomId
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun StarFireSnackbarHost(hostState: SnackbarHostState) {
    SnackbarHost(hostState) { data ->
        Snackbar(
            snackbarData = data,
            containerColor = com.example.ui.theme.StarFireSurfaceVariant,
            contentColor = Color.White,
            actionColor = StarFireGold,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun ProfileSyncBanner(
    message: String,
    isRetrying: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF3E1028),
        border = BorderStroke(1.dp, StarFireCoral),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = message,
                color = Color.White,
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                maxLines = 2,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(onClick = onRetry, enabled = !isRetrying) {
                if (isRetrying) {
                    CircularProgressIndicator(
                        color = StarFireGold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text("Retry", color = StarFireGold, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}


