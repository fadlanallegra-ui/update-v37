package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.Icon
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
import com.example.data.model.InvestmentAssetType
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite
import com.example.util.CurrencyHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SegmentedModeRow(
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkBackground,
        border = BorderStroke(1.dp, DarkCardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { (key, label) ->
                val isSelected = selectedKey == key
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = if (isSelected) AccentBlue.copy(alpha = 0.24f) else DarkSurfaceElevated.copy(alpha = 0.35f),
                    border = if (isSelected) BorderStroke(1.dp, AccentBlue) else null,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(key) }
                        .testTag("mode_tab_$key")
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) TextWhite else TextMuted,
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun DepositoObligasiSection(
    selectedType: InvestmentAssetType,
    onSelectFixedIncomeType: (InvestmentAssetType) -> Unit,
    interestRateInput: String,
    onInterestRateChange: (String) -> Unit,
    selectedTenorMonths: Int,
    onSelectTenorMonths: (Int) -> Unit,
    payoutMode: String,
    onSelectPayoutMode: (String) -> Unit,
    maturityDateMs: Long,
    principalCapital: Double
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SegmentedModeRow(
            options = listOf(
                InvestmentAssetType.DEPOSITO.name to "Deposito Berjangka",
                InvestmentAssetType.OBLIGASI.name to "Obligasi / SBN"
            ),
            selectedKey = selectedType.name,
            onSelect = { key ->
                onSelectFixedIncomeType(
                    if (key == InvestmentAssetType.OBLIGASI.name) InvestmentAssetType.OBLIGASI
                    else InvestmentAssetType.DEPOSITO
                )
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = interestRateInput,
                onValueChange = { raw ->
                    onInterestRateChange(raw.filter { it.isDigit() || it == '.' || it == ',' }.take(6))
                },
                label = { Text(if (selectedType == InvestmentAssetType.OBLIGASI) "Kupon (% p.a.)" else "Bunga (% p.a.)") },
                placeholder = { Text("Contoh: 6.25", color = TextSubtle) },
                suffix = { Text("%", color = TextMuted, fontWeight = FontWeight.Bold) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = InvestmentFormFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_investment_interest_rate")
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkBackground,
                border = BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EventAvailable,
                            contentDescription = null,
                            tint = AccentBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Jatuh Tempo", fontSize = 10.5.sp, color = TextMuted)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    val dateLabel = if (maturityDateMs > 0L) {
                        SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(maturityDateMs))
                    } else "Pilih Tenor"
                    Text(
                        text = dateLabel,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                }
            }
        }

        Text(
            text = "Tenor / Jangka Waktu",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextWhite
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(1, 3, 6, 12, 24, 36).forEach { months ->
                val isSelected = selectedTenorMonths == months
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                    border = BorderStroke(1.dp, if (isSelected) AccentBlue else DarkCardBorder),
                    modifier = Modifier
                        .clickable { onSelectTenorMonths(months) }
                        .testTag("chip_tenor_${months}m")
                ) {
                    Text(
                        text = "$months bln",
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) TextWhite else TextMuted,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("MATURITY" to "Cair saat jatuh tempo", "MONTHLY" to "Kupon / bunga bulanan").forEach { (key, label) ->
                val selected = payoutMode == key
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) AccentBlue.copy(alpha = 0.18f) else DarkSurfaceElevated,
                    border = BorderStroke(1.dp, if (selected) AccentBlue else DarkCardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectPayoutMode(key) }
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) TextWhite else TextMuted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }

        val rate = interestRateInput.replace(",", ".").toDoubleOrNull() ?: 0.0
        if (principalCapital > 0.0 && rate > 0.0 && selectedTenorMonths > 0) {
            val grossReturn = principalCapital * (rate / 100.0) * (selectedTenorMonths / 12.0)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkBackground,
                border = BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = IncomeGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Estimasi Imbal Hasil ($selectedTenorMonths bln)",
                            fontSize = 11.5.sp,
                            color = TextMuted
                        )
                    }
                    Text(
                        text = "+${CurrencyHelper.formatRupiah(grossReturn)}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = IncomeGreen
                    )
                }
            }
        }
    }
}

@Composable
fun OnchainWalletWatchSection(
    selectedChain: String,
    walletAddress: String,
    onSelectChain: (String) -> Unit,
    onAddressChange: (String) -> Unit
) {
    val chains = listOf("Solana", "TRON", "Stellar", "Ethereum / EVM")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Jaringan Wallet Onchain",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextWhite
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chains.forEach { chain ->
                val selected = selectedChain.equals(chain, ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                    border = BorderStroke(1.dp, if (selected) AccentBlue else DarkCardBorder),
                    modifier = Modifier.clickable { onSelectChain(chain) }
                ) {
                    Text(
                        text = chain,
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) TextWhite else TextMuted,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        OutlinedTextField(
            value = walletAddress,
            onValueChange = onAddressChange,
            label = { Text("Alamat Wallet Publik ($selectedChain)") },
            placeholder = { Text("Tempel alamat publik wallet (watch-only)", color = TextSubtle) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = InvestmentFormFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_onchain_wallet_address")
        )
    }
}
