package com.example.data.model

import java.util.UUID

enum class InvestmentAssetType(
    val displayName: String,
    val shortLabel: String,
    val isStock: Boolean = false
) {
    SAHAM("Saham", "Saham", true),
    REKSADANA_PASAR_UANG("Reksadana Pasar Uang", "RD Pasar Uang", false),
    REKSADANA_PENDAPATAN_TETAP("Reksadana Pendapatan Tetap", "RD Pendapatan Tetap", false),
    REKSADANA_CAMPURAN("Reksadana Campuran", "RD Campuran", false),
    REKSADANA_SAHAM("Reksadana Saham", "RD Saham", false),
    OBLIGASI("Obligasi", "Obligasi", false),
    EMAS("Emas", "Emas", false),
    CRYPTO("Crypto", "Crypto", false),
    DEPOSITO("Deposito", "Deposito", false);

    val isMutualFund: Boolean
        get() = this == REKSADANA_PASAR_UANG ||
            this == REKSADANA_PENDAPATAN_TETAP ||
            this == REKSADANA_CAMPURAN ||
            this == REKSADANA_SAHAM

    val compositionGroupLabel: String
        get() = when {
            this == SAHAM -> "Saham"
            isMutualFund -> "Reksa dana"
            this == EMAS -> "Emas"
            this == CRYPTO -> "Crypto"
            this == OBLIGASI -> "Obligasi"
            this == DEPOSITO -> "Deposito"
            else -> shortLabel
        }

    companion object {
        fun fromString(raw: String?): InvestmentAssetType {
            if (raw.isNullOrBlank()) return SAHAM
            val upper = raw.trim().uppercase()
            return entries.firstOrNull {
                it.name == upper || it.displayName.equals(raw.trim(), ignoreCase = true)
            } ?: when {
                upper.contains("PASAR UANG") || upper == "MONEY_MARKET" -> REKSADANA_PASAR_UANG
                upper.contains("PENDAPATAN TETAP") || upper == "FIXED_INCOME" -> REKSADANA_PENDAPATAN_TETAP
                upper.contains("CAMPURAN") || upper == "MIXED" -> REKSADANA_CAMPURAN
                upper.contains("REKSADANA") || upper.contains("REKSA") || upper == "MUTUAL_FUND" -> REKSADANA_SAHAM
                upper.contains("EMAS") || upper == "GOLD" -> EMAS
                upper.contains("CRYPTO") || upper.contains("KRIPTO") -> CRYPTO
                upper.contains("DEPOSITO") -> DEPOSITO
                upper.contains("OBLIGASI") || upper.contains("BOND") -> OBLIGASI
                else -> SAHAM
            }
        }
    }
}

enum class InvestmentPlatform(val displayName: String) {
    STOCKBIT("Stockbit"),
    BIBIT("Bibit"),
    AJAIB("Ajaib"),
    IPOT("IPOT"),
    BAREKSA("Bareksa"),
    PLUANG("Pluang"),
    LAINNYA("Lainnya");

    companion object {
        fun fromString(raw: String?): InvestmentPlatform {
            if (raw.isNullOrBlank()) return STOCKBIT
            val trimmed = raw.trim()
            return entries.firstOrNull {
                it.name.equals(trimmed, ignoreCase = true) ||
                    it.displayName.equals(trimmed, ignoreCase = true)
            } ?: LAINNYA
        }
    }
}

enum class PortfolioCompositionCategory(val label: String) {
    SEMUA("Semua"),
    SAHAM("Saham"),
    REKSADANA("Reksa dana"),
    EMAS("Emas"),
    CRYPTO("Crypto"),
    OBLIGASI("Obligasi"),
    DEPOSITO("Deposito");

    fun matches(type: InvestmentAssetType): Boolean = when (this) {
        SEMUA -> true
        SAHAM -> type == InvestmentAssetType.SAHAM
        REKSADANA -> type.isMutualFund
        EMAS -> type == InvestmentAssetType.EMAS
        CRYPTO -> type == InvestmentAssetType.CRYPTO
        OBLIGASI -> type == InvestmentAssetType.OBLIGASI
        DEPOSITO -> type == InvestmentAssetType.DEPOSITO
    }
}

