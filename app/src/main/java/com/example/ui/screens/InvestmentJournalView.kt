package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountWallet
import com.example.data.model.AssetItem
import com.example.data.model.AssetRecord
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentTradeRecord
import com.example.data.model.InvestmentTradeType
import com.example.ui.components.FullScreenModalContainer
import com.example.ui.dialogs.EditInvestmentTradeSheet
import com.example.ui.dialogs.InvestmentFormFieldColors
import com.example.ui.dialogs.formatQtyDisplay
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
import com.example.util.ChartDataHelper
import com.example.util.CurrencyHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed class UnifiedAssetHistoryEntry {
    abstract val timestampMs: Long
    abstract val isPositiveFlow: Boolean
    abstract val assetId: String

    data class Trade(val trade: InvestmentTradeRecord) : UnifiedAssetHistoryEntry() {
        override val timestampMs: Long get() = trade.tradeDate
        override val isPositiveFlow: Boolean get() = trade.tradeType == InvestmentTradeType.BUY
        override val assetId: String get() = trade.assetId
    }

    data class LegacyRecord(
        val asset: AssetItem,
        val record: AssetRecord,
        override val timestampMs: Long
    ) : UnifiedAssetHistoryEntry() {
        override val isPositiveFlow: Boolean get() = record.isIncrease
        override val assetId: String get() = asset.id
    }
}

