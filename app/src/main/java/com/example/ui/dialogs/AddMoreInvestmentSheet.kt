package com.example.ui.dialogs

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.util.ThousandsSeparatorVisualTransformation
import com.example.util.formatDoubleToDecimalInput
import com.example.util.parseDecimalPriceInput
import com.example.util.parseDecimalPriceInputOrNull
import com.example.util.sanitizeDecimalPriceInput
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMoreInvestmentSheet(
    asset: InvestmentAsset,
    wallets: List<AccountWallet>,
    onDismiss: () -> Unit,
    onConfirmAddMore: (
        addedQuantity: Double,
        buyPricePerUnit: Double,
        currentPricePerUnit: Double,
        adminFee: Double,
        adminFeeAsExpense: Boolean,
        deductWalletName: String?,
        purchaseDate: Long,
        note: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    val isIdxLotStock = asset.isStock && asset.shareMultiplier >= 100.0
    val supportsNominalMode = asset.assetType.isMutualFund || asset.assetType == InvestmentAssetType.EMAS
    var inputMode by remember { mutableStateOf("UNIT") } // "UNIT", "LEMBAR", "NOMINAL"
    var qtyInput by remember { mutableStateOf("") }
    var nominalDigits by remember { mutableStateOf("") }
    var buyPriceDigits by remember(asset.id) {
        val defaultP = asset.currentPrice.takeIf { it > 0.0 } ?: asset.averageBuyPrice
        mutableStateOf(formatDoubleToDecimalInput(defaultP))
    }
    var curPriceDigits by remember(asset.id) {
        val defaultP = asset.currentPrice.takeIf { it > 0.0 } ?: asset.averageBuyPrice
        mutableStateOf(formatDoubleToDecimalInput(defaultP))
    }
    var selectedWalletName by remember { mutableStateOf<String?>(null) }
    var adminFeeDigits by remember { mutableStateOf("") }
    var adminFeeAsExpense by remember { mutableStateOf(false) }
    var selectedDateMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var noteInput by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val currencyPrefix = if (asset.currency.equals("USD", true)) "$ " else "Rp "
    val buyPrice = parseDecimalPriceInput(buyPriceDigits)
    val curPrice = (parseDecimalPriceInputOrNull(curPriceDigits) ?: buyPrice).coerceAtLeast(0.0)
    val feeAmount = adminFeeDigits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val addedQuantity: Double = when (inputMode) {
        "LEMBAR" -> {
            val lbr = qtyInput.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            if (asset.shareMultiplier > 0.0) lbr / asset.shareMultiplier else lbr
        }
        "NOMINAL" -> {
            val nom = nominalDigits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            if (buyPrice > 0.0) nom / buyPrice else 0.0
        }
        else -> qtyInput.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    }

    val addedUnits = addedQuantity * asset.shareMultiplier
    val grossCapital = addedUnits * buyPrice
    val effectiveCostAdded = if (adminFeeAsExpense) grossCapital else grossCapital + feeAmount
    val totalWalletOutflow = grossCapital + feeAmount

    val oldUnits = asset.totalUnitsOrShares
    val oldCapital = asset.investedCapital
    val newTotalQty = asset.quantity + addedQuantity
    val newTotalUnits = oldUnits + addedUnits
    val newAvgPrice = if (newTotalUnits > 0.0) (oldCapital + effectiveCostAdded) / newTotalUnits else asset.averageBuyPrice

    val dateFormatted = remember(selectedDateMs) {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(selectedDateMs))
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
                .testTag("sheet_add_more_investment"),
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
                        Icon(
                            imageVector = Icons.Default.AddCircleOutline,
                            contentDescription = null,
                            tint = AccentBlue,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Tambah Lagi", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Text(
                            text = "${asset.name} · ${asset.effectivePlatformName}",
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("btn_close_add_more")) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = TextMuted)
                }
            }

            // "UDAH PUNYA" Weighted-Average Live Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = IncomeGreenSoft.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("banner_udah_punya_add_more")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                            Text("Rata-rata tertimbang otomatis", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Posisi Lama", fontSize = 10.sp, color = TextMuted)
                            Text(formatQtyDisplay(asset.quantity, asset.shareMultiplier, asset.effectiveUnitLabel), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                            Text("Avg ${CurrencyHelper.formatUnitPrice(asset.averageBuyPrice)}", fontSize = 10.5.sp, color = TextMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Estimasi Setelah Tambah", fontSize = 10.sp, color = TextMuted)
                            Text(
                                text = formatQtyDisplay(newTotalQty, asset.shareMultiplier, asset.effectiveUnitLabel),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentBlue
                            )
                            Text(
                                text = "Avg baru ${CurrencyHelper.formatUnitPrice(newAvgPrice)}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (newAvgPrice <= asset.averageBuyPrice) IncomeGreen else TrophyYellow
                            )
                        }
                    }
                }
            }

            // Unit mode toggles if IDX stock or Nominal-capable
            if (isIdxLotStock || supportsNominalMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val primaryLabel = when {
                        isIdxLotStock -> "Lot (100 lbr)"
                        asset.assetType == InvestmentAssetType.EMAS -> "Gram"
                        else -> "Unit"
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (inputMode == "UNIT") AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (inputMode == "UNIT") AccentBlue else DarkCardBorder),
                        modifier = Modifier.clickable { inputMode = "UNIT" }
                    ) {
                        Text(primaryLabel, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (inputMode == "UNIT") TextWhite else TextMuted, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                    if (isIdxLotStock) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (inputMode == "LEMBAR") AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (inputMode == "LEMBAR") AccentBlue else DarkCardBorder),
                            modifier = Modifier.clickable { inputMode = "LEMBAR" }
                        ) {
                            Text("Lembar", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (inputMode == "LEMBAR") TextWhite else TextMuted, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                    if (supportsNominalMode) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (inputMode == "NOMINAL") AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                            border = BorderStroke(1.dp, if (inputMode == "NOMINAL") AccentBlue else DarkCardBorder),
                            modifier = Modifier.clickable { inputMode = "NOMINAL" }
                        ) {
                            Text("Nominal (Rp)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (inputMode == "NOMINAL") TextWhite else TextMuted, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }
                }
            }

            if (inputMode == "NOMINAL") {
                OutlinedTextField(
                    value = nominalDigits,
                    onValueChange = { raw ->
                        nominalDigits = raw.filter { it.isDigit() }.take(14)
                        validationError = null
                    },
                    label = { Text("Nominal Pembelian") },
                    prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_add_more_nominal")
                )
            } else {
                val qtyFieldLabel = when {
                    inputMode == "LEMBAR" -> "Jumlah Tambahan (Lembar)"
                    isIdxLotStock -> "Jumlah Tambahan (Lot)"
                    else -> "Jumlah Tambahan (${asset.effectiveUnitLabel})"
                }
                OutlinedTextField(
                    value = qtyInput,
                    onValueChange = { raw ->
                        qtyInput = filterDecimalText(raw)
                        validationError = null
                    },
                    label = { Text(qtyFieldLabel) },
                    placeholder = { Text("Contoh: 5", color = TextSubtle) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_add_more_qty")
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = buyPriceDigits,
                    onValueChange = { raw ->
                        buyPriceDigits = sanitizeDecimalPriceInput(raw)
                        validationError = null
                    },
                    label = { Text(if (asset.isStock) "Harga Beli / Lbr" else "Harga Beli / ${asset.effectiveUnitLabel}") },
                    prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.weight(1f).testTag("input_add_more_buy_price")
                )
                OutlinedTextField(
                    value = curPriceDigits,
                    onValueChange = { raw ->
                        curPriceDigits = sanitizeDecimalPriceInput(raw)
                        validationError = null
                    },
                    label = { Text("Harga Sekarang") },
                    prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.weight(1f).testTag("input_add_more_current_price")
                )
            }

            // Date & Note Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(54.dp)
                        .clickable {
                            val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMs }
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    cal.set(y, m, d)
                                    selectedDateMs = cal.timeInMillis
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }
                        .testTag("btn_add_more_date")
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Pilih tanggal", tint = AccentBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Tanggal", fontSize = 10.sp, color = TextMuted)
                            Text(dateFormatted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                        }
                    }
                }

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it.take(80) },
                    label = { Text("Catatan (Opsional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.weight(1.2f)
                )
            }

            InvestmentWalletDeductSection(
                wallets = wallets,
                selectedWalletName = selectedWalletName,
                adminFeeDigits = adminFeeDigits,
                onSelectWallet = { selectedWalletName = it },
                onAdminFeeChange = { adminFeeDigits = it },
                adminFeeAsExpense = adminFeeAsExpense,
                onAdminFeeAsExpenseChange = { adminFeeAsExpense = it }
            )

            // MODAL Summary Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkBackground,
                border = BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Layers, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("MODAL PEMBELIAN", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = TextMuted)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Nilai Aset Baru", fontSize = 12.sp, color = TextMuted)
                        Text(CurrencyHelper.formatRupiah(grossCapital), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    }
                    if (feeAmount > 0.0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (adminFeeAsExpense) "Biaya Admin (Pengeluaran)" else "Biaya Admin (Masuk Avg)", fontSize = 12.sp, color = TextMuted)
                            Text(CurrencyHelper.formatRupiah(feeAmount), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TrophyYellow)
                        }
                    }
                    HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (selectedWalletName != null) "Total Potong Dompet" else "Total Modal", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Text(CurrencyHelper.formatRupiah(totalWalletOutflow), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AccentBlue)
                    }
                }
            }

            if (validationError != null) {
                Text(validationError ?: "", fontSize = 12.sp, color = ExpenseRed, fontWeight = FontWeight.Medium)
            }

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
                        when {
                            addedQuantity <= 0.0 -> {
                                validationError = "Masukkan jumlah pembelian lebih dari 0."
                                return@Button
                            }
                            buyPrice <= 0.0 -> {
                                validationError = "Masukkan harga beli lebih dari 0."
                                return@Button
                            }
                        }
                        onConfirmAddMore(
                            addedQuantity,
                            buyPrice,
                            curPrice.takeIf { it > 0.0 } ?: buyPrice,
                            feeAmount,
                            adminFeeAsExpense,
                            selectedWalletName,
                            selectedDateMs,
                            noteInput.trim()
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentBlue,
                        contentColor = contrastingContentColor(AccentBlue)
                    ),
                    modifier = Modifier.weight(1.6f).height(48.dp).testTag("btn_confirm_add_more")
                ) {
                    Text("Tabung lagi", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

private fun filterDecimalText(raw: String): String {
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