data class InvestmentAsset(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val ticker: String = "",
    val assetType: InvestmentAssetType = InvestmentAssetType.SAHAM,
    val platform: InvestmentPlatform = InvestmentPlatform.STOCKBIT,
    val customPlatform: String? = null,
    val quantity: Double = 0.0,
    val averageBuyPrice: Double = 0.0,
    val currentPrice: Double = 0.0,
    val purchaseDate: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
    val market: String = "IDX",
    val currency: String = "IDR",
    val unitMode: String = "",
    val externalProductId: String = "",
    val investmentManager: String = "",
    val interestRate: Double = 0.0,
    val maturityDate: Long = 0L,
    val dailyChangePercent: Double = 0.0,
    val lastSyncedPriceAt: Long = 0L,
    val isAutoLivePrice: Boolean = true,
    val notes: String = "",
    val pocketName: String = ""
) {
    val isStock: Boolean
        get() = assetType.isStock

    /** 1 Lot = 100 shares for IDX stocks; 1 Unit = 1 unit for Mutual Funds / Bonds / Gold / Crypto / US/MY/PH direct shares. */
    val shareMultiplier: Double
        get() = when {
            assetType == InvestmentAssetType.SAHAM -> {
                when {
                    unitMode.equals("LEMBAR", ignoreCase = true) -> 1.0
                    unitMode.equals("LOT", ignoreCase = true) -> 100.0
                    market.equals("IDX", ignoreCase = true) || market.isBlank() -> 100.0
                    else -> 1.0
                }
            }
            else -> 1.0
        }

    val totalUnitsOrShares: Double
        get() = quantity.coerceAtLeast(0.0) * shareMultiplier

    val investedCapital: Double
        get() = totalUnitsOrShares * averageBuyPrice.coerceAtLeast(0.0)

    val currentValue: Double
        get() = totalUnitsOrShares * currentPrice.coerceAtLeast(0.0)

    val unrealizedProfitLoss: Double
        get() = currentValue - investedCapital

    val unrealizedProfitLossPercent: Double
        get() = if (investedCapital > 0.0) (unrealizedProfitLoss / investedCapital) * 100.0 else 0.0

    val isProfit: Boolean
        get() = unrealizedProfitLoss >= 0.0

    val effectivePlatformName: String
        get() = if (platform == InvestmentPlatform.LAINNYA && !customPlatform.isNullOrBlank()) {
            customPlatform.trim()
        } else {
            platform.displayName
        }

    val effectiveUnitLabel: String
        get() = when {
            unitMode.equals("GRAM", ignoreCase = true) || assetType == InvestmentAssetType.EMAS -> "gr"
            unitMode.equals("COIN", ignoreCase = true) || assetType == InvestmentAssetType.CRYPTO ->
                cleanTicker.ifBlank { "Koin" }
            assetType == InvestmentAssetType.SAHAM -> {
                if (shareMultiplier >= 100.0) "Lot" else "Lembar"
            }
            assetType == InvestmentAssetType.DEPOSITO || assetType == InvestmentAssetType.OBLIGASI -> "Unit"
            else -> "Unit"
        }

    val cleanTicker: String
        get() = ticker
            .trim()
            .uppercase()
            .removePrefix("IDX:")
            .removePrefix("NASDAQ:")
            .removePrefix("NYSE:")
            .removePrefix("MYX:")
            .removePrefix("PSE:")
            .removePrefix("BINANCE:")
            .removeSuffix(".JK")
            .removeSuffix(".KL")
            .removeSuffix(".PS")
            .trim()

    val idxSymbol: String
        get() = if (cleanTicker.isNotBlank()) "IDX:$cleanTicker" else ""

    val tradingViewSymbol: String
        get() {
            if (cleanTicker.isBlank()) {
                return if (assetType == InvestmentAssetType.EMAS) "TVC:GOLD" else ""
            }
            return when (assetType) {
                InvestmentAssetType.CRYPTO -> "BINANCE:${cleanTicker}USDT"
                InvestmentAssetType.EMAS -> "TVC:GOLD"
                InvestmentAssetType.SAHAM -> when (market.uppercase()) {
                    "US" -> "NASDAQ:$cleanTicker"
                    "MY" -> "MYX:$cleanTicker"
                    "PH" -> "PSE:$cleanTicker"
                    else -> "IDX:$cleanTicker"
                }
                else -> ""
            }
        }
}

