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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContactPage
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CoinTradingRecord
import com.example.data.UserProfile
import com.example.data.WithdrawalRequest
import com.example.data.estimateCswDollars
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TradingBg = Color(0xFFFFFFFF)
private val TradingFieldBg = Color(0xFFF3F4FA)
private val TradingInk = Color(0xFF1A1D26)
private val TradingMuted = Color(0xFF8C93A3)
private val TradingPurpleStart = Color(0xFF7B1FA2)
private val TradingPurpleEnd = Color(0xFF9C4DFF)
private val TradingGoldStart = Color(0xFFFFB300)
private val TradingGoldEnd = Color(0xFFFF6D00)
private val TradingGreen = Color(0xFF10B981)
private val TradingRed = Color(0xFFEF4444)

private enum class CoinTradingView { MAIN, HISTORY, WITHDRAWAL_REQUESTS }

fun formatCompactCoins(value: Long): String = when {
    value >= 1_000_000_000L -> String.format(Locale.US, "%.1fB", value / 1_000_000_000.0).removeSuffix(".0")
    value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000.0).removeSuffix(".0")
    value >= 1_000L -> String.format(Locale.US, "%.0fK", value / 1_000.0)
    else -> value.toString()
}

private fun formatTradeTime(ms: Long?): String {
    if (ms == null || ms <= 0L) return ""
    return SimpleDateFormat("MM/dd/yyyy, hh:mm a", Locale.US).format(Date(ms))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinTradingScreen(
    profile: UserProfile,
    usersForPicker: List<UserProfile>,
    tradingLogs: List<CoinTradingRecord>,
    incomingWithdrawals: List<WithdrawalRequest>,
    sellerListingId: String = "",
    isBusy: Boolean,
    onTransferCoins: (UserProfile, Long, () -> Unit) -> Unit,
    onRespondWithdrawal: (WithdrawalRequest, Boolean) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeView by remember { mutableStateOf(CoinTradingView.MAIN) }
    var cardTabDetails by remember { mutableStateOf(false) }
    var targetIdInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var showUserPicker by remember { mutableStateOf(false) }

    val matchedUser = remember(targetIdInput, usersForPicker) {
        val clean = targetIdInput.trim()
        if (clean.isBlank()) null
        else usersForPicker.firstOrNull {
            it.displayId.equals(clean, ignoreCase = true) ||
                it.numericId.toString() == clean ||
                it.userId == clean
        }
    }

    val pendingRequestsCount = remember(incomingWithdrawals) {
        incomingWithdrawals.count { it.status == "PENDING" }
    }

    BackHandler {
        when (activeView) {
            CoinTradingView.MAIN -> onBack()
            else -> activeView = CoinTradingView.MAIN
        }
    }

    when (activeView) {
        CoinTradingView.HISTORY -> CoinTradingHistorySubScreen(
            logs = tradingLogs,
            onBack = { activeView = CoinTradingView.MAIN },
            modifier = modifier
        )

        CoinTradingView.WITHDRAWAL_REQUESTS -> UserWithdrawalRequestsSubScreen(
            requests = incomingWithdrawals,
            isBusy = isBusy,
            onRespond = onRespondWithdrawal,
            onBack = { activeView = CoinTradingView.MAIN },
            modifier = modifier
        )

        CoinTradingView.MAIN -> Box(
            modifier = modifier
                .fillMaxSize()
                .background(TradingBg)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("coin_trading_back_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TradingInk)
                    }
                    Text(
                        text = "Coin Trading",
                        color = TradingInk,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(48.dp))
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    // Purple Banner: User Withdrawal Requests (Accept / Reject)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { activeView = CoinTradingView.WITHDRAWAL_REQUESTS }
                            .testTag("open_withdrawal_requests_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(Color(0xFF4A00B8), TradingPurpleEnd)))
                                .padding(horizontal = 16.dp, vertical = 15.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                Column {
                                    Text(
                                        text = "User Withdrawal Requests\n(Accept / Reject)",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (pendingRequestsCount > 0) {
                                    Surface(shape = CircleShape, color = Color(0xFFFFC107)) {
                                        Text(
                                            text = "$pendingRequestsCount",
                                            color = Color(0xFF3E2200),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Open", tint = Color.White)
                            }
                        }
                    }

                    // Orange-Gold Coin Trading Balance Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.linearGradient(listOf(TradingGoldStart, TradingGoldEnd)))
                                .padding(18.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (!cardTabDetails) Color.Black.copy(alpha = 0.16f) else Color.Transparent,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { cardTabDetails = false }
                                ) {
                                    Text(
                                        text = "Coin Trading",
                                        color = Color.White.copy(alpha = if (!cardTabDetails) 1f else 0.78f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (cardTabDetails) Color.Black.copy(alpha = 0.16f) else Color.Transparent,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { cardTabDetails = true }
                                ) {
                                    Text(
                                        text = "Coin Trading Details",
                                        color = Color.White.copy(alpha = if (cardTabDetails) 1f else 0.78f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            if (!cardTabDetails) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFFFD54F))
                                                .border(3.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                        ) {
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                        }
                                        Text(
                                            text = formatCompactCoins(profile.coins),
                                            color = Color.White,
                                            fontSize = 34.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.testTag("coin_trading_balance")
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clickable { activeView = CoinTradingView.HISTORY }
                                            .testTag("coin_trading_history_btn")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        ) {
                                            Icon(Icons.Rounded.History, contentDescription = null, tint = TradingGoldEnd, modifier = Modifier.size(16.dp))
                                            Text("History", color = TradingGoldEnd, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            } else {
                                val sentTotal = tradingLogs.filter { it.direction == "OUT" }.sumOf { it.amount }
                                val receivedTotal = tradingLogs.filter { it.direction != "OUT" }.sumOf { it.amount }
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    TradingMiniStat("Exact Coins", formatFullNumber(profile.coins), Modifier.weight(1f))
                                    TradingMiniStat("Sent", formatCompactCoins(sentTotal), Modifier.weight(1f))
                                    TradingMiniStat("Received", formatCompactCoins(receivedTotal), Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Transfer To
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Transfer To", color = Color(0xFF6B7280), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = targetIdInput,
                            onValueChange = { targetIdInput = it.filter { ch -> ch.isLetterOrDigit() || ch == '_' }.take(24) },
                            placeholder = { Text("Enter unique id...", color = TradingMuted) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (matchedUser != null) {
                                        Icon(Icons.Rounded.Check, contentDescription = "Matched user", tint = TradingGreen, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(
                                        onClick = { showUserPicker = true },
                                        modifier = Modifier.testTag("open_select_user_sheet_btn")
                                    ) {
                                        Icon(Icons.Rounded.ContactPage, contentDescription = "Select user", tint = TradingPurpleStart)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = TradingFieldBg,
                                unfocusedContainerColor = TradingFieldBg,
                                focusedBorderColor = TradingPurpleEnd,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = TradingInk,
                                unfocusedTextColor = TradingInk,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("coin_trading_target_id_input")
                        )
                        if (matchedUser != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(start = 4.dp)
                            ) {
                                SmallAvatar(url = matchedUser.avatarUrl, name = matchedUser.displayName, size = 28)
                                Text(
                                    text = matchedUser.displayName,
                                    color = TradingInk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "(ID: ${matchedUser.displayId})",
                                    color = TradingMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Transfer Coin
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Transfer Coin", color = Color(0xFF6B7280), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it.filter(Char::isDigit).take(10) },
                            placeholder = { Text("Please enter coins...", color = TradingMuted) },
                            leadingIcon = {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFC107))
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = TradingFieldBg,
                                unfocusedContainerColor = TradingFieldBg,
                                focusedBorderColor = TradingPurpleEnd,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = TradingInk,
                                unfocusedTextColor = TradingInk,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("coin_trading_amount_input")
                        )
                    }
                }

                // Bottom Transfer Now Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = !isBusy) {
                                val recipient = matchedUser
                                val amount = amountInput.toLongOrNull() ?: 0L
                                when {
                                    recipient == null -> onShowMessage("Please select a valid user ID.")
                                    recipient.userId == profile.userId -> onShowMessage("You cannot transfer coins to yourself.")
                                    amount <= 0L -> onShowMessage("Please enter coins to transfer.")
                                    amount > profile.coins -> onShowMessage("Insufficient coin balance.")
                                    else -> onTransferCoins(recipient, amount) {
                                        targetIdInput = ""
                                        amountInput = ""
                                    }
                                }
                            }
                            .testTag("coin_trading_transfer_now_btn")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(Color(0xFF9C4DFF), Color(0xFF7B1FA2))))
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.4.dp)
                            } else {
                                Text("Transfer Now", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            if (showUserPicker) {
                ModalBottomSheet(
                    onDismissRequest = { showUserPicker = false },
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = Color.White
                ) {
                    SelectUserSheetContent(
                        users = usersForPicker.filter { it.userId != profile.userId },
                        selectedUserId = matchedUser?.userId.orEmpty(),
                        onSelect = { user ->
                            targetIdInput = user.displayId
                            showUserPicker = false
                        },
                        onClose = { showUserPicker = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun TradingMiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.2f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, maxLines = 1)
        }
    }
}

@Composable
private fun SelectUserSheetContent(
    users: List<UserProfile>,
    selectedUserId: String,
    onSelect: (UserProfile) -> Unit,
    onClose: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(users, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) users
        else users.filter {
            it.displayName.lowercase().contains(q) ||
                it.displayId.lowercase().contains(q) ||
                it.numericId.toString().contains(q)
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
            Spacer(modifier = Modifier.width(48.dp))
            Text("Select User", color = TradingInk, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TradingMuted)
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search...", color = TradingMuted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TradingMuted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = TradingFieldBg,
                unfocusedContainerColor = TradingFieldBg,
                focusedBorderColor = TradingPurpleEnd,
                unfocusedBorderColor = Color.Transparent,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("select_user_search_input")
        )

        if (filtered.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)) {
                Text("No matching users found.", color = TradingMuted)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
            ) {
                items(filtered, key = { it.userId }) { user ->
                    val selected = user.userId == selectedUserId
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(user) }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("select_user_row_${user.displayId}")
                    ) {
                        SmallAvatar(url = user.avatarUrl, name = user.displayName, size = 44)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.displayName, color = TradingInk, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("ID : ${user.displayId}", color = TradingMuted, fontSize = 12.sp)
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(2.dp, if (selected) TradingPurpleStart else Color(0xFFD1D5DB), CircleShape)
                                .background(if (selected) TradingPurpleStart else Color.Transparent)
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoinTradingHistorySubScreen(
    logs: List<CoinTradingRecord>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FC))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 4.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("coin_trading_history_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TradingInk)
            }
            Text("Coin Trading History", color = TradingInk, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        }

        if (logs.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("No coin trading records yet.", color = TradingMuted, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(logs, key = { it.id }) { log ->
                    val isOutgoing = log.direction == "OUT"
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFECEEF6)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            SmallAvatar(url = log.counterpartyAvatarUrl, name = log.counterpartyName, size = 44)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (log.direction == "ADMIN_ADD") "Added By Admin" else log.counterpartyName.ifBlank { "User" },
                                    color = TradingInk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subtitle = when {
                                    log.counterpartyNumericId.isNotBlank() && log.direction != "ADMIN_ADD" -> "ID : ${log.counterpartyNumericId}"
                                    else -> formatTradeTime(log.createdAt?.toDate()?.time)
                                }
                                Text(subtitle, color = TradingMuted, fontSize = 12.sp)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isOutgoing) Color(0xFFFEE2E2) else Color(0xFFD1FAE5)
                            ) {
                                Text(
                                    text = "${if (isOutgoing) "-" else "+"} ${formatCompactCoins(log.amount)}",
                                    color = if (isOutgoing) Color(0xFFB91C1C) else Color(0xFF047857),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserWithdrawalRequestsSubScreen(
    requests: List<WithdrawalRequest>,
    isBusy: Boolean,
    onRespond: (WithdrawalRequest, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FC))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 4.dp, vertical = 8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("withdrawal_requests_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TradingInk)
            }
            Text("User Withdrawal Requests", color = TradingInk, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
        }

        if (requests.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("No withdrawal requests assigned yet.", color = TradingMuted, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(requests, key = { it.id.ifBlank { "${it.userId}_${it.txnId}" } }) { req ->
                    val statusColor = when (req.status) {
                        "APPROVED" -> Color(0xFF047857)
                        "REJECTED", "CANCELLED" -> Color(0xFFB91C1C)
                        else -> Color(0xFFB45309)
                    }
                    val statusBg = when (req.status) {
                        "APPROVED" -> Color(0xFFD1FAE5)
                        "REJECTED", "CANCELLED" -> Color(0xFFFEE2E2)
                        else -> Color(0xFFFEF3C7)
                    }
                    val statusLabel = if (req.status == "APPROVED") "ACCEPTED" else req.status
                    val usd = if (req.dollarValue > 0.0) req.dollarValue else estimateCswDollars(req.diamondsAmount)

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFECEEF6)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${req.userName.ifBlank { "User" }} (ID: ${req.userDisplayId.ifBlank { req.userId.take(6) }})",
                                    color = TradingInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(shape = RoundedCornerShape(50), color = statusBg) {
                                    Text(
                                        text = statusLabel,
                                        color = statusColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF3B82F6), modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${formatFullNumber(req.diamondsAmount)} Diamonds • \$${String.format(Locale.US, "%.2f", usd)}",
                                    color = TradingInk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Text(
                                text = "Payment: ${req.method} — ${req.accountHandle}",
                                color = Color(0xFF4B5563),
                                fontSize = 12.sp
                            )
                            Text(
                                text = "Txn ID: ${req.txnId.ifBlank { req.id.take(14) }}",
                                color = TradingMuted,
                                fontSize = 11.sp
                            )
                            if (req.status == "PENDING") {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                                    OutlinedButton(
                                        onClick = { onRespond(req, false) },
                                        enabled = !isBusy,
                                        border = BorderStroke(1.2.dp, TradingRed),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("reject_csw_${req.id}")
                                    ) {
                                        Text("Reject", color = TradingRed, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onRespond(req, true) },
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = TradingGreen),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("accept_csw_${req.id}")
                                    ) {
                                        Text("Accept", color = Color.White, fontWeight = FontWeight.Bold)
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
internal fun SmallAvatar(url: String, name: String, size: Int) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color(0xFFEDE9FE))
    ) {
        if (url.isNotBlank()) {
            AsyncImage(
                model = url,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                Icons.Rounded.AccountCircle,
                contentDescription = name,
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size((size - 4).dp)
            )
        }
    }
}
