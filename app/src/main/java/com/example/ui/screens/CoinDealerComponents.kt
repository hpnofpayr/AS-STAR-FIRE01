package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.CurrencyBitcoin
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.DealerChatMessage
import com.example.data.POLICY_DIAMONDS_PER_USD
import com.example.data.ResellerListing
import com.example.data.TopUpMethod
import com.example.data.TopUpPackage
import com.example.data.UpiTopUpPackages
import com.example.data.UserProfile
import com.example.data.WithdrawalMethod
import com.example.data.estimateWithdrawalInr
import com.example.ui.components.RoleMedalArtwork
import com.example.ui.components.RoleTagArtwork
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import java.text.NumberFormat
import java.util.Locale

fun formatFullNumber(value: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)

fun openWhatsAppForDealer(
    context: Context,
    phoneRaw: String,
    message: String,
    onFallbackCopy: (String) -> Unit,
) {
    val digits = phoneRaw.filter { it.isDigit() }
    val withCode = if (digits.length == 10) "91$digits" else digits
    if (withCode.length < 10) {
        onFallbackCopy(phoneRaw)
        return
    }
    val uri = Uri.parse("https://wa.me/$withCode?text=${Uri.encode(message)}")
    val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val launched = runCatching { context.startActivity(intent) }.isSuccess
    if (!launched) {
        onFallbackCopy(phoneRaw)
    }
}

private data class PayBadgeSpec(
    val shortLabel: String,
    val bg: Color,
    val fg: Color,
    val icon: ImageVector? = null,
)

private fun payBadgeFor(code: String): PayBadgeSpec = when (code.uppercase()) {
    "BANK" -> PayBadgeSpec("BANK", Color(0xFFEFF3F8), Color(0xFF1F2D3D), Icons.Rounded.AccountBalance)
    "UPI" -> PayBadgeSpec("UPI", Color(0xFFF4F6FA), Color(0xFF2B3A67))
    "GPAY" -> PayBadgeSpec("GPay", Color(0xFFFFFFFF), Color(0xFF1A73E8))
    "PHONEPE" -> PayBadgeSpec("Pe", Color(0xFF5F259F), Color.White)
    "PAYTM" -> PayBadgeSpec("Paytm", Color(0xFFE3F5FF), Color(0xFF002970))
    "BINANCE" -> PayBadgeSpec("BNB", Color(0xFFFFF4D1), Color(0xFFC78F00), Icons.Rounded.CurrencyBitcoin)
    "USDT" -> PayBadgeSpec("₮", Color(0xFF26A17B), Color.White)
    "CARD" -> PayBadgeSpec("Card", Color(0xFFF2EDFF), Color(0xFF5E35B1), Icons.Rounded.CreditCard)
    else -> PayBadgeSpec(code.take(4).uppercase(), Color(0xFFF1F2F6), Color(0xFF334155))
}

