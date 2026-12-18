package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.components.NilaiBersihTwoToneNavIcon
import com.example.ui.components.RingkasanTwoToneNavIcon
import com.example.ui.components.AkunTwoToneNavIcon
import com.example.ui.components.AsetTwoToneNavIcon
import com.example.ui.components.UtangTwoToneNavIcon
import com.example.ui.components.InteractiveFinancialChartCard
import com.example.ui.components.FinancialLineCanvas
import com.example.ui.components.FinancialLineChartDefaults
import com.example.ui.components.FinancialChartTheme
import com.example.ui.components.ChartHistoricalDetailCard
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.DragHandle
import com.example.data.model.DebtType
import com.example.data.model.Transaction
import com.example.data.model.TransactionType
import com.example.ui.components.HeroCompositionSegment
import com.example.ui.components.HeroGroupAndViewToggleRow
import com.example.ui.components.HeroProportionalBar
import com.example.ui.components.WealthLevelHeroCard
import com.example.ui.components.WealthLevelRoadmapSheet
import com.example.ui.components.calculateWealthLevelSummary
import com.example.ui.components.findLastWalletTransaction
import com.example.ui.components.isSavingsWallet
import com.example.ui.components.normalizeWalletGroupLabel
import com.example.ui.dialogs.CreateDebtDialog
import com.example.ui.dialogs.DeleteDebtConfirmDialog
import com.example.ui.dialogs.ReorderAccountsDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountWallet
import com.example.data.model.AssetItem
import com.example.data.model.DebtItem
import com.example.data.model.InvestmentAsset
import com.example.util.ChartDataHelper
import com.example.util.ChartPeriod
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueBright
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkCardSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.getTopHeaderGradient
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.ExpenseRedSoft
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenSoft
import com.example.ui.theme.SegmentAccountBlue
import com.example.ui.theme.SegmentAssetGreen
import com.example.ui.theme.SegmentDebtRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TrophyYellow
import com.example.ui.theme.TrophyYellowLight
import com.example.ui.viewmodel.FinanceViewModel
import com.example.util.CurrencyHelper
import com.example.util.IndonesianInstitutionHelper
import com.example.util.InstitutionLogoBadge
import com.example.util.AssetLogoBadge
import com.example.util.ThousandsSeparatorVisualTransformation
import com.example.util.AssetIconHelper