@Composable
fun InvestmentJournalModal(
    trades: List<InvestmentTradeRecord>,
    portfolioAssets: List<InvestmentAsset>,
    isBalanceHidden: Boolean,
    initialAssetId: String? = null,
    initialAssetLabel: String = "",
    onRevertTrade: (String) -> Unit,
    onBulkDeleteTrades: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
    wallets: List<AccountWallet> = emptyList(),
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
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> }
) {
    FullScreenModalContainer(onDismissRequest = onDismiss) {
        BackHandler(onBack = onDismiss)
        Surface(
            modifier = Modifier.fillMaxSize().testTag("modal_investment_journal"),
            color = DarkBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("btn_close_journal_modal")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextWhite)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text("CATATAN MANUAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentBlue)
                        Text("Jurnal trading", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    InvestmentJournalView(
                        trades = trades,
                        portfolioAssets = portfolioAssets,
                        isBalanceHidden = isBalanceHidden,
                        initialAssetFilterId = initialAssetId,
                        initialAssetFilterLabel = initialAssetLabel,
                        onRevertTrade = onRevertTrade,
                        onBulkDeleteTrades = onBulkDeleteTrades,
                        showHeaderBanner = false,
                        wallets = wallets,
                        onEditTrade = onEditTrade
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun InvestmentJournalView(
    trades: List<InvestmentTradeRecord>,
    portfolioAssets: List<InvestmentAsset>,
    isBalanceHidden: Boolean,
    initialAssetFilterId: String? = null,
    initialAssetFilterLabel: String = "",
    onRevertTrade: (String) -> Unit,
    onBulkDeleteTrades: (Set<String>) -> Unit,
    showHeaderBanner: Boolean = true,
    legacyAssetRecords: List<Pair<AssetItem, AssetRecord>> = emptyList(),
    onLegacyAssetClick: (AssetItem) -> Unit = {},
    wallets: List<AccountWallet> = emptyList(),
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
    onDeleteLegacyRecord: (assetId: String, recordId: String, revertWalletBalance: Boolean) -> Unit = { _, _, _ -> }
) {
    var activeTypeFilter by remember { mutableIntStateOf(0) } // 0 = Semua, 1 = Beli, 2 = Jual
    var searchQuery by remember { mutableStateOf("") }
    var activeAssetFilterId by remember(initialAssetFilterId) { mutableStateOf(initialAssetFilterId) }
    var isManageMode by remember { mutableStateOf(false) }
    var selectedTradeIds by remember { mutableStateOf(setOf<String>()) }
    var tradePendingRevert by remember { mutableStateOf<InvestmentTradeRecord?>(null) }
    var tradePendingEdit by remember { mutableStateOf<InvestmentTradeRecord?>(null) }
    var legacyRecordPendingEdit by remember { mutableStateOf<Pair<AssetItem, AssetRecord>?>(null) }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }
    val itemsPerPage = 10
    var currentPage by remember { mutableIntStateOf(1) }

    val assetById = remember(portfolioAssets) { portfolioAssets.associateBy { it.id } }

    val unifiedEntries = remember(trades, legacyAssetRecords) {
        val tradeEntries = trades.map { UnifiedAssetHistoryEntry.Trade(it) }
        val legacyEntries = legacyAssetRecords.map { (asset, record) ->
            UnifiedAssetHistoryEntry.LegacyRecord(
                asset = asset,
                record = record,
                timestampMs = ChartDataHelper.parseRecordTimeMillis(record.date, record.time)
            )
        }
        (tradeEntries + legacyEntries).sortedByDescending { it.timestampMs }
    }

    val baseByAsset = remember(unifiedEntries, activeAssetFilterId) {
        if (activeAssetFilterId != null) unifiedEntries.filter { it.assetId == activeAssetFilterId } else unifiedEntries
    }

    val filteredEntries = remember(baseByAsset, activeTypeFilter, searchQuery) {
        val byType = when (activeTypeFilter) {
            1 -> baseByAsset.filter { it.isPositiveFlow }
            2 -> baseByAsset.filter { !it.isPositiveFlow }
            else -> baseByAsset
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) byType
        else byType.filter { entry ->
            when (entry) {
                is UnifiedAssetHistoryEntry.Trade -> {
                    val t = entry.trade
                    t.assetName.lowercase().contains(q) ||
                        t.ticker.lowercase().contains(q) ||
                        t.walletName.lowercase().contains(q) ||
                        t.note.lowercase().contains(q)
                }
                is UnifiedAssetHistoryEntry.LegacyRecord -> {
                    entry.asset.name.lowercase().contains(q) ||
                        entry.asset.platform.lowercase().contains(q) ||
                        entry.record.sourceWalletName.lowercase().contains(q) ||
                        entry.record.tag.lowercase().contains(q) ||
                        entry.record.note.lowercase().contains(q)
                }
            }
        }
    }

    LaunchedEffect(activeTypeFilter, searchQuery, activeAssetFilterId) {
        currentPage = 1
    }

    val totalItems = filteredEntries.size
    val totalPages = if (totalItems == 0) 1 else (totalItems + itemsPerPage - 1) / itemsPerPage
    val safePage = currentPage.coerceIn(1, totalPages)
    LaunchedEffect(totalPages) {
        if (currentPage > totalPages) currentPage = totalPages
    }
    val startIndex = (safePage - 1) * itemsPerPage
    val endIndex = minOf(startIndex + itemsPerPage, totalItems)
    val pagedEntries = remember(filteredEntries, startIndex, endIndex, totalItems) {
        if (totalItems == 0) emptyList() else filteredEntries.subList(startIndex, endIndex)
    }

    val filteredTradeCount = remember(filteredEntries) {
        filteredEntries.count { it is UnifiedAssetHistoryEntry.Trade }
    }
    val buyCount = remember(baseByAsset) { baseByAsset.count { it.isPositiveFlow } }
    val sellCount = remember(baseByAsset) { baseByAsset.count { !it.isPositiveFlow } }

    Column(
        modifier = Modifier.fillMaxWidth().testTag("investment_journal_view"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showHeaderBanner) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("CATATAN RIWAYAT ASET", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentBlue)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Riwayat & Jurnal", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Surface(shape = RoundedCornerShape(8.dp), color = DarkSurfaceElevated) {
                            Text(
                                text = "${filteredEntries.size} riwayat",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // Filter Pills + Kelola riwayat button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val buyLabel = if (legacyAssetRecords.isEmpty()) "Beli ($buyCount)" else "Masuk/Beli ($buyCount)"
                val sellLabel = if (legacyAssetRecords.isEmpty()) "Jual ($sellCount)" else "Keluar/Jual ($sellCount)"
                listOf(
                    "Semua (${baseByAsset.size})",
                    buyLabel,
                    sellLabel
                ).forEachIndexed { idx, label ->
                    val selected = activeTypeFilter == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (selected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { activeTypeFilter = idx }
                            .testTag("journal_filter_$idx")
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) TextWhite else TextMuted,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            if (filteredTradeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isManageMode) AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                    border = BorderStroke(1.dp, if (isManageMode) AccentBlue else DarkCardBorder),
                    modifier = Modifier
                        .clickable {
                            isManageMode = !isManageMode
                            if (!isManageMode) selectedTradeIds = emptySet()
                        }
                        .testTag("btn_toggle_manage_journal")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Checklist, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isManageMode) "Selesai" else "Kelola riwayat",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }
                }
            }
        }

        if (activeAssetFilterId != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = AccentBlue.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.45f)),
                modifier = Modifier.clickable { activeAssetFilterId = null }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Filter aset: ${initialAssetFilterLabel.ifBlank { activeAssetFilterId }}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentBlue
                    )
                    Icon(Icons.Default.Close, contentDescription = "Hapus filter aset", tint = AccentBlue, modifier = Modifier.size(14.dp))
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Cari aset, ticker, atau dompet") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
            trailingIcon = if (searchQuery.isNotBlank()) {
                {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Hapus pencarian", tint = TextMuted)
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = InvestmentFormFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("input_journal_search")
        )

        // Bulk Manage Bar
        if (isManageMode) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val visibleIds = pagedEntries
                        .mapNotNull { (it as? UnifiedAssetHistoryEntry.Trade)?.trade?.id }
                        .toSet()
                    val allVisibleSelected = visibleIds.isNotEmpty() && visibleIds.all { it in selectedTradeIds }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkSurfaceElevated,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(enabled = visibleIds.isNotEmpty()) {
                                selectedTradeIds = if (allVisibleSelected) selectedTradeIds - visibleIds else selectedTradeIds + visibleIds
                            }.testTag("btn_select_visible_trades")
                    ) {
                        Text(
                            text = if (allVisibleSelected) "Batal pilih halaman ini" else "Pilih halaman ini (${visibleIds.size})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }

                    if (selectedTradeIds.isNotEmpty()) {
                        Button(
                            onClick = { showBulkDeleteConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(48.dp).testTag("btn_bulk_delete_trades")
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Hapus pilihan (${selectedTradeIds.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (filteredEntries.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Belum Ada Riwayat Aset", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Catatan beli, jual, tambah nilai, atau penarikan aset akan otomatis muncul di sini.",
                        fontSize = 11.5.sp,
                        color = TextMuted
                    )
                }
            }
        } else {
            // Pagination status header: "Menampilkan 1-10 dari X riwayat" + "Hal P/N"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .testTag("journal_pagination_info"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Menampilkan ${startIndex + 1}-$endIndex dari $totalItems riwayat",
                    fontSize = 11.sp,
                    color = TextMuted
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Text(
                        text = "Hal $safePage/$totalPages",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            pagedEntries.forEach { entry ->
                when (entry) {
                    is UnifiedAssetHistoryEntry.LegacyRecord -> {
                        val asset = entry.asset
                        val rec = entry.record
                        val isInc = rec.isIncrease
                        val badgeBg = if (isInc) IncomeGreenSoft else ExpenseRedSoft
                        val badgeColor = if (isInc) IncomeGreen else ExpenseRed
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLegacyAssetClick(asset) }
                                .testTag("journal_legacy_record_card_${rec.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            border = BorderStroke(1.dp, DarkCardBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                                            Text(
                                                text = if (isInc) "+ ${rec.tag.ifBlank { "Tambah" }}" else "- ${rec.tag.ifBlank { "Tarik" }}",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = badgeColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text("${rec.date} · ${rec.time}", fontSize = 11.sp, color = TextMuted)
                                    }
                                    if (rec.sourceWalletName.isNotBlank()) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = DarkSurfaceElevated) {
                                            Text(
                                                text = if (isInc) "Dari ${rec.sourceWalletName}" else "Ke ${rec.sourceWalletName}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = AccentBlue,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = asset.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${asset.assetType} • ${asset.platform}",
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }
                                    Text(
                                        text = if (isBalanceHidden) "Rp ••••••" else "${if (isInc) "+" else "-"}${CurrencyHelper.formatRupiah(rec.amount)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = badgeColor
                                    )
                                }
                                if (rec.lotCount > 0.0 || rec.pricePerUnit > 0.0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        if (rec.lotCount > 0.0) {
                                            Text(
                                                text = "Jumlah: ${com.example.util.formatDoubleToDecimalInput(rec.lotCount)} ${if (asset.isStock) "Lot" else "Unit"}",
                                                fontSize = 11.sp,
                                                color = TextMuted
                                            )
                                        }
                                        if (rec.pricePerUnit > 0.0) {
                                            Text(
                                                text = "Harga: ${if (isBalanceHidden) "Rp ••••" else CurrencyHelper.formatUnitPrice(rec.pricePerUnit)}",
                                                fontSize = 11.sp,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                }
                                if (rec.note.isNotBlank()) {
                                    Text(
                                        text = rec.note,
                                        fontSize = 11.sp,
                                        color = TextSubtle,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (!isManageMode) {
                                    OutlinedButton(
                                        onClick = { legacyRecordPendingEdit = asset to rec },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_edit_legacy_record_${rec.id}")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Edit Catatan",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is UnifiedAssetHistoryEntry.Trade -> {
                        val trade = entry.trade
                        val activeAsset = assetById[trade.assetId]
                        val isBuy = trade.tradeType == InvestmentTradeType.BUY
                        val badgeBg = if (isBuy) IncomeGreenSoft else ExpenseRedSoft
                        val badgeColor = if (isBuy) IncomeGreen else ExpenseRed
                        val formattedDate = remember(trade.tradeDate) {
                            SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.forLanguageTag("id-ID")).format(Date(trade.tradeDate))
                        }
                        val isSelected = trade.id in selectedTradeIds

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = isManageMode) {
                                    selectedTradeIds = if (isSelected) selectedTradeIds - trade.id else selectedTradeIds + trade.id
                                }
                                .testTag("journal_trade_card_${trade.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            border = BorderStroke(1.dp, if (isSelected) AccentBlue else DarkCardBorder)
                        ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (isManageMode) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { checked ->
                                            selectedTradeIds = if (checked) selectedTradeIds + trade.id else selectedTradeIds - trade.id
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = AccentBlue)
                                    )
                                }
                                Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                                    Text(
                                        text = trade.tradeType.label,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = badgeColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(formattedDate, fontSize = 11.sp, color = TextMuted)
                            }
                            if (trade.walletName.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(6.dp), color = DarkSurfaceElevated) {
                                    Text(
                                        text = if (isBuy) "Dari ${trade.walletName}" else "Ke ${trade.walletName}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AccentBlue,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (trade.ticker.isNotBlank()) "${trade.assetName} (${trade.ticker})" else trade.assetName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatQtyDisplay(trade.quantity, trade.shareMultiplier, trade.unitLabel),
                                    fontSize = 11.5.sp,
                                    color = TextMuted
                                )
                            }
                            Text(
                                text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(trade.totalAmount),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWhite
                            )
                        }

                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Harga transaksi / unit", fontSize = 10.5.sp, color = TextSubtle)
                                Text(
                                    text = if (isBalanceHidden) "Rp ••••" else CurrencyHelper.formatUnitPrice(trade.effectiveTransactionPricePerUnit),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextWhite
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                Text("Harga entry rata-rata", fontSize = 10.5.sp, color = TextSubtle)
                                Text(
                                    text = if (isBalanceHidden) "Rp ••••" else CurrencyHelper.formatUnitPrice(trade.entryAvgPrice),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextMuted
                                )
                            }
                        }

                        if (!isBuy) {
                            val pColor = if (trade.realizedPnl >= 0.0) IncomeGreen else ExpenseRed
                            val pSign = if (trade.realizedPnl >= 0.0) "+" else ""
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("PnL terealisasi", fontSize = 11.sp, color = TextMuted)
                                Text(
                                    text = if (isBalanceHidden) "•••• (${String.format(Locale.US, "%+.2f", trade.realizedPnlPercent)}%)"
                                    else "$pSign${CurrencyHelper.formatRupiah(trade.realizedPnl)} (${String.format(Locale.US, "%+.2f", trade.realizedPnlPercent)}%)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = pColor
                                )
                            }
                        } else if (activeAsset != null && activeAsset.currentPrice > 0.0 && trade.totalUnitsOrShares > 0.0) {
                            val unrealized = (activeAsset.currentPrice - trade.effectiveTransactionPricePerUnit) * trade.totalUnitsOrShares
                            val uPct = if (trade.totalAmount > 0.0) (unrealized / trade.totalAmount) * 100.0 else 0.0
                            val uColor = if (unrealized >= 0.0) IncomeGreen else ExpenseRed
                            val uSign = if (unrealized >= 0.0) "+" else ""
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Belum direalisasi", fontSize = 11.sp, color = TextMuted)
                                Text(
                                    text = if (isBalanceHidden) "•••• (${String.format(Locale.US, "%+.2f", uPct)}%)"
                                    else "$uSign${CurrencyHelper.formatRupiah(unrealized)} (${String.format(Locale.US, "%+.2f", uPct)}%)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = uColor
                                )
                            }
                        }

                        if (trade.adminFee > 0.0 || trade.note.isNotBlank()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                if (trade.adminFee > 0.0) {
                                    Text(
                                        text = "Biaya admin ${CurrencyHelper.formatRupiah(trade.adminFee)} (${if (trade.adminFeeAsExpense) "Pengeluaran" else "Masuk posisi"})",
                                        fontSize = 10.5.sp,
                                        color = TrophyYellow
                                    )
                                }
                                if (trade.note.isNotBlank()) {
                                    Text(
                                        text = trade.note,
                                        fontSize = 10.5.sp,
                                        color = TextSubtle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (!isManageMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { tradePendingEdit = trade },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_edit_trade_${trade.id}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Edit",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentBlue
                                    )
                                }
                                OutlinedButton(
                                    onClick = { tradePendingRevert = trade },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .weight(1.35f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_revert_trade_${trade.id}")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = ExpenseRed, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isBuy) "Batalkan" else "Batalkan jual",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ExpenseRed,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                    }
                }
            }

            if (totalPages > 1) {
                JournalPaginationControls(
                    currentPage = safePage,
                    totalPages = totalPages,
                    onPageChange = { currentPage = it.coerceIn(1, totalPages) }
                )
            }
        }
    }

    val pendingRevert = tradePendingRevert
    if (pendingRevert != null) {
        val isBuy = pendingRevert.tradeType == InvestmentTradeType.BUY
        AlertDialog(
            onDismissRequest = { tradePendingRevert = null },
            containerColor = DarkSurface,
            title = {
                Text(
                    text = if (isBuy) "Batalkan Pembelian?" else "Batalkan Penjualan?",
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            },
            text = {
                val walletDesc = if (pendingRevert.walletName.isNotBlank()) {
                    if (isBuy) " Saldo dompet ${pendingRevert.walletName} akan dikembalikan."
                    else " Dana hasil penjualan dari dompet ${pendingRevert.walletName} akan ditarik kembali."
                } else ""
                Text(
                    text = "Transaksi ${pendingRevert.tradeType.label.lowercase()} ${pendingRevert.assetName} sebesar ${CurrencyHelper.formatRupiah(pendingRevert.totalAmount)} akan dihapus, posisi & harga rata-rata akan dihitung ulang.$walletDesc",
                    fontSize = 13.sp,
                    color = TextMuted,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRevertTrade(pendingRevert.id)
                        tradePendingRevert = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed, contentColor = Color.White),
                    modifier = Modifier.testTag("btn_confirm_revert_trade")
                ) {
                    Text("Ya, Batalkan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { tradePendingRevert = null }, border = BorderStroke(1.dp, DarkCardBorder)) {
                    Text("Tidak", color = TextMuted)
                }
            }
        )
    }

    if (showBulkDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showBulkDeleteConfirm = false },
            containerColor = DarkSurface,
            title = { Text("Hapus ${selectedTradeIds.size} Catatan?", fontWeight = FontWeight.Bold, color = TextWhite) },
            text = {
                Text(
                    text = "Catatan trading terpilih akan dihapus dan saldo dompet terkait akan dikembalikan.",
                    fontSize = 13.sp,
                    color = TextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBulkDeleteTrades(selectedTradeIds)
                        selectedTradeIds = emptySet()
                        isManageMode = false
                        showBulkDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed, contentColor = Color.White),
                    modifier = Modifier.testTag("btn_confirm_bulk_delete_trades")
                ) {
                    Text("Hapus Semua", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showBulkDeleteConfirm = false }, border = BorderStroke(1.dp, DarkCardBorder)) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
    }

    val editingTrade = tradePendingEdit
    if (editingTrade != null) {
        EditInvestmentTradeSheet(
            trade = editingTrade,
            asset = assetById[editingTrade.assetId],
            wallets = wallets,
            onDismiss = { tradePendingEdit = null },
            onSave = { qty, price, curPrice, fee, feeAsExp, walletName, tradeDateMs, note ->
                onEditTrade(
                    editingTrade.id,
                    qty,
                    price,
                    curPrice,
                    fee,
                    feeAsExp,
                    walletName,
                    tradeDateMs,
                    note
                )
                tradePendingEdit = null
            }
        )
    }

    val editingLegacy = legacyRecordPendingEdit
    if (editingLegacy != null) {
        val (legacyAsset, legacyRec) = editingLegacy
        AssetRecordSheet(
            asset = legacyAsset,
            initialRecord = legacyRec,
            viewModel = null,
            onDismiss = { legacyRecordPendingEdit = null },
            onSave = { updatedRecord, updateWalletBalance ->
                onUpdateLegacyRecord(legacyAsset.id, legacyRec, updatedRecord, updateWalletBalance)
                legacyRecordPendingEdit = null
            },
            onDelete = { recordId, revertWallet ->
                onDeleteLegacyRecord(legacyAsset.id, recordId, revertWallet)
                legacyRecordPendingEdit = null
            },
            walletsOverride = wallets
        )
    }
}

@Composable
private fun JournalPaginationControls(
    currentPage: Int,
    totalPages: Int,
    onPageChange: (Int) -> Unit
) {
    val hasPrev = currentPage > 1
    val hasNext = currentPage < totalPages

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journal_pagination_controls"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (hasPrev) DarkSurfaceElevated else DarkSurfaceElevated.copy(alpha = 0.35f),
                border = BorderStroke(
                    1.dp,
                    if (hasPrev) DarkCardBorder else DarkCardBorder.copy(alpha = 0.25f)
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .clickable(enabled = hasPrev) { onPageChange(currentPage - 1) }
                    .testTag("btn_prev_page")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Halaman sebelumnya",
                        tint = if (hasPrev) TextWhite else TextMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Prev",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasPrev) TextWhite else TextMuted.copy(alpha = 0.4f)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(horizontal = 6.dp)
                    .horizontalScroll(rememberScrollState())
            ) {
                val pagesToShow = if (totalPages <= 7) {
                    (1..totalPages).toList()
                } else {
                    val list = mutableListOf(1)
                    val start = (currentPage - 1).coerceAtLeast(2)
                    val end = (currentPage + 1).coerceAtMost(totalPages - 1)
                    for (p in start..end) list.add(p)
                    list.add(totalPages)
                    list.distinct().sorted()
                }

                var lastPage = 0
                pagesToShow.forEach { pageNum ->
                    if (lastPage > 0 && pageNum - lastPage > 1) {
                        Text(
                            text = "…",
                            fontSize = 11.sp,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                    val isActive = pageNum == currentPage
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onPageChange(pageNum) }
                            .testTag("btn_page_$pageNum"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isActive) AccentBlue else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (isActive) AccentBlue else DarkCardBorder),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$pageNum",
                                    fontSize = 12.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isActive) Color.White else TextWhite
                                )
                            }
                        }
                    }
                    lastPage = pageNum
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (hasNext) DarkSurfaceElevated else DarkSurfaceElevated.copy(alpha = 0.35f),
                border = BorderStroke(
                    1.dp,
                    if (hasNext) DarkCardBorder else DarkCardBorder.copy(alpha = 0.25f)
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .clickable(enabled = hasNext) { onPageChange(currentPage + 1) }
                    .testTag("btn_next_page")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Next",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (hasNext) TextWhite else TextMuted.copy(alpha = 0.4f)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Halaman selanjutnya",
                        tint = if (hasNext) TextWhite else TextMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
