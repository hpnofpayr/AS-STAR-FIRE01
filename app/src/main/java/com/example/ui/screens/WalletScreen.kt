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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DealerChatMessage
import com.example.data.DiamondExchangePackages
import com.example.data.ExchangePackage
import com.example.data.FirstRechargeGiftPackage
import com.example.data.GiftTransaction
import com.example.data.GlobalVisaTopUpPackages
import com.example.data.GooglePayTopUpPackages
import com.example.data.POLICY_DIAMONDS_PER_USD
import com.example.data.PaymentMethodItem
import com.example.data.ResellerListing
import com.example.data.TopUpMethod
import com.example.data.TopUpPackage
import com.example.data.TopUpRequest
import com.example.data.UpiTopUpPackages
import com.example.data.UserProfile
import com.example.data.WithdrawalMethod
import com.example.data.WithdrawalRequest
import com.example.data.estimateWithdrawalInr
import com.example.ui.state.MainTab
import com.example.ui.state.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.util.Locale

private enum class WalletTopTab(val label: String) {
    COINS("Coins"),
    DIAMOND("Diamond"),
    CASH("Cash"),
    GEM("Gem"),
}

private enum class CoinsSubTab { REGULAR, COIN_DEALER }

private val WalletPageBg = Color(0xFFF6F7FB)
private val WalletTextPrimary = Color(0xFF1F2329)
private val WalletTextMuted = Color(0xFF8C939D)
private val WalletGoldStart = Color(0xFFFFA726)
private val WalletGoldEnd = Color(0xFFFF6F00)
private val WalletPurple = Color(0xFF8B5CF6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    profile: UserProfile,
    giftHistoryState: UiState<List<GiftTransaction>>,
    withdrawalsState: UiState<List<WithdrawalRequest>>,
    topUpsState: UiState<List<TopUpRequest>>,
    isBusy: Boolean,
    unreadMessagesCount: Int = 0,
    paymentMethods: List<PaymentMethodItem> = emptyList(),
    verifiedResellersState: UiState<List<ResellerListing>> = UiState.Success(emptyList()),
    isAdmin: Boolean = false,
    onAddPaymentMethod: (String, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onDeletePaymentMethod: (String) -> Unit = {},
    onClaimDailyBonus: () -> Unit = {},
    onSubmitTopUp: (TopUpPackage, TopUpMethod, String, String, String, () -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onOpenResellers: () -> Unit = {},
    onExchange: (ExchangePackage, () -> Unit) -> Unit = { _, _ -> },
    onSubmitWithdrawal: (Long, WithdrawalMethod, String, String, String, () -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onCancelWithdrawal: (WithdrawalRequest) -> Unit = {},
    onObserveDealerChat: (String) -> Flow<List<DealerChatMessage>> = { emptyFlow() },
    onSendDealerChat: (String, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onShowMessage: (String) -> Unit = {},
    onOpenAdminDealers: () -> Unit = {},
    onOpenCoinSellerWithdrawal: () -> Unit = {},
    initialTab: String = "COINS",
    onSelectTab: (MainTab) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var topTab by remember {
        mutableStateOf(
            when (initialTab.uppercase()) {
                "DIAMOND" -> WalletTopTab.DIAMOND
                "CASH" -> WalletTopTab.CASH
                "GEM" -> WalletTopTab.GEM
                else -> WalletTopTab.COINS
            }
        )
    }
    var coinsSubTab by remember { mutableStateOf(CoinsSubTab.REGULAR) }

    var showFirstPackDialog by remember { mutableStateOf(false) }
    var activeChannelSheet by remember { mutableStateOf<TopUpMethod?>(null) }
    var showRecordsSheet by remember { mutableStateOf(false) }
    var showPaymentInfoSheet by remember { mutableStateOf(false) }
    var showWithdrawSheet by remember { mutableStateOf(false) }
    var showCashInfoDialog by remember { mutableStateOf(false) }
    var activeChatDealer by remember { mutableStateOf<ResellerListing?>(null) }
    var pendingConfirmPkg by remember { mutableStateOf<Pair<TopUpMethod, TopUpPackage>?>(null) }

    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val verifiedDealers = (verifiedResellersState as? UiState.Success)?.data.orEmpty()
    val withdrawals = (withdrawalsState as? UiState.Success)?.data.orEmpty()
    val topUps = (topUpsState as? UiState.Success)?.data.orEmpty()
    val gifts = (giftHistoryState as? UiState.Success)?.data.orEmpty()

    val pendingWithdrawDiamonds = withdrawals.filter { it.status == "PENDING" }.sumOf { it.diamondsAmount }
    val approvedWithdrawDiamonds = withdrawals.filter { it.status == "APPROVED" }.sumOf { it.diamondsAmount }

    BackHandler {
        when {
            activeChatDealer != null -> activeChatDealer = null
            else -> onBack()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WalletPageBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar: Back + Coins | Diamond | Cash | Gem tabs
            Surface(color = Color.White, shadowElevation = 1.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("wallet_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = WalletTextPrimary)
                    }
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        WalletTopTab.entries.forEach { tab ->
                            val selected = topTab == tab
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { topTab = tab }
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                                    .testTag("wallet_tab_${tab.name.lowercase()}")
                            ) {
                                Text(
                                    text = tab.label,
                                    color = if (selected) WalletTextPrimary else WalletTextMuted,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = if (selected) 16.sp else 15.sp,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (selected) WalletGoldEnd else Color.Transparent)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }

            when (topTab) {
                WalletTopTab.COINS -> CoinsTabContent(
                    profile = profile,
                    coinsSubTab = coinsSubTab,
                    verifiedDealers = verifiedDealers,
                    isAdmin = isAdmin,
                    onSubTabChange = { coinsSubTab = it },
                    onOpenRecords = { showRecordsSheet = true },
                    onOpenFirstPack = { showFirstPackDialog = true },
                    onOpenChannel = { activeChannelSheet = it },
                    onOpenCustomerService = onOpenResellers,
                    onOpenAdminDealers = onOpenAdminDealers,
                    onOpenCoinSellerWithdrawal = onOpenCoinSellerWithdrawal,
                    onChatDealer = { activeChatDealer = it },
                    onWhatsAppDealer = { dealer ->
                        openWhatsAppForDealer(
                            context = context,
                            phoneRaw = dealer.effectiveWhatsApp,
                            message = "Hi ${dealer.name}, I want to recharge AS Star Fire coins (ID: ${profile.displayId}).",
                            onFallbackCopy = { raw ->
                                clipboard.setText(AnnotatedString(raw))
                                onShowMessage("Copied WhatsApp: $raw")
                            }
                        )
                    },
                )
                WalletTopTab.DIAMOND -> DiamondTabContent(
                    profile = profile,
                    isBusy = isBusy,
                    onOpenRecords = { showRecordsSheet = true },
                    onExchange = { pkg ->
                        onExchange(pkg) {
                            onShowMessage("Exchanged ${formatFullNumber(pkg.diamondsCost)}💎 to ${formatFullNumber(pkg.coinsReward)} coins!")
                        }
                    },
                )
                WalletTopTab.CASH -> CashTabContent(
                    profile = profile,
                    withdrawals = withdrawals,
                    pendingWithdrawDiamonds = pendingWithdrawDiamonds,
                    approvedWithdrawDiamonds = approvedWithdrawDiamonds,
                    isBusy = isBusy,
                    onOpenPaymentInfo = { showPaymentInfoSheet = true },
                    onOpenRecords = { showRecordsSheet = true },
                    onOpenExchange = { topTab = WalletTopTab.DIAMOND },
                    onOpenWithdraw = { showWithdrawSheet = true },
                    onOpenInfoDialog = { showCashInfoDialog = true },
                    onCancelWithdrawal = onCancelWithdrawal,
                )
                WalletTopTab.GEM -> GemTabContent(
                    profile = profile,
                    onClaimDailyBonus = onClaimDailyBonus,
                    onGoToCoins = { topTab = WalletTopTab.COINS },
                )
            }
        }
    }

    // Limited-Time $1 -> $30 Gift Package Modal
    if (showFirstPackDialog) {
        LimitedTimeFirstPackDialog(
            onDismiss = { showFirstPackDialog = false },
            onRecharge = {
                showFirstPackDialog = false
                pendingConfirmPkg = TopUpMethod.FIRST_PACK to FirstRechargeGiftPackage
            }
        )
    }

    // Payment Channel Coin Package Bottom Sheet (UPI / Global VISA / Google Pay)
    activeChannelSheet?.let { channel ->
        val packages = when (channel) {
            TopUpMethod.GLOBAL_VISA -> GlobalVisaTopUpPackages
            TopUpMethod.GOOGLE_PAY -> GooglePayTopUpPackages
            else -> UpiTopUpPackages
        }
        val title = when (channel) {
            TopUpMethod.GLOBAL_VISA -> "Global VISA"
            TopUpMethod.GOOGLE_PAY -> "Google Pay"
            else -> "UPI"
        }
        ModalBottomSheet(
            onDismissRequest = { activeChannelSheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            PaymentChannelGridSheet(
                title = title,
                channel = channel,
                packages = packages,
                onSelectPackage = { pkg ->
                    activeChannelSheet = null
                    pendingConfirmPkg = channel to pkg
                },
                onClose = { activeChannelSheet = null }
            )
        }
    }

    // Confirm Top-Up Request (UTR / Ref note)
    pendingConfirmPkg?.let { (method, pkg) ->
        var refNote by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pendingConfirmPkg = null },
            containerColor = Color.White,
            title = {
                Text("Confirm ${method.label} Recharge", color = WalletTextPrimary, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${formatFullNumber(pkg.coinsAmount)} Coins" +
                            if (pkg.bonusCoins > 0L) " + ${formatFullNumber(pkg.bonusCoins)} bonus (${pkg.bonusPercentLabel})" else "",
                        color = WalletGoldEnd,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                    Text("Price: ${pkg.priceDisplay.ifBlank { "₹${pkg.priceInr}" }}", color = WalletTextPrimary, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = refNote,
                        onValueChange = { if (it.length <= 80) refNote = it },
                        label = { Text("UTR / Order Ref (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("topup_ref_input")
                    )
                    Text(
                        text = "Your recharge request will be logged and credited upon verification.",
                        color = WalletTextMuted,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitTopUp(pkg, method, refNote.trim(), "", "") {
                            pendingConfirmPkg = null
                            onShowMessage("Recharge request submitted (${pkg.priceDisplay})!")
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = WalletGoldEnd),
                    modifier = Modifier.testTag("topup_confirm_button")
                ) { Text("Submit Request", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pendingConfirmPkg = null }) { Text("Cancel") }
            }
        )
    }

    // Withdraw Sheet (Official + Coin Seller Offline!)
    if (showWithdrawSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWithdrawSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            WithdrawCashSheetContent(
                availableDiamonds = profile.diamonds,
                paymentMethods = paymentMethods,
                verifiedDealers = verifiedDealers,
                isBusy = isBusy,
                onSubmit = { amount, method, handle, dealerId, dealerName ->
                    onSubmitWithdrawal(amount, method, handle, dealerId, dealerName) {
                        showWithdrawSheet = false
                        onShowMessage(
                            if (dealerName.isNotBlank()) "Withdrawal request sent to $dealerName!"
                            else "Withdrawal request submitted!"
                        )
                    }
                }
            )
        }
    }

    // Payment Info Sheet
    if (showPaymentInfoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPaymentInfoSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            PaymentMethodsSheetContent(
                paymentMethods = paymentMethods,
                isBusy = isBusy,
                onAdd = onAddPaymentMethod,
                onDelete = onDeletePaymentMethod
            )
        }
    }

    // Wallet Records Sheet
    if (showRecordsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRecordsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            WalletRecordsSheetContent(
                topUps = topUps,
                withdrawals = withdrawals,
                gifts = gifts
            )
        }
    }

    // Cash withdrawal explanation dialog
    if (showCashInfoDialog) {
        AlertDialog(
            onDismissRequest = { showCashInfoDialog = false },
            containerColor = Color.White,
            title = { Text("Withdrawal Rules", fontWeight = FontWeight.ExtraBold, color = WalletTextPrimary) },
            text = {
                Text(
                    "Received gifts convert directly into withdrawable Diamonds. Official rate: 250,000 Diamonds = $1 = ₹85 (min 100,000 Diamonds · 1 Lakh exchange = 82,000 Coins). Pending requests lock the amount until approved or cancelled (cancelled requests refund instantly).",
                    color = Color(0xFF475569),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(onClick = { showCashInfoDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = WalletGoldEnd)) {
                    Text("Got it", color = Color.White)
                }
            }
        )
    }

    // Full-screen In-App Coin Seller Chat Overlay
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
private fun CoinsTabContent(
    profile: UserProfile,
    coinsSubTab: CoinsSubTab,
    verifiedDealers: List<ResellerListing>,
    isAdmin: Boolean,
    onSubTabChange: (CoinsSubTab) -> Unit,
    onOpenRecords: () -> Unit,
    onOpenFirstPack: () -> Unit,
    onOpenChannel: (TopUpMethod) -> Unit,
    onOpenCustomerService: () -> Unit,
    onOpenAdminDealers: () -> Unit,
    onOpenCoinSellerWithdrawal: () -> Unit,
    onChatDealer: (ResellerListing) -> Unit,
    onWhatsAppDealer: (ResellerListing) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Orange-Gold Balance Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(WalletGoldStart, WalletGoldEnd)))
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("balance:", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(0xFFFFF59D), modifier = Modifier.size(30.dp))
                                Text(
                                    text = formatFullNumber(profile.coins),
                                    color = Color.White,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.24f),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable(onClick = onOpenRecords)
                                .testTag("wallet_recharge_records_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text("Recharge records", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // $1 -> $30 Gift Package Promo Banner
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenFirstPack)
                    .testTag("wallet_first_pack_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF4A2511), Color(0xFF9C4E12), Color(0xFF3E1C0C))))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(28.dp))
                        Column {
                            Text("Recharge \$1 (₹95) for a \$30 gift package", color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Includes 250,000 Coins · VIP2 x5d · Frame & Entrance", color = Color(0xFFFFE0B2), fontSize = 11.sp, maxLines = 1)
                        }
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Open offer", tint = Color(0xFFFFE57F))
                }
            }
        }

        // Sub-Tabs: Regular | Coin Dealer (cheaper) + Country pill
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onSubTabChange(CoinsSubTab.REGULAR) }
                            .padding(vertical = 6.dp)
                            .testTag("wallet_subtab_regular")
                    ) {
                        Text(
                            "Regular",
                            color = if (coinsSubTab == CoinsSubTab.REGULAR) WalletTextPrimary else WalletTextMuted,
                            fontWeight = if (coinsSubTab == CoinsSubTab.REGULAR) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier.width(22.dp).height(3.dp).clip(RoundedCornerShape(50))
                                .background(if (coinsSubTab == CoinsSubTab.REGULAR) WalletGoldEnd else Color.Transparent)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clickable { onSubTabChange(CoinsSubTab.COIN_DEALER) }
                            .padding(top = 6.dp, bottom = 6.dp)
                            .testTag("wallet_subtab_dealer")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Coin Dealer",
                                    color = if (coinsSubTab == CoinsSubTab.COIN_DEALER) WalletTextPrimary else WalletTextMuted,
                                    fontWeight = if (coinsSubTab == CoinsSubTab.COIN_DEALER) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 15.sp
                                )
                                Surface(shape = RoundedCornerShape(50), color = Color(0xFFFF3B30)) {
                                    Text("cheaper", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier.width(28.dp).height(3.dp).clip(RoundedCornerShape(50))
                                    .background(if (coinsSubTab == CoinsSubTab.COIN_DEALER) WalletGoldEnd else Color.Transparent)
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                ) {
                    Text(
                        text = profile.countryFlag.ifBlank { "🇮🇳" },
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        if (coinsSubTab == CoinsSubTab.REGULAR) {
            // Official Coin Dealer Banner (Best Deal)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFFF8E8),
                    border = BorderStroke(1.2.dp, Color(0xFFFFCC80)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSubTabChange(CoinsSubTab.COIN_DEALER) }
                        .testTag("wallet_official_dealer_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFFFB300))
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Official Coin Dealer", color = WalletTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                    Surface(shape = RoundedCornerShape(4.dp), color = Color(0xFFFF3B30)) {
                                        Text("Best Deal", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                    }
                                }
                                Text(
                                    text = if (verifiedDealers.isNotEmpty()) "${verifiedDealers.size} verified dealers · Chat & WhatsApp" else "Offline UPI / Bank / USDT top-up & withdrawal",
                                    color = WalletTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = WalletGoldEnd)
                    }
                }
            }

            // Coin Seller Withdrawal Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF5F0FF),
                    border = BorderStroke(1.2.dp, Color(0xFFD6BCFA)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenCoinSellerWithdrawal)
                        .testTag("wallet_coin_seller_withdrawal_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF6A1B9A), Color(0xFF9C4DFF))
                                        )
                                    )
                            ) {
                                Icon(
                                    Icons.Rounded.SwapHoriz,
                                    contentDescription = "Coin Seller Withdrawal",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Coin Seller Withdrawal",
                                    color = WalletTextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Withdraw your Diamonds via Coin Seller (\$)",
                                    color = Color(0xFF6B46C1),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF6A1B9A)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Withdraw",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Payment Channels: UPI, Global VISA, Google Pay
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaymentChannelRow(
                        title = "UPI",
                        subtitle = "INR 95 – INR 9,500 · 2.5L Coins = \$1 (₹95)",
                        badgeText = "UPI",
                        badgeBg = Color(0xFF1F2D3D),
                        icon = Icons.Rounded.AccountBalance,
                        tag = "wallet_channel_upi",
                        onClick = { onOpenChannel(TopUpMethod.UPI) }
                    )
                    PaymentChannelRow(
                        title = "Global VISA",
                        subtitle = "USD 1 – USD 100 · 2.5L Coins = \$1",
                        badgeText = "VISA",
                        badgeBg = Color(0xFF1A1F71),
                        icon = Icons.Rounded.CreditCard,
                        tag = "wallet_channel_visa",
                        onClick = { onOpenChannel(TopUpMethod.GLOBAL_VISA) }
                    )
                    PaymentChannelRow(
                        title = "Google Pay",
                        subtitle = "₹95.00 – ₹950.00 · 2.5L Coins = \$1 (₹95)",
                        badgeText = "GPay",
                        badgeBg = Color(0xFF1A73E8),
                        icon = Icons.Rounded.Payment,
                        tag = "wallet_channel_gpay",
                        onClick = { onOpenChannel(TopUpMethod.GOOGLE_PAY) }
                    )
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable(onClick = onOpenCustomerService)
                        .testTag("wallet_customer_service_link")
                ) {
                    Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = WalletPurple, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Consult the customer service", color = WalletPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        } else {
            // COIN DEALER Tab (Live from Firestore `resellers` where status == "VERIFIED")
            if (verifiedDealers.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = WalletGoldEnd, modifier = Modifier.size(44.dp))
                            Text("No Verified Coin Dealers Yet", color = WalletTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text(
                                "Verified dealers added from Admin Panel will appear here for offline top-up & withdrawal.",
                                color = WalletTextMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = onOpenCustomerService,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Apply / Support", fontWeight = FontWeight.Bold)
                                }
                                if (isAdmin) {
                                    Button(
                                        onClick = onOpenAdminDealers,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(containerColor = WalletGoldEnd),
                                        modifier = Modifier.height(48.dp).testTag("wallet_admin_add_dealer_btn")
                                    ) {
                                        Text("+ Add Dealer", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                items(verifiedDealers, key = { it.id.ifBlank { it.name } }) { dealer ->
                    CoinDealerCard(
                        dealer = dealer,
                        onChat = { onChatDealer(dealer) },
                        onWhatsApp = { onWhatsAppDealer(dealer) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentChannelRow(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeBg: Color,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFECEEF3)),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                Surface(shape = RoundedCornerShape(10.dp), color = badgeBg, modifier = Modifier.size(44.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text(badgeText, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Column {
                    Text(title, color = WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(subtitle, color = WalletTextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = WalletTextMuted)
        }
    }
}

@Composable
private fun PaymentChannelGridSheet(
    title: String,
    channel: TopUpMethod,
    packages: List<TopUpPackage>,
    onSelectPackage: (TopUpPackage) -> Unit,
    onClose: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(title, color = WalletTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text("Select a top-up pack", color = WalletTextMuted, fontSize = 12.sp)
            }
            TextButton(onClick = onClose) { Text("Close") }
        }
        packages.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { pkg ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFFBF2),
                        border = BorderStroke(1.2.dp, Color(0xFFFFD54F)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectPackage(pkg) }
                            .testTag("pack_${channel.name.lowercase()}_${pkg.id}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            if (pkg.tag.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (pkg.bonusCoins == 0L) Color(0xFFFF3B30) else Color(0xFFFF9100)
                                ) {
                                    Text(
                                        text = pkg.bonusPercentLabel.ifBlank { pkg.tag },
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(0xFFFFA000), modifier = Modifier.size(22.dp))
                            Text(
                                text = formatFullNumber(pkg.coinsAmount),
                                color = WalletTextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                            Text(
                                text = if (pkg.bonusCoins > 0L) "+${formatFullNumber(pkg.bonusCoins)}" else " ",
                                color = Color(0xFFE65100),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFFFF0D4),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = pkg.priceDisplay,
                                    color = Color(0xFFB45309),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DiamondTabContent(
    profile: UserProfile,
    isBusy: Boolean,
    onOpenRecords: () -> Unit,
    onExchange: (ExchangePackage) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF9C4DFF), Color(0xFFE040FB))))
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("balance:", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFFE1BEE7), modifier = Modifier.size(30.dp))
                                Text(formatFullNumber(profile.diamonds), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.24f),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable(onClick = onOpenRecords)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text("Diamond Record", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Exchange Diamonds to Coins (1L = 82,000 Coins)", color = WalletTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, modifier = Modifier.padding(top = 4.dp))
        }

        items(DiamondExchangePackages, key = { it.id }) { pkg ->
            val canAfford = profile.diamonds >= pkg.diamondsCost
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF9C4DFF), modifier = Modifier.size(22.dp))
                        Text(formatFullNumber(pkg.diamondsCost), color = WalletTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = WalletTextMuted, modifier = Modifier.size(16.dp))
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = WalletGoldEnd, modifier = Modifier.size(20.dp))
                        Text(formatFullNumber(pkg.coinsReward), color = Color(0xFFE65100), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                    Button(
                        onClick = { onExchange(pkg) },
                        enabled = !isBusy && canAfford,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = WalletPurple),
                        modifier = Modifier.height(48.dp).testTag("exchange_${pkg.id}")
                    ) {
                        Text("Swap", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CashTabContent(
    profile: UserProfile,
    withdrawals: List<WithdrawalRequest>,
    pendingWithdrawDiamonds: Long,
    approvedWithdrawDiamonds: Long,
    isBusy: Boolean,
    onOpenPaymentInfo: () -> Unit,
    onOpenRecords: () -> Unit,
    onOpenExchange: () -> Unit,
    onOpenWithdraw: () -> Unit,
    onOpenInfoDialog: () -> Unit,
    onCancelWithdrawal: (WithdrawalRequest) -> Unit,
) {
    val cashOutUsd = String.format(Locale.US, "%.2f", profile.diamonds / POLICY_DIAMONDS_PER_USD.toDouble())
    val appliedUsd = String.format(Locale.US, "%.2f", pendingWithdrawDiamonds / POLICY_DIAMONDS_PER_USD.toDouble())
    val settledUsd = String.format(Locale.US, "%.2f", approvedWithdrawDiamonds / POLICY_DIAMONDS_PER_USD.toDouble())
    val cashOutInr = estimateWithdrawalInr(profile.diamonds)

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onOpenPaymentInfo,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("cash_payment_info_btn")
                ) {
                    Text("Payment Info", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenRecords,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("cash_records_btn")
                ) {
                    Text("Records", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Cream-Gold Cash Out Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFFFF5E0),
                border = BorderStroke(1.2.dp, Color(0xFFFFCC80)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(18.dp)) {
                    Text("Cash out", color = Color(0xFF795548), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("$cashOutUsd$  (₹${formatFullNumber(cashOutInr)})", color = Color(0xFF5D2F00), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Available Diamonds: ${formatFullNumber(profile.diamonds)} · Gifts convert directly to Diamonds", color = Color(0xFF8D6E63), fontSize = 12.sp)
                    Text("Policy rate: 250,000💎 = \$1 = ₹85 (1L exchange = 82,000 coins)", color = Color(0xFFA1887F), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // Exchange to coins & Cash out rows
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Exchange to coins", color = WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Swap diamonds instantly to coins", color = WalletTextMuted, fontSize = 11.sp)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFEDE7F6),
                            modifier = Modifier.height(48.dp).clickable(onClick = onOpenExchange).testTag("cash_exchange_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 18.dp)) {
                                Text("exchange", color = Color(0xFF5E35B1), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cash out", color = WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Official or Coin Seller Offline withdrawal", color = WalletTextMuted, fontSize = 11.sp)
                        }
                        Button(
                            onClick = onOpenWithdraw,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = WalletGoldEnd),
                            modifier = Modifier.height(48.dp).testTag("cash_withdraw_btn")
                        ) {
                            Text("Withdraw", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Info note
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenInfoDialog)
                    .padding(vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = WalletPurple, modifier = Modifier.size(16.dp))
                Text(
                    "Why CAN'T part of dollars be withdrawn as cash? More details >>",
                    color = WalletPurple,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // My withdrawals $ card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(14.dp)) {
                    Text("My withdrawals $", color = WalletTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Text("Applied cash out", color = WalletTextMuted, fontSize = 11.sp)
                            Text("$appliedUsd$", color = WalletGoldEnd, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Cash settled", color = WalletTextMuted, fontSize = 11.sp)
                            Text("$settledUsd$", color = Color(0xFF059669), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                    }
                    Text(
                        "Official withdrawal requests are reviewed and settled within 5 working days. You may cancel any Pending request for an instant Diamond refund.",
                        color = WalletTextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        itemsIndexed(withdrawals, key = { idx, w -> w.id.ifBlank { "wd_$idx" } }) { _, req ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFECEEF3)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val methodLabel = if (req.dealerName.isNotBlank()) "Coin Seller · ${req.dealerName}" else req.method
                        Text(methodLabel, color = WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${formatFullNumber(req.diamondsAmount)}💎 · Est. ₹${req.estimatedInr}", color = WalletTextMuted, fontSize = 11.sp)
                        Text("${req.accountHandle} · ${req.status}", color = statusTintFor(req.status), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    if (req.status == "PENDING" && req.id.isNotBlank()) {
                        OutlinedButton(
                            onClick = { onCancelWithdrawal(req) },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color(0xFFEF4444)),
                            modifier = Modifier.height(48.dp).testTag("cancel_withdrawal_${req.id}")
                        ) {
                            Text("Cancel", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun statusTintFor(status: String): Color = when (status) {
    "APPROVED" -> Color(0xFF059669)
    "REJECTED", "CANCELLED" -> Color(0xFFDC2626)
    else -> Color(0xFFD97706)
}

@Composable
private fun GemTabContent(
    profile: UserProfile,
    onClaimDailyBonus: () -> Unit,
    onGoToCoins: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.Transparent,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF00ACC1), Color(0xFF26C6DA))))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Gem balance", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                        Text(formatFullNumber(profile.diamonds / 10L), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("Gems reflect your VIP/Event bonus standing.", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                }
            }
        }
        Button(
            onClick = onClaimDailyBonus,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = WalletGoldEnd),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("gem_daily_bonus_btn")
        ) {
            Text("Claim Daily Bonus (+${profile.dailyBonusCoins} Coins)", color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
        OutlinedButton(
            onClick = onGoToCoins,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Back to Coins Top-Up", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WithdrawCashSheetContent(
    availableDiamonds: Long,
    paymentMethods: List<PaymentMethodItem>,
    verifiedDealers: List<ResellerListing>,
    isBusy: Boolean,
    onSubmit: (Long, WithdrawalMethod, String, String, String) -> Unit,
) {
    var useDealerOffline by remember { mutableStateOf(false) }
    var selectedMethod by remember { mutableStateOf(WithdrawalMethod.UPI) }
    var selectedDealer by remember { mutableStateOf(verifiedDealers.firstOrNull()) }
    var diamondsText by remember { mutableStateOf("250000") }
    var handle by remember { mutableStateOf(paymentMethods.firstOrNull()?.accountHandle.orEmpty()) }
    val amount = diamondsText.toLongOrNull() ?: 0L

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        Text("Withdraw Diamonds", color = WalletTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Text("Available: ${formatFullNumber(availableDiamonds)} Diamonds (min 100,000 · 250,000💎 = \$1 = ₹85)", color = WalletTextMuted, fontSize = 12.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (!useDealerOffline) WalletGoldEnd else Color(0xFFF1F5F9),
                modifier = Modifier.weight(1f).height(48.dp).clickable { useDealerOffline = false }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Official", color = if (!useDealerOffline) Color.White else WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = if (useDealerOffline) WalletPurple else Color(0xFFF1F5F9),
                modifier = Modifier.weight(1f).height(48.dp).clickable { useDealerOffline = true }.testTag("withdraw_mode_dealer")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Coin Seller Offline", color = if (useDealerOffline) Color.White else WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        if (useDealerOffline) {
            if (verifiedDealers.isEmpty()) {
                Text("No verified Coin Dealers available yet. You can withdraw using Official UPI/Bank/USDT.", color = Color(0xFFDC2626), fontSize = 12.sp)
            } else {
                Text("Choose Verified Coin Seller:", color = WalletTextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                verifiedDealers.forEach { d ->
                    val chosen = selectedDealer?.id == d.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) Color(0xFFEDE7F6) else Color(0xFFF8FAFC),
                        border = BorderStroke(1.2.dp, if (chosen) WalletPurple else Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth().clickable { selectedDealer = d }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
                            Text("${d.countryFlag} ${d.name}", color = WalletTextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(d.currencies, color = WalletTextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(WithdrawalMethod.UPI, WithdrawalMethod.PAYTM, WithdrawalMethod.BANK, WithdrawalMethod.USDT).forEach { m ->
                    val active = selectedMethod == m
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) Color(0xFFFFF3E0) else Color(0xFFF8FAFC),
                        border = BorderStroke(1.2.dp, if (active) WalletGoldEnd else Color(0xFFE2E8F0)),
                        modifier = Modifier.weight(1f).height(48.dp).clickable { selectedMethod = m }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(m.name, color = if (active) WalletGoldEnd else WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = diamondsText,
            onValueChange = { if (it.all(Char::isDigit) && it.length <= 9) diamondsText = it },
            label = { Text("Diamonds Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("withdraw_diamonds_input")
        )
        OutlinedTextField(
            value = handle,
            onValueChange = { if (it.length <= 80) handle = it },
            label = { Text(if (useDealerOffline) "Your UPI / Bank / Paytm / WhatsApp" else "Enter ${selectedMethod.label}") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("withdraw_handle_input")
        )
        if (amount >= 100_000L) {
            Text(
                "Est. Payout: ₹${formatFullNumber(estimateWithdrawalInr(amount))} (~$${String.format(Locale.US, "%.2f", amount / POLICY_DIAMONDS_PER_USD.toDouble())})",
                color = Color(0xFF059669),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        Button(
            onClick = {
                val dealer = if (useDealerOffline) selectedDealer else null
                onSubmit(
                    amount,
                    if (useDealerOffline) WithdrawalMethod.COIN_DEALER else selectedMethod,
                    handle.trim(),
                    dealer?.id.orEmpty(),
                    dealer?.name.orEmpty()
                )
            },
            enabled = !isBusy && amount >= 100_000L && amount <= availableDiamonds && handle.trim().length >= 3 && (!useDealerOffline || selectedDealer != null),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = if (useDealerOffline) WalletPurple else WalletGoldEnd),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("withdraw_submit_button")
        ) {
            Text(if (useDealerOffline) "Request Coin Seller Withdrawal" else "Submit Withdrawal", color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun PaymentMethodsSheetContent(
    paymentMethods: List<PaymentMethodItem>,
    isBusy: Boolean,
    onAdd: (String, String, String, () -> Unit) -> Unit,
    onDelete: (String) -> Unit,
) {
    var type by remember { mutableStateOf("UPI") }
    var label by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        Text("Saved Payment Info", color = WalletTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        paymentMethods.forEach { pm ->
            Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFF8FAFC), border = BorderStroke(1.dp, Color(0xFFE2E8F0)), modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${pm.methodType} · ${pm.label.ifBlank { pm.methodType }}", color = WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(pm.accountHandle, color = WalletTextMuted, fontSize = 12.sp)
                    }
                    IconButton(onClick = { onDelete(pm.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color(0xFFDC2626))
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("UPI", "PAYTM", "BANK").forEach { t ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (type == t) WalletGoldEnd else Color(0xFFF1F5F9),
                    modifier = Modifier.weight(1f).height(48.dp).clickable { type = t }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(t, color = if (type == t) Color.White else WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
        OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Nickname (e.g. Personal UPI)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = handle, onValueChange = { handle = it }, label = { Text("UPI ID / Account / Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                onAdd(type, label.trim(), handle.trim()) {
                    label = ""
                    handle = ""
                }
            },
            enabled = !isBusy && handle.trim().length >= 3,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = WalletGoldEnd),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(4.dp))
            Text("Save Payment Method", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WalletRecordsSheetContent(
    topUps: List<TopUpRequest>,
    withdrawals: List<WithdrawalRequest>,
    gifts: List<GiftTransaction>,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = WalletGoldEnd)
            Text("Wallet Records", color = WalletTextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }
        if (topUps.isEmpty() && withdrawals.isEmpty() && gifts.isEmpty()) {
            Text("No transactions recorded yet.", color = WalletTextMuted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 20.dp))
        }
        if (topUps.isNotEmpty()) {
            Text("Recharge Records", color = WalletGoldEnd, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            topUps.take(15).forEach { t ->
                val who = if (t.dealerName.isNotBlank()) "Dealer: ${t.dealerName}" else t.method
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFFFBF2), modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.padding(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${formatFullNumber(t.coinsAmount + t.bonusCoins)} Coins · $who", color = WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("${t.priceDisplay.ifBlank { "₹${t.priceInr}" }} · ${t.status}", color = statusTintFor(t.status), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        if (withdrawals.isNotEmpty()) {
            Text("Withdrawal Records", color = WalletPurple, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            withdrawals.take(15).forEach { w ->
                val who = if (w.dealerName.isNotBlank()) "Dealer: ${w.dealerName}" else w.method
                Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFF5F3FF), modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.padding(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${formatFullNumber(w.diamondsAmount)}💎 · $who", color = WalletTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Est. ₹${w.estimatedInr} · ${w.status}", color = statusTintFor(w.status), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
