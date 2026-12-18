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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetItem
import com.example.data.model.AssetRecord
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentAssetType
import com.example.data.model.InvestmentPlatform
import com.example.data.model.InvestmentPortfolioSummary
import com.example.data.model.InvestmentTradeRecord
import com.example.data.model.PortfolioCompositionCategory
import com.example.data.model.Transaction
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
import com.example.ui.theme.contrastingContentColor
import com.example.ui.components.FinancialDataPoint
import com.example.util.CurrencyHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

private sealed class UnifiedAssetDisplayItem {
    abstract val sortName: String
    abstract val sortValue: Double
    abstract val isCashOrOtherGroup: Boolean

    data class Portfolio(val asset: InvestmentAsset) : UnifiedAssetDisplayItem() {
        override val sortName: String get() = asset.name.lowercase()
        override val sortValue: Double get() = asset.currentValue
        override val isCashOrOtherGroup: Boolean get() = false
    }

    data class Legacy(val asset: AssetItem) : UnifiedAssetDisplayItem() {
        override val sortName: String get() = asset.name.lowercase()
        override val sortValue: Double get() = asset.realValue
        override val isCashOrOtherGroup: Boolean
            get() {
                val t = asset.assetType.lowercase()
                val isCapitalMarket = asset.isStock || asset.tickerSymbol.isNotBlank() ||
                    t.contains("saham") || t.contains("reksa") || t.contains("emas") ||
                    t.contains("kripto") || t.contains("crypto") || t.contains("obligasi") ||
                    t.contains("deposito")
                return !isCapitalMarket
            }
    }
}

private fun legacyMatchesType(asset: AssetItem, type: InvestmentAssetType): Boolean {
    val t = asset.assetType.lowercase()
    val n = asset.name.lowercase()
    val p = asset.platform.lowercase()
    return when (type) {
        InvestmentAssetType.SAHAM -> asset.isStock || asset.tickerSymbol.isNotBlank() || t.contains("saham") || n.contains("saham") || p.contains("stock")
        InvestmentAssetType.REKSADANA_PASAR_UANG,
        InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP,
        InvestmentAssetType.REKSADANA_CAMPURAN,
        InvestmentAssetType.REKSADANA_SAHAM -> t.contains("reksa") || n.contains("reksa") || p.contains("bibit") || p.contains("bareksa")
        InvestmentAssetType.EMAS -> t.contains("emas") || n.contains("emas") || t.contains("gold") || p.contains("antam") || p.contains("pegadaian")
        InvestmentAssetType.CRYPTO -> t.contains("kripto") || t.contains("crypto") || n.contains("btc") || n.contains("bitcoin") || p.contains("indodax") || p.contains("tokocrypto")
        InvestmentAssetType.OBLIGASI -> t.contains("obligasi") || n.contains("sbn") || t.contains("bond")
        InvestmentAssetType.DEPOSITO -> t.contains("deposito") || t.contains("deposit")
    }
}

private fun legacyMatchesComposition(asset: AssetItem, category: PortfolioCompositionCategory): Boolean {
    return when (category) {
        PortfolioCompositionCategory.SEMUA -> true
        PortfolioCompositionCategory.SAHAM -> legacyMatchesType(asset, InvestmentAssetType.SAHAM)
        PortfolioCompositionCategory.REKSADANA -> legacyMatchesType(asset, InvestmentAssetType.REKSADANA_PASAR_UANG)
        PortfolioCompositionCategory.EMAS -> legacyMatchesType(asset, InvestmentAssetType.EMAS)
        PortfolioCompositionCategory.CRYPTO -> legacyMatchesType(asset, InvestmentAssetType.CRYPTO)
        PortfolioCompositionCategory.OBLIGASI -> legacyMatchesType(asset, InvestmentAssetType.OBLIGASI)
        PortfolioCompositionCategory.DEPOSITO -> legacyMatchesType(asset, InvestmentAssetType.DEPOSITO)
    }
}