@Composable
fun DealerPaymentChipsRow(
    methods: List<String>,
    modifier: Modifier = Modifier,
) {
    val clean = if (methods.isEmpty()) listOf("BANK", "UPI", "GPAY", "PHONEPE", "PAYTM", "USDT") else methods
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        items(clean) { code ->
            val spec = payBadgeFor(code)
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = spec.bg,
                border = BorderStroke(0.8.dp, Color(0x22000000))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                ) {
                    if (spec.icon != null) {
                        Icon(spec.icon, contentDescription = null, tint = spec.fg, modifier = Modifier.size(12.dp))
                    }
                    Text(
                        text = spec.shortLabel,
                        color = spec.fg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun CoinDealerCard(
    dealer: ResellerListing,
    onChat: () -> Unit,
    onWhatsApp: () -> Unit,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFECEEF3)),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("coin_dealer_card_${dealer.id.ifBlank { dealer.name }}")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFFD54F), Color(0xFFFF8F00))
                            )
                        )
                        .border(1.5.dp, Color(0xFFFFE57F), CircleShape)
                ) {
                    if (dealer.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = dealer.avatarUrl,
                            contentDescription = dealer.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = dealer.name.take(1).uppercase(),
                            color = Color(0xFF3E2200),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = dealer.name,
                            color = Color(0xFF1F2329),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        RoleMedalArtwork(medalKey = "COIN_SELLER", size = 26.dp)
                        RoleTagArtwork(tagKey = "COIN_SELLER", height = 20.dp)
                        Text(dealer.countryFlag.ifBlank { "🇮🇳" }, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(2.dp))
                        val isOnline = dealer.isOnline
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isOnline) Color(0xFFECFDF5) else Color(0xFFF1F5F9),
                            border = BorderStroke(0.8.dp, if (isOnline) Color(0xFF6EE7B7) else Color(0xFFCBD5E1))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isOnline) Color(0xFF10B981) else Color(0xFF94A3B8))
                                )
                                Text(
                                    text = if (isOnline) "Online" else "Offline",
                                    color = if (isOnline) Color(0xFF047857) else Color(0xFF64748B),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "ID: ${dealer.effectiveSellerId}",
                        color = Color(0xFF5B189A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${formatFullNumber(dealer.ordersLast3Days)} orders have been dealt in the last 3 days",
                        color = Color(0xFF8C939D),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Total sold ${dealer.totalSoldLabel.ifBlank { "0+ coins" }}",
                            color = Color(0xFF8C939D),
                            fontSize = 11.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFFF8E1),
                            border = BorderStroke(0.8.dp, Color(0xFFFFD54F))
                        ) {
                            Text(
                                text = "Available Balance: ${formatFullNumber(dealer.tradingBalance)}",
                                color = Color(0xFFB45309),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (onEdit != null) {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_dealer_${dealer.id}")) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit dealer", tint = Color(0xFF6E3EFF))
                    }
                }
            }

            DealerPaymentChipsRow(methods = dealer.paymentMethods)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Currency: ${dealer.currencies.ifBlank { "INR, USDT" }}",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF9C5CFF),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(onClick = onChat)
                            .testTag("dealer_chat_btn_${dealer.id.ifBlank { dealer.name }}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Icon(Icons.Rounded.ChatBubble, contentDescription = "Chat", tint = Color.White, modifier = Modifier.size(15.dp))
                            Text("Chat", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF25D366),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable(onClick = onWhatsApp)
                            .testTag("dealer_whatsapp_btn_${dealer.id.ifBlank { dealer.name }}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = "WhatsApp", tint = Color.White, modifier = Modifier.size(15.dp))
                            Text("WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LimitedTimeFirstPackDialog(
    onDismiss: () -> Unit,
    onRecharge: () -> Unit,
) {
    var remainingSeconds by remember { mutableLongStateOf(12L * 3600L + 5L * 60L + 42L) }
    LaunchedEffect(Unit) {
        while (remainingSeconds > 0L) {
            delay(1000L)
            remainingSeconds--
        }
    }
    val days = remainingSeconds / 86400L
    val hours = (remainingSeconds % 86400L) / 3600L
    val mins = (remainingSeconds % 3600L) / 60L
    val secs = remainingSeconds % 60L

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF1F160E),
                    border = BorderStroke(1.8.dp, Color(0xFFFFD54F)),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 380.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF4B3012), Color(0xFF1F150E), Color(0xFF140D08))
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    ) {
                        Text(
                            text = "Limited-Time Recharge Benefits",
                            color = Color(0xFFFFE57F),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(days, hours, mins, secs).forEachIndexed { idx, value ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF3A2815),
                                    border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%02d", value),
                                        color = Color(0xFFFFE57F),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (idx < 3) {
                                    Text(":", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // VIP2 x5 Days Spotlight
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF2D1E10),
                            border = BorderStroke(1.dp, Color(0xFFFFC107).copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(34.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("VIP2 Privilege", color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    Text("x5 Days · Entry Badge & Frame", color = Color(0xFFD7C2A3), fontSize = 11.sp)
                                }
                            }
                        }

                        // 5 Reward Tiles (3 + 2 grid)
                        val tiles = listOf(
                            Triple("Coins", "250K", Icons.Rounded.MonetizationOn),
                            Triple("Entrance", "24M · x3d", Icons.Rounded.DirectionsCar),
                            Triple("Theme", "18M · x5d", Icons.Rounded.Palette),
                            Triple("Frame", "18M · x5d", Icons.Rounded.AutoAwesome),
                            Triple("Fireworks", "18M · x5d", Icons.Rounded.Diamond),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            tiles.take(3).forEach { (title, sub, icon) ->
                                FirstPackRewardTile(title, sub, icon, modifier = Modifier.weight(1f))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                            tiles.drop(3).forEach { (title, sub, icon) ->
                                FirstPackRewardTile(title, sub, icon, modifier = Modifier.weight(1f))
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onRecharge,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xFFFFE57F), Color(0xFFFFB300), Color(0xFFFF8F00))),
                                    RoundedCornerShape(50)
                                )
                                .testTag("first_pack_recharge_button")
                        ) {
                            Text(
                                text = "Recharge 1 USD",
                                color = Color(0xFF3E2200),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                        Text(
                            text = "Total value \$30+ gift package · Once per account",
                            color = Color(0xFFBFA888),
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = CircleShape,
                    color = Color(0x88000000),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onDismiss)
                        .testTag("first_pack_close_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun FirstPackRewardTile(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF302011),
        border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
        ) {
            Icon(icon, contentDescription = title, tint = Color(0xFFFFD54F), modifier = Modifier.size(22.dp))
            Text(value, color = Color(0xFFFFE57F), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(title, color = Color(0xFFD7C2A3), fontSize = 10.sp, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinSellerChatOverlay(
    dealer: ResellerListing,
    profile: UserProfile,
    isBusy: Boolean,
    onObserveMessages: (String) -> Flow<List<DealerChatMessage>>,
    onSendMessage: (dealerId: String, text: String, msgType: String, onDone: () -> Unit) -> Unit,
    onSubmitTopUp: (TopUpPackage, TopUpMethod, String, String, String, () -> Unit) -> Unit,
    onSubmitWithdrawal: (Long, WithdrawalMethod, String, String, String, () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val dealerId = dealer.id.ifBlank { dealer.name }
    val messagesFlow = remember(dealerId) { onObserveMessages(dealerId) }
    val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val listState = rememberLazyListState()
    val pagerState = rememberPagerState(pageCount = { 2 })
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var draftText by remember { mutableStateOf("") }
    var showOfflineTopUpSheet by remember { mutableStateOf(false) }
    var showOfflineWithdrawSheet by remember { mutableStateOf(false) }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
        }
    }

    BackHandler(onBack = onDismiss)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F6FA))
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header (Avatar + Name + Coinseller badge + WhatsApp/Copy)
            Surface(color = Color.White, shadowElevation = 2.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                ) {
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("dealer_chat_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFF1F2329))
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFFFFD54F), Color(0xFFFF8F00))))
                    ) {
                        Text(dealer.name.take(1).uppercase(), color = Color(0xFF3E2200), fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(dealer.name, color = Color(0xFF1F2329), fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            RoleMedalArtwork(medalKey = "COIN_SELLER", size = 22.dp)
                            RoleTagArtwork(tagKey = "COIN_SELLER", height = 18.dp)
                        }
                        Text(
                            text = dealer.effectiveWhatsApp.ifBlank { "Official Coin Dealer" },
                            color = Color(0xFF64748B),
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(dealer.effectiveWhatsApp))
                            onShowMessage("Copied WhatsApp: ${dealer.effectiveWhatsApp}")
                        },
                        modifier = Modifier.testTag("dealer_chat_copy_wa")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy WhatsApp", tint = Color(0xFF6E3EFF), modifier = Modifier.size(19.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF25D366),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable {
                                openWhatsAppForDealer(
                                    context = context,
                                    phoneRaw = dealer.effectiveWhatsApp,
                                    message = "Hi ${dealer.name}, I want to recharge/withdraw AS Star Fire coins (ID: ${profile.displayId}).",
                                    onFallbackCopy = { raw ->
                                        clipboard.setText(AnnotatedString(raw))
                                        onShowMessage("Copied WhatsApp: $raw")
                                    }
                                )
                            }
                            .testTag("dealer_chat_whatsapp_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }

            // Carousel 1/2: Deal Rate Card & UPI QR Card
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                    if (page == 0) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF2C1B4E),
                            modifier = Modifier.fillMaxWidth().height(126.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(Color(0xFF3E1F7A), Color(0xFF8B3DFF))))
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
                                        Text("${dealer.countryFlag} ${dealer.name} · Official Rate", color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    }
                                    Text(
                                        text = dealer.rateNote.ifBlank { "Offline instant coin top-up & fast withdrawal · ${dealer.currencies}" },
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        maxLines = 2
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    DealerPaymentChipsRow(methods = dealer.paymentMethods)
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF103B2A),
                            modifier = Modifier.fillMaxWidth().height(126.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(Color(0xFF0E4D36), Color(0xFF198754))))
                                    .padding(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                    Text("Payment / UPI Details", color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    Text(
                                        text = dealer.upiId.ifBlank { "Ask dealer in chat for UPI / Bank details" },
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 2
                                    )
                                    if (dealer.upiId.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color.White.copy(alpha = 0.2f),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clickable {
                                                    clipboard.setText(AnnotatedString(dealer.upiId))
                                                    onShowMessage("Copied UPI ID: ${dealer.upiId}")
                                                }
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UPI", tint = Color.White, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Copy UPI", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                Icon(Icons.Rounded.QrCode2, contentDescription = "QR Payment", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(56.dp))
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x99000000),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / 2",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            // Messages List (Welcome + Real-Time Firestore messages)
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                item {
                    ChatBubbleItem(
                        senderLabel = dealer.name,
                        text = dealer.welcomeMessage.ifBlank { "Welcome to my coin shop! Send payment screenshot or tap Offline Top-Up below." },
                        isMine = false,
                        isSystemOrder = false
                    )
                }
                items(messages, key = { it.id.ifBlank { "${it.senderId}_${it.text.hashCode()}" } }) { msg ->
                    val isMine = msg.senderId == profile.userId && !msg.isFromDealer
                    ChatBubbleItem(
                        senderLabel = if (isMine) "You" else msg.senderName.ifBlank { dealer.name },
                        text = msg.text,
                        isMine = isMine,
                        isSystemOrder = msg.msgType != "TEXT"
                    )
                }
            }

            // Quick Action Pills above input
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFF3E0),
                    border = BorderStroke(1.dp, Color(0xFFFFA000)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { showOfflineTopUpSheet = true }
                        .testTag("dealer_chat_offline_topup_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Offline Top-Up", color = Color(0xFFE65100), fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFEDE7F6),
                    border = BorderStroke(1.dp, Color(0xFF7C4DFF)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { showOfflineWithdrawSheet = true }
                        .testTag("dealer_chat_offline_withdraw_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = Color(0xFF5E35B1), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Seller Withdraw", color = Color(0xFF5E35B1), fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }

            // Input bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = draftText,
                    onValueChange = { if (it.length <= 280) draftText = it },
                    placeholder = { Text("Message ${dealer.name}…", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF9C5CFF),
                        unfocusedBorderColor = Color(0xFFDDE1E8),
                        focusedTextColor = Color(0xFF1F2329),
                        unfocusedTextColor = Color(0xFF1F2329),
                    ),
                    modifier = Modifier.weight(1f).testTag("dealer_chat_input")
                )
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF9C5CFF),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(enabled = !isBusy && draftText.isNotBlank()) {
                            val toSend = draftText.trim()
                            onSendMessage(dealerId, toSend, "TEXT") {
                                draftText = ""
                            }
                        }
                        .testTag("dealer_chat_send_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }

    if (showOfflineTopUpSheet) {
        ModalBottomSheet(
            onDismissRequest = { showOfflineTopUpSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            OfflineDealerTopUpSheetContent(
                dealer = dealer,
                isBusy = isBusy,
                onSubmit = { pkg, utr ->
                    onSubmitTopUp(pkg, TopUpMethod.COIN_DEALER, utr, dealerId, dealer.name) {
                        onSendMessage(
                            dealerId,
                            "Offline Top-Up Request: ${formatFullNumber(pkg.coinsAmount)} coins (${pkg.priceDisplay}) · UTR/Ref: ${utr.ifBlank { "Shared on WhatsApp" }}",
                            "TOPUP_ORDER"
                        ) {}
                        showOfflineTopUpSheet = false
                    }
                }
            )
        }
    }

    if (showOfflineWithdrawSheet) {
        ModalBottomSheet(
            onDismissRequest = { showOfflineWithdrawSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color.White
        ) {
            OfflineDealerWithdrawSheetContent(
                dealer = dealer,
                availableDiamonds = profile.diamonds,
                isBusy = isBusy,
                onSubmit = { diamonds, handle ->
                    onSubmitWithdrawal(diamonds, WithdrawalMethod.COIN_DEALER, handle, dealerId, dealer.name) {
                        onSendMessage(
                            dealerId,
                            "Coin Seller Withdrawal: ${formatFullNumber(diamonds)}💎 (Est. ₹${formatFullNumber(estimateWithdrawalInr(diamonds))}) · Payout: $handle",
                            "WITHDRAW_ORDER"
                        ) {}
                        showOfflineWithdrawSheet = false
                    }
                }
            )
        }
    }
}

@Composable
private fun ChatBubbleItem(
    senderLabel: String,
    text: String,
    isMine: Boolean,
    isSystemOrder: Boolean,
) {
    Row(
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = when {
                isSystemOrder -> Color(0xFFFFF8E1)
                isMine -> Color(0xFF9C5CFF)
                else -> Color.White
            },
            border = if (isSystemOrder) BorderStroke(1.dp, Color(0xFFFFB300)) else null,
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                if (!isMine || isSystemOrder) {
                    Text(
                        text = senderLabel,
                        color = if (isSystemOrder) Color(0xFFB45309) else Color(0xFF64748B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = text,
                    color = if (isMine && !isSystemOrder) Color.White else Color(0xFF1F2329),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun OfflineDealerTopUpSheetContent(
    dealer: ResellerListing,
    isBusy: Boolean,
    onSubmit: (TopUpPackage, String) -> Unit,
) {
    var selectedPkg by remember { mutableStateOf(UpiTopUpPackages.first()) }
    var utrNote by remember { mutableStateOf("") }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        Text("Offline Top-Up via ${dealer.name}", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color(0xFF1F2329))
        if (dealer.upiId.isNotBlank()) {
            Text("Dealer UPI: ${dealer.upiId}", color = Color(0xFF5E35B1), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Text("Select Coin Package", color = Color(0xFF64748B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        UpiTopUpPackages.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { pkg ->
                    val selected = selectedPkg.id == pkg.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) Color(0xFFFFF8E1) else Color(0xFFF8F9FB),
                        border = BorderStroke(1.3.dp, if (selected) Color(0xFFFFA000) else Color(0xFFE5E7EB)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedPkg = pkg }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(formatFullNumber(pkg.coinsAmount), color = Color(0xFF1F2329), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                            Text(pkg.priceDisplay, color = Color(0xFFE65100), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            if (pkg.bonusPercentLabel.isNotBlank()) {
                                Text("${pkg.bonusPercentLabel} (+${formatFullNumber(pkg.bonusCoins)})", color = Color(0xFF059669), fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
        OutlinedTextField(
            value = utrNote,
            onValueChange = { if (it.length <= 80) utrNote = it },
            label = { Text("Payment UTR / Reference ID") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onSubmit(selectedPkg, utrNote.trim()) },
            enabled = !isBusy,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF8F00)),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Submit Offline Top-Up", color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun OfflineDealerWithdrawSheetContent(
    dealer: ResellerListing,
    availableDiamonds: Long,
    isBusy: Boolean,
    onSubmit: (Long, String) -> Unit,
) {
    var diamondsText by remember { mutableStateOf("250000") }
    var payoutHandle by remember { mutableStateOf("") }
    val amount = diamondsText.toLongOrNull() ?: 0L

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        Text("Coin Seller Withdrawal (${dealer.name})", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color(0xFF1F2329))
        Text("Available: ${formatFullNumber(availableDiamonds)} Diamonds · 250,000💎 = \$1 = ₹85", color = Color(0xFF5E35B1), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        OutlinedTextField(
            value = diamondsText,
            onValueChange = { if (it.all(Char::isDigit) && it.length <= 9) diamondsText = it },
            label = { Text("Diamonds (min 100,000)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = payoutHandle,
            onValueChange = { if (it.length <= 80) payoutHandle = it },
            label = { Text("Your UPI / Bank / Paytm / WhatsApp") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (amount >= 100_000L) {
            Text(
                "Estimated payout: ₹${formatFullNumber(estimateWithdrawalInr(amount))} (~$${String.format(Locale.US, "%.2f", amount / POLICY_DIAMONDS_PER_USD.toDouble())})",
                color = Color(0xFF059669),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
        Button(
            onClick = { onSubmit(amount, payoutHandle.trim()) },
            enabled = !isBusy && amount >= 100_000L && amount <= availableDiamonds && payoutHandle.trim().length >= 3,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF)),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Request Coin Seller Withdrawal", color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
    }
}
