package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ManagementHierarchy
import com.example.data.ManagementPolicyConfig
import com.example.data.ManagementWithdrawalRequest
import com.example.data.ManagerMember
import com.example.data.ManagerRole
import com.example.data.PartyRoom
import com.example.data.RoleMetrics
import com.example.data.UserProfile
import com.example.data.collectSubtree
import com.example.data.computeAgencyMetrics
import com.example.data.computeHostMetrics
import com.example.data.computeRoleMetrics
import com.example.data.directChildrenOf
import com.example.data.formatIndianNumber
import com.example.data.formatUsdExact
import com.example.data.formatUsdWhole
import com.example.ui.components.GoldenCrownGraphic
import com.example.ui.components.formatCompactNumber
import com.example.ui.state.UiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ManagerTab(val label: String, val icon: ImageVector) {
    HOME("HOME", Icons.Rounded.Home),
    CREATE("बनाएं", Icons.Rounded.AddCircle),
    TARGET("Target", Icons.Rounded.TrackChanges),
    WITHDRAW("Withdraw", Icons.Rounded.AccountBalanceWallet),
    POLICY("Policy", Icons.Rounded.MenuBook),
}

private fun roleColor(role: ManagerRole): Color = when (role) {
    ManagerRole.OFFICIAL -> Color(0xFFFFD700)
    ManagerRole.MANAGER -> Color(0xFFFFC107)
    ManagerRole.SUPER_ADMIN -> Color(0xFF9C27B0)
    ManagerRole.ADMIN -> Color(0xFFFF8F00)
    ManagerRole.BD -> Color(0xFF2196F3)
    ManagerRole.AGENCY -> Color(0xFF00C853)
    ManagerRole.HOST -> Color(0xFFFF5722)
}

private fun roleIcon(role: ManagerRole): ImageVector = when (role) {
    ManagerRole.OFFICIAL -> Icons.Rounded.WorkspacePremium
    ManagerRole.MANAGER -> Icons.Rounded.WorkspacePremium
    ManagerRole.SUPER_ADMIN -> Icons.Rounded.AdminPanelSettings
    ManagerRole.ADMIN -> Icons.Rounded.Shield
    ManagerRole.BD -> Icons.Rounded.ManageAccounts
    ManagerRole.AGENCY -> Icons.Rounded.Storefront
    ManagerRole.HOST -> Icons.Rounded.Mic
}

private fun allowedRolesForNode(node: ManagerMember, isOwnerRoot: Boolean): List<ManagerRole> {
    val base = ManagementHierarchy.allowedRolesToCreate(node.safeRole)
    if (isOwnerRoot || node.safeRole == ManagerRole.OFFICIAL) return base
    return base.filter { target ->
        when (target) {
            ManagerRole.ADMIN -> node.canCreateAdmin
            ManagerRole.BD -> node.canCreateBd
            ManagerRole.AGENCY -> node.canCreateAgency
            else -> true
        }
    }
}

