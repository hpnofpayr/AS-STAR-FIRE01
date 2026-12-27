package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ManagementHierarchy
import com.example.data.ManagementPolicyConfig
import com.example.data.ManagementWithdrawalRequest
import com.example.data.ManagerMember
import com.example.data.ManagerRole
import com.example.data.formatIndianNumber
import com.example.data.formatUsdExact

/**
 * Adds Main Admin ID Permissions lookup, toggles, replace identity & remove controls
 * into an existing Admin LazyColumn.
 */
internal fun LazyListScope.adminIdPermissionsItems(
    members: List<ManagerMember>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedMemberId: String?,
    onSelectMember: (String?) -> Unit,
    onUpdatePermissions: (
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
    ) -> Unit,
    onReplaceIdentity: (memberId: String, newCode: String, newName: String, onDone: () -> Unit) -> Unit,
    onDeleteMember: (String) -> Unit,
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
) {
    item {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = AdminPalette.GoldBright) },
            placeholder = { Text("Member ID (code) या नाम खोजें…", color = AdminPalette.TextMuted, fontSize = 12.sp) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AdminPalette.Gold,
                unfocusedBorderColor = AdminPalette.CardBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
            ),
            modifier = Modifier.fillMaxWidth().testTag("admin_perm_search_input")
        )
    }

    val q = searchQuery.trim().lowercase()
    val filtered = if (q.isEmpty()) members else members.filter {
        it.displayCode.lowercase().contains(q) ||
            it.memberCode.lowercase().contains(q) ||
            it.name.lowercase().contains(q) ||
            it.safeRole.label.lowercase().contains(q)
    }

    val selected = members.firstOrNull { it.id == selectedMemberId }
    if (selected != null) {
        item(key = "perm_editor_${selected.id}") {
            AdminPermissionEditorCard(
                member = selected,
                allMembers = members,
                onUpdatePermissions = onUpdatePermissions,
                onReplaceIdentity = onReplaceIdentity,
                onDelete = {
                    onRemoveMemberAndTransfer(selected.id, selected.name) {
                        onSelectMember(null)
                    }
                },
                onRemoveRoleDoc = { roleDoc ->
                    onRemoveMemberAndTransfer(roleDoc.id, roleDoc.name) {
                        if (roleDoc.id == selected.id) onSelectMember(null)
                    }
                },
                onAssignRole = { role ->
                    onAssignRoleToIdentity(
                        selected.displayCode,
                        selected.name,
                        selected.linkedUserId,
                        role,
                        selected.region.ifBlank { "India" },
                        100_000L,
                        ManagementHierarchy.OFFICIAL_ROOT_ID,
                    ) {}
                },
                onClose = { onSelectMember(null) }
            )
        }
    }

    if (filtered.isEmpty()) {
        item {
            AdminPanelCard {
                Text(
                    "कोई management member नहीं मिला। पहले Manager Panel से member जोड़ें।",
                    color = AdminPalette.TextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    } else {
        items(filtered, key = { "perm_row_${it.id}" }) { m ->
            val isSel = m.id == selectedMemberId
            AdminPanelCard(borderColor = if (isSel) AdminPalette.Gold else AdminPalette.CardBorder) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectMember(if (isSel) null else m.id) }
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            Icons.Rounded.ManageAccounts,
                            contentDescription = null,
                            tint = if (m.banned) AdminPalette.Rose else AdminPalette.GoldBright,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${m.name} (${m.safeRole.label})",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ID: ${m.displayCode} · ${m.region}${if (m.banned) " · BANNED" else ""}",
                                color = if (m.banned) AdminPalette.Rose else AdminPalette.Gold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSel) AdminPalette.Gold else Color(0xFF281859)
                    ) {
                        Text(
                            text = if (isSel) "Editing" else "Permissions",
                            color = if (isSel) Color(0xFF2B1800) else AdminPalette.Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPermissionEditorCard(
    member: ManagerMember,
    allMembers: List<ManagerMember>,
    onUpdatePermissions: (
        String, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, Boolean, () -> Unit,
    ) -> Unit,
    onReplaceIdentity: (String, String, String, () -> Unit) -> Unit,
    onDelete: () -> Unit,
    onRemoveRoleDoc: (ManagerMember) -> Unit,
    onAssignRole: (ManagerRole) -> Unit,
    onClose: () -> Unit,
) {
    var banned by remember(member.id) { mutableStateOf(member.banned) }
    var canBanId by remember(member.id) { mutableStateOf(member.canBanId) }
    var canManageFrame by remember(member.id) { mutableStateOf(member.canManageFrame) }
    var canManageTag by remember(member.id) { mutableStateOf(member.canManageTag) }
    var canManageBadge by remember(member.id) { mutableStateOf(member.canManageBadge) }
    var canManageSpecialId by remember(member.id) { mutableStateOf(member.canManageSpecialId) }
    var canManageVip by remember(member.id) { mutableStateOf(member.canManageVip) }
    var canUploadBanner by remember(member.id) { mutableStateOf(member.canUploadBanner) }
    var canCreateAdmin by remember(member.id) { mutableStateOf(member.canCreateAdmin) }
    var canCreateBd by remember(member.id) { mutableStateOf(member.canCreateBd) }
    var canCreateAgency by remember(member.id) { mutableStateOf(member.canCreateAgency) }

    var replaceCode by remember(member.id) { mutableStateOf(member.displayCode) }
    var replaceName by remember(member.id) { mutableStateOf(member.name) }

    AdminPanelCard(borderColor = AdminPalette.Gold) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ID Permissions · ${member.name}", color = AdminPalette.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    Text("${member.safeRole.label} · ID ${member.displayCode}", color = AdminPalette.TextSecondary, fontSize = 11.sp)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF281859),
                    modifier = Modifier.clickable(onClick = onClose)
                ) {
                    Text("Close", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }

            PermToggleRow("🚫 ID Ban (इस member को Ban करें)", banned, AdminPalette.Rose) { banned = it }
            PermToggleRow("🔨 Can Ban/Unban IDs", canBanId, AdminPalette.GoldBright) { canBanId = it }
            PermToggleRow("🖼️ Frame Manage", canManageFrame, AdminPalette.GoldBright) { canManageFrame = it }
            PermToggleRow("🏷️ Tag Manage", canManageTag, AdminPalette.GoldBright) { canManageTag = it }
            PermToggleRow("🎖️ Badge Manage", canManageBadge, AdminPalette.GoldBright) { canManageBadge = it }
            PermToggleRow("✨ Special ID Manage", canManageSpecialId, AdminPalette.GoldBright) { canManageSpecialId = it }
            PermToggleRow("👑 VIP Manage", canManageVip, AdminPalette.GoldBright) { canManageVip = it }
            PermToggleRow("🚩 Country Banner Upload", canUploadBanner, AdminPalette.GoldBright) { canUploadBanner = it }
            PermToggleRow("🛡️ Can Create Admin", canCreateAdmin, AdminPalette.Cyan) { canCreateAdmin = it }
            PermToggleRow("💼 Can Create BD", canCreateBd, AdminPalette.Cyan) { canCreateBd = it }
            PermToggleRow("🏢 Can Create Agency", canCreateAgency, AdminPalette.Cyan) { canCreateAgency = it }

            Button(
                onClick = {
                    onUpdatePermissions(
                        member.id, banned, canBanId, canManageFrame, canManageTag,
                        canManageBadge, canManageSpecialId, canManageVip, canUploadBanner,
                        canCreateAdmin, canCreateBd, canCreateAgency,
                        {},
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Gold),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_perms_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, tint = Color(0xFF281500), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Permissions", color = Color(0xFF281500), fontWeight = FontWeight.ExtraBold)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Multi-Role Panels (इसी ID पर अलग-अलग पैनल)",
                color = AdminPalette.GoldBright,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
            val idRoles = remember(allMembers, member.id, member.displayCode, member.linkedUserId) {
                allMembers.filter { other ->
                    (member.linkedUserId.isNotBlank() && other.linkedUserId == member.linkedUserId) ||
                        other.displayCode.equals(member.displayCode, ignoreCase = true)
                }
            }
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
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                items(assignableRoles) { role ->
                    val attached = idRoles.firstOrNull { it.safeRole == role }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (attached != null) AdminPalette.Emerald.copy(alpha = 0.25f) else Color(0xFF281859),
                        border = BorderStroke(1.dp, if (attached != null) AdminPalette.Emerald else AdminPalette.Gold.copy(alpha = 0.5f)),
                        modifier = Modifier.clickable {
                            if (attached != null) onRemoveRoleDoc(attached) else onAssignRole(role)
                        }
                    ) {
                        Text(
                            text = if (attached != null) "✓ ${role.label} (×)" else "+ ${role.label}",
                            color = if (attached != null) AdminPalette.Emerald else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
            Text(
                text = "टच करके Role जोड़ें या हटाएं। हटाने पर उसकी टीम सीधे Official के अंडर में जाएगी।",
                color = AdminPalette.TextMuted,
                fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text("Member Replace / बदलें", color = AdminPalette.Cyan, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = replaceCode,
                    onValueChange = { if (it.length <= 16) replaceCode = it },
                    label = { Text("New ID") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.weight(0.9f)
                )
                OutlinedTextField(
                    value = replaceName,
                    onValueChange = { if (it.length <= 40) replaceName = it },
                    label = { Text("New Name") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.weight(1.3f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onReplaceIdentity(member.id, replaceCode, replaceName) {} },
                    enabled = replaceName.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Purple),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Replace", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Rose),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("हटाएं (→ Official)", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun PermToggleRow(label: String, checked: Boolean, labelColor: Color, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF241552))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label, color = labelColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF281500),
                checkedTrackColor = AdminPalette.Emerald
            )
        )
    }
}

/**
 * Adds live Management Target & Commission Policy editor into Admin LazyColumn.
 */
internal fun LazyListScope.adminTargetPolicyItems(
    policy: ManagementPolicyConfig,
    onSavePolicy: (ManagementPolicyConfig, () -> Unit) -> Unit,
) {
    item(key = "policy_editor_card") {
        var coinRate by remember(policy.coinRatePerUsd) { mutableStateOf(policy.coinRatePerUsd.toString()) }
        var diamondRate by remember(policy.diamondRatePerUsd) { mutableStateOf(policy.diamondRatePerUsd.toString()) }
        var minAgency by remember(policy.minAgencyCoins) { mutableStateOf(policy.minAgencyCoins.toString()) }
        var minHost by remember(policy.minHostCoins) { mutableStateOf(policy.minHostCoins.toString()) }

        var mgrTarget by remember(policy.managerBaseTargetUsd) { mutableStateOf(policy.managerBaseTargetUsd.toString()) }
        var mgrPct by remember(policy.managerCommissionPct) { mutableStateOf(policy.managerCommissionPct.toString()) }
        var saTarget by remember(policy.superAdminBaseTargetUsd) { mutableStateOf(policy.superAdminBaseTargetUsd.toString()) }
        var saPct by remember(policy.superAdminCommissionPct) { mutableStateOf(policy.superAdminCommissionPct.toString()) }
        var adminTarget by remember(policy.adminBaseTargetUsd) { mutableStateOf(policy.adminBaseTargetUsd.toString()) }
        var adminPct by remember(policy.adminCommissionPct) { mutableStateOf(policy.adminCommissionPct.toString()) }
        var bdTarget by remember(policy.bdBaseTargetUsd) { mutableStateOf(policy.bdBaseTargetUsd.toString()) }
        var bdPct by remember(policy.bdCommissionPct) { mutableStateOf(policy.bdCommissionPct.toString()) }

        AdminPanelCard(borderColor = AdminPalette.Gold) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                Text("Live Rate & Monthly Policy Settings", color = AdminPalette.GoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text("यहाँ से बदले हुए rates और targets तुरंत पूरे Manager Panel पर लागू होते हैं।", color = AdminPalette.TextSecondary, fontSize = 11.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = coinRate, onValueChange = { coinRate = it.filter { c -> c.isDigit() }.take(9) }, label = { Text("Coins / $1") }, singleLine = true, colors = adminFieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = diamondRate, onValueChange = { diamondRate = it.filter { c -> c.isDigit() }.take(9) }, label = { Text("Diamonds / $1") }, singleLine = true, colors = adminFieldColors(), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = minAgency, onValueChange = { minAgency = it.filter { c -> c.isDigit() }.take(9) }, label = { Text("Min Agency Coins") }, singleLine = true, colors = adminFieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = minHost, onValueChange = { minHost = it.filter { c -> c.isDigit() }.take(9) }, label = { Text("Min Host Coins") }, singleLine = true, colors = adminFieldColors(), modifier = Modifier.weight(1f))
                }

                PolicyEditPair("Manager", mgrTarget, { mgrTarget = it }, mgrPct, { mgrPct = it })
                PolicyEditPair("Super Admin", saTarget, { saTarget = it }, saPct, { saPct = it })
                PolicyEditPair("Admin", adminTarget, { adminTarget = it }, adminPct, { adminPct = it })
                PolicyEditPair("BD", bdTarget, { bdTarget = it }, bdPct, { bdPct = it })

                Button(
                    onClick = {
                        val updated = policy.copy(
                            coinRatePerUsd = (coinRate.toLongOrNull() ?: policy.coinRatePerUsd).coerceAtLeast(1L),
                            diamondRatePerUsd = (diamondRate.toLongOrNull() ?: policy.diamondRatePerUsd).coerceAtLeast(1L),
                            minAgencyCoins = (minAgency.toLongOrNull() ?: policy.minAgencyCoins).coerceAtLeast(1_000L),
                            minHostCoins = (minHost.toLongOrNull() ?: policy.minHostCoins).coerceAtLeast(1_000L),
                            managerBaseTargetUsd = (mgrTarget.toLongOrNull() ?: policy.managerBaseTargetUsd).coerceAtLeast(100L),
                            managerCommissionPct = (mgrPct.toDoubleOrNull() ?: policy.managerCommissionPct).coerceIn(0.0, 50.0),
                            superAdminBaseTargetUsd = (saTarget.toLongOrNull() ?: policy.superAdminBaseTargetUsd).coerceAtLeast(100L),
                            superAdminCommissionPct = (saPct.toDoubleOrNull() ?: policy.superAdminCommissionPct).coerceIn(0.0, 50.0),
                            adminBaseTargetUsd = (adminTarget.toLongOrNull() ?: policy.adminBaseTargetUsd).coerceAtLeast(100L),
                            adminCommissionPct = (adminPct.toDoubleOrNull() ?: policy.adminCommissionPct).coerceIn(0.0, 50.0),
                            bdBaseTargetUsd = (bdTarget.toLongOrNull() ?: policy.bdBaseTargetUsd).coerceAtLeast(100L),
                            bdCommissionPct = (bdPct.toDoubleOrNull() ?: policy.bdCommissionPct).coerceIn(0.0, 50.0),
                        )
                        onSavePolicy(updated) {}
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Gold),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_policy_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, tint = Color(0xFF281500), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Target & Policy Live", color = Color(0xFF281500), fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun PolicyEditPair(
    roleLabel: String,
    target: String,
    onTarget: (String) -> Unit,
    pct: String,
    onPct: (String) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = target,
            onValueChange = { onTarget(it.filter { c -> c.isDigit() }.take(8)) },
            label = { Text("$roleLabel Base $") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(1.3f)
        )
        OutlinedTextField(
            value = pct,
            onValueChange = { onPct(it.filter { c -> c.isDigit() || c == '.' }.take(5)) },
            label = { Text("Comm %") },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.weight(0.9f)
        )
    }
}

/** Management Commission Withdrawal approval cards inside Admin Withdrawal section. */
internal fun LazyListScope.adminManagementWithdrawalItems(
    requests: List<ManagementWithdrawalRequest>,
    onResolve: (ManagementWithdrawalRequest, Boolean) -> Unit,
) {
    if (requests.isNotEmpty()) {
        item {
            Text(
                "Management Commission Withdrawals (${requests.size})",
                color = AdminPalette.GoldBright,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        items(requests, key = { "mgmt_w_${it.id}" }) { req ->
            AdminPanelCard(borderColor = if (req.status == "PENDING") AdminPalette.Gold else AdminPalette.CardBorder) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${req.memberRole} · ${req.memberName} (${req.memberCode})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("${formatIndianNumber(req.diamondsAmount)} 💎 · ${req.status}", color = AdminPalette.TextMuted, fontSize = 10.sp)
                        }
                        Text(formatUsdExact(req.estimatedUsd), color = AdminPalette.Cyan, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    }
                    if (req.status == "PENDING" && req.id.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { onResolve(req, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = AdminPalette.Emerald),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF042614), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Approve", color = Color(0xFF042614), fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onResolve(req, false) },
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
    }
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AdminPalette.Gold,
    unfocusedBorderColor = AdminPalette.CardBorder,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
)
