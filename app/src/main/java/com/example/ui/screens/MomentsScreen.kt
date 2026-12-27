package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AvatarFrame
import com.example.data.MomentMoodTags
import com.example.data.MomentPost
import com.example.ui.components.LevelBadge
import com.example.ui.components.UserAvatar
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireBg
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireOutline
import com.example.ui.theme.StarFireSurface
import com.example.ui.theme.StarFireSurfaceVariant
import com.example.ui.theme.StarFireTextMuted
import com.example.ui.theme.StarFireTextPrimary
import com.example.ui.theme.StarFireTextSecondary
import com.example.ui.theme.StarFireViolet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MomentsScreen(
    momentsState: UiState<List<MomentPost>>,
    currentUserId: String,
    isBusy: Boolean,
    onCreateMoment: (text: String, moodTag: String, onDone: () -> Unit) -> Unit,
    onToggleLike: (MomentPost) -> Unit,
    onDeleteMoment: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showComposer by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        com.example.ui.components.RoyalCastleBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column {
                Text("Moments", style = MaterialTheme.typography.headlineMedium, color = StarFireTextPrimary)
                Text("Share your party vibes & wins", style = MaterialTheme.typography.bodySmall, color = StarFireTextSecondary)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(StarFireCoral, StarFireFlame)))
                    .clickable { showComposer = true }
                    .testTag("post_moment_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Post", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }

        when (momentsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = StarFireCoral)
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(momentsState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            is UiState.Success -> {
                if (momentsState.data.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = StarFireSurface,
                            border = BorderStroke(1.dp, StarFireOutline)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(28.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .background(StarFireViolet.copy(alpha = 0.14f))
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StarFireViolet, modifier = Modifier.size(30.dp))
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("No moments yet", style = MaterialTheme.typography.titleLarge, color = StarFireTextPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Be the first to share a party update!", style = MaterialTheme.typography.bodyMedium, color = StarFireTextMuted)
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { showComposer = true },
                                    shape = RoundedCornerShape(24.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = StarFireCoral)
                                ) {
                                    Text("Share First Moment")
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(momentsState.data, key = { it.id }) { post ->
                            MomentPostCard(
                                post = post,
                                currentUserId = currentUserId,
                                onToggleLike = { onToggleLike(post) },
                                onDelete = { onDeleteMoment(post.id) }
                            )
                        }
                    }
                }
            }
        }
        }
    }

    if (showComposer) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showComposer = false },
            sheetState = sheetState,
            containerColor = StarFireSurface
        ) {
            var text by remember { mutableStateOf("") }
            var selectedTag by remember { mutableStateOf(MomentMoodTags.first()) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text("Share a Moment", style = MaterialTheme.typography.headlineSmall, color = StarFireTextPrimary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 280) text = it },
                    placeholder = { Text("What's happening at your party tonight?") },
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = StarFireCoral,
                        unfocusedBorderColor = StarFireOutline
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("moment_text_input")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Mood Tag", style = MaterialTheme.typography.labelLarge, color = StarFireTextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MomentMoodTags) { tag ->
                        val active = tag == selectedTag
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) StarFireCoral else StarFireSurfaceVariant,
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { selectedTag = tag }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text("#$tag", style = MaterialTheme.typography.labelMedium, color = if (active) Color.White else StarFireTextPrimary)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        onCreateMoment(text.trim(), selectedTag) { showComposer = false }
                    },
                    enabled = text.trim().isNotEmpty() && !isBusy,
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StarFireCoral),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_moment_button")
                ) {
                    if (isBusy) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    else Text("Publish Moment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MomentPostCard(
    post: MomentPost,
    currentUserId: String,
    onToggleLike: () -> Unit,
    onDelete: () -> Unit,
) {
    val isLiked = post.likedBy.contains(currentUserId)
    val isOwner = post.authorId == currentUserId

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = StarFireSurface,
        border = BorderStroke(1.dp, StarFireOutline),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                UserAvatar(
                    avatarUrl = post.authorAvatarUrl,
                    name = post.authorName,
                    size = 44.dp,
                    frame = AvatarFrame.safeValueOf(post.authorFrame),
                    ringWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(post.authorName, style = MaterialTheme.typography.titleSmall, color = StarFireTextPrimary, fontWeight = FontWeight.Bold)
                        LevelBadge(level = post.authorLevel.toInt().coerceIn(1, 100))
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StarFireViolet.copy(alpha = 0.10f),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = "#${post.moodTag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarFireViolet,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                if (isOwner) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete moment", tint = StarFireTextMuted)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(post.text, style = MaterialTheme.typography.bodyLarge, color = StarFireTextPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isLiked) StarFireCoral.copy(alpha = 0.12f) else StarFireSurfaceVariant,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onToggleLike)
                        .testTag("like_moment_${post.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (isLiked) StarFireCoral else StarFireTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = post.likeCount.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLiked) StarFireCoral else StarFireTextSecondary
                        )
                    }
                }
            }
        }
    }
}
