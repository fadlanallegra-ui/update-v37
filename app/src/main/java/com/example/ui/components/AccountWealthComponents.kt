package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountWallet
import com.example.data.model.Transaction
import com.example.data.model.TransactionType
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TrophyYellow
import com.example.ui.theme.TrophyYellowLight
import com.example.util.CurrencyHelper
import com.example.util.TransactionMathHelper
import java.util.Locale
import kotlin.math.roundToInt

data class WealthLevelTierInfo(
    val level: Int,
    val title: String,
    val description: String,
    val minMonths: Double,
    val targetAmount: Double,
    val isUnlocked: Boolean,
    val isCurrent: Boolean
)

data class WealthLevelSummary(
    val level: Int,
    val title: String,
    val statusBadge: String,
    val runwayMonths: Double,
    val hasExpenseBaseline: Boolean,
    val avgMonthlyExpense: Double,
    val liquidAndAssetsTotal: Double,
    val nextTargetAmount: Double,
    val progressPercent: Int,
    val tiers: List<WealthLevelTierInfo>
)

fun calculateWealthLevelSummary(
    totalWalletBalance: Double,
    totalAssets: Double,
    transactions: List<Transaction>
): WealthLevelSummary {
    val liquidAndAssets = (totalWalletBalance + totalAssets).coerceAtLeast(0.0)
    val expenseByMonth = transactions
        .filter { !it.isDeleted && it.type == TransactionType.EXPENSE && it.amount > 0.0 }
        .groupBy { it.year * 100 + it.monthIndex }
        .toSortedMap()

    val avgMonthlyExpense = if (expenseByMonth.isNotEmpty()) {
        val recentMonths = expenseByMonth.values.toList().takeLast(3)
        recentMonths.map { list -> list.sumOf { it.amount } }.average()
    } else {
        0.0
    }

    val hasBaseline = avgMonthlyExpense > 0.0
    val effectiveMonthly = if (hasBaseline) avgMonthlyExpense else 5_000_000.0
    val runwayMonths = (liquidAndAssets / effectiveMonthly).coerceAtLeast(0.0)

    val (level, title, statusBadge, floorMonths, ceilMonths) = when {
        runwayMonths >= 12.0 -> WealthLevelTuple(5, "Kebebasan", "SANGAT MAPAN", 12.0, 24.0)
        runwayMonths >= 6.0 -> WealthLevelTuple(4, "Stabil", "AMAN & STABIL", 6.0, 12.0)
        runwayMonths >= 3.0 -> WealthLevelTuple(3, "Ruang bernafas", "DIATAS RATA-RATA", 3.0, 6.0)
        runwayMonths >= 1.0 -> WealthLevelTuple(2, "Fondasi awal", "MULAI TUMBUH", 1.0, 3.0)
        else -> WealthLevelTuple(1, "Mulai melangkah", "BANGUN FONDASI", 0.0, 1.0)
    }

    val floorAmount = floorMonths * effectiveMonthly
    val nextTargetAmount = ceilMonths * effectiveMonthly
    val span = (nextTargetAmount - floorAmount).coerceAtLeast(1.0)
    val progressPercent = ((liquidAndAssets - floorAmount) / span * 100.0)
        .roundToInt()
        .coerceIn(0, 100)

    val tiers = listOf(
        WealthLevelTierInfo(
            level = 1,
            title = "Mulai melangkah",
            description = "Dana cadangan awal < 1 bulan pengeluaran",
            minMonths = 0.0,
            targetAmount = 1.0 * effectiveMonthly,
            isUnlocked = level >= 1,
            isCurrent = level == 1
        ),
        WealthLevelTierInfo(
            level = 2,
            title = "Fondasi awal",
            description = "Mencukupi 1 – 3 bulan pengeluaran",
            minMonths = 1.0,
            targetAmount = 3.0 * effectiveMonthly,
            isUnlocked = level >= 2,
            isCurrent = level == 2
        ),
        WealthLevelTierInfo(
            level = 3,
            title = "Ruang bernafas",
            description = "Bantalan darurat 3 – 6 bulan pengeluaran",
            minMonths = 3.0,
            targetAmount = 6.0 * effectiveMonthly,
            isUnlocked = level >= 3,
            isCurrent = level == 3
        ),
        WealthLevelTierInfo(
            level = 4,
            title = "Stabil",
            description = "Ketahanan finansial 6 – 12 bulan pengeluaran",
            minMonths = 6.0,
            targetAmount = 12.0 * effectiveMonthly,
            isUnlocked = level >= 4,
            isCurrent = level == 4
        ),
        WealthLevelTierInfo(
            level = 5,
            title = "Kebebasan",
            description = "Dana likuid & investasi di atas 12 bulan pengeluaran",
            minMonths = 12.0,
            targetAmount = 24.0 * effectiveMonthly,
            isUnlocked = level >= 5,
            isCurrent = level == 5
        )
    )

    return WealthLevelSummary(
        level = level,
        title = title,
        statusBadge = statusBadge,
        runwayMonths = runwayMonths,
        hasExpenseBaseline = hasBaseline,
        avgMonthlyExpense = avgMonthlyExpense,
        liquidAndAssetsTotal = liquidAndAssets,
        nextTargetAmount = nextTargetAmount,
        progressPercent = progressPercent,
        tiers = tiers
    )
}

