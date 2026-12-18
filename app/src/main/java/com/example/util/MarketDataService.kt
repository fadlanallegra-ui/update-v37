package com.example.util

import android.util.Log
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentAssetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.abs

enum class StockMarketRegion(
    val code: String,
    val label: String,
    val currency: String,
    val tvScannerSlug: String,
    val tvExchangeFilter: String,
    val yahooSuffix: String,
    val supportsLotUnit: Boolean
) {
    IDX("IDX", "Indonesia (IDX)", "IDR", "indonesia", "IDX", ".JK", true),
    US("US", "US", "USD", "america", "NASDAQ", "", false),
    MY("MY", "Malaysia", "MYR", "malaysia", "MYX", ".KL", false),
    PH("PH", "Filipina", "PHP", "philippines", "PSE", ".PS", false);

    companion object {
        fun fromCode(code: String?): StockMarketRegion {
            val upper = code?.trim()?.uppercase() ?: "IDX"
            return entries.firstOrNull { it.code == upper } ?: IDX
        }
    }
}

data class LiveStockSearchResult(
    val ticker: String,
    val companyName: String,
    val exchange: String,
    val marketCode: String,
    val nativePrice: Double = 0.0,
    val currency: String = "IDR",
    val idrPrice: Double = 0.0,
    val changePercent: Double = 0.0,
    val isLiveFromServer: Boolean = false
)

data class LiveMutualFundProduct(
    val productId: String,
    val productCode: String,
    val name: String,
    val investmentManager: String,
    val assetType: InvestmentAssetType,
    val isSyariah: Boolean = false,
    val navPrice: Double,
    val navDateLabel: String = "",
    val return1YPercent: Double = 0.0,
    val isLiveFromServer: Boolean = false
)

data class LiveCryptoSearchResult(
    val coinId: String,
    val symbol: String,
    val name: String,
    val idrPrice: Double = 0.0,
    val usdPrice: Double = 0.0,
    val change24hPercent: Double = 0.0,
    val isLiveFromServer: Boolean = false
)

data class LiveGoldPriceResult(
    val pricePerGramIdr: Double,
    val change24hPercent: Double = 0.0,
    val sourceLabel: String = "XAU/IDR",
    val isLiveFromServer: Boolean = false
)

data class PortfolioLivePriceUpdate(
    val assetId: String,
    val newPriceIdr: Double,
    val dailyChangePercent: Double,
    val syncedAt: Long
)

object MarketDataService {

