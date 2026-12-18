package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetItem
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentAssetType
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.IncomeGreenSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite
import com.example.ui.theme.TrophyYellow
import com.example.util.CurrencyHelper
import com.example.util.MarketDataService
import com.example.util.ThousandsSeparatorVisualTransformation
import com.example.util.TradingViewHelper
import com.example.util.formatDoubleToDecimalInput
import com.example.util.parseDecimalPriceInput
import com.example.util.parseDecimalPriceInputOrNull
import com.example.util.sanitizeDecimalPriceInput

data class AssetTransferMeta(
    val assetId: String,
    val isInvestment: Boolean,
    val isStock: Boolean,
    val isIdxLotStock: Boolean,
    val baseUnitLabel: String,
    val priceUnitLabel: String,
    val shareMultiplier: Double,
    val existingQuantity: Double,
    val existingAvgBuyPrice: Double,
    val existingCurrentPrice: Double,
    val existingInvestedCapital: Double,
    val currency: String,
    val investmentAsset: InvestmentAsset? = null,
    val legacyAsset: AssetItem? = null
)

fun resolveAssetTransferMeta(
    assetId: String?,
    investmentAssets: List<InvestmentAsset>,
    legacyAssets: List<AssetItem>
): AssetTransferMeta? {
    if (assetId.isNullOrBlank()) return null
    val inv = investmentAssets.firstOrNull { it.id == assetId }
    if (inv != null) {
        val isIdx = inv.isStock && inv.shareMultiplier >= 100.0
        val defaultPrice = inv.currentPrice.takeIf { it > 0.0 } ?: inv.averageBuyPrice
        return AssetTransferMeta(
            assetId = inv.id,
            isInvestment = true,
            isStock = inv.isStock,
            isIdxLotStock = isIdx,
            baseUnitLabel = inv.effectiveUnitLabel,
            priceUnitLabel = if (inv.isStock) "Lbr" else inv.effectiveUnitLabel,
            shareMultiplier = inv.shareMultiplier.coerceAtLeast(1.0),
            existingQuantity = inv.quantity,
            existingAvgBuyPrice = inv.averageBuyPrice,
            existingCurrentPrice = defaultPrice,
            existingInvestedCapital = inv.investedCapital,
            currency = inv.currency,
            investmentAsset = inv
        )
    }

    val legacy = legacyAssets.firstOrNull { it.id == assetId } ?: return null
    val isIdx = legacy.isStock
    val unitLabel = when {
        legacy.isStock -> "Lot"
        legacy.assetType.contains("Emas", ignoreCase = true) -> "gr"
        legacy.assetType.contains("Kripto", ignoreCase = true) || legacy.assetType.contains("Crypto", ignoreCase = true) -> "Koin"
        else -> "Unit"
    }
    val defaultPrice = legacy.currentPrice.takeIf { it > 0.0 }
        ?: legacy.averagePrice.takeIf { it > 0.0 }
        ?: 0.0
    return AssetTransferMeta(
        assetId = legacy.id,
        isInvestment = false,
        isStock = legacy.isStock,
        isIdxLotStock = isIdx,
        baseUnitLabel = unitLabel,
        priceUnitLabel = if (legacy.isStock) "Lbr" else unitLabel,
        shareMultiplier = if (legacy.isStock) 100.0 else 1.0,
        existingQuantity = legacy.lotCount,
        existingAvgBuyPrice = legacy.averagePrice,
        existingCurrentPrice = defaultPrice,
        existingInvestedCapital = legacy.costBasis,
        currency = legacy.currency.ifBlank { "IDR" },
        legacyAsset = legacy
    )
}

suspend fun fetchLivePriceForTransferAsset(meta: AssetTransferMeta): Double? {
    val inv = meta.investmentAsset
    if (inv != null) {
        val updated = MarketDataService.refreshAllInvestmentPrices(
            listOf(inv.copy(isAutoLivePrice = true, isDeleted = false))
        )
        val live = updated[inv.id]?.newPriceIdr
        if (live != null && live > 0.0) return live
        if (inv.assetType == InvestmentAssetType.SAHAM && inv.cleanTicker.isNotBlank()) {
            val quote = TradingViewHelper.fetchSingleQuote(inv.cleanTicker)
            if (quote != null && quote.closePrice > 0.0) return quote.closePrice
        }
        return null
    }
    val legacy = meta.legacyAsset ?: return null
    if (legacy.isStock || legacy.tickerSymbol.isNotBlank()) {
        val quote = TradingViewHelper.fetchSingleQuote(legacy.resolvedTicker)
        if (quote != null && quote.closePrice > 0.0) return quote.closePrice
    } else if (legacy.assetType.contains("Emas", ignoreCase = true)) {
        val gold = MarketDataService.fetchGoldPricePerGramIdr()
        if (gold.isLiveFromServer && gold.pricePerGramIdr > 0.0) return gold.pricePerGramIdr
    }
    return null
}

