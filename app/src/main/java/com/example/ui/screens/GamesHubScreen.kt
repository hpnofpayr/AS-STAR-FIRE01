package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserProfile
import com.example.ui.components.CoinPillBadge
import com.example.ui.components.RoyalCastleBackdrop
import com.example.ui.theme.StarFireBg
import com.example.ui.theme.StarFireCoral
import com.example.ui.theme.StarFireCyan
import com.example.ui.theme.StarFireEmerald
import com.example.ui.theme.StarFireFlame
import com.example.ui.theme.StarFireGold
import com.example.ui.theme.StarFireOutline
import com.example.ui.theme.StarFireSurface
import com.example.ui.theme.StarFireSurfaceVariant
import com.example.ui.theme.StarFireTextMuted
import com.example.ui.theme.StarFireTextPrimary
import com.example.ui.theme.StarFireTextSecondary
import com.example.ui.theme.StarFireViolet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private data class WheelPrize(val label: String, val reward: Long, val color: Color)

private val StarWheelPrizes = listOf(
    WheelPrize("+50", 50L, Color(0xFF7B4DFF)),
    WheelPrize("+10", 10L, Color(0xFF9F85FF)),
    WheelPrize("+150", 150L, Color(0xFFFF3868)),
    WheelPrize("0", 0L, Color(0xFFB8AED4)),
    WheelPrize("+100", 100L, Color(0xFF00B4D8)),
    WheelPrize("+25", 25L, Color(0xFF4361EE)),
    WheelPrize("300!", 300L, Color(0xFFF5A600)),
    WheelPrize("+40", 40L, Color(0xFF10B981)),
)

@Composable
fun GamesHubScreen(
    profile: UserProfile?,
    onRecordRound: (gameName: String, betCost: Long, rewardCoins: Long, won: Boolean, resultMessage: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val coins = profile?.coins ?: 0L
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {
        RoyalCastleBackdrop()

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.games_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFFFE57F),
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = stringResource(id = R.string.games_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                CoinPillBadge(coins = coins)
            }
        }

        // Reference 2x2 Royal Game Grid (Greedy | Teen Patti | Roulette | Fruit Party)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FeaturedGameTile(
                        title = "Greedy",
                        subtitle = "Win up to 4x",
                        emoji = "🦈",
                        colors = listOf(Color(0xFF0288D1), Color(0xFF0D47A1)),
                        enabled = coins >= 30L,
                        tag = "game_tile_greedy",
                        onClick = {
                            val won = Random.nextInt(100) < 48
                            val reward = if (won) 90L else 0L
                            val msg = if (won) "Greedy WIN! +60 Star Coins!" else "Greedy round missed (-30 coins)."
                            onRecordRound("Greedy", 30L, reward, won, msg)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    FeaturedGameTile(
                        title = "Teen Patti",
                        subtitle = "3-Card Royal",
                        emoji = "🃏",
                        colors = listOf(Color(0xFF7B1FA2), Color(0xFF311B92)),
                        enabled = coins >= 50L,
                        tag = "game_tile_teen_patti",
                        onClick = {
                            val won = Random.nextInt(100) < 46
                            val reward = if (won) 125L else 0L
                            val msg = if (won) "Teen Patti Trail! +75 Star Coins!" else "Teen Patti dealer won (-50 coins)."
                            onRecordRound("Teen Patti", 50L, reward, won, msg)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FeaturedGameTile(
                        title = "Roulette",
                        subtitle = "Spin Royal Wheel",
                        emoji = "🎡",
                        colors = listOf(Color(0xFFD81B60), Color(0xFF880E4F)),
                        enabled = coins >= 50L,
                        tag = "game_tile_roulette",
                        onClick = {
                            scope.launch { listState.animateScrollToItem(6) }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    FeaturedGameTile(
                        title = "Fruit Party",
                        subtitle = "Instant Splash",
                        emoji = "🍒",
                        colors = listOf(Color(0xFF00897B), Color(0xFF004D40)),
                        enabled = coins >= 25L,
                        tag = "game_tile_fruit_party",
                        onClick = {
                            val won = Random.nextInt(100) < 52
                            val reward = if (won) 55L else 0L
                            val msg = if (won) "Fruit Party Jackpot! +30 Star Coins!" else "Fruit Party spin missed (-25 coins)."
                            onRecordRound("Fruit Party", 25L, reward, won, msg)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Monkey King Win Big Hero Banner (matching reference Image 3)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.8.dp, StarFireGold),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFF6D00), Color(0xFFD50000), Color(0xFF4A148C))))
                    .clickable(enabled = coins >= 40L) {
                        val won = Random.nextInt(100) < 45
                        val reward = if (won) 120L else 0L
                        val msg = if (won) "Monkey King Win Big! +80 Star Coins!" else "Monkey King round missed (-40 coins)."
                        onRecordRound("Monkey King", 40L, reward, won, msg)
                    }
                    .testTag("game_banner_monkey_king")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("MONKEY KING", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFE57F), fontWeight = FontWeight.ExtraBold)
                        Text("Win Big • Tap to Play (40c)", style = MaterialTheme.typography.bodySmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text("🐒", fontSize = 42.sp)
                }
            }
        }

        // Clean Silk Gradient Arcade Banner (no heavy photo background)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .shadow(3.dp, RoundedCornerShape(24.dp), ambientColor = StarFireViolet.copy(alpha = 0.18f), spotColor = StarFireCyan.copy(alpha = 0.18f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(listOf(StarFireViolet, Color(0xFF4361EE), StarFireCyan))
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = size.minDimension * 0.72f,
                        center = Offset(size.width * 0.90f, size.height * 0.20f)
                    )
                    drawCircle(
                        color = StarFireGold.copy(alpha = 0.22f),
                        radius = size.minDimension * 0.45f,
                        center = Offset(size.width * 0.76f, size.height * 0.88f)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "STAR ARCADE",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Play & Win Coins",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Total wins logged: ${profile?.gamesWon ?: 0L}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        // Mini-Game 1: Star Dice Battle
        item {
            StarDiceGameCard(
                coins = coins,
                onResult = { bet, reward, won, msg ->
                    onRecordRound("Star Dice Battle", bet, reward, won, msg)
                }
            )
        }

        // Mini-Game 2: Star Coin Flip (NEW Party Star mini-game)
        item {
            StarCoinFlipCard(
                coins = coins,
                onResult = { bet, reward, won, msg ->
                    onRecordRound("Star Coin Flip", bet, reward, won, msg)
                }
            )
        }

        // Mini-Game 3: Fire Spin Wheel
        item {
            FireSpinWheelCard(
                coins = coins,
                onResult = { bet, reward, won, msg ->
                    onRecordRound("Fire Spin Wheel", bet, reward, won, msg)
                }
            )
        }
    }
    }
}

