package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CSW_MIN_WITHDRAWAL_DIAMONDS
import com.example.data.CoinSellerWithdrawalPresets
import com.example.data.ResellerListing
import com.example.data.UserProfile
import com.example.data.WithdrawalMethod
import com.example.data.WithdrawalRequest
import com.example.data.estimateCswDollars
import java.util.Locale

private val CswPurpleStart = Color(0xFF6A1B9A)
private val CswPurpleEnd = Color(0xFF8E24AA)
private val CswInk = Color(0xFF1F2329)
private val CswMuted = Color(0xFF8C93A3)
private val CswFieldBg = Color(0xFFF3F4F9)

private data class CswPaymentOption(
    val label: String,
    val method: WithdrawalMethod,
    val placeholder: String,
)

private val CswPaymentOptions = listOf(
    CswPaymentOption("UPI", WithdrawalMethod.UPI, "Enter UPI ID / Account Nu..."),
    CswPaymentOption("Bank Transfer", WithdrawalMethod.BANK, "Enter Bank Transfer ID / Ac..."),
    CswPaymentOption("USDT / Binance", WithdrawalMethod.USDT, "Enter USDT TRC20 / Binance ID..."),
    CswPaymentOption("Paytm", WithdrawalMethod.PAYTM, "Enter Paytm ID / Account N..."),
    CswPaymentOption("Google Pay", WithdrawalMethod.UPI, "Enter Google Pay UPI ID..."),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CoinSellerWithdrawalScreen(
    profile: UserProfile,
    sellers: List<ResellerListing>,
    withdrawalHistory: List<WithdrawalRequest>,
    isBusy: Boolean,
    onSubmit: (ResellerListing, Long, WithdrawalMethod, String, String, () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(0) } // 0 = Withdraw, 1 = History
    var selectedSeller by remember { mutableStateOf<ResellerListing?>(null) }
    var showSellerPicker by remember { mutableStateOf(false) }
    var diamondsInput by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf(CswPaymentOptions.first()) }
    var accountHandle by remember { mutableStateOf("") }

    val diamondsAmount = diamondsInput.toLongOrNull() ?: 0L
    val dollarValue = estimateCswDollars(diamondsAmount)

    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FD))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("csw_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CswInk)
                    }
                    Text(
                        text = "Coin Seller Withdrawal",
                        color = CswInk,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                // 2 Tabs: Withdraw | Withdrawal History
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Withdraw", "Withdrawal History").forEachIndexed { idx, label ->
                        val selected = activeTab == idx
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = idx }
                                .padding(top = 10.dp)
                                .testTag(if (idx == 0) "csw_tab_withdraw" else "csw_tab_history")
                        ) {
                            Text(
                                text = label,
                                color = if (selected) CswPurpleStart else CswMuted,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) CswPurpleStart else Color.Transparent)
                            )
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            Column(modifier = Modifier.weight(1f)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Purple Diamonds Balance Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(Color(0xFF4A00B8), Color(0xFF9C4DFF))))
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Available\nDiamonds", color = Color.White.copy(alpha = 0.88f), fontSize = 12.sp, lineHeight = 16.sp)
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(28.dp))
                                Text(
                                    text = formatFullNumber(profile.diamonds),
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Min Withdrawal Diamonds", color = Color.White.copy(alpha = 0.88f), fontSize = 12.sp)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(18.dp))
                                    Text(
                                        text = formatFullNumber(CSW_MIN_WITHDRAWAL_DIAMONDS),
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    // Select Coin Seller Card
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Select Coin Seller", color = CswInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, if (selectedSeller != null) CswPurpleEnd.copy(alpha = 0.5f) else Color(0xFFE5E7EB)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showSellerPicker = true }
                                .testTag("csw_select_seller_card")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                val seller = selectedSeller
                                if (seller == null) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFF3E8FF))
                                    ) {
                                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = CswPurpleStart)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Tap to choose Coin Seller\n(Filter by Country / ID)",
                                        color = CswMuted,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    SmallAvatar(url = seller.avatarUrl, name = seller.name, size = 44)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Coin Seller Name: ${seller.name}",
                                            color = CswInk,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text("Coin Seller ID: ${seller.effectiveSellerId}", color = CswMuted, fontSize = 12.sp)
                                        Text(
                                            text = "Seller Balance: ${formatFullNumber(seller.tradingBalance)}",
                                            color = Color(0xFFD97706),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Pick seller", tint = CswMuted)
                            }
                        }
                    }

                    // Enter Withdrawal Diamonds
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Enter Withdrawal Diamonds", color = CswInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        OutlinedTextField(
                            value = diamondsInput,
                            onValueChange = { diamondsInput = it.filter(Char::isDigit).take(10) },
                            placeholder = { Text("Minimum 250,000 diamonds", color = CswMuted) },
                            leadingIcon = { Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF3B82F6)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = CswPurpleEnd,
                                unfocusedBorderColor = Color(0xFFE5E7EB),
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("csw_diamonds_input")
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CoinSellerWithdrawalPresets.forEach { (amount, label) ->
                                val active = diamondsAmount == amount
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) Color(0xFFF3E8FF) else Color.White,
                                    border = BorderStroke(1.2.dp, if (active) CswPurpleStart else Color(0xFFE5E7EB)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { diamondsInput = amount.toString() }
                                        .testTag("csw_preset_$amount")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        if (active) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = CswPurpleStart, modifier = Modifier.size(14.dp))
                                        }
                                        Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF3B82F6), modifier = Modifier.size(14.dp))
                                        Text(
                                            text = label,
                                            color = if (active) CswPurpleStart else CswInk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Dollar Value ($) Mint Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFECFDF5),
                        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text("Dollar Value (\$)", color = Color(0xFF047857), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "\$${String.format(Locale.US, "%.2f", dollarValue)}",
                                color = Color(0xFF047857),
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp
                            )
                        }
                    }

                    // Payment Method Chips
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Payment Method", color = CswInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CswPaymentOptions.forEach { option ->
                                val active = selectedPayment.label == option.label
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) Color(0xFF5B189A) else Color.White,
                                    border = BorderStroke(1.dp, if (active) Color(0xFF5B189A) else Color(0xFFE5E7EB)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { selectedPayment = option }
                                        .testTag("csw_method_${option.label.replace(" ", "_").lowercase()}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    ) {
                                        if (active) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                        Text(
                                            text = option.label,
                                            color = if (active) Color.White else CswInk,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = accountHandle,
                            onValueChange = { if (it.length <= 80) accountHandle = it },
                            placeholder = { Text(selectedPayment.placeholder, color = CswMuted) },
                            leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = CswInk) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = CswPurpleEnd,
                                unfocusedBorderColor = Color(0xFFE5E7EB),
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("csw_account_input")
                        )
                    }
                }

                // Submit Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isBusy) {
                                val seller = selectedSeller
                                when {
                                    seller == null -> onShowMessage("Please select a Coin Seller first.")
                                    diamondsAmount < CSW_MIN_WITHDRAWAL_DIAMONDS -> onShowMessage("Minimum withdrawal is 250,000 diamonds (\$5.00).")
                                    diamondsAmount > profile.diamonds -> onShowMessage("Not enough Diamonds available.")
                                    accountHandle.trim().length < 3 -> onShowMessage("Please enter your ${selectedPayment.label} details")
                                    else -> onSubmit(
                                        seller,
                                        diamondsAmount,
                                        selectedPayment.method,
                                        selectedPayment.label,
                                        accountHandle.trim()
                                    ) {
                                        diamondsInput = ""
                                        accountHandle = ""
                                        activeTab = 1
                                    }
                                }
                            }
                            .testTag("csw_submit_btn")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(Color(0xFF5B189A), CswPurpleEnd)))
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.4.dp)
                            } else {
                                Text("Submit Withdrawal Request", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        } else {
            // Withdrawal History Tab
            if (withdrawalHistory.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Text("No withdrawal requests yet.", color = CswMuted, fontSize = 14.sp)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    items(withdrawalHistory, key = { it.id.ifBlank { "${it.txnId}_${it.diamondsAmount}" } }) { req ->
                        val statusBg = when (req.status) {
                            "APPROVED" -> Color(0xFFD1FAE5)
                            "REJECTED", "CANCELLED" -> Color(0xFFFEE2E2)
                            else -> Color(0xFFFEF3C7)
                        }
                        val statusFg = when (req.status) {
                            "APPROVED" -> Color(0xFF047857)
                            "REJECTED", "CANCELLED" -> Color(0xFFB91C1C)
                            else -> Color(0xFFB45309)
                        }
                        val statusLabel = if (req.status == "APPROVED") "ACCEPTED" else req.status
                        val usd = if (req.dollarValue > 0.0) req.dollarValue else estimateCswDollars(req.diamondsAmount)

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFECEEF6)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = req.txnId.ifBlank { "WD-${req.id.take(10)}" },
                                        color = CswInk,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(shape = RoundedCornerShape(50), color = statusBg) {
                                        Text(
                                            text = statusLabel,
                                            color = statusFg,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF3B82F6), modifier = Modifier.size(15.dp))
                                    Text(
                                        text = "${formatFullNumber(req.diamondsAmount)} Diamonds • \$${String.format(Locale.US, "%.2f", usd)}",
                                        color = CswInk,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                                if (req.dealerName.isNotBlank()) {
                                    Text(
                                        text = "Coin Seller: ${req.dealerName}${if (req.sellerNumericId.isNotBlank()) " (ID: ${req.sellerNumericId})" else ""}",
                                        color = Color(0xFF4B5563),
                                        fontSize = 12.sp
                                    )
                                }
                                Text(
                                    text = "Method: ${req.method} (${req.accountHandle})",
                                    color = CswMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSellerPicker) {
        ModalBottomSheet(
            onDismissRequest = { showSellerPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            SelectCoinSellerSheetContent(
                sellers = sellers,
                selectedSellerId = selectedSeller?.id.orEmpty(),
                onSelect = { seller ->
                    selectedSeller = seller
                    showSellerPicker = false
                },
                onClose = { showSellerPicker = false }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectCoinSellerSheetContent(
    sellers: List<ResellerListing>,
    selectedSellerId: String,
    onSelect: (ResellerListing) -> Unit,
    onClose: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("All") }

    val countries = remember(sellers) {
        listOf("All") + sellers.map { it.region.ifBlank { "India" } }.distinct()
    }
    val filtered = remember(sellers, query, selectedCountry) {
        val q = query.trim().lowercase()
        sellers.filter { seller ->
            val regionOk = selectedCountry == "All" || seller.region.equals(selectedCountry, ignoreCase = true)
            val queryOk = q.isBlank() ||
                seller.name.lowercase().contains(q) ||
                seller.effectiveSellerId.lowercase().contains(q) ||
                seller.region.lowercase().contains(q)
            regionOk && queryOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select Coin Seller", color = CswInk, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = CswMuted)
            }
        }

        // Country Filter Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            countries.forEach { country ->
                val active = selectedCountry == country
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) Color(0xFFF3E8FF) else Color(0xFFF3F4F6),
                    border = BorderStroke(1.dp, if (active) CswPurpleStart else Color.Transparent),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { selectedCountry = country }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        if (active) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = CswPurpleStart, modifier = Modifier.size(14.dp))
                        }
                        Text(country, color = if (active) CswPurpleStart else CswInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search by Coin Seller ID or Name", color = CswMuted, fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = CswMuted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CswFieldBg,
                unfocusedContainerColor = CswFieldBg,
                focusedBorderColor = CswPurpleEnd,
                unfocusedBorderColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("csw_seller_search_input")
        )

        if (filtered.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)) {
                Text("No verified Coin Sellers found.", color = CswMuted)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().height(340.dp)
            ) {
                items(filtered, key = { it.id }) { seller ->
                    val selected = seller.id == selectedSellerId
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.2.dp, if (selected) CswPurpleStart else Color(0xFFECEEF6)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(seller) }
                            .testTag("csw_seller_row_${seller.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            SmallAvatar(url = seller.avatarUrl, name = seller.name, size = 46)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(seller.name, color = CswInk, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (seller.isOnline) Color(0xFFD1FAE5) else Color(0xFFF3F4F6)
                                    ) {
                                        Text(
                                            text = if (seller.isOnline) "Online" else "Offline",
                                            color = if (seller.isOnline) Color(0xFF047857) else CswMuted,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "ID: ${seller.effectiveSellerId} • ${seller.countryFlag} ${seller.region}",
                                    color = CswMuted,
                                    fontSize = 12.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(16.dp).clip(CircleShape).background(Color(0xFFFFC107))
                                    ) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                    }
                                    Text(
                                        text = "Available Balance: ${formatFullNumber(seller.tradingBalance)}",
                                        color = Color(0xFFD97706),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, if (selected) CswPurpleStart else Color(0xFFD1D5DB), CircleShape)
                                    .background(if (selected) CswPurpleStart else Color.Transparent)
                            ) {
                                if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
