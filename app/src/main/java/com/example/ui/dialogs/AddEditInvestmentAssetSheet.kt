package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountWallet
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentAssetType
import com.example.data.model.InvestmentPlatform
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TrophyYellow
import com.example.ui.theme.contrastingContentColor
import com.example.util.CurrencyHelper
import com.example.util.LiveCryptoSearchResult
import com.example.util.LiveGoldPriceResult
import com.example.util.LiveMutualFundProduct
import com.example.util.LiveStockSearchResult
import com.example.util.MarketDataService
import com.example.util.StockMarketRegion
import com.example.util.ThousandsSeparatorVisualTransformation
import com.example.util.TradingViewHelper
import com.example.util.formatDoubleToDecimalInput
import com.example.util.parseDecimalPriceInput
import com.example.util.parseDecimalPriceInputOrNull
import com.example.util.sanitizeDecimalPriceInput
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditInvestmentAssetSheet(
    existingAsset: InvestmentAsset? = null,
    initialAssetType: InvestmentAssetType = existingAsset?.assetType ?: InvestmentAssetType.SAHAM,
    initialPocketName: String = existingAsset?.pocketName ?: "",
    wallets: List<AccountWallet> = emptyList(),
    existingPortfolioAssets: List<InvestmentAsset> = emptyList(),
    onSave: (InvestmentAsset) -> Unit,
    onSaveWithWallet: ((InvestmentAsset, String?, Double) -> Unit)? = null,
    onSaveInvestment: ((InvestmentAsset, String?, Double, Boolean, Boolean) -> Unit)? = null,
    onDismiss: () -> Unit,
    onOpenLegacyAssetDialog: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val isEdit = existingAsset != null

    var name by remember(existingAsset?.id) { mutableStateOf(existingAsset?.name ?: "") }
    var ticker by remember(existingAsset?.id) { mutableStateOf(existingAsset?.ticker ?: "") }
    var selectedType by remember(existingAsset?.id, initialAssetType) {
        mutableStateOf(existingAsset?.assetType ?: initialAssetType)
    }
    var selectedPlatform by remember(existingAsset?.id) {
        mutableStateOf(
            existingAsset?.platform ?: when {
                initialAssetType.isMutualFund -> InvestmentPlatform.BIBIT
                initialAssetType == InvestmentAssetType.CRYPTO || initialAssetType == InvestmentAssetType.EMAS -> InvestmentPlatform.PLUANG
                else -> InvestmentPlatform.STOCKBIT
            }
        )
    }
    var customPlatform by remember(existingAsset?.id) { mutableStateOf(existingAsset?.customPlatform ?: "") }
    var quantityInput by remember(existingAsset?.id) {
        mutableStateOf(
            existingAsset?.quantity?.takeIf { it > 0.0 }?.let { q ->
                if (q % 1.0 == 0.0) q.toLong().toString() else q.toString()
            } ?: ""
        )
    }
    var avgBuyPriceDigits by remember(existingAsset?.id) {
        mutableStateOf(existingAsset?.averageBuyPrice?.takeIf { it > 0.0 }?.let { formatDoubleToDecimalInput(it) } ?: "")
    }
    var currentPriceDigits by remember(existingAsset?.id) {
        mutableStateOf(existingAsset?.currentPrice?.takeIf { it > 0.0 }?.let { formatDoubleToDecimalInput(it) } ?: "")
    }

    // Extended multi-asset & live server states
    var selectedMarket by remember(existingAsset?.id) { mutableStateOf(StockMarketRegion.fromCode(existingAsset?.market)) }
    var stockUnitMode by remember(existingAsset?.id) {
        mutableStateOf(existingAsset?.unitMode?.ifBlank { if (StockMarketRegion.fromCode(existingAsset.market).supportsLotUnit) "LOT" else "LEMBAR" } ?: "LOT")
    }
    var externalProductId by remember(existingAsset?.id) { mutableStateOf(existingAsset?.externalProductId ?: "") }
    var investmentManager by remember(existingAsset?.id) { mutableStateOf(existingAsset?.investmentManager ?: "") }
    var dailyChangePct by remember(existingAsset?.id) { mutableDoubleStateOf(existingAsset?.dailyChangePercent ?: 0.0) }
    var lastSyncedAt by remember(existingAsset?.id) { mutableStateOf(existingAsset?.lastSyncedPriceAt ?: 0L) }
    var notesInput by remember(existingAsset?.id) { mutableStateOf(existingAsset?.notes ?: "") }
    var pocketNameInput by remember(existingAsset?.id, initialPocketName) {
        mutableStateOf(existingAsset?.pocketName ?: initialPocketName)
    }

    // Live Search Results (pre-populated instantly from cached + curated catalogs)
    var stockQuery by remember { mutableStateOf("") }
    var stockResults by remember(selectedMarket) {
        mutableStateOf(MarketDataService.getInstantStocks("", selectedMarket))
    }
    var isSearchingStock by remember { mutableStateOf(false) }
    var isSyncingSelectedStockQuote by remember { mutableStateOf(false) }

    var mfEntryMode by remember { mutableStateOf("SEARCH") } // "SEARCH" vs "MANUAL"
    var mfFilterType by remember { mutableStateOf<InvestmentAssetType?>(null) }
    var mfQuery by remember { mutableStateOf("") }
    var mfResults by remember {
        mutableStateOf(MarketDataService.getInstantMutualFunds("", null))
    }
    var isSearchingMf by remember { mutableStateOf(false) }
    var isSyncingSelectedMfNav by remember { mutableStateOf(false) }
    var mfInputByNominal by remember { mutableStateOf(false) }
    var mfNominalDigits by remember { mutableStateOf("") }

    var goldBrand by remember(existingAsset?.id) { mutableStateOf(existingAsset?.investmentManager?.ifBlank { "Emas Antam" } ?: "Emas Antam") }
    var goldResult by remember { mutableStateOf<LiveGoldPriceResult?>(null) }
    var isFetchingGold by remember { mutableStateOf(false) }
    var goldInputByNominal by remember { mutableStateOf(false) }
    var goldNominalDigits by remember { mutableStateOf("") }

    var cryptoMode by remember { mutableStateOf("MANUAL") } // "MANUAL" vs "ONCHAIN"
    var cryptoQuery by remember { mutableStateOf("") }
    var cryptoResults by remember { mutableStateOf<List<LiveCryptoSearchResult>>(emptyList()) }
    var isSearchingCrypto by remember { mutableStateOf(false) }
    var cryptoPriceBasis by remember { mutableStateOf("PER_COIN") } // "PER_COIN" vs "TOTAL"
    var cryptoCurrency by remember { mutableStateOf("IDR") } // "IDR" vs "USD"
    var onchainChain by remember { mutableStateOf("Solana") }
    var onchainAddress by remember { mutableStateOf("") }

    var interestRateInput by remember(existingAsset?.id) {
        mutableStateOf(existingAsset?.interestRate?.takeIf { it > 0.0 }?.toString() ?: "5.5")
    }
    var selectedTenorMonths by remember { mutableIntStateOf(6) }
    var payoutMode by remember { mutableStateOf("MATURITY") }
    var maturityDateMs by remember(existingAsset?.id) {
        mutableStateOf(
            existingAsset?.maturityDate?.takeIf { it > 0L } ?: Calendar.getInstance().apply { add(Calendar.MONTH, 6) }.timeInMillis
        )
    }

    var selectedWalletName by remember { mutableStateOf<String?>(null) }
    var adminFeeDigits by remember { mutableStateOf("") }
    var adminFeeAsExpense by remember { mutableStateOf(false) }
    var saveSeparately by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Debounced live stock search (instant catalog first, then live server merge)
    LaunchedEffect(selectedType, selectedMarket, stockQuery) {
        if (selectedType == InvestmentAssetType.SAHAM) {
            stockResults = MarketDataService.getInstantStocks(stockQuery, selectedMarket)
            isSearchingStock = true
            delay(250)
            val remote = runCatching { MarketDataService.searchStocks(stockQuery, selectedMarket) }
                .getOrDefault(emptyList())
            if (remote.isNotEmpty()) {
                stockResults = remote
            }
            isSearchingStock = false
        }
    }

    // Debounced live mutual fund search (instant catalog first, then live server merge)
    LaunchedEffect(selectedType, mfEntryMode, mfFilterType, mfQuery) {
        if (selectedType.isMutualFund && mfEntryMode == "SEARCH") {
            mfResults = MarketDataService.getInstantMutualFunds(mfQuery, mfFilterType)
            isSearchingMf = true
            delay(250)
            val remote = runCatching { MarketDataService.searchMutualFunds(mfQuery, mfFilterType) }
                .getOrDefault(emptyList())
            if (remote.isNotEmpty()) {
                mfResults = remote
            }
            isSearchingMf = false
        }
    }

    // Live gold spot fetch
    LaunchedEffect(selectedType) {
        if (selectedType == InvestmentAssetType.EMAS) {
            isFetchingGold = true
            val res = runCatching { MarketDataService.fetchGoldPricePerGramIdr() }.getOrNull()
            goldResult = res
            if (res != null && res.pricePerGramIdr > 0.0 && currentPriceDigits.isBlank()) {
                val formatted = formatDoubleToDecimalInput(res.pricePerGramIdr)
                currentPriceDigits = formatted
                if (avgBuyPriceDigits.isBlank()) avgBuyPriceDigits = formatted
                if (name.isBlank()) name = goldBrand
                lastSyncedAt = System.currentTimeMillis()
            }
            isFetchingGold = false
        }
    }

    // Debounced live crypto search
    LaunchedEffect(selectedType, cryptoMode, cryptoQuery) {
        if (selectedType == InvestmentAssetType.CRYPTO && cryptoMode == "MANUAL") {
            isSearchingCrypto = true
            delay(250)
            cryptoResults = runCatching { MarketDataService.searchCryptoCoins(cryptoQuery) }
                .getOrDefault(emptyList())
            isSearchingCrypto = false
        }
    }

    val rawQty = quantityInput.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val fxFactor = if (selectedType == InvestmentAssetType.CRYPTO && cryptoCurrency == "USD") 16_300.0 else 1.0
    val parsedAvgRaw = parseDecimalPriceInput(avgBuyPriceDigits) * fxFactor
    val parsedCurRaw = if (currentPriceDigits.isNotBlank()) {
        (parseDecimalPriceInputOrNull(currentPriceDigits)?.coerceAtLeast(0.0) ?: 0.0) * fxFactor
    } else parsedAvgRaw

    val effectiveAvgPrice = if (selectedType == InvestmentAssetType.CRYPTO && cryptoPriceBasis == "TOTAL" && rawQty > 0.0) {
        parsedAvgRaw / rawQty
    } else parsedAvgRaw

    val effectiveQty = when {
        selectedType.isMutualFund && mfInputByNominal && parsedCurRaw > 0.0 -> {
            val nom = mfNominalDigits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            if (nom > 0.0) nom / parsedCurRaw else rawQty
        }
        selectedType == InvestmentAssetType.EMAS && goldInputByNominal && parsedCurRaw > 0.0 -> {
            val nom = goldNominalDigits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            if (nom > 0.0) nom / parsedCurRaw else rawQty
        }
        selectedType == InvestmentAssetType.CRYPTO && cryptoMode == "ONCHAIN" -> if (rawQty > 0.0) rawQty else 1.0
        else -> rawQty
    }

    val multiplier = if (selectedType == InvestmentAssetType.SAHAM && stockUnitMode == "LOT") 100.0 else 1.0
    val parsedFeePreview = adminFeeDigits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val feeInCapital = if (adminFeeAsExpense) 0.0 else parsedFeePreview
    val previewCapital = (effectiveQty * multiplier * effectiveAvgPrice) + feeInCapital
    val previewValue = effectiveQty * multiplier * parsedCurRaw
    val previewPnl = previewValue - previewCapital
    val previewPnlPct = if (previewCapital > 0.0) (previewPnl / previewCapital) * 100.0 else 0.0

    val targetPlatformName = if (selectedPlatform == InvestmentPlatform.LAINNYA && customPlatform.isNotBlank()) {
        customPlatform.trim()
    } else selectedPlatform.displayName
    val targetMarketCode = if (selectedType == InvestmentAssetType.SAHAM) selectedMarket.code else "IDX"
    val targetCurrencyCode = if (selectedType == InvestmentAssetType.CRYPTO) cryptoCurrency
        else if (selectedType == InvestmentAssetType.SAHAM) selectedMarket.currency else "IDR"
    val cleanInputTicker = remember(ticker, name, selectedType, targetMarketCode) {
        InvestmentAsset(
            name = name,
            ticker = ticker,
            assetType = selectedType,
            market = targetMarketCode
        ).cleanTicker
    }
    val matchingExistingAsset = remember(
        isEdit,
        existingPortfolioAssets,
        selectedType,
        targetPlatformName,
        targetCurrencyCode,
        cleanInputTicker,
        targetMarketCode,
        name,
        pocketNameInput
    ) {
        if (isEdit || existingPortfolioAssets.isEmpty()) null
        else if (cleanInputTicker.isBlank() && name.isBlank()) null
        else existingPortfolioAssets.firstOrNull { existing ->
            existing.assetType == selectedType &&
                existing.effectivePlatformName.equals(targetPlatformName, ignoreCase = true) &&
                existing.currency.equals(targetCurrencyCode, ignoreCase = true) &&
                existing.pocketName.trim().equals(pocketNameInput.trim(), ignoreCase = true) &&
                if (cleanInputTicker.isNotBlank()) {
                    existing.cleanTicker.equals(cleanInputTicker, ignoreCase = true) &&
                        existing.market.equals(targetMarketCode, ignoreCase = true)
                } else {
                    existing.name.trim().equals(name.trim(), ignoreCase = true)
                }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .testTag("sheet_add_edit_investment")
        ) {
            // Pinned Header & Jenis Aset Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AccentBlue.copy(alpha = 0.18f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.CandlestickChart, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isEdit) "Edit Aset Investasi" else "Catat ${selectedType.compositionGroupLabel}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Saham Global, Reksa Dana NAB Live, Emas, Crypto & Deposito",
                            fontSize = 11.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("btn_close_investment_sheet")) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup form investasi", tint = TextMuted)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 1. Jenis Aset Chip Selector (pinned vertically for instant category switching)
            Text("Jenis Aset", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InvestmentAssetType.entries.forEach { assetType ->
                    val isSelected = selectedType == assetType
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .clickable {
                                selectedType = assetType
                                validationError = null
                                if (assetType == InvestmentAssetType.SAHAM && !selectedMarket.supportsLotUnit) {
                                    stockUnitMode = "LEMBAR"
                                } else if (assetType == InvestmentAssetType.SAHAM) {
                                    stockUnitMode = "LOT"
                                }
                            }
                            .testTag("chip_asset_type_${assetType.name}")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = assetType.displayName,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) TextWhite else TextMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.55f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 10.dp, bottom = 6.dp)
            ) {
                if (!isEdit && onOpenLegacyAssetDialog != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth().clickable { onOpenLegacyAssetDialog() }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Ingin catat properti atau kas fisik lain?", fontSize = 11.5.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Aset Umum", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = AccentBlue)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

            // 2. Category-specific Live Search & Specialized Panels
            when {
                selectedType == InvestmentAssetType.SAHAM -> {
                    LiveStockSearchSection(
                        selectedMarket = selectedMarket,
                        searchQuery = stockQuery,
                        results = stockResults,
                        isLoading = isSearchingStock,
                        selectedTicker = ticker,
                        onSelectMarket = { region ->
                            selectedMarket = region
                            stockUnitMode = if (region.supportsLotUnit) "LOT" else "LEMBAR"
                        },
                        onQueryChange = { stockQuery = it },
                        onSelectStock = { stock ->
                            ticker = stock.ticker
                            name = stock.companyName
                            val previousAvgBlank = avgBuyPriceDigits.isBlank()
                            val initialFormatted = if (stock.idrPrice > 0.0) formatDoubleToDecimalInput(stock.idrPrice) else ""
                            if (initialFormatted.isNotBlank()) {
                                currentPriceDigits = initialFormatted
                                if (previousAvgBlank) avgBuyPriceDigits = initialFormatted
                                dailyChangePct = stock.changePercent
                                if (stock.isLiveFromServer) {
                                    lastSyncedAt = System.currentTimeMillis()
                                }
                            }
                            validationError = null
                            if (!stock.isLiveFromServer || stock.idrPrice <= 0.0) {
                                val pickedTicker = stock.ticker
                                val pickedMarket = selectedMarket.code
                                coroutineScope.launch {
                                    isSyncingSelectedStockQuote = true
                                    val liveQuote = runCatching {
                                        MarketDataService.fetchStockQuote(pickedTicker, pickedMarket)
                                    }.getOrNull()
                                    isSyncingSelectedStockQuote = false
                                    if (liveQuote != null &&
                                        liveQuote.isLiveFromServer &&
                                        liveQuote.idrPrice > 0.0 &&
                                        ticker.equals(pickedTicker, ignoreCase = true)
                                    ) {
                                        val liveFormatted = formatDoubleToDecimalInput(liveQuote.idrPrice)
                                        if (currentPriceDigits == initialFormatted || currentPriceDigits.isBlank()) {
                                            currentPriceDigits = liveFormatted
                                        }
                                        if (previousAvgBlank && (avgBuyPriceDigits == initialFormatted || avgBuyPriceDigits.isBlank())) {
                                            avgBuyPriceDigits = liveFormatted
                                        }
                                        dailyChangePct = liveQuote.changePercent
                                        lastSyncedAt = System.currentTimeMillis()
                                        stockResults = stockResults.map { item ->
                                            if (item.ticker.equals(pickedTicker, ignoreCase = true)) {
                                                item.copy(
                                                    nativePrice = liveQuote.nativePrice,
                                                    idrPrice = liveQuote.idrPrice,
                                                    changePercent = liveQuote.changePercent,
                                                    isLiveFromServer = true
                                                )
                                            } else item
                                        }
                                    }
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                selectedType.isMutualFund -> {
                    SegmentedModeRow(
                        options = listOf("SEARCH" to "Cari produk", "MANUAL" to "Catat manual"),
                        selectedKey = mfEntryMode,
                        onSelect = { mfEntryMode = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (mfEntryMode == "SEARCH") {
                        LiveMutualFundSearchSection(
                            selectedFilterType = mfFilterType,
                            searchQuery = mfQuery,
                            results = mfResults,
                            isLoading = isSearchingMf,
                            selectedProductCode = externalProductId,
                            onSelectFilterType = { mfFilterType = it },
                            onQueryChange = { mfQuery = it },
                            onSelectProduct = { prod ->
                                selectedType = prod.assetType
                                name = prod.name
                                externalProductId = prod.productCode
                                investmentManager = prod.investmentManager
                                ticker = prod.productCode
                                val previousAvgBlank = avgBuyPriceDigits.isBlank()
                                val initialFormatted = if (prod.navPrice > 0.0) formatDoubleToDecimalInput(prod.navPrice) else ""
                                if (initialFormatted.isNotBlank()) {
                                    currentPriceDigits = initialFormatted
                                    if (previousAvgBlank) avgBuyPriceDigits = initialFormatted
                                    if (prod.isLiveFromServer) {
                                        lastSyncedAt = System.currentTimeMillis()
                                    }
                                }
                                validationError = null
                                // Jika produk berasal dari katalog lokal / belum live, sinkronkan NAB terbaru dari Bibit / Pasardana.id
                                if (!prod.isLiveFromServer || prod.navPrice <= 0.0) {
                                    val pickedName = prod.name
                                    val pickedCode = prod.productCode
                                    val pickedId = prod.productId
                                    coroutineScope.launch {
                                        isSyncingSelectedMfNav = true
                                        val liveQuote = runCatching {
                                            MarketDataService.fetchLiveMutualFundQuote(
                                                productName = pickedName,
                                                productCode = pickedCode,
                                                productId = pickedId
                                            )
                                        }.getOrNull()
                                        isSyncingSelectedMfNav = false
                                        if (liveQuote != null &&
                                            liveQuote.isLiveFromServer &&
                                            liveQuote.navPrice > 0.0 &&
                                            name.equals(pickedName, ignoreCase = true)
                                        ) {
                                            val liveFormatted = formatDoubleToDecimalInput(liveQuote.navPrice)
                                            if (currentPriceDigits == initialFormatted || currentPriceDigits.isBlank()) {
                                                currentPriceDigits = liveFormatted
                                            }
                                            if (previousAvgBlank && (avgBuyPriceDigits == initialFormatted || avgBuyPriceDigits.isBlank())) {
                                                avgBuyPriceDigits = liveFormatted
                                            }
                                            if (liveQuote.investmentManager.isNotBlank() && investmentManager.isBlank()) {
                                                investmentManager = liveQuote.investmentManager
                                            }
                                            if (liveQuote.productCode.isNotBlank()) {
                                                externalProductId = liveQuote.productCode
                                                ticker = liveQuote.productCode
                                            }
                                            lastSyncedAt = System.currentTimeMillis()
                                            mfResults = mfResults.map { item ->
                                                if (item.productId == pickedId || item.name.equals(pickedName, ignoreCase = true)) {
                                                    item.copy(
                                                        navPrice = liveQuote.navPrice,
                                                        navDateLabel = liveQuote.navDateLabel,
                                                        isLiveFromServer = true,
                                                        return1YPercent = if (liveQuote.return1YPercent != 0.0) liveQuote.return1YPercent else item.return1YPercent
                                                    )
                                                } else item
                                            }
                                        }
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Kantong Reksa Dana Selector (kelompok multi-produk)
                    val existingPocketCounts = remember(existingPortfolioAssets) {
                        existingPortfolioAssets
                            .filter { !it.isDeleted && it.assetType.isMutualFund && it.pocketName.isNotBlank() }
                            .groupBy { it.pocketName.trim().lowercase(Locale.US) }
                            .mapValues { (_, list) -> list.first().pocketName.trim() to list.size }
                    }
                    val existingPockets = remember(existingPortfolioAssets, pocketNameInput) {
                        val fromPortfolio = existingPortfolioAssets
                            .filter { !it.isDeleted && it.assetType.isMutualFund && it.pocketName.isNotBlank() }
                            .map { it.pocketName.trim() }
                        val suggested = listOf("Tabungan", "Dana Darurat", "Pensiun")
                        (fromPortfolio + suggested)
                            .distinctBy { it.lowercase() }
                    }
                    val trimmedPocket = pocketNameInput.trim()
                    val existingInTargetPocket = remember(existingPortfolioAssets, trimmedPocket) {
                        if (trimmedPocket.isBlank()) emptyList()
                        else existingPortfolioAssets.filter {
                            !it.isDeleted &&
                                it.assetType.isMutualFund &&
                                it.pocketName.trim().equals(trimmedPocket, ignoreCase = true)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Kantong / Portofolio (Opsional)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite
                        )
                        Text(
                            text = "Gabungkan berbagai jenis reksa dana (misal RD Pasar Uang + RD Saham) ke dalam 1 kantong agar PnL-nya terakumulasi.",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val noneSelected = trimmedPocket.isBlank()
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (noneSelected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                                border = BorderStroke(1.dp, if (noneSelected) AccentBlue else DarkCardBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable { pocketNameInput = "" }
                                    .testTag("chip_pocket_NONE")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "Tanpa Kantong",
                                        fontSize = 12.sp,
                                        fontWeight = if (noneSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (noneSelected) TextWhite else TextMuted
                                    )
                                }
                            }
                            existingPockets.forEach { pName ->
                                val isSel = trimmedPocket.equals(pName, ignoreCase = true)
                                val count = existingPocketCounts[pName.lowercase(Locale.US)]?.second ?: 0
                                val label = if (count > 0) "$pName ($count)" else pName
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSel) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                                    border = BorderStroke(1.dp, if (isSel) AccentBlue else DarkCardBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable { pocketNameInput = if (isSel) "" else pName }
                                        .testTag("chip_pocket_${pName.replace(" ", "_")}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSel) TextWhite else TextMuted
                                        )
                                    }
                                }
                            }
                        }
                        OutlinedTextField(
                            value = pocketNameInput,
                            onValueChange = { pocketNameInput = it.take(60) },
                            label = { Text("Nama Kantong (Opsional)") },
                            placeholder = { Text("Contoh: Tabungan, Dana Darurat", color = TextSubtle) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = InvestmentFormFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_investment_pocket_name")
                        )

                        if (trimmedPocket.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AccentBlue.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                    Text(
                                        text = if (existingInTargetPocket.isNotEmpty()) {
                                            "Kantong \"$trimmedPocket\" · ${existingInTargetPocket.size} produk (${existingInTargetPocket.map { it.assetType.shortLabel }.distinct().joinToString(", ")})"
                                        } else {
                                            "Kantong baru: \"$trimmedPocket\""
                                        },
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentBlue
                                    )
                                    Text(
                                        text = "Produk ini akan digabungkan dalam kantong \"$trimmedPocket\" dan nilai serta PnL-nya otomatis diakumulasi.",
                                        fontSize = 10.5.sp,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                selectedType == InvestmentAssetType.EMAS -> {
                    GoldLiveBannerAndBrands(
                        selectedBrand = goldBrand,
                        goldPrice = goldResult,
                        isFetchingGold = isFetchingGold,
                        onSelectBrand = { brand ->
                            goldBrand = brand
                            investmentManager = brand
                            if (name.isBlank() || name.startsWith("Emas ") || name == "Pegadaian" || name == "Lainnya") {
                                name = brand
                            }
                        },
                        onRefreshGoldPrice = {
                            coroutineScope.launch {
                                isFetchingGold = true
                                goldResult = runCatching { MarketDataService.fetchGoldPricePerGramIdr() }.getOrNull()
                                isFetchingGold = false
                            }
                        },
                        onApplyGoldPrice = { price ->
                            val formatted = formatDoubleToDecimalInput(price)
                            currentPriceDigits = formatted
                            if (avgBuyPriceDigits.isBlank()) avgBuyPriceDigits = formatted
                            lastSyncedAt = System.currentTimeMillis()
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                selectedType == InvestmentAssetType.CRYPTO -> {
                    SegmentedModeRow(
                        options = listOf("MANUAL" to "Catat koin manual", "ONCHAIN" to "Pantau wallet onchain"),
                        selectedKey = cryptoMode,
                        onSelect = { cryptoMode = it }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (cryptoMode == "MANUAL") {
                        LiveCryptoSearchSection(
                            searchQuery = cryptoQuery,
                            results = cryptoResults,
                            isLoading = isSearchingCrypto,
                            selectedSymbol = ticker,
                            onQueryChange = { cryptoQuery = it },
                            onSelectCoin = { coin ->
                                ticker = coin.symbol.uppercase()
                                name = coin.name
                                externalProductId = coin.coinId
                                dailyChangePct = coin.change24hPercent
                                lastSyncedAt = System.currentTimeMillis()
                                val rawCoinPrice = if (cryptoCurrency == "USD" && coin.usdPrice > 0.0) {
                                    coin.usdPrice
                                } else {
                                    coin.idrPrice
                                }
                                if (rawCoinPrice > 0.0) {
                                    val priceVal = formatDoubleToDecimalInput(rawCoinPrice)
                                    currentPriceDigits = priceVal
                                    if (avgBuyPriceDigits.isBlank()) avgBuyPriceDigits = priceVal
                                }
                                validationError = null
                            }
                        )
                    } else {
                        OnchainWalletWatchSection(
                            selectedChain = onchainChain,
                            walletAddress = onchainAddress,
                            onSelectChain = { chain ->
                                onchainChain = chain
                                if (name.isBlank()) name = "Wallet $chain"
                            },
                            onAddressChange = { addr ->
                                onchainAddress = addr
                                externalProductId = addr
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                selectedType == InvestmentAssetType.DEPOSITO || selectedType == InvestmentAssetType.OBLIGASI -> {
                    DepositoObligasiSection(
                        selectedType = selectedType,
                        onSelectFixedIncomeType = { selectedType = it },
                        interestRateInput = interestRateInput,
                        onInterestRateChange = { interestRateInput = it },
                        selectedTenorMonths = selectedTenorMonths,
                        onSelectTenorMonths = { months ->
                            selectedTenorMonths = months
                            maturityDateMs = Calendar.getInstance().apply { add(Calendar.MONTH, months) }.timeInMillis
                        },
                        payoutMode = payoutMode,
                        onSelectPayoutMode = { payoutMode = it },
                        maturityDateMs = maturityDateMs,
                        principalCapital = previewCapital
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // 3. Nama Aset & Ticker
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    validationError = null
                },
                label = { Text("Nama Aset") },
                placeholder = {
                    Text(
                        when (selectedType) {
                            InvestmentAssetType.SAHAM -> "Contoh: Bank Central Asia Tbk"
                            InvestmentAssetType.EMAS -> "Contoh: Emas Antam 24K"
                            InvestmentAssetType.CRYPTO -> "Contoh: Bitcoin (BTC)"
                            InvestmentAssetType.DEPOSITO -> "Contoh: Deposito Blu / SeaBank"
                            InvestmentAssetType.OBLIGASI -> "Contoh: ORI025 / SBN Ritel"
                            else -> "Contoh: Sucorinvest Equity Fund"
                        },
                        color = TextSubtle
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = InvestmentFormFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("input_investment_name")
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedType == InvestmentAssetType.SAHAM || selectedType == InvestmentAssetType.CRYPTO) {
                OutlinedTextField(
                    value = ticker,
                    onValueChange = { raw ->
                        ticker = raw.uppercase().filter { it.isLetterOrDigit() || it == ':' }.take(12)
                        validationError = null
                    },
                    label = {
                        Text(if (selectedType == InvestmentAssetType.CRYPTO) "Kode Koin (contoh: BTC, ETH)" else "Kode Ticker Saham ${selectedMarket.code}")
                    },
                    placeholder = { Text(if (selectedType == InvestmentAssetType.CRYPTO) "Contoh: BTC, ETH, SOL" else "Contoh: BBCA, BBRI, AAPL", color = TextSubtle) },
                    supportingText = {
                        val previewSym = if (ticker.isNotBlank()) {
                            if (selectedType == InvestmentAssetType.CRYPTO) "BINANCE:${ticker.uppercase()}USDT"
                            else when (selectedMarket) {
                                StockMarketRegion.US -> "NASDAQ:${ticker.uppercase()}"
                                StockMarketRegion.MY -> "MYX:${ticker.uppercase()}"
                                StockMarketRegion.PH -> "PSE:${ticker.uppercase()}"
                                StockMarketRegion.IDX -> TradingViewHelper.formatIdxStockSymbol(ticker)
                            }
                        } else "Terhubung dengan grafik live TradingView"
                        Text(previewSym, color = AccentBlue, fontSize = 11.sp)
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_investment_ticker")
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 4. Platform Selector
            Text("Platform / Sekuritas", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InvestmentPlatform.entries.forEach { platform ->
                    val isSelected = selectedPlatform == platform
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .clickable {
                                selectedPlatform = platform
                                validationError = null
                            }
                            .testTag("chip_platform_${platform.name}")
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(platform.displayName, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected) TextWhite else TextMuted)
                        }
                    }
                }
            }

            if (selectedPlatform == InvestmentPlatform.LAINNYA) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = customPlatform,
                    onValueChange = {
                        customPlatform = it
                        validationError = null
                    },
                    label = { Text("Nama Platform Lainnya") },
                    placeholder = { Text("Contoh: Mirae Asset, Tokocrypto, Treasury", color = TextSubtle) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_custom_platform")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5. Quantity & Unit Mode Toggles (Lot vs Lembar, Unit vs Nominal, Gram vs Nominal)
            if (selectedType == InvestmentAssetType.SAHAM && selectedMarket.supportsLotUnit) {
                SegmentedModeRow(
                    options = listOf("LOT" to "Satuan Lot (100 lbr)", "LEMBAR" to "Satuan Lembar"),
                    selectedKey = stockUnitMode,
                    onSelect = { stockUnitMode = it }
                )
                Spacer(modifier = Modifier.height(10.dp))
            } else if (selectedType.isMutualFund) {
                SegmentedModeRow(
                    options = listOf("UNIT" to "Input Unit", "NOMINAL" to "Input Nominal (Rp)"),
                    selectedKey = if (mfInputByNominal) "NOMINAL" else "UNIT",
                    onSelect = { mfInputByNominal = (it == "NOMINAL") }
                )
                Spacer(modifier = Modifier.height(10.dp))
            } else if (selectedType == InvestmentAssetType.EMAS) {
                SegmentedModeRow(
                    options = listOf("GRAM" to "Input Gram", "NOMINAL" to "Input Nominal (Rp)"),
                    selectedKey = if (goldInputByNominal) "NOMINAL" else "GRAM",
                    onSelect = { goldInputByNominal = (it == "NOMINAL") }
                )
                Spacer(modifier = Modifier.height(10.dp))
            } else if (selectedType == InvestmentAssetType.CRYPTO && cryptoMode == "MANUAL") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, DarkCardBorder),
                        modifier = Modifier.weight(1f).clickable {
                            cryptoPriceBasis = if (cryptoPriceBasis == "PER_COIN") "TOTAL" else "PER_COIN"
                        }
                    ) {
                        Text(
                            text = if (cryptoPriceBasis == "PER_COIN") "Basis: Harga Per Koin" else "Basis: Total Modal",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AccentBlue.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, AccentBlue),
                        modifier = Modifier.clickable {
                            cryptoCurrency = if (cryptoCurrency == "IDR") "USD" else "IDR"
                        }
                    ) {
                        Text(
                            text = "Mata Uang: ${if (cryptoCurrency == "USD") "US$" else "Rp"}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentBlue,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            if ((selectedType.isMutualFund && mfInputByNominal) || (selectedType == InvestmentAssetType.EMAS && goldInputByNominal)) {
                val nomValue = if (selectedType.isMutualFund) mfNominalDigits else goldNominalDigits
                OutlinedTextField(
                    value = nomValue,
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() }.take(14)
                        if (selectedType.isMutualFund) mfNominalDigits = clean else goldNominalDigits = clean
                        validationError = null
                    },
                    label = { Text("Total Nominal Investasi") },
                    prefix = { Text("Rp ", color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    supportingText = if (effectiveQty > 0.0) {
                        {
                            val unitLbl = if (selectedType == InvestmentAssetType.EMAS) "gr" else "unit"
                            Text("Estimasi jumlah: ${String.format(Locale.US, "%.4f", effectiveQty)} $unitLbl", color = IncomeGreen, fontSize = 11.sp)
                        }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_investment_quantity")
                )
            } else {
                val quantityLabel = when (selectedType) {
                    InvestmentAssetType.SAHAM -> if (stockUnitMode == "LOT") "Jumlah Lot (1 Lot = 100 lembar)" else "Jumlah Lembar"
                    InvestmentAssetType.EMAS -> "Jumlah Berat (Gram)"
                    InvestmentAssetType.CRYPTO -> "Jumlah Koin"
                    else -> "Jumlah Unit"
                }
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = { raw ->
                        quantityInput = raw.filter { it.isDigit() || it == '.' || it == ',' }
                        validationError = null
                    },
                    label = { Text(quantityLabel) },
                    placeholder = { Text(if (selectedType == InvestmentAssetType.SAHAM) "Contoh: 10" else "Contoh: 1500", color = TextSubtle) },
                    supportingText = if (selectedType == InvestmentAssetType.SAHAM && stockUnitMode == "LOT" && rawQty > 0.0) {
                        { Text("Setara dengan ${(rawQty * 100.0).roundToLong()} lembar saham", fontSize = 11.sp, color = TextMuted) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_investment_quantity")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 6. Buy Price & Current Price
            val currencyPrefix = if (selectedType == InvestmentAssetType.CRYPTO && cryptoCurrency == "USD") "$ " else "Rp "
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = avgBuyPriceDigits,
                    onValueChange = { raw ->
                        avgBuyPriceDigits = sanitizeDecimalPriceInput(raw)
                        validationError = null
                    },
                    label = {
                        Text(
                            when {
                                selectedType == InvestmentAssetType.SAHAM -> "Harga Beli / Lbr"
                                selectedType == InvestmentAssetType.EMAS -> "Harga Beli / gr"
                                selectedType == InvestmentAssetType.CRYPTO && cryptoPriceBasis == "TOTAL" -> "Total Beli"
                                selectedType == InvestmentAssetType.CRYPTO -> "Harga Beli / Koin"
                                selectedType == InvestmentAssetType.DEPOSITO -> "Pokok / Unit"
                                else -> "Harga Beli / Unit"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    placeholder = { Text("0", color = TextSubtle) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.weight(1f).testTag("input_investment_avg_price")
                )

                OutlinedTextField(
                    value = currentPriceDigits,
                    onValueChange = { raw ->
                        currentPriceDigits = sanitizeDecimalPriceInput(raw)
                        validationError = null
                    },
                    label = { Text("Harga Terkini", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    placeholder = { Text("Sama beli", color = TextSubtle) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.weight(1f).testTag("input_investment_current_price")
                )
            }

            if (selectedType.isMutualFund && isSyncingSelectedMfNav) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Menyinkronkan NAB terbaru dari server Pasardana.id...",
                    fontSize = 11.sp,
                    color = AccentBlue,
                    fontWeight = FontWeight.Medium
                )
            } else if (selectedType == InvestmentAssetType.SAHAM && isSyncingSelectedStockQuote) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Menyinkronkan harga saham live dari server...",
                    fontSize = 11.sp,
                    color = AccentBlue,
                    fontWeight = FontWeight.Medium
                )
            }

            if (!isEdit) {
                Spacer(modifier = Modifier.height(14.dp))
                InvestmentWalletDeductSection(
                    wallets = wallets,
                    selectedWalletName = selectedWalletName,
                    adminFeeDigits = adminFeeDigits,
                    onSelectWallet = { selectedWalletName = it },
                    onAdminFeeChange = { adminFeeDigits = it },
                    adminFeeAsExpense = adminFeeAsExpense,
                    onAdminFeeAsExpenseChange = { adminFeeAsExpense = it }
                )
            }

            // "UDAH PUNYA" Duplicate Detection & Weighted-Average Banner
            if (!isEdit && matchingExistingAsset != null) {
                Spacer(modifier = Modifier.height(14.dp))
                val oldUnits = matchingExistingAsset.totalUnitsOrShares
                val newUnitsAdded = effectiveQty * multiplier
                val mergedUnits = oldUnits + newUnitsAdded
                val mergedCapital = matchingExistingAsset.investedCapital + previewCapital
                val mergedAvg = if (mergedUnits > 0.0) mergedCapital / mergedUnits else matchingExistingAsset.averageBuyPrice
                val mergedQty = matchingExistingAsset.quantity + (if (matchingExistingAsset.shareMultiplier > 0.0) newUnitsAdded / matchingExistingAsset.shareMultiplier else effectiveQty)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = IncomeGreenSoft.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().testTag("banner_duplicate_asset_udah_punya")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(shape = RoundedCornerShape(6.dp), color = IncomeGreen) {
                                Text(
                                    text = "UDAH PUNYA",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DarkBackground,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "${matchingExistingAsset.name} sudah ada di ${matchingExistingAsset.effectivePlatformName}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!saveSeparately && effectiveQty > 0.0 && effectiveAvgPrice > 0.0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Posisi Saat Ini", fontSize = 10.sp, color = TextMuted)
                                    Text(
                                        text = formatQtyDisplay(matchingExistingAsset.quantity, matchingExistingAsset.shareMultiplier, matchingExistingAsset.effectiveUnitLabel),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite
                                    )
                                    Text("Avg ${CurrencyHelper.formatUnitPrice(matchingExistingAsset.averageBuyPrice)}", fontSize = 10.5.sp, color = TextMuted)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Setelah Digabung", fontSize = 10.sp, color = TextMuted)
                                    Text(
                                        text = formatQtyDisplay(mergedQty, matchingExistingAsset.shareMultiplier, matchingExistingAsset.effectiveUnitLabel),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentBlue
                                    )
                                    Text(
                                        text = "Avg baru ${CurrencyHelper.formatUnitPrice(mergedAvg)}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (mergedAvg <= matchingExistingAsset.averageBuyPrice) IncomeGreen else TrophyYellow
                                    )
                                }
                            }
                        } else if (!saveSeparately) {
                            Text(
                                text = "Pembelian baru otomatis digabung ke posisi yang sudah ada dengan harga rata-rata tertimbang.",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { saveSeparately = !saveSeparately }
                                .testTag("checkbox_save_separately"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = saveSeparately,
                                onCheckedChange = { saveSeparately = it },
                                colors = CheckboxDefaults.colors(checkedColor = AccentBlue, uncheckedColor = TextMuted)
                            )
                            Text(
                                text = "Simpan terpisah aja",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextWhite
                            )
                        }
                    }
                }
            }

            if (effectiveQty > 0.0 && effectiveAvgPrice > 0.0) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkBackground,
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Pratinjau Valuasi Posisi", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Total Modal", fontSize = 10.5.sp, color = TextSubtle)
                                Text(CurrencyHelper.formatRupiah(previewCapital), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Nilai Saat Ini", fontSize = 10.5.sp, color = TextSubtle)
                                Text(CurrencyHelper.formatRupiah(previewValue), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Estimasi Profit / Loss", fontSize = 11.sp, color = TextMuted)
                            val pnlColor = if (previewPnl >= 0.0) IncomeGreen else ExpenseRed
                            val sign = if (previewPnl >= 0.0) "+" else ""
                            Text(
                                text = "$sign${CurrencyHelper.formatRupiah(previewPnl)} (${String.format(Locale.US, "%+.2f", previewPnlPct)}%)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = pnlColor
                            )
                        }
                    }
                }
            }

            if (validationError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(validationError ?: "", fontSize = 12.sp, color = ExpenseRed, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Batal", color = TextMuted, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val cleanedTicker = ticker.trim().uppercase().removePrefix("IDX:").removeSuffix(".JK")
                        when {
                            trimmedName.isBlank() && cleanedTicker.isBlank() -> {
                                validationError = "Nama aset atau kode ticker harus diisi."
                                return@Button
                            }
                            selectedType == InvestmentAssetType.SAHAM && cleanedTicker.isBlank() -> {
                                validationError = "Masukkan kode ticker saham (contoh: BBCA, AAPL)."
                                return@Button
                            }
                            selectedPlatform == InvestmentPlatform.LAINNYA && customPlatform.isBlank() -> {
                                validationError = "Masukkan nama platform investasi."
                                return@Button
                            }
                            effectiveQty <= 0.0 -> {
                                validationError = "Jumlah kepemilikan harus lebih dari 0."
                                return@Button
                            }
                            effectiveAvgPrice <= 0.0 && !(selectedType == InvestmentAssetType.CRYPTO && cryptoMode == "ONCHAIN") -> {
                                validationError = "Harga beli rata-rata harus lebih dari 0."
                                return@Button
                            }
                        }

                        val now = System.currentTimeMillis()
                        val resolvedAvg = effectiveAvgPrice.coerceAtLeast(0.0)
                        val resolvedCur = if (currentPriceDigits.isNotBlank()) parsedCurRaw else resolvedAvg
                        val savedAsset = InvestmentAsset(
                            id = existingAsset?.id ?: UUID.randomUUID().toString(),
                            name = trimmedName.ifBlank { cleanedTicker },
                            ticker = when (selectedType) {
                                InvestmentAssetType.EMAS -> cleanedTicker.ifBlank { "XAU" }
                                else -> cleanedTicker
                            },
                            assetType = selectedType,
                            platform = selectedPlatform,
                            customPlatform = if (selectedPlatform == InvestmentPlatform.LAINNYA) customPlatform.trim() else null,
                            quantity = effectiveQty,
                            averageBuyPrice = resolvedAvg,
                            currentPrice = resolvedCur,
                            purchaseDate = existingAsset?.purchaseDate ?: now,
                            updatedAt = now,
                            isDeleted = false,
                            market = if (selectedType == InvestmentAssetType.SAHAM) selectedMarket.code else existingAsset?.market ?: "IDX",
                            currency = if (selectedType == InvestmentAssetType.CRYPTO) cryptoCurrency else if (selectedType == InvestmentAssetType.SAHAM) selectedMarket.currency else "IDR",
                            unitMode = when {
                                selectedType == InvestmentAssetType.SAHAM -> stockUnitMode
                                selectedType == InvestmentAssetType.EMAS -> "GRAM"
                                selectedType == InvestmentAssetType.CRYPTO -> "COIN"
                                else -> existingAsset?.unitMode ?: ""
                            },
                            externalProductId = externalProductId.ifBlank { existingAsset?.externalProductId ?: "" },
                            investmentManager = when {
                                selectedType == InvestmentAssetType.EMAS -> goldBrand
                                else -> investmentManager.ifBlank { existingAsset?.investmentManager ?: "" }
                            },
                            interestRate = if (selectedType == InvestmentAssetType.DEPOSITO || selectedType == InvestmentAssetType.OBLIGASI) {
                                interestRateInput.replace(",", ".").toDoubleOrNull() ?: 0.0
                            } else 0.0,
                            maturityDate = if (selectedType == InvestmentAssetType.DEPOSITO || selectedType == InvestmentAssetType.OBLIGASI) maturityDateMs else 0L,
                            dailyChangePercent = dailyChangePct,
                            lastSyncedPriceAt = if (lastSyncedAt > 0L) lastSyncedAt else now,
                            isAutoLivePrice = true,
                            notes = if (cryptoMode == "ONCHAIN" && onchainAddress.isNotBlank()) "Onchain $onchainChain: $onchainAddress" else notesInput,
                            pocketName = if (selectedType.isMutualFund) pocketNameInput.trim() else ""
                        )
                        val parsedFee = adminFeeDigits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        when {
                            onSaveInvestment != null -> {
                                onSaveInvestment(
                                    savedAsset,
                                    selectedWalletName,
                                    parsedFee,
                                    adminFeeAsExpense,
                                    !saveSeparately
                                )
                            }
                            onSaveWithWallet != null -> {
                                onSaveWithWallet(savedAsset, selectedWalletName, parsedFee)
                            }
                            else -> {
                                onSave(savedAsset)
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentBlue,
                        contentColor = contrastingContentColor(AccentBlue)
                    ),
                    modifier = Modifier.weight(1.6f).height(48.dp).testTag("btn_save_investment_asset")
                ) {
                    val ctaText = when {
                        isEdit -> "Simpan Perubahan"
                        matchingExistingAsset != null && !saveSeparately -> "Gabung & Simpan"
                        else -> "Simpan Investasi"
                    }
                    Text(ctaText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            }
        }
    }
}
