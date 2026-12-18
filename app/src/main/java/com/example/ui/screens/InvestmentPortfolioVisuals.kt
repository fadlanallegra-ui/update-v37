package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetItem
import com.example.data.model.InvestmentAsset
import com.example.data.model.PortfolioCompositionCategory
import com.example.data.model.Transaction
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite
import com.example.ui.components.FinancialDataPoint
import com.example.util.CurrencyHelper
import java.util.Locale
import kotlin.math.roundToInt

private fun compositionCategoryColor(category: PortfolioCompositionCategory): Color = when (category) {
    PortfolioCompositionCategory.SAHAM -> AccentBlue
    PortfolioCompositionCategory.REKSADANA -> IncomeGreen
    PortfolioCompositionCategory.EMAS -> Color(0xFFF59E0B)
    PortfolioCompositionCategory.CRYPTO -> Color(0xFF8B5CF6)
    PortfolioCompositionCategory.OBLIGASI -> Color(0xFF06B6D4)
    PortfolioCompositionCategory.DEPOSITO -> Color(0xFF14B8A6)
    PortfolioCompositionCategory.SEMUA -> AccentBlue
}

private fun legacyAssetToCompositionCategory(asset: AssetItem): PortfolioCompositionCategory? {
    val t = asset.assetType.lowercase()
    val n = asset.name.lowercase()
    val p = asset.platform.lowercase()
    return when {
        asset.isStock || asset.tickerSymbol.isNotBlank() || t.contains("saham") || n.contains("saham") || p.contains("stock") ->
            PortfolioCompositionCategory.SAHAM
        t.contains("reksa") || n.contains("reksa") || p.contains("bibit") || p.contains("bareksa") ->
            PortfolioCompositionCategory.REKSADANA
        t.contains("emas") || n.contains("emas") || t.contains("gold") || p.contains("antam") || p.contains("pegadaian") ->
            PortfolioCompositionCategory.EMAS
        t.contains("kripto") || t.contains("crypto") || n.contains("btc") || n.contains("bitcoin") || p.contains("indodax") || p.contains("tokocrypto") ->
            PortfolioCompositionCategory.CRYPTO
        t.contains("obligasi") || n.contains("sbn") || t.contains("bond") ->
            PortfolioCompositionCategory.OBLIGASI
        t.contains("deposito") || t.contains("deposit") ->
            PortfolioCompositionCategory.DEPOSITO
        else -> null
    }
}