    private const val TAG = "MarketDataService"
    private const val TROY_OZ_TO_GRAM = 31.1034768
    private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(14, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    private val fxRateToIdrCache = ConcurrentHashMap<String, Double>().apply {
        put("IDR", 1.0)
        put("USD", 18_425.0)
        put("MYR", 4_414.4)
        put("PHP", 286.6)
    }

    private var cachedMutualFunds: List<LiveMutualFundProduct> = emptyList()
    private var lastMutualFundFetchAt: Long = 0L

    private val cachedMarketStocks = ConcurrentHashMap<StockMarketRegion, Pair<Long, List<LiveStockSearchResult>>>()

    private var cachedGoldResult: LiveGoldPriceResult? = null
    private var lastGoldFetchAt: Long = 0L

    val fallbackGlobalStocks: List<LiveStockSearchResult>
        get() = MarketCatalogData.curatedGlobalStocks

    val fallbackMutualFunds: List<LiveMutualFundProduct>
        get() = MarketCatalogData.curatedBibitMutualFunds

    val fallbackCryptoCoins: List<LiveCryptoSearchResult> = listOf(
        LiveCryptoSearchResult("bitcoin", "BTC", "Bitcoin", 1_650_000_000.0, 101_200.0, 0.0, false),
        LiveCryptoSearchResult("ethereum", "ETH", "Ethereum", 58_500_000.0, 3_590.0, 0.0, false),
        LiveCryptoSearchResult("solana", "SOL", "Solana", 3_420_000.0, 210.0, 0.0, false),
        LiveCryptoSearchResult("tether", "USDT", "Tether USDt", 16_300.0, 1.0, 0.0, false),
        LiveCryptoSearchResult("binancecoin", "BNB", "BNB", 11_400_000.0, 700.0, 0.0, false),
        LiveCryptoSearchResult("ripple", "XRP", "XRP", 39_100.0, 2.4, 0.0, false),
        LiveCryptoSearchResult("cardano", "ADA", "Cardano", 17_100.0, 1.05, 0.0, false),
        LiveCryptoSearchResult("dogecoin", "DOGE", "Dogecoin", 6_150.0, 0.38, 0.0, false)
    )

    suspend fun getFxRateToIdr(currencyCode: String): Double = withContext(Dispatchers.IO) {
        val cur = currencyCode.trim().uppercase()
        if (cur == "IDR" || cur.isBlank()) return@withContext 1.0

        val yahooPair = "${cur}IDR=X"
        val yahooRate = fetchYahooChartPrice(yahooPair)?.first
        if (yahooRate != null && yahooRate > 0.0) {
            fxRateToIdrCache[cur] = yahooRate
            return@withContext yahooRate
        }

        val tvSymbol = "FX_IDC:${cur}IDR"
        val tvRate = fetchTradingViewSingleScan("global", tvSymbol)?.nativePrice
        if (tvRate != null && tvRate > 0.0) {
            fxRateToIdrCache[cur] = tvRate
            return@withContext tvRate
        }

        fxRateToIdrCache[cur] ?: 1.0
    }

    fun getInstantStocks(
        query: String,
        marketRegion: StockMarketRegion
    ): List<LiveStockSearchResult> {
        val cleanQuery = query.trim()
        val cached = cachedMarketStocks[marketRegion]?.second.orEmpty()
        val merged = linkedMapOf<String, LiveStockSearchResult>()
        cached.forEach { merged[it.ticker.uppercase()] = it }
        fallbackGlobalStocks.filter { it.marketCode == marketRegion.code }.forEach { item ->
            val k = item.ticker.uppercase()
            if (!merged.containsKey(k)) {
                merged[k] = item
            }
        }
        return merged.values.filter {
            cleanQuery.isBlank() ||
                it.ticker.contains(cleanQuery, ignoreCase = true) ||
                it.companyName.contains(cleanQuery, ignoreCase = true)
        }
    }

    fun getInstantMutualFunds(
        query: String,
        typeFilter: InvestmentAssetType? = null
    ): List<LiveMutualFundProduct> {
        val cleanQuery = query.trim()
        val merged = linkedMapOf<String, LiveMutualFundProduct>()
        fun normKey(name: String) = name.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
        cachedMutualFunds.forEach { merged[normKey(it.name)] = it }
        fallbackMutualFunds.forEach { curated ->
            val k = normKey(curated.name)
            if (!merged.containsKey(k)) {
                merged[k] = curated
            }
        }
        return merged.values.filter { item ->
            val matchType = typeFilter == null || item.assetType == typeFilter
            val matchQuery = cleanQuery.isBlank() ||
                item.name.contains(cleanQuery, ignoreCase = true) ||
                item.investmentManager.contains(cleanQuery, ignoreCase = true) ||
                item.productCode.contains(cleanQuery, ignoreCase = true)
            matchType && matchQuery
        }
    }

    suspend fun searchStocks(
        query: String,
        marketRegion: StockMarketRegion
    ): List<LiveStockSearchResult> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        val fxRate = if (marketRegion.currency == "IDR") 1.0 else getFxRateToIdr(marketRegion.currency)
        val merged = linkedMapOf<String, LiveStockSearchResult>()
        val now = System.currentTimeMillis()

        // 0. Broad market scan cache (full IDX all ~960+ issuers from TradingView + Pasardana.id, US/MY/PH live)
        val cachedEntry = cachedMarketStocks[marketRegion]
        val broadScanList = if (cachedEntry != null && (now - cachedEntry.first) < 45_000L && cachedEntry.second.isNotEmpty()) {
            cachedEntry.second.map {
                it.copy(idrPrice = if (marketRegion.currency == "IDR") it.nativePrice else it.nativePrice * fxRate)
            }
        } else {
            val (tvScanned, pasardanaIdx) = coroutineScope {
                val tvDeferred = async { fetchTradingViewBroadMarketScan(marketRegion, fxRate) }
                val pdDeferred = async {
                    if (marketRegion == StockMarketRegion.IDX) fetchPasardanaStocks() else emptyList()
                }
                tvDeferred.await() to pdDeferred.await()
            }
            val combinedMap = linkedMapOf<String, LiveStockSearchResult>()
            // Pasardana provides complete 960+ IDX roster (with EOD close); TradingView overrides with real-time intraday quotes
            pasardanaIdx.forEach { item ->
                combinedMap[item.ticker.uppercase()] = item
            }
            tvScanned.forEach { item ->
                val k = item.ticker.uppercase()
                val existing = combinedMap[k]
                combinedMap[k] = if (existing != null && item.companyName.isBlank()) {
                    item.copy(companyName = existing.companyName)
                } else {
                    item
                }
            }
            if (marketRegion == StockMarketRegion.IDX && combinedMap.size < 850) {
                val idxOfficial = fetchIdxOfficialStocks()
                idxOfficial.forEach { item ->
                    val k = item.ticker.uppercase()
                    if (!combinedMap.containsKey(k)) {
                        combinedMap[k] = item
                    } else if (combinedMap[k]!!.nativePrice <= 0.0 && item.nativePrice > 0.0) {
                        combinedMap[k] = item
                    }
                }
            }
            val fetched = combinedMap.values.toList()
            if (fetched.isNotEmpty()) {
                cachedMarketStocks[marketRegion] = now to fetched
            }
            fetched
        }

        if (cleanQuery.isBlank()) {
            broadScanList.forEach { item ->
                merged[item.ticker.uppercase()] = item
            }
        } else {
            broadScanList.filter {
                it.ticker.contains(cleanQuery, ignoreCase = true) ||
                    it.companyName.contains(cleanQuery, ignoreCase = true)
            }.forEach { item ->
                merged[item.ticker.uppercase()] = item
            }

            // 1. Live TradingView Symbol Search v3 when user types a specific query
            try {
                val encoded = URLEncoder.encode(cleanQuery, "UTF-8")
                val exchParam = when (marketRegion) {
                    StockMarketRegion.IDX -> "&exchange=IDX"
                    StockMarketRegion.MY -> "&exchange=MYX"
                    StockMarketRegion.PH -> "&exchange=PSE"
                    StockMarketRegion.US -> ""
                }
                val url = "https://symbol-search.tradingview.com/symbol_search/v3/?text=$encoded&hl=0&lang=en&search_type=stocks&domain=production$exchParam"
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", USER_AGENT)
                    .header("Origin", "https://www.tradingview.com")
                    .header("Referer", "https://www.tradingview.com/")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body?.string().orEmpty()
                        val parsed = parseTradingViewSearchJson(body, marketRegion, fxRate)
                        parsed.forEach { item ->
                            val k = item.ticker.uppercase()
                            if (!merged.containsKey(k)) {
                                merged[k] = item
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.d(TAG, "TradingView search failed: ${e.message}")
            }
        }

        // Merge curated catalog entries for the selected market & query so full IDX/global list is always discoverable
        val curatedMatches = fallbackGlobalStocks
            .filter { it.marketCode == marketRegion.code }
            .filter {
                cleanQuery.isBlank() ||
                    it.ticker.contains(cleanQuery, ignoreCase = true) ||
                    it.companyName.contains(cleanQuery, ignoreCase = true)
            }
        curatedMatches.forEach { curated ->
            val key = curated.ticker.uppercase()
            if (!merged.containsKey(key)) {
                merged[key] = curated.copy(
                    idrPrice = if (marketRegion.currency == "IDR") curated.nativePrice else curated.nativePrice * fxRate
                )
            }
        }

        // 2. Quote any unpriced matched tickers via TradingView batch scan (chunked up to 100 tickers)
        val tickersToQuote = merged.values
            .filter { it.nativePrice <= 0.0 || !it.isLiveFromServer }
            .map { it.ticker.uppercase() }
            .take(100)
            .ifEmpty {
                if (cleanQuery.length in 1..6 && merged.isEmpty()) listOf(cleanQuery.uppercase()) else emptyList()
            }

        if (tickersToQuote.isNotEmpty()) {
            val fullSymbols = tickersToQuote.map { code ->
                val prefix = merged[code]?.exchange?.takeIf { it.isNotBlank() } ?: marketRegion.tvExchangeFilter
                "$prefix:$code"
            }
            val liveQuotes = fetchTradingViewBatchScan(marketRegion.tvScannerSlug, fullSymbols)
            liveQuotes.forEach { (_, scanItem) ->
                val key = scanItem.ticker.uppercase()
                val existing = merged[key]
                val native = scanItem.nativePrice
                val idr = native * fxRate
                merged[key] = LiveStockSearchResult(
                    ticker = key,
                    companyName = scanItem.companyName.ifBlank { existing?.companyName ?: key },
                    exchange = scanItem.exchange.ifBlank { existing?.exchange ?: marketRegion.tvExchangeFilter },
                    marketCode = marketRegion.code,
                    nativePrice = native,
                    currency = marketRegion.currency,
                    idrPrice = idr,
                    changePercent = scanItem.changePercent,
                    isLiveFromServer = true
                )
            }
        }

        // 3. Direct exact ticker lookup via Yahoo Chart if user typed exact code not yet priced live
        if (cleanQuery.length in 1..8) {
            val upperCode = cleanQuery.uppercase().filter { it.isLetterOrDigit() }
            if (upperCode.isNotBlank() && !(merged[upperCode]?.isLiveFromServer ?: false)) {
                val yahooSymbol = "$upperCode${marketRegion.yahooSuffix}"
                val yahooQuote = fetchYahooChartDetailed(yahooSymbol)
                if (yahooQuote != null && yahooQuote.first > 0.0) {
                    val existing = merged[upperCode]
                    merged[upperCode] = LiveStockSearchResult(
                        ticker = upperCode,
                        companyName = yahooQuote.third.ifBlank { existing?.companyName ?: upperCode },
                        exchange = marketRegion.tvExchangeFilter,
                        marketCode = marketRegion.code,
                        nativePrice = yahooQuote.first,
                        currency = marketRegion.currency,
                        idrPrice = yahooQuote.first * fxRate,
                        changePercent = yahooQuote.second,
                        isLiveFromServer = true
                    )
                }
            }
        }

        if (merged.isNotEmpty()) {
            return@withContext merged.values.sortedWith(
                compareByDescending<LiveStockSearchResult> {
                    cleanQuery.isNotBlank() && it.ticker.equals(cleanQuery, ignoreCase = true)
                }.thenByDescending { it.isLiveFromServer }
            )
        }

        curatedMatches
    }

    suspend fun fetchStockQuote(
        ticker: String,
        marketCode: String
    ): LiveStockSearchResult? = withContext(Dispatchers.IO) {
        val region = StockMarketRegion.fromCode(marketCode)
        val cleanCode = ticker.trim().uppercase()
            .substringAfter(":")
            .removeSuffix(".JK")
            .removeSuffix(".KL")
            .removeSuffix(".PS")
        if (cleanCode.isBlank()) return@withContext null

        val fxRate = if (region.currency == "IDR") 1.0 else getFxRateToIdr(region.currency)
        val exchangesToTry = when (region) {
            StockMarketRegion.US -> listOf("NASDAQ:$cleanCode", "NYSE:$cleanCode", "AMEX:$cleanCode")
            else -> listOf("${region.tvExchangeFilter}:$cleanCode")
        }

        val scanResult = fetchTradingViewBatchScan(region.tvScannerSlug, exchangesToTry)
            .values
            .firstOrNull { it.nativePrice > 0.0 }
        if (scanResult != null) {
            return@withContext LiveStockSearchResult(
                ticker = cleanCode,
                companyName = scanResult.companyName.ifBlank { cleanCode },
                exchange = scanResult.exchange.ifBlank { region.tvExchangeFilter },
                marketCode = region.code,
                nativePrice = scanResult.nativePrice,
                currency = region.currency,
                idrPrice = scanResult.nativePrice * fxRate,
                changePercent = scanResult.changePercent,
                isLiveFromServer = true
            )
        }

        val yahooSym = if (region == StockMarketRegion.US) cleanCode.replace(".", "-") else "$cleanCode${region.yahooSuffix}"
        val yahooQuote = fetchYahooChartDetailed(yahooSym)
        if (yahooQuote != null && yahooQuote.first > 0.0) {
            return@withContext LiveStockSearchResult(
                ticker = cleanCode,
                companyName = yahooQuote.third.ifBlank { cleanCode },
                exchange = region.tvExchangeFilter,
                marketCode = region.code,
                nativePrice = yahooQuote.first,
                currency = region.currency,
                idrPrice = yahooQuote.first * fxRate,
                changePercent = yahooQuote.second,
                isLiveFromServer = true
            )
        }

        if (region == StockMarketRegion.IDX) {
            val pdStock = fetchPasardanaStocks().firstOrNull { it.ticker.equals(cleanCode, ignoreCase = true) && it.idrPrice > 0.0 }
            if (pdStock != null) return@withContext pdStock
        }

        null
    }

    suspend fun searchMutualFunds(
        query: String,
        typeFilter: InvestmentAssetType? = null
    ): List<LiveMutualFundProduct> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        val now = System.currentTimeMillis()
        val hasFreshLiveCache = cachedMutualFunds.any { it.isLiveFromServer } && (now - lastMutualFundFetchAt) < 90_000L
        val baseCatalog = if (hasFreshLiveCache) {
            cachedMutualFunds
        } else {
            val fullRemoteList = fetchMutualFundsFromServer("")
            if (fullRemoteList.any { it.isLiveFromServer }) {
                cachedMutualFunds = fullRemoteList
                lastMutualFundFetchAt = now
                fullRemoteList
            } else if (cachedMutualFunds.isNotEmpty()) {
                cachedMutualFunds
            } else {
                fallbackMutualFunds
            }
        }

        val baseMerged = linkedMapOf<String, LiveMutualFundProduct>()
        baseCatalog.forEach { item ->
            val k = normMutualFundKey(item.name)
            val cur = baseMerged[k]
            if (cur == null || (!cur.isLiveFromServer && item.isLiveFromServer)) {
                baseMerged[k] = item
            }
        }
        fallbackMutualFunds.forEach { curated ->
            val k = normMutualFundKey(curated.name)
            if (!baseMerged.containsKey(k)) baseMerged[k] = curated
        }
        val guaranteedCatalog = baseMerged.values.toList()

        val effectiveCatalog = if (cleanQuery.length < 2) {
            guaranteedCatalog
        } else {
            val localLiveMatchesCount = guaranteedCatalog.count {
                it.isLiveFromServer &&
                    (typeFilter == null || it.assetType == typeFilter) &&
                    (it.name.contains(cleanQuery, ignoreCase = true) ||
                        it.investmentManager.contains(cleanQuery, ignoreCase = true) ||
                        it.productCode.contains(cleanQuery, ignoreCase = true))
            }
            val liveCachedCount = cachedMutualFunds.count { it.isLiveFromServer }
            // Skip extra round-trip only when rich live coverage (>= 700 live items) already matched live locally
            if (liveCachedCount >= 700 && lastMutualFundFetchAt > 0L && localLiveMatchesCount >= 3) {
                guaranteedCatalog
            } else {
                val keywordRemote = fetchMutualFundsFromServer(cleanQuery)
                if (keywordRemote.isEmpty()) {
                    guaranteedCatalog
                } else {
                    val combined = linkedMapOf<String, LiveMutualFundProduct>()
                    keywordRemote.forEach { item ->
                        val k = normMutualFundKey(item.name)
                        val cur = combined[k]
                        if (cur == null || (!cur.isLiveFromServer && item.isLiveFromServer)) {
                            combined[k] = item
                        }
                    }
                    guaranteedCatalog.forEach { item ->
                        val k = normMutualFundKey(item.name)
                        val cur = combined[k]
                        if (cur == null || (!cur.isLiveFromServer && item.isLiveFromServer)) {
                            combined[k] = item
                        }
                    }
                    combined.values.toList().also { mergedAll ->
                        cachedMutualFunds = mergedAll
                    }
                }
            }
        }

        effectiveCatalog.filter { item ->
            val matchType = typeFilter == null || item.assetType == typeFilter
            val matchQuery = cleanQuery.isBlank() ||
                item.name.contains(cleanQuery, ignoreCase = true) ||
                item.investmentManager.contains(cleanQuery, ignoreCase = true) ||
                item.productCode.contains(cleanQuery, ignoreCase = true)
            matchType && matchQuery
        }.ifEmpty {
            fallbackMutualFunds.filter { item ->
                val matchType = typeFilter == null || item.assetType == typeFilter
                val matchQuery = cleanQuery.isBlank() ||
                    item.name.contains(cleanQuery, ignoreCase = true) ||
                    item.investmentManager.contains(cleanQuery, ignoreCase = true) ||
                    item.productCode.contains(cleanQuery, ignoreCase = true)
                matchType && matchQuery
            }
        }
    }

    private fun normMutualFundKey(name: String): String {
        val stripped = name.trim().lowercase(Locale.US)
            .replace(Regex("^reksa\\s*dana\\s*(syariah\\s*|indeks\\s*|saham\\s*|pasar\\s*uang\\s*|pendapatan\\s*tetap\\s*|campuran\\s*)?"), "")
            .replace(Regex("^rd\\s*(syariah\\s*)?"), "")
        return stripped.replace(Regex("[^a-z0-9]"), "")
    }

    private fun extractShareClassToken(name: String): String? {
        val match = Regex("kelas\\s*([a-z0-9]+)", RegexOption.IGNORE_CASE).find(name) ?: return null
        return "kelas${match.groupValues[1].lowercase(Locale.US)}"
    }

    fun findBestMutualFundMatch(
        targetName: String,
        targetCode: String = "",
        targetId: String = "",
        candidates: List<LiveMutualFundProduct>
    ): LiveMutualFundProduct? {
        if (candidates.isEmpty()) return null
        val cleanName = targetName.trim()
        val normTarget = normMutualFundKey(cleanName)
        val targetShareClass = extractShareClassToken(cleanName)
        val cleanCode = targetCode.trim()
        val cleanId = targetId.trim()

        // 1. Exact normalized name match (ignoring "Reksa Dana" prefix and punctuation, keeping share class)
        if (normTarget.isNotBlank()) {
            candidates.firstOrNull { normMutualFundKey(it.name) == normTarget }?.let { return it }
        }

        // 2. Exact productId / productCode match (when code isn't a synthetic RD_ placeholder, or share class agrees)
        if (cleanId.isNotBlank() && !cleanId.startsWith("RD_", ignoreCase = true)) {
            candidates.firstOrNull {
                it.productId.equals(cleanId, ignoreCase = true) ||
                    it.productCode.equals(cleanId, ignoreCase = true)
            }?.let { return it }
        }
        if (cleanCode.isNotBlank() && !cleanCode.startsWith("PD", ignoreCase = true)) {
            val codeMatches = candidates.filter {
                it.productCode.equals(cleanCode, ignoreCase = true) ||
                    it.productId.equals(cleanCode, ignoreCase = true)
            }
            if (codeMatches.isNotEmpty()) {
                val bestCode = if (targetShareClass != null) {
                    codeMatches.firstOrNull { extractShareClassToken(it.name) == targetShareClass }
                        ?: codeMatches.firstOrNull { normMutualFundKey(it.name).contains(normTarget.take(10)) }
                } else {
                    codeMatches.first()
                }
                if (bestCode != null) return bestCode
            }
        }

        // 3. Token similarity match strictly respecting share class (Kelas A != Kelas O)
        val stopWords = setOf("reksa", "dana", "rd", "pt", "investments", "investment", "asset", "management")
        val targetTokens = cleanName.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in stopWords }
            .toSet()
        if (targetTokens.isEmpty()) return null

        return candidates.mapNotNull { cand ->
            val candClass = extractShareClassToken(cand.name)
            if (targetShareClass != null && candClass != null && candClass != targetShareClass) {
                return@mapNotNull null
            }
            val candTokens = cand.name.lowercase(Locale.US)
                .replace(Regex("[^a-z0-9\\s]"), " ")
                .split(Regex("\\s+"))
                .filter { tok ->
                    tok.length >= 2 &&
                        tok !in stopWords &&
                        !(targetShareClass == null && tok == "kelas")
                }
                .toSet()
            val overlap = targetTokens.intersect(candTokens).size
            val minNeeded = (targetTokens.size * 2 + 2) / 3 // >= ~67% tokens match
            if (overlap >= minNeeded) {
                val score = overlap * 10 - kotlin.math.abs(candTokens.size - targetTokens.size) +
                    if (cand.isLiveFromServer) 5 else 0
                cand to score
            } else null
        }.maxByOrNull { it.second }?.first
    }

