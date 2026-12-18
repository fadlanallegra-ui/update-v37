package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetItem
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentAssetType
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
import com.example.util.ThousandsSeparatorVisualTransformation
import com.example.util.formatDoubleToDecimalInput
import com.example.util.parseDecimalPriceInput
import com.example.util.sanitizeDecimalPriceInput
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToLong

@Composable
fun InvestmentCalculatorSheet(
    asset: InvestmentAsset,
    onDismiss: () -> Unit
) {
    InvestmentCalculatorSheet(
        assetName = asset.name,
        ticker = asset.cleanTicker,
        assetType = asset.assetType,
        currentQty = asset.quantity,
        shareMultiplier = asset.shareMultiplier,
        avgBuyPrice = asset.averageBuyPrice,
        currentPrice = asset.currentPrice,
        unitLabel = asset.effectiveUnitLabel,
        currency = asset.currency,
        interestRate = asset.interestRate,
        onDismiss = onDismiss
    )
}

@Composable
fun LegacyAssetCalculatorSheet(
    asset: AssetItem,
    onDismiss: () -> Unit
) {
    val isStock = asset.assetType.equals("Saham", ignoreCase = true) || asset.resolvedTicker.isNotBlank()
    val resolvedType = InvestmentAssetType.fromString(asset.assetType)
    val multiplier = if (isStock && asset.lotCount > 0.0) 100.0 else 1.0
    val qty = if (isStock && asset.lotCount > 0.0) asset.lotCount else 1.0
    val avg = when {
        isStock && asset.averagePrice > 0.0 -> asset.averagePrice
        else -> asset.realValue
    }
    val cur = when {
        isStock && asset.currentPrice > 0.0 -> asset.currentPrice
        isStock && asset.lotCount > 0.0 && asset.realValue > 0.0 -> asset.realValue / (asset.lotCount * 100.0)
        else -> asset.realValue
    }
    InvestmentCalculatorSheet(
        assetName = asset.name,
        ticker = asset.resolvedTicker,
        assetType = resolvedType,
        currentQty = qty,
        shareMultiplier = multiplier,
        avgBuyPrice = avg,
        currentPrice = cur,
        unitLabel = if (isStock && asset.lotCount > 0.0) "Lot" else "Unit",
        currency = asset.currency.ifBlank { "IDR" },
        interestRate = 0.0,
        onDismiss = onDismiss
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestmentCalculatorSheet(
    assetName: String,
    ticker: String,
    assetType: InvestmentAssetType,
    currentQty: Double,
    shareMultiplier: Double,
    avgBuyPrice: Double,
    currentPrice: Double,
    unitLabel: String,
    currency: String = "IDR",
    interestRate: Double = 0.0,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Beli lagi, 1: Target avg, 2: Break-even, 3: Dividen
    val tabs = listOf("Beli lagi", "Target avg", "Break-even", "Dividen")

    val safeMultiplier = shareMultiplier.coerceAtLeast(1.0)
    val currentUnits = (currentQty * safeMultiplier).coerceAtLeast(0.0)
    val safeAvg = avgBuyPrice.coerceAtLeast(0.0)
    val safeCurPrice = currentPrice.takeIf { it > 0.0 } ?: safeAvg
    val oldCapital = currentUnits * safeAvg
    val currentValue = currentUnits * safeCurPrice
    val currentPnl = currentValue - oldCapital
    val currentPnlPct = if (oldCapital > 0.0) (currentPnl / oldCapital) * 100.0 else 0.0
    val currencyPrefix = if (currency.equals("USD", true)) "$ " else "Rp "

    // Tab 0: Beli lagi
    var buyMoreQtyInput by remember { mutableStateOf("") }
    var buyMorePriceDigits by remember(safeCurPrice) {
        mutableStateOf(formatDoubleToDecimalInput(safeCurPrice))
    }

    // Tab 1: Target avg
    var targetAvgDigits by remember {
        mutableStateOf(
            if (safeAvg > 0.0 && safeCurPrice > 0.0 && safeCurPrice < safeAvg) {
                formatDoubleToDecimalInput((safeAvg + safeCurPrice) / 2.0)
            } else {
                formatDoubleToDecimalInput(safeAvg * 0.9)
            }
        )
    }
    var targetBuyPriceDigits by remember(safeCurPrice) {
        mutableStateOf(formatDoubleToDecimalInput(safeCurPrice))
    }

    // Tab 2: Break-even & Profit Simulation
    var sellFeePercentInput by remember(assetType) {
        mutableStateOf(if (assetType == InvestmentAssetType.SAHAM) "0.25" else "0")
    }
    var targetProfitPercentInput by remember { mutableStateOf("15") }

    // Tab 3: Dividen / Kupon
    var dividendModePercent by remember(interestRate) { mutableStateOf(interestRate > 0.0) }
    var dividendValueInput by remember(interestRate) {
        mutableStateOf(if (interestRate > 0.0) interestRate.toString() else "")
    }
    var dividendTaxInput by remember(assetType) {
        mutableStateOf(if (assetType == InvestmentAssetType.SAHAM || assetType == InvestmentAssetType.OBLIGASI) "10" else "0")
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .testTag("sheet_investment_calculator"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(shape = RoundedCornerShape(10.dp), color = AccentBlue.copy(alpha = 0.16f)) {
                        Box(modifier = Modifier.padding(8.dp)) {
                            Icon(Icons.Default.Calculate, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Hitung & Simulasi",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = listOfNotNull(assetName, ticker.takeIf { it.isNotBlank() }).joinToString(" · "),
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("btn_close_calculator")) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup kalkulator", tint = TextMuted)
                }
            }

            // Current Position Summary Strip
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkBackground,
                border = BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Posisi Saat Ini", fontSize = 10.5.sp, color = TextSubtle)
                        Text(
                            text = formatQtyDisplay(currentQty, safeMultiplier, unitLabel),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "Avg ${CurrencyHelper.formatUnitPrice(safeAvg)}",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Harga Skrg", fontSize = 10.5.sp, color = TextSubtle)
                        Text(
                            text = CurrencyHelper.formatUnitPrice(safeCurPrice),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        val pColor = if (currentPnl >= 0.0) IncomeGreen else ExpenseRed
                        val pSign = if (currentPnl >= 0.0) "+" else ""
                        Text(
                            text = "$pSign${CurrencyHelper.formatRupiah(currentPnl)} (${String.format(Locale.US, "%+.2f", currentPnlPct)}%)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = pColor
                        )
                    }
                }
            }

            // 4 Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val selected = selectedTab == index
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (selected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .clickable { selectedTab = index }
                            .testTag("calc_tab_$index")
                    ) {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) TextWhite else TextMuted,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    // BELI LAGI (Average Down / Up Simulator)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = buyMoreQtyInput,
                            onValueChange = { raw -> buyMoreQtyInput = sanitizeDecimalInput(raw) },
                            label = { Text("Tambah ($unitLabel)") },
                            placeholder = { Text("Contoh: 5", color = TextSubtle) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = InvestmentFormFieldColors(),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("calc_buy_more_qty")
                        )
                        OutlinedTextField(
                            value = buyMorePriceDigits,
                            onValueChange = { raw -> buyMorePriceDigits = sanitizeDecimalPriceInput(raw) },
                            label = { Text("Harga Beli") },
                            prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                            visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = InvestmentFormFieldColors(),
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("calc_buy_more_price")
                        )
                    }

                    val addedQty = buyMoreQtyInput.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    val buyPrice = parseDecimalPriceInput(buyMorePriceDigits)
                    val addedUnits = addedQty * safeMultiplier
                    val addedCapital = addedUnits * buyPrice
                    val newTotalQty = currentQty + addedQty
                    val newTotalUnits = currentUnits + addedUnits
                    val newTotalCapital = oldCapital + addedCapital
                    val newAvg = if (newTotalUnits > 0.0) newTotalCapital / newTotalUnits else 0.0
                    val avgDiffPct = if (safeAvg > 0.0 && newAvg > 0.0) ((newAvg - safeAvg) / safeAvg) * 100.0 else 0.0
                    val estPnlAtCur = (newTotalUnits * safeCurPrice) - newTotalCapital
                    val estPnlPctAtCur = if (newTotalCapital > 0.0) (estPnlAtCur / newTotalCapital) * 100.0 else 0.0

                    CalcResultCard(title = "Simulasi Rata-Rata Baru") {
                        CalcMetricRow("Tambahan Modal", CurrencyHelper.formatRupiah(addedCapital))
                        CalcMetricRow("Total Posisi Baru", formatQtyDisplay(newTotalQty, safeMultiplier, unitLabel))
                        CalcMetricRow(
                            "Average Beli Baru",
                            CurrencyHelper.formatUnitPrice(newAvg),
                            valueColor = if (newAvg <= safeAvg) IncomeGreen else TrophyYellow
                        )
                        if (safeAvg > 0.0 && newAvg > 0.0) {
                            CalcMetricRow(
                                "Perubahan Avg",
                                "${String.format(Locale.US, "%+.2f", avgDiffPct)}%",
                                valueColor = if (avgDiffPct <= 0.0) IncomeGreen else TrophyYellow
                            )
                        }
                        CalcMetricRow(
                            "Floating PnL @ Harga Skrg",
                            "${if (estPnlAtCur >= 0.0) "+" else ""}${CurrencyHelper.formatRupiah(estPnlAtCur)} (${String.format(Locale.US, "%+.2f", estPnlPctAtCur)}%)",
                            valueColor = if (estPnlAtCur >= 0.0) IncomeGreen else ExpenseRed
                        )
                    }
                }

                1 -> {
                    // TARGET AVG
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = targetAvgDigits,
                            onValueChange = { raw -> targetAvgDigits = sanitizeDecimalPriceInput(raw) },
                            label = { Text("Target Avg") },
                            prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                            visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = InvestmentFormFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calc_target_avg_price")
                        )
                        OutlinedTextField(
                            value = targetBuyPriceDigits,
                            onValueChange = { raw -> targetBuyPriceDigits = sanitizeDecimalPriceInput(raw) },
                            label = { Text("Harga Beli Skrg") },
                            prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                            visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = InvestmentFormFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calc_target_buy_price")
                        )
                    }

                    val targetAvg = parseDecimalPriceInput(targetAvgDigits)
                    val buyPrice = parseDecimalPriceInput(targetBuyPriceDigits)
                    val validDirection = targetAvg > 0.0 && buyPrice > 0.0 &&
                        ((targetAvg < safeAvg && targetAvg > buyPrice) || (targetAvg > safeAvg && targetAvg < buyPrice))

                    CalcResultCard(title = "Estimasi Kebutuhan Beli") {
                        if (validDirection && abs(targetAvg - buyPrice) > 1e-6) {
                            val rawUnitsNeeded = currentUnits * (safeAvg - targetAvg) / (targetAvg - buyPrice)
                            val qtyNeeded = (rawUnitsNeeded / safeMultiplier).coerceAtLeast(0.0)
                            val roundedQtyNeeded = if (safeMultiplier >= 100.0) ceil(qtyNeeded) else qtyNeeded
                            val actualUnits = roundedQtyNeeded * safeMultiplier
                            val modalNeeded = actualUnits * buyPrice
                            val resultingAvg = (oldCapital + modalNeeded) / (currentUnits + actualUnits).coerceAtLeast(1.0)

                            CalcMetricRow(
                                "Perlu Tambah ($unitLabel)",
                                formatQtyDisplay(roundedQtyNeeded, safeMultiplier, unitLabel),
                                valueColor = AccentBlue
                            )
                            CalcMetricRow("Modal Dibutuhkan", CurrencyHelper.formatRupiah(modalNeeded), valueColor = TextWhite)
                            CalcMetricRow("Total Posisi Akhir", formatQtyDisplay(currentQty + roundedQtyNeeded, safeMultiplier, unitLabel))
                            CalcMetricRow("Avg Akhir Aktual", CurrencyHelper.formatUnitPrice(resultingAvg), valueColor = IncomeGreen)
                        } else {
                            Text(
                                text = "Agar target average tercapai dengan membeli lagi, nilai Target Avg harus berada di antara Harga Avg saat ini (${CurrencyHelper.formatUnitPrice(safeAvg)}) dan Harga Beli (${CurrencyHelper.formatUnitPrice(buyPrice)}).",
                                fontSize = 12.sp,
                                color = TextMuted,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }

                2 -> {
                    // BREAK-EVEN & TARGET PROFIT
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = sellFeePercentInput,
                            onValueChange = { raw -> sellFeePercentInput = sanitizeDecimalInput(raw) },
                            label = { Text("Fee Jual (%)") },
                            suffix = { Text("%", color = TextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = InvestmentFormFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calc_bep_fee")
                        )
                        OutlinedTextField(
                            value = targetProfitPercentInput,
                            onValueChange = { raw -> targetProfitPercentInput = sanitizeDecimalInput(raw) },
                            label = { Text("Target Profit (%)") },
                            suffix = { Text("%", color = TextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = InvestmentFormFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calc_target_profit_pct")
                        )
                    }

                    val feeRate = ((sellFeePercentInput.replace(',', '.').toDoubleOrNull() ?: 0.0).coerceIn(0.0, 25.0)) / 100.0
                    val profitRate = ((targetProfitPercentInput.replace(',', '.').toDoubleOrNull() ?: 0.0).coerceIn(0.0, 500.0)) / 100.0
                    val bepPrice = if (1.0 - feeRate > 0.0) safeAvg / (1.0 - feeRate) else safeAvg
                    val targetPrice = if (1.0 - feeRate > 0.0) (safeAvg * (1.0 + profitRate)) / (1.0 - feeRate) else safeAvg
                    val distancePct = if (bepPrice > 0.0) ((safeCurPrice - bepPrice) / bepPrice) * 100.0 else 0.0
                    val netAtTarget = ((currentUnits * targetPrice) * (1.0 - feeRate)) - oldCapital

                    CalcResultCard(title = "Titik Impas & Target Harga") {
                        CalcMetricRow("Harga Break-Even (BEP)", CurrencyHelper.formatUnitPrice(bepPrice), valueColor = AccentBlue)
                        CalcMetricRow(
                            "Posisi Harga Skrg vs BEP",
                            "${String.format(Locale.US, "%+.2f", distancePct)}% (${if (safeCurPrice >= bepPrice) "Sudah Profit" else "Di bawah BEP"})",
                            valueColor = if (safeCurPrice >= bepPrice) IncomeGreen else ExpenseRed
                        )
                        CalcMetricRow("Harga Target (+${String.format(Locale.US, "%.1f", profitRate * 100)}%)", CurrencyHelper.formatUnitPrice(targetPrice), valueColor = IncomeGreen)
                        CalcMetricRow("Estimasi Cuan Bersih", "+${CurrencyHelper.formatRupiah(netAtTarget.coerceAtLeast(0.0))}", valueColor = IncomeGreen)
                    }
                }

                else -> {
                    // DIVIDEN / KUPON / YIELD
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (!dividendModePercent) AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (!dividendModePercent) AccentBlue else DarkCardBorder),
                            modifier = Modifier.clickable { dividendModePercent = false }
                        ) {
                            Text(
                                text = "Rp / Unit",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!dividendModePercent) TextWhite else TextMuted,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (dividendModePercent) AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (dividendModePercent) AccentBlue else DarkCardBorder),
                            modifier = Modifier.clickable { dividendModePercent = true }
                        ) {
                            Text(
                                text = "Yield / Kupon (%)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (dividendModePercent) TextWhite else TextMuted,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = dividendValueInput,
                            onValueChange = { raw ->
                                dividendValueInput = if (dividendModePercent) sanitizeDecimalInput(raw) else sanitizeDecimalPriceInput(raw)
                            },
                            label = { Text(if (dividendModePercent) "Yield / Kupon (%)" else "Dividen per Unit") },
                            prefix = if (!dividendModePercent) {
                                { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) }
                            } else null,
                            suffix = if (dividendModePercent) {
                                { Text("%", color = TextMuted) }
                            } else null,
                            visualTransformation = if (dividendModePercent) androidx.compose.ui.text.input.VisualTransformation.None else ThousandsSeparatorVisualTransformation('.'),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = InvestmentFormFieldColors(),
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("calc_dividend_value")
                        )
                        OutlinedTextField(
                            value = dividendTaxInput,
                            onValueChange = { raw -> dividendTaxInput = sanitizeDecimalInput(raw) },
                            label = { Text("Pajak (%)") },
                            suffix = { Text("%", color = TextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = InvestmentFormFieldColors(),
                            modifier = Modifier
                                .weight(0.8f)
                                .testTag("calc_dividend_tax")
                        )
                    }

                    val rawDiv = dividendValueInput.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                    val taxRate = ((dividendTaxInput.replace(',', '.').toDoubleOrNull() ?: 0.0).coerceIn(0.0, 50.0)) / 100.0
                    val grossDividend = if (dividendModePercent) currentValue * (rawDiv / 100.0) else currentUnits * rawDiv
                    val taxAmount = grossDividend * taxRate
                    val netDividend = (grossDividend - taxAmount).coerceAtLeast(0.0)
                    val yieldOnCost = if (oldCapital > 0.0) (netDividend / oldCapital) * 100.0 else 0.0

                    CalcResultCard(title = "Estimasi Pendapatan Dividen / Kupon") {
                        CalcMetricRow("Imbal Hasil Bruto", CurrencyHelper.formatRupiah(grossDividend))
                        CalcMetricRow("Potongan Pajak", "-${CurrencyHelper.formatRupiah(taxAmount)}", valueColor = ExpenseRed)
                        CalcMetricRow("Diterima Bersih (Net)", CurrencyHelper.formatRupiah(netDividend), valueColor = IncomeGreen)
                        CalcMetricRow("Yield on Cost (YoC)", "${String.format(Locale.US, "%.2f", yieldOnCost)}%", valueColor = AccentBlue)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun CalcResultCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkBackground,
        border = BorderStroke(1.dp, DarkCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.55f))
            content()
        }
    }
}

@Composable
private fun CalcMetricRow(
    label: String,
    value: String,
    valueColor: Color = TextWhite
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = TextMuted)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

internal fun formatQtyDisplay(qty: Double, shareMultiplier: Double, unitLabel: String): String {
    return when {
        shareMultiplier >= 100.0 -> {
            val lotStr = if (qty % 1.0 == 0.0) qty.toLong().toString() else String.format(Locale.US, "%.2f", qty)
            "$lotStr Lot (${(qty * shareMultiplier).roundToLong()} lbr)"
        }
        unitLabel.equals("gr", ignoreCase = true) || unitLabel.equals("gram", ignoreCase = true) -> {
            val gStr = if (qty % 1.0 == 0.0) qty.toLong().toString() else String.format(Locale.US, "%.3f", qty)
            "$gStr gram"
        }
        else -> {
            val uStr = if (qty % 1.0 == 0.0) qty.toLong().toString() else String.format(Locale.US, "%.4f", qty).trimEnd('0').trimEnd('.')
            "$uStr $unitLabel"
        }
    }
}

private fun sanitizeDecimalInput(raw: String): String {
    var hasDot = false
    val sb = StringBuilder()
    for (ch in raw) {
        when {
            ch.isDigit() -> sb.append(ch)
            (ch == '.' || ch == ',') && !hasDot -> {
                hasDot = true
                sb.append('.')
            }
        }
    }
    return sb.toString().take(12)
}