@Composable
fun ManagerPanelScreen(
    currentProfile: UserProfile?,
    leaderboardState: UiState<List<UserProfile>>,
    roomsState: UiState<List<PartyRoom>>,
    membersState: UiState<List<ManagerMember>>,
    isBusy: Boolean,
    onCreateMember: (name: String, role: ManagerRole, region: String, targetCoins: Long, onDone: () -> Unit) -> Unit,
    onToggleActive: (memberId: String, active: Boolean) -> Unit,
    onDeleteMember: (memberId: String) -> Unit,
    onPromoteUser: (user: UserProfile, role: ManagerRole, region: String, targetCoins: Long, onDone: () -> Unit) -> Unit = { _, _, _, _, _ -> },
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isOwnerAdmin: Boolean = false,
    policy: ManagementPolicyConfig = ManagementPolicyConfig(),
    managementWithdrawals: List<ManagementWithdrawalRequest> = emptyList(),
    onCreateHierarchyMember: (
        creatorRole: ManagerRole,
        parentId: String,
        targetRole: ManagerRole,
        memberCode: String,
        name: String,
        region: String,
        targetCoins: Long,
        linkedUserId: String,
        onDone: () -> Unit,
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onGiftHostCoins: (hostId: String, coins: Long, onDone: () -> Unit) -> Unit = { _, _, _ -> },
    onRequestWithdrawal: (member: ManagerMember, diamonds: Long, available: Long, onDone: () -> Unit) -> Unit = { _, _, _, _ -> },
    onSettle10Days: (memberId: String, bonusDiamonds: Long) -> Unit = { _, _ -> },
    onResetMonthlyCoins: (memberId: String) -> Unit = {},
    onRemoveMemberAndTransfer: (memberId: String, memberName: String, onDone: () -> Unit) -> Unit = { id, _, done ->
        onDeleteMember(id)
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
    onSendManagerNotice: (title: String, body: String, targetCountry: String, onDone: () -> Unit) -> Unit = { _, _, _, _ -> },
) {
    var activeTab by remember { mutableStateOf(ManagerTab.HOME) }
    var drillStack by remember { mutableStateOf<List<ManagerMember>>(emptyList()) }
    var activePerspectiveId by remember { mutableStateOf<String?>(null) }
    var showSwitcherMenu by remember { mutableStateOf(false) }
    var showMultiRoleDialog by remember { mutableStateOf(false) }
    var memberPendingRemove by remember { mutableStateOf<ManagerMember?>(null) }
    var preselectedCreateRole by remember { mutableStateOf<ManagerRole?>(null) }
    var promoteRoleTarget by remember { mutableStateOf<ManagerRole?>(null) }
    var showCountryNoticeDialog by remember { mutableStateOf(false) }

    val users = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val rawMembers = (membersState as? UiState.Success)?.data.orEmpty()
    val roomsCount = (roomsState as? UiState.Success)?.data?.size ?: 0

    // Top-most OFFICIAL Root (above Manager). Every removed member's team transfers directly here.
    val officialRoot = remember(currentProfile) {
        ManagerMember(
            id = ManagementHierarchy.OFFICIAL_ROOT_ID,
            ownerId = currentProfile?.userId.orEmpty(),
            linkedUserId = currentProfile?.userId.orEmpty(),
            memberCode = currentProfile?.displayId?.takeIf { it.isNotBlank() }?.let { "OFF$it" } ?: "OFFICIAL",
            name = currentProfile?.displayName?.ifBlank { "Official" } ?: "Official",
            role = ManagerRole.OFFICIAL.name,
            parentId = "",
            region = currentProfile?.country?.ifBlank { "India" } ?: "India",
            active = true,
        )
    }

    val normalizedMembers = remember(rawMembers, officialRoot, currentProfile?.userId) {
        val allIds = rawMembers.map { it.id }.toSet()
        val withNormalizedParents = rawMembers.map { m ->
            if (
                m.parentId.isBlank() ||
                m.parentId == ManagementHierarchy.OFFICIAL_ROOT_ID ||
                m.parentId == "root_manager" ||
                m.parentId == currentProfile?.userId ||
                m.parentId !in allIds
            ) {
                m.copy(parentId = officialRoot.id)
            } else m
        }
        listOf(officialRoot) + withNormalizedParents
    }

    // All role panels assigned to the current user's ID (for multi-role switching on the same ID)
    val myIdentityCode = remember(currentProfile) {
        currentProfile?.displayId?.takeIf { it.isNotBlank() } ?: "1000"
    }
    val myAssignedPanels = remember(normalizedMembers, currentProfile?.userId, myIdentityCode, isOwnerAdmin, officialRoot) {
        val uid = currentProfile?.userId.orEmpty()
        val matched = normalizedMembers.filter { m ->
            m.id != officialRoot.id && (
                (uid.isNotBlank() && m.linkedUserId == uid) ||
                    m.memberCode.equals(myIdentityCode, ignoreCase = true)
                )
        }.sortedBy { ManagementHierarchy.rankOf(it.safeRole) }
        if (isOwnerAdmin) listOf(officialRoot) + matched
        else if (matched.isNotEmpty()) matched
        else listOf(officialRoot)
    }

    // Active panel perspective
    val activeNode = remember(normalizedMembers, activePerspectiveId, isOwnerAdmin, myAssignedPanels, officialRoot) {
        when {
            !activePerspectiveId.isNullOrBlank() ->
                normalizedMembers.firstOrNull { it.id == activePerspectiveId } ?: myAssignedPanels.firstOrNull() ?: officialRoot
            isOwnerAdmin -> officialRoot
            else -> myAssignedPanels.firstOrNull() ?: officialRoot
        }
    }

    // All panels linked to the currently active node's ID (supports switching panels even when viewing another ID!)
    val activeIdentityPanels = remember(normalizedMembers, activeNode, officialRoot, isOwnerAdmin, myAssignedPanels) {
        if (activeNode.id == officialRoot.id) {
            myAssignedPanels
        } else {
            val panels = normalizedMembers.filter { m ->
                m.id != officialRoot.id && (
                    (activeNode.linkedUserId.isNotBlank() && m.linkedUserId == activeNode.linkedUserId) ||
                        (activeNode.memberCode.isNotBlank() && m.memberCode.equals(activeNode.memberCode, ignoreCase = true))
                    )
            }.sortedBy { ManagementHierarchy.rankOf(it.safeRole) }
            if (isOwnerAdmin) listOf(officialRoot) + panels else panels
        }
    }

    val activeRole = activeNode.safeRole
    val isViewingRoot = activeNode.id == officialRoot.id
    val allowedRoles = remember(activeNode, isViewingRoot, isOwnerAdmin) {
        allowedRolesForNode(activeNode, isOwnerAdmin && isViewingRoot)
    }
    val canManageMultiRoles = isOwnerAdmin || activeRole == ManagerRole.OFFICIAL || activeRole == ManagerRole.MANAGER
    val subtreeMembers = remember(activeNode.id, normalizedMembers) {
        collectSubtree(activeNode.id, normalizedMembers)
    }
    val directChildren = remember(activeNode.id, normalizedMembers) {
        directChildrenOf(activeNode.id, normalizedMembers)
    }
    val activeMetrics = remember(activeNode, normalizedMembers, policy) {
        computeRoleMetrics(activeNode, normalizedMembers, policy)
    }
    val activeAgencyMetrics = remember(activeNode, normalizedMembers, policy) {
        if (activeRole == ManagerRole.AGENCY) computeAgencyMetrics(activeNode, normalizedMembers, policy) else null
    }
    val activeHostMetrics = remember(activeNode, policy) {
        if (activeRole == ManagerRole.HOST) computeHostMetrics(activeNode, policy) else null
    }
    val activeAvailableDiamonds = when (activeRole) {
        ManagerRole.AGENCY -> activeAgencyMetrics?.availableDiamonds ?: 0L
        ManagerRole.HOST -> activeHostMetrics?.availableDiamonds ?: 0L
        else -> activeMetrics.availableDiamonds
    }

    val currentDrillMember = drillStack.lastOrNull()?.let { stale ->
        normalizedMembers.firstOrNull { it.id == stale.id } ?: stale
    }

    BackHandler {
        when {
            drillStack.isNotEmpty() -> drillStack = drillStack.dropLast(1)
            activeTab != ManagerTab.HOME -> activeTab = ManagerTab.HOME
            else -> onBack()
        }
    }

    val monthLabel = remember {
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
    }

    val parentIdForCreate = if (activeNode.id == ManagementHierarchy.OFFICIAL_ROOT_ID) {
        ManagementHierarchy.OFFICIAL_ROOT_ID
    } else activeNode.id

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050403))
    ) {
        com.example.ui.components.RoyalCastleBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Royal Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF280B5A), Color(0xFF4A148C), Color(0xFF280B5A))))
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                IconButton(
                    onClick = {
                        if (drillStack.isNotEmpty()) drillStack = drillStack.dropLast(1)
                        else onBack()
                    },
                    modifier = Modifier.testTag("manager_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GoldenCrownGraphic(modifier = Modifier.size(width = 22.dp, height = 14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AS Star Fire",
                            color = MgmtTheme.GoldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                    }
                    Text(
                        text = if (currentDrillMember != null) {
                            "${currentDrillMember.safeRole.label} · ${currentDrillMember.name}"
                        } else {
                            "${activeRole.label} Panel · ID ${activeNode.displayCode}"
                        },
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isOwnerAdmin) {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MgmtTheme.Gold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, MgmtTheme.Gold),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showSwitcherMenu = true }
                                .testTag("manager_role_switcher")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = activeRole.label.take(6),
                                    color = MgmtTheme.GoldBright,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Icon(
                                    Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Switch Test Login",
                                    tint = MgmtTheme.GoldBright,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showSwitcherMenu,
                            onDismissRequest = { showSwitcherMenu = false },
                            modifier = Modifier.background(Color(0xFF280D58))
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "👑 Official Root (${officialRoot.displayCode})",
                                        color = MgmtTheme.GoldBright,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                },
                                onClick = {
                                    activePerspectiveId = null
                                    drillStack = emptyList()
                                    showSwitcherMenu = false
                                }
                            )
                            rawMembers.forEach { m ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "${m.safeRole.label} · ${m.name} (${m.displayCode})",
                                            color = Color.White,
                                            fontSize = 12.sp
                                        )
                                    },
                                    onClick = {
                                        activePerspectiveId = m.id
                                        drillStack = emptyList()
                                        showSwitcherMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
                IconButton(
                    onClick = { showCountryNoticeDialog = true },
                    modifier = Modifier.testTag("manager_send_notice_button")
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Send Country Notice", tint = MgmtTheme.GoldBright)
                }
            }

            // Gold Accent Hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Brush.horizontalGradient(listOf(MgmtTheme.Gold, Color.White, MgmtTheme.Gold)))
            )

            if (showCountryNoticeDialog) {
                var selectedCountry by remember {
                    mutableStateOf(
                        com.example.data.ManagerNotificationCountries
                            .firstOrNull { it.first.equals(currentProfile?.country, ignoreCase = true) }?.first
                            ?: "GLOBAL"
                    )
                }
                var noticeTitle by remember { mutableStateOf("") }
                var noticeBody by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showCountryNoticeDialog = false },
                    containerColor = Color(0xFF1E0B42),
                    title = { Text("Send Country Manager Notice", color = MgmtTheme.GoldBright, fontWeight = FontWeight.ExtraBold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Only users in the selected country (or Global) receive this notice.", color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(com.example.data.ManagerNotificationCountries, key = { it.first }) { (key, label) ->
                                    val sel = selectedCountry == key
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (sel) MgmtTheme.Gold else Color(0xFF2B135C),
                                        border = BorderStroke(1.dp, if (sel) Color.White else MgmtTheme.Gold.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clickable { selectedCountry = key }
                                            .testTag("mgr_notice_country_${key.lowercase().replace(" ", "_")}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                            Text(
                                                text = "🌍 $label",
                                                color = if (sel) Color(0xFF1C0F00) else Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = noticeTitle,
                                onValueChange = { if (it.length <= 60) noticeTitle = it },
                                label = { Text("Title", color = MgmtTheme.GoldBright) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MgmtTheme.GoldBright,
                                    unfocusedBorderColor = MgmtTheme.Gold.copy(alpha = 0.4f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("mgr_notice_title_input")
                            )
                            OutlinedTextField(
                                value = noticeBody,
                                onValueChange = { if (it.length <= 240) noticeBody = it },
                                label = { Text("Message", color = MgmtTheme.GoldBright) },
                                maxLines = 3,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MgmtTheme.GoldBright,
                                    unfocusedBorderColor = MgmtTheme.Gold.copy(alpha = 0.4f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("mgr_notice_body_input")
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val t = noticeTitle.trim()
                                val b = noticeBody.trim()
                                if (t.isNotEmpty() && b.isNotEmpty()) {
                                    onSendManagerNotice(t, b, selectedCountry) {
                                        showCountryNoticeDialog = false
                                    }
                                } else {
                                    onShowMessage("Enter both title and message.")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MgmtTheme.Gold),
                            modifier = Modifier.height(48.dp).testTag("mgr_notice_send_button")
                        ) {
                            Text("Send Notice", color = Color(0xFF1C0F00), fontWeight = FontWeight.ExtraBold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCountryNoticeDialog = false }) {
                            Text("Cancel", color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                )
            }

            // Multi-Role Panel Switcher Strip (separate panels open directly on this ID!)
            if (activeIdentityPanels.size > 1 || canManageMultiRoles) {
                Surface(
                    color = Color(0xFF1A063D),
                    border = BorderStroke(0.8.dp, MgmtTheme.Gold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items(activeIdentityPanels, key = { "panel_${it.id}" }) { panel ->
                            val isSelected = panel.id == activeNode.id
                            val pRole = panel.safeRole
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) roleColor(pRole) else Color(0xFF2B1061),
                                border = BorderStroke(1.dp, roleColor(pRole)),
                                modifier = Modifier
                                    .clickable {
                                        activePerspectiveId = if (panel.id == officialRoot.id) null else panel.id
                                        drillStack = emptyList()
                                        activeTab = ManagerTab.HOME
                                    }
                                    .testTag("id_panel_switch_${pRole.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        roleIcon(pRole),
                                        contentDescription = null,
                                        tint = if (isSelected) MgmtTheme.InkDark else roleColor(pRole),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = pRole.label,
                                        color = if (isSelected) MgmtTheme.InkDark else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (canManageMultiRoles) {
                            item(key = "add_role_self_pill") {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MgmtTheme.Gold.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, MgmtTheme.Gold),
                                    modifier = Modifier
                                        .clickable { showMultiRoleDialog = true }
                                        .testTag("manager_multi_role_button")
                                ) {
                                    Text(
                                        text = "+ इस ID पर Post लगाएं",
                                        color = MgmtTheme.GoldBright,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (currentDrillMember != null) {
                    val canManageChild = isOwnerAdmin ||
                        ManagementHierarchy.rankOf(currentDrillMember.safeRole) > ManagementHierarchy.rankOf(activeRole)
                    MemberDrillDownView(
                        member = currentDrillMember,
                        allMembers = normalizedMembers,
                        policy = policy,
                        isBusy = isBusy,
                        canManage = canManageChild,
                        onBack = { drillStack = drillStack.dropLast(1) },
                        onSelectChild = { child -> drillStack = drillStack + child },
                        onGiftHostCoins = onGiftHostCoins,
                        onRequestWithdrawal = onRequestWithdrawal,
                        onSettle10Days = onSettle10Days,
                        onDeleteMember = { delId ->
                            val target = normalizedMembers.firstOrNull { it.id == delId }
                            if (target != null && target.id != officialRoot.id) {
                                memberPendingRemove = target
                            }
                        }
                    )
                } else {
                    when (activeTab) {
                        ManagerTab.HOME -> ManagerHomeView(
                            activeNode = activeNode,
                            monthLabel = monthLabel,
                            policy = policy,
                            metrics = activeMetrics,
                            allowedRoles = allowedRoles,
                            subtreeMembers = subtreeMembers,
                            directChildren = directChildren,
                            allMembers = normalizedMembers,
                            isOwnerAdmin = isOwnerAdmin,
                            isBusy = isBusy,
                            activeAvailableDiamonds = activeAvailableDiamonds,
                            onOpenMember = { drillStack = drillStack + it },
                            onQuickCreate = { target ->
                                preselectedCreateRole = target
                                activeTab = ManagerTab.CREATE
                            },
                            onOpenPromote = {
                                if (allowedRoles.isNotEmpty()) {
                                    promoteRoleTarget = allowedRoles.first()
                                } else {
                                    onShowMessage("Host किसी भी नीचे की पोस्ट को नहीं बना सकता।")
                                }
                            },
                            onToggleActive = onToggleActive,
                            onDeleteMember = { delId ->
                                val target = normalizedMembers.firstOrNull { it.id == delId }
                                if (target != null && target.id != officialRoot.id) {
                                    memberPendingRemove = target
                                }
                            },
                            onRequestWithdrawal = { amt, done ->
                                onRequestWithdrawal(activeNode, amt, activeAvailableDiamonds, done)
                            },
                            onResetMonth = {
                                if (activeNode.id != ManagementHierarchy.OFFICIAL_ROOT_ID) onResetMonthlyCoins(activeNode.id)
                                else onShowMessage("Monthly reset kisi real member par apply hota hai.")
                            },
                            onGiftSelfOrHost = { amt, done ->
                                onGiftHostCoins(activeNode.id, amt, done)
                            },
                            onSettleSelf10Days = {
                                val bonus = when (activeRole) {
                                    ManagerRole.AGENCY -> activeAgencyMetrics?.upcomingBonusDiamonds ?: 0L
                                    ManagerRole.HOST -> activeHostMetrics?.upcomingBonusDiamonds ?: 0L
                                    else -> 0L
                                }
                                onSettle10Days(activeNode.id, bonus)
                            },
                        )

                        ManagerTab.CREATE -> ManagerCreateMemberView(
                            activeNode = activeNode,
                            allowedRoles = allowedRoles,
                            initialRole = preselectedCreateRole,
                            isBusy = isBusy,
                            onCreate = { targetRole, code, name, region, targetCoins, onDone ->
                                val cleanName = name.trim()
                                val cleanCode = code.trim()
                                onCreateHierarchyMember(
                                    activeRole,
                                    parentIdForCreate,
                                    targetRole,
                                    cleanCode,
                                    cleanName,
                                    region.trim().ifBlank { "India" },
                                    targetCoins,
                                    "",
                                    onDone
                                )
                            },
                            onOpenPromote = {
                                if (allowedRoles.isNotEmpty()) promoteRoleTarget = allowedRoles.first()
                            }
                        )

                        ManagerTab.TARGET -> ManagerTargetPolicyView(
                            activeNode = activeNode,
                            allMembers = normalizedMembers,
                            policy = policy,
                            metrics = activeMetrics,
                            onOpenMember = { drillStack = drillStack + it }
                        )

                        ManagerTab.WITHDRAW -> ManagerWithdrawView(
                            activeNode = activeNode,
                            availableDiamonds = activeAvailableDiamonds,
                            policy = policy,
                            withdrawals = managementWithdrawals.filter {
                                isOwnerAdmin || it.memberId == activeNode.id || it.ownerId == currentProfile?.userId
                            },
                            isBusy = isBusy,
                            onRequestWithdrawal = { amt, done ->
                                onRequestWithdrawal(activeNode, amt, activeAvailableDiamonds, done)
                            }
                        )

                        ManagerTab.POLICY -> ManagerGuideView(policy = policy)
                    }
                }
            }

            // Bottom Navigation: Exact 5 Tabs (HOME, बनाएं, Target, Withdraw, Policy)
            Surface(
                color = Color(0xFF1F084A),
                border = BorderStroke(1.2.dp, MgmtTheme.Gold.copy(alpha = 0.75f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    ManagerTab.entries.forEach { tab ->
                        val selected = drillStack.isEmpty() && activeTab == tab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) Brush.horizontalGradient(listOf(MgmtTheme.GoldBannerStart, MgmtTheme.GoldBannerEnd))
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable {
                                    drillStack = emptyList()
                                    activeTab = tab
                                }
                                .testTag("manager_tab_${tab.name.lowercase()}"),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) MgmtTheme.InkDark else MgmtTheme.GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = tab.label,
                                color = if (selected) MgmtTheme.InkDark else Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    // Promote Existing App User Dialog (strictly limited to allowed lower roles)
    promoteRoleTarget?.let { initialRole ->
        val safeInitial = if (initialRole in allowedRoles) initialRole else allowedRoles.firstOrNull()
        if (safeInitial == null) {
            promoteRoleTarget = null
        } else {
            var selectedRole by remember(safeInitial) { mutableStateOf(safeInitial) }
            var search by remember { mutableStateOf("") }
            var region by remember { mutableStateOf("India") }
            var targetCoinsText by remember { mutableStateOf("100000") }
            val filteredUsers = remember(users, search) {
                val q = search.trim().lowercase()
                if (q.isEmpty()) users
                else users.filter {
                    it.displayName.lowercase().contains(q) ||
                        it.displayId.lowercase().contains(q) ||
                        it.userId.lowercase().contains(q)
                }
            }
            AlertDialog(
                onDismissRequest = { promoteRoleTarget = null },
                containerColor = MgmtTheme.CardBg,
                title = {
                    Text("Live User Promote करें", color = MgmtTheme.GoldBright, fontWeight = FontWeight.ExtraBold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "सिर्फ आपके पद (${activeRole.label}) से नीचे के पद चुने जा सकते हैं:",
                            color = MgmtTheme.TextMuted,
                            fontSize = 11.sp
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allowedRoles) { role ->
                                val sel = selectedRole == role
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) MgmtTheme.Gold else MgmtTheme.CardBgAlt,
                                    border = BorderStroke(1.dp, MgmtTheme.Gold.copy(alpha = 0.6f)),
                                    modifier = Modifier.clickable { selectedRole = role }
                                ) {
                                    Text(
                                        text = role.label,
                                        color = if (sel) MgmtTheme.InkDark else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            label = { Text("User नाम या ID खोजें", color = MgmtTheme.TextMuted) },
                            singleLine = true,
                            colors = mgmtTextFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("manager_promote_search_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = region,
                                onValueChange = { if (it.length <= 40) region = it },
                                label = { Text("Region", color = MgmtTheme.TextMuted) },
                                singleLine = true,
                                colors = mgmtTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = targetCoinsText,
                                onValueChange = { targetCoinsText = it.filter { c -> c.isDigit() }.take(8) },
                                label = { Text("Target", color = MgmtTheme.TextMuted) },
                                singleLine = true,
                                colors = mgmtTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (filteredUsers.isEmpty()) {
                            Text("कोई user नहीं मिला।", color = MgmtTheme.TextMuted, fontSize = 12.sp)
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth().height(200.dp)
                            ) {
                                items(filteredUsers.take(30), key = { it.id.ifBlank { it.userId } }) { u ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MgmtTheme.CardBgAlt,
                                        border = BorderStroke(1.dp, MgmtTheme.Gold.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(u.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("ID: ${u.displayId} • ${formatCompactNumber(u.coins)}c", color = MgmtTheme.GoldBright, fontSize = 10.sp)
                                            }
                                            Button(
                                                onClick = {
                                                    val coins = (targetCoinsText.toLongOrNull() ?: 100_000L).coerceIn(0L, 100_000_000L)
                                                    onCreateHierarchyMember(
                                                        activeRole,
                                                        parentIdForCreate,
                                                        selectedRole,
                                                        u.displayId,
                                                        u.displayName,
                                                        region.trim().ifBlank { "India" },
                                                        coins,
                                                        u.userId.ifBlank { u.id }
                                                    ) {
                                                        promoteRoleTarget = null
                                                    }
                                                },
                                                enabled = !isBusy,
                                                colors = ButtonDefaults.buttonColors(containerColor = MgmtTheme.Gold),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("Assign", color = MgmtTheme.InkDark, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { promoteRoleTarget = null }) {
                        Text("Close", color = Color.White)
                    }
                }
            )
        }
    }

    // Multi-Role Post Manager Dialog (assign/remove separate panels on the SAME ID!)
    if (showMultiRoleDialog) {
        val targetCode = if (activeNode.id == officialRoot.id) myIdentityCode else activeNode.displayCode
        val targetName = if (activeNode.id == officialRoot.id) (currentProfile?.displayName?.ifBlank { "Official" } ?: "Official") else activeNode.name
        val targetUid = if (activeNode.id == officialRoot.id) currentProfile?.userId.orEmpty() else activeNode.linkedUserId
        val targetRegion = activeNode.region.ifBlank { "India" }
        val assignableRoles = remember {
            listOf(
                ManagerRole.MANAGER,
                ManagerRole.SUPER_ADMIN,
                ManagerRole.ADMIN,
                ManagerRole.BD,
                ManagerRole.AGENCY,
                ManagerRole.HOST,
            )
        }
        AlertDialog(
            onDismissRequest = { showMultiRoleDialog = false },
            containerColor = MgmtTheme.CardBg,
            title = {
                Text("इस ID पर Post / Panels मैनेज करें", color = MgmtTheme.GoldBright, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "$targetName · ID: $targetCode\nहर लगाए गए role का अलग पैनल इसी ID पर ऊपर खुलेगा (जैसे Agency में सिर्फ Host जुड़ेगा)।",
                        color = MgmtTheme.TextMuted,
                        fontSize = 11.sp
                    )
                    assignableRoles.forEach { role ->
                        val existing = activeIdentityPanels.firstOrNull { it.id != officialRoot.id && it.safeRole == role }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MgmtTheme.CardBgAlt,
                            border = BorderStroke(1.dp, roleColor(role).copy(alpha = if (existing != null) 1f else 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(roleIcon(role), contentDescription = null, tint = roleColor(role), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(role.label, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                        Text(
                                            if (existing != null) "पैनल चालू है ✓" else "नहीं लगा है",
                                            color = if (existing != null) MgmtTheme.Emerald else MgmtTheme.TextMuted,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                                if (existing != null) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = {
                                            activePerspectiveId = existing.id
                                            drillStack = emptyList()
                                            showMultiRoleDialog = false
                                        }) {
                                            Text("Open", color = MgmtTheme.GoldBright, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                        TextButton(onClick = {
                                            showMultiRoleDialog = false
                                            memberPendingRemove = existing
                                        }) {
                                            Text("हटाएं", color = MgmtTheme.Coral, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            onAssignRoleToIdentity(
                                                targetCode,
                                                targetName,
                                                targetUid,
                                                role,
                                                targetRegion,
                                                100_000L,
                                                ManagementHierarchy.OFFICIAL_ROOT_ID,
                                            ) {}
                                        },
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = roleColor(role)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("+ लगाएं", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMultiRoleDialog = false }) {
                    Text("Close", color = Color.White)
                }
            }
        )
    }

    // Remove Member Confirmation Dialog (transfers entire team directly under OFFICIAL!)
    memberPendingRemove?.let { target ->
        val directCount = directChildrenOf(target.id, normalizedMembers).size
        val totalSubtree = collectSubtree(target.id, normalizedMembers).size
        AlertDialog(
            onDismissRequest = { memberPendingRemove = null },
            containerColor = MgmtTheme.CardBg,
            title = {
                Text("${target.safeRole.label} को हटाएं?", color = MgmtTheme.Coral, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Text(
                    text = if (directCount > 0) {
                        "${target.name} (ID ${target.displayCode}) को हटाने पर इसके नीचे की पूरी टीम ($directCount Direct / $totalSubtree Total) सीधे Official के अंडर में ट्रांसफर हो जाएगी।"
                    } else {
                        "${target.name} (ID ${target.displayCode}) को पैनल से हटाना चाहते हैं?"
                    },
                    color = Color.White,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val removing = target
                        onRemoveMemberAndTransfer(removing.id, removing.name) {
                            memberPendingRemove = null
                            if (activePerspectiveId == removing.id) activePerspectiveId = null
                            if (currentDrillMember?.id == removing.id) drillStack = drillStack.dropLast(1)
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = MgmtTheme.Coral),
                    modifier = Modifier.height(48.dp).testTag("confirm_remove_transfer_button")
                ) {
                    Text("हाँ, हटाएं (Team → Official)", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { memberPendingRemove = null }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun ManagerHomeView(
    activeNode: ManagerMember,
    monthLabel: String,
    policy: ManagementPolicyConfig,
    metrics: RoleMetrics,
    allowedRoles: List<ManagerRole>,
    subtreeMembers: List<ManagerMember>,
    directChildren: List<ManagerMember>,
    allMembers: List<ManagerMember>,
    isOwnerAdmin: Boolean,
    isBusy: Boolean,
    activeAvailableDiamonds: Long,
    onOpenMember: (ManagerMember) -> Unit,
    onQuickCreate: (ManagerRole) -> Unit,
    onOpenPromote: () -> Unit,
    onToggleActive: (String, Boolean) -> Unit,
    onDeleteMember: (String) -> Unit,
    onRequestWithdrawal: (Long, () -> Unit) -> Unit,
    onResetMonth: () -> Unit,
    onGiftSelfOrHost: (Long, () -> Unit) -> Unit,
    onSettleSelf10Days: () -> Unit,
) {
    val activeRole = activeNode.safeRole
    val viewableRoles = remember(activeRole) {
        ManagerRole.entries.filter { ManagementHierarchy.canViewRole(activeRole, it) }
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Hero Month Progress Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.6.dp, MgmtTheme.Gold),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(MgmtTheme.HeroGrad))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "👑 ${activeRole.label} · ${activeNode.name}",
                                color = MgmtTheme.GoldBright,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "ID: ${activeNode.displayCode} · Month $monthLabel",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                        when (activeRole) {
                            ManagerRole.OFFICIAL -> {
                                Surface(shape = RoundedCornerShape(50), color = MgmtTheme.Gold) {
                                    Text(
                                        text = "TOP ROOT · OFFICIAL",
                                        color = MgmtTheme.InkDark,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            ManagerRole.HOST, ManagerRole.AGENCY -> {
                                Surface(shape = RoundedCornerShape(50), color = MgmtTheme.Gold) {
                                    Text(
                                        text = "10-Day Cycle",
                                        color = MgmtTheme.InkDark,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            else -> {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (metrics.totalUsd >= metrics.baseTargetUsd) MgmtTheme.Emerald else Color(0xFF3E1C7A)
                                ) {
                                    Text(
                                        text = if (metrics.totalUsd >= metrics.baseTargetUsd) "✅ Target पूरा" else "${metrics.progressPercent}%",
                                        color = if (metrics.totalUsd >= metrics.baseTargetUsd) Color(0xFF042614) else MgmtTheme.GoldBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    when (activeRole) {
                        ManagerRole.OFFICIAL -> {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                HeroMiniStat("कुल Team", "${subtreeMembers.size}", MgmtTheme.GoldBright)
                                HeroMiniStat("Direct Official", "${directChildren.size}", Color.White)
                                HeroMiniStat("Total USD", formatUsdWhole(metrics.totalUsd), MgmtTheme.Emerald)
                            }
                            Text(
                                text = "हटाए गए किसी भी सदस्य की नीचे की टीम सीधे Official के अंडर में ट्रांसफर होती है। ऊपर से किसी भी ID के अलग-अलग Role Panels खोल सकते हैं।",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 10.sp
                            )
                        }
                        ManagerRole.AGENCY -> {
                            val am = computeAgencyMetrics(activeNode, allMembers, policy)
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                HeroMiniStat("Level", "${am.level}/40", MgmtTheme.GoldBright)
                                HeroMiniStat("Coins", formatIndianNumber(am.totalCoins), Color.White)
                                HeroMiniStat("कुल 💎", formatIndianNumber(am.totalDiamonds), MgmtTheme.Cyan)
                            }
                        }
                        ManagerRole.HOST -> {
                            val hm = computeHostMetrics(activeNode, policy)
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                HeroMiniStat("10-Day Coins", formatIndianNumber(hm.cycle10Coins), MgmtTheme.GoldBright)
                                HeroMiniStat("200% Bonus", formatIndianNumber(hm.upcomingBonusDiamonds), MgmtTheme.Emerald)
                                HeroMiniStat("कुल 💎", formatIndianNumber(hm.totalDiamonds), MgmtTheme.Cyan)
                            }
                        }
                        else -> {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                HeroMiniStat("काम (USD)", formatUsdWhole(metrics.totalUsd), MgmtTheme.GoldBright)
                                HeroMiniStat("Target", formatUsdWhole(metrics.baseTargetUsd.toDouble()), Color.White)
                                HeroMiniStat("Commission", formatUsdWhole(metrics.commissionUsd.toDouble()), MgmtTheme.Emerald)
                            }
                            LinearProgressIndicator(
                                progress = { (metrics.progressPercent / 100f).coerceIn(0f, 1f) },
                                color = MgmtTheme.GoldBright,
                                trackColor = Color.Black.copy(alpha = 0.35f),
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                            )
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Coins: ${formatIndianNumber(metrics.totalMonthlyCoins)}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "💎 ${formatIndianNumber(metrics.commissionDiamonds)}",
                                    color = MgmtTheme.Cyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Role Count Cards (strictly lower roles in viewer's subtree)
        if (viewableRoles.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(viewableRoles) { r ->
                        val count = subtreeMembers.count { it.safeRole == r }
                        val canCreateThis = r in allowedRoles
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MgmtTheme.CardBg,
                            border = BorderStroke(1.2.dp, roleColor(r).copy(alpha = 0.85f)),
                            modifier = Modifier
                                .width(104.dp)
                                .then(
                                    if (canCreateThis) Modifier.clickable { onQuickCreate(r) } else Modifier
                                )
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Icon(roleIcon(r), contentDescription = r.label, tint = roleColor(r), modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("$count", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                Text(r.label, color = MgmtTheme.TextMuted, fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 3. Interactive Hierarchy Tree Overview
        if (viewableRoles.isNotEmpty()) {
            item {
                MgmtGoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MgmtGoldStripHeader("👑 Network Hierarchy Tree")
                        Text(
                            text = "नियम: बराबर या ऊपर की पोस्ट नहीं बना सकते · हर पद सिर्फ अपने नीचे का data देखता है",
                            color = MgmtTheme.TextMuted,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF4A148C),
                            border = BorderStroke(1.5.dp, MgmtTheme.Gold),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "👑 ${activeRole.label} (${subtreeMembers.size} Team)",
                                color = MgmtTheme.GoldBright,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            viewableRoles.forEach { r ->
                                val count = subtreeMembers.count { it.safeRole == r }
                                val canCreateThis = r in allowedRoles
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MgmtTheme.CardBgAlt,
                                    border = BorderStroke(1.dp, roleColor(r)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .then(
                                            if (canCreateThis) Modifier.clickable { onQuickCreate(r) } else Modifier
                                        )
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                                    ) {
                                        Text(
                                            text = if (r == ManagerRole.SUPER_ADMIN) "SA" else r.label,
                                            color = roleColor(r),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                        Text("$count", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Performance Overview
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.BarChart, contentDescription = null, tint = MgmtTheme.GoldBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Performance Overview", color = MgmtTheme.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                        if (isOwnerAdmin && activeNode.id != ManagementHierarchy.OFFICIAL_ROOT_ID) {
                            TextButton(onClick = onResetMonth, enabled = !isBusy) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Reset month", tint = MgmtTheme.Coral, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Month Reset", color = MgmtTheme.Coral, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        PerfPill("Coins", formatCompactNumber(metrics.totalMonthlyCoins), Color.White, Modifier.weight(1f))
                        PerfPill("USD", formatUsdWhole(metrics.totalUsd), MgmtTheme.GoldBright, Modifier.weight(1f))
                        PerfPill("Comm", formatUsdWhole(metrics.commissionUsd.toDouble()), MgmtTheme.Emerald, Modifier.weight(1f))
                        PerfPill("Rate", "${metrics.commissionPct}%", MgmtTheme.Cyan, Modifier.weight(1f))
                    }
                }
            }
        }

        // 5. Quick Actions (STRICTLY allowed lower roles only — zero buttons for equal/higher!)
        if (allowedRoles.isNotEmpty()) {
            item {
                MgmtGoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MgmtGoldStripHeader("⚡ Quick Actions (${activeRole.label})")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(allowedRoles) { targetRole ->
                                Button(
                                    onClick = { onQuickCreate(targetRole) },
                                    colors = ButtonDefaults.buttonColors(containerColor = roleColor(targetRole)),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier.height(48.dp).testTag("quick_create_${targetRole.name.lowercase()}")
                                ) {
                                    Icon(roleIcon(targetRole), contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("+ ${targetRole.label}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                }
                            }
                        }
                        Button(
                            onClick = onOpenPromote,
                            colors = ButtonDefaults.buttonColors(containerColor = MgmtTheme.Gold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("manager_promote_user_button")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = MgmtTheme.InkDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ Live User Promote करें", color = MgmtTheme.InkDark, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        } else if (activeRole == ManagerRole.HOST) {
            item {
                var giftInput by remember { mutableStateOf("") }
                MgmtGoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MgmtGoldStripHeader("🎤 Host Tools (10-Day Cycle)")
                        Text(
                            text = "Host किसी को नहीं बना सकता। Gift coins पर 100% तुरंत + 11वें दिन 200% बोनस (= कुल 300%)।",
                            color = MgmtTheme.TextMuted,
                            fontSize = 11.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = giftInput,
                                onValueChange = { giftInput = it.filter { c -> c.isDigit() }.take(10) },
                                label = { Text("Add gift coins", color = MgmtTheme.TextMuted) },
                                singleLine = true,
                                colors = mgmtTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val c = giftInput.toLongOrNull() ?: 0L
                                    if (c > 0L) onGiftSelfOrHost(c) { giftInput = "" }
                                },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = MgmtTheme.Gold),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Text("Add", color = MgmtTheme.InkDark, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        if (isOwnerAdmin) {
                            Button(
                                onClick = onSettleSelf10Days,
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E17EB)),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("10-Day Cycle Settle", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 6. My Team List (tap any card to drill down)
        if (viewableRoles.isNotEmpty()) {
            item {
                MgmtGoldCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MgmtGoldStripHeader("👥 मेरी Team (${directChildren.size} Direct · ${subtreeMembers.size} Total)")
                        if (directChildren.isEmpty()) {
                            Text(
                                text = "अभी इस टीम में कोई सदस्य नहीं है। 'बनाएं' tab से नया सदस्य जोड़ें।",
                                color = MgmtTheme.TextMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            )
                        } else {
                            directChildren.forEach { child ->
                                val cMetrics = computeRoleMetrics(child, allMembers, policy)
                                val cSubSize = collectSubtree(child.id, allMembers).size
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MgmtTheme.CardBgAlt,
                                    border = BorderStroke(1.dp, roleColor(child.safeRole).copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenMember(child) }
                                        .testTag("team_member_card_${child.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(roleColor(child.safeRole).copy(alpha = 0.22f))
                                                .border(1.dp, roleColor(child.safeRole), CircleShape)
                                        ) {
                                            Icon(roleIcon(child.safeRole), contentDescription = null, tint = roleColor(child.safeRole), modifier = Modifier.size(20.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "${child.name}",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Surface(shape = RoundedCornerShape(6.dp), color = roleColor(child.safeRole)) {
                                                    Text(
                                                        child.safeRole.label,
                                                        color = Color.White,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "ID ${child.displayCode} · Team $cSubSize · ${formatUsdWhole(cMetrics.totalUsd)}",
                                                color = MgmtTheme.GoldBright,
                                                fontSize = 10.sp
                                            )
                                            if (child.banned) {
                                                Text("🚫 BANNED", color = MgmtTheme.Coral, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (isOwnerAdmin) {
                                                Switch(
                                                    checked = child.active,
                                                    onCheckedChange = { onToggleActive(child.id, it) },
                                                    colors = SwitchDefaults.colors(
                                                        checkedThumbColor = MgmtTheme.InkDark,
                                                        checkedTrackColor = MgmtTheme.Emerald
                                                    )
                                                )
                                                IconButton(onClick = { onDeleteMember(child.id) }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = MgmtTheme.Coral, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "View details", tint = MgmtTheme.GoldBright)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. Withdraw Box directly on Home
        item {
            MgmtWithdrawBox(
                availableDiamonds = activeAvailableDiamonds,
                diamondRatePerUsd = policy.diamondRatePerUsd,
                isBusy = isBusy,
                onWithdraw = onRequestWithdrawal
            )
        }

        // 8. Active Manager Info Card
        item {
            MgmtGoldCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Active Panel Identity", color = MgmtTheme.TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("${activeNode.name} (${activeRole.label})", color = MgmtTheme.GoldBright, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        Text("ID: ${activeNode.displayCode} · ${activeNode.region}", color = Color.White, fontSize = 11.sp)
                    }
                    val permsCount = listOf(
                        activeNode.canBanId,
                        activeNode.canManageFrame,
                        activeNode.canManageTag,
                        activeNode.canManageBadge,
                        activeNode.canManageSpecialId,
                        activeNode.canManageVip,
                        activeNode.canUploadBanner,
                    ).count { it }
                    Surface(shape = RoundedCornerShape(12.dp), color = MgmtTheme.Gold) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text("Perms", color = MgmtTheme.InkDark, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(if (isOwnerAdmin && activeNode.id == ManagementHierarchy.OFFICIAL_ROOT_ID) "ALL" else "$permsCount/7", color = MgmtTheme.InkDark, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManagerCreateMemberView(
    activeNode: ManagerMember,
    allowedRoles: List<ManagerRole>,
    initialRole: ManagerRole?,
    isBusy: Boolean,
    onCreate: (ManagerRole, String, String, String, Long, () -> Unit) -> Unit,
    onOpenPromote: () -> Unit,
) {
    val activeRole = activeNode.safeRole
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MgmtGoldStripHeader("➕ नया Member बनाएं (${activeRole.label})")
                    if (allowedRoles.isEmpty()) {
                        Text(
                            text = "⚠ ${activeRole.label} किसी भी पद को नहीं बना सकता।\nबराबर या ऊपर की पोस्ट बनाना पूरी तरह बंद है।",
                            color = MgmtTheme.Coral,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp)
                        )
                    } else {
                        var selectedRole by remember(allowedRoles, initialRole) {
                            mutableStateOf(
                                if (initialRole != null && initialRole in allowedRoles) initialRole else allowedRoles.first()
                            )
                        }
                        var memberCode by remember { mutableStateOf("") }
                        var name by remember { mutableStateOf("") }
                        var region by remember { mutableStateOf("India") }
                        var targetCoins by remember { mutableStateOf("100000") }

                        Text(
                            text = "नियम: ${activeRole.label} सिर्फ यह पद बना सकता है → ${allowedRoles.joinToString(", ") { it.label }}",
                            color = MgmtTheme.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allowedRoles) { r ->
                                val sel = selectedRole == r
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) roleColor(r) else MgmtTheme.CardBgAlt,
                                    border = BorderStroke(1.2.dp, roleColor(r)),
                                    modifier = Modifier
                                        .clickable { selectedRole = r }
                                        .testTag("create_role_chip_${r.name.lowercase()}")
                                ) {
                                    Text(
                                        text = r.label,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = memberCode,
                            onValueChange = { if (it.length <= 16) memberCode = it },
                            label = { Text("Member ID (e.g. 2001)", color = MgmtTheme.TextMuted) },
                            singleLine = true,
                            colors = mgmtTextFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("manager_create_code_input")
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { if (it.length <= 40) name = it },
                            label = { Text("${selectedRole.label} का नाम", color = MgmtTheme.TextMuted) },
                            singleLine = true,
                            colors = mgmtTextFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("manager_create_name_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = region,
                                onValueChange = { if (it.length <= 40) region = it },
                                label = { Text("Region / Country", color = MgmtTheme.TextMuted) },
                                singleLine = true,
                                colors = mgmtTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = targetCoins,
                                onValueChange = { targetCoins = it.filter { c -> c.isDigit() }.take(8) },
                                label = { Text("Target Coins", color = MgmtTheme.TextMuted) },
                                singleLine = true,
                                colors = mgmtTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Button(
                            onClick = {
                                val tCoins = (targetCoins.toLongOrNull() ?: 100_000L).coerceIn(0L, 100_000_000L)
                                onCreate(selectedRole, memberCode, name, region, tCoins) {
                                    memberCode = ""
                                    name = ""
                                }
                            },
                            enabled = name.trim().length >= 2 && !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = MgmtTheme.Gold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("manager_create_confirm_button")
                        ) {
                            Text("${selectedRole.label} बनाएं", color = MgmtTheme.InkDark, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        }

                        Button(
                            onClick = onOpenPromote,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E17EB)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ Existing App User को जोड़ें", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManagerWithdrawView(
    activeNode: ManagerMember,
    availableDiamonds: Long,
    policy: ManagementPolicyConfig,
    withdrawals: List<ManagementWithdrawalRequest>,
    isBusy: Boolean,
    onRequestWithdrawal: (Long, () -> Unit) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            MgmtWithdrawBox(
                availableDiamonds = availableDiamonds,
                diamondRatePerUsd = policy.diamondRatePerUsd,
                isBusy = isBusy,
                onWithdraw = onRequestWithdrawal
            )
        }
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MgmtGoldStripHeader("📜 Withdraw नियम & दर")
                    MgmtKeyValueRow("Diamond Rate", "${formatIndianNumber(policy.diamondRatePerUsd)} 💎 = \$1", MgmtTheme.Cyan)
                    MgmtKeyValueRow("Active ID", "${activeNode.name} (${activeNode.displayCode})", MgmtTheme.GoldBright)
                    Text(
                        "Main Admin request को Approve या Reject करेगा। Reject होने पर diamonds वापस account में जुड़ जाते हैं।",
                        color = MgmtTheme.TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }
        item {
            MgmtGoldCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MgmtGoldStripHeader("🧾 Withdraw History (${withdrawals.size})")
                    if (withdrawals.isEmpty()) {
                        Text("अभी कोई withdraw request नहीं है।", color = MgmtTheme.TextMuted, fontSize = 12.sp)
                    } else {
                        withdrawals.forEach { w ->
                            val statusColor = when (w.status) {
                                "APPROVED" -> MgmtTheme.Emerald
                                "REJECTED" -> MgmtTheme.Coral
                                else -> MgmtTheme.GoldBright
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MgmtTheme.CardBgAlt,
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${w.memberRole} · ${w.memberName} (${w.memberCode})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("${formatIndianNumber(w.diamondsAmount)} 💎 · ${formatUsdExact(w.estimatedUsd)}", color = MgmtTheme.Cyan, fontSize = 11.sp)
                                    }
                                    Surface(shape = RoundedCornerShape(50), color = statusColor.copy(alpha = 0.2f)) {
                                        Text(
                                            w.status,
                                            color = statusColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMiniStat(label: String, value: String, color: Color) {
    Column {
        Text(label, color = Color.White.copy(alpha = 0.78f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        Text(value, color = color, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun PerfPill(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MgmtTheme.CardBgAlt,
        border = BorderStroke(0.8.dp, MgmtTheme.Gold.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
            Text(value, color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(label, color = MgmtTheme.TextMuted, fontSize = 9.sp, maxLines = 1)
        }
    }
}

@Composable
private fun mgmtTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MgmtTheme.Gold,
    unfocusedBorderColor = MgmtTheme.Gold.copy(alpha = 0.45f),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = MgmtTheme.GoldBright,
)
