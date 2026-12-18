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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountWallet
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
import com.example.util.CurrencyHelper
import com.example.util.LiveCryptoSearchResult
import com.example.util.LiveGoldPriceResult
import com.example.util.LiveMutualFundProduct
import com.example.util.LiveStockSearchResult
import com.example.util.StockMarketRegion
import com.example.util.ThousandsSeparatorVisualTransformation
import java.util.Locale
import kotlin.math.roundToLong

@Composable
fun InvestmentFormFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentBlue,
    unfocusedBorderColor = DarkCardBorder,
    focusedTextColor = TextWhite,
    unfocusedTextColor = TextWhite,
    focusedContainerColor = DarkSurfaceElevated,
    unfocusedContainerColor = DarkSurfaceElevated,
    focusedLabelColor = AccentBlue,
    unfocusedLabelColor = TextMuted
)

@Composable
fun LiveStockSearchSection(
    selectedMarket: StockMarketRegion,
    searchQuery: String,
    results: List<LiveStockSearchResult>,
    isLoading: Boolean,
    selectedTicker: String,
    onSelectMarket: (StockMarketRegion) -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectStock: (LiveStockSearchResult) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Pasar Saham",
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
            StockMarketRegion.entries.forEach { region ->
                val selected = region == selectedMarket
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                    border = BorderStroke(1.dp, if (selected) AccentBlue else DarkCardBorder),
                    modifier = Modifier
                        .clickable { onSelectMarket(region) }
                        .testTag("chip_stock_market_${region.code}")
                ) {
                    Text(
                        text = region.label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) TextWhite else TextMuted,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            label = { Text("Cari Saham Live (${selectedMarket.code})") },
            placeholder = { Text("Ketik kode atau nama emiten, misal BBRI, BBCA, AAPL", color = TextSubtle) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Cari saham",
                    tint = AccentBlue
                )
            },
            trailingIcon = {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = AccentBlue
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = InvestmentFormFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_live_stock_search")
        )

        if (results.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (searchQuery.isBlank()) {
                        "Daftar Saham ${selectedMarket.code} (${results.size} emiten)"
                    } else {
                        "Hasil pencarian (${results.size} emiten)"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkBackground,
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .padding(6.dp)
                            .testTag("list_live_stock_results")
                    ) {
                        itemsIndexed(results, key = { idx, item -> "${item.marketCode}_${item.ticker}_$idx" }) { idx, item ->
                            val isMatch = selectedTicker.equals(item.ticker, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { onSelectStock(item) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .testTag("live_stock_result_${item.ticker}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isMatch) AccentBlue.copy(alpha = 0.25f) else DarkSurfaceElevated,
                                        border = BorderStroke(0.8.dp, if (isMatch) AccentBlue else DarkCardBorder)
                                    ) {
                                        Text(
                                            text = item.ticker.take(6),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isMatch) AccentBlue else TextWhite,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.companyName,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = "${item.ticker} · ${item.exchange}",
                                                fontSize = 10.5.sp,
                                                color = TextMuted
                                            )
                                            if (item.isLiveFromServer) {
                                                Text(
                                                    text = "• LIVE",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = IncomeGreen
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Column(horizontalAlignment = Alignment.End) {
                                    if (item.idrPrice > 0.0) {
                                        Text(
                                            text = CurrencyHelper.formatRupiah(item.idrPrice),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextWhite
                                        )
                                        if (item.currency != "IDR" && item.nativePrice > 0.0) {
                                            Text(
                                                text = "${item.currency} ${String.format(Locale.US, "%.2f", item.nativePrice)}",
                                                fontSize = 10.sp,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    if (item.changePercent != 0.0) {
                                        val cColor = if (item.changePercent >= 0.0) IncomeGreen else ExpenseRed
                                        Text(
                                            text = String.format(Locale.US, "%+.2f%%", item.changePercent),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = cColor
                                        )
                                    }
                                }
                            }
                            if (idx < results.lastIndex) {
                                HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }
        } else if (!isLoading && searchQuery.isNotBlank()) {
            Text(
                text = "Emiten tidak ditemukan di katalog ${selectedMarket.code}. Kamu tetap bisa isi nama/kode manual di bawah.",
                fontSize = 11.5.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
fun LiveMutualFundSearchSection(
    selectedFilterType: InvestmentAssetType?,
    searchQuery: String,
    results: List<LiveMutualFundProduct>,
    isLoading: Boolean,
    selectedProductCode: String,
    onSelectFilterType: (InvestmentAssetType?) -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectProduct: (LiveMutualFundProduct) -> Unit
) {
    val mfTypes = listOf<Pair<String, InvestmentAssetType?>>(
        "Semua jenis" to null,
        "Pasar Uang" to InvestmentAssetType.REKSADANA_PASAR_UANG,
        "Pendapatan Tetap" to InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP,
        "Saham" to InvestmentAssetType.REKSADANA_SAHAM,
        "Campuran" to InvestmentAssetType.REKSADANA_CAMPURAN
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            mfTypes.forEach { (label, type) ->
                val selected = selectedFilterType == type
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) AccentBlue.copy(alpha = 0.2f) else DarkSurfaceElevated,
                    border = BorderStroke(1.dp, if (selected) AccentBlue else DarkCardBorder),
                    modifier = Modifier.clickable { onSelectFilterType(type) }
                ) {
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) TextWhite else TextMuted,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                    )
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            label = { Text("Cari Nama Produk atau Manajer Investasi") },
            placeholder = { Text("Contoh: Majoris, Sucorinvest, Batavia, Manulife", color = TextSubtle) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Cari reksa dana",
                    tint = AccentBlue
                )
            },
            trailingIcon = {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = AccentBlue
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = InvestmentFormFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_live_mutual_fund_search")
        )

        if (results.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (searchQuery.isBlank()) {
                        "Daftar Reksa Dana Pasardana & Bibit (${results.size} produk)"
                    } else {
                        "Hasil pencarian (${results.size} produk)"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkBackground,
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .padding(6.dp)
                            .testTag("list_live_mf_results")
                    ) {
                        itemsIndexed(results, key = { idx, prod -> "${prod.productId}_${prod.productCode}_$idx" }) { idx, prod ->
                            val isMatch = selectedProductCode.equals(prod.productCode, ignoreCase = true)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { onSelectProduct(prod) }
                                    .padding(horizontal = 10.dp, vertical = 9.dp)
                                    .testTag("live_mf_result_${prod.productCode}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = prod.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMatch) AccentBlue else TextWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (prod.investmentManager.isNotBlank()) {
                                            Text(
                                                text = prod.investmentManager,
                                                fontSize = 10.5.sp,
                                                color = TextMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "NAB ${CurrencyHelper.formatUnitPrice(prod.navPrice)}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = IncomeGreen
                                        )
                                        Text(
                                            text = if (prod.isLiveFromServer) "Live · ${prod.navDateLabel}" else prod.navDateLabel,
                                            fontSize = 9.5.sp,
                                            color = TextSubtle
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = DarkSurfaceElevated
                                    ) {
                                        Text(
                                            text = prod.productCode,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextMuted,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = AccentBlue.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = prod.assetType.shortLabel,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AccentBlue,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (prod.isSyariah) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = IncomeGreenSoft
                                        ) {
                                            Text(
                                                text = "Syariah",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = IncomeGreen,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (prod.return1YPercent != 0.0) {
                                        val rColor = if (prod.return1YPercent >= 0.0) IncomeGreen else ExpenseRed
                                        Text(
                                            text = String.format(Locale.US, "1Y %+.2f%%", prod.return1YPercent),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = rColor
                                        )
                                    }
                                }
                            }
                            if (idx < results.lastIndex) {
                                HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }
        } else if (!isLoading && searchQuery.isNotBlank()) {
            Text(
                text = "Produk reksa dana tidak ditemukan. Kamu tetap bisa isi nama produk manual di bawah.",
                fontSize = 11.5.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
fun LiveCryptoSearchSection(
    searchQuery: String,
    results: List<LiveCryptoSearchResult>,
    isLoading: Boolean,
    selectedSymbol: String,
    onQueryChange: (String) -> Unit,
    onSelectCoin: (LiveCryptoSearchResult) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            label = { Text("Cari Koin / Token Crypto Live") },
            placeholder = { Text("Cari BTC, ETH, SOL, XRP, atau nama koin", color = TextSubtle) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Cari crypto",
                    tint = AccentBlue
                )
            },
            trailingIcon = {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = AccentBlue
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = InvestmentFormFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_live_crypto_search")
        )

        if (results.isNotEmpty() && searchQuery.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkBackground,
                border = BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(6.dp)) {
                    results.take(5).forEachIndexed { idx, coin ->
                        val isMatch = selectedSymbol.equals(coin.symbol, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCoin(coin) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("live_crypto_result_${coin.symbol}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isMatch) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated
                                ) {
                                    Text(
                                        text = coin.symbol.take(6),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isMatch) AccentBlue else TextWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = coin.name,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (coin.isLiveFromServer) "CoinGecko Live" else "Referensi Koin",
                                        fontSize = 10.sp,
                                        color = if (coin.isLiveFromServer) IncomeGreen else TextMuted
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                if (coin.idrPrice > 0.0) {
                                    Text(
                                        text = CurrencyHelper.formatUnitPrice(coin.idrPrice),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextWhite
                                    )
                                }
                                if (coin.change24hPercent != 0.0) {
                                    val cColor = if (coin.change24hPercent >= 0.0) IncomeGreen else ExpenseRed
                                    Text(
                                        text = String.format(Locale.US, "%+.2f%% (24J)", coin.change24hPercent),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cColor
                                    )
                                }
                            }
                        }
                        if (idx < results.take(5).lastIndex) {
                            HorizontalDivider(color = DarkCardBorder.copy(alpha = 0.45f))
                        }
                    }
                }
            }
        } else if (results.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                results.take(7).forEach { coin ->
                    val isMatch = selectedSymbol.equals(coin.symbol, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isMatch) AccentBlue.copy(alpha = 0.22f) else DarkBackground,
                        border = BorderStroke(1.dp, if (isMatch) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .clickable { onSelectCoin(coin) }
                            .testTag("live_crypto_chip_${coin.symbol}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = coin.symbol,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMatch) AccentBlue else TextWhite
                            )
                            if (coin.idrPrice > 0.0) {
                                Text(
                                    text = CurrencyHelper.formatCompactRupiah(coin.idrPrice),
                                    fontSize = 10.sp,
                                    color = if (coin.isLiveFromServer) IncomeGreen else TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoldLiveBannerAndBrands(
    selectedBrand: String,
    goldPrice: LiveGoldPriceResult?,
    isFetchingGold: Boolean,
    onSelectBrand: (String) -> Unit,
    onRefreshGoldPrice: () -> Unit,
    onApplyGoldPrice: (Double) -> Unit
) {
    val brands = listOf("Emas Antam", "Emas UBS", "Emas Galeri 24", "Pegadaian", "Lainnya")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Merek / Penyedia Emas",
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
            brands.forEach { brand ->
                val selected = selectedBrand.equals(brand, ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                    border = BorderStroke(1.dp, if (selected) AccentBlue else DarkCardBorder),
                    modifier = Modifier.clickable { onSelectBrand(brand) }
                ) {
                    Text(
                        text = brand,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) TextWhite else TextMuted,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = DarkBackground,
            border = BorderStroke(1.dp, DarkCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = if (goldPrice?.isLiveFromServer == true) IncomeGreen else AccentBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = goldPrice?.sourceLabel ?: "Harga Emas Spot / gram",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isFetchingGold) "Mengambil harga live..."
                        else CurrencyHelper.formatUnitPrice(goldPrice?.pricePerGramIdr ?: 1_520_000.0) + " / gr",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWhite
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkSurfaceElevated,
                        border = BorderStroke(0.8.dp, DarkCardBorder),
                        modifier = Modifier.clickable { onRefreshGoldPrice() }
                    ) {
                        Box(modifier = Modifier.padding(7.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Muat ulang harga emas",
                                tint = AccentBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (goldPrice != null && goldPrice.pricePerGramIdr > 0.0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AccentBlue.copy(alpha = 0.2f),
                            border = BorderStroke(0.8.dp, AccentBlue),
                            modifier = Modifier.clickable { onApplyGoldPrice(goldPrice.pricePerGramIdr) }
                        ) {
                            Text(
                                text = "Pakai Harga",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InvestmentWalletDeductSection(
    wallets: List<AccountWallet>,
    selectedWalletName: String?,
    adminFeeDigits: String,
    onSelectWallet: (String?) -> Unit,
    onAdminFeeChange: (String) -> Unit,
    adminFeeAsExpense: Boolean = false,
    onAdminFeeAsExpenseChange: ((Boolean) -> Unit)? = null,
    sectionTitle: String = "Potong dari dompet?",
    noneLabel: String = "Ga usah"
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (wallets.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = AccentBlue,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = sectionTitle,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextWhite
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val noDeductSelected = selectedWalletName == null
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (noDeductSelected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                    border = BorderStroke(1.dp, if (noDeductSelected) AccentBlue else DarkCardBorder),
                    modifier = Modifier
                        .clickable { onSelectWallet(null) }
                        .testTag("chip_deduct_wallet_NONE")
                ) {
                    Text(
                        text = noneLabel,
                        fontSize = 12.sp,
                        fontWeight = if (noDeductSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (noDeductSelected) TextWhite else TextMuted,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }

                wallets.forEach { wallet ->
                    val selected = selectedWalletName.equals(wallet.name, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) AccentBlue.copy(alpha = 0.22f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (selected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .clickable { onSelectWallet(if (selected) null else wallet.name) }
                            .testTag("chip_deduct_wallet_${wallet.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = AccentBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = "${wallet.name} (${CurrencyHelper.formatCompactRupiah(wallet.balance)})",
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) TextWhite else TextMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (selectedWalletName != null || onAdminFeeAsExpenseChange != null) {
            OutlinedTextField(
                value = adminFeeDigits,
                onValueChange = { raw -> onAdminFeeChange(raw.filter { it.isDigit() }.take(10)) },
                label = { Text("Biaya Admin / Broker (Opsional)") },
                prefix = { Text("Rp ", color = TextMuted, fontWeight = FontWeight.SemiBold) },
                placeholder = { Text("0", color = TextSubtle) },
                visualTransformation = ThousandsSeparatorVisualTransformation('.'),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = InvestmentFormFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_investment_admin_fee")
            )

            val parsedFee = adminFeeDigits.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            if (onAdminFeeAsExpenseChange != null && parsedFee > 0.0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkBackground,
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAdminFeeAsExpenseChange(!adminFeeAsExpense) }
                        .testTag("checkbox_admin_fee_as_expense")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = adminFeeAsExpense,
                            onCheckedChange = onAdminFeeAsExpenseChange,
                            colors = CheckboxDefaults.colors(
                                checkedColor = AccentBlue,
                                uncheckedColor = TextMuted
                            )
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Catat biaya admin sebagai pengeluaran",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextWhite
                            )
                            Text(
                                text = if (adminFeeAsExpense) {
                                    "Biaya dicatat ke kategori Investasi / Biaya Admin (tidak mengubah harga rata-rata)."
                                } else {
                                    "Biaya dimasukkan ke modal beli sehingga harga entry rata-rata lebih akurat."
                                },
                                fontSize = 10.5.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
