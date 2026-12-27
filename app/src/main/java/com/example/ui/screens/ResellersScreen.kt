package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DealerChatMessage
import com.example.data.ResellerContactType
import com.example.data.ResellerListing
import com.example.data.TopUpMethod
import com.example.data.TopUpPackage
import com.example.data.UserProfile
import com.example.data.WithdrawalMethod
import com.example.ui.components.RoyalCastleBackdrop
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireSurface
import com.example.ui.theme.StarFireSurfaceVariant
import com.example.ui.theme.StarFireTextPrimary
import com.example.ui.theme.StarFireTextSecondary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private enum class ResellerTab(val label: String) {
    VERIFIED("Verified Dealers"),
    MY_APPS("My Applications"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResellersScreen(
    verifiedState: UiState<List<ResellerListing>>,
    myAppsState: UiState<List<ResellerListing>>,
    isBusy: Boolean,
    profile: UserProfile = UserProfile(),
    onSubmitApplication: (String, String, ResellerContactType, String, String, Long, String, () -> Unit) -> Unit,
    onDeleteApplication: (String) -> Unit,
    onOpenTopUp: () -> Unit,
    onOpenCashWithdraw: () -> Unit = onOpenTopUp,
    onObserveDealerChat: (String) -> Flow<List<DealerChatMessage>> = { emptyFlow() },
    onSendDealerChat: (String, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onSubmitTopUp: (TopUpPackage, TopUpMethod, String, String, String, () -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onSubmitWithdrawal: (Long, WithdrawalMethod, String, String, String, () -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCoinSellersSheet by remember { mutableStateOf(false) }
    var showApplySheet by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(ResellerTab.VERIFIED) }
    var activeChatDealer by remember { mutableStateOf<ResellerListing?>(null) }
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    BackHandler {
        if (activeChatDealer != null) activeChatDealer = null else onBack()
    }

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("resellers_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFFE040FB), modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Reseller Center",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, StarFireGold.copy(alpha = 0.65f), Color.Transparent)))
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                ResellerMenuCard(
                    title = "Online Recharge",
                    subtitle = "(UPI / Global VISA / Google Pay)",
                    icon = Icons.Rounded.Star,
                    tag = "reseller_open_topup_button",
                    onClick = onOpenTopUp
                )
                ResellerMenuCard(
                    title = "Coin Seller",
                    subtitle = "(Offline Buy · Chat & WhatsApp)",
                    icon = Icons.Rounded.MonetizationOn,
                    tag = "reseller_coin_seller_button",
                    onClick = { showCoinSellersSheet = true }
                )
                ResellerMenuCard(
                    title = "Coin Seller Withdrawal",
                    subtitle = "(Offline Seller Cash Out)",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    tag = "reseller_withdrawal_button",
                    onClick = onOpenCashWithdraw
                )
            }
        }
    }

    if (showCoinSellersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCoinSellersSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = StarFireSurface,
            contentColor = StarFireTextPrimary
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Coin Sellers", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold)
                    Button(
                        onClick = { showApplySheet = true },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = StarFireEmerald),
                        modifier = Modifier.height(48.dp).testTag("reseller_apply_button")
                    ) { Text("Apply", fontWeight = FontWeight.Bold) }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ResellerTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) StarFireEmerald else StarFireSurfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { activeTab = tab }
                                .testTag("reseller_tab_${tab.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(tab.label, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }

                val activeState = if (activeTab == ResellerTab.VERIFIED) verifiedState else myAppsState
                when (activeState) {
                    is UiState.Loading -> Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(160.dp)) {
                        CircularProgressIndicator(color = StarFireEmerald)
                    }
                    is UiState.Error -> Text(activeState.message, color = StarFireCoral)
                    is UiState.Success -> {
                        if (activeState.data.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = StarFireSurfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Icon(Icons.Rounded.Storefront, contentDescription = null, tint = StarFireGold, modifier = Modifier.size(36.dp))
                                    Text(
                                        text = if (activeTab == ResellerTab.MY_APPS) "No reseller applications yet." else "No verified Coin Sellers yet.",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Button(
                                        onClick = { showApplySheet = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = StarFireEmerald),
                                        modifier = Modifier.height(48.dp)
                                    ) { Text("Apply as Coin Seller", color = Color.White, fontWeight = FontWeight.Bold) }
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.height(380.dp)
                            ) {
                                itemsIndexed(activeState.data, key = { idx, it -> it.id.ifBlank { "${it.ownerId}_${it.name}_$idx" } }) { _, reseller ->
                                    if (activeTab == ResellerTab.VERIFIED) {
                                        CoinDealerCard(
                                            dealer = reseller,
                                            onChat = {
                                                showCoinSellersSheet = false
                                                activeChatDealer = reseller
                                            },
                                            onWhatsApp = {
                                                openWhatsAppForDealer(
                                                    context = context,
                                                    phoneRaw = reseller.effectiveWhatsApp,
                                                    message = "Hi ${reseller.name}, I want to recharge/withdraw AS Star Fire coins.",
                                                    onFallbackCopy = { raw ->
                                                        clipboard.setText(AnnotatedString(raw))
                                                        onShowMessage("Copied WhatsApp: $raw")
                                                    }
                                                )
                                            }
                                        )
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = StarFireSurfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.padding(12.dp)
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(reseller.name, color = Color.White, fontWeight = FontWeight.Bold)
                                                    Text("${reseller.region} · ${reseller.status}", color = StarFireGold, fontSize = 12.sp)
                                                }
                                                IconButton(onClick = { onDeleteApplication(reseller.id) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete application", tint = StarFireCoral)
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
        }
    }

    if (showApplySheet) {
        ModalBottomSheet(
            onDismissRequest = { showApplySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = StarFireSurface
        ) {
            ApplyResellerSheetContent(
                isBusy = isBusy,
                onSubmit = { name, region, type, handle, languages, minPack, note ->
                    onSubmitApplication(name, region, type, handle, languages, minPack, note) {
                        showApplySheet = false
                        activeTab = ResellerTab.MY_APPS
                    }
                }
            )
        }
    }

    activeChatDealer?.let { dealer ->
        CoinSellerChatOverlay(
            dealer = dealer,
            profile = profile,
            isBusy = isBusy,
            onObserveMessages = onObserveDealerChat,
            onSendMessage = onSendDealerChat,
            onSubmitTopUp = onSubmitTopUp,
            onSubmitWithdrawal = onSubmitWithdrawal,
            onShowMessage = onShowMessage,
            onDismiss = { activeChatDealer = null }
        )
    }
}

@Composable
private fun ResellerMenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF1F0E47),
        border = BorderStroke(1.3.dp, StarFireGold.copy(alpha = 0.6f)),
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
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFFFFE57F), Color(0xFFFF8F00))))
                        .border(1.5.dp, Color(0xFFFFF8E1), CircleShape)
                ) {
                    Icon(icon, contentDescription = null, tint = Color(0xFF2B1800), modifier = Modifier.size(26.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = StarFireTextSecondary)
                }
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color(0xFFFFE57F), modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun ApplyResellerSheetContent(
    isBusy: Boolean,
    onSubmit: (String, String, ResellerContactType, String, String, Long, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("India") }
    var handle by remember { mutableStateOf("") }
    var languages by remember { mutableStateOf("Hindi, English") }
    var minPack by remember { mutableStateOf("500") }
    var note by remember { mutableStateOf("") }
    var contactType by remember { mutableStateOf(ResellerContactType.WHATSAPP) }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        Text("Apply as Coin Seller", color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        OutlinedTextField(value = name, onValueChange = { if (it.length <= 40) name = it }, label = { Text("Shop / Dealer Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = region, onValueChange = { if (it.length <= 40) region = it }, label = { Text("Region / Country") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = handle, onValueChange = { if (it.length <= 60) handle = it }, label = { Text("WhatsApp / Telegram / UPI") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = languages, onValueChange = { if (it.length <= 60) languages = it }, label = { Text("Languages") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            value = minPack,
            onValueChange = { if (it.all(Char::isDigit) && it.length <= 8) minPack = it },
            label = { Text("Min Coin Pack") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(value = note, onValueChange = { if (it.length <= 160) note = it }, label = { Text("Note / Experience") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { onSubmit(name.trim(), region.trim(), contactType, handle.trim(), languages.trim(), minPack.toLongOrNull() ?: 500L, note.trim()) },
            enabled = !isBusy && name.trim().length >= 2 && handle.trim().length >= 3,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = StarFireEmerald),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Submit Application", color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
    }
}
