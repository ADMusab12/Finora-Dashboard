package com.codetech.finoradashboard.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import com.codetech.finoradashboard.components.softShadow
import com.codetech.finoradashboard.dot.NavItem
import com.codetech.finoradashboard.dot.Tx
import kotlin.math.max
import kotlin.math.min

private val BgCream       = Color(0xFFF5F3EE)
private val CardWhite     = Color(0xFFFFFFFF)
private val NavyDeep      = Color(0xFF1A3A6B)
private val NavyCard      = Color(0xFF1E4FA8)
private val BlueAccent    = Color(0xFF2D6EE8)
private val GreenPositive = Color(0xFF00C48C)
private val GoldIcon      = Color(0xFFF5C842)
private val GreenIcon     = Color(0xFF2DD4BF)
private val TextPrimary   = Color(0xFF1A1A2E)
private val TextSecondary = Color(0xFF8899AA)
private val DividerColor  = Color(0xFFF0F2F5)
private const val COLLAPSE_SCROLL_RANGE = 200
private const val HERO_CARD_HEIGHT_DP   = 162f
private const val COLLAPSED_HEIGHT_DP  = 62f
private const val HEADER_RESERVED_DP = 290f

@Composable
fun FinoraDashboardScreen() {
    val scrollState = rememberScrollState()
    val rawProgress: Float = (scrollState.value.toFloat() / COLLAPSE_SCROLL_RANGE).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue   = rawProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioNoBouncy),
        label         = "collapseProgress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
    ) {
        BgBlobs()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = HEADER_RESERVED_DP.dp, bottom = 100.dp)
        ) {
            QuickActions()
            Spacer(Modifier.height(24.dp))
            PerformanceCard()
            Spacer(Modifier.height(16.dp))
            PortfolioSpendingRow()
            Spacer(Modifier.height(28.dp))
            RecentActivity()
            Spacer(Modifier.height(8.dp))
        }

        CollapsingHeader(progress = animatedProgress)
        BottomNav(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun CollapsingHeader(progress: Float) {
    val cardHeight   = lerp(HERO_CARD_HEIGHT_DP, COLLAPSED_HEIGHT_DP, progress).dp
    val cardCorner   = lerp(28f,  50f,   progress).dp
    val cardHPad     = lerp(20f,  16f,   progress).dp
    val shadowAlpha  = lerp(0.28f, 0.14f, progress)
    val balanceAlpha = lerp(1f, 0f, min(progress * 2f, 1f))
    val compactAlpha = lerp(0f, 1f, max((progress - 0.45f) * 2f, 0f))
    val balanceScale = lerp(1f, 0.7f, progress)
    val totalHeaderHeight = 52.dp + 52.dp + 8.dp + cardHeight + 16.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(totalHeaderHeight)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BgCream)
        )
        TopBar(collapsedBalanceAlpha = compactAlpha, progress = progress)
        Box(
            modifier = Modifier
                .padding(top = 112.dp, start = cardHPad, end = cardHPad)
                .fillMaxWidth()
                .height(cardHeight)
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .softShadow(
                        color        = NavyCard.copy(alpha = shadowAlpha),
                        cornerRadius = cardCorner,
                        blurRadius   = lerp(36.dp, 18.dp, progress),
                        offsetY      = lerp(16.dp, 6.dp,  progress)
                    )
            )
            CollapsingBalanceCardSurface(
                progress     = progress,
                cardCorner   = cardCorner,
                balanceAlpha = balanceAlpha,
                compactAlpha = compactAlpha,
                balanceScale = balanceScale,
            )
        }
    }
}