@Composable
fun AssetTransferPositionFields(
    meta: AssetTransferMeta?,
    unitMode: String,
    qtyInput: String,
    buyPriceDigits: String,
    currentPriceDigits: String,
    transferFee: Double,
    isRefreshingLive: Boolean,
    isLivePriceSynced: Boolean,
    onUnitModeChange: (String) -> Unit,
    onQtyChange: (String) -> Unit,
    onBuyPriceChange: (String) -> Unit,
    onCurrentPriceChange: (String) -> Unit,
    onRefreshLiveClick: () -> Unit
) {
    if (meta == null) return

    val activeMultiplier = when {
        meta.isIdxLotStock && unitMode == "LEMBAR" -> 1.0
        meta.isIdxLotStock -> 100.0
        else -> meta.shareMultiplier
    }
    val qty = qtyInput.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val buyPrice = parseDecimalPriceInput(buyPriceDigits)
    val curPrice = parseDecimalPriceInputOrNull(currentPriceDigits) ?: buyPrice
    val grossCapital = qty * activeMultiplier * buyPrice
    val effectiveCostAdded = grossCapital + transferFee.coerceAtLeast(0.0)
    val addedNativeQty = if (meta.shareMultiplier > 0.0) (qty * activeMultiplier) / meta.shareMultiplier else qty
    val totalUnitsAfter = (meta.existingQuantity + addedNativeQty) * meta.shareMultiplier
    val estNewAvg = if (totalUnitsAfter > 0.0 && (meta.existingQuantity > 0.0 || addedNativeQty > 0.0)) {
        (meta.existingInvestedCapital + effectiveCostAdded) / totalUnitsAfter
    } else buyPrice
    val currencyPrefix = if (meta.currency.equals("USD", true)) "$ " else "Rp "

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSurfaceElevated.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, DarkCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .testTag("card_transfer_asset_details")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.CandlestickChart,
                        contentDescription = null,
                        tint = IncomeGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Pencatatan Unit & Harga Aset",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = if (isLivePriceSynced) "Harga saat ini mengikuti harga live" else "Terintegrasi ke riwayat menu Aset",
                            fontSize = 10.5.sp,
                            color = if (isLivePriceSynced) IncomeGreen else TextMuted
                        )
                    }
                }

                IconButton(
                    onClick = onRefreshLiveClick,
                    enabled = !isRefreshingLive,
                    modifier = Modifier.testTag("btn_refresh_transfer_asset_live")
                ) {
                    if (isRefreshingLive) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = AccentBlue
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Perbarui Harga Live",
                            tint = IncomeGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (meta.isIdxLotStock) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (unitMode == "UNIT") AccentBlue.copy(alpha = 0.22f) else DarkBackground,
                        border = BorderStroke(1.dp, if (unitMode == "UNIT") AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onUnitModeChange("UNIT") }
                            .testTag("chip_transfer_asset_mode_lot")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Lot (100 lbr)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (unitMode == "UNIT") TextWhite else TextMuted
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (unitMode == "LEMBAR") AccentBlue.copy(alpha = 0.22f) else DarkBackground,
                        border = BorderStroke(1.dp, if (unitMode == "LEMBAR") AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { onUnitModeChange("LEMBAR") }
                            .testTag("chip_transfer_asset_mode_lembar")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Lembar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (unitMode == "LEMBAR") TextWhite else TextMuted
                            )
                        }
                    }
                }
            }

            val qtyLabel = when {
                meta.isIdxLotStock && unitMode == "LEMBAR" -> "Jumlah Lembar"
                meta.isIdxLotStock -> "Jumlah Lot (100 lbr)"
                else -> "Jumlah (${meta.baseUnitLabel})"
            }
            OutlinedTextField(
                value = qtyInput,
                onValueChange = { raw ->
                    onQtyChange(filterTransferDecimal(raw))
                },
                label = { Text(qtyLabel) },
                placeholder = { Text("Contoh: 5", color = TextSubtle) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = InvestmentFormFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_transfer_asset_qty")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = buyPriceDigits,
                    onValueChange = { raw ->
                        onBuyPriceChange(sanitizeDecimalPriceInput(raw))
                    },
                    label = { Text("Harga Beli / ${meta.priceUnitLabel}") },
                    prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_transfer_asset_buy_price")
                )

                OutlinedTextField(
                    value = currentPriceDigits,
                    onValueChange = { raw ->
                        onCurrentPriceChange(sanitizeDecimalPriceInput(raw))
                    },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Harga Saat Ini")
                            if (isLivePriceSynced) {
                                Surface(shape = RoundedCornerShape(4.dp), color = IncomeGreenSoft) {
                                    Text(
                                        text = "LIVE",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = IncomeGreen,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    },
                    prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_transfer_asset_current_price")
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkBackground,
                border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Nilai Beli", fontSize = 11.5.sp, color = TextMuted)
                        Text(
                            text = CurrencyHelper.formatRupiah(grossCapital),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }
                    if (curPrice > 0.0 && qty > 0.0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Nilai Pasar Saat Ini", fontSize = 11.5.sp, color = TextMuted)
                            Text(
                                text = CurrencyHelper.formatRupiah(qty * activeMultiplier * curPrice),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = IncomeGreen
                            )
                        }
                    }
                    if (estNewAvg > 0.0) {
                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.4f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Estimasi Rata-rata Baru", fontSize = 11.5.sp, color = TextMuted)
                            Text(
                                text = CurrencyHelper.formatUnitPrice(estNewAvg),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (meta.existingAvgBuyPrice <= 0.0 || estNewAvg <= meta.existingAvgBuyPrice) IncomeGreen else TrophyYellow
                            )
                        }
                    }
                }
            }
        }
    }
}

fun convertQtyTextForUnitMode(qtyText: String, targetMode: String, multiplier: Double): String {
    val current = qtyText.replace(',', '.').toDoubleOrNull() ?: return qtyText
    if (multiplier <= 1.0) return qtyText
    val converted = if (targetMode == "LEMBAR") current * multiplier else current / multiplier
    return formatDoubleToDecimalInput(converted, maxFractionDigits = 4)
}

private fun filterTransferDecimal(raw: String): String {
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
