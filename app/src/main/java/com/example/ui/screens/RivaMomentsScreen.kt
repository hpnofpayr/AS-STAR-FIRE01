package com.example.ui.screens

import android.Manifest
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.AvatarFrame
import com.example.data.FollowerEdge
import com.example.data.MomentComment
import com.example.data.MomentMoodTags
import com.example.data.MomentPost
import com.example.data.UserProfile
import com.example.ui.components.AnimatedGoldFrameAvatar
import com.example.ui.components.VipCardDarkElevated
import com.example.ui.components.VipEmptyStateCard
import com.example.ui.components.VipGoldBright
import com.example.ui.components.VipGoldButton
import com.example.ui.components.VipGoldCard
import com.example.ui.components.VipGoldDeep
import com.example.ui.components.VipGoldHighlight
import com.example.ui.components.VipGoldRoyal
import com.example.ui.components.VipLevelPill
import com.example.ui.components.VipObsidianBackdrop
import com.example.ui.components.VipTextMuted
import com.example.ui.state.UiState
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireEmerald

@Composable
fun RivaMomentsScreen(
    profile: UserProfile?,
    momentsState: UiState<List<MomentPost>>,
    following: List<FollowerEdge>,
    activeComments: List<MomentComment>,
    isBusy: Boolean,
    onCreateMoment: (String, String, () -> Unit) -> Unit,
    onToggleLike: (MomentPost) -> Unit,
    onDeleteMoment: (String) -> Unit,
    onToggleFollow: (String, String, Boolean) -> Unit,
    onBindComments: (String) -> Unit,
    onAddComment: (String, String, String) -> Unit,
    onReportPost: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(1) } // 0=Following, 1=Discover, 2=Nearby
    var nearbyGranted by remember { mutableStateOf(false) }
    var showComposer by remember { mutableStateOf(false) }
    var commentTarget by remember { mutableStateOf<MomentPost?>(null) }
    var savedIds by remember { mutableStateOf(setOf<String>()) }
    var blockedIds by remember { mutableStateOf(setOf<String>()) }

    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        nearbyGranted = granted
        if (!granted) onShowMessage("Location permission denied. Enable it to view Nearby posts.")
    }

    val followedSet = remember(following) { following.map { it.targetHostId }.toSet() }
    val allPosts = (momentsState as? UiState.Success)?.data.orEmpty().filter { it.authorId !in blockedIds }
    val displayed = remember(allPosts, activeTab, followedSet) {
        when (activeTab) {
            0 -> allPosts.filter { it.authorId in followedSet || it.authorId == profile?.userId }
            2 -> if (nearbyGranted) allPosts else emptyList()
            else -> allPosts
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        VipObsidianBackdrop(bgKey = profile?.profileBgKey ?: "GOLD_IMPERIAL")

        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text("Moments", style = MaterialTheme.typography.headlineSmall, color = VipGoldHighlight, fontWeight = FontWeight.Black)
                VipGoldButton("+ Post", { showComposer = true }, testTag = "moments_new_post_button")
            }

            // Tabs: Following | Discover | Nearby
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
                listOf(0 to "Following", 1 to "Discover", 2 to "Nearby").forEach { (idx, lbl) ->
                    val sel = activeTab == idx
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (sel) VipGoldRoyal.copy(alpha = 0.3f) else VipCardDarkElevated,
                        border = BorderStroke(1.dp, if (sel) VipGoldHighlight else VipGoldDeep),
                        modifier = Modifier.weight(1f).height(38.dp).clickable {
                            activeTab = idx
                            if (idx == 2 && !nearbyGranted) {
                                locLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        }.testTag("moments_tab_$idx")
                    ) { Box(contentAlignment = Alignment.Center) { Text(lbl, fontSize = 12.sp, color = if (sel) VipGoldHighlight else VipTextMuted, fontWeight = FontWeight.Bold) } }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (activeTab == 2 && !nearbyGranted) {
                    item {
                        VipEmptyStateCard("📍", "Nearby Privacy", "Grant location permission to discover posts shared near your city.")
                        Spacer(modifier = Modifier.height(8.dp))
                        VipGoldButton("Allow Location", { locLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) }, Modifier.fillMaxWidth())
                    }
                } else if (displayed.isEmpty()) {
                    item {
                        VipEmptyStateCard("✨", "No Moments Yet", "Share photos, stories & hashtags with the RIVA LIVE community!")
                    }
                } else {
                    items(displayed, key = { it.id }) { post ->
                        val isMine = post.authorId == profile?.userId
                        val isLiked = post.likedBy.contains(profile?.userId.orEmpty())
                        val isFollowing = post.authorId in followedSet
                        val isSaved = post.id in savedIds

                        VipGoldCard(contentPadding = 12.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AnimatedGoldFrameAvatar(post.authorAvatarUrl, post.authorName, AvatarFrame.safeValueOf(post.authorFrame), 40.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(post.authorName, color = VipGoldHighlight, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    Text("Lv.${post.authorLevel} • #${post.moodTag}", fontSize = 10.sp, color = VipTextMuted)
                                }
                                if (!isMine) {
                                    OutlinedButton(
                                        onClick = { onToggleFollow(post.authorId, post.authorName, isFollowing) },
                                        border = BorderStroke(1.dp, if (isFollowing) StarFireEmerald else VipGoldBright)
                                    ) {
                                        Text(if (isFollowing) "Following" else "Follow", fontSize = 10.sp, color = if (isFollowing) StarFireEmerald else VipGoldBright, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    IconButton(onClick = { onDeleteMoment(post.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = StarFireCoral, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(post.text, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onToggleLike(post) }) {
                                        Icon(if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = "Like", tint = if (isLiked) Color(0xFFFF4081) else VipGoldBright, modifier = Modifier.size(20.dp))
                                    }
                                    Text("${post.likeCount}", color = Color.White, fontSize = 12.sp)
                                    IconButton(onClick = {
                                        onBindComments(post.id)
                                        commentTarget = post
                                    }) {
                                        Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = "Comment", tint = VipGoldBright, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = {
                                        savedIds = if (isSaved) savedIds - post.id else savedIds + post.id
                                        onShowMessage(if (isSaved) "Removed from saved." else "Saved moment!")
                                    }) {
                                        Icon(if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = "Save", tint = VipGoldBright, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onShowMessage("Share link copied for '${post.authorName}' post!") }) {
                                        Icon(Icons.Rounded.Share, contentDescription = "Share", tint = VipGoldBright, modifier = Modifier.size(18.dp))
                                    }
                                }
                                if (!isMine) {
                                    Row {
                                        IconButton(onClick = { onReportPost(post.id, "Reported from Moments feed") }) {
                                            Icon(Icons.Rounded.Flag, contentDescription = "Report", tint = VipTextMuted, modifier = Modifier.size(16.dp))
                                        }
                                        TextButton(onClick = {
                                            blockedIds = blockedIds + post.authorId
                                            onShowMessage("Blocked ${post.authorName}.")
                                        }) {
                                            Text("Block", color = StarFireCoral, fontSize = 10.sp)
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

    if (showComposer) {
        var text by remember { mutableStateOf("") }
        var tag by remember { mutableStateOf(MomentMoodTags.first()) }
        var privacy by remember { mutableStateOf("Public") }
        var mediaUri by remember { mutableStateOf<Uri?>(null) }
        val mediaPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) mediaUri = uri
        }
        AlertDialog(
            onDismissRequest = { showComposer = false },
            containerColor = VipCardDarkElevated,
            title = { Text("Create Moment", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = text, onValueChange = { text = it.take(260) }, label = { Text("Caption & #hashtags") }, maxLines = 4, modifier = Modifier.fillMaxWidth())
                    if (mediaUri != null) {
                        AsyncImage(model = mediaUri, contentDescription = "Preview", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(10.dp)))
                    }
                    OutlinedButton(
                        onClick = { mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) },
                        border = BorderStroke(1.dp, VipGoldRoyal),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = VipGoldBright, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Attach Photo / Video", color = VipGoldBright)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Public", "Friends", "Private").forEach { p ->
                            VipLevelPill(p, if (privacy == p) StarFireEmerald else VipGoldDeep, Modifier.clickable { privacy = p })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MomentMoodTags.take(4).forEach { t ->
                            VipLevelPill(t, if (tag == t) VipGoldBright else VipGoldDeep, Modifier.clickable { tag = t })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isBusy && text.isNotBlank(),
                    onClick = {
                        onCreateMoment("$text [$privacy]", tag) { showComposer = false }
                    }
                ) { Text("Post", color = VipGoldBright, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showComposer = false }) { Text("Cancel", color = VipTextMuted) } }
        )
    }

    commentTarget?.let { target ->
        var draft by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { commentTarget = null },
            containerColor = VipCardDarkElevated,
            title = { Text("Comments", color = VipGoldHighlight, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activeComments.isEmpty()) {
                        Text("No comments yet. Be the first!", color = VipTextMuted, fontSize = 12.sp)
                    } else {
                        activeComments.take(6).forEach { c ->
                            Text("${c.authorName}: ${c.text}", color = Color.White, fontSize = 12.sp)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = draft, onValueChange = { draft = it.take(200) }, placeholder = { Text("Add comment…") }, singleLine = true, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            if (draft.isNotBlank()) {
                                onAddComment(target.id, profile?.displayName ?: "Star", draft)
                                draft = ""
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = VipGoldBright)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { commentTarget = null }) { Text("Close", color = VipGoldBright) } }
        )
    }
}