    suspend fun fetchLiveMutualFundQuote(
        productName: String,
        productCode: String = "",
        productId: String = ""
    ): LiveMutualFundProduct? = withContext(Dispatchers.IO) {
        val cleanName = productName.trim()
        val cleanCode = productCode.trim()
        val cleanId = productId.trim()
        if (cleanName.isBlank() && cleanCode.isBlank() && cleanId.isBlank()) return@withContext null

        val searchTerms = buildList {
            if (cleanName.isNotBlank()) {
                add(cleanName)
                val withoutClass = cleanName.replace(Regex("\\s*[-–]?\\s*kelas\\s+[a-z0-9]+", RegexOption.IGNORE_CASE), "").trim()
                if (withoutClass.isNotBlank() && withoutClass != cleanName) add(withoutClass)
            } else if (cleanCode.isNotBlank()) {
                add(cleanCode)
            }
        }.distinct()

        val candidates = mutableListOf<LiveMutualFundProduct>()
        coroutineScope {
            val bibitJobs = searchTerms.take(2).flatMap { term ->
                listOf(1, 0).map { tradable ->
                    async { fetchBibitMutualFunds(term, tradableFlag = tradable, maxPages = 1) }
                }
            }
            val pasardanaJobs = searchTerms.take(2).map { term ->
                async { fetchPasardanaMutualFunds(term) }
            }
            val chartJob = async {
                val symCandidates = listOf(cleanId, cleanCode)
                    .map { it.trim() }
                    .filter { it.isNotBlank() && !it.startsWith("RD_", ignoreCase = true) && !it.startsWith("PD", ignoreCase = true) }
                    .distinct()
                var chartHit: LiveMutualFundProduct? = null
                for (sym in symCandidates) {
                    val chartPoint = fetchBibitChartLatestNav(sym)
                    if (chartPoint != null && chartPoint.first > 0.0) {
                        chartHit = LiveMutualFundProduct(
                            productId = cleanId.ifBlank { sym },
                            productCode = cleanCode.ifBlank { sym },
                            name = cleanName.ifBlank { sym },
                            investmentManager = "",
                            assetType = mapMutualFundCategory("", cleanName),
                            isSyariah = cleanName.contains("Syariah", ignoreCase = true),
                            navPrice = chartPoint.first,
                            navDateLabel = formatNavDateLabel(chartPoint.second),
                            return1YPercent = 0.0,
                            isLiveFromServer = true
                        )
                        break
                    }
                }
                chartHit
            }

            bibitJobs.forEach { candidates.addAll(it.await()) }
            pasardanaJobs.forEach { candidates.addAll(it.await()) }
            chartJob.await()?.let { candidates.add(it) }
        }

        val liveOnly = candidates.filter { it.isLiveFromServer && it.navPrice > 0.0 }
        findBestMutualFundMatch(cleanName, cleanCode, cleanId, liveOnly)
    }

