package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ContentReport
import com.example.data.GiftTransaction
import com.example.data.ManagementPolicyConfig
import com.example.data.ManagementWithdrawalRequest
import com.example.data.ManagerMember
import com.example.data.ManagerRole
import com.example.data.MomentPost
import com.example.data.PartyRoom
import com.example.data.ResellerListing
import com.example.data.RoomCategory
import com.example.data.TopUpRequest
import com.example.data.UserProfile
import com.example.data.WithdrawalRequest
import com.example.ui.components.GoldenCrownGraphic
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.RoyalCastleBackdrop
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatCompactNumber
import com.example.ui.state.UiState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class AdminSection(val title: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Rounded.Dashboard),
    USERS("User Management", Icons.Rounded.People),
    AUDIO("Audio Management", Icons.Rounded.GraphicEq),
    RANKING("Ranking Management", Icons.Rounded.EmojiEvents),
    GAMES("Game Management", Icons.Rounded.Casino),
    GIFTS("Gift Management", Icons.Rounded.CardGiftcard),
    STORE("Store Management", Icons.Rounded.Storefront),
    WALLET("Wallet Management", Icons.Rounded.AccountBalanceWallet),
    WITHDRAWAL("Withdrawal Management", Icons.Rounded.AccountBalance),
    RESELLER("Reseller Management", Icons.Rounded.SupportAgent),
    HOST("Host Management", Icons.Rounded.Mic),
    AGENCY("Agency Management", Icons.Rounded.AdminPanelSettings),
    FAMILY("Family Management", Icons.Rounded.Groups),
    CP("CP Management", Icons.Rounded.Favorite),
    EVENTS("Event Management", Icons.Rounded.Redeem),
    NOTIFICATIONS("Notification Management", Icons.Rounded.NotificationsActive),
    CONTENT("Content Management", Icons.Rounded.Campaign),
    REPORTS("Reports & Complaints", Icons.Rounded.ReportProblem),
    SECURITY("Security", Icons.Rounded.Security),
    PERMISSIONS("ID Permissions", Icons.Rounded.ManageAccounts),
    TARGETS("Target & Policy", Icons.Rounded.MonetizationOn),
    SETTINGS("System Settings", Icons.Rounded.Settings),
}

private data class AdminNotice(
    val badge: String,
    val badgeColor: Color,
    val title: String,
    val body: String,
    val time: String,
)

