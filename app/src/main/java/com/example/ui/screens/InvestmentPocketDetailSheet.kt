package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentPocketGroup
import com.example.ui.dialogs.InvestmentFormFieldColors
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
import com.example.util.CurrencyHelper
import java.util.Locale

@Composable
fun InvestmentPocketDetailSheet(
    pocket: InvestmentPocketGroup,
    isBalanceHidden: Boolean,
    isRefreshingLivePrices: Boolean = false,
    onBack: () -> Unit,
    onRefreshLivePrices: () -> Unit = {},
    onRenamePocket: (oldName: String, newName: String) -> Unit,
    onAddProductToPocket: (pocketName: String) -> Unit,
    onAssetClick: (InvestmentAsset) -> Unit
) {
    BackHandler(onBack = onBack)

    var showRenameDialog by remember { mutableStateOf(false) }

    val pnlColor = if (pocket.isProfit) IncomeGreen else ExpenseRed
    val pnlBg = if (pocket.isProfit) IncomeGreenSoft else ExpenseRedSoft
    val pnlSign = if (pocket.totalUnrealizedProfitLoss >= 0.0) "+" else ""
    val totalPosValue = pocket.assets.sumOf { it.currentValue.coerceAtLeast(0.0) }
    val groupedByType = remember(pocket.assets) {
        pocket.assets.groupBy { it.assetType }
            .entries
            .sortedByDescending { (_, list) -> list.sumOf { it.currentValue } }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("screen_investment_pocket_detail"),
        color = DarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("btn_back_pocket_detail")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextWhite
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AccentBlue.copy(alpha = 0.18f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.FolderSpecial,
                                contentDescription = null,
                                tint = AccentBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pocket.pocketName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Kantong Reksa Dana · ${pocket.productCount} Produk",
                            fontSize = 11.sp,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showRenameDialog = true },
                        modifier = Modifier.testTag("btn_rename_pocket")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Ubah nama kantong",
                            tint = TextMuted
                        )
                    }
                    IconButton(
                        onClick = onRefreshLivePrices,
                        enabled = !isRefreshingLivePrices,
                        modifier = Modifier.testTag("btn_refresh_pocket_prices")
                    ) {
                        if (isRefreshingLivePrices) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = IncomeGreen
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Perbarui harga NAB live",
                                tint = IncomeGreen
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Accumulated Pocket Valuation & PnL Hero Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Total Nilai Kantong",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isBalanceHidden) "Rp ••••••••" else CurrencyHelper.formatRupiah(pocket.totalCurrentValue),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWhite,
                            modifier = Modifier.testTag("pocket_detail_total_value")
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.55f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Total Modal",
                                    fontSize = 11.sp,
                                    color = TextSubtle
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(pocket.totalInvestedCapital),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite,
                                    modifier = Modifier.testTag("pocket_detail_total_capital")
                                )
                                if (pocket.platformName.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = pocket.platformName,
                                        fontSize = 10.5.sp,
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = pnlBg,
                                border = BorderStroke(0.8.dp, pnlColor.copy(alpha = 0.45f)),
                                modifier = Modifier.weight(1.15f)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(
                                        text = "Akumulasi PnL Kantong",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = pnlColor
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (pocket.isProfit) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                            contentDescription = null,
                                            tint = pnlColor,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isBalanceHidden) "••••" else "$pnlSign${CurrencyHelper.formatRupiah(pocket.totalUnrealizedProfitLoss)}",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = pnlColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.testTag("pocket_detail_accumulated_pnl")
                                        )
                                    }
                                    Text(
                                        text = String.format(Locale.US, "%+.2f%%", pocket.totalUnrealizedProfitLossPercent),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = pnlColor
                                    )
                                }
                            }
                        }
                    }
                }

                // Composition Breakdown Card across mutual fund types inside this pocket
                if (groupedByType.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, DarkCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Komposisi Produk dalam Kantong",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )

                            if (totalPosValue > 0.0) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                ) {
                                    groupedByType.forEachIndexed { idx, (type, list) ->
                                        val ratio = (list.sumOf { it.currentValue.coerceAtLeast(0.0) } / totalPosValue).toFloat().coerceAtLeast(0.02f)
                                        if (idx > 0) Spacer(modifier = Modifier.width(2.dp))
                                        Box(
                                            modifier = Modifier
                                                .weight(ratio)
                                                .fillMaxHeight()
                                                .background(mutualFundTypeColor(type))
                                        )
                                    }
                                }
                            }

                            groupedByType.forEach { (type, list) ->
                                val subVal = list.sumOf { it.currentValue }
                                val subCap = list.sumOf { it.investedCapital }
                                val subPnl = subVal - subCap
                                val subPnlPct = if (subCap > 0.0) (subPnl / subCap) * 100.0 else 0.0
                                val sharePct = if (totalPosValue > 0.0) (subVal / totalPosValue) * 100.0 else 0.0
                                val subPnlColor = if (subPnl >= 0.0) IncomeGreen else ExpenseRed
                                val subSign = if (subPnl >= 0.0) "+" else ""

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(mutualFundTypeColor(type))
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "${type.shortLabel} (${list.size})",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextWhite
                                            )
                                            Text(
                                                text = String.format(Locale.US, "%.1f%% alokasi", sharePct),
                                                fontSize = 10.5.sp,
                                                color = TextMuted
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = if (isBalanceHidden) "Rp ••••••" else CurrencyHelper.formatRupiah(subVal),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextWhite
                                        )
                                        Text(
                                            text = if (isBalanceHidden) {
                                                String.format(Locale.US, "%+.2f%%", subPnlPct)
                                            } else {
                                                "$subSign${CurrencyHelper.formatCompactRupiah(subPnl)} (${String.format(Locale.US, "%+.2f%%", subPnlPct)})"
                                            },
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = subPnlColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // List of mutual fund products inside this pocket
                Text(
                    text = "Daftar Produk Reksa Dana (${pocket.assets.size})",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                pocket.assets.forEach { item ->
                    InvestmentAssetCard(
                        asset = item,
                        isBalanceHidden = isBalanceHidden,
                        onClick = { onAssetClick(item) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Bottom Sticky CTA: Add another mutual fund product into this pocket
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.6f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Button(
                        onClick = { onAddProductToPocket(pocket.pocketName) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentBlue,
                            contentColor = contrastingContentColor(AccentBlue)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_add_product_to_pocket")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tambah Produk ke Kantong",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        var newName by remember(pocket.pocketName) { mutableStateOf(pocket.pocketName) }
        var renameError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = DarkSurface,
            title = {
                Text(
                    text = "Ubah Nama Kantong",
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Semua produk reksa dana di kantong \"${pocket.pocketName}\" akan dipindahkan ke nama kantong baru.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    OutlinedTextField(
                        value = newName,
                        onValueChange = {
                            newName = it.take(60)
                            renameError = null
                        },
                        label = { Text("Nama Kantong Baru") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = InvestmentFormFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_rename_pocket")
                    )
                    if (renameError != null) {
                        Text(
                            text = renameError ?: "",
                            fontSize = 11.sp,
                            color = ExpenseRed
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newName.trim()
                        if (trimmed.isBlank()) {
                            renameError = "Nama kantong tidak boleh kosong."
                            return@Button
                        }
                        onRenamePocket(pocket.pocketName, trimmed)
                        showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentBlue,
                        contentColor = contrastingContentColor(AccentBlue)
                    ),
                    modifier = Modifier.testTag("btn_confirm_rename_pocket")
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Batal", color = TextMuted)
                }
            }
        )
    }
}