@Composable
private fun FeaturedGameTile(
    title: String,
    subtitle: String,
    emoji: String,
    colors: List<Color>,
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.4.dp, StarFireGold.copy(alpha = 0.85f)),
        modifier = modifier
            .height(112.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(colors))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            Text(emoji, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(subtitle, color = Color(0xFFFFE57F), fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun StarDiceGameCard(
    coins: Long,
    onResult: (bet: Long, reward: Long, won: Boolean, msg: String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var selectedPick by remember { mutableStateOf("HIGH") }
    var betAmount by remember { mutableLongStateOf(50L) }
    var currentFace by remember { mutableIntStateOf(6) }
    var isRolling by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Pick Low (1–3) or High (4–6) to roll!") }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = StarFireSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, StarFireOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StarFireCyan.copy(alpha = 0.14f))
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null, tint = StarFireCyan, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Star Dice Battle", style = MaterialTheme.typography.titleLarge, color = StarFireTextPrimary, fontWeight = FontWeight.Bold)
                }
                Surface(shape = RoundedCornerShape(50), color = Color(0xFF3D2700)) {
                    Text(
                        text = "2x WIN",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFE57F),
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StarFireSurfaceVariant,
                    border = BorderStroke(2.dp, StarFireCyan.copy(alpha = 0.7f)),
                    modifier = Modifier.size(78.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        val dotRadius = size.minDimension * 0.11f
                        val c = size.width / 2f
                        val l = size.width * 0.18f
                        val r = size.width * 0.82f
                        val t = size.height * 0.18f
                        val b = size.height * 0.82f
                        val m = size.height / 2f
                        val pts = when (currentFace) {
                            1 -> listOf(Offset(c, m))
                            2 -> listOf(Offset(l, t), Offset(r, b))
                            3 -> listOf(Offset(l, t), Offset(c, m), Offset(r, b))
                            4 -> listOf(Offset(l, t), Offset(r, t), Offset(l, b), Offset(r, b))
                            5 -> listOf(Offset(l, t), Offset(r, t), Offset(c, m), Offset(l, b), Offset(r, b))
                            else -> listOf(Offset(l, t), Offset(r, t), Offset(l, m), Offset(r, m), Offset(l, b), Offset(r, b))
                        }
                        pts.forEach { drawCircle(color = StarFireViolet, radius = dotRadius, center = it) }
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("LOW" to "Low 1–3", "HIGH" to "High 4–6").forEach { (key, label) ->
                            val selected = selectedPick == key
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) StarFireCoral else StarFireSurfaceVariant,
                                border = BorderStroke(1.dp, if (selected) StarFireCoral else StarFireOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable(enabled = !isRolling) { selectedPick = key }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else StarFireTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(25L, 50L, 100L).forEach { amt ->
                            val selected = betAmount == amt
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) StarFireGold else StarFireBg,
                                border = BorderStroke(1.dp, if (selected) StarFireGold else StarFireOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable(enabled = !isRolling) { betAmount = amt }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$amt",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color(0xFF2B1A00) else StarFireTextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(statusText, style = MaterialTheme.typography.bodySmall, color = StarFireTextSecondary)
            Spacer(modifier = Modifier.height(12.dp))

            val canPlay = !isRolling && coins >= betAmount
            Button(
                onClick = {
                    isRolling = true
                    scope.launch {
                        repeat(8) {
                            currentFace = Random.nextInt(1, 7)
                            delay(70)
                        }
                        val rolled = Random.nextInt(1, 7)
                        currentFace = rolled
                        val won = (selectedPick == "HIGH" && rolled >= 4) || (selectedPick == "LOW" && rolled <= 3)
                        val reward = if (won) betAmount * 2L else 0L
                        statusText = if (won) "Rolled $rolled! You won +$betAmount Star Coins!" else "Rolled $rolled! Better luck next round."
                        isRolling = false
                        onResult(betAmount, reward, won, statusText)
                    }
                },
                enabled = canPlay,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = StarFireSurfaceVariant
                ),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (canPlay) Brush.horizontalGradient(listOf(StarFireCyan, StarFireViolet))
                        else Brush.horizontalGradient(listOf(StarFireSurfaceVariant, StarFireSurfaceVariant))
                    )
                    .testTag("play_dice_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = if (canPlay) Color.White else StarFireTextMuted)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isRolling) "Rolling…" else "Roll Dice ($betAmount coins)",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (canPlay) Color.White else StarFireTextMuted,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StarCoinFlipCard(
    coins: Long,
    onResult: (bet: Long, reward: Long, won: Boolean, msg: String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var pickedSide by remember { mutableStateOf("STAR") }
    var lastResultSide by remember { mutableStateOf("STAR") }
    var betAmount by remember { mutableLongStateOf(40L) }
    var isFlipping by remember { mutableStateOf(false) }
    val flipAngle = remember { Animatable(0f) }
    var statusText by remember { mutableStateOf("Pick Star or Fire — flip for double coins!") }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = StarFireSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, StarFireOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StarFireGold.copy(alpha = 0.18f))
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = StarFireGold, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Star Coin Flip", style = MaterialTheme.typography.titleLarge, color = StarFireTextPrimary, fontWeight = FontWeight.Bold)
                }
                Surface(shape = RoundedCornerShape(50), color = StarFireCoral.copy(alpha = 0.14f)) {
                    Text(
                        text = "INSTANT",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarFireCoral,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(76.dp)
                        .graphicsLayer {
                            rotationY = flipAngle.value
                            cameraDistance = 12f * density
                        }
                        .clip(CircleShape)
                        .background(
                            if (lastResultSide == "STAR") {
                                Brush.linearGradient(listOf(StarFireGold, Color(0xFFFFD166)))
                            } else {
                                Brush.linearGradient(listOf(StarFireCoral, StarFireFlame))
                            }
                        )
                ) {
                    Icon(
                        imageVector = if (lastResultSide == "STAR") Icons.Rounded.Star else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("STAR" to "Star Side", "FIRE" to "Fire Side").forEach { (key, label) ->
                            val selected = pickedSide == key
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) StarFireViolet else StarFireSurfaceVariant,
                                border = BorderStroke(1.dp, if (selected) StarFireViolet else StarFireOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable(enabled = !isFlipping) { pickedSide = key }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else StarFireTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(20L, 40L, 80L).forEach { amt ->
                            val selected = betAmount == amt
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) StarFireCoral else StarFireBg,
                                border = BorderStroke(1.dp, if (selected) StarFireCoral else StarFireOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clickable(enabled = !isFlipping) { betAmount = amt }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$amt",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else StarFireTextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(statusText, style = MaterialTheme.typography.bodySmall, color = StarFireTextSecondary)
            Spacer(modifier = Modifier.height(12.dp))

            val canFlip = !isFlipping && coins >= betAmount
            Button(
                onClick = {
                    isFlipping = true
                    scope.launch {
                        val landSide = if (Random.nextBoolean()) "STAR" else "FIRE"
                        flipAngle.snapTo(0f)
                        flipAngle.animateTo(1080f, animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing))
                        lastResultSide = landSide
                        val won = landSide == pickedSide
                        val reward = if (won) betAmount * 2L else 0L
                        statusText = if (won) "Landed on $landSide! You won +$betAmount Star Coins!" else "Landed on $landSide! Try again."
                        isFlipping = false
                        onResult(betAmount, reward, won, statusText)
                    }
                },
                enabled = canFlip,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = StarFireSurfaceVariant
                ),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (canFlip) Brush.horizontalGradient(listOf(StarFireGold, StarFireFlame))
                        else Brush.horizontalGradient(listOf(StarFireSurfaceVariant, StarFireSurfaceVariant))
                    )
                    .testTag("play_coin_flip_button")
            ) {
                Text(
                    text = if (isFlipping) "Flipping…" else "Flip Coin ($betAmount coins)",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (canFlip) Color.White else StarFireTextMuted,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FireSpinWheelCard(
    coins: Long,
    onResult: (bet: Long, reward: Long, won: Boolean, msg: String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastPrize by remember { mutableStateOf("Spin for 50 coins — hit the 300 Star Jackpot!") }
    val spinCost = 50L

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = StarFireSurface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, StarFireOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StarFireCoral.copy(alpha = 0.14f))
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = StarFireCoral, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Fire Spin Wheel", style = MaterialTheme.typography.titleLarge, color = StarFireTextPrimary, fontWeight = FontWeight.Bold)
                }
                Text("JACKPOT 300", style = MaterialTheme.typography.labelSmall, color = StarFireCoral, fontWeight = FontWeight.ExtraBold)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(210.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    val sweep = 360f / StarWheelPrizes.size
                    rotate(degrees = rotation.value) {
                        StarWheelPrizes.forEachIndexed { idx, prize ->
                            drawArc(
                                color = prize.color,
                                startAngle = idx * sweep - 90f,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height)
                            )
                        }
                        drawCircle(
                            color = StarFireGold,
                            radius = size.minDimension * 0.14f,
                            center = center
                        )
                    }
                    val p = Path().apply {
                        moveTo(center.x - 14f, 0f)
                        lineTo(center.x + 14f, 0f)
                        lineTo(center.x, 28f)
                        close()
                    }
                    drawPath(p, color = StarFireTextPrimary)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .shadow(2.dp, CircleShape)
                ) {
                    Text("GO", style = MaterialTheme.typography.labelLarge, color = StarFireCoral, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("+150" to StarFireCoral, "+100" to StarFireCyan, "300!" to StarFireGold, "+40" to StarFireEmerald).forEach { (txt, clr) ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = clr.copy(alpha = 0.14f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = txt,
                            style = MaterialTheme.typography.labelSmall,
                            color = clr,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(lastPrize, style = MaterialTheme.typography.bodySmall, color = StarFireTextSecondary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(12.dp))

            val canSpin = !isSpinning && coins >= spinCost
            Button(
                onClick = {
                    isSpinning = true
                    scope.launch {
                        val winningIndex = Random.nextInt(StarWheelPrizes.size)
                        val sweep = 360f / StarWheelPrizes.size
                        val currentMod = rotation.value % 360f
                        val desiredOffset = 360f - (winningIndex * sweep + sweep / 2f)
                        val targetAngle = rotation.value - currentMod + 1440f + desiredOffset
                        rotation.animateTo(
                            targetValue = targetAngle,
                            animationSpec = tween(durationMillis = 2400, easing = FastOutSlowInEasing)
                        )
                        val prize = StarWheelPrizes[winningIndex]
                        val won = prize.reward > spinCost
                        val net = prize.reward - spinCost
                        lastPrize = when {
                            net > 0 -> "Landed on ${prize.label}! Net +$net Star Coins!"
                            net == 0L -> "Landed on ${prize.label}! Broke even."
                            else -> "Landed on ${prize.label}. Try again!"
                        }
                        isSpinning = false
                        onResult(spinCost, prize.reward, won, lastPrize)
                    }
                },
                enabled = canSpin,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = StarFireSurfaceVariant
                ),
                contentPadding = PaddingValues(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        if (canSpin) Brush.horizontalGradient(listOf(StarFireCoral, StarFireFlame, StarFireGold))
                        else Brush.horizontalGradient(listOf(StarFireSurfaceVariant, StarFireSurfaceVariant))
                    )
                    .testTag("spin_wheel_button")
            ) {
                Text(
                    text = if (isSpinning) "Spinning…" else "Spin Wheel ($spinCost coins)",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (canSpin) Color.White else StarFireTextMuted,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
