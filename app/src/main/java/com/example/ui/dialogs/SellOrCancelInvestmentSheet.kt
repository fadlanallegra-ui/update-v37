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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.AlertDialog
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
import com.example.data.model.InvestmentTradeRecord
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellOrCancelInvestmentSheet(
    asset: InvestmentAsset,
    assetTrades: List<InvestmentTradeRecord>,
    wallets: List<AccountWallet>,
    onDismiss: () -> Unit,
    onConfirmSell: (
        sellQuantity: Double,
        sellPricePerUnit: Double,
        adminFee: Double,
        adminFeeAsExpense: Boolean,
        depositWalletName: String?,
        sellDate: Long,
        note: String
    ) -> Unit,
    onConfirmCancelAndDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    var stage by remember { mutableStateOf("CHOOSER") } // "CHOOSER" vs "SELL"
    var showCancelConfirmDialog by remember { mutableStateOf(false) }

    var sellQtyInput by remember(asset.id) {
        mutableStateOf(
            asset.quantity.takeIf { it > 0.0 }?.let { q ->
                if (q % 1.0 == 0.0) q.toLong().toString() else String.format(Locale.US, "%.4f", q).trimEnd('0').trimEnd('.')
            } ?: ""
        )
    }
    var sellPriceDigits by remember(asset.id) {
        val defaultP = asset.currentPrice.takeIf { it > 0.0 } ?: asset.averageBuyPrice
        mutableStateOf(formatDoubleToDecimalInput(defaultP))
    }
    var depositWalletName by remember { mutableStateOf<String?>(null) }
    var adminFeeDigits by remember { mutableStateOf("") }
    var adminFeeAsExpense by remember { mutableStateOf(false) }
    var sellDateMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var sellNote by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val currencyPrefix = if (asset.currency.equals("USD", true)) "$ " else "Rp "
    val sellQty = (sellQtyInput.replace(',', '.').toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val sellPrice = parseDecimalPriceInput(sellPriceDigits)
    val feeAmount = adminFeeDigits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val sellUnits = sellQty * asset.shareMultiplier
    val grossProceeds = sellUnits * sellPrice
    val netProceeds = (grossProceeds - feeAmount).coerceAtLeast(0.0)
    val costBasis = sellUnits * asset.averageBuyPrice
    val realizedPnl = if (adminFeeAsExpense) grossProceeds - costBasis else netProceeds - costBasis
    val realizedPnlPct = if (costBasis > 0.0) (realizedPnl / costBasis) * 100.0 else 0.0
    val remainingQty = (asset.quantity - sellQty).coerceAtLeast(0.0)

    val dateFormatted = remember(sellDateMs) {
        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(sellDateMs))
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
                .testTag("sheet_sell_or_cancel_investment"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (stage == "CHOOSER") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Jual atau hapus?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Text(
                            text = "${asset.name} · ${formatQtyDisplay(asset.quantity, asset.shareMultiplier, asset.effectiveUnitLabel)}",
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = TextMuted)
                    }
                }

                // Option 1: Jual aset ini
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkBackground,
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { stage = "SELL" }
                        .testTag("btn_choice_sell_asset")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), color = AccentBlue.copy(alpha = 0.16f)) {
                            Icon(
                                imageVector = Icons.Default.Sell,
                                contentDescription = null,
                                tint = AccentBlue,
                                modifier = Modifier.padding(10.dp).size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Jual aset ini", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                            Text(
                                text = "Catat penjualan sebagian/penuh, hitung PnL terealisasi & tambah ke saldo dompet.",
                                fontSize = 12.sp,
                                color = TextMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Option 2: Salah input / batalin
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkBackground,
                    border = BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCancelConfirmDialog = true }
                        .testTag("btn_choice_cancel_delete_asset")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), color = ExpenseRedSoft) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = null,
                                tint = ExpenseRed,
                                modifier = Modifier.padding(10.dp).size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Salah input / batalin", fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = ExpenseRed)
                            Text(
                                text = "Hapus aset ini beserta ${assetTrades.size} catatan pembelian & kembalikan saldo dompet terkait.",
                                fontSize = 12.sp,
                                color = TextMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            } else {
                // SELL FORM
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = { stage = "CHOOSER" }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali ke pilihan", tint = TextWhite)
                        }
                        Column {
                            Text("Jual ${asset.name}", fontSize = 16.5.sp, fontWeight = FontWeight.Bold, color = TextWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Tersedia: ${formatQtyDisplay(asset.quantity, asset.shareMultiplier, asset.effectiveUnitLabel)}", fontSize = 11.5.sp, color = TextMuted)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = TextMuted)
                    }
                }

                OutlinedTextField(
                    value = sellQtyInput,
                    onValueChange = { raw ->
                        sellQtyInput = sanitizeSellQty(raw)
                        validationError = null
                    },
                    label = { Text("Jumlah Dijual (${asset.effectiveUnitLabel})") },
                    trailingIcon = {
                        Text(
                            text = "${formatSellShort(sellQty)} dari ${formatSellShort(asset.quantity)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMuted,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_sell_qty")
                )

                // Quick percentage chips: 25%, 50%, 75%, 100%
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25, 50, 75, 100).forEach { pct ->
                        val fractionQty = asset.quantity * (pct / 100.0)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            border = BorderStroke(1.dp, DarkCardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable {
                                    sellQtyInput = if (fractionQty % 1.0 == 0.0) {
                                        fractionQty.toLong().toString()
                                    } else {
                                        String.format(Locale.US, "%.4f", fractionQty).trimEnd('0').trimEnd('.')
                                    }
                                    validationError = null
                                }
                                .testTag("chip_sell_pct_$pct")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text("$pct%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = sellPriceDigits,
                    onValueChange = { raw ->
                        sellPriceDigits = sanitizeDecimalPriceInput(raw)
                        validationError = null
                    },
                    label = { Text(if (asset.isStock) "Harga Jual / Lbr" else "Harga Jual / ${asset.effectiveUnitLabel}") },
                    prefix = { Text(currencyPrefix, color = TextMuted, fontWeight = FontWeight.SemiBold) },
                    visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = InvestmentFormFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_sell_price")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(1.dp, DarkCardBorder),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(54.dp)
                            .clickable {
                                val cal = Calendar.getInstance().apply { timeInMillis = sellDateMs }
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        cal.set(y, m, d)
                                        sellDateMs = cal.timeInMillis
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Tanggal jual", tint = AccentBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Tanggal", fontSize = 10.sp, color = TextMuted)
                                Text(dateFormatted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = sellNote,
                        onValueChange = { sellNote = it.take(80) },
                        label = { Text("Catatan Jual") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = InvestmentFormFieldColors(),
                        modifier = Modifier.weight(1.2f)
                    )
                }

                InvestmentWalletDeductSection(
                    wallets = wallets,
                    selectedWalletName = depositWalletName,
                    adminFeeDigits = adminFeeDigits,
                    onSelectWallet = { depositWalletName = it },
                    onAdminFeeChange = { adminFeeDigits = it },
                    adminFeeAsExpense = adminFeeAsExpense,
                    onAdminFeeAsExpenseChange = { adminFeeAsExpense = it },
                    sectionTitle = "Masuk ke dompet?",
                    noneLabel = "Ga dicatat"
                )

                // Live Realized PnL Preview Card
                val pnlColor = if (realizedPnl >= 0.0) IncomeGreen else ExpenseRed
                val pnlBg = if (realizedPnl >= 0.0) IncomeGreenSoft else ExpenseRedSoft
                val pnlSign = if (realizedPnl >= 0.0) "+" else ""
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkBackground,
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Ringkasan Penjualan", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Modal Avg", fontSize = 12.sp, color = TextMuted)
                            Text(CurrencyHelper.formatRupiah(costBasis), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextWhite)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Hasil Jual Bersih", fontSize = 12.sp, color = TextMuted)
                            Text(CurrencyHelper.formatRupiah(netProceeds), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }
                        if (feeAmount > 0.0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Biaya Admin", fontSize = 11.5.sp, color = TextMuted)
                                Text(CurrencyHelper.formatRupiah(feeAmount), fontSize = 11.5.sp, color = TrophyYellow)
                            }
                        }
                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.5f))
                        Surface(shape = RoundedCornerShape(10.dp), color = pnlBg) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("PnL terealisasi", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = pnlColor)
                                Text(
                                    text = "$pnlSign${CurrencyHelper.formatRupiah(realizedPnl)} (${String.format(Locale.US, "%+.2f", realizedPnlPct)}%)",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = pnlColor
                                )
                            }
                        }
                        Text(
                            text = if (remainingQty <= 1e-6) "Seluruh kepemilikan (100%) akan dijual & ditutup."
                            else "Sisa posisi setelah jual: ${formatQtyDisplay(remainingQty, asset.shareMultiplier, asset.effectiveUnitLabel)}",
                            fontSize = 11.sp,
                            color = TextSubtle
                        )
                    }
                }

                if (validationError != null) {
                    Text(validationError ?: "", fontSize = 12.sp, color = ExpenseRed, fontWeight = FontWeight.Medium)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { stage = "CHOOSER" },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DarkCardBorder),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Kembali", color = TextMuted, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            when {
                                sellQty <= 0.0 -> {
                                    validationError = "Jumlah dijual harus lebih dari 0."
                                    return@Button
                                }
                                sellQty > asset.quantity + 1e-6 -> {
                                    validationError = "Jumlah melebihi posisi tersedia (${formatSellShort(asset.quantity)})."
                                    return@Button
                                }
                                sellPrice <= 0.0 -> {
                                    validationError = "Harga jual harus lebih dari 0."
                                    return@Button
                                }
                            }
                            onConfirmSell(
                                sellQty,
                                sellPrice,
                                feeAmount,
                                adminFeeAsExpense,
                                depositWalletName,
                                sellDateMs,
                                sellNote.trim()
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed, contentColor = Color.White),
                        modifier = Modifier.weight(1.6f).height(48.dp).testTag("btn_confirm_sell_investment")
                    ) {
                        Text("Konfirmasi jual", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    if (showCancelConfirmDialog) {
        val linkedWallets = assetTrades.mapNotNull { it.walletName.takeIf { w -> w.isNotBlank() } }.distinct()
        AlertDialog(
            onDismissRequest = { showCancelConfirmDialog = false },
            containerColor = DarkSurface,
            title = { Text("Batalkan & Hapus Aset?", fontWeight = FontWeight.Bold, color = TextWhite) },
            text = {
                val walletMsg = if (linkedWallets.isNotEmpty()) {
                    " dan membalikkan mutasi dompet (${linkedWallets.joinToString(", ")})"
                } else ""
                Text(
                    text = "Aset \"${asset.name}\" beserta ${assetTrades.size} catatan trading terkait akan dihapus permanen$walletMsg.",
                    color = TextMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelConfirmDialog = false
                        onConfirmCancelAndDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed, contentColor = Color.White),
                    modifier = Modifier.testTag("btn_confirm_cancel_delete_asset")
                ) {
                    Text("Batalkan & Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showCancelConfirmDialog = false }, border = BorderStroke(1.dp, DarkCardBorder)) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
    }
}

private fun formatSellShort(qty: Double): String {
    return if (qty % 1.0 == 0.0) qty.toLong().toString()
    else String.format(Locale.US, "%.4f", qty).trimEnd('0').trimEnd('.')
}

private fun sanitizeSellQty(raw: String): String {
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