@Composable
fun AccountScreen(
    viewModel: FinanceViewModel,
    onAddWalletClick: () -> Unit,
    onAddAssetClick: () -> Unit,
    onAddDebtClick: () -> Unit,
    onPayDebtClick: (DebtItem) -> Unit,
    modifier: Modifier = Modifier,
    onAddSpecificCategoryClick: (com.example.data.model.InvestmentAssetType) -> Unit = { onAddAssetClick() }
) {
    val selectedWalletIdForDetail by viewModel.selectedWalletIdForDetail.collectAsState()
    val selectedAssetIdForDetail by viewModel.selectedAssetIdForDetail.collectAsState()
    val selectedDebtIdForDetail by viewModel.selectedDebtIdForDetail.collectAsState()
    val selectedInvestmentAssetIdForDetail by viewModel.selectedInvestmentAssetIdForDetail.collectAsState()
    var debtToEdit by remember { mutableStateOf<DebtItem?>(null) }
    var debtToDelete by remember { mutableStateOf<DebtItem?>(null) }
    var investmentToEdit by remember { mutableStateOf<InvestmentAsset?>(null) }
    var selectedPocketKeyForDetail by remember { mutableStateOf<String?>(null) }
    var pocketTargetToAddProduct by remember { mutableStateOf<String?>(null) }

    val walletId = selectedWalletIdForDetail
    if (walletId != null) {
        AccountDetailScreen(
            walletId = walletId,
            viewModel = viewModel,
            onBack = { viewModel.selectWalletForDetail(null) }
        )
        return
    }

    val assetId = selectedAssetIdForDetail
    if (assetId != null) {
        AssetDetailScreen(
            assetId = assetId,
            viewModel = viewModel,
            onBack = { viewModel.selectAssetForDetail(null) }
        )
        return
    }

    val debtId = selectedDebtIdForDetail
    if (debtId != null) {
        DebtDetailScreen(
            debtId = debtId,
            viewModel = viewModel,
            onBack = { viewModel.selectDebtForDetail(null) }
        )
        return
    }

    val investmentAssets by viewModel.investmentAssets.collectAsState()
    val investmentTrades by viewModel.investmentTrades.collectAsState()
    val isBalanceHidden by viewModel.isBalanceHidden.collectAsState()
    val wallets by viewModel.wallets.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    val isRefreshingStocks by viewModel.isRefreshingStockPrices.collectAsState()
    val invAssetId = selectedInvestmentAssetIdForDetail
    if (invAssetId != null) {
        val selectedInvAsset = investmentAssets.find { it.id == invAssetId }
        if (selectedInvAsset != null) {
            InvestmentAssetDetailSheet(
                asset = selectedInvAsset,
                isBalanceHidden = isBalanceHidden,
                onBack = { viewModel.selectInvestmentAssetForDetail(null) },
                onUpdateCurrentPrice = { newPrice ->
                    viewModel.updateInvestmentAssetCurrentPrice(selectedInvAsset.id, newPrice)
                },
                onEditAsset = { investmentToEdit = selectedInvAsset },
                onDeleteAsset = {
                    viewModel.deleteInvestmentAsset(selectedInvAsset.id)
                },
                onRefreshLivePrice = { viewModel.refreshInvestmentAssetLivePrice(selectedInvAsset) },
                isRefreshingLivePrice = isRefreshingStocks,
                relatedTransactions = transactions.filter { it.targetAssetId == selectedInvAsset.id },
                wallets = wallets,
                assetTrades = investmentTrades.filter { it.assetId == selectedInvAsset.id },
                allPortfolioAssets = investmentAssets,
                onAddMore = { addedQty, buyP, curP, fee, feeAsExp, walletName, dateMs, note ->
                    viewModel.addMoreToInvestmentAsset(
                        assetId = selectedInvAsset.id,
                        addedQuantity = addedQty,
                        buyPricePerUnit = buyP,
                        currentPricePerUnit = curP,
                        adminFee = fee,
                        adminFeeAsExpense = feeAsExp,
                        deductFromWalletName = walletName,
                        purchaseDate = dateMs,
                        note = note
                    )
                },
                onSellAsset = { sellQty, sellP, fee, feeAsExp, walletName, dateMs, note ->
                    viewModel.sellInvestmentAsset(
                        assetId = selectedInvAsset.id,
                        sellQuantity = sellQty,
                        sellPricePerUnit = sellP,
                        adminFee = fee,
                        adminFeeAsExpense = feeAsExp,
                        depositToWalletName = walletName,
                        sellDate = dateMs,
                        note = note
                    )
                },
                onCancelAndDeleteAsset = {
                    viewModel.cancelAndDeleteInvestmentAsset(selectedInvAsset.id)
                },
                onRevertTrade = { tradeId -> viewModel.revertInvestmentTrade(tradeId) },
                onBulkDeleteTrades = { ids -> viewModel.bulkDeleteInvestmentTrades(ids) },
                onEditTrade = { tradeId, qty, price, curPrice, fee, feeAsExp, walletName, tradeDateMs, note ->
                    viewModel.updateInvestmentTrade(
                        tradeId = tradeId,
                        updatedQuantity = qty,
                        updatedPricePerUnit = price,
                        updatedCurrentPricePerUnit = curPrice,
                        updatedAdminFee = fee,
                        updatedAdminFeeAsExpense = feeAsExp,
                        updatedWalletName = walletName,
                        updatedTradeDate = tradeDateMs,
                        updatedNote = note
                    )
                },
                onOpenPocket = { pName ->
                    selectedPocketKeyForDetail = pName.trim().lowercase(java.util.Locale.US)
                    viewModel.selectInvestmentAssetForDetail(null)
                },
                onAddProductToPocket = { pName ->
                    val trimmed = pName.trim()
                    selectedPocketKeyForDetail = trimmed.lowercase(java.util.Locale.US)
                    pocketTargetToAddProduct = trimmed
                    viewModel.selectInvestmentAssetForDetail(null)
                }
            )
            if (investmentToEdit != null) {
                com.example.ui.dialogs.AddEditInvestmentAssetSheet(
                    existingAsset = investmentToEdit,
                    wallets = wallets,
                    existingPortfolioAssets = investmentAssets,
                    onSave = { updated ->
                        viewModel.updateInvestmentAsset(updated)
                        investmentToEdit = null
                    },
                    onDismiss = { investmentToEdit = null }
                )
            }
            return
        }
    }

    val activePocketKey = selectedPocketKeyForDetail
    if (activePocketKey != null) {
        val (pocketGroups, _) = remember(investmentAssets) {
            buildInvestmentPocketGroups(investmentAssets)
        }
        val activePocket = pocketGroups.firstOrNull { it.pocketKey == activePocketKey }
        if (activePocket != null) {
            InvestmentPocketDetailSheet(
                pocket = activePocket,
                isBalanceHidden = isBalanceHidden,
                isRefreshingLivePrices = isRefreshingStocks,
                onBack = { selectedPocketKeyForDetail = null },
                onRefreshLivePrices = { viewModel.refreshStockPrices() },
                onRenamePocket = { oldName, newName ->
                    viewModel.renameInvestmentPocket(oldName, newName)
                    selectedPocketKeyForDetail = newName.trim().lowercase(java.util.Locale.US)
                },
                onAddProductToPocket = { pName ->
                    pocketTargetToAddProduct = pName.trim()
                },
                onAssetClick = { inv -> viewModel.selectInvestmentAssetForDetail(inv.id) }
            )
            val pocketNameToAdd = pocketTargetToAddProduct
            if (pocketNameToAdd != null) {
                com.example.ui.dialogs.AddEditInvestmentAssetSheet(
                    existingAsset = null,
                    initialAssetType = com.example.data.model.InvestmentAssetType.REKSADANA_PASAR_UANG,
                    initialPocketName = pocketNameToAdd,
                    wallets = wallets,
                    existingPortfolioAssets = investmentAssets,
                    onSave = {},
                    onSaveInvestment = { newAsset, deductWalletName, adminFee, adminFeeAsExpense, mergeIfDuplicate ->
                        viewModel.addInvestmentAsset(
                            asset = newAsset,
                            deductFromWalletName = deductWalletName,
                            adminFee = adminFee,
                            adminFeeAsExpense = adminFeeAsExpense,
                            mergeIfDuplicate = mergeIfDuplicate
                        )
                        val savedPocket = newAsset.pocketName.trim()
                        if (savedPocket.isNotBlank()) {
                            selectedPocketKeyForDetail = savedPocket.lowercase(java.util.Locale.US)
                        }
                        pocketTargetToAddProduct = null
                    },
                    onDismiss = { pocketTargetToAddProduct = null }
                )
            }
            return
        } else {
            selectedPocketKeyForDetail = null
        }
    }

    val subTab by viewModel.accountSubTab.collectAsState()
    val totalWalletBalance by viewModel.totalAllWalletsBalance.collectAsState()
    val totalAssets by viewModel.totalAssetsValue.collectAsState()
    val totalDebts by viewModel.totalDebtsValue.collectAsState()
    val totalLent by viewModel.totalLentValue.collectAsState()
    val netWorth by viewModel.netWorthValue.collectAsState()

    val assets by viewModel.assets.collectAsState()
    val filteredInvestmentAssets by viewModel.filteredInvestmentAssets.collectAsState()
    val filteredInvestmentPortfolioSummary by viewModel.filteredInvestmentPortfolioSummary.collectAsState()
    val selectedInvestmentPlatformFilter by viewModel.selectedInvestmentPlatformFilter.collectAsState()
    val selectedInvestmentTypeFilter by viewModel.selectedInvestmentTypeFilter.collectAsState()
    val selectedCompositionCategory by viewModel.selectedCompositionCategory.collectAsState()
    val investmentPortfolioChartPoints by viewModel.investmentPortfolioChartPoints.collectAsState()
    val lastStockPriceRefreshTime by viewModel.lastStockPriceRefreshTime.collectAsState()
    val debts by viewModel.debts.collectAsState()
    val netWorthChartPoints by viewModel.netWorthChartPoints.collectAsState()
    val accountChartPoints by viewModel.accountChartPoints.collectAsState()
    val assetsChartPoints by viewModel.assetsChartPoints.collectAsState()
    val debtsChartPoints by viewModel.debtsChartPoints.collectAsState()

    var selectedTimePeriod by remember { mutableStateOf("1M") }
    var netWorthHeroMode by remember { mutableStateOf(0) } // 0: Nilai Bersih, 1: Akun
    var assetSelectedPeriod by remember { mutableStateOf("1M") }

    var showAccountOptionsDialog by remember { mutableStateOf(false) }
    var showReorderAccountsDialog by remember { mutableStateOf(false) }
    var showRetirementPlannerDialog by remember { mutableStateOf(false) }
    var showPayoffPlanDialog by remember { mutableStateOf(false) }
    var showWealthLevelSheet by remember { mutableStateOf(false) }
    var showAssetValuationInfoDialog by remember { mutableStateOf(false) }

    var accountSortOrder by remember { mutableStateOf("DEFAULT") } // "DEFAULT", "HIGH", "LOW", "NAME"
    var hideZeroBalanceWallets by remember { mutableStateOf(false) }
    var walletViewMode by remember { mutableStateOf("grid") } // "grid" (kotak-kotak) or "list" (daftar)
    var walletGroupedByType by remember { mutableStateOf(false) }
    var assetViewMode by remember { mutableStateOf("grid") }  // "grid" (kotak-kotak) or "list" (daftar)
    var assetGroupedByType by remember { mutableStateOf(true) }
    var assetSortColumn by remember { mutableStateOf("DEFAULT") } // "DEFAULT", "NAME", "BALANCE", "PERCENT"
    var assetSortAscending by remember { mutableStateOf(false) }
    var debtViewMode by remember { mutableStateOf("grid") }   // "grid" matching Gambar 1 or "list"
    var debtGroupedByType by remember { mutableStateOf(true) }
    var debtSortColumn by remember { mutableStateOf("DEFAULT") } // "DEFAULT", "NAME", "REMAINING", "PROGRESS"
    var debtSortAscending by remember { mutableStateOf(false) }

    val displayedWallets = remember(wallets, accountSortOrder, hideZeroBalanceWallets) {
        var list = if (hideZeroBalanceWallets) wallets.filter { it.balance > 0 } else wallets
        when (accountSortOrder) {
            "HIGH" -> list.sortedByDescending { it.balance }
            "LOW" -> list.sortedBy { it.balance }
            "NAME" -> list.sortedBy { it.name }
            else -> list
        }
    }

    val wealthLevelSummary = remember(totalWalletBalance, totalAssets, transactions) {
        calculateWealthLevelSummary(totalWalletBalance, totalAssets, transactions)
    }

    val savingsWallets = remember(wallets) { wallets.filter(::isSavingsWallet) }
    val availableWallets = remember(wallets) { wallets.filterNot(::isSavingsWallet) }
    val savingsBalance = remember(savingsWallets) { savingsWallets.sumOf { it.balance } }
    val availableWalletBalance = remember(availableWallets, wallets, savingsWallets) {
        if (savingsWallets.isNotEmpty()) availableWallets.sumOf { it.balance } else totalWalletBalance
    }
    val availableAccountChartPoints = remember(transactions, availableWallets, availableWalletBalance, accountChartPoints, savingsWallets) {
        if (savingsWallets.isNotEmpty() && availableWallets.isNotEmpty()) {
            ChartDataHelper.generateAllTimeframePoints(
                transactions = transactions,
                currentBalance = availableWalletBalance,
                walletFilter = "Semua",
                allowNegative = true,
                wallets = availableWallets
            )
        } else {
            accountChartPoints
        }
    }

    val walletCompositionSegments = remember(wallets) {
        val grouped = wallets.groupBy(::normalizeWalletGroupLabel)
        val totalPositive = wallets.sumOf { it.balance.coerceAtLeast(0.0) }.coerceAtLeast(1.0)
        val palette = mapOf(
            "Bank" to AccentBlue,
            "Tabungan" to Color(0xFF06B6D4),
            "E-Wallet" to IncomeGreen,
            "Tunai" to TrophyYellow,
            "Kartu Kredit" to ExpenseRed,
            "Investasi" to Color(0xFFA855F7)
        )
        grouped.entries
            .map { (label, list) ->
                val sum = list.sumOf { it.balance.coerceAtLeast(0.0) }
                val pct = ((sum / totalPositive) * 100.0).roundToInt()
                HeroCompositionSegment(
                    label = label,
                    amount = sum,
                    percent = pct,
                    color = palette[label] ?: AccentBlueBright
                )
            }
            .sortedByDescending { it.amount }
    }

    val assetCompositionSegments = remember(assets, investmentAssets, totalAssets) {
        val combinedSums = linkedMapOf<String, Double>()
        investmentAssets.forEach { inv ->
            val label = when (inv.assetType) {
                com.example.data.model.InvestmentAssetType.SAHAM -> "Saham"
                com.example.data.model.InvestmentAssetType.REKSADANA_PASAR_UANG,
                com.example.data.model.InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP,
                com.example.data.model.InvestmentAssetType.REKSADANA_CAMPURAN,
                com.example.data.model.InvestmentAssetType.REKSADANA_SAHAM -> "Reksa Dana"
                com.example.data.model.InvestmentAssetType.EMAS -> "Emas"
                com.example.data.model.InvestmentAssetType.CRYPTO -> "Crypto"
                com.example.data.model.InvestmentAssetType.OBLIGASI -> "Obligasi"
                com.example.data.model.InvestmentAssetType.DEPOSITO -> "Deposito"
            }
            combinedSums[label] = (combinedSums[label] ?: 0.0) + inv.currentValue.coerceAtLeast(0.0)
        }
        assets.forEach { asset ->
            val label = asset.group.ifBlank { asset.assetType.ifBlank { "Investasi" } }
            combinedSums[label] = (combinedSums[label] ?: 0.0) + asset.realValue.coerceAtLeast(0.0)
        }
        val totalPos = totalAssets.coerceAtLeast(1.0)
        val palette = mapOf(
            "Saham" to AccentBlue,
            "Reksa Dana" to IncomeGreen,
            "Emas" to TrophyYellow,
            "Crypto" to Color(0xFF8B5CF6),
            "Obligasi" to Color(0xFF06B6D4),
            "Deposito" to Color(0xFF14B8A6),
            "Tunai & Bank" to AccentBlueBright,
            "Investasi" to IncomeGreen
        )
        val sorted = combinedSums.entries
            .filter { it.value > 0.0 }
            .sortedByDescending { it.value }
        if (sorted.size <= 5) {
            sorted.mapIndexed { idx, (label, sum) ->
                val pct = ((sum / totalPos) * 100.0).roundToInt()
                val fallback = listOf(AccentBlue, IncomeGreen, TrophyYellow, Color(0xFF8B5CF6), Color(0xFF06B6D4))[idx % 5]
                HeroCompositionSegment(label = label, amount = sum, percent = pct, color = palette[label] ?: fallback)
            }
        } else {
            val topFour = sorted.take(4).mapIndexed { idx, (label, sum) ->
                val pct = ((sum / totalPos) * 100.0).roundToInt()
                val fallback = listOf(AccentBlue, IncomeGreen, TrophyYellow, Color(0xFF8B5CF6))[idx]
                HeroCompositionSegment(label = label, amount = sum, percent = pct, color = palette[label] ?: fallback)
            }
            val restSum = sorted.drop(4).sumOf { it.value }
            topFour + HeroCompositionSegment(
                label = "Lainnya",
                amount = restSum,
                percent = ((restSum / totalPos) * 100.0).roundToInt(),
                color = Color(0xFF64748B)
            )
        }
    }

    val debtCompositionSegments = remember(debts) {
        val borrowed = debts.filter { it.type == DebtType.BORROWED && it.remainingAmount > 0.0 }
            .sortedByDescending { it.remainingAmount }
        val totalBorrowed = borrowed.sumOf { it.remainingAmount }.coerceAtLeast(1.0)
        val colors = listOf(Color(0xFFF59E0B), Color(0xFFF97316), ExpenseRed, Color(0xFFFB7185))
        if (borrowed.size <= 4) {
            borrowed.mapIndexed { idx, debt ->
                HeroCompositionSegment(
                    label = debt.name,
                    amount = debt.remainingAmount,
                    percent = ((debt.remainingAmount / totalBorrowed) * 100.0).roundToInt(),
                    color = colors[idx % colors.size]
                )
            }
        } else {
            val topThree = borrowed.take(3).mapIndexed { idx, debt ->
                HeroCompositionSegment(
                    label = debt.name,
                    amount = debt.remainingAmount,
                    percent = ((debt.remainingAmount / totalBorrowed) * 100.0).roundToInt(),
                    color = colors[idx]
                )
            }
            val restSum = borrowed.drop(3).sumOf { it.remainingAmount }
            topThree + HeroCompositionSegment(
                label = "Lainnya",
                amount = restSum,
                percent = ((restSum / totalBorrowed) * 100.0).roundToInt(),
                color = colors[3]
            )
        }
    }


    Column(
        modifier = modifier
            .fillMaxSize()
            .background(getTopHeaderGradient(AccentBlue))
    ) {
        // Header Bar with status bar safe area for true fullscreen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Akun",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )

            IconButton(
                onClick = { showAccountOptionsDialog = true },
                modifier = Modifier.testTag("btn_account_tune")
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Pengaturan & Urutan Akun",
                    tint = TextWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Main Top Metric & Chart based on Sub-Tab
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (subTab) {
                        0 -> {
                            // Nilai Bersih <-> Akun Hero Switcher matching video 00:00 - 00:17
                            val isNetWorthMode = netWorthHeroMode == 0
                            InteractiveFinancialChartCard(
                                currentBalance = if (isNetWorthMode) netWorth else totalWalletBalance,
                                walletCount = wallets.size,
                                planAmount = 0.0,
                                title = if (isNetWorthMode) "Nilai Bersih" else "Total Saldo Akun · ${wallets.size} Dompet",
                                subtitle = if (isNetWorthMode) {
                                    "Valuasi akumulasi saldo kas, portofolio aset, dan utang"
                                } else {
                                    "Akumulasi seluruh saldo akun & tabungan"
                                },
                                customPointsMap = if (isNetWorthMode) netWorthChartPoints else accountChartPoints,
                                transactions = transactions,
                                wallets = wallets,
                                allowNegative = true,
                                externalIsBalanceHidden = isBalanceHidden,
                                onToggleBalanceVisibility = { viewModel.toggleBalanceVisibility() },
                                modeOptions = listOf("Nilai Bersih", "Akun"),
                                selectedModeIndex = netWorthHeroMode,
                                onModeSelected = { netWorthHeroMode = it }
                            )
                        }
                        1 -> {
                            // Akun / Dompet - Available balance + Savings callout + Type Composition Bar
                            InteractiveFinancialChartCard(
                                currentBalance = availableWalletBalance,
                                walletCount = wallets.size,
                                planAmount = 0.0,
                                title = null,
                                subtitle = "Total Saldo Tersedia · ${wallets.size} Dompet",
                                customPointsMap = availableAccountChartPoints,
                                transactions = transactions,
                                wallets = if (savingsWallets.isNotEmpty()) availableWallets else wallets,
                                allowNegative = true,
                                externalIsBalanceHidden = isBalanceHidden,
                                onToggleBalanceVisibility = { viewModel.toggleBalanceVisibility() },
                                heroExtraContent = {
                                    HeroProportionalBar(
                                        segments = walletCompositionSegments,
                                        topHighlightText = if (savingsBalance > 0.0) {
                                            if (isBalanceHidden) "+Rp ••••••• di tabungan"
                                            else "+${CurrencyHelper.formatRupiah(savingsBalance)} di tabungan"
                                        } else null
                                    )
                                }
                            )
                        }
                        2 -> {
                            // Aset - Total Nilai Aset + Group Composition Bar + Period sync
                            InteractiveFinancialChartCard(
                                currentBalance = totalAssets,
                                walletCount = assets.size + investmentAssets.size,
                                planAmount = 0.0,
                                title = null,
                                subtitle = "Total Nilai Aset",
                                customPointsMap = assetsChartPoints,
                                externalIsBalanceHidden = isBalanceHidden,
                                onToggleBalanceVisibility = { viewModel.toggleBalanceVisibility() },
                                onPeriodChanged = { assetSelectedPeriod = it },
                                heroExtraContent = {
                                    HeroProportionalBar(segments = assetCompositionSegments)
                                }
                            )
                        }
                        3 -> {
                            // Utang - Total Utang + Per-Debt Composition Bar
                            InteractiveFinancialChartCard(
                                currentBalance = totalDebts,
                                walletCount = debts.size,
                                planAmount = 0.0,
                                title = null,
                                subtitle = when {
                                    totalDebts > 0.0 -> "Anda berutang"
                                    totalLent > 0.0 -> "Piutang aktif ${if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(totalLent)}"
                                    else -> "Bebas kewajiban utang"
                                },
                                customPointsMap = debtsChartPoints,
                                isDebtChart = true,
                                externalIsBalanceHidden = isBalanceHidden,
                                onToggleBalanceVisibility = { viewModel.toggleBalanceVisibility() },
                                heroExtraContent = {
                                    HeroProportionalBar(segments = debtCompositionSegments)
                                }
                            )
                        }
                    }
                }
            }


            // Content based on selected Sub-Tab
            when (subTab) {
                0 -> {
                    // Wealth Level & Masa Bertahan Card (from video 00:00 - 00:02)
                    item {
                        WealthLevelHeroCard(
                            summary = wealthLevelSummary,
                            isBalanceHidden = isBalanceHidden,
                            onClick = { showWealthLevelSheet = true }
                        )
                    }

                    // Nilai Bersih View
                    item {
                        // Proportional Balance, Asset, and Debt Chart Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Three Summary Columns with Proportional Mini Bars
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Total Saldo", fontSize = 11.sp, color = TextSubtle)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(totalWalletBalance),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (totalWalletBalance < 0.0) ExpenseRed else SegmentAccountBlue
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Total Aset", fontSize = 11.sp, color = TextSubtle)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(totalAssets),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SegmentAssetGreen
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text("Total Utang", fontSize = 11.sp, color = TextSubtle)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            if (isBalanceHidden) "-Rp ••••••••" else "-${CurrencyHelper.formatRupiah(totalDebts)}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SegmentDebtRed
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Calculate true mathematical proportions
                                val safeWallet = totalWalletBalance.coerceAtLeast(0.0)
                                val safeAssets = totalAssets.coerceAtLeast(0.0)
                                val safeDebts = totalDebts.coerceAtLeast(0.0)
                                val grossTotal = safeWallet + safeAssets + safeDebts

                                val wRatio = if (grossTotal > 0 && safeWallet > 0) (safeWallet / grossTotal).toFloat() else 0f
                                val aRatio = if (grossTotal > 0 && safeAssets > 0) (safeAssets / grossTotal).toFloat() else 0f
                                val dRatio = if (grossTotal > 0 && safeDebts > 0) (safeDebts / grossTotal).toFloat() else 0f

                                val wPct = if (grossTotal > 0) ((safeWallet / grossTotal) * 100).toInt() else 0
                                val aPct = if (grossTotal > 0) ((safeAssets / grossTotal) * 100).toInt() else 0
                                val dPct = if (grossTotal > 0 && safeDebts > 0) (100 - wPct - aPct).coerceAtLeast(0) else 0

                                // Consolidated Proportional Multi-Segment Bar (Full Width & Proportional)
                                if (grossTotal <= 0.0) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(DarkSurfaceElevated)
                                    )
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    ) {
                                        if (wRatio > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(wRatio)
                                                    .fillMaxHeight()
                                                    .background(SegmentAccountBlue)
                                            )
                                        }
                                        if (wRatio > 0f && (aRatio > 0f || dRatio > 0f)) {
                                            Spacer(modifier = Modifier.width(2.dp))
                                        }
                                        if (aRatio > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(aRatio)
                                                    .fillMaxHeight()
                                                    .background(SegmentAssetGreen)
                                            )
                                        }
                                        if (aRatio > 0f && dRatio > 0f) {
                                            Spacer(modifier = Modifier.width(2.dp))
                                        }
                                        if (dRatio > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(dRatio)
                                                    .fillMaxHeight()
                                                    .background(SegmentDebtRed)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Proportional Legend with indicators spanning full width
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(SegmentAccountBlue))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Saldo $wPct%", fontSize = 11.sp, color = TextSubtle, fontWeight = FontWeight.Medium)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(SegmentAssetGreen))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Aset $aPct%", fontSize = 11.sp, color = TextSubtle, fontWeight = FontWeight.Medium)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(SegmentDebtRed))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Utang $dPct%", fontSize = 11.sp, color = TextSubtle, fontWeight = FontWeight.Medium)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = DarkSurfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (netWorth < 0.0) ExpenseRed.copy(alpha = 0.45f) else DarkCardBorder.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Nilai Bersih (Saldo + Aset - Utang)",
                                            fontSize = 11.sp,
                                            color = TextMuted,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(netWorth),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (netWorth < 0.0) ExpenseRed else IncomeGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Monthly Net Worth Bar Chart Card - Dynamic and changes according to actual data
                    item {
                        val monthlyBars = remember(wallets, assets, debts, transactions, investmentAssets) {
                            ChartDataHelper.getMonthlyNetWorthBars(wallets, assets, debts, transactions, investmentAssets)
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.7f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Riwayat Nilai Bersih",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextWhite
                                        )
                                        Text(
                                            text = "Perkembangan saldo 6 bulan terakhir",
                                            fontSize = 11.sp,
                                            color = TextSubtle
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = DarkSurfaceElevated
                                    ) {
                                        Text(
                                            text = "Bulanan",
                                            fontSize = 10.sp,
                                            color = TextMuted,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                var selectedMonthlyBarIndex by remember { mutableStateOf<Int?>(null) }

                                // Monthly bar chart with 4x4 dashed grid lines and click/tap interactivity
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(118.dp)
                                ) {
                                    // Dashed 3x3 grid background
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        with(ChartDataHelper) {
                                            drawDashedChartGrid(
                                                horizontalLines = 3,
                                                verticalLines = 3,
                                                gridColor = DarkCardBorder.copy(alpha = 0.5f),
                                                drawFrame = true
                                            )
                                        }
                                    }

                                    // Dynamic Interactive Bars with guaranteed bottom-aligned baseline
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            monthlyBars.forEachIndexed { idx, bar ->
                                                val isSelected = selectedMonthlyBarIndex == idx
                                                val barColor = if (bar.value < 0.0 && bar.trendDirection <= 0) {
                                                    ExpenseRed
                                                } else {
                                                    ChartDataHelper.getTrendColor(bar.trendDirection)
                                                }
                                                val barHeight = (bar.heightRatio * 60).dp.coerceAtLeast(4.dp)

                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Bottom,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .clickable {
                                                            selectedMonthlyBarIndex = if (selectedMonthlyBarIndex == idx) null else idx
                                                        }
                                                        .padding(top = 2.dp)
                                                ) {
                                                    Text(
                                                        text = bar.formattedValue,
                                                        fontSize = 8.sp,
                                                        color = if (isSelected) Color(0xFF38BDF8) else if (bar.value < 0.0) ExpenseRed else barColor,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    Spacer(modifier = Modifier.height(3.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .width(if (isSelected) 30.dp else 26.dp)
                                                            .height(barHeight)
                                                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                                            .background(barColor)
                                                            .then(
                                                                if (isSelected) Modifier.border(
                                                                    1.5.dp,
                                                                    Color(0xFF38BDF8),
                                                                    RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                                                ) else Modifier
                                                            )
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            monthlyBars.forEachIndexed { idx, bar ->
                                                val isSelected = selectedMonthlyBarIndex == idx
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable {
                                                            selectedMonthlyBarIndex = if (selectedMonthlyBarIndex == idx) null else idx
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = bar.monthName,
                                                        fontSize = 10.sp,
                                                        color = if (isSelected) Color(0xFF38BDF8) else TextMuted,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Interactive Historical Detail Card for Monthly Net Worth Bar
                                val selIdx = selectedMonthlyBarIndex
                                if (selIdx != null && selIdx in monthlyBars.indices) {
                                    val selBar = monthlyBars[selIdx]
                                    val prevBar = if (selIdx > 0) monthlyBars[selIdx - 1] else null

                                    Spacer(modifier = Modifier.height(10.dp))
                                    ChartHistoricalDetailCard(
                                        title = "Riwayat Nilai Bersih",
                                        currentLabel = selBar.monthName,
                                        currentValue = selBar.value,
                                        previousLabel = prevBar?.monthName,
                                        previousValue = prevBar?.value,
                                        onDismiss = { selectedMonthlyBarIndex = null }
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                val firstBar = monthlyBars.firstOrNull()
                                val lastBar = monthlyBars.lastOrNull()
                                val prevBar = if (monthlyBars.size >= 2) monthlyBars[monthlyBars.size - 2] else null
                                val recentDelta = if (lastBar != null && prevBar != null) lastBar.value - prevBar.value else 0.0
                                val avgMonthlyDelta = if (lastBar != null && firstBar != null && monthlyBars.size > 1) {
                                    (lastBar.value - firstBar.value) / (monthlyBars.size - 1)
                                } else {
                                    recentDelta
                                }
                                val isGrowing = avgMonthlyDelta >= 0
                                val trendSummaryColor = if (isGrowing) IncomeGreen else ExpenseRed

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DarkSurfaceElevated,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isGrowing) IncomeGreenSoft else ExpenseRedSoft,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (isGrowing) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                                    contentDescription = null,
                                                    tint = trendSummaryColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            val isNegativeNow = (lastBar?.value ?: netWorth) < 0.0
                                            Text(
                                                text = when {
                                                    isNegativeNow && isGrowing -> "Nilai bersih membaik (masih minus)"
                                                    isNegativeNow -> "Nilai bersih saat ini minus / defisit"
                                                    isGrowing -> "Nilai bersih cenderung naik"
                                                    else -> "Nilai bersih cenderung menurun"
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextWhite
                                            )
                                            val avgStr = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(kotlin.math.abs(avgMonthlyDelta))
                                            Text(
                                                text = if (isGrowing) "Rata-rata naik +$avgStr dalam ${monthlyBars.size} bulan terakhir" else "Rata-rata turun -$avgStr dalam ${monthlyBars.size} bulan terakhir",
                                                fontSize = 11.sp,
                                                color = if (isNegativeNow && kotlin.math.abs(avgMonthlyDelta) < 1.0) ExpenseRed else trendSummaryColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Total Utang Ratio Card
                    item {
                        val totalWealth = (totalWalletBalance + totalAssets).coerceAtLeast(0.0)
                        val debtRatioPct = if (totalDebts <= 0.0) {
                            0.0
                        } else if (totalWealth > 0.0) {
                            (totalDebts / totalWealth) * 100.0
                        } else {
                            100.0
                        }
                        val debtProgress = (debtRatioPct / 100.0).toFloat().coerceIn(0f, 1f)
                        val (ratioColor, ratioNote) = when {
                            totalDebts <= 0.0 -> IncomeGreen to "Bebas utang — kondisi neraca sangat sehat"
                            debtRatioPct <= 25.0 -> IncomeGreen to "Rasio utang sangat sehat dan terkendali"
                            debtRatioPct <= 50.0 -> TrophyYellowLight to "Rasio utang moderat — tetap pantau cicilan bulanan"
                            else -> ExpenseRed to "Beban utang tinggi — prioritaskan percepatan pelunasan"
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AccountBalance,
                                            contentDescription = null,
                                            tint = ratioColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Rasio Utang terhadap Aset",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextWhite
                                        )
                                    }
                                    Text(
                                        text = "${String.format(java.util.Locale.US, "%.1f", debtRatioPct)}%",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ratioColor
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                LinearProgressIndicator(
                                    progress = { debtProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = ratioColor,
                                    trackColor = DarkSurfaceElevated
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = ratioNote,
                                    fontSize = 11.sp,
                                    color = TextSubtle
                                )
                            }
                        }
                    }

                    // Combined Breakdown List - Single CardView
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface),
                            border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.7f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                // --- Section: Akun ---
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(SegmentAccountBlue)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Akun",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextWhite
                                        )
                                    }
                                    Text(
                                        text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(totalWalletBalance),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SegmentAccountBlue
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                if (displayedWallets.isEmpty()) {
                                    Text("Belum ada akun", fontSize = 12.sp, color = TextMuted)
                                } else {
                                    displayedWallets.forEachIndexed { idx, wallet ->
                                        WalletMiniRow(
                                            wallet = wallet,
                                            isBalanceHidden = isBalanceHidden,
                                            onClick = { viewModel.selectWalletForDetail(wallet.id) }
                                        )
                                        if (idx < displayedWallets.lastIndex) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 14.dp),
                                    color = DarkCardBorder.copy(alpha = 0.6f)
                                )

                                // --- Section: Aset ---
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(SegmentAssetGreen)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Aset",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextWhite
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "Info Valuasi Aset",
                                            tint = TextMuted,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { showAssetValuationInfoDialog = true }
                                                .testTag("btn_aset_valuation_info")
                                        )
                                    }
                                    Text(
                                        text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(totalAssets),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SegmentAssetGreen
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                if (assets.isEmpty() && investmentAssets.isEmpty()) {
                                    Text("Belum ada aset", fontSize = 12.sp, color = TextMuted)
                                } else {
                                    investmentAssets.forEachIndexed { idx, inv ->
                                        InvestmentAssetMiniRow(
                                            asset = inv,
                                            isBalanceHidden = isBalanceHidden,
                                            onClick = { viewModel.selectInvestmentAssetForDetail(inv.id) }
                                        )
                                        if (idx < investmentAssets.lastIndex || assets.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                        }
                                    }
                                    assets.forEachIndexed { idx, asset ->
                                        AssetMiniRow(
                                            asset = asset,
                                            isBalanceHidden = isBalanceHidden,
                                            onClick = { viewModel.selectAssetForDetail(asset.id) }
                                        )
                                        if (idx < assets.lastIndex) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 14.dp),
                                    color = DarkCardBorder.copy(alpha = 0.6f)
                                )

                                // --- Section: Utang ---
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(SegmentDebtRed)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Utang",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextWhite
                                        )
                                    }
                                    Text(
                                        text = if (isBalanceHidden) "-Rp ••••••••" else "-${CurrencyHelper.formatRupiah(totalDebts)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SegmentDebtRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                if (debts.isEmpty()) {
                                    Text("Belum ada utang", fontSize = 12.sp, color = TextMuted)
                                } else {
                                    debts.forEachIndexed { idx, debt ->
                                        DebtMiniRow(
                                            debt = debt,
                                            isBalanceHidden = isBalanceHidden,
                                            onClick = { viewModel.selectDebtForDetail(debt.id) }
                                        )
                                        if (idx < debts.lastIndex) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Retirement Planner Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showRetirementPlannerDialog = true }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0x332563EB),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Umbrella,
                                            contentDescription = null,
                                            tint = AccentBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Perencana pensiun",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite
                                    )
                                    Text(
                                        text = "Proyeksikan tabunganmu hingga usia pensiun",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = TextMuted
                                )
                            }
                        }
                    }
                }
                1 -> {
                    // Akun (Wallets) View (Flat / Grouped by Type + Kotak-kotak / Grid vs Daftar / List)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Dompet (${displayedWallets.size})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )

                            HeroGroupAndViewToggleRow(
                                isGrouped = walletGroupedByType,
                                onToggleGrouped = { walletGroupedByType = !walletGroupedByType },
                                viewMode = walletViewMode,
                                onViewModeChange = { walletViewMode = it },
                                groupedTag = "btn_group_wallets",
                                gridTag = "btn_toggle_wallet_grid",
                                listTag = "btn_toggle_wallet_list"
                            )
                        }
                    }

                    val totalPosWallets = displayedWallets.sumOf { it.balance.coerceAtLeast(0.0) }
                    if (walletGroupedByType) {
                        val groupedWallets = displayedWallets.groupBy(::normalizeWalletGroupLabel)
                        groupedWallets.forEach { (groupName, groupList) ->
                            val groupTotal = groupList.sumOf { it.balance }
                            val dotColor = if (groupName == "Tabungan") Color(0xFF06B6D4) else SegmentAccountBlue
                            item(key = "wallet_group_hdr_$groupName") {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 2.dp, vertical = 2.dp),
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
                                            text = groupName,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextWhite
                                        )
                                    }
                                    Text(
                                        text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(groupTotal),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite
                                    )
                                }
                            }
                            if (walletViewMode == "grid") {
                                items(groupList.chunked(2), key = { "wg_${groupName}_" + it.joinToString("_") { w -> w.id } }) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { wallet ->
                                            WalletGridCard(
                                                wallet = wallet,
                                                totalPositiveBalance = totalPosWallets,
                                                lastTransaction = findLastWalletTransaction(wallet.name, transactions),
                                                isBalanceHidden = isBalanceHidden,
                                                modifier = Modifier.weight(1f),
                                                onClick = { viewModel.selectWalletForDetail(wallet.id) }
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                items(groupList, key = { "wl_${groupName}_${it.id}" }) { wallet ->
                                    WalletListCard(
                                        wallet = wallet,
                                        totalPositiveBalance = totalPosWallets,
                                        lastTransaction = findLastWalletTransaction(wallet.name, transactions),
                                        isBalanceHidden = isBalanceHidden,
                                        onClick = { viewModel.selectWalletForDetail(wallet.id) }
                                    )
                                }
                            }
                        }
                    } else if (walletViewMode == "grid") {
                        // 2x2 Grid of Wallets with mini share bar & last transaction preview
                        items(displayedWallets.chunked(2), key = { it.joinToString("_") { w -> w.id } }) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { wallet ->
                                    WalletGridCard(
                                        wallet = wallet,
                                        totalPositiveBalance = totalPosWallets,
                                        lastTransaction = findLastWalletTransaction(wallet.name, transactions),
                                        isBalanceHidden = isBalanceHidden,
                                        modifier = Modifier.weight(1f),
                                        onClick = { viewModel.selectWalletForDetail(wallet.id) }
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        // Daftar (List View) of Wallets
                        items(displayedWallets, key = { it.id }) { wallet ->
                            WalletListCard(
                                wallet = wallet,
                                totalPositiveBalance = totalPosWallets,
                                lastTransaction = findLastWalletTransaction(wallet.name, transactions),
                                isBalanceHidden = isBalanceHidden,
                                onClick = { viewModel.selectWalletForDetail(wallet.id) }
                            )
                        }
                    }
                }
                2 -> {
                    // Unified Aset View (Grouped vs Flat, Grid vs List, Sortable Nama/Saldo/%, Portfolio + Legacy Assets + Paginated Riwayat)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Aset (${assets.size + investmentAssets.size})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )

                            HeroGroupAndViewToggleRow(
                                isGrouped = assetGroupedByType,
                                onToggleGrouped = { assetGroupedByType = !assetGroupedByType },
                                viewMode = assetViewMode,
                                onViewModeChange = { assetViewMode = it },
                                groupedTag = "btn_group_assets",
                                gridTag = "btn_toggle_asset_grid",
                                listTag = "btn_toggle_asset_list"
                            )
                        }
                    }

                    // Modul Terintegrasi Aset & Portofolio Investasi
                    item(key = "investment_portfolio_section") {
                        val legacyAssetRecords = remember(assets) {
                            assets.flatMap { asset -> asset.records.map { record -> asset to record } }
                        }
                        InvestmentPortfolioSection(
                            summary = filteredInvestmentPortfolioSummary,
                            assets = filteredInvestmentAssets,
                            allAssetsCount = investmentAssets.size,
                            selectedPlatformFilter = selectedInvestmentPlatformFilter,
                            selectedTypeFilter = selectedInvestmentTypeFilter,
                            isBalanceHidden = isBalanceHidden,
                            onSelectPlatformFilter = { viewModel.setInvestmentPlatformFilter(it) },
                            onSelectTypeFilter = { viewModel.setInvestmentTypeFilter(it) },
                            onClearFilters = { viewModel.clearInvestmentFilters() },
                            onAddInvestmentClick = onAddAssetClick,
                            onAssetClick = { inv -> viewModel.selectInvestmentAssetForDetail(inv.id) },
                            allPortfolioAssets = investmentAssets,
                            chartPoints = investmentPortfolioChartPoints,
                            transactions = transactions,
                            investmentTrades = investmentTrades,
                            selectedCompositionCategory = selectedCompositionCategory,
                            isRefreshingLivePrices = isRefreshingStocks,
                            lastRefreshTime = lastStockPriceRefreshTime,
                            onSelectCompositionCategory = { viewModel.setCompositionCategoryFilter(it) },
                            onRefreshLivePrices = { viewModel.refreshStockPrices() },
                            onAddSpecificCategoryClick = onAddSpecificCategoryClick,
                            onRevertTrade = { tradeId -> viewModel.revertInvestmentTrade(tradeId) },
                            onBulkDeleteTrades = { ids -> viewModel.bulkDeleteInvestmentTrades(ids) },
                            legacyAssets = assets,
                            isGrouped = assetGroupedByType,
                            viewMode = assetViewMode,
                            sortColumn = assetSortColumn,
                            sortAscending = assetSortAscending,
                            onSortColumnClick = { col ->
                                if (assetSortColumn == col) {
                                    assetSortAscending = !assetSortAscending
                                } else {
                                    assetSortColumn = col
                                    assetSortAscending = (col == "NAME")
                                }
                            },
                            onLegacyAssetClick = { asset -> viewModel.selectAssetForDetail(asset.id) },
                            legacyAssetRecords = legacyAssetRecords,
                            showSortableColumnHeaders = true,
                            selectedPeriodLabel = assetSelectedPeriod,
                            wallets = wallets,
                            onEditTrade = { tradeId, qty, price, curPrice, fee, feeAsExp, walletName, tradeDateMs, note ->
                                viewModel.updateInvestmentTrade(
                                    tradeId = tradeId,
                                    updatedQuantity = qty,
                                    updatedPricePerUnit = price,
                                    updatedCurrentPricePerUnit = curPrice,
                                    updatedAdminFee = fee,
                                    updatedAdminFeeAsExpense = feeAsExp,
                                    updatedWalletName = walletName,
                                    updatedTradeDate = tradeDateMs,
                                    updatedNote = note
                                )
                            },
                            onUpdateLegacyRecord = { assetId, oldRecord, updatedRecord, updateWalletBalance ->
                                viewModel.updateAssetRecord(assetId, oldRecord, updatedRecord, updateWalletBalance)
                            },
                            onDeleteLegacyRecord = { assetId, recordId, revertWalletBalance ->
                                viewModel.deleteAssetRecord(assetId, recordId, revertWalletBalance)
                            },
                            onPocketClick = { group ->
                                selectedPocketKeyForDetail = group.pocketKey
                            },
                            onAddProductToPocket = { pName ->
                                pocketTargetToAddProduct = pName.trim()
                            }
                        )
                    }
                }
                3 -> {
                    // Utang Content (Rencana pelunasan + Grouped Summary Cards + Sortable Nama/Sisa/LUNAS)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Utang",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Rencana pelunasan button
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DarkSurfaceElevated,
                                    border = BorderStroke(1.dp, DarkCardBorder),
                                    modifier = Modifier
                                        .clickable { showPayoffPlanDialog = true }
                                        .testTag("btn_payoff_plan")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Flag,
                                            contentDescription = null,
                                            tint = AccentBlue,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Rencana pelunasan",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AccentBlueBright,
                                            maxLines = 1
                                        )
                                    }
                                }

                                HeroGroupAndViewToggleRow(
                                    isGrouped = debtGroupedByType,
                                    onToggleGrouped = { debtGroupedByType = !debtGroupedByType },
                                    viewMode = debtViewMode,
                                    onViewModeChange = { debtViewMode = it },
                                    groupedTag = "btn_group_debts",
                                    gridTag = "btn_toggle_debt_grid",
                                    listTag = "btn_toggle_debt_list"
                                )
                            }
                        }
                    }

                    // Sortable Table Header in List View (Nama | Sisa | LUNAS) matching video 01:02
                    if (debtViewMode == "list" && debts.isNotEmpty()) {
                        item {
                            SortableColumnHeaderRow(
                                leftLabel = "Nama",
                                middleLabel = "Sisa",
                                rightLabel = "LUNAS",
                                leftKey = "NAME",
                                middleKey = "REMAINING",
                                rightKey = "PROGRESS",
                                activeColumn = debtSortColumn,
                                isAscending = debtSortAscending,
                                onColumnClick = { col ->
                                    if (debtSortColumn == col) {
                                        debtSortAscending = !debtSortAscending
                                    } else {
                                        debtSortColumn = col
                                        debtSortAscending = (col == "NAME")
                                    }
                                }
                            )
                        }
                    }

                    val sortDebtsList: (List<DebtItem>) -> List<DebtItem> = { list ->
                        when (debtSortColumn) {
                            "NAME" -> if (debtSortAscending) list.sortedBy { it.name.lowercase() } else list.sortedByDescending { it.name.lowercase() }
                            "REMAINING" -> if (debtSortAscending) list.sortedBy { it.remainingAmount } else list.sortedByDescending { it.remainingAmount }
                            "PROGRESS" -> if (debtSortAscending) {
                                list.sortedBy { if (it.totalAmount > 0.0) it.paidAmount / it.totalAmount else 0.0 }
                            } else {
                                list.sortedByDescending { if (it.totalAmount > 0.0) it.paidAmount / it.totalAmount else 0.0 }
                            }
                            else -> list
                        }
                    }

                    val borrowedDebts = sortDebtsList(debts.filter { it.type == DebtType.BORROWED })
                    val lentDebts = sortDebtsList(debts.filter { it.type == DebtType.LENT })
                    val allSortedDebts = sortDebtsList(debts)

                    if (debts.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                                border = BorderStroke(1.dp, DarkCardBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Handshake,
                                        contentDescription = null,
                                        tint = AccentBlue,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Belum Ada Catatan Utang",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Catat pinjaman, kartu kredit, atau piutang dengan rapi.",
                                        fontSize = 12.sp,
                                        color = TextMuted,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = onAddDebtClick,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                                    ) {
                                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Buat Utang Sekarang", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    } else if (debtGroupedByType) {
                        // Section 1: DIPINJAM
                        if (borrowedDebts.isNotEmpty()) {
                            item(key = "debt_summary_borrowed") {
                                DebtGroupSummaryCard(
                                    title = "DIPINJAM",
                                    count = borrowedDebts.size,
                                    debts = borrowedDebts,
                                    accentColor = Color(0xFFFF5722),
                                    isBalanceHidden = isBalanceHidden
                                )
                            }

                            if (debtViewMode == "grid") {
                                val chunked = borrowedDebts.chunked(2)
                                items(chunked, key = { it.joinToString("_") { d -> d.id } }) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { debt ->
                                            DebtGridCard(
                                                debt = debt,
                                                isBalanceHidden = isBalanceHidden,
                                                modifier = Modifier.weight(1f),
                                                onClick = { viewModel.selectDebtForDetail(debt.id) }
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                items(borrowedDebts, key = { it.id }) { debt ->
                                    DebtListCard(
                                        debt = debt,
                                        isBalanceHidden = isBalanceHidden,
                                        onClick = { viewModel.selectDebtForDetail(debt.id) }
                                    )
                                }
                            }
                        }

                        // Section 2: DIPINJAMKAN
                        if (lentDebts.isNotEmpty()) {
                            item(key = "debt_summary_lent") {
                                Spacer(modifier = Modifier.height(6.dp))
                                DebtGroupSummaryCard(
                                    title = "DIPINJAMKAN",
                                    count = lentDebts.size,
                                    debts = lentDebts,
                                    accentColor = IncomeGreen,
                                    isBalanceHidden = isBalanceHidden
                                )
                            }

                            if (debtViewMode == "grid") {
                                val chunked = lentDebts.chunked(2)
                                items(chunked, key = { it.joinToString("_") { d -> d.id } }) { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { debt ->
                                            DebtGridCard(
                                                debt = debt,
                                                isBalanceHidden = isBalanceHidden,
                                                modifier = Modifier.weight(1f),
                                                onClick = { viewModel.selectDebtForDetail(debt.id) }
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            } else {
                                items(lentDebts, key = { it.id }) { debt ->
                                    DebtListCard(
                                        debt = debt,
                                        isBalanceHidden = isBalanceHidden,
                                        onClick = { viewModel.selectDebtForDetail(debt.id) }
                                    )
                                }
                            }
                        }
                    } else {
                        // Ungrouped Flat View
                        if (debtViewMode == "grid") {
                            val chunked = allSortedDebts.chunked(2)
                            items(chunked, key = { "flat_debt_" + it.joinToString("_") { d -> d.id } }) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { debt ->
                                        DebtGridCard(
                                            debt = debt,
                                            isBalanceHidden = isBalanceHidden,
                                            modifier = Modifier.weight(1f),
                                            onClick = { viewModel.selectDebtForDetail(debt.id) }
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            items(allSortedDebts, key = { "flat_debt_${it.id}" }) { debt ->
                                DebtListCard(
                                    debt = debt,
                                    isBalanceHidden = isBalanceHidden,
                                    onClick = { viewModel.selectDebtForDetail(debt.id) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(76.dp))
            }
        }

        // Sub-Tabs Toolbar: Nilai Bersih, Akun, Aset, Utang (ukuran pendek / floating compact pill)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.75f)),
                modifier = Modifier
                    .widthIn(min = 256.dp, max = 284.dp)
                    .padding(horizontal = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 3.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tab 0: Nilai Bersih (3 Batang vertikal + panah kuning melengkung naik)
                    AccountSubTabItem(
                        title = "Nilai Bersih",
                        isSelected = subTab == 0,
                        activeColor = AccentBlue,
                        tag = "sub_tab_nilai_bersih",
                        onClick = { viewModel.setAccountSubTab(0) },
                        modifier = Modifier.weight(1f),
                        icon = {
                            NilaiBersihTwoToneNavIcon(
                                themeColor = AccentBlue,
                                isSelected = subTab == 0,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    )

                    // Tab 1: Akun (Dompet dengan koin emas menonjol di atas)
                    AccountSubTabItem(
                        title = "Akun",
                        isSelected = subTab == 1,
                        activeColor = AccentBlue,
                        tag = "sub_tab_akun",
                        onClick = { viewModel.setAccountSubTab(1) },
                        modifier = Modifier.weight(1f),
                        icon = {
                            AkunTwoToneNavIcon(
                                themeColor = AccentBlue,
                                isSelected = subTab == 1,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    )

                    // Tab 2: Aset (Berlian faceted 3D dengan bintang berkilau 4-titik di kanan atas)
                    AccountSubTabItem(
                        title = "Aset",
                        isSelected = subTab == 2,
                        activeColor = AccentBlue,
                        tag = "sub_tab_aset",
                        onClick = { viewModel.setAccountSubTab(2) },
                        modifier = Modifier.weight(1f),
                        icon = {
                            AsetTwoToneNavIcon(
                                themeColor = AccentBlue,
                                isSelected = subTab == 2,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    )

                    // Tab 3: Utang (Jabat tangan handshake dengan koin bulat di atas tengah)
                    AccountSubTabItem(
                        title = "Utang",
                        isSelected = subTab == 3,
                        activeColor = AccentBlue,
                        tag = "sub_tab_utang",
                        onClick = { viewModel.setAccountSubTab(3) },
                        modifier = Modifier.weight(1f),
                        icon = {
                            UtangTwoToneNavIcon(
                                themeColor = AccentBlue,
                                isSelected = subTab == 3,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    )
                }
            }
        }

        // Edit Debt Dialog
        debtToEdit?.let { debt ->
            CreateDebtDialog(
                existingDebt = debt,
                viewModel = viewModel,
                onDismiss = { debtToEdit = null }
            )
        }

        // Payoff Plan Dialog
        if (showPayoffPlanDialog) {
            PayoffPlanDialog(
                debts = debts,
                onDismiss = { showPayoffPlanDialog = false }
            )
        }

        // Delete Debt Confirmation Dialog
        debtToDelete?.let { debt ->
            AlertDialog(
                onDismissRequest = { debtToDelete = null },
                containerColor = DarkSurface,
                title = { Text("Hapus Utang?", color = TextWhite, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Apakah Anda yakin ingin menghapus data utang \"${debt.name}\"?",
                        color = TextMuted
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteDebt(debt.id)
                            debtToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed)
                    ) {
                        Text("Hapus", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { debtToDelete = null }) {
                        Text("Batal", color = TextSubtle)
                    }
                }
            )
        }

        // Account Options Dialog (Sort & Filter)
        if (showAccountOptionsDialog) {
            AccountOptionsDialog(
                currentSort = accountSortOrder,
                hideZero = hideZeroBalanceWallets,
                onOpenReorder = {
                    showAccountOptionsDialog = false
                    showReorderAccountsDialog = true
                },
                onApply = { sort, hideZero ->
                    accountSortOrder = sort
                    hideZeroBalanceWallets = hideZero
                    showAccountOptionsDialog = false
                },
                onDismiss = { showAccountOptionsDialog = false }
            )
        }

        // Custom Drag & Drop Reorder Dialog for Wallets, Assets, and Debts
        if (showReorderAccountsDialog) {
            ReorderAccountsDialog(
                initialWallets = wallets,
                initialAssets = assets,
                initialDebts = debts,
                initialTab = when (subTab) {
                    2 -> 1 // Tab Aset
                    3 -> 2 // Tab Utang
                    else -> 0 // Tab Dompet
                },
                onSaveWallets = { reordered ->
                    viewModel.reorderWallets(reordered)
                    accountSortOrder = "DEFAULT"
                },
                onSaveAssets = { reordered ->
                    viewModel.reorderAssets(reordered)
                },
                onSaveDebts = { reordered ->
                    viewModel.reorderDebts(reordered)
                },
                onDismiss = { showReorderAccountsDialog = false }
            )
        }

        // Retirement Planner Screen
        if (showRetirementPlannerDialog) {
            PerencanaPensiunScreen(
                viewModel = viewModel,
                onBack = { showRetirementPlannerDialog = false }
            )
        }

        // Wealth Level & Masa Bertahan Roadmap Bottom Sheet
        if (showWealthLevelSheet) {
            WealthLevelRoadmapSheet(
                summary = wealthLevelSummary,
                isBalanceHidden = isBalanceHidden,
                onDismiss = { showWealthLevelSheet = false }
            )
        }

        // Asset Valuation Info Dialog
        if (showAssetValuationInfoDialog) {
            AlertDialog(
                onDismissRequest = { showAssetValuationInfoDialog = false },
                containerColor = DarkSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = AccentBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Informasi Valuasi Aset",
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                },
                text = {
                    Text(
                        text = "Valuasi aset dihitung dari nilai terkini setiap portofolio yang tercatat, termasuk harga pasar saham live maupun pencatatan manual aset Anda.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showAssetValuationInfoDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                    ) {
                        Text("Mengerti", color = Color.White)
                    }
                }
            )
        }

        val pendingPocketTarget = pocketTargetToAddProduct
        if (pendingPocketTarget != null) {
            com.example.ui.dialogs.AddEditInvestmentAssetSheet(
                existingAsset = null,
                initialAssetType = com.example.data.model.InvestmentAssetType.REKSADANA_PASAR_UANG,
                initialPocketName = pendingPocketTarget,
                wallets = wallets,
                existingPortfolioAssets = investmentAssets,
                onSave = {},
                onSaveInvestment = { newAsset, deductWalletName, adminFee, adminFeeAsExpense, mergeIfDuplicate ->
                    viewModel.addInvestmentAsset(
                        asset = newAsset,
                        deductFromWalletName = deductWalletName,
                        adminFee = adminFee,
                        adminFeeAsExpense = adminFeeAsExpense,
                        mergeIfDuplicate = mergeIfDuplicate
                    )
                    val savedPocket = newAsset.pocketName.trim()
                    if (savedPocket.isNotBlank()) {
                        selectedPocketKeyForDetail = savedPocket.lowercase(java.util.Locale.US)
                    }
                    pocketTargetToAddProduct = null
                },
                onDismiss = { pocketTargetToAddProduct = null }
            )
        }
    }
}

@Composable
fun AccountOptionsDialog(
    currentSort: String,
    hideZero: Boolean,
    onOpenReorder: () -> Unit,
    onApply: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSort by remember { mutableStateOf(currentSort) }
    var hideZeroBalance by remember { mutableStateOf(hideZero) }

    val sortOptions = listOf(
        Pair("DEFAULT", "Kustom (Urutan Pilihan Sendiri)"),
        Pair("HIGH", "Saldo Tertinggi ke Terendah"),
        Pair("LOW", "Saldo Terendah ke Tertinggi"),
        Pair("NAME", "Nama Akun (A - Z)")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = AccentBlue,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pengaturan Akun & Dompet",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive Banner to Reorder & Shift positions
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0x2238BDF8),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenReorder() }
                        .testTag("btn_open_custom_reorder")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(AccentBlue.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DragHandle,
                                    contentDescription = null,
                                    tint = AccentBlueBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Geser & Atur Urutan Akun",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                                Text(
                                    text = "Geser posisi ke atas/bawah sesuai keinginan Anda",
                                    fontSize = 10.sp,
                                    color = TextSubtle
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = AccentBlueBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = DarkCardBorder, thickness = 0.5.dp)

                Text(
                    text = "Mode Pengurutan Akun:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSubtle
                )

                sortOptions.forEach { (key, label) ->
                    val isSelected = selectedSort == key
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) Color(0x332563EB) else DarkSurfaceElevated,
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, AccentBlue) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSort = key }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.5.sp,
                                color = if (isSelected) Color.White else TextMuted,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = AccentBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sembunyikan Saldo Rp0",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextWhite
                            )
                            Text(
                                text = "Hanya tampilkan dompet yang memiliki saldo",
                                fontSize = 10.sp,
                                color = TextSubtle
                            )
                        }
                        Switch(
                            checked = hideZeroBalance,
                            onCheckedChange = { hideZeroBalance = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AccentBlue
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(selectedSort, hideZeroBalance) },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Terapkan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextSubtle)
            }
        }
    )
}

@Composable
fun RetirementPlannerDialog(
    currentNetWorth: Double,
    totalAssets: Double,
    onDismiss: () -> Unit
) {
    var currentAgeText by remember { mutableStateOf("26") }
    var retirementAgeText by remember { mutableStateOf("55") }
    var monthlyExpenseText by remember { mutableStateOf("10000000") }

    val currentAge = currentAgeText.toIntOrNull() ?: 26
    val retirementAge = retirementAgeText.toIntOrNull() ?: 55
    val monthlyExpense = monthlyExpenseText.toDoubleOrNull() ?: 10_000_000.0

    val yearsLeft = (retirementAge - currentAge).coerceAtLeast(1)
    val monthsLeft = yearsLeft * 12
    val targetRetirementFund = monthlyExpense * 12 * 25 // 4% rule (25x annual expenses)
    val totalAvailable = (currentNetWorth + totalAssets).coerceAtLeast(0.0)
    val shortfall = (targetRetirementFund - totalAvailable).coerceAtLeast(0.0)
    val monthlySavingsNeeded = if (monthsLeft > 0) shortfall / monthsLeft else 0.0
    val progressPercent = if (targetRetirementFund > 0) ((totalAvailable / targetRetirementFund) * 100).toInt().coerceIn(0, 100) else 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Umbrella,
                    contentDescription = null,
                    tint = AccentBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Perencana Pensiun & FIRE",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = currentAgeText,
                        onValueChange = { if (it.length <= 2) currentAgeText = it.filter { c -> c.isDigit() } },
                        label = { Text("Usia Sekarang", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = DarkCardBorder
                        )
                    )
                    OutlinedTextField(
                        value = retirementAgeText,
                        onValueChange = { if (it.length <= 2) retirementAgeText = it.filter { c -> c.isDigit() } },
                        label = { Text("Target Pensiun", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = DarkCardBorder
                        )
                    )
                }

                OutlinedTextField(
                    value = monthlyExpenseText,
                    onValueChange = { if (it.length <= 11) monthlyExpenseText = it.filter { c -> c.isDigit() } },
                    label = { Text("Estimasi Pengeluaran / Bulan", fontSize = 11.sp) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = DarkCardBorder
                    )
                )

                // Results Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Target Dana Pensiun (Aturan 4%)",
                                fontSize = 11.sp,
                                color = TextSubtle,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = CurrencyHelper.formatRupiah(targetRetirementFund),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TrophyYellowLight
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Aset & Tabungan Saat Ini",
                                fontSize = 11.sp,
                                color = TextSubtle,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = CurrencyHelper.formatRupiah(totalAvailable),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = IncomeGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LinearProgressIndicator(
                            progress = { progressPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = AccentBlue,
                            trackColor = DarkBackground
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Kesiapan: $progressPercent%", fontSize = 11.sp, color = TextMuted)
                            Text("Waktu: $yearsLeft tahun lagi", fontSize = 11.sp, color = TextMuted)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0x332563EB),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "🎯 Rekomendasi Menabung:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF93C5FD)
                                )
                                Text(
                                    text = "Sisihkan ${CurrencyHelper.formatRupiah(monthlySavingsNeeded)} per bulan untuk mencapai kebebasan finansial tepat waktu.",
                                    fontSize = 11.sp,
                                    color = TextWhite
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Selesai", color = Color.White)
            }
        }
    )
}

@Composable
fun WalletMiniRow(
    wallet: AccountWallet,
    isBalanceHidden: Boolean = false,
    onClick: () -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkCardSubtle,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                InstitutionLogoBadge(
                    walletName = wallet.name,
                    iconName = wallet.iconName,
                    size = 24.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = wallet.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(wallet.balance),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AssetMiniRow(
    asset: AssetItem,
    isBalanceHidden: Boolean = false,
    onClick: () -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkCardSubtle,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("nilai_bersih_asset_row_${asset.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                AssetLogoBadge(
                    assetType = asset.assetType,
                    assetName = asset.name,
                    platform = asset.platform,
                    iconUri = asset.iconUri,
                    size = 28.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = asset.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (asset.isStock && asset.lotCount > 0) {
                            "${String.format(java.util.Locale.US, "%.0f", asset.lotCount)} Lot • ${asset.platform}"
                        } else {
                            "${asset.assetType} • ${asset.platform}"
                        },
                        fontSize = 10.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(asset.realValue),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                maxLines = 1
            )
        }
    }
}

@Composable
fun InvestmentAssetMiniRow(
    asset: InvestmentAsset,
    isBalanceHidden: Boolean = false,
    onClick: () -> Unit = {}
) {
    val pnlColor = if (asset.isProfit) IncomeGreen else ExpenseRed
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkCardSubtle,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("nilai_bersih_inv_row_${asset.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                AssetLogoBadge(
                    assetType = asset.assetType.displayName,
                    assetName = asset.name,
                    platform = asset.effectivePlatformName,
                    size = 28.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (asset.cleanTicker.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(4.dp), color = AccentBlue.copy(alpha = 0.2f)) {
                                Text(
                                    text = asset.cleanTicker,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentBlue,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = asset.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${asset.assetType.shortLabel} • ${asset.effectivePlatformName}",
                        fontSize = 10.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(asset.currentValue),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    maxLines = 1
                )
                Text(
                    text = "${String.format(java.util.Locale.US, "%+.1f", asset.unrealizedProfitLossPercent)}%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = pnlColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun DebtMiniRow(
    debt: DebtItem,
    isBalanceHidden: Boolean = false,
    onClick: () -> Unit = {}
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkCardSubtle,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                DebtVisualIcon(
                    name = debt.name,
                    categoryIcon = debt.categoryIcon,
                    isBorrowed = debt.type == DebtType.BORROWED,
                    size = 28.dp,
                    institutionLogo = debt.institutionLogo
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = debt.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isBalanceHidden) "-Rp ••••••••" else "-${CurrencyHelper.formatRupiah(debt.totalAmount - debt.paidAmount)}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = ExpenseRed,
                maxLines = 1
            )
        }
    }
}

@Composable
fun WalletGridCard(
    wallet: AccountWallet,
    totalPositiveBalance: Double,
    lastTransaction: Transaction?,
    isBalanceHidden: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shareRatio = if (totalPositiveBalance > 0.0 && wallet.balance > 0.0) {
        (wallet.balance / totalPositiveBalance).toFloat().coerceIn(0f, 1f)
    } else 0f
    val sharePercent = (shareRatio * 100f).roundToInt()
    val groupLabel = normalizeWalletGroupLabel(wallet)
    val accentBarColor = if (isSavingsWallet(wallet)) Color(0xFF06B6D4) else SegmentAccountBlue

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("wallet_card_${wallet.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InstitutionLogoBadge(
                    walletName = wallet.name,
                    iconName = wallet.iconName,
                    size = 34.dp
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Buka detail dompet",
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = wallet.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$groupLabel · IDR",
                fontSize = 10.sp,
                color = TextSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(wallet.balance),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (wallet.balance < 0.0) ExpenseRed else TextWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$sharePercent%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentBarColor
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            LinearProgressIndicator(
                progress = { shareRatio.coerceAtLeast(if (wallet.balance > 0.0) 0.04f else 0f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = accentBarColor,
                trackColor = DarkSurfaceElevated,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))
            Spacer(modifier = Modifier.height(6.dp))

            if (lastTransaction != null) {
                val txPrefix = when (lastTransaction.type) {
                    TransactionType.INCOME -> "+"
                    TransactionType.EXPENSE -> "-"
                    TransactionType.TRANSFER -> if (lastTransaction.toAccountName.equals(wallet.name, ignoreCase = true)) "+" else "-"
                }
                val txColor = when (txPrefix) {
                    "+" -> IncomeGreen
                    else -> ExpenseRed
                }
                val dateShort = "${lastTransaction.dayOfMonth}/${lastTransaction.monthIndex}"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = lastTransaction.category.ifBlank { "Transaksi" },
                        fontSize = 9.5.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isBalanceHidden) "••• · $dateShort" else "$txPrefix${CurrencyHelper.formatCompactRupiah(lastTransaction.amount)} · $dateShort",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = txColor,
                        maxLines = 1
                    )
                }
            } else {
                Text(
                    text = "Belum ada transaksi",
                    fontSize = 9.5.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun WalletListCard(
    wallet: AccountWallet,
    totalPositiveBalance: Double,
    lastTransaction: Transaction?,
    isBalanceHidden: Boolean = false,
    onClick: () -> Unit
) {
    val shareRatio = if (totalPositiveBalance > 0.0 && wallet.balance > 0.0) {
        (wallet.balance / totalPositiveBalance).toFloat().coerceIn(0f, 1f)
    } else 0f
    val sharePercent = (shareRatio * 100f).roundToInt()
    val groupLabel = normalizeWalletGroupLabel(wallet)
    val accentBarColor = if (isSavingsWallet(wallet)) Color(0xFF06B6D4) else SegmentAccountBlue

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("wallet_list_card_${wallet.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                InstitutionLogoBadge(
                    walletName = wallet.name,
                    iconName = wallet.iconName,
                    size = 38.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = wallet.name,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val txHint = if (lastTransaction != null) {
                        val txSign = when {
                            lastTransaction.type == TransactionType.INCOME -> "+"
                            lastTransaction.type == TransactionType.TRANSFER &&
                                lastTransaction.toAccountName.equals(wallet.name, ignoreCase = true) -> "+"
                            else -> "-"
                        }
                        val amtText = if (isBalanceHidden) "•••" else "$txSign${CurrencyHelper.formatCompactRupiah(lastTransaction.amount)}"
                        "$groupLabel · ${lastTransaction.category.ifBlank { "Transaksi" }} $amtText"
                    } else {
                        "$groupLabel · IDR"
                    }
                    Text(
                        text = txHint,
                        fontSize = 10.5.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(wallet.balance),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (wallet.balance < 0.0) ExpenseRed else TextWhite,
                        maxLines = 1
                    )
                    Text(
                        text = "$sharePercent% dari total",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = accentBarColor
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun SortableColumnHeaderRow(
    leftLabel: String,
    middleLabel: String,
    rightLabel: String,
    leftKey: String = "NAME",
    middleKey: String = "BALANCE",
    rightKey: String = "PERCENT",
    activeColumn: String,
    isAscending: Boolean,
    onColumnClick: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SortableHeaderChip(
            label = leftLabel,
            isActive = activeColumn == leftKey,
            isAscending = isAscending,
            onClick = { onColumnClick(leftKey) },
            modifier = Modifier.weight(1.3f),
            alignment = Alignment.CenterStart
        )
        SortableHeaderChip(
            label = middleLabel,
            isActive = activeColumn == middleKey,
            isAscending = isAscending,
            onClick = { onColumnClick(middleKey) },
            modifier = Modifier.weight(1f),
            alignment = Alignment.CenterEnd
        )
        SortableHeaderChip(
            label = rightLabel,
            isActive = activeColumn == rightKey,
            isAscending = isAscending,
            onClick = { onColumnClick(rightKey) },
            modifier = Modifier.weight(0.65f),
            alignment = Alignment.CenterEnd
        )
    }
}

@Composable
private fun SortableHeaderChip(
    label: String,
    isActive: Boolean,
    isAscending: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alignment: Alignment
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        contentAlignment = alignment
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isActive) AccentBlueBright else TextSubtle,
                maxLines = 1
            )
            if (isActive) {
                Spacer(modifier = Modifier.width(3.dp))
                Icon(
                    imageVector = if (isAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = if (isAscending) "Urut naik" else "Urut turun",
                    tint = AccentBlueBright,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
fun DebtGroupSummaryCard(
    title: String,
    count: Int,
    debts: List<DebtItem>,
    accentColor: Color,
    isBalanceHidden: Boolean = false
) {
    val totalInitial = debts.sumOf { it.totalAmount }
    val totalPaid = debts.sumOf { it.paidAmount }
    val totalRemaining = debts.sumOf { it.remainingAmount }
    val paidPercent = if (totalInitial > 0.0) {
        ((totalPaid / totalInitial) * 100.0).roundToInt().coerceIn(0, 100)
    } else 0
    val progressRatio = if (totalInitial > 0.0) (totalPaid / totalInitial).toFloat().coerceIn(0f, 1f) else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_debt_group_${title.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accentColor)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "$title ($count)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = IncomeGreen.copy(alpha = 0.14f),
                    border = BorderStroke(0.6.dp, IncomeGreen.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "$paidPercent% sudah dibayar",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progressRatio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = IncomeGreen,
                trackColor = DarkSurfaceElevated,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sudah dibayar", fontSize = 10.sp, color = TextSubtle)
                    Text(
                        text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(totalPaid),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total", fontSize = 10.sp, color = TextSubtle)
                    Text(
                        text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(totalInitial),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text("Tersisa", fontSize = 10.sp, color = TextSubtle)
                    Text(
                        text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(totalRemaining),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AssetGridRow(
    pair: List<AssetItem>,
    totalAssets: Double,
    selectedPeriod: String = "1M",
    isBalanceHidden: Boolean = false,
    onAssetClick: (AssetItem) -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        pair.forEach { asset ->
            val percent = if (totalAssets > 0) String.format(java.util.Locale.US, "%.1f", (asset.realValue / totalAssets) * 100) else "0"
            val periodPoints = remember(asset, selectedPeriod) {
                ChartDataHelper.generateIndividualAssetTimeframePoints(asset)[selectedPeriod].orEmpty()
            }
            val periodPct = periodPoints.lastOrNull()?.percentChange ?: 0.0
            val displayPct = if (periodPct != 0.0) {
                periodPct
            } else if (asset.isStock && asset.averagePrice > 0.0 && asset.currentPrice > 0.0) {
                asset.calculatedPerformancePercent
            } else 0.0
            val badgeText = "${if (displayPct > 0.05) "+" else ""}${String.format(java.util.Locale.US, "%.1f", displayPct)}% $selectedPeriod"
            val badgeColor = when {
                displayPct > 0.05 -> IncomeGreen
                displayPct < -0.05 -> ExpenseRed
                else -> TextMuted
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onAssetClick(asset) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssetLogoBadge(
                            assetType = asset.assetType,
                            assetName = asset.name,
                            platform = asset.platform,
                            iconUri = asset.iconUri,
                            size = 34.dp
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeColor.copy(alpha = 0.12f),
                            border = BorderStroke(0.8.dp, badgeColor.copy(alpha = 0.35f))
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
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (asset.isStock && asset.lotCount > 0) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = AccentBlue.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "${String.format(java.util.Locale.US, "%.0f", asset.lotCount)} Lot",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentBlue,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Real ${CurrencyHelper.formatRupiah(if (asset.currentPrice > 0) asset.currentPrice else asset.averagePrice)}",
                                fontSize = 9.sp,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(asset.realValue),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun AssetListCard(
    asset: AssetItem,
    totalAssets: Double,
    isBalanceHidden: Boolean = false,
    onAssetClick: (AssetItem) -> Unit = {}
) {
    val percent = if (totalAssets > 0) String.format(java.util.Locale.US, "%.1f", (asset.realValue / totalAssets) * 100) else "0"
    val profile = AssetIconHelper.getAssetProfile(asset.assetType, asset.name, asset.platform)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAssetClick(asset) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                AssetLogoBadge(
                    assetType = asset.assetType,
                    assetName = asset.name,
                    platform = asset.platform,
                    iconUri = asset.iconUri,
                    size = 38.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = asset.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DarkSurfaceElevated,
                            border = BorderStroke(0.8.dp, DarkCardBorder)
                        ) {
                            Text(
                                text = asset.platform,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = asset.assetType,
                            fontSize = 11.sp,
                            color = TextSubtle,
                            fontWeight = FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (asset.isStock && asset.lotCount > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = AccentBlue.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "${String.format(java.util.Locale.US, "%.0f", asset.lotCount)} Lot",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentBlue,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Avg ${CurrencyHelper.formatRupiah(asset.averagePrice)} • Real ${CurrencyHelper.formatRupiah(if (asset.currentPrice > 0) asset.currentPrice else asset.averagePrice)}",
                                fontSize = 9.5.sp,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (asset.dailyPriceChangePercent != 0.0) {
                                Spacer(modifier = Modifier.width(4.dp))
                                val isDayGain = asset.dailyPriceChangePercent >= 0
                                Text(
                                    text = "(${if (isDayGain) "+" else ""}${String.format(java.util.Locale.US, "%.2f", asset.dailyPriceChangePercent)}%)",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDayGain) IncomeGreen else ExpenseRed,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(asset.realValue),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                    if (asset.isStock && asset.lotCount > 0 && asset.averagePrice > 0 && asset.currentPrice > 0) {
                        val gl = asset.unrealizedGainLoss
                        val glPercent = asset.calculatedPerformancePercent
                        val isGain = gl >= 0
                        Text(
                            text = "${if (isGain) "+" else ""}${CurrencyHelper.formatRupiah(gl)} (${String.format(java.util.Locale.US, "%+.1f", glPercent)}%)",
                            fontSize = 10.sp,
                            color = if (isGain) IncomeGreen else ExpenseRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "$percent% dari aset",
                            fontSize = 10.sp,
                            color = profile.primaryColor,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun NetWorthTrendCanvas(
    points: List<Float> = emptyList(),
    subTab: Int,
    trendDirection: Int = 0,
    selectedIndex: Int? = null,
    onPointSelected: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val effectivePoints = if (points.size >= 2) points else listOf(0.4f, 0.45f, 0.5f, 0.55f, 0.65f)

    val tapModifier = if (onPointSelected != null) {
        Modifier.pointerInput(effectivePoints) {
            detectTapGestures { offset ->
                val stepX = size.width / (effectivePoints.size - 1).coerceAtLeast(1)
                val idx = (offset.x / stepX).roundToInt().coerceIn(0, effectivePoints.size - 1)
                onPointSelected(idx)
            }
        }
    } else Modifier

    Canvas(modifier = modifier.then(tapModifier)) {
        val width = size.width
        val height = size.height

        // 1. Warna: netral abu-abu, naik hijau, turun merah
        val color = ChartDataHelper.getTrendColor(trendDirection)

        // Grid garis putus-putus dalam kotak grafik (3x3 Grid)
        with(ChartDataHelper) {
            drawDashedChartGrid(
                horizontalLines = 3,
                verticalLines = 3,
                gridColor = DarkCardBorder.copy(alpha = 0.55f),
                drawFrame = true
            )
        }

        val stepX = width / (effectivePoints.size - 1).coerceAtLeast(1)

        val path = Path()
        val fillPath = Path()
        fillPath.moveTo(0f, height)

        var prevX = 0f
        var prevY = 0f

        effectivePoints.forEachIndexed { i, value ->
            val x = i * stepX
            val y = height - (value * height * 0.78f).coerceAtMost(height * 0.92f).coerceAtLeast(height * 0.08f)
            if (i == 0) {
                path.moveTo(x, y)
                fillPath.lineTo(x, y)
            } else {
                val cx1 = prevX + (x - prevX) / 2f
                path.cubicTo(cx1, prevY, cx1, y, x, y)
                fillPath.cubicTo(cx1, prevY, cx1, y, x, y)
            }
            prevX = x
            prevY = y
        }

        fillPath.lineTo(width, height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0.05f), Color.Transparent),
                startY = 0f,
                endY = height
            )
        )

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw endpoint glowing dot if no specific point is selected
        if (selectedIndex == null && effectivePoints.isNotEmpty()) {
            drawCircle(
                color = color.copy(alpha = 0.35f),
                radius = 6.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(prevX, prevY)
            )
            drawCircle(
                color = color,
                radius = 3.5.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(prevX, prevY)
            )
            drawCircle(
                color = Color.White,
                radius = 1.5.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(prevX, prevY)
            )
        }

        // Draw interactive cursor guide line & glowing point when tapped
        if (selectedIndex != null && selectedIndex in effectivePoints.indices) {
            val selX = selectedIndex * stepX
            val selY = height - (effectivePoints[selectedIndex] * height * 0.78f).coerceAtMost(height * 0.92f).coerceAtLeast(height * 0.08f)

            // Vertical guideline (Tailwind sky blue dash)
            drawLine(
                color = Color(0xFF38BDF8).copy(alpha = 0.7f),
                start = androidx.compose.ui.geometry.Offset(selX, 0f),
                end = androidx.compose.ui.geometry.Offset(selX, height),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
            )

            // Outer halo
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = 0.30f),
                radius = 9.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(selX, selY)
            )
            // Accent circle
            drawCircle(
                color = Color(0xFF38BDF8),
                radius = 5.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(selX, selY)
            )
            // Inner white dot
            drawCircle(
                color = Color.White,
                radius = 2.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(selX, selY)
            )
        }
    }
}

@Composable
fun DebtGridCard(
    debt: DebtItem,
    isBalanceHidden: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val percent = if (debt.totalAmount > 0) ((debt.paidAmount / debt.totalAmount) * 100).toInt() else 0
    val activeSegments = when {
        percent >= 75 -> 4
        percent >= 50 -> 3
        percent >= 25 -> 2
        percent > 0 -> 1
        else -> 0
    }
    val isBorrowed = debt.type == DebtType.BORROWED
    val primaryColor = if (isBorrowed) Color(0xFFFF5722) else IncomeGreen
    val primaryColorLight = if (isBorrowed) Color(0xFFFF6B4A) else Color(0xFF34D399)

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("debt_card_${debt.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DebtVisualIcon(
                    name = debt.name,
                    categoryIcon = debt.categoryIcon,
                    isBorrowed = isBorrowed,
                    size = 38.dp,
                    institutionLogo = debt.institutionLogo
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            for (i in 0 until 4) {
                                val isFilled = i < activeSegments
                                Box(
                                    modifier = Modifier
                                        .width(9.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            if (isFilled) primaryColor
                                            else Color(0xFF243042)
                                        )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$percent% lunas",
                            fontSize = 10.sp,
                            color = if (percent > 0) primaryColorLight else primaryColorLight.copy(alpha = 0.7f),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(debt.remainingAmount),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Tempo: ${debt.dueDate.ifBlank { "Belum diatur" }}",
                fontSize = 11.sp,
                color = TextSubtle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DebtListCard(
    debt: DebtItem,
    isBalanceHidden: Boolean = false,
    onClick: () -> Unit
) {
    val percent = if (debt.totalAmount > 0) ((debt.paidAmount / debt.totalAmount) * 100).roundToInt().coerceIn(0, 100) else 0
    val isBorrowed = debt.type == DebtType.BORROWED
    val badgeColor = if (isBorrowed) Color(0xFFFF6B4A) else IncomeGreen
    val typeLabel = if (isBorrowed) "Dipinjam" else "Dipinjamkan"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("debt_list_card_${debt.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1.25f)
            ) {
                DebtVisualIcon(
                    name = debt.name,
                    categoryIcon = debt.categoryIcon,
                    isBorrowed = isBorrowed,
                    size = 38.dp,
                    institutionLogo = debt.institutionLogo
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = debt.name,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = typeLabel,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                        if (debt.dueDate.isNotBlank()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = debt.dueDate,
                                fontSize = 10.sp,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(0.95f)
            ) {
                Text(
                    text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(debt.remainingAmount),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isBalanceHidden) "Awal: Rp •••" else "Awal: ${CurrencyHelper.formatCompactRupiah(debt.totalAmount)}",
                    fontSize = 9.5.sp,
                    color = TextMuted,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$percent%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (percent > 0) IncomeGreen else TextMuted
                    )
                    LinearProgressIndicator(
                        progress = { (percent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .width(34.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = if (percent > 0) IncomeGreen else DarkCardBorder,
                        trackColor = DarkSurfaceElevated,
                        strokeCap = StrokeCap.Round
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun PayoffPlanDialog(
    debts: List<DebtItem>,
    onDismiss: () -> Unit
) {
    var strategy by remember { mutableStateOf("SNOWBALL") } // "SNOWBALL" or "AVALANCHE"

    val borrowedDebts = debts.filter { it.type == DebtType.BORROWED && it.remainingAmount > 0 }
    val sortedDebts = remember(borrowedDebts, strategy) {
        if (strategy == "SNOWBALL") {
            borrowedDebts.sortedBy { it.remainingAmount }
        } else {
            borrowedDebts.sortedByDescending { it.interestRate }
        }
    }

    val totalRemaining = borrowedDebts.sumOf { it.remainingAmount }
    val totalMonthlyPayment = borrowedDebts.sumOf { it.monthlyPayment }
    val estimatedMonths = if (totalMonthlyPayment > 0) {
        kotlin.math.ceil(totalRemaining / totalMonthlyPayment).toInt()
    } else {
        0
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0x333B82F6),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Payoff Plan",
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "Rencana Strategi Pelunasan Utang",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Strategy Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkSurfaceElevated, RoundedCornerShape(10.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (strategy == "SNOWBALL") AccentBlue else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { strategy = "SNOWBALL" }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Snowball",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (strategy == "SNOWBALL") Color.White else TextMuted
                            )
                            Text(
                                text = "Saldo Terkecil",
                                fontSize = 9.sp,
                                color = if (strategy == "SNOWBALL") Color.White.copy(alpha = 0.8f) else TextSubtle
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (strategy == "AVALANCHE") AccentBlue else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { strategy = "AVALANCHE" }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Avalanche",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (strategy == "AVALANCHE") Color.White else TextMuted
                            )
                            Text(
                                text = "Bunga Tertinggi",
                                fontSize = 9.sp,
                                color = if (strategy == "AVALANCHE") Color.White.copy(alpha = 0.8f) else TextSubtle
                            )
                        }
                    }
                }

                // Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceElevated),
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Total Sisa Utang", fontSize = 10.sp, color = TextSubtle)
                                Text(
                                    CurrencyHelper.formatRupiah(totalRemaining),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFF5722)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Estimasi Lunas", fontSize = 10.sp, color = TextSubtle)
                                Text(
                                    if (estimatedMonths > 0) "$estimatedMonths Bulan" else "Belum diatur",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF60A5FA)
                                )
                            }
                        }
                    }
                }

                // Priority Order List
                Text(
                    text = "Urutan Prioritas Pelunasan:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextWhite
                )

                if (sortedDebts.isEmpty()) {
                    Text(
                        text = "Tidak ada utang aktif yang perlu dilunasi.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sortedDebts.forEachIndexed { idx, debt ->
                            val index = idx + 1
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (index == 1) AccentBlue.copy(alpha = 0.6f) else DarkCardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (index == 1) AccentBlue else DarkCardBorder,
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "#$index",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = debt.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (debt.interestRate > 0) "Bunga: ${debt.interestRate}%/thn" else "Tanpa bunga",
                                                fontSize = 10.sp,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = CurrencyHelper.formatRupiah(debt.remainingAmount),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Tutup", color = Color.White)
            }
        }
    )
}

@Composable
private fun AccountSubTabItem(
    title: String,
    isSelected: Boolean,
    activeColor: Color = AccentBlue,
    tag: String = "",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    val pillBgColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) activeColor.copy(alpha = 0.18f) else Color.Transparent,
        animationSpec = androidx.compose.animation.core.spring(stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow),
        label = "subTabPillBg"
    )

    val contentColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) activeColor else Color(0xFF8E9BAE),
        label = "subTabContentColor"
    )

    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1.0f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessLow
        ),
        label = "subTabScale"
    )

    Box(
        modifier = modifier
            .padding(horizontal = 1.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(pillBgColor)
                .then(
                    if (isSelected) {
                        Modifier.border(
                            width = 1.dp,
                            color = activeColor.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else Modifier
                )
                .padding(vertical = 3.dp, horizontal = 1.dp)
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                contentAlignment = Alignment.Center
            ) {
                icon()
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = title,
                fontSize = 9.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