    private suspend fun fetchMutualFundsFromServer(query: String): List<LiveMutualFundProduct> = coroutineScope {
        val cleanQ = query.trim()

        val pasardanaDeferred = async { fetchPasardanaMutualFunds(cleanQ) }
        val bibitTradableDeferred = async {
            fetchBibitMutualFunds(
                query = cleanQ,
                tradableFlag = 1,
                maxPages = if (cleanQ.isBlank()) 18 else 2
            )
        }
        val bibitNonTradableDeferred = async {
            if (cleanQ.isNotBlank()) fetchBibitMutualFunds(cleanQ, tradableFlag = 0, maxPages = 1)
            else emptyList()
        }

        val pasardanaFunds = pasardanaDeferred.await()
        val bibitFunds = bibitTradableDeferred.await() + bibitNonTradableDeferred.await()

        val remoteProducts = mutableListOf<LiveMutualFundProduct>()
        remoteProducts.addAll(bibitFunds)
        remoteProducts.addAll(pasardanaFunds)

        // Tertiary: Open Indonesian OJK Mutual Fund directory ONLY for extra missing names (stale dates NEVER mark isLiveFromServer=true)
        if (remoteProducts.size < 400 && cleanQ.isBlank()) {
            val secondaryUrls = listOf(
                "https://reksadana.risanb.com/v1/reksadana.json",
                "https://raw.githubusercontent.com/risan/reksadana-id/master/data/reksadana.json"
            )
            for (url in secondaryUrls) {
                try {
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", USER_AGENT)
                        .header("Accept", "application/json")
                        .build()
                    var fetchedSecondary = false
                    client.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            val body = resp.body?.string().orEmpty()
                            val parsed = parseRisanReksadanaJson(body)
                            if (parsed.isNotEmpty()) {
                                remoteProducts.addAll(parsed)
                                fetchedSecondary = true
                            }
                        }
                    }
                    if (fetchedSecondary) break
                } catch (e: Exception) {
                    Log.d(TAG, "Secondary mutual fund endpoint failed ($url): ${e.message}")
                }
            }
        }

        if (remoteProducts.isEmpty()) return@coroutineScope emptyList()

        // Priority merge: Live (recent Bibit/Pasardana) > Curated 2026 > Archived non-live
        val mergedByKey = linkedMapOf<String, LiveMutualFundProduct>()
        remoteProducts.filter { it.isLiveFromServer }.forEach { prod ->
            val key = normMutualFundKey(prod.name)
            val current = mergedByKey[key]
            if (current == null || isNewerNavDate(prod.navDateLabel, current.navDateLabel)) {
                mergedByKey[key] = prod
            }
        }
        fallbackMutualFunds.forEach { curated ->
            val key = normMutualFundKey(curated.name)
            if (!mergedByKey.containsKey(key)) {
                mergedByKey[key] = curated
            }
        }
        remoteProducts.filter { !it.isLiveFromServer }.forEach { archived ->
            val key = normMutualFundKey(archived.name)
            if (!mergedByKey.containsKey(key) && archived.navPrice > 0.0) {
                mergedByKey[key] = archived
            }
        }
        mergedByKey.values.toList()
    }

    private fun fetchBibitMutualFunds(
        query: String,
        tradableFlag: Int = 1,
        maxPages: Int = 18
    ): List<LiveMutualFundProduct> {
        val collected = mutableListOf<LiveMutualFundProduct>()
        val cleanQ = query.trim()
        for (page in 1..maxPages) {
            try {
                val encodedQ = URLEncoder.encode(cleanQ, "UTF-8")
                val bibitUrl = if (cleanQ.isNotBlank()) {
                    "https://api.bibit.id/products/filter?tradable=$tradableFlag&currency=all&limit=50&page=$page&keyword=$encodedQ"
                } else {
                    "https://api.bibit.id/products/filter?tradable=$tradableFlag&currency=all&limit=50&page=$page"
                }
                val req = Request.Builder()
                    .url(bibitUrl)
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Accept-Language", "id-ID,id;q=0.9,en-US;q=0.8")
                    .header("Origin", "https://bibit.id")
                    .header("Referer", "https://bibit.id/")
                    .build()
                val parsedPage = client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        parseBibitProductsJson(resp.body?.string().orEmpty())
                    } else {
                        emptyList()
                    }
                }
                if (parsedPage.isEmpty()) break
                collected.addAll(parsedPage)
                if (parsedPage.size < 40) break
            } catch (e: Exception) {
                Log.d(TAG, "Bibit products API unavailable (page $page): ${e.message}")
                break
            }
        }
        return collected
    }

    private fun fetchBibitChartLatestNav(symbol: String): Pair<Double, String>? {
        val cleanSym = symbol.trim()
        if (cleanSym.isBlank()) return null
        return try {
            val encodedSym = URLEncoder.encode(cleanSym, "UTF-8")
            val url = "https://api.bibit.id/products/$encodedSym/chart?period=1W"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json, text/plain, */*")
                .header("Origin", "https://bibit.id")
                .header("Referer", "https://bibit.id/")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                parseBibitChartLatestNavJson(resp.body?.string().orEmpty())
            }
        } catch (e: Exception) {
            Log.d(TAG, "Bibit chart NAV error ($cleanSym): ${e.message}")
            null
        }
    }

    private fun fetchPasardanaMutualFunds(query: String): List<LiveMutualFundProduct> {
        val collected = mutableListOf<LiveMutualFundProduct>()
        val encodedQ = if (query.isNotBlank()) URLEncoder.encode(query, "UTF-8") else ""
        val baseUrls = listOf(
            "https://pasardana.id/api/FundSearchResult/GetAll",
            "https://api.pasardana.id/FundSearchResult/GetAll"
        )

        for (base in baseUrls) {
            // Fast 1-shot fetch first: unparameterized /GetAll returns all ~1,545 mutual funds cleanly (or ?Keywords=... for search)
            try {
                val oneShotUrl = if (encodedQ.isNotBlank()) "$base?Keywords=$encodedQ" else base
                val req = Request.Builder()
                    .url(oneShotUrl)
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Origin", "https://pasardana.id")
                    .header("Referer", "https://pasardana.id/fund/search")
                    .header("X-Requested-With", "XMLHttpRequest")
                    .build()
                val parsed = client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        parsePasardanaFundsJson(resp.body?.string().orEmpty())
                    } else emptyList()
                }
                if (parsed.isNotEmpty()) {
                    collected.addAll(parsed)
                    break
                }
            } catch (e: Exception) {
                Log.d(TAG, "Pasardana funds 1-shot API failed ($base): ${e.message}")
            }

            // Paginated fallback if unparameterized endpoint failed
            var pageBegin = 0
            val pageSize = if (query.isBlank()) 400 else 150
            var pageCount = 0
            while (pageCount < 10) {
                try {
                    val url = buildString {
                        append(base)
                        append("?pageBegin=").append(pageBegin)
                        append("&pageLength=").append(pageSize)
                        append("&sortField=Name&sortOrder=ASC")
                        if (encodedQ.isNotBlank()) {
                            append("&Keywords=").append(encodedQ)
                        }
                    }
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", USER_AGENT)
                        .header("Accept", "application/json, text/plain, */*")
                        .header("Origin", "https://pasardana.id")
                        .header("Referer", "https://pasardana.id/fund/search")
                        .header("X-Requested-With", "XMLHttpRequest")
                        .build()
                    val parsed = client.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            parsePasardanaFundsJson(resp.body?.string().orEmpty())
                        } else emptyList()
                    }
                    if (parsed.isEmpty()) break
                    collected.addAll(parsed)
                    if (parsed.size < pageSize || query.isNotBlank()) break
                    pageBegin += parsed.size
                    pageCount++
                } catch (e: Exception) {
                    Log.d(TAG, "Pasardana funds paginated failed ($base pageBegin=$pageBegin): ${e.message}")
                    break
                }
            }
            if (collected.isNotEmpty()) break
        }
        return collected.distinctBy { it.productId.ifBlank { it.name.lowercase(Locale.US) } }
    }

    private fun fetchPasardanaStocks(): List<LiveStockSearchResult> {
        val collected = mutableListOf<LiveStockSearchResult>()
        val baseUrls = listOf(
            "https://pasardana.id/api/StockSearchResult/GetAll",
            "https://api.pasardana.id/StockSearchResult/GetAll"
        )

        for (base in baseUrls) {
            // Fast 1-shot fetch: unparameterized /GetAll returns all ~962 IDX stocks in a single request
            try {
                val req = Request.Builder()
                    .url(base)
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Origin", "https://pasardana.id")
                    .header("Referer", "https://pasardana.id/stock/search")
                    .header("X-Requested-With", "XMLHttpRequest")
                    .build()
                val parsed = client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        parsePasardanaStocksJson(resp.body?.string().orEmpty())
                    } else emptyList()
                }
                if (parsed.isNotEmpty()) {
                    collected.addAll(parsed)
                    break
                }
            } catch (e: Exception) {
                Log.d(TAG, "Pasardana stocks 1-shot failed ($base): ${e.message}")
            }

            var pageBegin = 0
            val pageSize = 400
            var pageCount = 0
            while (pageCount < 6) {
                try {
                    val url = "$base?pageBegin=$pageBegin&pageLength=$pageSize&sortField=Code&sortOrder=ASC"
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", USER_AGENT)
                        .header("Accept", "application/json, text/plain, */*")
                        .header("Origin", "https://pasardana.id")
                        .header("Referer", "https://pasardana.id/stock/search")
                        .header("X-Requested-With", "XMLHttpRequest")
                        .build()
                    val parsed = client.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            parsePasardanaStocksJson(resp.body?.string().orEmpty())
                        } else emptyList()
                    }
                    if (parsed.isEmpty()) break
                    collected.addAll(parsed)
                    if (parsed.size < pageSize) break
                    pageBegin += parsed.size
                    pageCount++
                } catch (e: Exception) {
                    Log.d(TAG, "Pasardana stocks API failed ($base pageBegin=$pageBegin): ${e.message}")
                    break
                }
            }
            if (collected.isNotEmpty()) break
        }
        return collected.distinctBy { it.ticker.uppercase() }
    }

    private fun fetchIdxOfficialStocks(): List<LiveStockSearchResult> {
        val urls = listOf(
            "https://www.idx.co.id/primary/TradingSummary/GetStockSummary?length=1500&start=0",
            "https://www.idx.co.id/primary/ListedCompany/GetCompanyProfiles?emitenType=s&start=0&length=1500"
        )
        for (url in urls) {
            try {
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Referer", "https://www.idx.co.id/")
                    .build()
                val parsed = client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        parseIdxOfficialStocksJson(resp.body?.string().orEmpty())
                    } else emptyList()
                }
                if (parsed.isNotEmpty()) return parsed
            } catch (e: Exception) {
                Log.d(TAG, "IDX official endpoint unavailable ($url): ${e.message}")
            }
        }
        return emptyList()
    }

    suspend fun fetchGoldPricePerGramIdr(): LiveGoldPriceResult = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val cached = cachedGoldResult
        if (cached != null && (now - lastGoldFetchAt) < 120_000L && cached.isLiveFromServer) {
            return@withContext cached
        }

        val usdIdr = getFxRateToIdr("USD")

        // 1. Yahoo Finance GC=F (COMEX Gold Futures USD / troy oz)
        val yahooGold = fetchYahooChartPrice("GC=F")
        if (yahooGold != null && yahooGold.first > 100.0) {
            val idrPerGram = (yahooGold.first / TROY_OZ_TO_GRAM) * usdIdr
            return@withContext LiveGoldPriceResult(
                pricePerGramIdr = idrPerGram,
                change24hPercent = yahooGold.second,
                sourceLabel = "Live XAU/IDR",
                isLiveFromServer = true
            ).also {
                cachedGoldResult = it
                lastGoldFetchAt = now
            }
        }

        // 2. TradingView TVC:GOLD
        val tvGold = fetchTradingViewSingleScan("global", "TVC:GOLD")
        if (tvGold != null && tvGold.nativePrice > 100.0) {
            val idrPerGram = (tvGold.nativePrice / TROY_OZ_TO_GRAM) * usdIdr
            return@withContext LiveGoldPriceResult(
                pricePerGramIdr = idrPerGram,
                change24hPercent = tvGold.changePercent,
                sourceLabel = "TradingView XAU/IDR",
                isLiveFromServer = true
            ).also {
                cachedGoldResult = it
                lastGoldFetchAt = now
            }
        }

        LiveGoldPriceResult(
            pricePerGramIdr = 1_520_000.0,
            change24hPercent = 0.0,
            sourceLabel = "Referensi Pasar",
            isLiveFromServer = false
        )
    }

    suspend fun searchCryptoCoins(query: String): List<LiveCryptoSearchResult> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()

        // 1. Try CoinGecko /search + /simple/price
        try {
            if (cleanQuery.isBlank()) {
                val ids = fallbackCryptoCoins.joinToString(",") { it.coinId }
                val priced = fetchCoinGeckoSimplePrices(ids)
                if (priced.isNotEmpty()) {
                    return@withContext fallbackCryptoCoins.map { base ->
                        val live = priced[base.coinId]
                        if (live != null && live.idrPrice > 0.0) {
                            base.copy(
                                idrPrice = live.idrPrice,
                                usdPrice = live.usdPrice,
                                change24hPercent = live.change24hPercent,
                                isLiveFromServer = true
                            )
                        } else base
                    }
                }
            } else {
                val encodedQ = URLEncoder.encode(cleanQuery, "UTF-8")
                val searchReq = Request.Builder()
                    .url("https://api.coingecko.com/api/v3/search?query=$encodedQ")
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json")
                    .build()
                val matches = client.newCall(searchReq).execute().use { resp ->
                    if (resp.isSuccessful) {
                        parseCoinGeckoSearchJson(resp.body?.string().orEmpty())
                    } else emptyList()
                }
                if (matches.isNotEmpty()) {
                    val topIds = matches.take(8).joinToString(",") { it.coinId }
                    val prices = fetchCoinGeckoSimplePrices(topIds)
                    return@withContext matches.take(10).map { coin ->
                        val p = prices[coin.coinId]
                        if (p != null) {
                            coin.copy(
                                idrPrice = p.idrPrice,
                                usdPrice = p.usdPrice,
                                change24hPercent = p.change24hPercent,
                                isLiveFromServer = true
                            )
                        } else coin
                    }
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "CoinGecko search failed: ${e.message}")
        }

        // 2. TradingView BINANCE USDT fallback for exact symbol query
        if (cleanQuery.length in 2..10) {
            val sym = cleanQuery.uppercase().filter { it.isLetterOrDigit() }
            if (sym.isNotBlank()) {
                val usdIdr = getFxRateToIdr("USD")
                val tvCrypto = fetchTradingViewSingleScan("global", "BINANCE:${sym}USDT")
                if (tvCrypto != null && tvCrypto.nativePrice > 0.0) {
                    return@withContext listOf(
                        LiveCryptoSearchResult(
                            coinId = sym.lowercase(),
                            symbol = sym,
                            name = sym,
                            idrPrice = tvCrypto.nativePrice * usdIdr,
                            usdPrice = tvCrypto.nativePrice,
                            change24hPercent = tvCrypto.changePercent,
                            isLiveFromServer = true
                        )
                    )
                }
            }
        }

        fallbackCryptoCoins.filter {
            cleanQuery.isBlank() ||
                it.symbol.contains(cleanQuery, ignoreCase = true) ||
                it.name.contains(cleanQuery, ignoreCase = true)
        }
    }

    suspend fun fetchCryptoQuote(coinId: String, symbol: String): LiveCryptoSearchResult? = withContext(Dispatchers.IO) {
        val cleanId = coinId.trim().lowercase()
        val cleanSym = symbol.trim().uppercase()
        if (cleanId.isNotBlank()) {
            val prices = fetchCoinGeckoSimplePrices(cleanId)
            val hit = prices[cleanId]
            if (hit != null && hit.idrPrice > 0.0) {
                return@withContext LiveCryptoSearchResult(
                    coinId = cleanId,
                    symbol = cleanSym.ifBlank { cleanId.uppercase() },
                    name = cleanSym.ifBlank { cleanId },
                    idrPrice = hit.idrPrice,
                    usdPrice = hit.usdPrice,
                    change24hPercent = hit.change24hPercent,
                    isLiveFromServer = true
                )
            }
        }

        if (cleanSym.isNotBlank()) {
            val usdIdr = getFxRateToIdr("USD")
            val tvCrypto = fetchTradingViewSingleScan("global", "BINANCE:${cleanSym}USDT")
            if (tvCrypto != null && tvCrypto.nativePrice > 0.0) {
                return@withContext LiveCryptoSearchResult(
                    coinId = cleanId.ifBlank { cleanSym.lowercase() },
                    symbol = cleanSym,
                    name = cleanSym,
                    idrPrice = tvCrypto.nativePrice * usdIdr,
                    usdPrice = tvCrypto.nativePrice,
                    change24hPercent = tvCrypto.changePercent,
                    isLiveFromServer = true
                )
            }
            val yahooCrypto = fetchYahooChartPrice("$cleanSym-USD")
            if (yahooCrypto != null && yahooCrypto.first > 0.0) {
                return@withContext LiveCryptoSearchResult(
                    coinId = cleanId.ifBlank { cleanSym.lowercase() },
                    symbol = cleanSym,
                    name = cleanSym,
                    idrPrice = yahooCrypto.first * usdIdr,
                    usdPrice = yahooCrypto.first,
                    change24hPercent = yahooCrypto.second,
                    isLiveFromServer = true
                )
            }
        }

        null
    }

    suspend fun refreshAllInvestmentPrices(assets: List<InvestmentAsset>): Map<String, PortfolioLivePriceUpdate> =
        withContext(Dispatchers.IO) {
            val updates = mutableMapOf<String, PortfolioLivePriceUpdate>()
            val now = System.currentTimeMillis()
            val liveAssets = assets.filter { it.isAutoLivePrice && !it.isDeleted }
            if (liveAssets.isEmpty()) return@withContext updates

            // 1. Batch Stocks per market (US queries NASDAQ/NYSE/AMEX together)
            liveAssets.filter { it.assetType == InvestmentAssetType.SAHAM && it.cleanTicker.isNotBlank() }
                .groupBy { StockMarketRegion.fromCode(it.market) }
                .forEach { (region, regionAssets) ->
                    val fxRate = if (region.currency == "IDR") 1.0 else getFxRateToIdr(region.currency)
                    val symbols = if (region == StockMarketRegion.US) {
                        regionAssets.flatMap {
                            val t = it.cleanTicker.uppercase()
                            listOf("NASDAQ:$t", "NYSE:$t", "AMEX:$t")
                        }.distinct()
                    } else {
                        regionAssets.map { "${region.tvExchangeFilter}:${it.cleanTicker.uppercase()}" }.distinct()
                    }
                    val scanQuotes = fetchTradingViewBatchScan(region.tvScannerSlug, symbols)

                    regionAssets.forEach { asset ->
                        val t = asset.cleanTicker.uppercase()
                        val scanHit = scanQuotes[t]
                            ?: scanQuotes["${region.tvExchangeFilter}:$t"]
                            ?: if (region == StockMarketRegion.US) {
                                scanQuotes["NASDAQ:$t"] ?: scanQuotes["NYSE:$t"] ?: scanQuotes["AMEX:$t"]
                            } else null
                        if (scanHit != null && scanHit.nativePrice > 0.0) {
                            updates[asset.id] = PortfolioLivePriceUpdate(
                                assetId = asset.id,
                                newPriceIdr = scanHit.nativePrice * fxRate,
                                dailyChangePercent = scanHit.changePercent,
                                syncedAt = now
                            )
                        } else {
                            val fallbackQuote = fetchStockQuote(t, region.code)
                            if (fallbackQuote != null && fallbackQuote.idrPrice > 0.0) {
                                updates[asset.id] = PortfolioLivePriceUpdate(
                                    assetId = asset.id,
                                    newPriceIdr = fallbackQuote.idrPrice,
                                    dailyChangePercent = fallbackQuote.changePercent,
                                    syncedAt = now
                                )
                            }
                        }
                    }
                }

            // 2. Mutual Funds (strictly live NABs from Bibit & Pasardana.id, with targeted per-fund lookup)
            val mfAssets = liveAssets.filter { it.assetType.isMutualFund }
            if (mfAssets.isNotEmpty()) {
                val bulkFunds = fetchMutualFundsFromServer("")
                if (bulkFunds.isNotEmpty()) {
                    cachedMutualFunds = bulkFunds
                    lastMutualFundFetchAt = now
                }
                val liveBulkFunds = bulkFunds.filter { it.isLiveFromServer && it.navPrice > 0.0 }
                val unmatchedAssets = mutableListOf<InvestmentAsset>()

                mfAssets.forEach { asset ->
                    val match = findBestMutualFundMatch(
                        targetName = asset.name,
                        targetCode = asset.cleanTicker,
                        targetId = asset.externalProductId,
                        candidates = liveBulkFunds
                    )
                    if (match != null && match.navPrice > 0.0) {
                        updates[asset.id] = PortfolioLivePriceUpdate(
                            assetId = asset.id,
                            newPriceIdr = match.navPrice,
                            dailyChangePercent = match.return1YPercent,
                            syncedAt = now
                        )
                    } else {
                        unmatchedAssets.add(asset)
                    }
                }

                // Targeted live lookup for any held mutual fund not yet matched live in the bulk pass
                if (unmatchedAssets.isNotEmpty()) {
                    coroutineScope {
                        val targetedJobs = unmatchedAssets.map { asset ->
                            async {
                                asset to fetchLiveMutualFundQuote(
                                    productName = asset.name,
                                    productCode = asset.cleanTicker,
                                    productId = asset.externalProductId
                                )
                            }
                        }
                        targetedJobs.forEach { job ->
                            val (asset, quote) = job.await()
                            if (quote != null && quote.isLiveFromServer && quote.navPrice > 0.0) {
                                updates[asset.id] = PortfolioLivePriceUpdate(
                                    assetId = asset.id,
                                    newPriceIdr = quote.navPrice,
                                    dailyChangePercent = quote.return1YPercent,
                                    syncedAt = now
                                )
                            }
                        }
                    }
                }
            }

            // 3. Gold
            val goldAssets = liveAssets.filter { it.assetType == InvestmentAssetType.EMAS }
            if (goldAssets.isNotEmpty()) {
                val goldQuote = fetchGoldPricePerGramIdr()
                if (goldQuote.isLiveFromServer && goldQuote.pricePerGramIdr > 0.0) {
                    goldAssets.forEach { asset ->
                        updates[asset.id] = PortfolioLivePriceUpdate(
                            assetId = asset.id,
                            newPriceIdr = goldQuote.pricePerGramIdr,
                            dailyChangePercent = goldQuote.change24hPercent,
                            syncedAt = now
                        )
                    }
                }
            }

            // 4. Crypto
            val cryptoAssets = liveAssets.filter { it.assetType == InvestmentAssetType.CRYPTO }
            if (cryptoAssets.isNotEmpty()) {
                val ids = cryptoAssets.mapNotNull { it.externalProductId.trim().lowercase().takeIf { id -> id.isNotBlank() } }.distinct()
                val batchPrices = if (ids.isNotEmpty()) fetchCoinGeckoSimplePrices(ids.joinToString(",")) else emptyMap()
                cryptoAssets.forEach { asset ->
                    val extId = asset.externalProductId.trim().lowercase()
                    val hit = batchPrices[extId]
                    if (hit != null && hit.idrPrice > 0.0) {
                        updates[asset.id] = PortfolioLivePriceUpdate(
                            assetId = asset.id,
                            newPriceIdr = hit.idrPrice,
                            dailyChangePercent = hit.change24hPercent,
                            syncedAt = now
                        )
                    } else if (asset.cleanTicker.isNotBlank()) {
                        val single = fetchCryptoQuote(extId, asset.cleanTicker)
                        if (single != null && single.idrPrice > 0.0) {
                            updates[asset.id] = PortfolioLivePriceUpdate(
                                assetId = asset.id,
                                newPriceIdr = single.idrPrice,
                                dailyChangePercent = single.change24hPercent,
                                syncedAt = now
                            )
                        }
                    }
                }
            }

            updates
        }

    // ==================== HTTP HELPERS & PURE TESTABLE PARSERS ====================

    private fun fetchCoinGeckoSimplePrices(commaIds: String): Map<String, LiveCryptoSearchResult> {
        if (commaIds.isBlank()) return emptyMap()
        return try {
            val encodedIds = URLEncoder.encode(commaIds, "UTF-8")
            val url = "https://api.coingecko.com/api/v3/simple/price?ids=$encodedIds&vs_currencies=idr,usd&include_24hr_change=true"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyMap()
                parseCoinGeckoSimplePriceJson(resp.body?.string().orEmpty())
            }
        } catch (e: Exception) {
            Log.d(TAG, "CoinGecko simple price error: ${e.message}")
            emptyMap()
        }
    }

    private fun fetchTradingViewSingleScan(scannerSlug: String, fullSymbol: String): LiveStockSearchResult? {
        val batch = fetchTradingViewBatchScan(scannerSlug, listOf(fullSymbol))
        return batch[fullSymbol] ?: batch[fullSymbol.substringAfter(":")]
    }

    private fun fetchTradingViewBroadMarketScan(
        region: StockMarketRegion,
        fxRateToIdr: Double
    ): List<LiveStockSearchResult> {
        return try {
            val targetLimit = when (region) {
                StockMarketRegion.IDX -> 1500
                StockMarketRegion.US -> 800
                else -> 500
            }
            val pageSize = 500
            val allResults = linkedMapOf<String, LiveStockSearchResult>()
            val exchangeValues = when (region) {
                StockMarketRegion.US -> JSONArray().apply {
                    put("NASDAQ")
                    put("NYSE")
                    put("AMEX")
                }
                else -> JSONArray().apply { put(region.tvExchangeFilter) }
            }
            val filterArray = JSONArray().apply {
                put(JSONObject().apply {
                    put("left", "exchange")
                    put("operation", "in_range")
                    put("right", exchangeValues)
                })
                if (region != StockMarketRegion.IDX) {
                    put(JSONObject().apply {
                        put("left", "type")
                        put("operation", "in_range")
                        put("right", JSONArray().apply {
                            put("stock")
                            put("dr")
                            put("fund")
                        })
                    })
                }
            }

            var offset = 0
            while (offset < targetLimit) {
                val end = (offset + pageSize).coerceAtMost(targetLimit)
                val bodyJson = JSONObject().apply {
                    put("filter", filterArray)
                    put("options", JSONObject().apply { put("lang", "en") })
                    put("symbols", JSONObject().apply {
                        put("query", JSONObject().apply { put("types", JSONArray()) })
                        put("tickers", JSONArray())
                    })
                    put("columns", JSONArray().apply {
                        put("name")
                        put("description")
                        put("close")
                        put("change")
                        put("currency")
                    })
                    put("sort", JSONObject().apply {
                        put("sortBy", "market_cap_basic")
                        put("sortOrder", "desc")
                    })
                    put("range", JSONArray().apply {
                        put(offset)
                        put(end)
                    })
                }.toString()

                val req = Request.Builder()
                    .url("https://scanner.tradingview.com/${region.tvScannerSlug}/scan")
                    .post(bodyJson.toRequestBody("application/json; charset=UTF-8".toMediaType()))
                    .header("User-Agent", USER_AGENT)
                    .header("Origin", "https://www.tradingview.com")
                    .build()
                val pageList = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) emptyList()
                    else {
                        val parsed = parseTradingViewScanQuotes(resp.body?.string().orEmpty())
                        parsed.values
                            .distinctBy { it.ticker.uppercase() }
                            .map { item ->
                                item.copy(
                                    marketCode = region.code,
                                    currency = region.currency,
                                    idrPrice = item.nativePrice * fxRateToIdr
                                )
                            }
                    }
                }
                if (pageList.isEmpty()) break
                pageList.forEach { item ->
                    allResults.putIfAbsent(item.ticker.uppercase(), item)
                }
                if (pageList.size < pageSize) break
                offset += pageSize
            }
            allResults.values.toList()
        } catch (e: Exception) {
            Log.d(TAG, "TradingView broad market scan error (${region.code}): ${e.message}")
            emptyList()
        }
    }

    private fun fetchTradingViewBatchScan(
        scannerSlug: String,
        fullSymbols: List<String>
    ): Map<String, LiveStockSearchResult> {
        if (fullSymbols.isEmpty()) return emptyMap()
        return try {
            val bodyJson = JSONObject().apply {
                put("symbols", JSONObject().apply {
                    put("tickers", JSONArray().apply { fullSymbols.forEach { put(it) } })
                })
                put("columns", JSONArray().apply {
                    put("name")
                    put("description")
                    put("close")
                    put("change")
                    put("currency")
                })
            }.toString()

            val req = Request.Builder()
                .url("https://scanner.tradingview.com/$scannerSlug/scan")
                .post(bodyJson.toRequestBody("application/json; charset=UTF-8".toMediaType()))
                .header("User-Agent", USER_AGENT)
                .header("Origin", "https://www.tradingview.com")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyMap()
                parseTradingViewScanQuotes(resp.body?.string().orEmpty())
            }
        } catch (e: Exception) {
            Log.d(TAG, "TradingView scan error ($scannerSlug): ${e.message}")
            emptyMap()
        }
    }

    private fun fetchYahooChartPrice(yahooSymbol: String): Pair<Double, Double>? {
        val detailed = fetchYahooChartDetailed(yahooSymbol) ?: return null
        return detailed.first to detailed.second
    }

    private fun fetchYahooChartDetailed(yahooSymbol: String): Triple<Double, Double, String>? {
        return try {
            val encoded = URLEncoder.encode(yahooSymbol, "UTF-8")
            val url = "https://query1.finance.yahoo.com/v8/finance/chart/$encoded?interval=1d&range=2d"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                parseYahooChartJson(resp.body?.string().orEmpty())
            }
        } catch (e: Exception) {
            Log.d(TAG, "Yahoo chart error ($yahooSymbol): ${e.message}")
            null
        }
    }

    fun parseTradingViewSearchJson(
        jsonStr: String,
        region: StockMarketRegion,
        fxRateToIdr: Double = 1.0
    ): List<LiveStockSearchResult> {
        if (jsonStr.isBlank()) return emptyList()
        return try {
            val arr = if (jsonStr.trim().startsWith("[")) {
                JSONArray(jsonStr)
            } else {
                JSONObject(jsonStr).optJSONArray("symbols") ?: return emptyList()
            }
            val list = mutableListOf<LiveStockSearchResult>()
            val usExchanges = setOf("NASDAQ", "NYSE", "AMEX")
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val rawSymbol = o.optString("symbol").replace("<em>", "").replace("</em>", "").trim()
                val rawExch = o.optString("exchange").replace("<em>", "").replace("</em>", "").trim().uppercase()
                val rawDesc = o.optString("description").replace("<em>", "").replace("</em>", "").trim()
                if (rawSymbol.isBlank()) continue
                if (region == StockMarketRegion.US && rawExch.isNotBlank() && rawExch !in usExchanges) continue
                if (region != StockMarketRegion.US && rawExch.isNotBlank() && !rawExch.equals(region.tvExchangeFilter, ignoreCase = true)) continue
                val cleanCode = rawSymbol.uppercase().substringAfter(":")
                list.add(
                    LiveStockSearchResult(
                        ticker = cleanCode,
                        companyName = rawDesc.ifBlank { cleanCode },
                        exchange = rawExch.ifBlank { region.tvExchangeFilter },
                        marketCode = region.code,
                        nativePrice = 0.0,
                        currency = region.currency,
                        idrPrice = 0.0,
                        changePercent = 0.0,
                        isLiveFromServer = true
                    )
                )
            }
            list.distinctBy { it.ticker }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseTradingViewScanQuotes(jsonStr: String): Map<String, LiveStockSearchResult> {
        if (jsonStr.isBlank()) return emptyMap()
        return try {
            val root = JSONObject(jsonStr)
            val dataArr = root.optJSONArray("data") ?: return emptyMap()
            val out = mutableMapOf<String, LiveStockSearchResult>()
            for (i in 0 until dataArr.length()) {
                val item = dataArr.optJSONObject(i) ?: continue
                val fullSym = item.optString("s")
                val dArr = item.optJSONArray("d") ?: continue
                if (dArr.length() < 3) continue
                val ticker = dArr.optString(0).ifBlank { fullSym.substringAfter(":") }.uppercase()
                val desc = dArr.optString(1)
                val close = dArr.optDouble(2, 0.0)
                val change = dArr.optDouble(3, 0.0)
                val currency = dArr.optString(4, "IDR").ifBlank { "IDR" }
                if (close <= 0.0 || close.isNaN()) continue
                val exchange = fullSym.substringBefore(":", "")
                val result = LiveStockSearchResult(
                    ticker = ticker,
                    companyName = desc,
                    exchange = exchange,
                    marketCode = when (exchange.uppercase()) {
                        "IDX" -> "IDX"
                        "MYX" -> "MY"
                        "PSE" -> "PH"
                        else -> "US"
                    },
                    nativePrice = close,
                    currency = currency,
                    idrPrice = close,
                    changePercent = if (change.isNaN()) 0.0 else change,
                    isLiveFromServer = true
                )
                out[fullSym] = result
                out[ticker] = result
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun parseYahooChartJson(jsonStr: String): Triple<Double, Double, String>? {
        if (jsonStr.isBlank()) return null
        return try {
            val root = JSONObject(jsonStr)
            val resultArr = root.optJSONObject("chart")?.optJSONArray("result") ?: return null
            if (resultArr.length() == 0) return null
            val first = resultArr.getJSONObject(0)
            val meta = first.optJSONObject("meta") ?: return null
            val price = meta.optDouble("regularMarketPrice", 0.0)
            if (price <= 0.0 || price.isNaN()) return null
            val prevClose = meta.optDouble("chartPreviousClose", meta.optDouble("previousClose", price))
            val changePct = if (prevClose > 0.0 && abs(prevClose) > 1e-6) {
                ((price - prevClose) / prevClose) * 100.0
            } else 0.0
            val name = meta.optString("longName").ifBlank { meta.optString("shortName") }
            Triple(price, changePct, name)
        } catch (_: Exception) {
            null
        }
    }

    fun parseBibitProductsJson(jsonStr: String): List<LiveMutualFundProduct> {
        if (jsonStr.isBlank()) return emptyList()
        return try {
            val trimmed = jsonStr.trim()
            val itemsArr: JSONArray = when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                else -> {
                    val root = JSONObject(trimmed)
                    val dataObj = root.optJSONObject("data")
                    root.optJSONArray("data")
                        ?: dataObj?.optJSONArray("products")
                        ?: dataObj?.optJSONArray("items")
                        ?: dataObj?.optJSONArray("result")
                        ?: dataObj?.optJSONArray("list")
                        ?: root.optJSONArray("products")
                        ?: root.optJSONArray("items")
                        ?: root.optJSONArray("results")
                        ?: root.optJSONArray("result")
                        ?: return emptyList()
                }
            }
            val list = mutableListOf<LiveMutualFundProduct>()
            for (i in 0 until itemsArr.length()) {
                val o = itemsArr.optJSONObject(i) ?: continue
                val name = optFirstString(o, "name", "product_name", "title")
                if (name.isBlank()) continue
                val code = optFirstString(o, "symbol", "code", "product_code")
                val id = optFirstString(o, "id", "product_id").ifBlank { code.ifBlank { name.take(16) } }
                val miObj = o.optJSONObject("investment_manager") ?: o.optJSONObject("manager")
                val managerStr = if (miObj != null) {
                    optFirstString(miObj, "name", "title")
                } else {
                    optFirstString(o, "investment_manager", "mi", "investment_manager_name", "manager_name", "manager")
                }

                val navObj = o.optJSONObject("nav") ?: o.optJSONObject("latest_nav") ?: o.optJSONObject("last_nav")
                val navPrice = when {
                    navObj != null -> optFirstDouble(navObj, "value", "nav", "last", "latest", "price", "amount")
                    else -> optFirstDouble(o, "latest_nav", "last_nav", "nav", "lastnav", "newest_nav", "nab", "price")
                }
                if (navPrice <= 0.0 || navPrice.isNaN()) continue

                val rawDate = navObj?.let { optFirstString(it, "date", "latest_date", "nav_date") }.orEmpty()
                    .ifBlank { optFirstString(o, "latest_nav_date", "last_nav_date", "nav_date", "date") }
                val typeStr = optFirstString(o, "type", "category", "fund_type")
                val assetType = mapMutualFundCategory(typeStr, name)
                val isSyariah = (o.optInt("sharia", -1) == 1) ||
                    (o.optInt("is_syariah", -1) == 1) ||
                    o.optBoolean("sharia", false) ||
                    o.optBoolean("shariah", false) ||
                    o.optBoolean("is_syariah", false) ||
                    name.contains("Syariah", ignoreCase = true) ||
                    name.contains("Sharia", ignoreCase = true)
                val retObj = o.optJSONObject("return") ?: o.optJSONObject("cagr")
                val ret1y = if (retObj != null) {
                    optFirstDouble(retObj, "1y", "one_year", "1Y")
                } else {
                    optFirstDouble(o, "1y", "return_1y", "one_year")
                }

                list.add(
                    LiveMutualFundProduct(
                        productId = id,
                        productCode = code.ifBlank { id },
                        name = name,
                        investmentManager = managerStr,
                        assetType = assetType,
                        isSyariah = isSyariah,
                        navPrice = navPrice,
                        navDateLabel = formatNavDateLabel(rawDate),
                        return1YPercent = if (ret1y.isNaN()) 0.0 else ret1y,
                        isLiveFromServer = true
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseBibitChartLatestNavJson(jsonStr: String): Pair<Double, String>? {
        if (jsonStr.isBlank()) return null
        return try {
            val root = JSONObject(jsonStr.trim())
            val dataObj = root.optJSONObject("data")
            val chartArr = dataObj?.optJSONArray("chart")
                ?: dataObj?.optJSONArray("nav")
                ?: root.optJSONArray("data")
                ?: root.optJSONArray("chart")
                ?: return null
            for (idx in chartArr.length() - 1 downTo 0) {
                val itemObj = chartArr.optJSONObject(idx)
                if (itemObj != null) {
                    val nav = optFirstDouble(itemObj, "nav", "value", "price", "close")
                    if (nav > 0.0 && !nav.isNaN()) {
                        val date = optFirstString(itemObj, "date", "nav_date", "timestamp")
                        return nav to date
                    }
                } else {
                    val pairArr = chartArr.optJSONArray(idx)
                    if (pairArr != null && pairArr.length() >= 2) {
                        val nav = pairArr.optDouble(1, 0.0)
                        if (nav > 0.0 && !nav.isNaN()) {
                            return nav to pairArr.optString(0, "")
                        }
                    }
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    fun parsePasardanaFundsJson(jsonStr: String): List<LiveMutualFundProduct> {
        if (jsonStr.isBlank()) return emptyList()
        return try {
            val trimmed = jsonStr.trim()
            val arr = when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                else -> {
                    val root = JSONObject(trimmed)
                    root.optJSONArray("Data")
                        ?: root.optJSONArray("data")
                        ?: root.optJSONArray("Items")
                        ?: root.optJSONArray("items")
                        ?: root.optJSONArray("Results")
                        ?: root.optJSONArray("results")
                        ?: return emptyList()
                }
            }
            val list = mutableListOf<LiveMutualFundProduct>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val name = optFirstString(o, "Name", "name", "FundName", "fundName")
                if (name.isBlank()) continue
                val rawId = optFirstString(o, "Id", "id", "FundId", "fundId")
                val rawCode = optFirstString(o, "Code", "code", "FundCode", "fundCode", "Symbol", "symbol")
                val productCode = rawCode.ifBlank { if (rawId.isNotBlank()) "PD$rawId" else "PD_${i + 1}" }
                val productId = rawId.ifBlank { productCode }
                val manager = optFirstString(
                    o,
                    "InvestmentManagementName",
                    "investmentManagementName",
                    "InvestmentManagerName",
                    "investmentManagerName",
                    "InvestmentManager",
                    "investmentManager",
                    "ManagerName",
                    "managerName"
                )
                val nav = optFirstDouble(
                    o,
                    "NetAssetValue",
                    "netAssetValue",
                    "NewestNav",
                    "newestNav",
                    "LatestNav",
                    "latestNav",
                    "LastNav",
                    "lastNav",
                    "NavValue",
                    "navValue",
                    "LastPrice",
                    "lastPrice",
                    "Nav",
                    "nav",
                    "Value",
                    "value",
                    "Price",
                    "price"
                )
                if (nav <= 0.0 || nav.isNaN()) continue

                val currencyCode = o.optInt("Currency", 0)
                val effectiveNavIdr = if (currencyCode == 1) {
                    nav * (fxRateToIdrCache["USD"] ?: 18_425.0)
                } else nav

                val rawDate = optFirstString(
                    o,
                    "LastUpdate",
                    "lastUpdate",
                    "NewestNavDate",
                    "newestNavDate",
                    "LatestNavDate",
                    "NavDate",
                    "navDate",
                    "LastNavDate",
                    "Date",
                    "date"
                )
                val rawType = optFirstString(
                    o,
                    "ConservativeCategory",
                    "conservativeCategory",
                    "FundTypeName",
                    "fundTypeName",
                    "FundType",
                    "fundType",
                    "Type",
                    "type",
                    "Category",
                    "category"
                )
                val typeId = o.optInt("Type", o.optInt("FundType", o.optInt("FundTypeId", o.optInt("fundTypeId", -1))))
                val assetType = mapPasardanaFundType(typeId, rawType, name)
                val isSyariah = o.optBoolean(
                    "Sharia",
                    o.optBoolean(
                        "sharia",
                        o.optBoolean(
                            "IsSharia",
                            o.optBoolean(
                                "isSharia",
                                name.contains("Syariah", ignoreCase = true) || name.contains("Sharia", ignoreCase = true)
                            )
                        )
                    )
                )
                val yearlyRatio = optFirstDouble(o, "YearlyReturn", "yearlyReturn")
                val ret1y = if (yearlyRatio != 0.0 && !yearlyRatio.isNaN()) {
                    yearlyRatio * 100.0
                } else {
                    optFirstDouble(o, "OneYear", "oneYear", "Return1Y", "return1y", "OneYearReturn")
                }

                list.add(
                    LiveMutualFundProduct(
                        productId = productId,
                        productCode = productCode,
                        name = name,
                        investmentManager = manager,
                        assetType = assetType,
                        isSyariah = isSyariah,
                        navPrice = effectiveNavIdr,
                        navDateLabel = formatNavDateLabel(rawDate),
                        return1YPercent = if (ret1y.isNaN()) 0.0 else ret1y,
                        isLiveFromServer = true
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parsePasardanaStocksJson(jsonStr: String): List<LiveStockSearchResult> {
        if (jsonStr.isBlank()) return emptyList()
        return try {
            val trimmed = jsonStr.trim()
            val arr = when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                else -> {
                    val root = JSONObject(trimmed)
                    root.optJSONArray("Data")
                        ?: root.optJSONArray("data")
                        ?: root.optJSONArray("Items")
                        ?: root.optJSONArray("items")
                        ?: root.optJSONArray("Results")
                        ?: root.optJSONArray("results")
                        ?: return emptyList()
                }
            }
            val list = mutableListOf<LiveStockSearchResult>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val code = optFirstString(o, "Code", "code", "StockCode", "stockCode", "Symbol", "symbol")
                    .uppercase()
                    .removePrefix("IDX:")
                    .removeSuffix(".JK")
                    .trim()
                if (code.isBlank()) continue
                val name = optFirstString(o, "Name", "name", "CompanyName", "companyName", "StockName", "stockName")
                val price = optFirstDouble(
                    o,
                    "Last",
                    "last",
                    "AdjustedClosingPrice",
                    "adjustedClosingPrice",
                    "PrevClosingPrice",
                    "prevClosingPrice",
                    "ClosingPrice",
                    "closingPrice",
                    "Close",
                    "close",
                    "Price",
                    "price"
                )
                val validPrice = if (price > 0.0 && !price.isNaN()) price else 0.0
                val prevClose = optFirstDouble(o, "PrevClosingPrice", "prevClosingPrice")
                val explicitPct = optFirstDouble(o, "PercentChange", "percentChange", "ChangePercent", "changePercent", "Percent", "percent")
                val changePct = when {
                    explicitPct != 0.0 && !explicitPct.isNaN() -> explicitPct
                    prevClose > 0.0 && validPrice > 0.0 -> ((validPrice - prevClose) / prevClose) * 100.0
                    else -> optFirstDouble(o, "OneDay", "oneDay")
                }
                list.add(
                    LiveStockSearchResult(
                        ticker = code,
                        companyName = name.ifBlank { code },
                        exchange = "IDX",
                        marketCode = "IDX",
                        nativePrice = validPrice,
                        currency = "IDR",
                        idrPrice = validPrice,
                        changePercent = if (changePct.isNaN()) 0.0 else changePct,
                        isLiveFromServer = validPrice > 0.0
                    )
                )
            }
            list.distinctBy { it.ticker }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseIdxOfficialStocksJson(jsonStr: String): List<LiveStockSearchResult> {
        if (jsonStr.isBlank()) return emptyList()
        return try {
            val trimmed = jsonStr.trim()
            val arr = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                val root = JSONObject(trimmed)
                root.optJSONArray("data") ?: root.optJSONArray("Data") ?: return emptyList()
            }
            val list = mutableListOf<LiveStockSearchResult>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val code = optFirstString(o, "StockCode", "KodeEmiten", "Code", "code")
                    .uppercase()
                    .trim()
                if (code.isBlank()) continue
                val name = optFirstString(o, "StockName", "NamaEmiten", "Name", "name")
                val close = optFirstDouble(o, "Close", "Last", "Previous", "AdjustedClosingPrice")
                val prev = optFirstDouble(o, "Previous", "Prev")
                val chgVal = optFirstDouble(o, "Change", "change")
                val chgPct = if (prev > 0.0 && chgVal != 0.0) {
                    (chgVal / prev) * 100.0
                } else 0.0
                val validPrice = if (close > 0.0 && !close.isNaN()) close else 0.0
                list.add(
                    LiveStockSearchResult(
                        ticker = code,
                        companyName = name.ifBlank { code },
                        exchange = "IDX",
                        marketCode = "IDX",
                        nativePrice = validPrice,
                        currency = "IDR",
                        idrPrice = validPrice,
                        changePercent = chgPct,
                        isLiveFromServer = validPrice > 0.0
                    )
                )
            }
            list.distinctBy { it.ticker }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun optFirstString(obj: JSONObject, vararg keys: String): String {
        for (key in keys) {
            if (!obj.isNull(key)) {
                val v = obj.optString(key, "").trim()
                if (v.isNotBlank() && !v.equals("null", ignoreCase = true)) return v
            }
        }
        return ""
    }

    private fun optFirstDouble(obj: JSONObject, vararg keys: String): Double {
        for (key in keys) {
            if (!obj.isNull(key)) {
                val v = obj.optDouble(key, Double.NaN)
                if (!v.isNaN()) return v
                val str = obj.optString(key, "").trim().replace(",", "")
                val parsed = str.toDoubleOrNull()
                if (parsed != null && !parsed.isNaN()) return parsed
            }
        }
        return 0.0
    }

    private fun mapPasardanaFundType(typeId: Int, rawType: String, name: String): InvestmentAssetType {
        val combined = "$rawType $name".lowercase(Locale.US)
        return when {
            combined.contains("money market") || combined.contains("pasar uang") || combined.contains("kas") ->
                InvestmentAssetType.REKSADANA_PASAR_UANG
            combined.contains("fixed income") || combined.contains("pendapatan tetap") || combined.contains("obligasi") || combined.contains("terproteksi") || combined.contains("sukuk") || combined.contains("bond") ->
                InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP
            combined.contains("mixed") || combined.contains("campuran") || combined.contains("balanced") ->
                InvestmentAssetType.REKSADANA_CAMPURAN
            combined.contains("equity") || combined.contains("saham") || combined.contains("index") || combined.contains("indeks") || combined.contains("exchange traded") || combined.contains("etf") || combined.contains("global") ->
                InvestmentAssetType.REKSADANA_SAHAM
            else -> when (typeId) {
                0 -> InvestmentAssetType.REKSADANA_CAMPURAN
                1 -> InvestmentAssetType.REKSADANA_SAHAM
                2 -> InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP
                3 -> InvestmentAssetType.REKSADANA_PASAR_UANG
                4, 5 -> InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP
                else -> InvestmentAssetType.REKSADANA_PASAR_UANG
            }
        }
    }

    fun parseRisanReksadanaJson(jsonStr: String): List<LiveMutualFundProduct> {
        if (jsonStr.isBlank()) return emptyList()
        return try {
            val trimmed = jsonStr.trim()
            val arr = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                val root = JSONObject(trimmed)
                root.optJSONArray("data") ?: root.optJSONArray("reksadana") ?: return emptyList()
            }
            val list = mutableListOf<LiveMutualFundProduct>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val name = o.optString("name").ifBlank { o.optString("nama") }.trim()
                if (name.isBlank()) continue
                val code = o.optString("code").ifBlank { o.optString("kode") }.trim()
                val manager = o.optString("manager").ifBlank { o.optString("mi") }.ifBlank { o.optString("manajer_investasi") }
                val nav = o.optDouble("nav", o.optDouble("nab", 0.0))
                if (nav <= 0.0 || nav.isNaN()) continue
                val typeStr = o.optString("type").ifBlank { o.optString("jenis") }
                val rawDate = optFirstString(o, "date", "tanggal", "nav_date", "last_nav_date")
                val syariah = o.optBoolean("syariah", name.contains("Syariah", ignoreCase = true))
                val isRecent = isRecentNavDate(rawDate)
                list.add(
                    LiveMutualFundProduct(
                        productId = code.ifBlank { "RD_${i}" },
                        productCode = code.ifBlank { "RD_${i}" },
                        name = name,
                        investmentManager = manager,
                        assetType = mapMutualFundCategory(typeStr, name),
                        isSyariah = syariah,
                        navPrice = nav,
                        navDateLabel = if (isRecent) formatNavDateLabel(rawDate) else "Arsip ${rawDate.take(10)}",
                        return1YPercent = o.optDouble("return_1y", 0.0),
                        isLiveFromServer = isRecent
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseCoinGeckoSearchJson(jsonStr: String): List<LiveCryptoSearchResult> {
        if (jsonStr.isBlank()) return emptyList()
        return try {
            val coins = JSONObject(jsonStr).optJSONArray("coins") ?: return emptyList()
            val out = mutableListOf<LiveCryptoSearchResult>()
            for (i in 0 until coins.length()) {
                val o = coins.optJSONObject(i) ?: continue
                val id = o.optString("id").trim()
                val sym = o.optString("symbol").trim().uppercase()
                val name = o.optString("name").trim()
                if (id.isNotBlank() && sym.isNotBlank()) {
                    out.add(
                        LiveCryptoSearchResult(
                            coinId = id,
                            symbol = sym,
                            name = name.ifBlank { sym },
                            isLiveFromServer = true
                        )
                    )
                }
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseCoinGeckoSimplePriceJson(jsonStr: String): Map<String, LiveCryptoSearchResult> {
        if (jsonStr.isBlank()) return emptyMap()
        return try {
            val root = JSONObject(jsonStr)
            val out = mutableMapOf<String, LiveCryptoSearchResult>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val coinId = keys.next()
                val o = root.optJSONObject(coinId) ?: continue
                val idr = o.optDouble("idr", 0.0)
                val usd = o.optDouble("usd", 0.0)
                val chg = o.optDouble("idr_24h_change", o.optDouble("usd_24h_change", 0.0))
                if (idr > 0.0 || usd > 0.0) {
                    val effectiveIdr = if (idr > 0.0) idr else usd * (fxRateToIdrCache["USD"] ?: 16_300.0)
                    out[coinId] = LiveCryptoSearchResult(
                        coinId = coinId,
                        symbol = coinId.uppercase(),
                        name = coinId,
                        idrPrice = effectiveIdr,
                        usdPrice = usd,
                        change24hPercent = if (chg.isNaN()) 0.0 else chg,
                        isLiveFromServer = true
                    )
                }
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun mapMutualFundCategory(rawType: String, name: String): InvestmentAssetType {
        val combined = "$rawType $name".lowercase(Locale.US)
        return when {
            combined.contains("money market") || combined.contains("pasar uang") || combined.contains("kas") ->
                InvestmentAssetType.REKSADANA_PASAR_UANG
            combined.contains("fixed income") || combined.contains("pendapatan tetap") || combined.contains("obligasi") ->
                InvestmentAssetType.REKSADANA_PENDAPATAN_TETAP
            combined.contains("mixed") || combined.contains("campuran") ->
                InvestmentAssetType.REKSADANA_CAMPURAN
            combined.contains("equity") || combined.contains("saham") || combined.contains("index") || combined.contains("indeks") ->
                InvestmentAssetType.REKSADANA_SAHAM
            else -> InvestmentAssetType.REKSADANA_PASAR_UANG
        }
    }

    private fun parseIsoNavDateMillis(rawDate: String): Long? {
        val prefix = rawDate.trim().take(10)
        if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(prefix)) return null
        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(prefix)?.time
        } catch (_: Exception) {
            null
        }
    }

    private fun isRecentNavDate(rawDate: String, maxAgeDays: Long = 30L): Boolean {
        val ts = parseIsoNavDateMillis(rawDate) ?: return false
        val diffDays = (System.currentTimeMillis() - ts) / 86_400_000L
        return diffDays <= maxAgeDays
    }

    private fun isNewerNavDate(candidateDate: String, currentDate: String): Boolean {
        val candMs = parseIsoNavDateMillis(candidateDate)
        val curMs = parseIsoNavDateMillis(currentDate)
        return when {
            candMs != null && curMs != null -> candMs > curMs
            candMs != null -> true
            else -> false
        }
    }

    private fun formatNavDateLabel(rawDate: String): String {
        if (rawDate.isBlank()) {
            return SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())
        }
        return rawDate.take(10)
    }
}