@Composable
fun PortfolioCompositionCard(
    allPortfolioAssets: List<InvestmentAsset>,
    selectedCategory: PortfolioCompositionCategory,
    isBalanceHidden: Boolean,
    onSelectCategory: (PortfolioCompositionCategory) -> Unit,
    legacyAssets: List<AssetItem> = emptyList()
) {
    val totalVal = allPortfolioAssets.sumOf { it.currentValue.coerceAtLeast(0.0) } +
        legacyAssets.sumOf { it.realValue.coerceAtLeast(0.0) }
    val categories = PortfolioCompositionCategory.entries.filter { it != PortfolioCompositionCategory.SEMUA }

    val breakdown = categories.map { cat ->
        val matchedInv = allPortfolioAssets.filter { cat.matches(it.assetType) }
        val matchedLegacy = legacyAssets.filter { legacyAssetToCompositionCategory(it) == cat }
        val sum = matchedInv.sumOf { it.currentValue.coerceAtLeast(0.0) } +
            matchedLegacy.sumOf { it.realValue.coerceAtLeast(0.0) }
        val pct = if (totalVal > 0.0) (sum / totalVal) * 100.0 else 0.0
        Triple(cat, sum, pct)
    }
    val otherLegacySum = legacyAssets
        .filter { legacyAssetToCompositionCategory(it) == null }
        .sumOf { it.realValue.coerceAtLeast(0.0) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("portfolio_composition_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = null,
                        tint = AccentBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Komposisi Aset",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                }
                Text(
                    text = if (selectedCategory == PortfolioCompositionCategory.SEMUA) "Semua Kategori"
                    else selectedCategory.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentBlue
                )
            }

            // Proportional Stacked Bar
            if (totalVal <= 0.0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(DarkSurfaceElevated)
                )
            } else {
                val activeSegments = breakdown.filter { it.second > 0.0 }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    activeSegments.forEach { (cat, sum, _) ->
                        val ratio = (sum / totalVal).toFloat().coerceAtLeast(0.03f)
                        Box(
                            modifier = Modifier
                                .weight(ratio)
                                .fillMaxHeight()
                                .background(compositionCategoryColor(cat))
                        )
                    }
                    if (otherLegacySum > 0.0) {
                        val ratio = (otherLegacySum / totalVal).toFloat().coerceAtLeast(0.03f)
                        Box(
                            modifier = Modifier
                                .weight(ratio)
                                .fillMaxHeight()
                                .background(Color(0xFF64748B))
                        )
                    }
                }
            }

            // Category Pills Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PortfolioCompositionCategory.entries.forEach { cat ->
                    val isSelected = selectedCategory == cat
                    val pctText = if (cat == PortfolioCompositionCategory.SEMUA) {
                        "${allPortfolioAssets.size + legacyAssets.size}"
                    } else {
                        val pct = breakdown.firstOrNull { it.first == cat }?.third ?: 0.0
                        "${pct.roundToInt()}%"
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .clickable { onSelectCategory(cat) }
                            .testTag("composition_pill_${cat.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (cat != PortfolioCompositionCategory.SEMUA) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(compositionCategoryColor(cat))
                                )
                            }
                            Text(
                                text = cat.label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) TextWhite else TextMuted
                            )
                            Text(
                                text = pctText,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) AccentBlue else TextSubtle
                            )
                        }
                    }
                }
            }

            if (selectedCategory != PortfolioCompositionCategory.SEMUA) {
                val match = breakdown.firstOrNull { it.first == selectedCategory }
                if (match != null && match.second > 0.0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Porsi ${selectedCategory.label}",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                        Text(
                            text = if (isBalanceHidden) "Rp •••••• (${String.format(Locale.US, "%.1f", match.third)}%)"
                            else "${CurrencyHelper.formatRupiah(match.second)} (${String.format(Locale.US, "%.1f", match.third)}%)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PortfolioPerformanceChartCard(
    chartPoints: Map<String, List<FinancialDataPoint>>,
    isBalanceHidden: Boolean
) {
    val timeframes = listOf("24J", "7H", "30H", "1THN")
    var selectedTf by remember { mutableStateOf("24J") }
    val points = chartPoints[selectedTf].orEmpty()
    var touchedIndex by remember(selectedTf) { mutableIntStateOf(-1) }

    val activePoint = points.getOrNull(touchedIndex) ?: points.lastOrNull()
    val trendUp = (activePoint?.deltaAmount ?: 0.0) >= 0.0
    val lineColor = if (trendUp) IncomeGreen else ExpenseRed

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("portfolio_performance_chart_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ShowChart, contentDescription = null, tint = lineColor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Grafik Kinerja Portofolio", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    timeframes.forEach { tf ->
                        val selected = selectedTf == tf
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                            border = BorderStroke(0.8.dp, if (selected) AccentBlue else DarkCardBorder),
                            modifier = Modifier.clickable { selectedTf = tf }
                        ) {
                            Text(
                                text = tf,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) AccentBlue else TextMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (activePoint != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(activePoint.dateLabel, fontSize = 10.5.sp, color = TextSubtle)
                        Text(
                            text = if (isBalanceHidden) "Rp ••••••••" else activePoint.formattedValue,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWhite
                        )
                    }
                    val sign = if (activePoint.deltaAmount >= 0.0) "+" else ""
                    Text(
                        text = if (isBalanceHidden) {
                            "(${String.format(Locale.US, "%+.2f", activePoint.percentChange)}%)"
                        } else {
                            "$sign${CurrencyHelper.formatRupiah(activePoint.deltaAmount)} (${String.format(Locale.US, "%+.2f", activePoint.percentChange)}%)"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = lineColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (points.size >= 2) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                val idx = ((offset.x / size.width.coerceAtLeast(1)) * (points.size - 1))
                                    .roundToInt()
                                    .coerceIn(0, points.lastIndex)
                                touchedIndex = idx
                            }
                        }
                        .pointerInput(points) {
                            detectHorizontalDragGestures(
                                onDragEnd = { touchedIndex = -1 },
                                onHorizontalDrag = { change, _ ->
                                    val idx = ((change.position.x / size.width.coerceAtLeast(1)) * (points.size - 1))
                                        .roundToInt()
                                        .coerceIn(0, points.lastIndex)
                                    touchedIndex = idx
                                }
                            )
                        }
                ) {
                    val values = points.map { it.value.toFloat() }
                    val minVal = values.minOrNull() ?: 0f
                    val maxVal = values.maxOrNull() ?: 1f
                    val span = (maxVal - minVal).takeIf { it > 0.01f } ?: 1f
                    val stepX = size.width / (points.size - 1).coerceAtLeast(1)

                    val coords = values.mapIndexed { i, v ->
                        val x = i * stepX
                        val normY = (v - minVal) / span
                        val y = size.height * 0.88f - (normY * size.height * 0.72f)
                        Offset(x, y)
                    }

                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        coords.drop(1).forEach { pt -> lineTo(pt.x, pt.y) }
                    }
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, size.height)
                        lineTo(coords.first().x, size.height)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.28f), Color.Transparent))
                    )
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    val highlightIdx = if (touchedIndex in coords.indices) touchedIndex else coords.lastIndex
                    val hp = coords[highlightIdx]
                    drawCircle(color = lineColor, radius = 5.dp.toPx(), center = hp)
                    drawCircle(color = DarkSurface, radius = 2.5.dp.toPx(), center = hp)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tambahkan aset untuk melihat grafik kinerja.",
                        fontSize = 11.5.sp,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun PortfolioHistoryList(
    transactions: List<Transaction>,
    portfolioAssets: List<InvestmentAsset>,
    isBalanceHidden: Boolean
) {
    val assetIds = remember(portfolioAssets) { portfolioAssets.map { it.id }.toSet() }
    val invTransactions = remember(transactions, assetIds) {
        transactions.filter { tx ->
            (tx.targetAssetId.isNotBlank() && tx.targetAssetId in assetIds) ||
                tx.category.equals("Investasi", ignoreCase = true) ||
                tx.category.equals("INVESTASI", ignoreCase = true)
        }.sortedByDescending { it.year * 10_000 + it.monthIndex * 100 + it.dayOfMonth }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("portfolio_history_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Riwayat Pembelian & Mutasi", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            }

            if (invTransactions.isEmpty()) {
                Text(
                    text = "Belum ada riwayat transaksi investasi tercatat. Pilih dompet sumber saat menambah aset untuk mencatat mutasi otomatis.",
                    fontSize = 11.5.sp,
                    color = TextMuted,
                    lineHeight = 16.sp
                )
            } else {
                invTransactions.take(25).forEachIndexed { idx, tx ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.title.ifBlank { tx.targetAssetName.ifBlank { "Investasi" } },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${tx.dayOfMonth}/${tx.monthIndex}/${tx.year} · Dari ${tx.accountName}",
                                fontSize = 10.5.sp,
                                color = TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(tx.amount),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentBlue
                        )
                    }
                    if (idx < invTransactions.take(25).lastIndex) {
                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}
