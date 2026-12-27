package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ApprovedSeatLayoutsDefault
import com.example.data.ExtendedRoomCategory
import com.example.data.ExtendedRoomPrivacy
import com.example.data.FullCreateRoomRequest
import com.example.data.RoomEntryEffects
import com.example.data.RoomThemeKey
import com.example.data.RoomWelcomeAnimations
import com.example.data.SupportedCountries
import com.example.data.SupportedLanguages
import com.example.data.UserProfile
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldCard
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipGoldRoyal
import com.example.ui.components.VipGoldTopBar
import com.example.ui.components.VipObsidianBackdrop
import com.example.ui.components.VipTextMuted
import com.example.ui.components.roomCardGradient

@Composable
fun CreateRoomScreen(
    profile: UserProfile?,
    approvedSeatLayouts: List<Int> = ApprovedSeatLayoutsDefault,
    allowInviteOnlyRooms: Boolean = true,
    isBusy: Boolean,
    onCreate: (FullCreateRoomRequest) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeLayouts = remember(approvedSeatLayouts) {
        approvedSeatLayouts.filter { it in listOf(4, 6, 8, 9, 12) }.ifEmpty { ApprovedSeatLayoutsDefault }
    }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var announcement by remember { mutableStateOf("") }
    var welcomeMsg by remember { mutableStateOf("Welcome to my Royal VIP Voice Party!") }
    var category by remember { mutableStateOf(ExtendedRoomCategory.PARTY) }
    var themeKey by remember { mutableStateOf(RoomThemeKey.GOLDEN_KING) }
    var country by remember { mutableStateOf(SupportedCountries.first()) }
    var language by remember { mutableStateOf(SupportedLanguages.first()) }
    var privacy by remember { mutableStateOf(ExtendedRoomPrivacy.PUBLIC) }
    var password by remember { mutableStateOf("") }
    var seatCount by remember(safeLayouts) { mutableIntStateOf(if (8 in safeLayouts) 8 else safeLayouts.first()) }
    var entryEffect by remember { mutableStateOf(RoomEntryEffects.first()) }
    var welcomeAnim by remember { mutableStateOf(RoomWelcomeAnimations.first()) }
    var bgMusic by remember { mutableStateOf("") }
    var allowGuestJoin by remember { mutableStateOf(true) }
    var allowInvites by remember { mutableStateOf(true) }
    var coverUri by remember { mutableStateOf<Uri?>(null) }
    var iconUri by remember { mutableStateOf<Uri?>(null) }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) coverUri = uri
    }
    val iconPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) iconUri = uri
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
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            VipGoldTopBar(
                title = "Create Audio Room",
                subtitle = "VIP Gold 3D · Auto Room ID",
                onBack = onBack,
                backTestTag = "create_room_back_button"
            )

            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Room Cover & Profile Photo (Zero-Permission Photo Picker)
                item {
                    VipGoldCard(contentPadding = 12.dp) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(VipCardDarkElevated)
                                    .clickable { iconPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                                    .testTag("create_room_pick_icon")
                            ) {
                                if (iconUri != null) {
                                    AsyncImage(model = iconUri, contentDescription = "Room Icon", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Room Photo", tint = VipGoldHighlight, modifier = Modifier.size(22.dp))
                                        Text("Photo", fontSize = 9.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(92.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(roomCardGradient(themeKey.name))
                                    .clickable { coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                                    .testTag("create_room_pick_cover")
                            ) {
                                if (coverUri != null) {
                                    AsyncImage(model = coverUri, contentDescription = "Room Cover", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = VipGoldHighlight, modifier = Modifier.size(28.dp))
                                        Text("Upload Room Cover Banner", color = VipGoldHighlight, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Name, Description, Announcement, Welcome Message
                item {
                    VipGoldCard {
                        OutlinedTextField(value = title, onValueChange = { title = it.take(60) }, label = { Text("Room Name / Title *") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth().testTag("create_room_title_input"))
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(value = description, onValueChange = { description = it.take(240) }, label = { Text("About / Description") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(value = announcement, onValueChange = { announcement = it.take(160) }, label = { Text("Room Announcement") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(value = welcomeMsg, onValueChange = { welcomeMsg = it.take(160) }, label = { Text("Welcome Message") }, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                    }
                }

                // 9 Room Categories, Country & Language
                item {
                    VipGoldCard {
                        Text("Room Category (8 Official Types)", fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ExtendedRoomCategory.entries.filter { it != ExtendedRoomCategory.GAMING }) { cat ->
                                val sel = category == cat
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) VipGoldRoyal.copy(alpha = 0.35f) else VipCardDarkElevated,
                                    border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                    modifier = Modifier.clickable { category = cat }.testTag("cat_${cat.name.lowercase()}")
                                ) {
                                    Text("${cat.emoji} ${cat.label}", fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Country", fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SupportedCountries) { c ->
                                val sel = country.code == c.code
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) VipGoldRoyal.copy(alpha = 0.35f) else VipCardDarkElevated,
                                    border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                    modifier = Modifier.clickable { country = c }
                                ) { Text("${c.flag} ${c.name}", fontSize = 11.sp, color = VipGoldHighlight, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Language", fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SupportedLanguages) { lang ->
                                val sel = language == lang
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) VipGoldRoyal.copy(alpha = 0.35f) else VipCardDarkElevated,
                                    border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                    modifier = Modifier.clickable { language = lang }
                                ) { Text(lang, fontSize = 11.sp, color = VipGoldHighlight, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) }
                            }
                        }
                    }
                }

                // Decoration: Background, Entry Effect, Welcome Animation, Music
                item {
                    VipGoldCard {
                        Text("Room Background Theme", fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(RoomThemeKey.entries) { tk ->
                                val sel = themeKey == tk
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                    modifier = Modifier.size(width = 96.dp, height = 46.dp).clip(RoundedCornerShape(12.dp)).background(roomCardGradient(tk.name)).clickable { themeKey = tk }
                                ) { Box(contentAlignment = Alignment.Center) { Text(tk.label.take(12), fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold) } }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Entry Effect", fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(RoomEntryEffects) { fx ->
                                val sel = entryEffect == fx
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) VipGoldRoyal.copy(alpha = 0.35f) else VipCardDarkElevated,
                                    border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                    modifier = Modifier.clickable { entryEffect = fx }
                                ) { Text(fx, fontSize = 11.sp, color = VipGoldHighlight, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Welcome Animation", fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(RoomWelcomeAnimations) { wa ->
                                val sel = welcomeAnim == wa
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) VipGoldRoyal.copy(alpha = 0.35f) else VipCardDarkElevated,
                                    border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                    modifier = Modifier.clickable { welcomeAnim = wa }
                                ) { Text(wa, fontSize = 11.sp, color = VipGoldHighlight, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = bgMusic, onValueChange = { bgMusic = it.take(60) }, label = { Text("Opening Background Music Title (optional)") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth())
                    }
                }

                // Privacy (4 modes) & Admin-Approved Seat Layouts (4/6/8/9/12)
                item {
                    val privacyOptions = if (allowInviteOnlyRooms) ExtendedRoomPrivacy.entries else ExtendedRoomPrivacy.entries.filter { it != ExtendedRoomPrivacy.INVITE_ONLY }
                    VipGoldCard {
                        Text("Room Privacy", fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(privacyOptions) { p ->
                                val sel = privacy == p
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (sel) VipGoldRoyal.copy(alpha = 0.35f) else VipCardDarkElevated,
                                    border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                    modifier = Modifier.clickable { privacy = p }
                                ) { Text(p.label, fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) }
                            }
                        }
                        if (privacy == ExtendedRoomPrivacy.PASSWORD) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(value = password, onValueChange = { password = it.take(16) }, label = { Text("Room Password (min 4 chars)") }, singleLine = true, colors = fieldColors, modifier = Modifier.fillMaxWidth().testTag("create_room_pin_input"))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Approved Seat Layout", fontSize = 11.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            safeLayouts.forEach { cnt ->
                                val sel = seatCount == cnt
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sel) VipGoldRoyal.copy(alpha = 0.35f) else VipCardDarkElevated,
                                    border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                    modifier = Modifier.weight(1f).height(44.dp).clickable { seatCount = cnt }.testTag("create_seat_$cnt")
                                ) { Box(contentAlignment = Alignment.Center) { Text("$cnt", fontSize = 13.sp, color = VipGoldHighlight, fontWeight = FontWeight.Black) } }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Allow Guest Joining", color = Color.White, fontSize = 13.sp)
                            Switch(checked = allowGuestJoin, onCheckedChange = { allowGuestJoin = it }, colors = SwitchDefaults.colors(checkedThumbColor = VipGoldHighlight, checkedTrackColor = VipGoldRoyal))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Allow Room Invitations", color = Color.White, fontSize = 13.sp)
                            Switch(checked = allowInvites, onCheckedChange = { allowInvites = it }, colors = SwitchDefaults.colors(checkedThumbColor = VipGoldHighlight, checkedTrackColor = VipGoldRoyal))
                        }
                    }
                }

                item {
                    VipGoldButton(
                        text = if (isBusy) "Launching Live Room…" else "Create & Enter Live Room",
                        enabled = !isBusy && title.trim().length >= 2 && (privacy != ExtendedRoomPrivacy.PASSWORD || password.trim().length >= 4),
                        testTag = "create_room_submit_button",
                        onClick = {
                            onCreate(
                                FullCreateRoomRequest(
                                    title = title,
                                    description = description,
                                    announcement = announcement,
                                    welcomeMessage = welcomeMsg,
                                    category = category,
                                    themeKey = themeKey,
                                    country = country,
                                    language = language,
                                    privacy = privacy,
                                    password = password,
                                    seatCount = seatCount,
                                    entryEffect = entryEffect,
                                    welcomeAnimation = welcomeAnim,
                                    backgroundMusic = bgMusic,
                                    allowGuestJoin = allowGuestJoin,
                                    allowInvites = allowInvites
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
