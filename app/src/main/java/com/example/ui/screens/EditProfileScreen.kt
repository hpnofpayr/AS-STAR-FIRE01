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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AvatarFrame
import com.example.data.CountryOption
import com.example.data.ProfileBackgroundCatalog
import com.example.data.ProfileBadge
import com.example.data.ProfileTag
import com.example.data.SupportedCountries
import com.example.data.UserProfile
import com.example.ui.components.AnimatedGoldFrameAvatar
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

@Composable
fun EditProfileScreen(
    profile: UserProfile?,
    isBusy: Boolean,
    onSave: (
        displayName: String,
        bio: String,
        country: CountryOption,
        gender: String,
        profileBgKey: String,
        avatarUrl: String,
        frame: AvatarFrame,
        tag: ProfileTag,
        badge: ProfileBadge,
        onDone: () -> Unit,
    ) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var bio by remember(profile?.bio) { mutableStateOf(profile?.bio.orEmpty()) }
    var selectedCountry by remember(profile?.country) {
        mutableStateOf(SupportedCountries.firstOrNull { it.name == profile?.country } ?: SupportedCountries.first())
    }
    var gender by remember(profile?.gender) { mutableStateOf(profile?.gender ?: "Prefer not to say") }
    var bgKey by remember(profile?.profileBgKey) { mutableStateOf(profile?.profileBgKey ?: "GOLD_IMPERIAL") }
    var selectedFrame by remember(profile?.activeFrame) { mutableStateOf(profile?.safeFrame ?: AvatarFrame.GOLD) }
    var selectedTag by remember(profile?.activeTag) { mutableStateOf(profile?.safeTag ?: ProfileTag.HOST) }
    var selectedBadge by remember(profile?.activeBadge) { mutableStateOf(profile?.safeBadge ?: ProfileBadge.MIC_PRO) }
    var previewPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker with preview before saving
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) previewPhotoUri = uri
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = VipGoldBright,
        unfocusedBorderColor = VipGoldDeep,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = VipGoldBright,
        unfocusedLabelColor = VipTextMuted,
        cursorColor = VipGoldBright
    )

    BackHandler(onBack = onBack)

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(bgKey = bgKey)

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            VipGoldTopBar(
                title = "Edit Profile",
                subtitle = "Preview Before Saving",
                onBack = onBack,
                backTestTag = "edit_profile_back_button"
            )

            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Avatar Photo Picker + Live Frame Preview
                item {
                    VipGoldCard(contentPadding = 16.dp) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            AnimatedGoldFrameAvatar(
                                avatarUrl = previewPhotoUri?.toString() ?: profile?.avatarUrl.orEmpty(),
                                name = name.ifBlank { "Star" },
                                frame = selectedFrame,
                                size = 90.dp,
                                onClick = {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = VipCardDarkElevated,
                                border = BorderStroke(1.dp, VipGoldRoyal),
                                modifier = Modifier
                                    .height(42.dp)
                                    .clickable {
                                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .testTag("edit_profile_pick_photo")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = "Pick Photo", tint = VipGoldBright, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (previewPhotoUri != null) "Change Preview Photo" else "Upload Profile Photo", color = VipGoldHighlight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (previewPhotoUri != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Preview ready — tap Save Changes below", fontSize = 10.sp, color = VipGoldBright)
                            }
                        }
                    }
                }

                // Username & Bio
                item {
                    VipGoldCard {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it.take(24)
                                nameError = if (name.trim().length < 3) "Username must be 3–24 characters." else null
                            },
                            label = { Text("Username") },
                            isError = nameError != null,
                            supportingText = { Text(nameError ?: "${name.length}/24 characters", color = if (nameError != null) Color(0xFFFF5277) else VipTextMuted) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it.take(160) },
                            label = { Text("Biography") },
                            supportingText = { Text("${bio.length}/160", color = VipTextMuted) },
                            maxLines = 3,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("edit_profile_bio_input")
                        )
                    }
                }

                // Country & Gender
                item {
                    VipGoldCard {
                        Text("Country & Flag", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SupportedCountries) { c ->
                                val sel = selectedCountry.code == c.code
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (sel) VipGoldRoyal.copy(alpha = 0.28f) else VipCardDarkElevated,
                                    border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                    modifier = Modifier.clickable { selectedCountry = c }.padding(0.dp)
                                ) {
                                    Text("${c.flag} ${c.name}", color = if (sel) VipGoldHighlight else Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Gender", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf("Male", "Female", "Prefer not to say").forEach { g ->
                                val sel = gender == g
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (sel) VipGoldRoyal.copy(alpha = 0.28f) else VipCardDarkElevated,
                                    border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                                    modifier = Modifier.weight(1f).height(42.dp).clickable { gender = g }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(g, fontSize = 11.sp, color = if (sel) VipGoldHighlight else Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Profile Background Picker
                item {
                    VipGoldCard {
                        Text("Profile Background", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ProfileBackgroundCatalog) { bg ->
                                val sel = bgKey == bg.key
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(width = 116.dp, height = 64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(Color(bg.startHex), Color(bg.midHex), Color(bg.endHex))))
                                        .clickable { bgKey = bg.key }
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        if (sel) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VipGoldBright, modifier = Modifier.size(18.dp))
                                        Text(bg.label, fontSize = 10.sp, color = VipGoldHighlight, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Equip Frames / Badges / Tags
                item {
                    VipGoldCard {
                        Text("Equip Frame", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AvatarFrame.entries) { f ->
                                SelectChipPill(f.label, selectedFrame == f) { selectedFrame = f }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Equip Badge", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ProfileBadge.entries) { b ->
                                SelectChipPill("${b.iconEmoji} ${b.label}".trim(), selectedBadge == b) { selectedBadge = b }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Equip Tag", style = MaterialTheme.typography.labelLarge, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ProfileTag.entries) { t ->
                                SelectChipPill(t.label, selectedTag == t) { selectedTag = t }
                            }
                        }
                    }
                }

                // Save Button
                item {
                    VipGoldButton(
                        text = if (isBusy) "Saving…" else "Save Changes",
                        enabled = !isBusy && name.trim().length >= 3,
                        testTag = "edit_profile_save_button",
                        onClick = {
                            if (name.trim().length < 3) {
                                nameError = "Username must be at least 3 characters."
                                return@VipGoldButton
                            }
                            onSave(
                                name.trim(),
                                bio.trim(),
                                selectedCountry,
                                gender,
                                bgKey,
                                previewPhotoUri?.toString() ?: profile?.avatarUrl.orEmpty(),
                                selectedFrame,
                                selectedTag,
                                selectedBadge,
                                onBack
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) VipGoldRoyal.copy(alpha = 0.28f) else VipCardDarkElevated,
        border = BorderStroke(1.dp, if (selected) VipGoldHighlight else VipGoldDeep),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(label, fontSize = 11.sp, color = if (selected) VipGoldHighlight else Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
    }
}
