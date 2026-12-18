package com.example.ui.dialogs

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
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
import com.example.data.model.InvestmentTradeRecord
import com.example.data.model.InvestmentTradeType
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
fun EditInvestmentTradeSheet(
    trade: InvestmentTradeRecord,
    asset: InvestmentAsset?,
    wallets: List<AccountWallet>,
    onDismiss: () -> Unit,
    onSave: (
        updatedQuantity: Double,
        updatedPricePerUnit: Double,
        updatedCurrentPricePerUnit: Double?,
        updatedAdminFee: Double,
        updatedAdminFeeAsExpense: Boolean,
        updatedWalletName: String,
        updatedTradeDate: Long,
        updatedNote: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val isBuy = trade.tradeType == InvestmentTradeType.BUY
    val isIdxLotStock = trade.shareMultiplier >= 100.0
    var inputMode by remember { mutableStateOf("UNIT") } // "UNIT" vs "LEMBAR"

    var qtyInput by remember(trade.id) {
        mutableStateOf(formatDoubleToDecimalInput(trade.quantity))
    }
    var priceDigits by remember(trade.id) {
        mutableStateOf(formatDoubleToDecimalInput(trade.pricePerUnit))
    }
    var currentPriceDigits by remember(trade.id, asset?.currentPrice) {
        val defaultCur = asset?.currentPrice?.takeIf { it > 0.0 } ?: trade.pricePerUnit
        mutableStateOf(formatDoubleToDecimalInput(defaultCur))
    }
    var selectedWalletName by remember(trade.id) {
        mutableStateOf(trade.walletName.takeIf { it.isNotBlank() })
    }
    var adminFeeDigits by remember(trade.id) {
        mutableStateOf(if (trade.adminFee > 0.0) trade.adminFee.toLong().toString() else "")
    }
    var adminFeeAsExpense by remember(trade.id) {
        mutableStateOf(trade.adminFeeAsExpense)
    }
    var selectedDateMs by remember(trade.id) {
        mutableLongStateOf(if (trade.tradeDate > 0L) trade.tradeDate else System.currentTimeMillis())
    }
    var noteInput by remember(trade.id) {
        mutableStateOf(trade.note)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val currencyPrefix = if (asset?.currency.equals("USD", true)) "$ " else "Rp "
    val unitPrice = parseDecimalPriceInput(priceDigits)
    val curPrice = parseDecimalPriceInputOrNull(currentPriceDigits)
    val feeAmount = adminFeeDigits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val resolvedQty: Double = when (inputMode) {
        "LEMBAR" -> {
            val lbr = qtyInput.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            if (trade.shareMultiplier > 0.0) lbr / trade.shareMultiplier else lbr
        }
        else -> qtyInput.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    }

    val totalUnits = resolvedQty * trade.shareMultiplier.coerceAtLeast(1.0)
    val grossAmount = totalUnits * unitPrice
    val effectiveTotal = if (isBuy) {
        if (adminFeeAsExpense) grossAmount else grossAmount + feeAmount
    } else {
        if (adminFeeAsExpense) grossAmount else (grossAmount - feeAmount).coerceAtLeast(0.0)
    }
    val walletImpact = if (isBuy) grossAmount + feeAmount else (grossAmount - feeAmount).coerceAtLeast(0.0)

    val dateFormatted = remember(selectedDateMs) {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(selectedDateMs))
    }
    val timeFormatted = remember(selectedDateMs) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(selectedDateMs))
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
                .testTag("sheet_edit_investment_trade"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isBuy) AccentBlue.copy(alpha = 0.16f) else ExpenseRed.copy(alpha = 0.16f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = if (isBuy) AccentBlue else ExpenseRed,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isBuy) "Edit Riwayat Pembelian" else "Edit Riwayat Penjualan",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = if (trade.ticker.isNotBlank()) "${trade.assetName} (${trade.ticker})" else trade.assetName,
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_edit_trade")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = TextMuted)
                }
            }

            if (isIdxLotStock) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (inputMode == "UNIT") AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (inputMode == "UNIT") AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .clickable {
                                if (inputMode != "UNIT") {
                                    val lbr = qtyInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                                    qtyInput = formatDoubleToDecimalInput(lbr / trade.shareMultiplier)
                                    inputMode = "UNIT"
                                }
                            }
                            .testTag("chip_edit_trade_mode_lot")
                    ) {
                        Text(
                            text = "Lot (100 lbr)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (inputMode == "UNIT") TextWhite else TextMuted,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (inputMode == "LEMBAR") AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (inputMode == "LEMBAR") AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .clickable {
                                if (inputMode != "LEMBAR") {
                                    val lots = qtyInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                                    qtyInput = formatDoubleToDecimalInput(lots * trade.shareMultiplier)
                                    inputMode = "LEMBAR"
                                }
                            }
                            .testTag("chip_edit_trade_mode_lembar")
                    ) {
                        Text(
                            text = "Lembar",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (inputMode == "LEMBAR") TextWhite else TextMuted,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = qtyInput,
                onValueChange = { raw ->
                    qtyInput = sanitizeDecimalInput(raw)
                    validationError = null
                },
                label = {
                    val unitLbl = if (inputMode == "LEMBAR") "Lembar" else trade.unitLabel.ifBlank { "Unit" }
                    Text("Jumlah ($unitLbl)")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = InvestmentFormFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_edit_trade_qty")
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = priceDigits,
                    onValueChange = { raw ->
                        priceDigits = sanitizeDecimalPriceInput(raw)
                        validationError = null
                    },
                    label = {
                        val baseUnit = if (isIdxLotStock) "Lbr" else trade.unitLabel.ifBlank { "Unit" }
                        Text(if (isBuy) "Harga Beli / $baseUnit" else "Harga Jual / $baseUnit")
                    },
                    prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_edit_trade_price")
                )

                if (asset != null) {
                    OutlinedTextField(
                        value = currentPriceDigits,
                        onValueChange = { raw ->
                            currentPriceDigits = sanitizeDecimalPriceInput(raw)
                            validationError = null
                        },
                        label = { Text("Harga Saat Ini") },
                        prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                        visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = InvestmentFormFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_edit_trade_current_price")
                    )
                }
            }

            // Tanggal & Jam
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 52.dp)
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
                        .testTag("btn_edit_trade_date")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Pilih tanggal", tint = AccentBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Tanggal", fontSize = 10.sp, color = TextMuted)
                            Text(dateFormatted, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 52.dp)
                        .clickable {
                            val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMs }
                            TimePickerDialog(
                                context,
                                { _, h, min ->
                                    cal.set(Calendar.HOUR_OF_DAY, h)
                                    cal.set(Calendar.MINUTE, min)
                                    selectedDateMs = cal.timeInMillis
                                },
                                cal.get(Calendar.HOUR_OF_DAY),
                                cal.get(Calendar.MINUTE),
                                true
                            ).show()
                        }
                        .testTag("btn_edit_trade_time")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AccessTime, contentDescription = "Pilih jam", tint = AccentBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Jam", fontSize = 10.sp, color = TextMuted)
                            Text(timeFormatted, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it.take(100) },
                label = { Text("Catatan (Opsional)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = InvestmentFormFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_edit_trade_note")
            )

            InvestmentWalletDeductSection(
                wallets = wallets,
                selectedWalletName = selectedWalletName,
                adminFeeDigits = adminFeeDigits,
                onSelectWallet = { selectedWalletName = it },
                onAdminFeeChange = { adminFeeDigits = it },
                adminFeeAsExpense = adminFeeAsExpense,
                onAdminFeeAsExpenseChange = { adminFeeAsExpense = it },
                sectionTitle = if (isBuy) "Potong dari dompet?" else "Masuk ke dompet?",
                noneLabel = "Tanpa Dompet"
            )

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
                        Text("RINGKASAN PERUBAHAN", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = TextMuted)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isBuy) "Nilai Pembelian" else "Nilai Penjualan", fontSize = 12.sp, color = TextMuted)
                        Text(CurrencyHelper.formatRupiah(grossAmount), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    }
                    if (feeAmount > 0.0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (adminFeeAsExpense) "Biaya Admin (Pengeluaran)" else "Biaya Admin (Masuk Posisi)", fontSize = 12.sp, color = TextMuted)
                            Text(CurrencyHelper.formatRupiah(feeAmount), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TrophyYellow)
                        }
                    }
                    HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (selectedWalletName != null) {
                                if (isBuy) "Total Potong Dompet" else "Dana Masuk Dompet"
                            } else "Total Tercatat",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = CurrencyHelper.formatRupiah(if (selectedWalletName != null) walletImpact else effectiveTotal),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isBuy) AccentBlue else IncomeGreen
                        )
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
                            resolvedQty <= 0.0 -> {
                                validationError = "Masukkan jumlah unit/lot lebih dari 0."
                                return@Button
                            }
                            unitPrice <= 0.0 -> {
                                validationError = "Masukkan harga transaksi lebih dari 0."
                                return@Button
                            }
                        }
                        onSave(
                            resolvedQty,
                            unitPrice,
                            curPrice?.takeIf { it > 0.0 },
                            feeAmount,
                            adminFeeAsExpense,
                            selectedWalletName.orEmpty(),
                            selectedDateMs,
                            noteInput.trim()
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentBlue,
                        contentColor = contrastingContentColor(AccentBlue)
                    ),
                    modifier = Modifier
                        .weight(1.6f)
                        .height(48.dp)
                        .testTag("btn_save_edit_trade")
                ) {
                    Text("Simpan Perubahan", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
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
