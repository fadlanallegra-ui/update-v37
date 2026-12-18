package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountWallet
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentAssetType
import com.example.data.model.InvestmentTradeRecord
import com.example.data.model.Transaction
import com.example.ui.components.FullScreenModalContainer
import com.example.ui.components.TradingViewChartMode
import com.example.ui.components.TradingViewWebView
import com.example.ui.components.fullScreenBottomSafePadding
import com.example.ui.components.fullScreenTopSafePadding
import com.example.ui.dialogs.AddMoreInvestmentSheet
import com.example.ui.dialogs.InvestmentCalculatorSheet
import com.example.ui.dialogs.InvestmentFormFieldColors
import com.example.ui.dialogs.SellOrCancelInvestmentSheet
import com.example.ui.dialogs.formatQtyDisplay
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AppThemeState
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
import com.example.util.CurrencyHelper
import com.example.util.ThousandsSeparatorVisualTransformation
import com.example.util.TradingViewHelper
import com.example.util.formatDoubleToDecimalInput
import com.example.util.parseDecimalPriceInputOrNull
import com.example.util.sanitizeDecimalPriceInput
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InvestmentAssetDetailSheet(
    asset: InvestmentAsset,
    isBalanceHidden: Boolean,
    onBack: () -> Unit,
    onUpdateCurrentPrice: (Double) -> Unit,
    onEditAsset: () -> Unit,
    onDeleteAsset: () -> Unit,
    onRefreshLivePrice: (() -> Unit)? = null,
    isRefreshingLivePrice: Boolean = false,
    relatedTransactions: List<Transaction> = emptyList(),
    wallets: List<AccountWallet> = emptyList(),
    assetTrades: List<InvestmentTradeRecord> = emptyList(),
    allPortfolioAssets: List<InvestmentAsset> = listOf(asset),
    onAddMore: (
        addedQuantity: Double,
        buyPricePerUnit: Double,
        currentPricePerUnit: Double,
        adminFee: Double,
        adminFeeAsExpense: Boolean,
        deductWalletName: String?,
        purchaseDate: Long,
        note: String
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onSellAsset: (
        sellQuantity: Double,
        sellPricePerUnit: Double,
        adminFee: Double,
        adminFeeAsExpense: Boolean,
        depositWalletName: String?,
        sellDate: Long,
        note: String
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onCancelAndDeleteAsset: () -> Unit = onDeleteAsset,
    onRevertTrade: (String) -> Unit = {},
    onBulkDeleteTrades: (Set<String>) -> Unit = {},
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
    onOpenPocket: ((String) -> Unit)? = null,
    onAddProductToPocket: ((String) -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isDarkTheme = AppThemeState.isDarkMode
    var showUpdatePriceDialog by remember { mutableStateOf(false) }
    var isDetailsExpanded by remember { mutableStateOf(false) }
    var showFullscreenChart by remember { mutableStateOf(false) }
    var chartMode by remember { mutableStateOf(TradingViewChartMode.CANDLESTICK) }

    var showCalculatorSheet by remember { mutableStateOf(false) }
    var showAddMoreSheet by remember { mutableStateOf(false) }
    var showSellOrCancelSheet by remember { mutableStateOf(false) }
    var showJournalModal by remember { mutableStateOf(false) }

    val pnlColor = if (asset.isProfit) IncomeGreen else ExpenseRed
    val pnlBg = if (asset.isProfit) IncomeGreenSoft else ExpenseRedSoft
    val pnlSign = if (asset.unrealizedProfitLoss >= 0.0) "+" else ""
    val formattedDate = remember(asset.purchaseDate) {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(asset.purchaseDate))
    }
    val formattedUpdatedAt = remember(asset.updatedAt) {
        SimpleDateFormat("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID")).format(Date(asset.updatedAt))
    }

    val quantityDisplay = formatQtyDisplay(asset.quantity, asset.shareMultiplier, asset.effectiveUnitLabel)
    val tvSymbol = asset.tradingViewSymbol
    val sourceLabel = when {
        asset.assetType == InvestmentAssetType.SAHAM -> if (asset.market.equals("IDX", true)) "Live IDX" else "Live ${asset.market}"
        asset.assetType.isMutualFund -> "NAB Live"
        asset.assetType == InvestmentAssetType.EMAS -> "Live XAU"
        asset.assetType == InvestmentAssetType.CRYPTO -> "CoinGecko Live"
        else -> "Catatan manual"
    }

    Surface(
        modifier = Modifier.fillMaxSize().testTag("screen_investment_asset_detail"),
        color = DarkBackground
    ) {
        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
        ) {
            // Top Bar: <- Detail aset [IDR] [Refresh]
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back_investment_detail")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = TextWhite)
                    }
                    Text("Detail aset", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(8.dp), color = DarkSurfaceElevated, border = BorderStroke(1.dp, DarkCardBorder)) {
                        Text(
                            text = asset.currency.ifBlank { "IDR" },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (onRefreshLivePrice != null) {
                    IconButton(
                        onClick = onRefreshLivePrice,
                        enabled = !isRefreshingLivePrice,
                        modifier = Modifier.testTag("btn_sync_live_asset_price")
                    ) {
                        if (isRefreshingLivePrice) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = IncomeGreen)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Perbarui harga live", tint = IncomeGreen)
                        }
                    }
                }
            }

            // Scrollable Body
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Asset Identity Header + Nilai sekarang
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(12.dp), color = AccentBlue.copy(alpha = 0.18f), border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f))) {
                        Text(
                            text = asset.cleanTicker.ifBlank { asset.assetType.shortLabel }.take(8),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(asset.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = listOfNotNull(
                                tvSymbol.takeIf { it.isNotBlank() },
                                asset.assetType.shortLabel,
                                asset.effectivePlatformName
                            ).joinToString(" • "),
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Nilai sekarang", fontSize = 12.sp, color = TextMuted)
                    Text(
                        text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(asset.currentValue),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWhite,
                        modifier = Modifier.testTag("detail_current_value")
                    )
                    Surface(shape = RoundedCornerShape(10.dp), color = pnlBg, border = BorderStroke(1.dp, pnlColor.copy(alpha = 0.4f))) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (asset.isProfit) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = pnlColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isBalanceHidden) "•••• (${String.format(Locale.US, "%+.2f", asset.unrealizedProfitLossPercent)}%)"
                                else "$pnlSign${CurrencyHelper.formatRupiah(asset.unrealizedProfitLoss)} (${String.format(Locale.US, "%+.2f", asset.unrealizedProfitLossPercent)}%)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = pnlColor
                            )
                        }
                    }
                }

                // Mutual Fund Pocket ("Kantong") quick navigation & add-another-product banner
                if (asset.assetType.isMutualFund && asset.pocketName.isNotBlank()) {
                    val pocketPeers = remember(allPortfolioAssets, asset.pocketName) {
                        allPortfolioAssets.filter {
                            !it.isDeleted &&
                                it.assetType.isMutualFund &&
                                it.pocketName.trim().equals(asset.pocketName.trim(), ignoreCase = true)
                        }
                    }
                    val pocketVal = pocketPeers.sumOf { it.currentValue }
                    val pocketCap = pocketPeers.sumOf { it.investedCapital }
                    val pocketPnl = pocketVal - pocketCap
                    val pocketPnlColor = if (pocketPnl >= 0.0) IncomeGreen else ExpenseRed
                    val pocketPnlSign = if (pocketPnl >= 0.0) "+" else ""

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = onOpenPocket != null) {
                                onOpenPocket?.invoke(asset.pocketName.trim())
                            }
                            .testTag("card_detail_pocket_banner"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Kantong: ${asset.pocketName}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite
                                    )
                                    Text(
                                        text = if (isBalanceHidden) {
                                            "${pocketPeers.size} Produk • Lihat akumulasi kantong"
                                        } else {
                                            "${pocketPeers.size} Produk • Akumulasi $pocketPnlSign${CurrencyHelper.formatCompactRupiah(pocketPnl)}"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = pocketPnlColor
                                    )
                                }
                                if (onOpenPocket != null) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Buka kantong ${asset.pocketName}",
                                        tint = AccentBlue
                                    )
                                }
                            }
                            if (onAddProductToPocket != null) {
                                OutlinedButton(
                                    onClick = { onAddProductToPocket(asset.pocketName.trim()) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("btn_add_other_mf_to_pocket")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = AccentBlue,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Tambah Produk Lain ke Kantong Ini",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentBlue
                                    )
                                }
                            }
                        }
                    }
                }

                // Position Summary List Card (Jumlah, Sumber, Harga per unit -> Ubah)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryKeyRow("Jumlah", quantityDisplay)
                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))
                        SummaryKeyRow("Sumber", sourceLabel, valueColor = if (tvSymbol.isNotBlank() || asset.assetType.isMutualFund) IncomeGreen else TextWhite)
                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showUpdatePriceDialog = true }
                                .padding(vertical = 4.dp)
                                .testTag("btn_open_update_price_dialog"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(if (asset.isStock) "Harga per lembar" else "Harga per unit", fontSize = 12.5.sp, color = TextMuted)
                                Text("Ketuk untuk ubah harga pasar", fontSize = 10.sp, color = TextSubtle)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isBalanceHidden) "Rp ••••" else CurrencyHelper.formatUnitPrice(asset.currentPrice),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentBlue
                                )
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Ubah harga", tint = AccentBlue, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Collapsible "Detail aset >" / "Detail aset v"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isDetailsExpanded = !isDetailsExpanded }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .testTag("btn_toggle_detail_aset_accordion"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Detail aset", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                            Icon(
                                imageVector = if (isDetailsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.ExpandMore,
                                contentDescription = if (isDetailsExpanded) "Tutup detail aset" else "Buka detail aset",
                                tint = TextMuted
                            )
                        }

                        AnimatedVisibility(visible = isDetailsExpanded) {
                            Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))
                                SummaryKeyRow("Modal diinvestasikan", if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(asset.investedCapital))
                                SummaryKeyRow("Platform / Sekuritas", asset.effectivePlatformName)
                                if (asset.pocketName.isNotBlank()) {
                                    SummaryKeyRow("Kantong", asset.pocketName)
                                }
                                SummaryKeyRow("Tanggal beli pertama", formattedDate)
                                SummaryKeyRow("Terakhir diperbarui", formattedUpdatedAt)
                                if (asset.investmentManager.isNotBlank()) {
                                    SummaryKeyRow(if (asset.assetType == InvestmentAssetType.EMAS) "Merek Emas" else "Manajer Investasi", asset.investmentManager)
                                }
                                if (asset.externalProductId.isNotBlank()) SummaryKeyRow("Kode / ID Produk", asset.externalProductId)
                                if (asset.interestRate > 0.0) SummaryKeyRow("Bunga / Kupon", "${asset.interestRate}% p.a.")
                                if (asset.maturityDate > 0L) {
                                    val matStr = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(asset.maturityDate))
                                    SummaryKeyRow("Jatuh tempo", matStr)
                                }
                                if (asset.notes.isNotBlank()) SummaryKeyRow("Catatan", asset.notes)

                                // Embedded TradingView Live Charts
                                if (tvSymbol.isNotBlank() && (asset.assetType == InvestmentAssetType.SAHAM ||
                                        asset.assetType == InvestmentAssetType.CRYPTO ||
                                        asset.assetType == InvestmentAssetType.EMAS)
                                ) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("Grafik Pasar · $tvSymbol", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = {
                                                runCatching {
                                                    val url = TradingViewHelper.getExternalTradingViewUrl(tvSymbol)
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                                                }.onFailure {
                                                    Toast.makeText(context, "Tidak dapat membuka peramban web", Toast.LENGTH_SHORT).show()
                                                }
                                            }) {
                                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Buka TradingView", tint = TextMuted, modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { showFullscreenChart = true }) {
                                                Icon(Icons.Default.Fullscreen, contentDescription = "Layar penuh grafik", tint = AccentBlue, modifier = Modifier.size(19.dp))
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp, bottom = 6.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (chartMode == TradingViewChartMode.CANDLESTICK) AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                                            modifier = Modifier.clickable { chartMode = TradingViewChartMode.CANDLESTICK }
                                        ) {
                                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.CandlestickChart, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Candlestick", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (chartMode == TradingViewChartMode.OVERVIEW) AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                                            modifier = Modifier.clickable { chartMode = TradingViewChartMode.OVERVIEW }
                                        ) {
                                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Area", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                            }
                                        }
                                    }
                                    TradingViewWebView(
                                        symbol = tvSymbol,
                                        mode = chartMode,
                                        isDarkTheme = isDarkTheme,
                                        modifier = Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp)).testTag("tradingview_advanced_chart_webview")
                                    )
                                }
                            }
                        }
                    }
                }

                // Average Entry Price, Unrealized PnL & "Lihat riwayat trading >"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryKeyRow(
                            label = "Harga entry rata-rata",
                            value = if (isBalanceHidden) "Rp ••••" else CurrencyHelper.formatUnitPrice(asset.averageBuyPrice)
                        )
                        SummaryKeyRow(
                            label = "PnL belum direalisasi",
                            value = if (isBalanceHidden) "•••• (${String.format(Locale.US, "%+.2f", asset.unrealizedProfitLossPercent)}%)"
                            else "$pnlSign${CurrencyHelper.formatRupiah(asset.unrealizedProfitLoss)} (${String.format(Locale.US, "%+.2f", asset.unrealizedProfitLossPercent)}%)",
                            valueColor = pnlColor
                        )
                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showJournalModal = true }
                                .padding(vertical = 4.dp)
                                .testTag("btn_open_asset_trading_history"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.History, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Lihat riwayat trading (${assetTrades.size.coerceAtLeast(relatedTransactions.size)})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentBlue
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Buka riwayat trading", tint = AccentBlue)
                        }
                    }
                }

                // Full-width "Edit" button
                OutlinedButton(
                    onClick = onEditAsset,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_edit_investment_detail")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = TextWhite, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Bottom Sticky 3-Button Action Bar: Hitung | Tambah lagi | Jual / hapus
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showCalculatorSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DarkCardBorder),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier.weight(0.95f).height(48.dp).testTag("btn_asset_action_hitung")
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, tint = TextWhite, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hitung", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Button(
                        onClick = { showAddMoreSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = contrastingContentColor(AccentBlue)),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier.weight(1.1f).height(48.dp).testTag("btn_asset_action_tambah_lagi")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Tambah lagi", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = { showSellOrCancelSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier.weight(1.1f).height(48.dp).testTag("btn_asset_action_jual_hapus")
                    ) {
                        Icon(Icons.Default.Sell, contentDescription = null, tint = ExpenseRed, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Jual / hapus", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = ExpenseRed, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }

    if (showFullscreenChart && tvSymbol.isNotBlank()) {
        FullScreenModalContainer(onDismissRequest = { showFullscreenChart = false }) {
            Surface(modifier = Modifier.fillMaxSize(), color = DarkBackground) {
                Column(modifier = Modifier.fillMaxSize().fullScreenTopSafePadding().fullScreenBottomSafePadding()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(DarkSurface).padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { showFullscreenChart = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Tutup layar penuh", tint = TextWhite)
                            }
                            Column {
                                Text(tvSymbol, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                Text(asset.name, fontSize = 11.sp, color = TextMuted)
                            }
                        }
                        TextButton(onClick = { showFullscreenChart = false; showUpdatePriceDialog = true }) {
                            Text("Update Harga", color = AccentBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                    TradingViewWebView(symbol = tvSymbol, mode = chartMode, isDarkTheme = isDarkTheme, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }

    if (showUpdatePriceDialog) {
        UpdateCurrentPriceDialog(
            asset = asset,
            onRefreshLivePrice = onRefreshLivePrice,
            isRefreshingLivePrice = isRefreshingLivePrice,
            onSave = { parsed ->
                onUpdateCurrentPrice(parsed)
                showUpdatePriceDialog = false
            },
            onDismiss = { showUpdatePriceDialog = false }
        )
    }

    if (showCalculatorSheet) {
        InvestmentCalculatorSheet(asset = asset, onDismiss = { showCalculatorSheet = false })
    }

    if (showAddMoreSheet) {
        AddMoreInvestmentSheet(
            asset = asset,
            wallets = wallets,
            onDismiss = { showAddMoreSheet = false },
            onConfirmAddMore = { qty, buyP, curP, fee, feeAsExp, walletName, dateMs, note ->
                onAddMore(qty, buyP, curP, fee, feeAsExp, walletName, dateMs, note)
                showAddMoreSheet = false
            }
        )
    }

    if (showSellOrCancelSheet) {
        SellOrCancelInvestmentSheet(
            asset = asset,
            assetTrades = assetTrades,
            wallets = wallets,
            onDismiss = { showSellOrCancelSheet = false },
            onConfirmSell = { sellQty, sellP, fee, feeAsExp, walletName, dateMs, note ->
                onSellAsset(sellQty, sellP, fee, feeAsExp, walletName, dateMs, note)
                showSellOrCancelSheet = false
            },
            onConfirmCancelAndDelete = {
                showSellOrCancelSheet = false
                onCancelAndDeleteAsset()
            }
        )
    }

    if (showJournalModal) {
        InvestmentJournalModal(
            trades = assetTrades,
            portfolioAssets = allPortfolioAssets,
            isBalanceHidden = isBalanceHidden,
            initialAssetId = asset.id,
            initialAssetLabel = asset.cleanTicker.ifBlank { asset.name },
            onRevertTrade = onRevertTrade,
            onBulkDeleteTrades = onBulkDeleteTrades,
            onDismiss = { showJournalModal = false },
            wallets = wallets,
            onEditTrade = onEditTrade
        )
    }
}

@Composable
private fun SummaryKeyRow(
    label: String,
    value: String,
    valueColor: Color = TextWhite
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, fontSize = 12.5.sp, color = TextMuted)
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = valueColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun UpdateCurrentPriceDialog(
    asset: InvestmentAsset,
    onRefreshLivePrice: (() -> Unit)?,
    isRefreshingLivePrice: Boolean,
    onSave: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var newPriceDigits by remember(asset.currentPrice) {
        mutableStateOf(formatDoubleToDecimalInput(asset.currentPrice))
    }
    var priceError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = { Text("Ubah Harga per Unit", fontWeight = FontWeight.Bold, color = TextWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Masukkan harga pasar / NAB terbaru untuk ${asset.name}${if (asset.cleanTicker.isNotBlank()) " (${asset.cleanTicker})" else ""}.",
                    fontSize = 12.5.sp,
                    color = TextMuted
                )
                OutlinedTextField(
                    value = newPriceDigits,
                    onValueChange = { raw -> newPriceDigits = sanitizeDecimalPriceInput(raw); priceError = null },
                    label = { Text(if (asset.isStock) "Harga per Lembar" else "Harga / NAB per ${asset.effectiveUnitLabel}") },
                    prefix = { Text("Rp ", color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_update_current_price")
                )
                if (onRefreshLivePrice != null) {
                    OutlinedButton(
                        onClick = onRefreshLivePrice,
                        enabled = !isRefreshingLivePrice,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (isRefreshingLivePrice) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = IncomeGreen)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = IncomeGreen, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isRefreshingLivePrice) "Mengambil Harga Live..." else "Ambil Harga Live Server", color = IncomeGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                if (priceError != null) {
                    Text(priceError ?: "", fontSize = 11.5.sp, color = ExpenseRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = parseDecimalPriceInputOrNull(newPriceDigits)
                    if (parsed == null || parsed <= 0.0) {
                        priceError = "Masukkan harga yang valid lebih dari 0."
                        return@Button
                    }
                    onSave(parsed)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = contrastingContentColor(AccentBlue)),
                modifier = Modifier.testTag("btn_confirm_update_price")
            ) {
                Text("Simpan Harga", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextMuted) }
        }
    )
}
