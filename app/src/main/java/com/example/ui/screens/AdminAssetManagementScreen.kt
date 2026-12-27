package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Upload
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AssetFormat
import com.example.data.AuditLogEntry
import com.example.data.ProfileAssetItem
import com.example.data.StoreAssetCategory
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipEmptyStateCard
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldCard
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipGoldRoyal
import com.example.ui.components.VipGoldTopBar
import com.example.ui.components.VipLevelPill
import com.example.ui.components.VipObsidianBackdrop
import com.example.ui.components.VipTextMuted
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald

@Composable
fun AdminAssetManagementScreen(
    assets: List<ProfileAssetItem>,
    auditLogs: List<AuditLogEntry>,
    isBusy: Boolean,
    onPublishAsset: (ProfileAssetItem, () -> Unit) -> Unit,
    onToggleActive: (String, Boolean) -> Unit,
    onDeleteAsset: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(0) } // 0=Publish, 1=Catalog, 2=Audit Logs

    var name by remember { mutableStateOf("") }
    var assetId by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(StoreAssetCategory.FRAMES) }
    var format by remember { mutableStateOf(AssetFormat.PNG) }
    var priceText by remember { mutableStateOf("250") }
    var currency by remember { mutableStateOf("COINS") }
    var validityText by remember { mutableStateOf("30") }
    var vipReqText by remember { mutableStateOf("0") }
    var svipReqText by remember { mutableStateOf("0") }
    var isFree by remember { mutableStateOf(false) }
    var isActive by remember { mutableStateOf(true) }
    var previewUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) previewUrl = uri.toString()
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VipGoldBright,
        unfocusedBorderColor = VipGoldDeep,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = VipGoldBright,
        unfocusedLabelColor = VipTextMuted
    )

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop()

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            VipGoldTopBar(
                title = "Admin Asset Studio",
                subtitle = "Live Store Publishing · No App Release Needed",
                onBack = onBack,
                backTestTag = "admin_assets_back_button"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)) {
                listOf(0 to "Publish", 1 to "Assets (${assets.size})", 2 to "Audit Log").forEach { (idx, lbl) ->
                    val sel = activeTab == idx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) VipGoldRoyal.copy(alpha = 0.28f) else VipCardDarkElevated,
                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                        modifier = Modifier.weight(1f).height(40.dp).clickable { activeTab = idx }
                    ) { Box(contentAlignment = Alignment.Center) { Text(lbl, fontSize = 11.sp, color = if (sel) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.Bold) } }
                }
            }

            when (activeTab) {
                0 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        VipGoldCard {
                            Text("Publish New Asset", style = MaterialTheme.typography.titleMedium, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(value = name, onValueChange = { name = it.take(48) }, label = { Text("Asset Name") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = assetId, onValueChange = { assetId = it.take(48) }, label = { Text("Asset ID (e.g. dragon_frame_01)") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Format (PNG / GIF / APNG / SVG)", fontSize = 11.sp, color = VipTextMuted, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AssetFormat.entries.forEach { fmt ->
                                    val sel = format == fmt
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (sel) VipGoldRoyal.copy(alpha = 0.3f) else VipCardDarkElevated,
                                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                        modifier = Modifier.weight(1f).height(38.dp).clickable { format = fmt }
                                    ) { Box(contentAlignment = Alignment.Center) { Text(fmt.label, fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold) } }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Category", fontSize = 11.sp, color = VipTextMuted, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(StoreAssetCategory.entries) { cat ->
                                    val sel = category == cat
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (sel) VipGoldRoyal.copy(alpha = 0.3f) else VipCardDarkElevated,
                                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                        modifier = Modifier.clickable { category = cat }
                                    ) { Text(cat.label, fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = priceText, onValueChange = { priceText = it.filter(Char::isDigit).take(7) }, label = { Text("Price") }, enabled = !isFree, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = validityText, onValueChange = { validityText = it.filter(Char::isDigit).take(4) }, label = { Text("Days (0=Perm)") }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = vipReqText, onValueChange = { vipReqText = it.filter(Char::isDigit).take(2) }, label = { Text("VIP Req 0-10") }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = svipReqText, onValueChange = { svipReqText = it.filter(Char::isDigit).take(2) }, label = { Text("SVIP Req 0-10") }, singleLine = true, colors = fieldColors, modifier = Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("COINS", "DIAMONDS").forEach { cur ->
                                    val sel = currency == cur
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (sel) VipGoldRoyal.copy(alpha = 0.3f) else VipCardDarkElevated,
                                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                        modifier = Modifier.weight(1f).height(38.dp).clickable { currency = cur }
                                    ) { Box(contentAlignment = Alignment.Center) { Text(cur, fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold) } }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Free Asset", color = Color.White, fontSize = 13.sp)
                                Switch(checked = isFree, onCheckedChange = { isFree = it }, colors = SwitchDefaults.colors(checkedThumbColor = VipGoldHighlight, checkedTrackColor = VipGoldRoyal))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Active Immediately", color = Color.White, fontSize = 13.sp)
                                Switch(checked = isActive, onCheckedChange = { isActive = it }, colors = SwitchDefaults.colors(checkedThumbColor = VipGoldHighlight, checkedTrackColor = VipGoldRoyal))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = previewUrl, onValueChange = { previewUrl = it.take(500) }, label = { Text("Preview Image URL") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                border = BorderStroke(1.dp, VipGoldRoyal),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Upload, contentDescription = null, tint = VipGoldBright, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Pick Preview from Device", color = VipGoldBright)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(value = description, onValueChange = { description = it.take(160) }, label = { Text("Description") }, maxLines = 2, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(10.dp))
                            VipGoldButton(
                                text = if (isBusy) "Publishing…" else "Publish Live to Store",
                                enabled = !isBusy && name.trim().length >= 2,
                                testTag = "admin_publish_asset_button",
                                onClick = {
                                    onPublishAsset(
                                        ProfileAssetItem(
                                            assetId = assetId.ifBlank { name.lowercase().replace(" ", "_") },
                                            name = name,
                                            category = category.name,
                                            format = format.name,
                                            price = priceText.toLongOrNull() ?: 0L,
                                            currency = currency,
                                            validityDays = validityText.toLongOrNull() ?: 30L,
                                            vipReq = (vipReqText.toLongOrNull() ?: 0L).coerceIn(0L, 10L),
                                            svipReq = (svipReqText.toLongOrNull() ?: 0L).coerceIn(0L, 10L),
                                            isFree = isFree,
                                            active = isActive,
                                            previewUrl = previewUrl,
                                            description = description
                                        )
                                    ) {
                                        name = ""
                                        assetId = ""
                                        description = ""
                                        previewUrl = ""
                                        activeTab = 1
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                1 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (assets.isEmpty()) {
                        item { VipEmptyStateCard("🎨", "No Published Assets", "Use the Publish tab to launch frames, effects & backgrounds live.") }
                    } else {
                        items(assets, key = { it.id }) { a ->
                            VipGoldCard(contentPadding = 12.dp) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(a.name, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                                        Text("${a.safeCategory.label} • ${a.safeFormat.label} • ${if (a.isFree) "FREE" else "${a.price} ${a.currency}"}", fontSize = 11.sp, color = VipTextMuted)
                                        Text("VIP ${a.vipReq} / SVIP ${a.svipReq} • ${if (a.validityDays > 0) "${a.validityDays}d" else "Perm"}", fontSize = 10.sp, color = StarFireEmerald)
                                    }
                                    Switch(checked = a.active, onCheckedChange = { onToggleActive(a.id, it) }, colors = SwitchDefaults.colors(checkedThumbColor = VipGoldHighlight, checkedTrackColor = VipGoldRoyal))
                                    IconButton(onClick = { onDeleteAsset(a.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = StarFireCoral)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (auditLogs.isEmpty()) {
                        item { VipEmptyStateCard("🛡️", "No Audit Entries", "Admin & wallet actions are logged immutably here.") }
                    } else {
                        items(auditLogs, key = { it.id }) { log ->
                            VipGoldCard(contentPadding = 10.dp) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    VipLevelPill(log.action, VipGoldBright)
                                    Text(log.actorName, fontSize = 10.sp, color = VipTextMuted)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(log.detail, color = Color.White, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