@Composable
fun AdminPanelScreen(
    currentProfile: UserProfile?,
    leaderboardState: UiState<List<UserProfile>>,
    roomsState: UiState<List<PartyRoom>>,
    momentsState: UiState<List<MomentPost>>,
    verifiedResellersState: UiState<List<ResellerListing>>,
    myResellerAppsState: UiState<List<ResellerListing>>,
    giftHistoryState: UiState<List<GiftTransaction>>,
    withdrawalsState: UiState<List<WithdrawalRequest>>,
    topUpsState: UiState<List<TopUpRequest>>,
    onOpenEvents: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenVip: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenResellers: () -> Unit,
    onOpenContentStudio: () -> Unit = {},
    reports: List<ContentReport> = emptyList(),
    allManagerMembersCount: Int = 0,
    onOpenManagerPanel: () -> Unit = {},
    onOpenMusicLibrary: () -> Unit = {},
    onOpenAssetStudio: () -> Unit = {},
    onSendOfficialBroadcast: (title: String, body: String, targetCategory: String, onDone: () -> Unit) -> Unit = { _, _, _, _ -> },
    onSendManagerNotice: (title: String, body: String, targetCountry: String, onDone: () -> Unit) -> Unit = { _, _, _, _ -> },
    roomRankFrames: com.example.data.RoomRankFramesConfig = com.example.data.RoomRankFramesConfig(),
    onSaveRankFrames: (top1Url: String, top2Url: String, top3Url: String, onDone: () -> Unit) -> Unit = { _, _, _, _ -> },
    onUpdateUser: (userId: String, name: String, bio: String, coins: Long, vip: Int, svip: Int, onDone: () -> Unit) -> Unit = { _, _, _, _, _, _, _ -> },
    onPromoteUser: (user: UserProfile, role: ManagerRole, region: String, targetCoins: Long, onDone: () -> Unit) -> Unit = { _, _, _, _, _ -> },
    onEnterRoom: (String) -> Unit = {},
    onCloseRoom: (String) -> Unit = {},
    onApproveTopUp: (TopUpRequest) -> Unit = {},
    onRejectTopUp: (TopUpRequest) -> Unit = {},
    onApproveWithdrawal: (WithdrawalRequest) -> Unit = {},
    onRejectWithdrawal: (WithdrawalRequest) -> Unit = {},
    onUpdateResellerStatus: (String, String) -> Unit = { _, _ -> },
    onDeleteReseller: (String) -> Unit = {},
    onSaveCoinDealer: (
        existingId: String,
        name: String,
        region: String,
        countryFlag: String,
        whatsappNumber: String,
        upiId: String,
        currencies: String,
        paymentMethods: List<String>,
        ordersLast3Days: Long,
        totalSoldLabel: String,
        welcomeMessage: String,
        rateNote: String,
        dealerCode: String,
        isOfficial: Boolean,
        onDone: () -> Unit,
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
    onResolveReport: (String) -> Unit = {},
    onDeleteMoment: (String) -> Unit = {},
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    managerMembers: List<ManagerMember> = emptyList(),
    managementPolicy: ManagementPolicyConfig = ManagementPolicyConfig(),
    managementWithdrawals: List<ManagementWithdrawalRequest> = emptyList(),
    onSaveManagementPolicy: (ManagementPolicyConfig, () -> Unit) -> Unit = { _, _ -> },
    onUpdateMemberPermissions: (
        memberId: String,
        banned: Boolean,
        canBanId: Boolean,
        canManageFrame: Boolean,
        canManageTag: Boolean,
        canManageBadge: Boolean,
        canManageSpecialId: Boolean,
        canManageVip: Boolean,
        canUploadBanner: Boolean,
        canCreateAdmin: Boolean,
        canCreateBd: Boolean,
        canCreateAgency: Boolean,
        onDone: () -> Unit,
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
    onReplaceMemberIdentity: (memberId: String, newCode: String, newName: String, onDone: () -> Unit) -> Unit = { _, _, _, _ -> },
    onDeleteManagerMember: (String) -> Unit = {},
    onResolveMgmtWithdrawal: (ManagementWithdrawalRequest, Boolean) -> Unit = { _, _ -> },
    onRemoveMemberAndTransfer: (memberId: String, memberName: String, onDone: () -> Unit) -> Unit = { id, _, done ->
        onDeleteManagerMember(id)
        done()
    },
    onAssignRoleToIdentity: (
        memberCode: String,
        name: String,
        linkedUserId: String,
        targetRole: ManagerRole,
        region: String,
        targetCoins: Long,
        parentId: String,
        onDone: () -> Unit,
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
) {
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var showAdminMenu by remember { mutableStateOf(true) }
    var selectedSection by remember { mutableStateOf(AdminSection.DASHBOARD) }
    var revenueRange by remember { mutableStateOf("Last 7 Days") }
    var selectedRankTab by remember { mutableStateOf("Wealth") }
    var showBroadcastDialog by remember { mutableStateOf(false) }
    var showRankFramesDialog by remember { mutableStateOf(false) }
    var selectedUserForEdit by remember { mutableStateOf<UserProfile?>(null) }
    var userSearchQuery by remember { mutableStateOf("") }
    var permSearchQuery by remember { mutableStateOf("") }
    var selectedPermMemberId by remember { mutableStateOf<String?>(null) }
    var showDealerEditor by remember { mutableStateOf(false) }
    var dealerBeingEdited by remember { mutableStateOf<ResellerListing?>(null) }

    val notifications = remember {
        mutableStateListOf(
            AdminNotice("HOT", Color(0xFFFF1744), "Grand Event is Live Now!", "New Year 2027 rewards open for hosts.", "2m ago"),
            AdminNotice("INFO", Color(0xFF2979FF), "New VIP Levels Released", "VIP 1–10 & SVIP privileges active.", "5m ago"),
            AdminNotice("SUCCESS", Color(0xFF00C853), "Reseller Desk Verified", "Official WhatsApp Coin Traders ready.", "8m ago"),
            AdminNotice("WARNING", Color(0xFFFF9100), "Single-Device Lock Active", "1-Year persistent sessions monitored.", "10m ago"),
            AdminNotice("INFO", Color(0xFF7C4DFF), "CP & Family Events Ready", "Demo leaderboard synced with live data.", "12m ago"),
        )
    }

    val users = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val rooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val moments = (momentsState as? UiState.Success)?.data.orEmpty()
    val resellers = (verifiedResellersState as? UiState.Success)?.data.orEmpty()
    val myResellerApps = (myResellerAppsState as? UiState.Success)?.data.orEmpty()
    val gifts = (giftHistoryState as? UiState.Success)?.data.orEmpty()
    val withdrawals = (withdrawalsState as? UiState.Success)?.data.orEmpty()
    val topUps = (topUpsState as? UiState.Success)?.data.orEmpty()

    BackHandler {
        if (showAdminMenu) {
            onBack()
        } else if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (selectedSection != AdminSection.DASHBOARD) {
            selectedSection = AdminSection.DASHBOARD
        } else {
            showAdminMenu = true
        }
    }

    if (showAdminMenu) {
        val pendingTopUps = topUps.count { it.status == "PENDING" }
        val pendingWithdraws = withdrawals.count { it.status == "PENDING" } + managementWithdrawals.count { it.status == "PENDING" }
        val pendingResellers = (resellers + myResellerApps).distinctBy { it.id.ifBlank { it.name } }.count { it.status == "PENDING" }
        val menuItems = listOf(
            Triple("Dashboard", Icons.Rounded.Dashboard, AdminSection.DASHBOARD),
            Triple("ID Permissions (${managerMembers.size})", Icons.Rounded.ManageAccounts, AdminSection.PERMISSIONS),
            Triple("Target & Policy Settings", Icons.Rounded.MonetizationOn, AdminSection.TARGETS),
            Triple("User Management (${users.size})", Icons.Rounded.People, AdminSection.USERS),
            Triple("Room Management (${rooms.size} LIVE)", Icons.Rounded.GraphicEq, AdminSection.AUDIO),
            Triple("Top-Ups & Withdrawals (${pendingTopUps + pendingWithdraws} pending)", Icons.Rounded.AccountBalance, AdminSection.WITHDRAWAL),
            Triple("Coin Seller & Reseller Desk ($pendingResellers pending)", Icons.Rounded.SupportAgent, AdminSection.RESELLER),
            Triple("Event Management", Icons.Rounded.Redeem, AdminSection.EVENTS),
            Triple("Report Center (${reports.size})", Icons.Rounded.ReportProblem, AdminSection.REPORTS),
            Triple("System Settings", Icons.Rounded.Settings, AdminSection.SETTINGS),
        )
        Box(modifier = modifier.fillMaxSize()) {
            RoyalCastleBackdrop()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_menu_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    GoldenCrownGraphic(modifier = Modifier.size(width = 30.dp, height = 20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Owner Panel · ID 100001",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, AdminPalette.Gold.copy(alpha = 0.7f), Color.Transparent)))
                )
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().weight(1f)
                ) {
                    item {
                        AdminMenuActionRow(
                            label = "+ Add Coin Seller (Verify & Test)",
                            icon = Icons.Rounded.SupportAgent,
                            accent = Color(0xFF00E676),
                            bg = Color(0xFF0B2E20),
                            tag = "admin_menu_add_coin_seller",
                            onClick = {
                                dealerBeingEdited = null
                                showDealerEditor = true
                            }
                        )
                    }
                    item {
                        AdminMenuActionRow(
                            label = "Manager Hierarchy Panel ($allManagerMembersCount members)",
                            icon = Icons.Rounded.ManageAccounts,
                            accent = Color(0xFFFFE57F),
                            bg = Color(0xFF2B1C06),
                            tag = "admin_menu_manager_panel",
                            onClick = onOpenManagerPanel
                        )
                    }
                    item {
                        AdminMenuActionRow(
                            label = "Music Library Manager (Local + Online)",
                            icon = Icons.Rounded.LibraryMusic,
                            accent = Color(0xFFFFE57F),
                            bg = Color(0xFF241652),
                            tag = "admin_menu_music_library",
                            onClick = onOpenMusicLibrary
                        )
                    }
                    items(menuItems) { (label, icon, target) ->
                        AdminMenuActionRow(
                            label = label,
                            icon = icon,
                            accent = Color.White,
                            bg = Color(0xFF1F0E47),
                            tag = "admin_menu_${target.name.lowercase()}",
                            onClick = {
                                selectedSection = target
                                showAdminMenu = false
                            }
                        )
                    }
                    item {
                        AdminMenuActionRow(
                            label = "Content Studio (Banners · Events · Reports)",
                            icon = Icons.Rounded.Campaign,
                            accent = Color(0xFFFFE57F),
                            bg = Color(0xFF2B1C06),
                            tag = "admin_menu_content_studio",
                            onClick = onOpenContentStudio
                        )
                    }
                    item {
                        AdminMenuActionRow(
                            label = "Asset Studio (Frames · Badges · Gifts)",
                            icon = Icons.Rounded.CardGiftcard,
                            accent = Color(0xFFFFE57F),
                            bg = Color(0xFF241652),
                            tag = "admin_menu_asset_studio",
                            onClick = onOpenAssetStudio
                        )
                    }
                }
            }
        }
        return
    }

    val sidebarContent: @Composable (Boolean) -> Unit = { inDrawer ->
        AdminSidebarContent(
            currentProfile = currentProfile,
            selectedSection = selectedSection,
            onSelect = { section ->
                selectedSection = section
                if (inDrawer) scope.launch { drawerState.close() }
            },
            onExit = {
                if (inDrawer) scope.launch { drawerState.close() }
                onBack()
            }
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050403))
    ) {
        RoyalCastleBackdrop()
        val isWide = maxWidth >= 840.dp
        val bodyContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                AdminTopHeader(
                    sectionTitle = selectedSection.title,
                    showMenuButton = !isWide,
                    notificationCount = notifications.size,
                    adminName = currentProfile?.displayName ?: "Super Admin",
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onBackClick = {
                        if (selectedSection != AdminSection.DASHBOARD) {
                            selectedSection = AdminSection.DASHBOARD
                        } else {
                            showAdminMenu = true
                        }
                    },
                    onBellClick = { selectedSection = AdminSection.NOTIFICATIONS },
                )

                if (selectedSection == AdminSection.DASHBOARD) {
                    AdminDashboardContent(
                        users = users,
                        rooms = rooms,
                        gifts = gifts,
                        withdrawals = withdrawals,
                        topUps = topUps,
                        notifications = notifications,
                        revenueRange = revenueRange,
                        onToggleRange = {
                            revenueRange = if (revenueRange == "Last 7 Days") "Last 30 Days" else "Last 7 Days"
                        },
                        selectedRankTab = selectedRankTab,
                        onSelectRankTab = { selectedRankTab = it },
                        onNavigateSection = { selectedSection = it },
                        onOpenBroadcast = { showBroadcastDialog = true },
                        onOpenEvents = onOpenEvents,
                        onOpenStore = onOpenStore,
                        onOpenVip = onOpenVip,
                        onOpenWallet = onOpenWallet,
                        onOpenResellers = onOpenResellers,
                        onShowMessage = onShowMessage,
                    )
                } else {
                    AdminSectionDetailView(
                        section = selectedSection,
                        currentProfile = currentProfile,
                        users = users,
                        userSearchQuery = userSearchQuery,
                        onUserSearchChange = { userSearchQuery = it },
                        onManageUser = { selectedUserForEdit = it },
                        rooms = rooms,
                        moments = moments,
                        reports = reports,
                        resellers = (resellers + myResellerApps).distinctBy { it.id.ifBlank { it.name } },
                        gifts = gifts,
                        withdrawals = withdrawals,
                        topUps = topUps,
                        notifications = notifications,
                        onOpenBroadcast = { showBroadcastDialog = true },
                        onOpenEvents = onOpenEvents,
                        onOpenStore = onOpenStore,
                        onOpenVip = onOpenVip,
                        onOpenWallet = onOpenWallet,
                        onOpenResellers = onOpenResellers,
                        onOpenManagerPanel = onOpenManagerPanel,
                        onOpenMusicLibrary = onOpenMusicLibrary,
                        onOpenContentStudio = onOpenContentStudio,
                        onOpenAssetStudio = onOpenAssetStudio,
                        onOpenRankFrames = { showRankFramesDialog = true },
                        onEnterRoom = onEnterRoom,
                        onCloseRoom = onCloseRoom,
                        onApproveTopUp = onApproveTopUp,
                        onRejectTopUp = onRejectTopUp,
                        onApproveWithdrawal = onApproveWithdrawal,
                        onRejectWithdrawal = onRejectWithdrawal,
                        onUpdateResellerStatus = onUpdateResellerStatus,
                        onDeleteReseller = onDeleteReseller,
                        onAddCoinDealer = {
                            dealerBeingEdited = null
                            showDealerEditor = true
                        },
                        onEditCoinDealer = { d ->
                            dealerBeingEdited = d
                            showDealerEditor = true
                        },
                        onResolveReport = onResolveReport,
                        onDeleteMoment = onDeleteMoment,
                        managerMembers = managerMembers,
                        permSearchQuery = permSearchQuery,
                        onPermSearchChange = { permSearchQuery = it },
                        selectedPermMemberId = selectedPermMemberId,
                        onSelectPermMember = { selectedPermMemberId = it },
                        managementPolicy = managementPolicy,
                        managementWithdrawals = managementWithdrawals,
                        onSaveManagementPolicy = onSaveManagementPolicy,
                        onUpdateMemberPermissions = onUpdateMemberPermissions,
                        onReplaceMemberIdentity = onReplaceMemberIdentity,
                        onDeleteManagerMember = onDeleteManagerMember,
                        onResolveMgmtWithdrawal = onResolveMgmtWithdrawal,
                        onRemoveMemberAndTransfer = onRemoveMemberAndTransfer,
                        onAssignRoleToIdentity = onAssignRoleToIdentity,
                        onBackDashboard = { selectedSection = AdminSection.DASHBOARD },
                        onShowMessage = onShowMessage,
                    )
                }
            }
        }

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.width(236.dp).fillMaxHeight()) {
                    sidebarContent(false)
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    bodyContent()
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = AdminPalette.SidebarBg,
                        drawerContentColor = AdminPalette.TextPrimary,
                        modifier = Modifier.width(268.dp)
                    ) {
                        sidebarContent(true)
                    }
                }
            ) {
                bodyContent()
            }
        }
    }

    if (showDealerEditor) {
        CoinDealerEditorDialog(
            initial = dealerBeingEdited,
            onDismiss = {
                showDealerEditor = false
                dealerBeingEdited = null
            },
            onSave = { existingId, name, region, flag, wa, upi, currencies, methods, orders, soldLabel, welcome, rateNote, code, isOfficial ->
                onSaveCoinDealer(existingId, name, region, flag, wa, upi, currencies, methods, orders, soldLabel, welcome, rateNote, code, isOfficial) {
                    showDealerEditor = false
                    dealerBeingEdited = null
                }
            }
        )
    }

    if (showBroadcastDialog) {
        var channel by remember { mutableStateOf("OFFICIAL") }
        var selectedCategory by remember { mutableStateOf("ALL") }
        var selectedCountry by remember { mutableStateOf("GLOBAL") }
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBroadcastDialog = false },
            containerColor = AdminPalette.CardBg,
            titleContentColor = Color.White,
            textContentColor = AdminPalette.TextSecondary,
            title = { Text("Send Live Notification", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("OFFICIAL" to "Official Notice", "MANAGER" to "Manager Notice").forEach { (key, label) ->
                            val selected = channel == key
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AdminPalette.OrangeActiveStart else Color(0xFF1A1038),
                                border = BorderStroke(1.dp, if (selected) AdminPalette.Gold else AdminPalette.CardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable { channel = key }
                                    .testTag("admin_notice_channel_${key.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    if (channel == "OFFICIAL") {
                        Text("Target Category", color = AdminPalette.GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(com.example.data.OfficialTargetCategories, key = { it.first }) { (key, label) ->
                                val sel = selectedCategory == key
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) AdminPalette.Gold else Color(0xFF1A1038),
                                    border = BorderStroke(1.dp, if (sel) AdminPalette.GoldBright else AdminPalette.CardBorder),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { selectedCategory = key }
                                        .testTag("admin_notice_cat_${key.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            text = label,
                                            color = if (sel) Color(0xFF1A0F00) else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Text("Target Country", color = AdminPalette.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(com.example.data.ManagerNotificationCountries, key = { it.first }) { (key, label) ->
                                val sel = selectedCountry == key
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) AdminPalette.Cyan else Color(0xFF1A1038),
                                    border = BorderStroke(1.dp, if (sel) Color.White else AdminPalette.CardBorder),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { selectedCountry = key }
                                        .testTag("admin_notice_country_${key.lowercase().replace(" ", "_")}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                        Text(
                                            text = "🌍 $label",
                                            color = if (sel) Color(0xFF04222D) else Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 60) title = it },
                        label = { Text("Title", color = AdminPalette.TextSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AdminPalette.Gold,
                            unfocusedBorderColor = AdminPalette.CardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("admin_notice_title_input")
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { if (it.length <= 240) body = it },
                        label = { Text("Message", color = AdminPalette.TextSecondary) },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AdminPalette.Gold,
                            unfocusedBorderColor = AdminPalette.CardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("admin_notice_body_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanTitle = title.trim()
                        val cleanBody = body.trim().ifBlank { "Official AS Star Fire announcement" }
                        if (cleanTitle.isNotEmpty()) {
                            if (channel == "OFFICIAL") {
                                onSendOfficialBroadcast(cleanTitle, cleanBody, selectedCategory) {
                                    notifications.add(
                                        0,
                                        AdminNotice("OFFICIAL:$selectedCategory", Color(0xFF00C853), cleanTitle, cleanBody, "Just now")
                                    )
                                    showBroadcastDialog = false
                                }
                            } else {
                                onSendManagerNotice(cleanTitle, cleanBody, selectedCountry) {
                                    notifications.add(
                                        0,
                                        AdminNotice("MGR:$selectedCountry", Color(0xFF38BDF8), cleanTitle, cleanBody, "Just now")
                                    )
                                    showBroadcastDialog = false
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.OrangeActiveStart),
                    modifier = Modifier.height(48.dp).testTag("admin_notice_send_button")
                ) {
                    Text("Send Live", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBroadcastDialog = false }) {
                    Text("Cancel", color = AdminPalette.TextSecondary)
                }
            }
        )
    }

    if (showRankFramesDialog) {
        var top1Url by remember(roomRankFrames) { mutableStateOf(roomRankFrames.top1FrameUrl) }
        var top2Url by remember(roomRankFrames) { mutableStateOf(roomRankFrames.top2FrameUrl) }
        var top3Url by remember(roomRankFrames) { mutableStateOf(roomRankFrames.top3FrameUrl) }
        AlertDialog(
            onDismissRequest = { showRankFramesDialog = false },
            containerColor = AdminPalette.CardBg,
            titleContentColor = Color.White,
            textContentColor = AdminPalette.TextSecondary,
            title = { Text("Top 1 / 2 / 3 Room Rank Frames", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Leave blank to use custom built-in Gold / Silver / Bronze frames, or paste HTTPS PNG URLs to override live.",
                        fontSize = 11.sp,
                        color = AdminPalette.TextSecondary
                    )
                    OutlinedTextField(
                        value = top1Url,
                        onValueChange = { top1Url = it.take(500) },
                        label = { Text("Top 1 Frame URL (Gold)", color = AdminPalette.GoldBright) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_rank_frame_1")
                    )
                    OutlinedTextField(
                        value = top2Url,
                        onValueChange = { top2Url = it.take(500) },
                        label = { Text("Top 2 Frame URL (Silver/Azure)", color = AdminPalette.Cyan) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_rank_frame_2")
                    )
                    OutlinedTextField(
                        value = top3Url,
                        onValueChange = { top3Url = it.take(500) },
                        label = { Text("Top 3 Frame URL (Bronze)", color = Color(0xFFFFB74D)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_rank_frame_3")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveRankFrames(top1Url, top2Url, top3Url) {
                            showRankFramesDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.GoldDeep),
                    modifier = Modifier.height(48.dp).testTag("admin_rank_frame_save")
                ) {
                    Text("Save Live", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        top1Url = ""
                        top2Url = ""
                        top3Url = ""
                    }) {
                        Text("Reset Default", color = AdminPalette.Cyan)
                    }
                    TextButton(onClick = { showRankFramesDialog = false }) {
                        Text("Cancel", color = AdminPalette.TextSecondary)
                    }
                }
            }
        )
    }

    selectedUserForEdit?.let { target ->
        var editName by remember(target.id) { mutableStateOf(target.displayName) }
        var editBio by remember(target.id) { mutableStateOf(target.bio) }
        var editCoins by remember(target.id) { mutableStateOf(target.coins.toString()) }
        var editVip by remember(target.id) { mutableStateOf(target.vipLevel.toString()) }
        var editSvip by remember(target.id) { mutableStateOf(target.svipLevel.toString()) }
        var promoRole by remember(target.id) { mutableStateOf(ManagerRole.HOST) }
        var promoRegion by remember(target.id) { mutableStateOf(target.country.ifBlank { "India" }) }
        var promoTarget by remember(target.id) { mutableStateOf("50000") }
        AlertDialog(
            onDismissRequest = { selectedUserForEdit = null },
            containerColor = AdminPalette.CardBg,
            title = {
                Column {
                    Text("Manage ${target.displayName}", color = AdminPalette.GoldBright, fontWeight = FontWeight.ExtraBold)
                    Text("ID: ${target.displayId} • ${target.userId.take(10)}…", color = AdminPalette.TextMuted, fontSize = 11.sp)
                }
            },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().height(340.dp)) {
                    item {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { if (it.length <= 40) editName = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPalette.Gold, unfocusedBorderColor = AdminPalette.CardBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = editBio,
                            onValueChange = { if (it.length <= 160) editBio = it },
                            label = { Text("Bio") },
                            maxLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPalette.Gold, unfocusedBorderColor = AdminPalette.CardBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = editCoins,
                                onValueChange = { editCoins = it.filter { c -> c.isDigit() }.take(8) },
                                label = { Text("Coins") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPalette.Gold, unfocusedBorderColor = AdminPalette.CardBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                                modifier = Modifier.weight(1.3f)
                            )
                            OutlinedTextField(
                                value = editVip,
                                onValueChange = { editVip = it.filter { c -> c.isDigit() }.take(2) },
                                label = { Text("VIP") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPalette.Gold, unfocusedBorderColor = AdminPalette.CardBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                                modifier = Modifier.weight(0.8f)
                            )
                            OutlinedTextField(
                                value = editSvip,
                                onValueChange = { editSvip = it.filter { c -> c.isDigit() }.take(2) },
                                label = { Text("SVIP") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPalette.Gold, unfocusedBorderColor = AdminPalette.CardBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                val uid = target.id.ifBlank { target.userId }
                                onUpdateUser(
                                    uid,
                                    editName,
                                    editBio,
                                    editCoins.toLongOrNull() ?: target.coins,
                                    (editVip.toLongOrNull() ?: target.vipLevel).coerceIn(0L, 10L).toInt(),
                                    (editSvip.toLongOrNull() ?: target.svipLevel).coerceIn(0L, 10L).toInt(),
                                ) { selectedUserForEdit = null }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Gold),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Save User Changes", color = Color(0xFF281500), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Promote into Manager Hierarchy", color = AdminPalette.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ManagerRole.entries.filter { it != ManagerRole.OFFICIAL }) { role ->
                                val sel = promoRole == role
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) AdminPalette.OrangeActiveStart else Color(0xFF281859),
                                    modifier = Modifier.clickable { promoRole = role }
                                ) {
                                    Text(role.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = promoRegion,
                                onValueChange = { if (it.length <= 40) promoRegion = it },
                                label = { Text("Region") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPalette.Gold, unfocusedBorderColor = AdminPalette.CardBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = promoTarget,
                                onValueChange = { promoTarget = it.filter { c -> c.isDigit() }.take(8) },
                                label = { Text("Target Coins") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AdminPalette.Gold, unfocusedBorderColor = AdminPalette.CardBorder, focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                onPromoteUser(target, promoRole, promoRegion, promoTarget.toLongOrNull() ?: 50000L) {
                                    selectedUserForEdit = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Purple),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Assign as ${promoRole.label}", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedUserForEdit = null }) {
                    Text("Close", color = AdminPalette.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AdminMenuActionRow(
    label: String,
    icon: ImageVector,
    accent: Color,
    bg: Color,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.2.dp, AdminPalette.Gold.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFFFFE57F), Color(0xFFFF8F00))))
                ) {
                    Icon(icon, contentDescription = null, tint = Color(0xFF2B1800), modifier = Modifier.size(21.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFFFFE57F),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun AdminSidebarContent(
    currentProfile: UserProfile?,
    selectedSection: AdminSection,
    onSelect: (AdminSection) -> Unit,
    onExit: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AdminPalette.SidebarBg)
            .border(width = 1.dp, color = AdminPalette.CardBorder.copy(alpha = 0.5f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Brand Logo Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, AdminPalette.Gold, RoundedCornerShape(12.dp))
            ) {
                LocalDrawableImage(
                    resId = R.drawable.img_starfire_logo_ui,
                    contentDescription = "AS Star Fire",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text("AS Star Fire", color = AdminPalette.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text("Admin Console", color = AdminPalette.TextMuted, fontSize = 11.sp)
            }
        }

        // Super Admin Card
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(AdminPalette.CardBg)
                .border(1.dp, AdminPalette.Gold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            UserAvatar(
                avatarUrl = currentProfile?.avatarUrl.orEmpty(),
                name = currentProfile?.displayName ?: "Super Admin",
                size = 40.dp,
                ringColors = listOf(AdminPalette.Gold, AdminPalette.Rose)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = currentProfile?.displayName ?: "Super Admin",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("ID: 100001 · Owner Panel", color = AdminPalette.Gold, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(AdminSection.entries) { section ->
                AdminSidebarItem(
                    label = section.title,
                    icon = section.icon,
                    selected = selectedSection == section,
                    onClick = { onSelect(section) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Exit / Logout Admin Pill
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF3A1026))
                .border(1.dp, AdminPalette.Rose, RoundedCornerShape(12.dp))
                .clickable(onClick = onExit)
                .testTag("admin_exit_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = "Exit Admin", tint = AdminPalette.Rose, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Exit Admin Panel", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdminTopHeader(
    sectionTitle: String,
    showMenuButton: Boolean,
    notificationCount: Int,
    adminName: String,
    onMenuClick: () -> Unit,
    onBackClick: () -> Unit,
    onBellClick: () -> Unit,
) {
    val dateText = remember { SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date()) }
    val timeText = remember { SimpleDateFormat("hh:mm a", Locale.US).format(Date()) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF1F1147), Color(0xFF2D1560), Color(0xFF1A0E3D)))
            )
            .border(width = 1.dp, color = AdminPalette.Gold.copy(alpha = 0.35f))
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (showMenuButton) {
                    IconButton(onClick = onMenuClick, modifier = Modifier.testTag("admin_menu_button")) {
                        Icon(Icons.Rounded.Menu, contentDescription = "Open Admin Menu", tint = AdminPalette.GoldBright)
                    }
                }
                IconButton(onClick = onBackClick, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = AdminPalette.GoldBright, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (sectionTitle == "Dashboard") "AS Star Fire · Owner Panel (ID 100001)" else sectionTitle,
                            color = AdminPalette.GoldBright,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Dream Big • Play Big • Win Big · $dateText $timeText",
                        color = AdminPalette.TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onBellClick, modifier = Modifier.testTag("admin_bell_button")) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = AdminPalette.GoldBright)
                    if (notificationCount > 0) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(AdminPalette.Rose)
                        ) {
                            Text(
                                text = notificationCount.coerceAtMost(9).toString(),
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardContent(
    users: List<UserProfile>,
    rooms: List<PartyRoom>,
    gifts: List<GiftTransaction>,
    withdrawals: List<WithdrawalRequest>,
    topUps: List<TopUpRequest>,
    notifications: List<AdminNotice>,
    revenueRange: String,
    onToggleRange: () -> Unit,
    selectedRankTab: String,
    onSelectRankTab: (String) -> Unit,
    onNavigateSection: (AdminSection) -> Unit,
    onOpenBroadcast: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenVip: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenResellers: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val totalCoins = users.sumOf { it.coins }
    val totalGiftValue = rooms.sumOf { it.totalGiftValue }
    val totalWithdrawInr = withdrawals.sumOf { it.estimatedInr }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. 5 Vibrant KPI Stat Cards (horizontal carousel on phone, fits cleanly)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    AdminKpiCard(
                        title = "Total Users",
                        value = formatCompactNumber(users.size.toLong().coerceAtLeast(1L)),
                        delta = "Live",
                        icon = Icons.Rounded.People,
                        gradient = listOf(Color(0xFF7B1FA2), Color(0xFF4A148C)),
                        borderColor = Color(0xFFE040FB),
                        modifier = Modifier.width(172.dp)
                    )
                }
                item {
                    AdminKpiCard(
                        title = "Online Rooms",
                        value = rooms.size.toString(),
                        delta = "LIVE",
                        icon = Icons.Rounded.HeadsetMic,
                        gradient = listOf(Color(0xFF0288D1), Color(0xFF01579B)),
                        borderColor = Color(0xFF40C4FF),
                        modifier = Modifier.width(172.dp)
                    )
                }
                item {
                    AdminKpiCard(
                        title = "Coin Pool",
                        value = formatCompactNumber(totalCoins),
                        delta = "+10.1%",
                        icon = Icons.Rounded.MonetizationOn,
                        gradient = listOf(Color(0xFFF57C00), Color(0xFFE65100)),
                        borderColor = AdminPalette.GoldBright,
                        modifier = Modifier.width(172.dp)
                    )
                }
                item {
                    AdminKpiCard(
                        title = "Gift Revenue",
                        value = "${formatCompactNumber(totalGiftValue)}c",
                        delta = "+15.7%",
                        icon = Icons.Rounded.CardGiftcard,
                        gradient = listOf(Color(0xFF00897B), Color(0xFF004D40)),
                        borderColor = Color(0xFF69F0AE),
                        modifier = Modifier.width(172.dp)
                    )
                }
                item {
                    AdminKpiCard(
                        title = "Total Withdraw",
                        value = "₹$totalWithdrawInr",
                        delta = "${withdrawals.size} req",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        gradient = listOf(Color(0xFFD81B60), Color(0xFF880E4F)),
                        borderColor = Color(0xFFFF80AB),
                        modifier = Modifier.width(172.dp)
                    )
                }
            }
        }

        // 2. Revenue Overview Multi-Line Chart
        item {
            AdminPanelCard {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = AdminPalette.GoldBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Revenue Overview", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF281859),
                            border = BorderStroke(1.dp, AdminPalette.CardBorder),
                            modifier = Modifier.clickable(onClick = onToggleRange).testTag("admin_revenue_range")
                        ) {
                            Text(
                                text = "$revenueRange ▾",
                                color = AdminPalette.GoldBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val recharge = if (revenueRange == "Last 7 Days") listOf(0.32f, 0.50f, 0.74f, 0.64f, 0.85f, 0.68f) else listOf(0.28f, 0.44f, 0.62f, 0.78f, 0.72f, 0.90f)
                    val withdraw = if (revenueRange == "Last 7 Days") listOf(0.22f, 0.34f, 0.54f, 0.48f, 0.70f, 0.46f) else listOf(0.18f, 0.30f, 0.45f, 0.58f, 0.52f, 0.68f)
                    val sales = if (revenueRange == "Last 7 Days") listOf(0.16f, 0.24f, 0.38f, 0.36f, 0.52f, 0.34f) else listOf(0.14f, 0.22f, 0.34f, 0.42f, 0.48f, 0.60f)
                    val labels = if (revenueRange == "Last 7 Days") listOf("D1", "D2", "D3", "D4", "D5", "D6") else listOf("W1", "W2", "W3", "W4", "W5", "W6")
                    RevenueOverviewChart(recharge, withdraw, sales, labels)
                }
            }
        }

        // 3. AS Star Fire Grand Festival Banner (reuses bundled New Year 2027 art)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, AdminPalette.Gold, RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenEvents)
                    .testTag("admin_festival_banner")
            ) {
                LocalDrawableImage(
                    resId = R.drawable.img_event_new_year_2027,
                    contentDescription = "AS Star Fire Grand Festival",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE6140836), Color(0x992D1260), Color(0x33000000))
                            )
                        )
                )
                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
                ) {
                    Text("AS Star Fire", color = AdminPalette.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Text("Grand Festival", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Text("Win Big Prizes & Exclusive Rewards", color = AdminPalette.TextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(shape = RoundedCornerShape(50), color = AdminPalette.Gold) {
                        Text(
                            text = "Open Events →",
                            color = Color(0xFF281500),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // 4. Quick Management 4x2 Grid
        item {
            AdminPanelCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminSectionHeader(
                        icon = Icons.Rounded.AdminPanelSettings,
                        title = "Quick Management",
                        actionLabel = "All",
                        onAction = { onNavigateSection(AdminSection.USERS) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AdminQuickActionTile("Join Bonus\n(10000)", Icons.Rounded.Redeem, listOf(Color(0xFF2196F3), Color(0xFF1565C0)), "qa_bonus", { onShowMessage("Welcome bonus preview: 1,500 coins active for new users.") }, Modifier.weight(1f))
                        AdminQuickActionTile("Recharge\n(Online)", Icons.Rounded.CreditCard, listOf(Color(0xFF1E88E5), Color(0xFF0D47A1)), "qa_recharge", onOpenWallet, Modifier.weight(1f))
                        AdminQuickActionTile("Coin Seller\nMgmt", Icons.Rounded.Storefront, listOf(Color(0xFF8E24AA), Color(0xFF4A148C)), "qa_reseller", onOpenResellers, Modifier.weight(1f))
                        AdminQuickActionTile("Withdrawal\n(Official)", Icons.Rounded.AccountBalance, listOf(Color(0xFFD81B60), Color(0xFF880E4F)), "qa_withdraw", { onNavigateSection(AdminSection.WITHDRAWAL) }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AdminQuickActionTile("Event\nMgmt", Icons.Rounded.EmojiEvents, listOf(Color(0xFF7B1FA2), Color(0xFF311B92)), "qa_event", onOpenEvents, Modifier.weight(1f))
                        AdminQuickActionTile("Send\nNotification", Icons.Rounded.NotificationsActive, listOf(Color(0xFF5E35B1), Color(0xFF311B92)), "qa_notify", onOpenBroadcast, Modifier.weight(1f))
                        AdminQuickActionTile("Ban\nUser", Icons.Rounded.Block, listOf(Color(0xFFE53935), Color(0xFF8E0000)), "qa_ban", { onNavigateSection(AdminSection.USERS) }, Modifier.weight(1f))
                        AdminQuickActionTile("System\nSettings", Icons.Rounded.Settings, listOf(Color(0xFF3949AB), Color(0xFF1A237E)), "qa_settings", { onNavigateSection(AdminSection.SETTINGS) }, Modifier.weight(1f))
                    }
                }
            }
        }

        // 5. New Join Users (Real Live Firestore Users)
        item {
            AdminPanelCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminSectionHeader(
                        icon = Icons.Rounded.People,
                        title = "New Join Users",
                        actionLabel = "View All",
                        onAction = { onNavigateSection(AdminSection.USERS) }
                    )
                    if (users.isEmpty()) {
                        Text("Waiting for live user profiles…", color = AdminPalette.TextMuted, fontSize = 12.sp)
                    } else {
                        users.take(5).forEach { user ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF241552))
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    UserAvatar(
                                        avatarUrl = user.avatarUrl,
                                        name = user.displayName,
                                        size = 36.dp,
                                        ringColors = listOf(AdminPalette.Gold, AdminPalette.Purple)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(user.displayName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("ID: ${user.displayId} • ${formatCompactNumber(user.coins)} Coins", color = AdminPalette.Gold, fontSize = 11.sp)
                                    }
                                }
                                Surface(shape = RoundedCornerShape(50), color = AdminPalette.Purple) {
                                    Text("New", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. System Notifications Feed
        item {
            AdminPanelCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminSectionHeader(
                        icon = Icons.Rounded.Campaign,
                        title = "System Notifications",
                        iconTint = AdminPalette.GoldBright,
                        actionLabel = "Send New",
                        onAction = onOpenBroadcast
                    )
                    notifications.take(5).forEach { notice ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF241552))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = notice.badgeColor) {
                                Text(notice.badge, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notice.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(notice.body, color = AdminPalette.TextMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(notice.time, color = AdminPalette.TextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // 7. Room Statistics Donut Chart
        item {
            val musicCount = rooms.count { RoomCategory.safeValueOf(it.category) == RoomCategory.MUSIC }.toFloat()
            val partyCount = rooms.count { RoomCategory.safeValueOf(it.category) == RoomCategory.PARTY }.toFloat()
            val otherCount = (rooms.size - musicCount - partyCount).coerceAtLeast(0f)
            val total = (musicCount + partyCount + otherCount).coerceAtLeast(1f)
            val segments = if (rooms.isEmpty()) {
                listOf(
                    Triple("Music", 68f, AdminPalette.Gold),
                    Triple("Party", 18f, AdminPalette.Purple),
                    Triple("Games/VIP", 14f, AdminPalette.Cyan),
                )
            } else {
                listOf(
                    Triple("Music", (musicCount / total) * 100f, AdminPalette.Gold),
                    Triple("Party", (partyCount / total) * 100f, AdminPalette.Purple),
                    Triple("Games/VIP", (otherCount / total) * 100f, AdminPalette.Cyan),
                )
            }
            AdminPanelCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminSectionHeader(
                        icon = Icons.Rounded.GraphicEq,
                        title = "Room Statistics",
                        actionLabel = "View All",
                        onAction = { onNavigateSection(AdminSection.AUDIO) }
                    )
                    RoomCategoryDonutChart(
                        segments = segments,
                        centerPercent = "${segments.first().second.toInt()}%"
                    )
                }
            }
        }

        // 8. Top Rankings (Wealth | Charm | CP | Family)
        item {
            AdminPanelCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminSectionHeader(
                        icon = Icons.Rounded.EmojiEvents,
                        title = "Top Rankings",
                        actionLabel = "View All",
                        onAction = { onNavigateSection(AdminSection.RANKING) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("Wealth", "Charm", "CP", "Family").forEach { tab ->
                            val selected = tab == selectedRankTab
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) AdminPalette.Gold else Color(0xFF281859),
                                modifier = Modifier.weight(1f).clickable { onSelectRankTab(tab) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                                    Text(tab, color = if (selected) Color(0xFF2B1800) else AdminPalette.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    val sorted = when (selectedRankTab) {
                        "Charm" -> users.sortedByDescending { it.giftsReceived }
                        "CP" -> users.sortedByDescending { it.giftsSent + it.giftsReceived }
                        "Family" -> users.sortedByDescending { it.roomsHosted }
                        else -> users.sortedByDescending { it.coins }
                    }
                    sorted.take(3).forEachIndexed { idx, user ->
                        val metric = when (selectedRankTab) {
                            "Charm" -> "${formatCompactNumber(user.giftsReceived)} 💎"
                            "Family" -> "${user.roomsHosted} rooms"
                            else -> "${formatCompactNumber(user.coins)} 💎"
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF241552))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "#${idx + 1}",
                                    color = if (idx == 0) AdminPalette.GoldBright else AdminPalette.TextSecondary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.width(28.dp)
                                )
                                UserAvatar(user.avatarUrl, user.displayName, size = 32.dp, ringColors = listOf(AdminPalette.Gold, AdminPalette.Cyan))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(user.displayName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            Text(metric, color = AdminPalette.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 9. Recent Transactions (Live Gift / Top-Up / Withdrawal Logs)
        item {
            AdminPanelCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminSectionHeader(
                        icon = Icons.Rounded.MonetizationOn,
                        title = "Recent Transactions",
                        actionLabel = "Wallet",
                        onAction = onOpenWallet
                    )
                    if (gifts.isEmpty() && topUps.isEmpty() && withdrawals.isEmpty()) {
                        Text("No live transactions yet. Test Top-Up, Gifts, or Withdraw in Wallet.", color = AdminPalette.TextMuted, fontSize = 12.sp)
                    } else {
                        topUps.take(2).forEach { req ->
                            AdminTxRow("Top-Up Request (${req.method})", "+${req.coinsAmount} Coins", AdminPalette.Emerald, req.status)
                        }
                        withdrawals.take(2).forEach { w ->
                            AdminTxRow("Withdraw Request (${w.method})", "-₹${w.estimatedInr}", AdminPalette.Rose, w.status)
                        }
                        gifts.take(3).forEach { g ->
                            AdminTxRow(g.giftName, "${g.coinCost} Coins", AdminPalette.GoldBright, g.direction)
                        }
                    }
                }
            }
        }

        // 10. VIP 1-10 & SVIP 1-10 Royal Cards
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF880E4F), Color(0xFFD97706))))
                        .border(1.5.dp, AdminPalette.GoldBright, RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenVip)
                        .padding(12.dp)
                        .testTag("admin_vip_card")
                ) {
                    Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                        Text("VIP 1–10", color = AdminPalette.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("Exclusive Privileges", color = Color.White, fontSize = 10.sp)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(84.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF4A148C), Color(0xFF7B1FA2), Color(0xFF00B4D8))))
                        .border(1.5.dp, Color(0xFFE040FB), RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenVip)
                        .padding(12.dp)
                        .testTag("admin_svip_card")
                ) {
                    Column(verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxSize()) {
                        Text("SVIP 1–10", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("Premium Benefits", color = Color(0xFFE1BEE7), fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTxRow(title: String, amount: String, amountColor: Color, badge: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF241552))
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(badge, color = AdminPalette.TextMuted, fontSize = 10.sp)
        }
        Text(amount, color = amountColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun AdminSectionDetailView(
    section: AdminSection,
    currentProfile: UserProfile?,
    users: List<UserProfile>,
    userSearchQuery: String,
    onUserSearchChange: (String) -> Unit,
    onManageUser: (UserProfile) -> Unit,
    rooms: List<PartyRoom>,
    moments: List<MomentPost>,
    reports: List<ContentReport>,
    resellers: List<ResellerListing>,
    gifts: List<GiftTransaction>,
    withdrawals: List<WithdrawalRequest>,
    topUps: List<TopUpRequest>,
    notifications: List<AdminNotice>,
    onOpenBroadcast: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenVip: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenResellers: () -> Unit,
    onOpenManagerPanel: () -> Unit,
    onOpenMusicLibrary: () -> Unit,
    onOpenContentStudio: () -> Unit,
    onOpenAssetStudio: () -> Unit,
    onOpenRankFrames: () -> Unit,
    onEnterRoom: (String) -> Unit,
    onCloseRoom: (String) -> Unit,
    onApproveTopUp: (TopUpRequest) -> Unit,
    onRejectTopUp: (TopUpRequest) -> Unit,
    onApproveWithdrawal: (WithdrawalRequest) -> Unit,
    onRejectWithdrawal: (WithdrawalRequest) -> Unit,
    onUpdateResellerStatus: (String, String) -> Unit,
    onDeleteReseller: (String) -> Unit,
    onAddCoinDealer: () -> Unit,
    onEditCoinDealer: (ResellerListing) -> Unit,
    onResolveReport: (String) -> Unit,
    onDeleteMoment: (String) -> Unit,
    managerMembers: List<ManagerMember>,
    permSearchQuery: String,
    onPermSearchChange: (String) -> Unit,
    selectedPermMemberId: String?,
    onSelectPermMember: (String?) -> Unit,
    managementPolicy: ManagementPolicyConfig,
    managementWithdrawals: List<ManagementWithdrawalRequest>,
    onSaveManagementPolicy: (ManagementPolicyConfig, () -> Unit) -> Unit,
    onUpdateMemberPermissions: (
        String, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, () -> Unit,
    ) -> Unit,
    onReplaceMemberIdentity: (String, String, String, () -> Unit) -> Unit,
    onDeleteManagerMember: (String) -> Unit,
    onResolveMgmtWithdrawal: (ManagementWithdrawalRequest, Boolean) -> Unit,
    onRemoveMemberAndTransfer: (memberId: String, memberName: String, onDone: () -> Unit) -> Unit,
    onAssignRoleToIdentity: (
        memberCode: String,
        name: String,
        linkedUserId: String,
        targetRole: ManagerRole,
        region: String,
        targetCoins: Long,
        parentId: String,
        onDone: () -> Unit,
    ) -> Unit,
    onBackDashboard: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            AdminPanelCard(borderColor = AdminPalette.Gold) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(section.icon, contentDescription = null, tint = AdminPalette.GoldBright, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(section.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                            Text("Live AS Star Fire Management Module", color = AdminPalette.TextSecondary, fontSize = 11.sp)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AdminPalette.OrangeActiveStart,
                        modifier = Modifier.clickable(onClick = onBackDashboard)
                    ) {
                        Text("Overview", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }
        }

        when (section) {
            AdminSection.USERS, AdminSection.HOST, AdminSection.AGENCY, AdminSection.FAMILY, AdminSection.CP -> {
                item {
                    OutlinedTextField(
                        value = userSearchQuery,
                        onValueChange = onUserSearchChange,
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AdminPalette.GoldBright) },
                        placeholder = { Text("Search user name or ID…", color = AdminPalette.TextMuted, fontSize = 12.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AdminPalette.Gold,
                            unfocusedBorderColor = AdminPalette.CardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("admin_user_search_input")
                    )
                }
                item {
                    Button(
                        onClick = onOpenManagerPanel,
                        colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Purple),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.ManageAccounts, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Full Manager Hierarchy Panel", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                val targetRoleFilter = when (section) {
                    AdminSection.HOST -> ManagerRole.HOST
                    AdminSection.AGENCY -> ManagerRole.AGENCY
                    else -> null
                }
                if (targetRoleFilter != null) {
                    val qRole = userSearchQuery.trim().lowercase()
                    val roleMatches = managerMembers.filter { m ->
                        m.safeRole == targetRoleFilter && (
                            qRole.isEmpty() ||
                                m.name.lowercase().contains(qRole) ||
                                m.displayCode.lowercase().contains(qRole) ||
                                m.region.lowercase().contains(qRole)
                            )
                    }
                    item {
                        Text(
                            text = "Active ${targetRoleFilter.label} Network (${roleMatches.size})",
                            color = AdminPalette.GoldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    if (roleMatches.isEmpty()) {
                        item {
                            AdminPanelCard {
                                Text(
                                    text = "No ${targetRoleFilter.label} records found yet. Use the button above or promote a user below.",
                                    color = AdminPalette.TextSecondary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    } else {
                        itemsIndexed(roleMatches, key = { idx, m -> "role_${targetRoleFilter.name}_${m.id}_$idx" }) { _, m ->
                            AdminPanelCard(borderColor = if (m.active && !m.banned) AdminPalette.Cyan else AdminPalette.Rose) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "${m.name} (${m.displayCode})",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (m.active && !m.banned) AdminPalette.Emerald.copy(alpha = 0.2f) else AdminPalette.Rose.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = if (m.banned) "BANNED" else if (m.active) m.safeRole.label.uppercase() else "PAUSED",
                                                color = if (m.active && !m.banned) AdminPalette.Emerald else AdminPalette.Rose,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Region: ${m.region} • Monthly: ${formatCompactNumber(m.monthlyCoins)}c • Target: ${formatCompactNumber(m.targetCoins)}c",
                                        color = AdminPalette.Gold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Promote / Manage Users",
                            color = AdminPalette.TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
                val q = userSearchQuery.trim().lowercase()
                val shownUsers = if (q.isEmpty()) users else users.filter {
                    it.displayName.lowercase().contains(q) || it.displayId.lowercase().contains(q) || it.userId.lowercase().contains(q)
                }
                itemsIndexed(shownUsers, key = { idx, u -> u.id.ifBlank { "${u.userId}_$idx" } }) { _, u ->
                    AdminPanelCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth().padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                UserAvatar(u.avatarUrl, u.displayName, size = 40.dp, ringColors = listOf(AdminPalette.Gold, AdminPalette.Purple))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(u.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("ID: ${u.displayId} • VIP ${u.vipLevel} • ${formatCompactNumber(u.coins)}c", color = AdminPalette.Gold, fontSize = 11.sp)
                                }
                            }
                            Button(
                                onClick = { onManageUser(u) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF281859)),
                                border = BorderStroke(1.dp, AdminPalette.Cyan),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Manage", color = AdminPalette.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            AdminSection.AUDIO -> {
                item {
                    Button(
                        onClick = onOpenMusicLibrary,
                        colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Purple),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Music Library (Local + Online)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                itemsIndexed(rooms, key = { idx, r -> r.id.ifBlank { "${r.title}_$idx" } }) { _, r ->
                    AdminPanelCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(r.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Host: ${r.hostName} • ${r.category} • ${r.seatCount} Seats", color = AdminPalette.TextSecondary, fontSize = 11.sp)
                                }
                                Surface(shape = RoundedCornerShape(50), color = AdminPalette.Emerald.copy(alpha = 0.2f)) {
                                    Text(r.status, color = AdminPalette.Emerald, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { onEnterRoom(r.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Cyan),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Enter", color = Color(0xFF0A1929), fontWeight = FontWeight.ExtraBold)
                                }
                                Button(
                                    onClick = { onCloseRoom(r.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Rose),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Close Room", color = Color.White, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }
            AdminSection.RESELLER -> {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onAddCoinDealer,
                            colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Emerald),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("admin_add_coin_dealer_btn")
                        ) {
                            Text("+ Add Coin Seller", color = Color(0xFF042614), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        }
                        Button(
                            onClick = onOpenResellers,
                            colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.OrangeActiveStart),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Open Directory", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
                itemsIndexed(resellers, key = { idx, r -> r.id.ifBlank { "${r.name}_$idx" } }) { _, r ->
                    AdminPanelCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${r.countryFlag.ifBlank { "🇮🇳" }} ${r.name}", color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("${r.region} • WA: ${r.effectiveWhatsApp}", color = AdminPalette.Gold, fontSize = 11.sp)
                                    if (r.upiId.isNotBlank()) {
                                        Text("UPI: ${r.upiId} • ${r.currencies}", color = AdminPalette.Cyan, fontSize = 10.sp)
                                    }
                                    if (r.paymentMethods.isNotEmpty()) {
                                        Text("Methods: ${r.paymentMethods.joinToString(", ")}", color = AdminPalette.TextSecondary, fontSize = 10.sp)
                                    }
                                }
                                Text(r.status, color = if (r.status == "VERIFIED") AdminPalette.Emerald else if (r.status == "REJECTED") AdminPalette.Rose else AdminPalette.Cyan, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            if (r.id.isNotBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { onEditCoinDealer(r) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Purple),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_edit_dealer_${r.id}")
                                    ) { Text("Edit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                                    Button(
                                        onClick = { onUpdateResellerStatus(r.id, "VERIFIED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Emerald),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Verify", color = Color(0xFF042614), fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                                    Button(
                                        onClick = { onUpdateResellerStatus(r.id, "REJECTED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.OrangeActiveStart),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) { Text("Reject", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                                    IconButton(onClick = { onDeleteReseller(r.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete reseller", tint = AdminPalette.Rose)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            AdminSection.WALLET, AdminSection.WITHDRAWAL, AdminSection.GIFTS -> {
                item {
                    Button(onClick = onOpenWallet, colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.OrangeActiveStart), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Open Live Wallet, Exchange & Withdraw", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                adminManagementWithdrawalItems(
                    requests = managementWithdrawals,
                    onResolve = onResolveMgmtWithdrawal
                )
                itemsIndexed(withdrawals, key = { idx, w -> w.id.ifBlank { "w_$idx" } }) { _, w ->
                    AdminPanelCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(10.dp)) {
                            val wdTitle = if (w.dealerName.isNotBlank()) "Withdraw • ${w.dealerName} (${w.accountHandle})" else "Withdraw • ${w.method} (${w.accountHandle})"
                            AdminTxRow(wdTitle, "₹${w.estimatedInr}", AdminPalette.Rose, "${w.status} • ${w.diamondsAmount}💎")
                            if (w.status == "PENDING" && w.id.isNotBlank() && w.userId.isNotBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { onApproveWithdrawal(w) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Emerald),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF042614), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Approve", color = Color(0xFF042614), fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onRejectWithdrawal(w) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Rose),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reject", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                itemsIndexed(topUps, key = { idx, t -> t.id.ifBlank { "t_$idx" } }) { _, t ->
                    AdminPanelCard {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(10.dp)) {
                            val topTitle = buildString {
                                append("Top-Up • ")
                                append(if (t.dealerName.isNotBlank()) t.dealerName else t.method)
                                if (t.referenceNote.isNotBlank()) append(" (${t.referenceNote})")
                            }
                            val priceTag = t.priceDisplay.ifBlank { "₹${t.priceInr}" }
                            AdminTxRow(topTitle, "+${t.coinsAmount + t.bonusCoins}c", AdminPalette.Emerald, "${t.status} • $priceTag")
                            if (t.status == "PENDING" && t.id.isNotBlank() && t.userId.isNotBlank()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { onApproveTopUp(t) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Emerald),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF042614), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Approve", color = Color(0xFF042614), fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onRejectTopUp(t) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Rose),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Reject", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                itemsIndexed(gifts.take(15), key = { idx, g -> g.id.ifBlank { "g_$idx" } }) { _, g ->
                    AdminTxRow(g.giftName, "${g.coinCost} Coins", AdminPalette.GoldBright, g.direction)
                }
            }
            AdminSection.STORE -> {
                item {
                    Button(onClick = onOpenStore, colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Purple), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Open Store (Frames, Tags, Badges, Themes, IDs)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                item {
                    Button(onClick = onOpenAssetStudio, colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.OrangeActiveStart), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Open Admin Asset Studio", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            AdminSection.EVENTS -> {
                item {
                    Button(onClick = onOpenEvents, colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.GoldDeep), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Open Live Events (New Year 2027 & PK Fest)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                item {
                    Button(onClick = onOpenContentStudio, colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Purple), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Open Content Studio (Create Banners & Events)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            AdminSection.NOTIFICATIONS -> {
                item {
                    Button(onClick = onOpenBroadcast, colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.OrangeActiveStart), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("+ Send Live Official Broadcast", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                itemsIndexed(notifications, key = { idx, n -> "${n.title}_$idx" }) { _, n ->
                    AdminPanelCard {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Surface(shape = RoundedCornerShape(6.dp), color = n.badgeColor) {
                                Text(n.badge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(n.body, color = AdminPalette.TextSecondary, fontSize = 11.sp)
                            }
                            Text(n.time, color = AdminPalette.TextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
            AdminSection.CONTENT, AdminSection.REPORTS -> {
                item {
                    Button(onClick = onOpenContentStudio, colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Purple), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Open Content Studio", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                if (reports.isNotEmpty()) {
                    item {
                        Text("Moderation Reports (${reports.size})", color = AdminPalette.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    itemsIndexed(reports, key = { idx, rep -> rep.id.ifBlank { "rep_$idx" } }) { _, rep ->
                        AdminPanelCard {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${rep.targetType}: ${rep.reason}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("Status: ${rep.status} • Target ${rep.targetId.take(10)}", color = AdminPalette.TextMuted, fontSize = 10.sp)
                                }
                                if (rep.status != "RESOLVED" && rep.id.isNotBlank()) {
                                    Button(
                                        onClick = { onResolveReport(rep.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Emerald),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Resolve", color = Color(0xFF042614), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Text("Live Moments (${moments.size})", color = AdminPalette.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
                itemsIndexed(moments, key = { idx, m -> m.id.ifBlank { "m_$idx" } }) { _, m ->
                    AdminPanelCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${m.authorName} · #${m.moodTag}", color = AdminPalette.Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(m.text, color = Color.White, fontSize = 13.sp)
                                Text("${m.likeCount} likes", color = AdminPalette.TextMuted, fontSize = 10.sp)
                            }
                            if (m.id.isNotBlank()) {
                                IconButton(onClick = { onDeleteMoment(m.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete moment", tint = AdminPalette.Rose)
                                }
                            }
                        }
                    }
                }
            }
            AdminSection.RANKING -> {
                itemsIndexed(users.sortedByDescending { it.coins }, key = { idx, u -> "rk_${u.id}_$idx" }) { idx, u ->
                    AdminTxRow("#${idx + 1} ${u.displayName} (ID ${u.displayId})", "${formatCompactNumber(u.coins)} Coins", AdminPalette.GoldBright, "LV.${u.safeLevel}")
                }
            }
            AdminSection.GAMES -> {
                item {
                    AdminPanelCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Active Party Games", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("• Lucky Wheel • Greedy Spin • Royal Dice • Hi-Lo Cards", color = AdminPalette.TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
            AdminSection.SECURITY, AdminSection.SETTINGS -> {
                item {
                    AdminPanelCard {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Security & System Configuration", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("• Single-Device Login Lock: ENABLED", color = AdminPalette.Emerald, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("• Session Duration: 365 Days (1 Year)", color = AdminPalette.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("• Owner Panel ID: 100001 (Reserved) · Users start at 100002", color = AdminPalette.Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("• Active Admin Account: ${currentProfile?.displayName ?: "Super Admin"}", color = AdminPalette.TextSecondary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(onClick = onOpenVip, colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Purple), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Text("Manage VIP / SVIP Privileges", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Button(onClick = onOpenRankFrames, colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.GoldDeep), modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_open_rank_frames")) {
                                Text("Top 1 / 2 / 3 Room Rank Frames (Upload / Override)", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            AdminSection.PERMISSIONS -> {
                adminIdPermissionsItems(
                    members = managerMembers,
                    searchQuery = permSearchQuery,
                    onSearchChange = onPermSearchChange,
                    selectedMemberId = selectedPermMemberId,
                    onSelectMember = onSelectPermMember,
                    onUpdatePermissions = onUpdateMemberPermissions,
                    onReplaceIdentity = onReplaceMemberIdentity,
                    onDeleteMember = onDeleteManagerMember,
                    onRemoveMemberAndTransfer = onRemoveMemberAndTransfer,
                    onAssignRoleToIdentity = onAssignRoleToIdentity,
                )
            }
            AdminSection.TARGETS -> {
                adminTargetPolicyItems(
                    policy = managementPolicy,
                    onSavePolicy = onSaveManagementPolicy,
                )
            }
            AdminSection.DASHBOARD -> Unit
        }
    }
}

@Composable
private fun CoinDealerEditorDialog(
    initial: ResellerListing?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String,
        name: String,
        region: String,
        countryFlag: String,
        whatsappNumber: String,
        upiId: String,
        currencies: String,
        paymentMethods: List<String>,
        ordersLast3Days: Long,
        totalSoldLabel: String,
        welcomeMessage: String,
        rateNote: String,
        dealerCode: String,
        isOfficial: Boolean,
    ) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var region by remember { mutableStateOf(initial?.region.orEmpty().ifBlank { "India" }) }
    var flag by remember { mutableStateOf(initial?.countryFlag.orEmpty().ifBlank { "🇮🇳" }) }
    var wa by remember { mutableStateOf(initial?.effectiveWhatsApp.orEmpty()) }
    var upi by remember { mutableStateOf(initial?.upiId.orEmpty()) }
    var currencies by remember { mutableStateOf(initial?.currencies.orEmpty().ifBlank { "INR, USDT" }) }
    var ordersText by remember { mutableStateOf((initial?.ordersLast3Days ?: 0L).toString()) }
    var soldLabel by remember { mutableStateOf(initial?.totalSoldLabel.orEmpty().ifBlank { "100M+ coins" }) }
    var welcome by remember {
        mutableStateOf(
            initial?.welcomeMessage.orEmpty().ifBlank { "Welcome to my coin shop! Send payment screenshot or tap Offline Top-Up below." }
        )
    }
    var rateNote by remember { mutableStateOf(initial?.rateNote.orEmpty()) }
    var dealerCode by remember { mutableStateOf(initial?.dealerCode.orEmpty()) }
    var isOfficial by remember { mutableStateOf(initial?.isOfficial ?: true) }
    val selectedMethods = remember {
        mutableStateListOf<String>().apply {
            addAll(initial?.paymentMethods?.ifEmpty { listOf("BANK", "UPI", "GPAY", "PHONEPE", "PAYTM", "USDT") }
                ?: listOf("BANK", "UPI", "GPAY", "PHONEPE", "PAYTM", "USDT"))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1038),
        title = {
            Text(
                if (initial == null) "Add Official Coin Dealer" else "Edit Coin Dealer",
                color = AdminPalette.GoldBright,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(value = name, onValueChange = { if (it.length <= 40) name = it }, label = { Text("Dealer Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = region, onValueChange = { if (it.length <= 40) region = it }, label = { Text("Region") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = flag, onValueChange = { if (it.length <= 8) flag = it }, label = { Text("Flag") }, singleLine = true, modifier = Modifier.width(76.dp))
                }
                OutlinedTextField(value = wa, onValueChange = { if (it.length <= 32) wa = it }, label = { Text("WhatsApp Number (+91...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = upi, onValueChange = { if (it.length <= 80) upi = it }, label = { Text("UPI ID (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = currencies, onValueChange = { if (it.length <= 40) currencies = it }, label = { Text("Currencies (e.g. INR, USDT)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Payment Methods", color = AdminPalette.Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                com.example.data.DealerPaymentMethodCatalog.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { (code, label) ->
                            val active = selectedMethods.contains(code)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) AdminPalette.Emerald else Color(0xFF2B1C54),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable {
                                        if (active) selectedMethods.remove(code) else selectedMethods.add(code)
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        color = if (active) Color(0xFF042614) else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ordersText,
                        onValueChange = { if (it.all(Char::isDigit) && it.length <= 6) ordersText = it },
                        label = { Text("Orders (3d)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(value = soldLabel, onValueChange = { if (it.length <= 40) soldLabel = it }, label = { Text("Total Sold") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = rateNote, onValueChange = { if (it.length <= 160) rateNote = it }, label = { Text("Rate Note (optional)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = welcome, onValueChange = { if (it.length <= 200) welcome = it }, label = { Text("Welcome Chat Message") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dealerCode, onValueChange = { if (it.length <= 16) dealerCode = it }, label = { Text("Code") }, singleLine = true, modifier = Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isOfficial) AdminPalette.GoldDeep else Color(0xFF2B1C54),
                        modifier = Modifier.height(48.dp).clickable { isOfficial = !isOfficial }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(if (isOfficial) "Official ✓" else "Partner", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial?.id.orEmpty(),
                        name.trim(),
                        region.trim(),
                        flag.trim(),
                        wa.trim(),
                        upi.trim(),
                        currencies.trim(),
                        selectedMethods.toList(),
                        ordersText.toLongOrNull() ?: 0L,
                        soldLabel.trim(),
                        welcome.trim(),
                        rateNote.trim(),
                        dealerCode.trim(),
                        isOfficial
                    )
                },
                enabled = name.trim().length >= 2 && wa.trim().length >= 6,
                colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Emerald),
                modifier = Modifier.testTag("admin_dealer_save_btn")
            ) {
                Text("Save Dealer", color = Color(0xFF042614), fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.White) }
        }
    )
}