@Composable
private fun CollapsingBalanceCardSurface(
    progress     : Float,
    cardCorner   : Dp,
    balanceAlpha : Float,
    compactAlpha : Float,
    balanceScale : Float,
) {
    // Shimmer
    val inf        = rememberInfiniteTransition(label = "shimmer")
    val shimmerPos by inf.animateFloat(
        -1.5f, 2.5f,
        infiniteRepeatable(tween(2600, easing = LinearEasing)),
        label = "shimmerPos"
    )

    Box(
        Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(cardCorner))
            .background(
                Brush.linearGradient(
                    colors = listOf(NavyDeep, NavyCard, Color(0xFF3A70C8)),
                    start  = Offset(0f, 0f),
                    end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
    ) {
        // Shimmer sweep
        Box(
            Modifier.fillMaxSize().drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.06f), Color.Transparent),
                        start  = Offset(size.width * shimmerPos, 0f),
                        end    = Offset(size.width * (shimmerPos + 0.6f), size.height)
                    )
                )
            }
        )

        // Decorative circle
        if (balanceAlpha > 0f) {
            Box(
                Modifier
                    .size(lerp(120.dp, 0.dp, progress))
                    .align(Alignment.TopEnd)
                    .offset(x = 24.dp, y = (-24).dp)
                    .alpha(balanceAlpha)
                    .background(Color.White.copy(alpha = 0.06f), CircleShape)
            )

            // 3-D cube icon
            Box(
                Modifier
                    .size(lerp(68.dp, 0.dp, progress))
                    .align(Alignment.CenterEnd)
                    .offset(x = (-18).dp)
                    .alpha(balanceAlpha)
                    .background(Color.White.copy(alpha = 0.11f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Cube3DIcon()
            }
        }

        Column(
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = lerp(26f, 20f, progress).dp)
                .alpha(balanceAlpha)
                .scale(balanceScale)
        ) {
            Text(
                "TOTAL AVAILABLE BALANCE",
                color      = Color.White.copy(alpha = 0.68f),
                fontSize   = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                $$"$48,729.45",
                color      = Color.White,
                fontSize   = lerp(33f, 22f, progress).sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(GreenPositive.copy(alpha = 0.20f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Canvas(Modifier.size(10.dp)) {
                    val path = Path().apply {
                        moveTo(0f, size.height); lineTo(size.width, 0f)
                        moveTo(size.width * 0.4f, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height * 0.6f)
                    }
                    drawPath(path, GreenPositive, style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                Spacer(Modifier.width(5.dp))
                Text("+2.8% this month", color = GreenPositive, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(compactAlpha)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    $$"$48,729.45",
                    color      = Color.White,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    "Total Balance",
                    color    = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .background(GreenPositive.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text("↗ +2.8%", color = GreenPositive, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TopBar(
    collapsedBalanceAlpha: Float = 0f,
    progress: Float = 0f,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 52.dp)
            .height(52.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment   = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .softShadow(NavyDeep.copy(alpha = 0.15f), 23.dp, 12.dp, offsetY = 4.dp)
                    .background(CardWhite, CircleShape)
                    .border(1.5.dp, BlueAccent.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(30.dp)) {
                    drawCircle(Color(0xFFCCDDEE), size.minDimension / 2)
                    drawCircle(Color(0xFF7A99BB), size.minDimension / 3.8f, Offset(size.width / 2f, size.height / 3f))
                    drawArc(Color(0xFF7A99BB), 0f, 180f, true,
                        Offset(size.width * 0.10f, size.height * 0.58f),
                        Size(size.width * 0.80f, size.height * 0.55f))
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("FINORA", color = NavyDeep, fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                if (collapsedBalanceAlpha > 0f) {
                    Text(
                        "Dashboard",
                        color    = TextSecondary.copy(alpha = collapsedBalanceAlpha),
                        fontSize = 11.sp
                    )
                }
            }
        }
        // Bell
        Box(
            modifier = Modifier
                .size(42.dp)
                .softShadow(NavyDeep.copy(alpha = 0.10f), 14.dp, 12.dp, offsetY = 4.dp)
                .background(CardWhite, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(22.dp)) {
                val w = size.width; val h = size.height
                drawRoundRect(NavyDeep, Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.58f), CornerRadius(w * 0.18f))
                drawCircle(NavyDeep, w * 0.10f, Offset(w / 2f, h * 0.82f))
                drawCircle(Color(0xFFFF6B6B), w * 0.11f, Offset(w * 0.74f, h * 0.20f))
            }
        }
    }
}

@Composable
private fun BgBlobs() {
    Canvas(Modifier.fillMaxSize()) {
        drawCircle(
            brush  = Brush.radialGradient(listOf(Color(0xFFF5C842).copy(alpha = 0.10f), Color.Transparent), Offset(0f, 300f), 340f),
            radius = 340f, center = Offset(0f, 300f)
        )
        drawCircle(
            brush  = Brush.radialGradient(listOf(Color(0xFF2D6EE8).copy(alpha = 0.07f), Color.Transparent), Offset(size.width, 700f), 300f),
            radius = 300f, center = Offset(size.width, 700f)
        )
    }
}

@Composable
private fun Cube3DIcon() {
    Canvas(Modifier.size(36.dp)) {
        val cx = size.width / 2f; val cy = size.height / 2f; val s = size.width * 0.30f
        drawPath(Path().apply { moveTo(cx, cy-s); lineTo(cx+s, cy-s*.5f); lineTo(cx, cy); lineTo(cx-s, cy-s*.5f); close() }, Color.White.copy(.92f))
        drawPath(Path().apply { moveTo(cx+s, cy-s*.5f); lineTo(cx+s, cy+s*.5f); lineTo(cx, cy+s); lineTo(cx, cy); close() },   Color.White.copy(.55f))
        drawPath(Path().apply { moveTo(cx-s, cy-s*.5f); lineTo(cx, cy); lineTo(cx, cy+s); lineTo(cx-s, cy+s*.5f); close() },   Color.White.copy(.35f))
    }
}

@Composable
private fun QuickActions() {
    data class Item(val label: String, val symbol: String)
    val items = listOf(Item("SEND","▷"), Item("RECEIVE","↓"), Item("INVEST","▦"), Item("PAY","⊡"), Item("CARDS","▭"))

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(items.size) { i ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .softShadow(NavyDeep.copy(alpha = 0.11f), 20.dp, 16.dp, offsetY = 6.dp)
                        .background(CardWhite, RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0xFFE8EDF5), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) { Text(items[i].symbol, fontSize = 22.sp, color = NavyDeep) }
                Spacer(Modifier.height(7.dp))
                Text(items[i].label, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
            }
        }
    }
}

@Composable
private fun PerformanceCard() {
    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .softShadow(NavyDeep.copy(alpha = 0.08f), 24.dp, 20.dp, offsetY = 8.dp)
            .background(CardWhite, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Performance", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.background(BlueAccent.copy(alpha = 0.09f), RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("LAST 30 DAYS", color = BlueAccent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            SmoothAreaChart(Modifier.fillMaxWidth().height(110.dp))
        }
    }
}

@Composable
private fun SmoothAreaChart(modifier: Modifier = Modifier) {
    val rawPts = listOf(0.80f,0.62f,0.50f,0.65f,0.52f,0.42f,0.58f,0.38f,0.22f,0.05f)
    val animPct by animateFloatAsState(1f, tween(1400, easing = CubicBezierEasing(0.33f,1f,0.68f,1f)), label = "chartAnim")
    Canvas(modifier) {
        val w = size.width; val h = size.height; val step = w / (rawPts.size - 1)
        fun pt(i: Int) = Offset(i * step, h - rawPts[i] * h * animPct)
        val line = Path().apply {
            moveTo(pt(0).x, pt(0).y)
            for (i in 0 until rawPts.size - 1) { val a = pt(i); val b = pt(i+1); val cx = (a.x+b.x)/2f; cubicTo(cx,a.y,cx,b.y,b.x,b.y) }
        }
        drawPath(Path().apply { addPath(line); lineTo(w,h); lineTo(0f,h); close() },
            Brush.verticalGradient(listOf(BlueAccent.copy(alpha = 0.14f), Color.Transparent)))
        drawPath(line, BlueAccent, style = Stroke(2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        listOf(0, 5, rawPts.size-1).forEach { i -> val p = pt(i); drawCircle(CardWhite, 6.5f, p); drawCircle(BlueAccent, 4f, p) }
    }
}

@Composable
private fun PortfolioSpendingRow() {
    Row(Modifier.padding(horizontal = 20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        SmallMetricCard(Modifier.weight(1f), "PORTFOLIO",
            $$"$32,150", "◎", GoldIcon.copy(alpha = 0.15f), GoldIcon)
        SmallMetricCard(Modifier.weight(1f), "SPENDING",
            $$"$4,281",  "⊕", GreenIcon.copy(alpha = 0.15f), GreenIcon)
    }
}

@Composable
private fun SmallMetricCard(modifier: Modifier, label: String, amount: String, iconSymbol: String, iconBgColor: Color, iconColor: Color) {
    Box(modifier.softShadow(NavyDeep.copy(alpha = 0.09f), 22.dp, 18.dp, offsetY = 7.dp).background(CardWhite, RoundedCornerShape(22.dp)).padding(18.dp)) {
        Column {
            Box(Modifier.size(46.dp).background(iconBgColor, RoundedCornerShape(14.dp)), Alignment.Center) {
                Text(iconSymbol, fontSize = 22.sp, color = iconColor)
            }
            Spacer(Modifier.height(16.dp))
            Text(label, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.7.sp)
            Spacer(Modifier.height(4.dp))
            Text(amount, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun RecentActivity() {
    val list = listOf(
        Tx("Apple Store", "May 24, 2024", "Tech", $$"-$1,299.00", false, "🍎", Color(0xFFF7F7F7)),
        Tx("Stripe Salary", "May 22, 2024", "Income", $$"+$8,400.00", true, "💼", Color(0xFFEEF2FF)),
        Tx("Starbucks", "May 21, 2024", "Food", $$"-$5.40", false, "☕", Color(0xFFFFF8F0)),
    )
    Column(Modifier.padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("Recent Activity", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("View All", color = BlueAccent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(18.dp))
        list.forEachIndexed { i, tx ->
            TxRow(tx)
            if (i < list.lastIndex) Divider(color = DividerColor, thickness = 1.dp, modifier = Modifier.padding(vertical = 2.dp))
        }
    }
}

@Composable
private fun TxRow(tx: Tx) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(50.dp).softShadow(NavyDeep.copy(alpha = 0.08f), 16.dp, 10.dp, offsetY = 4.dp).background(tx.bg, RoundedCornerShape(16.dp)),
            Alignment.Center
        ) { Text(tx.emoji, fontSize = 24.sp) }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(tx.name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text("${tx.date} • ${tx.category}", color = TextSecondary, fontSize = 12.sp)
        }
        Text(tx.amount, color = if (tx.positive) GreenPositive else TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}


@Composable
private fun BottomNav(modifier: Modifier = Modifier) {
    var selected by remember { mutableIntStateOf(0) }
    val items = listOf(NavItem("Home", "⌂"), NavItem("Portfolio","◫"), NavItem("Payments","⊙"), NavItem("Cards","▭"), NavItem("Profile","◯"))

    Box(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .softShadow(NavyDeep.copy(alpha = 0.16f), 30.dp, 26.dp, offsetY = 8.dp)
                .background(Brush.linearGradient(listOf(CardWhite.copy(alpha = 0.96f), CardWhite.copy(alpha = 0.90f))), RoundedCornerShape(30.dp))
                .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(30.dp))
                .padding(horizontal = 6.dp, vertical = 10.dp),
            Arrangement.SpaceAround, Alignment.CenterVertically
        ) {
            items.forEachIndexed { i, item ->
                val isActive = i == selected
                val scale by animateFloatAsState(if (isActive) 1.10f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy), label = "navScale")
                Column(
                    Modifier.scale(scale).clickable { selected = i }.padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(if (isActive) 44.dp else 36.dp).background(if (isActive) BlueAccent else Color.Transparent, RoundedCornerShape(14.dp)),
                        Alignment.Center
                    ) { Text(item.symbol, fontSize = 18.sp, color = if (isActive) Color.White else TextSecondary) }
                    Spacer(Modifier.height(3.dp))
                    Text(item.label, fontSize = 9.sp, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        color = if (isActive) BlueAccent else TextSecondary, letterSpacing = 0.3.sp)
                }
            }
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float =
    start + (stop - start) * fraction.coerceIn(0f, 1f)

private fun lerp(start: Dp, stop: Dp, fraction: Float): Dp =
    (start.value + (stop.value - start.value) * fraction.coerceIn(0f, 1f)).dp