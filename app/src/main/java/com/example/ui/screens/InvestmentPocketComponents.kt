package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentAssetType
import com.example.data.model.InvestmentPocketGroup
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.ExpenseRedSoft
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TrophyYellow
import com.example.util.CurrencyHelper
import java.util.Locale

fun buildInvestmentPocketGroups(
    assets: List<InvestmentAsset>
): Pair<List<InvestmentPocketGroup>, List<InvestmentAsset>> {
    val active = assets.filter { !it.isDeleted }
    val pocketed = active.filter { it.assetType.isMutualFund && it.pocketName.trim().isNotBlank() }
    val standalone = active.filterNot { it.assetType.isMutualFund && it.pocketName.trim().isNotBlank() }

    val groups = pocketed
        .groupBy { it.pocketName.trim().lowercase(Locale.US) }
        .entries
        .map { (key, groupAssets) ->
            val sortedAssets = groupAssets.sortedByDescending { it.currentValue }
            val displayName = sortedAssets.first().pocketName.trim()
            val platforms = sortedAssets.map { it.effectivePlatformName }.distinct().joinToString(", ")
            InvestmentPocketGroup(
                pocketKey = key,
                pocketName = displayName,
                platformName = platforms,
                assets = sortedAssets
            )
        }
        .sortedByDescending { it.totalCurrentValue }

    return groups to standalone
}

fun mutualFundTypeColor(type: InvestmentAssetType): Color = when (type) {
    InvestmentAssetType.REKSADANA_PASAR_UANG -> AccentBlue
    InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP -> Color(0xFF06B6D4)
    InvestmentAssetType.REKSADANA_CAMPURAN -> TrophyYellow
    InvestmentAssetType.REKSADANA_SAHAM -> IncomeGreen
    else -> AccentBlue
}

@Composable
fun InvestmentPocketCard(
    pocket: InvestmentPocketGroup,
    isBalanceHidden: Boolean,
    onClick: () -> Unit,
    onAddProductClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pnlColor = if (pocket.isProfit) IncomeGreen else ExpenseRed
    val pnlBg = if (pocket.isProfit) IncomeGreenSoft else ExpenseRedSoft
    val pnlSign = if (pocket.totalUnrealizedProfitLoss >= 0.0) "+" else ""
    val totalPosValue = pocket.assets.sumOf { it.currentValue.coerceAtLeast(0.0) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("investment_pocket_card_${pocket.pocketKey}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header: Pocket icon + Name + Product count + "+ Produk" CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AccentBlue.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.FolderSpecial,
                                contentDescription = null,
                                tint = AccentBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = pocket.pocketName,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = DarkSurfaceElevated,
                                border = BorderStroke(0.6.dp, DarkCardBorder)
                            ) {
                                Text(
                                    text = "${pocket.productCount} Produk",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = pocket.platformName.ifBlank { "Reksa Dana" },
                            fontSize = 11.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AccentBlue.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable { onAddProductClick() }
                        .testTag("btn_quick_add_pocket_${pocket.pocketKey}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah produk ke kantong ${pocket.pocketName}",
                            tint = AccentBlue,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Produk",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentBlue
                        )
                    }
                }
            }

            // Accumulated Value + Modal + Accumulated PnL
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Total Nilai Kantong", fontSize = 10.5.sp, color = TextSubtle)
                    Text(
                        text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(pocket.totalCurrentValue),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWhite
                    )
                    Text(
                        text = if (isBalanceHidden) "Modal Rp ••••••" else "Modal ${CurrencyHelper.formatRupiah(pocket.totalInvestedCapital)}",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = pnlBg,
                    border = BorderStroke(0.8.dp, pnlColor.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Akumulasi PnL",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = pnlColor
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (pocket.isProfit) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = pnlColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isBalanceHidden) "••••" else "$pnlSign${CurrencyHelper.formatRupiah(pocket.totalUnrealizedProfitLoss)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = pnlColor
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "%+.2f%%", pocket.totalUnrealizedProfitLossPercent),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = pnlColor
                        )
                    }
                }
            }

            // Proportional Subtype Allocation Bar across products in the pocket
            if (totalPosValue > 0.0) {
                val groupedTypes = pocket.assets.groupBy { it.assetType }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                ) {
                    groupedTypes.entries.forEachIndexed { idx, (type, list) ->
                        val ratio = (list.sumOf { it.currentValue.coerceAtLeast(0.0) } / totalPosValue).toFloat().coerceAtLeast(0.02f)
                        if (idx > 0) Spacer(modifier = Modifier.width(2.dp))
                        Box(
                            modifier = Modifier
                                .weight(ratio)
                                .fillMaxHeight()
                                .background(mutualFundTypeColor(type))
                        )
                    }
                }
            }

            // Mutual fund type badges inside this pocket
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                pocket.assets.groupBy { it.assetType }.forEach { (type, list) ->
                    val dotColor = mutualFundTypeColor(type)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkBackground,
                        border = BorderStroke(0.6.dp, DarkCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
                            Text(
                                text = if (list.size > 1) "${type.shortLabel} (${list.size})" else type.shortLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextWhite
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))

            // Compact preview of products inside pocket
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                pocket.assets.take(3).forEach { item ->
                    val itemPnlColor = if (item.isProfit) IncomeGreen else ExpenseRed
                    val itemSign = if (item.unrealizedProfitLoss >= 0.0) "+" else ""
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(mutualFundTypeColor(item.assetType))
                            )
                            Text(
                                text = item.name,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBalanceHidden) {
                                "•••• (${String.format(Locale.US, "%+.1f%%", item.unrealizedProfitLossPercent)})"
                            } else {
                                "${CurrencyHelper.formatCompactRupiah(item.currentValue)} ($itemSign${CurrencyHelper.formatCompactRupiah(item.unrealizedProfitLoss)})"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = itemPnlColor
                        )
                    }
                }
                if (pocket.assets.size > 3) {
                    Text(
                        text = "+${pocket.assets.size - 3} produk lainnya",
                        fontSize = 10.5.sp,
                        color = AccentBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lihat isi kantong",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentBlue
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = AccentBlue,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