private data class WealthLevelTuple(
    val level: Int,
    val title: String,
    val statusBadge: String,
    val floorMonths: Double,
    val ceilMonths: Double
)

@Composable
fun WealthLevelHeroCard(
    summary: WealthLevelSummary,
    isBalanceHidden: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goldBorder = Color(0xFFF59E0B).copy(alpha = 0.34f)
    val goldCardBg = Brush.linearGradient(
        colors = listOf(
            Color(0xFF231D11),
            Color(0xFF171C28)
        )
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("card_wealth_level"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, goldBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(goldCardBg)
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Gold Trophy Medal + LV badge
                    Box(
                        modifier = Modifier.size(50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0x55F59E0B),
                                            Color(0x22B45309)
                                        )
                                    )
                                )
                                .border(1.5.dp, TrophyYellow.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Level Finansial",
                                tint = TrophyYellowLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF2B200B),
                            border = BorderStroke(1.dp, TrophyYellow.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset(y = 2.dp)
                        ) {
                            Text(
                                text = "LV ${summary.level}",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TrophyYellowLight,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LEVEL SAAT INI",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = TextMuted,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = summary.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "TARGET BERIKUTNYA",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp,
                        color = TextMuted,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(summary.nextTargetAmount),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KEMAJUAN KE LEVEL BERIKUTNYA",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                    color = TextSubtle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${summary.progressPercent}%",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TrophyYellowLight
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { (summary.progressPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = TrophyYellow,
                trackColor = Color(0xFF2D2A24),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFB923C),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "MASA BERTAHAN",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            color = TextMuted
                        )
                        Text(
                            text = if (isBalanceHidden) "•• bulan pengeluaran" else "${String.format(Locale.US, "%.1f", summary.runwayMonths)} bulan pengeluaran",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = summary.statusBadge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp,
                        color = TextSubtle,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Lihat roadmap level",
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WealthLevelRoadmapSheet(
    summary: WealthLevelSummary,
    isBalanceHidden: Boolean,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(TrophyYellow.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = TrophyYellowLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Level Kekayaan & Masa Bertahan",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Berdasarkan rasio total kas & aset terhadap pengeluaran bulanan",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkSurfaceElevated,
                border = BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Kas & Aset Saat Ini", fontSize = 10.5.sp, color = TextSubtle)
                            Text(
                                text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(summary.liquidAndAssetsTotal),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = IncomeGreen
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                            Text("Rata-rata Pengeluaran/Bln", fontSize = 10.5.sp, color = TextSubtle)
                            Text(
                                text = if (isBalanceHidden) "Rp ••••••••" else if (summary.hasExpenseBaseline) CurrencyHelper.formatRupiah(summary.avgMonthlyExpense) else "Belum tercatat",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            summary.tiers.forEach { tier ->
                val bgColor = when {
                    tier.isCurrent -> Color(0x2EF59E0B)
                    tier.isUnlocked -> IncomeGreen.copy(alpha = 0.08f)
                    else -> DarkSurfaceElevated
                }
                val borderColor = when {
                    tier.isCurrent -> TrophyYellow.copy(alpha = 0.7f)
                    tier.isUnlocked -> IncomeGreen.copy(alpha = 0.3f)
                    else -> DarkCardBorder.copy(alpha = 0.5f)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (tier.isCurrent) TrophyYellow else if (tier.isUnlocked) IncomeGreen else DarkCardBorder,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (tier.isUnlocked && !tier.isCurrent) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${tier.level}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.Black
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "LV ${tier.level} · ${tier.title}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tier.isCurrent) TrophyYellowLight else TextWhite
                                )
                                Text(
                                    text = tier.description,
                                    fontSize = 10.5.sp,
                                    color = TextMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBalanceHidden) "••••" else CurrencyHelper.formatCompact(tier.targetAmount),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tier.isCurrent) TrophyYellowLight else TextSubtle
                        )
                    }
                }
            }
        }
    }
}

data class HeroCompositionSegment(
    val label: String,
    val amount: Double,
    val percent: Int,
    val color: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroProportionalBar(
    segments: List<HeroCompositionSegment>,
    modifier: Modifier = Modifier,
    topHighlightText: String? = null
) {
    val active = segments.filter { it.amount > 0.0 || it.percent > 0 }
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!topHighlightText.isNullOrBlank()) {
            Text(
                text = topHighlightText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = IncomeGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (active.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(DarkSurfaceElevated)
            )
        } else {
            val totalAmt = active.sumOf { it.amount }.coerceAtLeast(1.0)
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                active.forEachIndexed { idx, seg ->
                    val weight = ((seg.amount / totalAmt).toFloat()).coerceAtLeast(0.02f)
                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .fillMaxHeight()
                            .background(seg.color)
                    )
                    if (idx < active.lastIndex) {
                        Spacer(modifier = Modifier.width(2.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                active.forEach { seg ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(seg.color)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${seg.label} ${seg.percent}%",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSubtle,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeroGroupAndViewToggleRow(
    isGrouped: Boolean,
    onToggleGrouped: () -> Unit,
    viewMode: String,
    onViewModeChange: (String) -> Unit,
    groupedTag: String,
    gridTag: String,
    listTag: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Group by Type toggle button
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isGrouped) AccentBlue else DarkSurfaceElevated,
            border = BorderStroke(1.dp, if (isGrouped) AccentBlue else DarkCardBorder),
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onToggleGrouped)
                .testTag(groupedTag)
        ) {
            Box(
                modifier = Modifier.size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountTree,
                    contentDescription = "Kelompokkan per jenis",
                    tint = if (isGrouped) Color.White else TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Grid / List segmented pill
        Row(
            modifier = Modifier
                .background(DarkSurfaceElevated, RoundedCornerShape(10.dp))
                .border(1.dp, DarkCardBorder, RoundedCornerShape(10.dp))
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (viewMode == "grid") AccentBlue else Color.Transparent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onViewModeChange("grid") }
                    .testTag(gridTag)
            ) {
                Box(
                    modifier = Modifier.size(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = "Tampilan Kotak",
                        tint = if (viewMode == "grid") Color.White else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (viewMode == "list") AccentBlue else Color.Transparent,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onViewModeChange("list") }
                    .testTag(listTag)
            ) {
                Box(
                    modifier = Modifier.size(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ViewList,
                        contentDescription = "Tampilan Daftar",
                        tint = if (viewMode == "list") Color.White else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

fun isSavingsWallet(wallet: AccountWallet): Boolean {
    return wallet.bankType.contains("Tabungan", ignoreCase = true) || wallet.excludeFromBudget
}

fun normalizeWalletGroupLabel(wallet: AccountWallet): String {
    val raw = wallet.bankType.split("·").firstOrNull()?.trim().orEmpty()
    return when {
        raw.contains("Tabungan", ignoreCase = true) || wallet.excludeFromBudget -> "Tabungan"
        raw.contains("E-Wallet", ignoreCase = true) || raw.contains("Dompet Digital", ignoreCase = true) -> "E-Wallet"
        raw.contains("Tunai", ignoreCase = true) || raw.contains("Cash", ignoreCase = true) -> "Tunai"
        raw.contains("Kredit", ignoreCase = true) -> "Kartu Kredit"
        raw.contains("Invest", ignoreCase = true) -> "Investasi"
        raw.isNotBlank() -> raw
        else -> "Bank"
    }
}

fun findLastWalletTransaction(walletName: String, transactions: List<Transaction>): Transaction? {
    return transactions
        .asSequence()
        .filter {
            !it.isDeleted && (
                it.accountName.equals(walletName, ignoreCase = true) ||
                    (it.type == TransactionType.TRANSFER && it.toAccountName.equals(walletName, ignoreCase = true))
                )
        }
        .sortedWith(TransactionMathHelper.transactionChronologicalDescendingComparator)
        .firstOrNull()
}