data class InvestmentPortfolioSummary(
    val totalInvestedCapital: Double = 0.0,
    val totalCurrentValue: Double = 0.0,
    val totalUnrealizedProfitLoss: Double = 0.0,
    val totalUnrealizedProfitLossPercent: Double = 0.0,
    val assetCount: Int = 0
) {
    val isProfit: Boolean
        get() = totalUnrealizedProfitLoss >= 0.0
}

data class InvestmentPocketGroup(
    val pocketKey: String,
    val pocketName: String,
    val platformName: String,
    val assets: List<InvestmentAsset>
) {
    val productCount: Int
        get() = assets.size

    val totalInvestedCapital: Double
        get() = assets.sumOf { it.investedCapital }

    val totalCurrentValue: Double
        get() = assets.sumOf { it.currentValue }

    val totalUnrealizedProfitLoss: Double
        get() = totalCurrentValue - totalInvestedCapital

    val totalUnrealizedProfitLossPercent: Double
        get() = if (totalInvestedCapital > 0.0) {
            (totalUnrealizedProfitLoss / totalInvestedCapital) * 100.0
        } else 0.0

    val isProfit: Boolean
        get() = totalUnrealizedProfitLoss >= 0.0

    val distinctTypeLabels: List<String>
        get() = assets.map { it.assetType.shortLabel }.distinct()
}

enum class InvestmentTradeType(val label: String) {
    BUY("Beli"),
    SELL("Jual");

    companion object {
        fun fromString(raw: String?): InvestmentTradeType {
            return if (raw.equals("SELL", ignoreCase = true) || raw.equals("Jual", ignoreCase = true)) {
                SELL
            } else {
                BUY
            }
        }
    }
}

data class InvestmentTradeRecord(
    val id: String = UUID.randomUUID().toString(),
    val assetId: String,
    val assetName: String,
    val ticker: String = "",
    val assetType: InvestmentAssetType = InvestmentAssetType.SAHAM,
    val tradeType: InvestmentTradeType = InvestmentTradeType.BUY,
    val quantity: Double = 0.0,
    val shareMultiplier: Double = 1.0,
    val unitLabel: String = "Unit",
    val pricePerUnit: Double = 0.0,
    val totalAmount: Double = 0.0,
    val adminFee: Double = 0.0,
    val adminFeeAsExpense: Boolean = false,
    val entryAvgPrice: Double = 0.0,
    val realizedPnl: Double = 0.0,
    val walletName: String = "",
    val linkedTxId: String = "",
    val linkedFeeTxId: String = "",
    val tradeDate: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
    val note: String = ""
) {
    val totalUnitsOrShares: Double
        get() = quantity.coerceAtLeast(0.0) * shareMultiplier.coerceAtLeast(1.0)

    val effectiveTransactionPricePerUnit: Double
        get() {
            val units = totalUnitsOrShares
            return if (units > 0.0 && tradeType == InvestmentTradeType.BUY && totalAmount > 0.0) {
                totalAmount / units
            } else {
                pricePerUnit
            }
        }

    val realizedPnlPercent: Double
        get() {
            val costBasis = totalUnitsOrShares * entryAvgPrice
            return if (tradeType == InvestmentTradeType.SELL && costBasis > 0.0) {
                (realizedPnl / costBasis) * 100.0
            } else 0.0
        }
}