@Composable
fun InvestmentPortfolioSection(
    summary: InvestmentPortfolioSummary,
    assets: List<InvestmentAsset>,
    allAssetsCount: Int,
    selectedPlatformFilter: InvestmentPlatform?,
    selectedTypeFilter: InvestmentAssetType?,
    isBalanceHidden: Boolean,
    onSelectPlatformFilter: (InvestmentPlatform?) -> Unit,
    onSelectTypeFilter: (InvestmentAssetType?) -> Unit,
    onClearFilters: () -> Unit,
    onAddInvestmentClick: () -> Unit,
    onAssetClick: (InvestmentAsset) -> Unit,
    modifier: Modifier = Modifier,
    allPortfolioAssets: List<InvestmentAsset> = assets,
    chartPoints: Map<String, List<FinancialDataPoint>> = emptyMap(),
    transactions: List<Transaction> = emptyList(),
    investmentTrades: List<InvestmentTradeRecord> = emptyList(),
    selectedCompositionCategory: PortfolioCompositionCategory = PortfolioCompositionCategory.SEMUA,
    isRefreshingLivePrices: Boolean = false,
    lastRefreshTime: Long = 0L,
    onSelectCompositionCategory: (PortfolioCompositionCategory) -> Unit = {},
    onRefreshLivePrices: () -> Unit = {},
    onAddSpecificCategoryClick: (InvestmentAssetType) -> Unit = { onAddInvestmentClick() },
    onRevertTrade: (String) -> Unit = {},
    onBulkDeleteTrades: (Set<String>) -> Unit = {},
    legacyAssets: List<AssetItem> = emptyList(),
    isGrouped: Boolean = false,
    viewMode: String = "list",
    sortColumn: String = "DEFAULT",
    sortAscending: Boolean = false,
    onSortColumnClick: (String) -> Unit = {},
    onLegacyAssetClick: (AssetItem) -> Unit = {},
    legacyAssetRecords: List<Pair<AssetItem, AssetRecord>> = emptyList(),
    showSortableColumnHeaders: Boolean = false,
    selectedPeriodLabel: String = "1M",
    wallets: List<com.example.data.model.AccountWallet> = emptyList(),
    onEditTrade: (
        tradeId: String,
        updatedQuantity: Double,
        updatedPricePerUnit: Double,
        updatedCurrentPricePerUnit: Double?,
        updatedAdminFee: Double,
        updatedAdminFeeAsExpense: Boolean,
        updatedWalletName: String,
        updatedTradeDate: Long,
        updatedNote: String
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onUpdateLegacyRecord: (assetId: String, oldRecord: AssetRecord, updatedRecord: AssetRecord, updateWalletBalance: Boolean) -> Unit = { _, _, _, _ -> },
    onDeleteLegacyRecord: (assetId: String, recordId: String, revertWalletBalance: Boolean) -> Unit = { _, _, _ -> },
    onPocketClick: (com.example.data.model.InvestmentPocketGroup) -> Unit = {},
    onAddProductToPocket: (String) -> Unit = {}
) {
    var activeSectionTab by remember { mutableIntStateOf(0) } // 0 = Aset, 1 = Ringkasan, 2 = Riwayat

    val filteredLegacyAssets = remember(
        legacyAssets,
        selectedPlatformFilter,
        selectedTypeFilter,
        selectedCompositionCategory
    ) {
        legacyAssets.filter { asset ->
            val matchPlatform = selectedPlatformFilter == null ||
                asset.platform.contains(selectedPlatformFilter.displayName, ignoreCase = true)
            val matchType = selectedTypeFilter == null || legacyMatchesType(asset, selectedTypeFilter)
            val matchComp = legacyMatchesComposition(asset, selectedCompositionCategory)
            matchPlatform && matchType && matchComp
        }
    }

    val combinedTotalAssetsValue = remember(summary, legacyAssets, filteredLegacyAssets, allPortfolioAssets) {
        if (legacyAssets.isEmpty()) summary.totalCurrentValue
        else allPortfolioAssets.sumOf { it.currentValue } + legacyAssets.sumOf { it.realValue }
    }

    val displaySummary = remember(summary, legacyAssets, filteredLegacyAssets) {
        if (legacyAssets.isEmpty()) {
            summary
        } else {
            val legacyValue = filteredLegacyAssets.sumOf { it.realValue }
            val legacyCapital = filteredLegacyAssets.sumOf {
                if (it.costBasis > 0.0) it.costBasis else it.realValue
            }
            InvestmentPortfolioSummary(
                totalCurrentValue = summary.totalCurrentValue + legacyValue,
                totalInvestedCapital = summary.totalInvestedCapital + legacyCapital,
                assetCount = summary.assetCount + filteredLegacyAssets.size
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("investment_portfolio_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Header + Live Refresh & Add CTAs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (legacyAssets.isEmpty()) "Portofolio Investasi" else "Portofolio & Aset",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
                Text(
                    text = "Saham Global, Reksa Dana NAB Live, Emas, Crypto & Aset Lainnya",
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier
                        .clickable(enabled = !isRefreshingLivePrices) { onRefreshLivePrices() }
                        .testTag("btn_refresh_live_portfolio")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isRefreshingLivePrices) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = AccentBlue)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Perbarui Harga Live", tint = IncomeGreen, modifier = Modifier.size(15.dp))
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isRefreshingLivePrices) "Sync..." else "Live",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AccentBlue.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .clickable { onAddInvestmentClick() }
                        .testTag("btn_add_investment_asset")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah Aset Investasi",
                            tint = AccentBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Tambah",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentBlue
                        )
                    }
                }
            }
        }

        // Sub-Tab Selector: Aset | Ringkasan | Riwayat
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = DarkSurface,
            border = BorderStroke(1.dp, DarkCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Aset", "Ringkasan", "Riwayat").forEachIndexed { idx, title ->
                    val selected = activeSectionTab == idx
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (selected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated.copy(alpha = 0.35f),
                        border = if (selected) BorderStroke(1.dp, AccentBlue) else null,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeSectionTab = idx }
                            .testTag("tab_portfolio_$idx")
                    ) {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) TextWhite else TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Summary Card always visible across tabs
        InvestmentPortfolioSummaryCard(
            summary = displaySummary,
            isBalanceHidden = isBalanceHidden,
            lastRefreshTime = lastRefreshTime
        )

        when (activeSectionTab) {
            1 -> {
                PortfolioPerformanceChartCard(
                    chartPoints = chartPoints,
                    isBalanceHidden = isBalanceHidden
                )
                PortfolioCompositionCard(
                    allPortfolioAssets = allPortfolioAssets,
                    selectedCategory = selectedCompositionCategory,
                    isBalanceHidden = isBalanceHidden,
                    onSelectCategory = onSelectCompositionCategory,
                    legacyAssets = legacyAssets
                )
            }
            2 -> {
                InvestmentJournalView(
                    trades = investmentTrades,
                    portfolioAssets = allPortfolioAssets,
                    isBalanceHidden = isBalanceHidden,
                    onRevertTrade = onRevertTrade,
                    onBulkDeleteTrades = onBulkDeleteTrades,
                    showHeaderBanner = true,
                    legacyAssetRecords = legacyAssetRecords,
                    onLegacyAssetClick = onLegacyAssetClick,
                    wallets = wallets,
                    onEditTrade = onEditTrade,
                    onUpdateLegacyRecord = onUpdateLegacyRecord,
                    onDeleteLegacyRecord = onDeleteLegacyRecord
                )
            }
            else -> {
                // Composition Bar + Category Pills
                PortfolioCompositionCard(
                    allPortfolioAssets = allPortfolioAssets,
                    selectedCategory = selectedCompositionCategory,
                    isBalanceHidden = isBalanceHidden,
                    onSelectCategory = onSelectCompositionCategory,
                    legacyAssets = legacyAssets
                )

                // Filter Chips: Platform & Jenis Aset
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filter Platform", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
                        if (selectedPlatformFilter != null || selectedTypeFilter != null || selectedCompositionCategory != PortfolioCompositionCategory.SEMUA) {
                            TextButton(
                                onClick = onClearFilters,
                                modifier = Modifier.testTag("btn_clear_investment_filters")
                            ) {
                                Icon(Icons.Default.FilterAltOff, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset Filter", fontSize = 11.sp, color = AccentBlue)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PortfolioFilterChip(
                            label = "Semua",
                            selected = selectedPlatformFilter == null,
                            onClick = { onSelectPlatformFilter(null) },
                            modifier = Modifier.testTag("filter_platform_ALL")
                        )
                        InvestmentPlatform.entries.forEach { platform ->
                            PortfolioFilterChip(
                                label = platform.displayName,
                                selected = selectedPlatformFilter == platform,
                                onClick = {
                                    onSelectPlatformFilter(if (selectedPlatformFilter == platform) null else platform)
                                },
                                modifier = Modifier.testTag("filter_platform_${platform.name}")
                            )
                        }
                    }

                    Text("Filter Jenis Aset", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PortfolioFilterChip(
                            label = "Semua",
                            selected = selectedTypeFilter == null,
                            onClick = { onSelectTypeFilter(null) },
                            modifier = Modifier.testTag("filter_type_ALL")
                        )
                        InvestmentAssetType.entries.forEach { type ->
                            PortfolioFilterChip(
                                label = type.shortLabel,
                                selected = selectedTypeFilter == type,
                                onClick = {
                                    onSelectTypeFilter(if (selectedTypeFilter == type) null else type)
                                },
                                modifier = Modifier.testTag("filter_type_${type.name}")
                            )
                        }
                    }
                }

                // Unified Sortable Headers in List View
                val combinedAllCount = allAssetsCount + legacyAssets.size
                val hasVisibleAssets = assets.isNotEmpty() || filteredLegacyAssets.isNotEmpty()

                if (showSortableColumnHeaders && viewMode == "list" && hasVisibleAssets) {
                    SortableColumnHeaderRow(
                        leftLabel = "Nama",
                        middleLabel = "Saldo",
                        rightLabel = "%",
                        activeColumn = sortColumn,
                        isAscending = sortAscending,
                        onColumnClick = onSortColumnClick
                    )
                }

                // Unified Asset List or Category Empty State
                if (!hasVisibleAssets) {
                    val emptyCategoryType = when (selectedCompositionCategory) {
                        PortfolioCompositionCategory.SAHAM -> InvestmentAssetType.SAHAM
                        PortfolioCompositionCategory.REKSADANA -> InvestmentAssetType.REKSADANA_PASAR_UANG
                        PortfolioCompositionCategory.EMAS -> InvestmentAssetType.EMAS
                        PortfolioCompositionCategory.CRYPTO -> InvestmentAssetType.CRYPTO
                        PortfolioCompositionCategory.OBLIGASI -> InvestmentAssetType.OBLIGASI
                        PortfolioCompositionCategory.DEPOSITO -> InvestmentAssetType.DEPOSITO
                        PortfolioCompositionCategory.SEMUA -> null
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, DarkCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.CandlestickChart, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(34.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = when {
                                    combinedAllCount == 0 -> "Belum Ada Aset Investasi"
                                    selectedCompositionCategory != PortfolioCompositionCategory.SEMUA ->
                                        "Belum Ada ${selectedCompositionCategory.label}"
                                    else -> "Tidak Ada Aset Sesuai Filter"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (combinedAllCount == 0) {
                                    "Pantau saham IDX & global, reksa dana NAB live, emas, crypto, deposito, dan aset lainnya."
                                } else {
                                    "Tambah posisi baru di kategori ini atau ubah filter untuk melihat aset lainnya."
                                },
                                fontSize = 11.5.sp,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    when {
                                        combinedAllCount == 0 -> onAddInvestmentClick()
                                        emptyCategoryType != null -> onAddSpecificCategoryClick(emptyCategoryType)
                                        else -> onClearFilters()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentBlue,
                                    contentColor = contrastingContentColor(AccentBlue)
                                ),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(
                                    text = when {
                                        combinedAllCount == 0 -> "Tambah Aset Pertama"
                                        emptyCategoryType != null -> "+ Tambah ${selectedCompositionCategory.label}"
                                        else -> "Tampilkan Semua"
                                    },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    val (pocketGroups, standaloneAssets) = remember(assets) {
                        buildInvestmentPocketGroups(assets)
                    }
                    val showPocketCards = sortColumn == "DEFAULT" && pocketGroups.isNotEmpty()
                    val listAssetsForUnified = if (showPocketCards) standaloneAssets else assets

                    if (showPocketCards) {
                        UnifiedGroupHeaderRow(
                            label = "Kantong Reksa Dana (${pocketGroups.size})",
                            totalValue = pocketGroups.sumOf { it.totalCurrentValue },
                            dotColor = AccentBlue,
                            isBalanceHidden = isBalanceHidden
                        )
                        pocketGroups.forEach { pocket ->
                            InvestmentPocketCard(
                                pocket = pocket,
                                isBalanceHidden = isBalanceHidden,
                                onClick = { onPocketClick(pocket) },
                                onAddProductClick = { onAddProductToPocket(pocket.pocketName) }
                            )
                        }
                    }

                    val unifiedItems = remember(listAssetsForUnified, filteredLegacyAssets, sortColumn, sortAscending) {
                        val raw = listAssetsForUnified.map { UnifiedAssetDisplayItem.Portfolio(it) } +
                            filteredLegacyAssets.map { UnifiedAssetDisplayItem.Legacy(it) }
                        when (sortColumn) {
                            "NAME" -> if (sortAscending) raw.sortedBy { it.sortName } else raw.sortedByDescending { it.sortName }
                            "BALANCE", "PERCENT" -> if (sortAscending) raw.sortedBy { it.sortValue } else raw.sortedByDescending { it.sortValue }
                            else -> raw
                        }
                    }

                    val showGroupedSections = isGrouped &&
                        sortColumn == "DEFAULT" &&
                        selectedCompositionCategory == PortfolioCompositionCategory.SEMUA &&
                        selectedTypeFilter == null &&
                        selectedPlatformFilter == null &&
                        filteredLegacyAssets.isNotEmpty()

                    if (showGroupedSections) {
                        val capitalMarketItems = unifiedItems.filter { !it.isCashOrOtherGroup }
                        val cashAndOtherItems = unifiedItems.filter { it.isCashOrOtherGroup }

                        if (capitalMarketItems.isNotEmpty()) {
                            UnifiedGroupHeaderRow(
                                label = "Investasi & Portofolio (${capitalMarketItems.size})",
                                totalValue = capitalMarketItems.sumOf { it.sortValue },
                                dotColor = IncomeGreen,
                                isBalanceHidden = isBalanceHidden
                            )
                            UnifiedAssetCollectionRender(
                                items = capitalMarketItems,
                                viewMode = viewMode,
                                totalAssetsValue = combinedTotalAssetsValue,
                                selectedPeriodLabel = selectedPeriodLabel,
                                isBalanceHidden = isBalanceHidden,
                                onPortfolioAssetClick = onAssetClick,
                                onLegacyAssetClick = onLegacyAssetClick
                            )
                        }

                        if (cashAndOtherItems.isNotEmpty()) {
                            UnifiedGroupHeaderRow(
                                label = "Kas, Properti & Aset Lain (${cashAndOtherItems.size})",
                                totalValue = cashAndOtherItems.sumOf { it.sortValue },
                                dotColor = AccentBlue,
                                isBalanceHidden = isBalanceHidden
                            )
                            UnifiedAssetCollectionRender(
                                items = cashAndOtherItems,
                                viewMode = viewMode,
                                totalAssetsValue = combinedTotalAssetsValue,
                                selectedPeriodLabel = selectedPeriodLabel,
                                isBalanceHidden = isBalanceHidden,
                                onPortfolioAssetClick = onAssetClick,
                                onLegacyAssetClick = onLegacyAssetClick
                            )
                        }
                    } else if (unifiedItems.isNotEmpty()) {
                        if (showPocketCards) {
                            UnifiedGroupHeaderRow(
                                label = "Aset Lainnya (${unifiedItems.size})",
                                totalValue = unifiedItems.sumOf { it.sortValue },
                                dotColor = IncomeGreen,
                                isBalanceHidden = isBalanceHidden
                            )
                        }
                        UnifiedAssetCollectionRender(
                            items = unifiedItems,
                            viewMode = viewMode,
                            totalAssetsValue = combinedTotalAssetsValue,
                            selectedPeriodLabel = selectedPeriodLabel,
                            isBalanceHidden = isBalanceHidden,
                            onPortfolioAssetClick = onAssetClick,
                            onLegacyAssetClick = onLegacyAssetClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnifiedGroupHeaderRow(
    label: String,
    totalValue: Double,
    dotColor: androidx.compose.ui.graphics.Color,
    isBalanceHidden: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextWhite
            )
        }
        Text(
            text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(totalValue),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextWhite
        )
    }
}

@Composable
private fun UnifiedAssetCollectionRender(
    items: List<UnifiedAssetDisplayItem>,
    viewMode: String,
    totalAssetsValue: Double,
    selectedPeriodLabel: String,
    isBalanceHidden: Boolean,
    onPortfolioAssetClick: (InvestmentAsset) -> Unit,
    onLegacyAssetClick: (AssetItem) -> Unit
) {
    if (viewMode == "grid") {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { item ->
                    when (item) {
                        is UnifiedAssetDisplayItem.Portfolio -> {
                            InvestmentAssetGridCard(
                                asset = item.asset,
                                totalAssetsValue = totalAssetsValue,
                                isBalanceHidden = isBalanceHidden,
                                modifier = Modifier.weight(1f),
                                onClick = { onPortfolioAssetClick(item.asset) }
                            )
                        }
                        is UnifiedAssetDisplayItem.Legacy -> {
                            LegacySingleAssetGridCard(
                                asset = item.asset,
                                totalAssetsValue = totalAssetsValue,
                                selectedPeriod = selectedPeriodLabel,
                                isBalanceHidden = isBalanceHidden,
                                modifier = Modifier.weight(1f),
                                onClick = { onLegacyAssetClick(item.asset) }
                            )
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    } else {
        items.forEach { item ->
            when (item) {
                is UnifiedAssetDisplayItem.Portfolio -> {
                    InvestmentAssetCard(
                        asset = item.asset,
                        isBalanceHidden = isBalanceHidden,
                        onClick = { onPortfolioAssetClick(item.asset) }
                    )
                }
                is UnifiedAssetDisplayItem.Legacy -> {
                    AssetListCard(
                        asset = item.asset,
                        totalAssets = totalAssetsValue,
                        isBalanceHidden = isBalanceHidden,
                        onAssetClick = onLegacyAssetClick
                    )
                }
            }
        }
    }
}

@Composable
private fun InvestmentAssetGridCard(
    asset: InvestmentAsset,
    totalAssetsValue: Double,
    isBalanceHidden: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val pnlColor = if (asset.isProfit) IncomeGreen else ExpenseRed
    val pctShare = if (totalAssetsValue > 0.0) {
        String.format(Locale.US, "%.1f", (asset.currentValue / totalAssetsValue) * 100.0)
    } else "0"
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("investment_asset_card_${asset.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (asset.cleanTicker.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(6.dp), color = AccentBlue.copy(alpha = 0.2f)) {
                        Text(
                            text = asset.cleanTicker,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Surface(shape = RoundedCornerShape(6.dp), color = DarkBackground) {
                        Text(
                            text = asset.assetType.shortLabel,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = pnlColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "${String.format(Locale.US, "%+.1f", asset.unrealizedProfitLossPercent)}%",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = pnlColor,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = asset.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = buildString {
                    append("$pctShare% • ${asset.effectivePlatformName}")
                    if (asset.pocketName.isNotBlank()) append(" • ${asset.pocketName}")
                },
                fontSize = 10.5.sp,
                color = TextSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(asset.currentValue),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LegacySingleAssetGridCard(
    asset: AssetItem,
    totalAssetsValue: Double,
    selectedPeriod: String,
    isBalanceHidden: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val percent = if (totalAssetsValue > 0.0) {
        String.format(Locale.US, "%.1f", (asset.realValue / totalAssetsValue) * 100.0)
    } else "0"
    val displayPct = if (asset.isStock && asset.averagePrice > 0.0 && asset.currentPrice > 0.0) {
        asset.calculatedPerformancePercent
    } else 0.0
    val badgeColor = when {
        displayPct > 0.05 -> IncomeGreen
        displayPct < -0.05 -> ExpenseRed
        else -> TextMuted
    }
    val badgeText = "${if (displayPct > 0.05) "+" else ""}${String.format(Locale.US, "%.1f", displayPct)}% $selectedPeriod"

    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                com.example.util.AssetLogoBadge(
                    assetType = asset.assetType,
                    assetName = asset.name,
                    platform = asset.platform,
                    iconUri = asset.iconUri,
                    size = 32.dp
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = asset.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$percent% • ${asset.platform.ifBlank { asset.assetType }}",
                fontSize = 10.5.sp,
                color = TextSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(asset.realValue),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun InvestmentPortfolioSummaryCard(
    summary: InvestmentPortfolioSummary,
    isBalanceHidden: Boolean,
    modifier: Modifier = Modifier,
    lastRefreshTime: Long = 0L
) {
    val pnlColor = if (summary.isProfit) IncomeGreen else ExpenseRed
    val pnlBg = if (summary.isProfit) IncomeGreenSoft else ExpenseRedSoft
    val sign = if (summary.totalUnrealizedProfitLoss >= 0.0) "+" else ""

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("investment_portfolio_summary_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total Nilai Portofolio Saat Ini", fontSize = 11.5.sp, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (lastRefreshTime > 0L) {
                        val timeText = SimpleDateFormat("HH:mm", Locale.forLanguageTag("id-ID")).format(Date(lastRefreshTime))
                        Text("Live $timeText", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = IncomeGreen)
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = DarkSurfaceElevated) {
                        Text(
                            text = "${summary.assetCount} Aset",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(summary.totalCurrentValue),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextWhite,
                modifier = Modifier.testTag("summary_total_current_value")
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total Modal Diinvestasikan",
                        fontSize = 10.5.sp,
                        color = TextSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(summary.totalInvestedCapital),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        modifier = Modifier.testTag("summary_total_capital")
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = pnlBg,
                    border = BorderStroke(0.8.dp, pnlColor.copy(alpha = 0.45f)),
                    modifier = Modifier.weight(1.1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text("Unrealized P/L", fontSize = 10.sp, color = pnlColor)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (summary.isProfit) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = pnlColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBalanceHidden) {
                                    "•••• (${String.format(Locale.US, "%+.2f", summary.totalUnrealizedProfitLossPercent)}%)"
                                } else {
                                    "$sign${CurrencyHelper.formatRupiah(summary.totalUnrealizedProfitLoss)}"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = pnlColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!isBalanceHidden) {
                            Text(
                                text = "${String.format(Locale.US, "%+.2f", summary.totalUnrealizedProfitLossPercent)}%",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = pnlColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PortfolioFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) AccentBlue else DarkCardBorder),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) TextWhite else TextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
fun InvestmentAssetCard(
    asset: InvestmentAsset,
    isBalanceHidden: Boolean,
    onClick: () -> Unit
) {
    val pnlColor = if (asset.isProfit) IncomeGreen else ExpenseRed
    val sign = if (asset.unrealizedProfitLoss >= 0.0) "+" else ""
    val qtyLabel = when {
        asset.isStock && asset.shareMultiplier >= 100.0 -> {
            val lot = if (asset.quantity % 1.0 == 0.0) asset.quantity.toLong().toString() else String.format(Locale.US, "%.2f", asset.quantity)
            "$lot Lot · ${asset.totalUnitsOrShares.roundToLong()} lbr"
        }
        asset.assetType == InvestmentAssetType.EMAS -> {
            val g = if (asset.quantity % 1.0 == 0.0) asset.quantity.toLong().toString() else String.format(Locale.US, "%.3f", asset.quantity)
            "$g gram"
        }
        asset.assetType == InvestmentAssetType.CRYPTO -> {
            val c = if (asset.quantity % 1.0 == 0.0) asset.quantity.toLong().toString() else String.format(Locale.US, "%.4f", asset.quantity)
            "$c ${asset.effectiveUnitLabel}"
        }
        else -> {
            val unit = if (asset.quantity % 1.0 == 0.0) asset.quantity.toLong().toString() else String.format(Locale.US, "%.2f", asset.quantity)
            "$unit ${asset.effectiveUnitLabel}"
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("investment_asset_card_${asset.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.75f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (asset.cleanTicker.isNotBlank()) {
                        Surface(shape = RoundedCornerShape(6.dp), color = AccentBlue.copy(alpha = 0.2f)) {
                            Text(
                                text = if (asset.isStock && !asset.market.equals("IDX", true) && asset.market.isNotBlank()) {
                                    "${asset.cleanTicker}·${asset.market}"
                                } else asset.cleanTicker,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentBlue,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = asset.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = DarkBackground, border = BorderStroke(0.6.dp, DarkCardBorder)) {
                        Text(
                            text = asset.effectivePlatformName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = asset.assetType.shortLabel,
                        fontSize = 10.5.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (asset.lastSyncedPriceAt > 0L) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(IncomeGreen))
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                val metaText = buildString {
                    append(qtyLabel)
                    if (asset.pocketName.isNotBlank()) {
                        append(" · Kantong: ")
                        append(asset.pocketName)
                    }
                    if (asset.investmentManager.isNotBlank()) {
                        append(" · ")
                        append(asset.investmentManager)
                    } else if (asset.interestRate > 0.0) {
                        append(" · ${asset.interestRate}% p.a.")
                    }
                }
                Text(text = metaText, fontSize = 11.sp, color = TextSubtle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(asset.currentValue),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isBalanceHidden) {
                        "(${String.format(Locale.US, "%+.2f", asset.unrealizedProfitLossPercent)}%)"
                    } else {
                        "$sign${CurrencyHelper.formatRupiah(asset.unrealizedProfitLoss)}"
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = pnlColor
                )
                Text(
                    text = "${String.format(Locale.US, "%+.2f", asset.unrealizedProfitLossPercent)}%",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = pnlColor
                )
            }
        }
    }
}
