package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal object AdminPalette {
    val BgDeep = Color(0xFF0C0720)
    val BgMid = Color(0xFF170D36)
    val SidebarBg = Color(0xFF120A2C)
    val CardBg = Color(0xFF1C1040)
    val CardBorder = Color(0xFF5D3A9E)
    val Gold = Color(0xFFFFD166)
    val GoldBright = Color(0xFFFFE57F)
    val GoldDeep = Color(0xFFD98200)
    val OrangeActiveStart = Color(0xFFFF8F00)
    val OrangeActiveEnd = Color(0xFFFFC107)
    val Cyan = Color(0xFF29B6F6)
    val Purple = Color(0xFF9C4DFF)
    val Emerald = Color(0xFF00E676)
    val Rose = Color(0xFFFF3D71)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFCBBCEB)
    val TextMuted = Color(0xFF9583BF)
}

@Composable
internal fun AdminKpiCard(
    title: String,
    value: String,
    delta: String,
    icon: ImageVector,
    gradient: List<Color>,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(gradient))
            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = Color(0xFFB9F6CA), modifier = Modifier.size(12.dp))
                    Text(
                        text = delta,
                        color = Color(0xFFB9F6CA),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun AdminPanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = AdminPalette.CardBorder,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = AdminPalette.CardBg,
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.8f)),
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        content()
    }
}

@Composable
internal fun AdminSectionHeader(
    icon: ImageVector,
    title: String,
    iconTint: Color = AdminPalette.Gold,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                color = AdminPalette.TextPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onAction != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(actionLabel, color = AdminPalette.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = AdminPalette.TextSecondary, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
internal fun RevenueOverviewChart(
    rechargePoints: List<Float>,
    withdrawPoints: List<Float>,
    coinSalesPoints: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            ChartLegendDot(AdminPalette.Gold, "Recharge")
            ChartLegendDot(AdminPalette.Purple, "Withdraw")
            ChartLegendDot(AdminPalette.Cyan, "Coin Sales")
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().height(160.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.height(145.dp).padding(end = 6.dp)
            ) {
                listOf("100K", "75K", "50K", "25K", "0").forEach { lbl ->
                    Text(lbl, color = AdminPalette.TextMuted, fontSize = 10.sp)
                }
            }
            Canvas(modifier = Modifier.weight(1f).height(145.dp)) {
                val stepY = size.height / 4f
                for (i in 0..4) {
                    val y = i * stepY
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }
                fun drawSeries(values: List<Float>, color: Color) {
                    if (values.size < 2) return
                    val dx = size.width / (values.size - 1)
                    val path = Path()
                    val pts = values.mapIndexed { idx, v ->
                        Offset(idx * dx, size.height * (1f - v.coerceIn(0.05f, 0.96f)))
                    }
                    path.moveTo(pts.first().x, pts.first().y)
                    for (i in 0 until pts.size - 1) {
                        val p0 = pts[i]
                        val p1 = pts[i + 1]
                        val cx = (p0.x + p1.x) / 2f
                        path.cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                    }
                    drawPath(path, color = color, style = Stroke(width = 4.5f, cap = StrokeCap.Round))
                    pts.forEach { pt ->
                        drawCircle(color = color, radius = 6.5f, center = pt)
                        drawCircle(color = Color.White, radius = 2.8f, center = pt)
                    }
                }
                drawSeries(coinSalesPoints, AdminPalette.Cyan)
                drawSeries(withdrawPoints, AdminPalette.Purple)
                drawSeries(rechargePoints, AdminPalette.Gold)
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(start = 32.dp, top = 4.dp)
        ) {
            labels.forEach { label ->
                Text(label, color = AdminPalette.TextMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, color = AdminPalette.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun RoomCategoryDonutChart(
    segments: List<Triple<String, Float, Color>>,
    centerPercent: String,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(112.dp)) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val stroke = 20f
                var startAngle = -90f
                val total = segments.sumOf { it.second.toDouble() }.toFloat().coerceAtLeast(1f)
                segments.forEach { (_, value, color) ->
                    val sweep = (value / total) * 360f
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweep.coerceAtLeast(2f),
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Butt),
                        topLeft = Offset(stroke / 2f, stroke / 2f),
                        size = Size(size.width - stroke, size.height - stroke)
                    )
                    startAngle += sweep
                }
            }
            Text(
                text = centerPercent,
                color = AdminPalette.TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            segments.forEach { (label, pct, color) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(label, color = AdminPalette.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Text("${pct.toInt()}%", color = AdminPalette.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun AdminQuickActionTile(
    label: String,
    icon: ImageVector,
    gradient: List<Color>,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(gradient))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp)
            .testTag(tag)
    ) {
        Icon(icon, contentDescription = label, tint = AdminPalette.GoldBright, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun AdminSidebarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) Brush.horizontalGradient(listOf(AdminPalette.OrangeActiveStart, AdminPalette.OrangeActiveEnd))
                else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else AdminPalette.Gold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                color = if (selected) Color.White else AdminPalette.TextSecondary,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = if (selected) Color.White else AdminPalette.TextMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}
