package com.example.util

import com.example.data.model.AccountWallet
import com.example.data.model.AssetItem
import com.example.data.model.DebtItem
import com.example.data.model.DebtType
import com.example.data.model.InvestmentAsset
import com.example.data.model.InvestmentTradeRecord
import com.example.data.model.InvestmentTradeType
import com.example.data.model.Transaction
import com.example.data.model.TransactionType
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.components.FinancialDataPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

enum class ChartPeriod(val label: String, val shortLabel: String) {
    SEVEN_DAYS("7 Hari", "7D"),
    ONE_WEEK("1 Minggu", "1W"),
    ONE_MONTH("1 Bulan", "1M"),
    THREE_MONTHS("3 Bulan", "3M"),
    ONE_YEAR("1 Tahun", "1Y"),
    ALL("Semua", "ALL")
}

data class ChartSeriesData(
    val startLabel: String,
    val midLabel: String,
    val endLabel: String,
    val points: List<Float>, // Normalized 0f..1f for canvas
    val rawValues: List<Double>,
    val total: Double,
    val averagePerDay: Double,
    val peakValue: Double,
    val peakDayLabel: String,
    val topCategory: String,
    val topCategoryAmount: Double,
    val percentChange: Double,
    val isPositive: Boolean,
    val deltaAmount: Double = 0.0,
    val trendDirection: Int = if (deltaAmount > 10.0) 1 else if (deltaAmount < -10.0) -1 else 0, // 1: Naik (Hijau), -1: Turun (Merah), 0: Netral (Abu-abu)
    val pointLabels: List<String> = emptyList()
)

data class MonthlyNetWorthBar(
    val monthName: String,
    val value: Double,
    val formattedValue: String,
    val trendDirection: Int, // 1: Naik (Hijau), -1: Turun (Merah), 0: Netral (Abu-abu)
    val heightRatio: Float
)

data class CumulativeComparisonData(
    val incomePoints: List<Float>,
    val expensePoints: List<Float>,
    val totalIncome: Double,
    val totalExpense: Double,
    val savedAmount: Double,
    val savingsRatePercent: Int,
    val summaryTakeaway: String,
    val isIncomeHigher: Boolean,
    val trendDirection: Int = if (savedAmount > 10.0) 1 else if (savedAmount < -10.0) -1 else 0,
    val rawIncomeList: List<Double> = emptyList(),
    val rawExpenseList: List<Double> = emptyList(),
    val dayLabels: List<String> = emptyList()
)

object ChartDataHelper {

    fun getTrendColor(trendDirection: Int): Color = when {
        trendDirection > 0 -> Color(0xFF10B981) // Hijau jika naik
        trendDirection < 0 -> Color(0xFFEF4444) // Merah jika turun
        else -> Color(0xFF94A3B8) // Abu-abu jika netral
    }

    fun DrawScope.drawDashedChartGrid(
        horizontalLines: Int = 3,
        verticalLines: Int = 3,
        gridColor: Color = Color(0xFF334155).copy(alpha = 0.45f),
        drawFrame: Boolean = true
    ) {
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        for (i in 1..horizontalLines) {
            val y = size.height * (i.toFloat() / (horizontalLines + 1))
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect
            )
        }
        for (j in 1..verticalLines) {
            val x = size.width * (j.toFloat() / (verticalLines + 1))
            drawLine(
                color = gridColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect
            )
        }
        if (drawFrame) {
            drawRect(
                color = gridColor.copy(alpha = 0.4f),
                size = size,
                style = Stroke(width = 1.dp.toPx(), pathEffect = dashEffect)
            )
        }
    }

    private val monthNamesShort = listOf(
        "", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun getExpenseTrend(
        transactions: List<Transaction>,
        period: ChartPeriod,
        currentMonth: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
        currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)
    ): ChartSeriesData {
        val expenseTxs = transactions.filter { it.type == TransactionType.EXPENSE }

        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.YEAR, currentYear)
            set(java.util.Calendar.MONTH, currentMonth - 1)
        }
        val daysInMonth = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
        val curMonthName = monthNamesShort.getOrElse(currentMonth) { "Bln" }

        return when (period) {
            ChartPeriod.SEVEN_DAYS -> {
                // Last 7 days of the selected month
                val startD = (daysInMonth - 6).coerceAtLeast(1)
                val days = (startD..daysInMonth).toList()
                val dailyTotals = days.map { day ->
                    expenseTxs.filter { it.monthIndex == currentMonth && it.year == currentYear && it.dayOfMonth == day }
                        .sumOf { it.amount }
                }
                val total = dailyTotals.sum()
                val avg = if (days.isNotEmpty()) total / days.size else 0.0
                val maxVal = dailyTotals.maxOrNull() ?: 1.0
                val maxIdx = dailyTotals.indexOf(maxVal)
                val peakDay = if (maxIdx >= 0 && maxVal > 0) "${days[maxIdx]} $curMonthName" else "$startD $curMonthName"

                val catGroups = expenseTxs.filter { it.monthIndex == currentMonth && it.year == currentYear && it.dayOfMonth in days }
                    .groupBy { it.category }
                val topCat = catGroups.maxByOrNull { entry -> entry.value.sumOf { it.amount } }
                val topCatName = topCat?.key ?: "Other"
                val topCatAmount = topCat?.value?.sumOf { it.amount } ?: total

                // Previous 7-day window for true percent change
                val prevStartD = (startD - 7).coerceAtLeast(1)
                val prevEndD = (startD - 1).coerceAtLeast(1)
                val prevTotal = (prevStartD..prevEndD).sumOf { d ->
                    expenseTxs.filter { it.monthIndex == currentMonth && it.year == currentYear && it.dayOfMonth == d }.sumOf { it.amount }
                }
                val pctChange = if (prevTotal > 0) (((total - prevTotal) / prevTotal) * 100.0) else 0.0

                val normalized = normalizePoints(dailyTotals)

                ChartSeriesData(
                    startLabel = "$startD $curMonthName",
                    midLabel = "${startD + 3} $curMonthName",
                    endLabel = "$daysInMonth $curMonthName",
                    points = normalized,
                    rawValues = dailyTotals,
                    total = total,
                    averagePerDay = avg,
                    peakValue = maxVal,
                    peakDayLabel = peakDay,
                    topCategory = topCatName,
                    topCategoryAmount = topCatAmount,
                    percentChange = pctChange,
                    isPositive = pctChange <= 0,
                    deltaAmount = total - prevTotal,
                    trendDirection = if (pctChange < -1.0) 1 else if (pctChange > 1.0) -1 else 0,
                    pointLabels = days.map { "$it $curMonthName" }
                )
            }
            ChartPeriod.ONE_WEEK -> {
                // First 7 days of month
                val days = (1..7.coerceAtMost(daysInMonth)).toList()
                val dailyTotals = days.map { day ->
                    expenseTxs.filter { it.monthIndex == currentMonth && it.year == currentYear && it.dayOfMonth == day }
                        .sumOf { it.amount }
                }
                val total = dailyTotals.sum()
                val avg = if (days.isNotEmpty()) total / days.size else 0.0
                val maxVal = dailyTotals.maxOrNull() ?: 1.0
                val maxIdx = dailyTotals.indexOf(maxVal)
                val peakDay = if (maxIdx >= 0 && maxVal > 0) "${days[maxIdx]} $curMonthName" else "1 $curMonthName"

                val catGroups = expenseTxs.filter { it.monthIndex == currentMonth && it.year == currentYear && it.dayOfMonth in days }
                    .groupBy { it.category }
                val topCat = catGroups.maxByOrNull { entry -> entry.value.sumOf { it.amount } }

                // Compare with previous month's same 7 days
                val prevM = if (currentMonth > 1) currentMonth - 1 else 12
                val prevY = if (currentMonth > 1) currentYear else currentYear - 1
                val prevTotal = (1..7).sumOf { d ->
                    expenseTxs.filter { it.monthIndex == prevM && it.year == prevY && it.dayOfMonth == d }.sumOf { it.amount }
                }
                val pctChange = if (prevTotal > 0) (((total - prevTotal) / prevTotal) * 100.0) else 0.0

                val normalized = normalizePoints(dailyTotals)

                ChartSeriesData(
                    startLabel = "1 $curMonthName",
                    midLabel = "4 $curMonthName",
                    endLabel = "${days.lastOrNull() ?: 7} $curMonthName",
                    points = normalized,
                    rawValues = dailyTotals,
                    total = total,
                    averagePerDay = avg,
                    peakValue = maxVal,
                    peakDayLabel = peakDay,
                    topCategory = topCat?.key ?: "Other",
                    topCategoryAmount = topCat?.value?.sumOf { it.amount } ?: total,
                    percentChange = pctChange,
                    isPositive = pctChange <= 0,
                    deltaAmount = total - prevTotal,
                    trendDirection = if (pctChange < -1.0) 1 else if (pctChange > 1.0) -1 else 0,
                    pointLabels = days.map { "$it $curMonthName" }
                )
            }
            ChartPeriod.ONE_MONTH -> {
                // 1..daysInMonth of month
                val days = (1..daysInMonth).toList()
                val dailyTotals = days.map { day ->
                    expenseTxs.filter { it.monthIndex == currentMonth && it.year == currentYear && it.dayOfMonth == day }
                        .sumOf { it.amount }
                }
                val total = dailyTotals.sum()
                val avg = if (total > 0) total / daysInMonth.toDouble() else 0.0
                val maxVal = dailyTotals.maxOrNull() ?: 1.0
                val maxIdx = dailyTotals.indexOf(maxVal)
                val peakDay = if (maxIdx >= 0 && maxVal > 0) "${days[maxIdx]} $curMonthName" else "1 $curMonthName"

                val catGroups = expenseTxs.filter { it.monthIndex == currentMonth && it.year == currentYear }
                    .groupBy { it.category }
                val topCat = catGroups.maxByOrNull { entry -> entry.value.sumOf { it.amount } }

                // Compare with previous month total
                val prevM = if (currentMonth > 1) currentMonth - 1 else 12
                val prevY = if (currentMonth > 1) currentYear else currentYear - 1
                val prevTotal = expenseTxs.filter { it.monthIndex == prevM && it.year == prevY }.sumOf { it.amount }
                val pctChange = if (prevTotal > 0) (((total - prevTotal) / prevTotal) * 100.0) else 0.0

                val normalized = normalizePoints(dailyTotals)

                ChartSeriesData(
                    startLabel = "1 $curMonthName",
                    midLabel = "${daysInMonth / 2} $curMonthName",
                    endLabel = "$daysInMonth $curMonthName",
                    points = normalized,
                    rawValues = dailyTotals,
                    total = total,
                    averagePerDay = avg,
                    peakValue = maxVal,
                    peakDayLabel = peakDay,
                    topCategory = topCat?.key ?: "Other",
                    topCategoryAmount = topCat?.value?.sumOf { it.amount } ?: total,
                    percentChange = pctChange,
                    isPositive = pctChange <= 0,
                    deltaAmount = total - prevTotal,
                    trendDirection = if (pctChange < -1.0) 1 else if (pctChange > 1.0) -1 else 0,
                    pointLabels = days.map { "$it $curMonthName" }
                )
            }
            ChartPeriod.THREE_MONTHS -> {
                // Dynamically take 3 months ending at currentMonth, currentYear
                val months = (2 downTo 0).map { offset ->
                    var m = currentMonth - offset
                    var y = currentYear
                    while (m <= 0) {
                        m += 12
                        y -= 1
                    }
                    Triple(m, y, monthNamesShort.getOrElse(m) { "" })
                }
                val monthTotals = months.map { (m, y, _) ->
                    expenseTxs.filter { it.monthIndex == m && it.year == y }.sumOf { it.amount }
                }
                val total = monthTotals.sum()
                val avg = total / 90.0
                val maxVal = monthTotals.maxOrNull() ?: 1.0
                val maxIdx = monthTotals.indexOf(maxVal)
                val peakLabel = if (maxIdx >= 0) "${months[maxIdx].third} ${months[maxIdx].second}" else curMonthName

                val catGroups = expenseTxs.filter { tx ->
                    months.any { (m, y, _) -> tx.monthIndex == m && tx.year == y }
                }.groupBy { it.category }
                val topCat = catGroups.maxByOrNull { entry -> entry.value.sumOf { it.amount } }

                // Compare with previous 3 months
                val prev3Months = (5 downTo 3).map { offset ->
                    var m = currentMonth - offset
                    var y = currentYear
                    while (m <= 0) {
                        m += 12
                        y -= 1
                    }
                    Pair(m, y)
                }
                val prev3Total = prev3Months.sumOf { (m, y) ->
                    expenseTxs.filter { it.monthIndex == m && it.year == y }.sumOf { it.amount }
                }
                val pctChange = if (prev3Total > 0) (((total - prev3Total) / prev3Total) * 100.0) else 0.0

                val normalized = normalizePoints(monthTotals)

                ChartSeriesData(
                    startLabel = "${months.firstOrNull()?.third ?: ""} ${months.firstOrNull()?.second ?: ""}".trim(),
                    midLabel = if (months.size > 1) "${months[1].third} ${months[1].second}" else "",
                    endLabel = "${months.lastOrNull()?.third ?: ""} ${months.lastOrNull()?.second ?: ""}".trim(),
                    points = normalized,
                    rawValues = monthTotals,
                    total = total,
                    averagePerDay = avg,
                    peakValue = maxVal,
                    peakDayLabel = peakLabel,
                    topCategory = topCat?.key ?: "Other",
                    topCategoryAmount = topCat?.value?.sumOf { it.amount } ?: total,
                    percentChange = pctChange,
                    isPositive = pctChange <= 0,
                    deltaAmount = total - prev3Total,
                    trendDirection = if (pctChange < -1.0) 1 else if (pctChange > 1.0) -1 else 0,
                    pointLabels = months.map { "${it.third} ${it.second}" }
                )
            }
            ChartPeriod.ONE_YEAR, ChartPeriod.ALL -> {
                // 12 months Jan..Des of currentYear
                val months = (1..12).toList()
                val monthTotals = months.map { m ->
                    expenseTxs.filter { it.monthIndex == m && it.year == currentYear }.sumOf { it.amount }
                }
                val total = monthTotals.sum()
                val avg = if (total > 0) total / 365.0 else 0.0
                val maxVal = monthTotals.maxOrNull() ?: 1.0
                val maxIdx = monthTotals.indexOf(maxVal)
                val peakLabel = if (maxIdx >= 0) "${monthNamesShort[months[maxIdx]]} $currentYear" else curMonthName

                val catGroups = expenseTxs.filter { it.year == currentYear }.groupBy { it.category }
                val topCat = catGroups.maxByOrNull { entry -> entry.value.sumOf { it.amount } }

                // Compare with previous year
                val prevYearTotal = expenseTxs.filter { it.year == currentYear - 1 }.sumOf { it.amount }
                val pctChange = if (prevYearTotal > 0) (((total - prevYearTotal) / prevYearTotal) * 100.0) else 0.0

                val normalized = normalizePoints(monthTotals)

                ChartSeriesData(
                    startLabel = "Jan $currentYear",
                    midLabel = "Jun $currentYear",
                    endLabel = "Des $currentYear",
                    points = normalized,
                    rawValues = monthTotals,
                    total = total,
                    averagePerDay = avg,
                    peakValue = maxVal,
                    peakDayLabel = peakLabel,
                    topCategory = topCat?.key ?: "Other",
                    topCategoryAmount = topCat?.value?.sumOf { it.amount } ?: total,
                    percentChange = pctChange,
                    isPositive = pctChange <= 0,
                    deltaAmount = total - prevYearTotal,
                    trendDirection = if (pctChange < -1.0) 1 else if (pctChange > 1.0) -1 else 0,
                    pointLabels = months.map { "${monthNamesShort[it]} $currentYear" }
                )
            }
        }
    }

    fun parseDateParts(dateStr: String): Triple<Int, Int, Int>? {
        val clean = dateStr.trim()
        if (clean.isBlank()) return null
        val parts = clean.split(" ").filter { it.isNotBlank() }
        if (parts.size >= 3) {
            val d = parts[0].filter { it.isDigit() }.toIntOrNull() ?: return null
            val mIdx = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
                .indexOfFirst { it.equals(parts[1], ignoreCase = true) }
            val m = if (mIdx >= 0) mIdx + 1 else return null
            val y = parts[2].filter { it.isDigit() }.toIntOrNull() ?: return null
            return Triple(d, m, y)
        }
        if (clean.contains("-")) {
            val dashParts = clean.split("-")
            if (dashParts.size == 3) {
                val y = dashParts[0].filter { it.isDigit() }.toIntOrNull() ?: return null
                val m = dashParts[1].filter { it.isDigit() }.toIntOrNull() ?: return null
                val d = dashParts[2].filter { it.isDigit() }.toIntOrNull() ?: return null
                return Triple(d, m, y)
            }
        }
        return null
    }

    fun getNetWorthTrend(
        wallets: List<AccountWallet>,
        assets: List<AssetItem>,
        debts: List<DebtItem>,
        transactions: List<Transaction>,
        subTab: Int, // 0: Nilai Bersih, 1: Akun, 2: Aset, 3: Utang
        period: ChartPeriod,
        referenceDay: Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH),
        referenceMonth: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
        referenceYear: Int = Calendar.getInstance().get(Calendar.YEAR),
        investmentAssets: List<InvestmentAsset> = emptyList(),
        investmentTrades: List<InvestmentTradeRecord> = emptyList()
    ): ChartSeriesData {
        val netWorthWallets = wallets.filterNot { it.excludeFromNetWorth }
        val netWorthWalletBal = netWorthWallets.sumOf { it.balance }
        val totalWalletBal = wallets.sumOf { it.balance }
        val totalAssetsVal = assets.sumOf { it.realValue } + investmentAssets.sumOf { it.currentValue }
        val totalDebtVal = debts.filter { it.type == DebtType.BORROWED }.sumOf { it.totalAmount - it.paidAmount }
        val netWorthVal = netWorthWalletBal + totalAssetsVal - totalDebtVal

        val targetVal = when (subTab) {
            0 -> netWorthVal
            1 -> totalWalletBal
            2 -> totalAssetsVal
            else -> totalDebtVal
        }

        // Anchor reference date to the latest transaction if available
        val latestTx = transactions.maxByOrNull { it.year * 10000 + it.monthIndex * 100 + it.dayOfMonth }
        val curYear = latestTx?.year ?: Calendar.getInstance().get(Calendar.YEAR)
        val curMonth = latestTx?.monthIndex ?: (Calendar.getInstance().get(Calendar.MONTH) + 1)
        val curDay = latestTx?.dayOfMonth ?: Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

        val monthNames = listOf("", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

        val tradeDateParts = investmentTrades.map { trade ->
            val cal = Calendar.getInstance().apply { timeInMillis = trade.tradeDate }
            val delta = if (trade.tradeType == InvestmentTradeType.BUY) trade.totalAmount else -trade.totalAmount
            Triple(
                cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.YEAR)
            ) to delta
        }

        // Helper to compute daily delta for wallets, assets, and debts
        fun getDailyDelta(d: Int, m: Int, y: Int): Double {
            val walletDelta = transactions.filter { it.year == y && it.monthIndex == m && it.dayOfMonth == d && it.type == TransactionType.INCOME }.sumOf { it.amount } -
                    transactions.filter { it.year == y && it.monthIndex == m && it.dayOfMonth == d && it.type == TransactionType.EXPENSE }.sumOf { it.amount } -
                    transactions.filter { it.year == y && it.monthIndex == m && it.dayOfMonth == d && it.type == TransactionType.TRANSFER }.sumOf { it.transferFee }

            val legacyAssetDelta = assets.flatMap { it.records }.filter { rec ->
                val p = parseDateParts(rec.date)
                p != null && p.first == d && p.second == m && p.third == y
            }.sumOf { if (it.isIncrease) it.amount else -it.amount }
            val invAssetDelta = tradeDateParts
                .filter { (parts, _) -> parts.first == d && parts.second == m && parts.third == y }
                .sumOf { it.second }
            val assetDelta = legacyAssetDelta + invAssetDelta

            val debtDelta = debts.filter { it.type == DebtType.BORROWED }.flatMap { it.records }.filter { rec ->
                val p = parseDateParts(rec.date)
                p != null && p.first == d && p.second == m && p.third == y
            }.sumOf { if (it.type == "Pinjam Lagi") it.amount else -it.amount }

            return when (subTab) {
                0 -> walletDelta + assetDelta - debtDelta
                1 -> walletDelta
                2 -> assetDelta
                else -> debtDelta
            }
        }

        // Helper to compute monthly delta for wallets, assets, and debts
        fun getMonthlyDelta(m: Int, y: Int): Double {
            val walletDelta = transactions.filter { it.year == y && it.monthIndex == m && it.type == TransactionType.INCOME }.sumOf { it.amount } -
                    transactions.filter { it.year == y && it.monthIndex == m && it.type == TransactionType.EXPENSE }.sumOf { it.amount } -
                    transactions.filter { it.year == y && it.monthIndex == m && it.type == TransactionType.TRANSFER }.sumOf { it.transferFee }

            val legacyAssetDelta = assets.flatMap { it.records }.filter { rec ->
                val p = parseDateParts(rec.date)
                p != null && p.second == m && p.third == y
            }.sumOf { if (it.isIncrease) it.amount else -it.amount }
            val invAssetDelta = tradeDateParts
                .filter { (parts, _) -> parts.second == m && parts.third == y }
                .sumOf { it.second }
            val assetDelta = legacyAssetDelta + invAssetDelta

            val debtDelta = debts.filter { it.type == DebtType.BORROWED }.flatMap { it.records }.filter { rec ->
                val p = parseDateParts(rec.date)
                p != null && p.second == m && p.third == y
            }.sumOf { if (it.type == "Pinjam Lagi") it.amount else -it.amount }

            return when (subTab) {
                0 -> walletDelta + assetDelta - debtDelta
                1 -> walletDelta
                2 -> assetDelta
                else -> debtDelta
            }
        }

        val rawList = mutableListOf<Double>()
        val startLbl: String
        val midLbl: String
        val endLbl: String

        fun clampIfNeeded(v: Double): Double = if (subTab == 0) v else v.coerceAtLeast(0.0)

        when (period) {
            ChartPeriod.SEVEN_DAYS -> {
                val dayList = mutableListOf<Triple<Int, Int, Int>>() // day, month, year
                val c = Calendar.getInstance().apply {
                    set(Calendar.YEAR, curYear)
                    set(Calendar.MONTH, curMonth - 1)
                    set(Calendar.DAY_OF_MONTH, curDay)
                }
                for (offset in 6 downTo 0) {
                    val temp = Calendar.getInstance().apply {
                        timeInMillis = c.timeInMillis
                        add(Calendar.DAY_OF_MONTH, -offset)
                    }
                    dayList.add(Triple(temp.get(Calendar.DAY_OF_MONTH), temp.get(Calendar.MONTH) + 1, temp.get(Calendar.YEAR)))
                }

                val f = dayList.firstOrNull()
                val m = dayList.getOrNull(3)
                val l = dayList.lastOrNull()
                startLbl = if (f != null) "${f.first} ${monthNames.getOrElse(f.second) { "" }}" else ""
                midLbl = if (m != null) "${m.first} ${monthNames.getOrElse(m.second) { "" }}" else ""
                endLbl = if (l != null) "${l.first} ${monthNames.getOrElse(l.second) { "" }}" else ""

                val dailyDeltas = dayList.map { (d, m, y) -> getDailyDelta(d, m, y) }
                for (i in 0 until 7) {
                    val futureDelta = (i + 1 until 7).sumOf { dailyDeltas[it] }
                    rawList.add(clampIfNeeded(targetVal - futureDelta))
                }
            }
            ChartPeriod.ONE_WEEK -> {
                val dayList = (1..7).map { (curDay - 7 + it).coerceAtLeast(1) }
                startLbl = "${dayList.firstOrNull() ?: 1} ${monthNames.getOrElse(curMonth) { "" }}"
                midLbl = "${dayList.getOrNull(3) ?: 4} ${monthNames.getOrElse(curMonth) { "" }}"
                endLbl = "${dayList.lastOrNull() ?: 7} ${monthNames.getOrElse(curMonth) { "" }}"

                val dailyDeltas = dayList.map { d -> getDailyDelta(d, curMonth, curYear) }
                for (i in 0 until 7) {
                    val futureDelta = (i + 1 until 7).sumOf { dailyDeltas[it] }
                    rawList.add(clampIfNeeded(targetVal - futureDelta))
                }
            }
            ChartPeriod.ONE_MONTH -> {
                val dayList = mutableListOf<Triple<Int, Int, Int>>() // day, month, year
                val c = Calendar.getInstance().apply {
                    set(Calendar.YEAR, curYear)
                    set(Calendar.MONTH, curMonth - 1)
                    set(Calendar.DAY_OF_MONTH, curDay)
                }
                for (offset in 29 downTo 0) {
                    val temp = Calendar.getInstance().apply {
                        timeInMillis = c.timeInMillis
                        add(Calendar.DAY_OF_MONTH, -offset)
                    }
                    dayList.add(Triple(temp.get(Calendar.DAY_OF_MONTH), temp.get(Calendar.MONTH) + 1, temp.get(Calendar.YEAR)))
                }

                val f = dayList.firstOrNull()
                val m = dayList.getOrNull(15)
                val l = dayList.lastOrNull()
                startLbl = if (f != null) "${f.first} ${monthNames.getOrElse(f.second) { "" }}" else ""
                midLbl = if (m != null) "${m.first} ${monthNames.getOrElse(m.second) { "" }}" else ""
                endLbl = if (l != null) "${l.first} ${monthNames.getOrElse(l.second) { "" }}" else ""

                val dailyDeltas = dayList.map { (d, m, y) -> getDailyDelta(d, m, y) }
                for (i in 0 until 30) {
                    val futureDelta = (i + 1 until 30).sumOf { dailyDeltas[it] }
                    rawList.add(clampIfNeeded(targetVal - futureDelta))
                }
            }
            ChartPeriod.THREE_MONTHS -> {
                val m1 = if (curMonth - 2 <= 0) curMonth - 2 + 12 else curMonth - 2
                val m2 = if (curMonth - 1 <= 0) curMonth - 1 + 12 else curMonth - 1
                val m3 = curMonth
                val months = listOf(m1, m2, m3)

                startLbl = monthNames[m1]
                midLbl = monthNames[m2]
                endLbl = monthNames[m3]

                val monthlyDeltas = months.map { m ->
                    val y = if (m > curMonth) curYear - 1 else curYear
                    getMonthlyDelta(m, y)
                }
                val m1Net = targetVal - monthlyDeltas[1] - monthlyDeltas[2]
                val m2Net = targetVal - monthlyDeltas[2]
                val m3Net = targetVal
                rawList.addAll(listOf(
                    clampIfNeeded(m1Net),
                    clampIfNeeded(m1Net + (m2Net - m1Net) * 0.5),
                    clampIfNeeded(m2Net),
                    clampIfNeeded(m2Net + (m3Net - m2Net) * 0.5),
                    clampIfNeeded(m3Net)
                ))
            }
            ChartPeriod.ONE_YEAR, ChartPeriod.ALL -> {
                startLbl = "Jan $curYear"
                midLbl = "Jun $curYear"
                endLbl = "Des $curYear"

                val monthlyDeltas = (1..12).map { m -> getMonthlyDelta(m, curYear) }
                for (i in 0 until 12) {
                    val futureDelta = (i + 1 until 12).sumOf { monthlyDeltas[it] }
                    rawList.add(clampIfNeeded(targetVal - futureDelta))
                }
            }
        }

        val startVal = rawList.firstOrNull() ?: targetVal
        val endVal = rawList.lastOrNull() ?: targetVal
        val calculatedDelta = endVal - startVal
        val percent = if (startVal != 0.0) {
            (calculatedDelta / kotlin.math.abs(startVal)) * 100.0
        } else if (endVal > 0.0) {
            100.0
        } else if (endVal < 0.0) {
            -100.0
        } else {
            0.0
        }

        // Trend direction: For debt (subTab == 3), decreasing debt is positive (1), increasing is negative (-1)
        val isPos = if (subTab == 3) calculatedDelta <= 0 else calculatedDelta >= 0
        val trend = if (subTab == 3) {
            if (calculatedDelta < -100.0) 1 else if (calculatedDelta > 100.0) -1 else 0
        } else {
            if (calculatedDelta > 100.0) 1 else if (calculatedDelta < -100.0) -1 else 0
        }

        val normalized = normalizePoints(rawList)

        return ChartSeriesData(
            startLabel = startLbl,
            midLabel = midLbl,
            endLabel = endLbl,
            points = normalized,
            rawValues = rawList,
            total = targetVal,
            averagePerDay = if (rawList.isNotEmpty()) rawList.average() else targetVal,
            peakValue = rawList.maxOrNull() ?: targetVal,
            peakDayLabel = endLbl,
            topCategory = "",
            topCategoryAmount = 0.0,
            percentChange = percent,
            isPositive = isPos,
            deltaAmount = calculatedDelta,
            trendDirection = trend
        )
    }

    fun getMonthlyNetWorthBars(
        wallets: List<AccountWallet>,
        assets: List<AssetItem>,
        debts: List<DebtItem>,
        transactions: List<Transaction>,
        investmentAssets: List<InvestmentAsset> = emptyList()
    ): List<MonthlyNetWorthBar> {
        val totalWalletBal = wallets.sumOf { it.balance }
        val totalAssetsVal = assets.sumOf { it.realValue } + investmentAssets.sumOf { it.currentValue }
        val totalDebtVal = debts.filter { it.type == DebtType.BORROWED }.sumOf { it.totalAmount - it.paidAmount }
        val currentNetWorth = totalWalletBal + totalAssetsVal - totalDebtVal

        val latestTx = transactions.maxByOrNull { it.year * 10000 + it.monthIndex * 100 + it.dayOfMonth }
        val endYear = latestTx?.year ?: Calendar.getInstance().get(Calendar.YEAR)
        val endMonth = latestTx?.monthIndex ?: (Calendar.getInstance().get(Calendar.MONTH) + 1)

        val monthNames = listOf("", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

        val monthsList = mutableListOf<Pair<Int, Int>>() // Pair(monthIndex, year)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, endYear)
            set(Calendar.MONTH, endMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        for (i in 5 downTo 0) {
            val c = Calendar.getInstance().apply {
                timeInMillis = cal.timeInMillis
                add(Calendar.MONTH, -i)
            }
            monthsList.add(Pair(c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR)))
        }

        val monthlyCashflows = monthsList.map { (m, y) ->
            val inc = transactions.filter { it.year == y && it.monthIndex == m && it.type == TransactionType.INCOME }.sumOf { it.amount }
            val exp = transactions.filter { it.year == y && it.monthIndex == m && it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            inc - exp
        }

        val netWorthValues = mutableListOf<Double>()
        for (i in 0 until 6) {
            val futureDelta = (i + 1 until 6).sumOf { monthlyCashflows[it] }
            val nw = currentNetWorth - futureDelta
            netWorthValues.add(nw)
        }

        val maxAbs = netWorthValues.maxOfOrNull { Math.abs(it) }?.coerceAtLeast(1000.0) ?: 1.0

        return netWorthValues.mapIndexed { index, nw ->
            val (m, _) = monthsList[index]
            val prevVal = if (index > 0) netWorthValues[index - 1] else nw
            val diff = nw - prevVal
            val trend = if (diff > 1000.0) 1 else if (diff < -1000.0) -1 else 0

            val formatted = CurrencyHelper.formatCompact(Math.abs(nw))
            val sign = if (nw < 0) "-" else ""
            val ratio = if (Math.abs(nw) < 0.01) 0.05f else (Math.abs(nw) / maxAbs).toFloat().coerceIn(0.12f, 1.0f)

            MonthlyNetWorthBar(
                monthName = monthNames.getOrElse(m) { "Bln" },
                value = nw,
                formattedValue = "$sign$formatted",
                trendDirection = trend,
                heightRatio = ratio
            )
        }
    }

    fun getAssetValuationTrend(
        asset: AssetItem,
        period: ChartPeriod
    ): ChartSeriesData {
        val now = Calendar.getInstance()
        val curDay = now.get(Calendar.DAY_OF_MONTH)
        val curMonth = now.get(Calendar.MONTH) + 1
        val curYear = now.get(Calendar.YEAR)
        val mName = monthNamesShort.getOrElse(curMonth) { "Bln" }

        val (startLbl, midLbl, endLbl, count) = when (period) {
            ChartPeriod.SEVEN_DAYS -> {
                val sDay = (curDay - 6).coerceAtLeast(1)
                Quadruple("$sDay $mName", "${(sDay + 3)} $mName", "$curDay $mName", 7)
            }
            ChartPeriod.ONE_WEEK -> {
                val sDay = (curDay - 6).coerceAtLeast(1)
                Quadruple("$sDay $mName", "${(sDay + 3)} $mName", "$curDay $mName", 7)
            }
            ChartPeriod.ONE_MONTH -> {
                Quadruple("1 $mName", "15 $mName", "$curDay $mName", 30)
            }
            ChartPeriod.THREE_MONTHS -> {
                val m1 = if (curMonth >= 3) curMonth - 2 else curMonth + 10
                Quadruple("${monthNamesShort.getOrElse(m1) { "" }}", "${monthNamesShort.getOrElse((curMonth - 1).coerceAtLeast(1)) { "" }}", "$mName $curYear", 12)
            }
            ChartPeriod.ONE_YEAR, ChartPeriod.ALL -> {
                Quadruple("Jan $curYear", "Jun $curYear", "$mName $curYear", 12)
            }
        }

        val baseVal = asset.realValue.coerceAtLeast(asset.value)
        val perf = asset.calculatedPerformancePercent
        val rawList = mutableListOf<Double>()
        val startVal = if (perf != 0.0) baseVal / (1.0 + (perf / 100.0)) else baseVal

        for (i in 0 until count) {
            val progress = i.toFloat() / (count - 1).coerceAtLeast(1)
            val v = startVal + (baseVal - startVal) * progress
            rawList.add(v.coerceAtLeast(0.0))
        }

        val normalized = normalizePoints(rawList)
        return ChartSeriesData(
            startLabel = startLbl,
            midLabel = midLbl,
            endLabel = endLbl,
            points = normalized,
            rawValues = rawList,
            total = baseVal,
            averagePerDay = baseVal / count,
            peakValue = rawList.maxOrNull() ?: baseVal,
            peakDayLabel = endLbl,
            topCategory = asset.assetType,
            topCategoryAmount = baseVal,
            percentChange = perf,
            isPositive = perf >= 0,
            deltaAmount = baseVal - startVal,
            trendDirection = if (perf > 0.01) 1 else if (perf < -0.01) -1 else 0
        )
    }

    fun getWalletBalanceTrend(
        wallet: AccountWallet,
        transactions: List<Transaction>,
        period: ChartPeriod
    ): ChartSeriesData {
        val now = Calendar.getInstance()
        val curDay = now.get(Calendar.DAY_OF_MONTH)
        val curMonth = now.get(Calendar.MONTH) + 1
        val curYear = now.get(Calendar.YEAR)
        val mName = monthNamesShort.getOrElse(curMonth) { "Bln" }

        val walletTxs = transactions.filter { it.accountName.equals(wallet.name, ignoreCase = true) }

        val (startLbl, midLbl, endLbl, count) = when (period) {
            ChartPeriod.SEVEN_DAYS -> {
                val sDay = (curDay - 6).coerceAtLeast(1)
                Quadruple("$sDay $mName", "${sDay + 3} $mName", "$curDay $mName", 7)
            }
            ChartPeriod.ONE_WEEK -> {
                val sDay = (curDay - 6).coerceAtLeast(1)
                Quadruple("$sDay $mName", "${sDay + 3} $mName", "$curDay $mName", 7)
            }
            ChartPeriod.ONE_MONTH -> {
                Quadruple("1 $mName", "15 $mName", "$curDay $mName", 30)
            }
            ChartPeriod.THREE_MONTHS -> {
                val m1 = if (curMonth >= 3) curMonth - 2 else curMonth + 10
                Quadruple("${monthNamesShort.getOrElse(m1) { "" }}", "${monthNamesShort.getOrElse((curMonth - 1).coerceAtLeast(1)) { "" }}", "$mName $curYear", 12)
            }
            ChartPeriod.ONE_YEAR, ChartPeriod.ALL -> {
                Quadruple("Jan $curYear", "Jun $curYear", "$mName $curYear", 12)
            }
        }

        val curBal = wallet.balance
        val rawList = mutableListOf<Double>()
        // Calculate progression based on recent transaction movements
        val txNet = walletTxs.filter { it.monthIndex == curMonth && it.year == curYear }
            .sumOf { if (it.type == TransactionType.INCOME) it.amount else -it.amount }
        val startBal = (curBal - txNet).coerceAtLeast(0.0)

        for (i in 0 until count) {
            val progress = i.toFloat() / (count - 1).coerceAtLeast(1)
            val v = startBal + (curBal - startBal) * progress
            rawList.add(v.coerceAtLeast(0.0))
        }

        val calculatedDelta = curBal - startBal
        val pct = if (startBal > 0) (calculatedDelta / startBal) * 100.0 else if (curBal > 0) 100.0 else 0.0

        val normalized = normalizePoints(rawList)
        return ChartSeriesData(
            startLabel = startLbl,
            midLabel = midLbl,
            endLabel = endLbl,
            points = normalized,
            rawValues = rawList,
            total = curBal,
            averagePerDay = curBal / count,
            peakValue = rawList.maxOrNull() ?: curBal,
            peakDayLabel = endLbl,
            topCategory = wallet.bankType,
            topCategoryAmount = curBal,
            percentChange = pct,
            isPositive = calculatedDelta >= 0,
            deltaAmount = calculatedDelta,
            trendDirection = if (calculatedDelta > 100.0) 1 else if (calculatedDelta < -100.0) -1 else 0
        )
    }

    private fun normalizePoints(values: List<Double>): List<Float> {
        if (values.isEmpty()) return listOf(0.5f, 0.5f)
        val min = values.minOrNull() ?: 0.0
        val max = values.maxOrNull() ?: 1.0
        val diff = max - min
        if (diff < 0.001) {
            return values.map { 0.5f }
        }

        return values.map {
            // Keep points comfortably inside 0.15f..0.90f range so lines look elegant
            (0.15f + ((it - min) / diff * 0.75f).toFloat()).coerceIn(0.05f, 0.95f)
        }
    }

    fun getCumulativeComparison(
        transactions: List<Transaction>,
        month: Int,
        year: Int,
        walletFilter: String = "Semua"
    ): CumulativeComparisonData {
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.YEAR, year)
            set(java.util.Calendar.MONTH, month - 1)
        }
        val daysInMonth = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH)
        val curMonthName = monthNamesShort.getOrElse(month) { "" }

        val filtered = transactions.filter {
            it.monthIndex == month && it.year == year &&
            (walletFilter == "Semua" || it.accountName.equals(walletFilter, ignoreCase = true))
        }

        val incomeTxs = filtered.filter { it.type == TransactionType.INCOME }
        val expenseTxs = filtered.filter { it.type == TransactionType.EXPENSE }

        val totalIncome = incomeTxs.sumOf { it.amount }
        val totalExpense = expenseTxs.sumOf { it.amount }
        val saved = totalIncome - totalExpense
        val savingsRate = if (totalIncome > 0) (((totalIncome - totalExpense) / totalIncome) * 100).toInt().coerceIn(0, 100) else 0

        var cumInc = 0.0
        var cumExp = 0.0
        val incProgression = mutableListOf<Double>()
        val expProgression = mutableListOf<Double>()

        for (day in 1..daysInMonth) {
            cumInc += incomeTxs.filter { it.dayOfMonth == day }.sumOf { it.amount }
            cumExp += expenseTxs.filter { it.dayOfMonth == day }.sumOf { it.amount }
            incProgression.add(cumInc)
            expProgression.add(cumExp)
        }

        val maxVal = maxOf(totalIncome, totalExpense)

        val normalizedInc = if (maxVal <= 0.0) {
            incProgression.map { 0.5f }
        } else {
            incProgression.map {
                (0.1f + (it / maxVal * 0.8f).toFloat()).coerceIn(0.05f, 0.95f)
            }
        }
        val normalizedExp = if (maxVal <= 0.0) {
            expProgression.map { 0.5f }
        } else {
            expProgression.map {
                (0.1f + (it / maxVal * 0.8f).toFloat()).coerceIn(0.05f, 0.95f)
            }
        }

        val isHigher = saved >= 0
        val note = if (isHigher) {
            "Pemasukan tetap unggul sepanjang periode (+Rp${CurrencyHelper.formatCompact(saved)})"
        } else {
            "Pengeluaran melebihi pemasukan (-Rp${CurrencyHelper.formatCompact(-saved)})"
        }

        return CumulativeComparisonData(
            incomePoints = normalizedInc,
            expensePoints = normalizedExp,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            savedAmount = saved,
            savingsRatePercent = savingsRate,
            summaryTakeaway = note,
            isIncomeHigher = isHigher,
            rawIncomeList = incProgression,
            rawExpenseList = expProgression,
            dayLabels = (1..daysInMonth).map { "$it $curMonthName" }
        )
    }

    fun getTxTimeMillis(tx: Transaction): Long {
        val c = Calendar.getInstance()
        c.set(Calendar.YEAR, tx.year)
        c.set(Calendar.MONTH, (tx.monthIndex - 1).coerceIn(0, 11))
        c.set(Calendar.DAY_OF_MONTH, tx.dayOfMonth.coerceIn(1, 31))
        val sec = TransactionMathHelper.parseTimeToSeconds(tx.time)
        c.set(Calendar.HOUR_OF_DAY, sec / 3600)
        c.set(Calendar.MINUTE, (sec % 3600) / 60)
        c.set(Calendar.SECOND, sec % 60)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun parseRecordTimeMillis(dateStr: String, timeStr: String = "12:00"): Long {
        val parsed = TransactionMathHelper.parseDateComponents(dateStr)
        val c = Calendar.getInstance()
        c.set(Calendar.YEAR, parsed.year)
        c.set(Calendar.MONTH, (parsed.month - 1).coerceIn(0, 11))
        c.set(Calendar.DAY_OF_MONTH, parsed.day.coerceIn(1, 31))
        val sec = TransactionMathHelper.parseTimeToSeconds(timeStr)
        c.set(Calendar.HOUR_OF_DAY, sec / 3600)
        c.set(Calendar.MINUTE, (sec % 3600) / 60)
        c.set(Calendar.SECOND, sec % 60)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun isExternalTransferTarget(tx: Transaction): Boolean {
        return tx.targetAssetId.isNotBlank() ||
            tx.targetAssetName.isNotBlank() ||
            tx.targetDebtId.isNotBlank() ||
            tx.targetDebtName.isNotBlank() ||
            tx.category.equals("Asset", ignoreCase = true) ||
            tx.category.equals("Aset", ignoreCase = true) ||
            tx.category.equals("Transfer Aset", ignoreCase = true) ||
            tx.category.equals("Pembayaran Utang", ignoreCase = true) ||
            tx.category.equals("Bayar Utang", ignoreCase = true) ||
            tx.toAccountName.isBlank()
    }

    private fun Calendar.setSafeDate(year: Int, monthOneBased: Int, dayOfMonth: Int) {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, (monthOneBased - 1).coerceIn(0, 11))
        val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
        set(Calendar.DAY_OF_MONTH, dayOfMonth.coerceIn(1, maxDay))
    }

    fun generateFinancialPoints(
        timeframe: String,
        transactions: List<Transaction>,
        currentBalance: Double,
        walletFilter: String = "Semua",
        isDebt: Boolean = false,
        allowNegative: Boolean = false,
        wallets: List<AccountWallet>? = null
    ): List<FinancialDataPoint> {
        val sanitizedTxs = transactions.map { TransactionMathHelper.sanitizeTransaction(it) }
        val activeWalletNames = wallets
            ?.mapNotNull { it.name.trim().lowercase().takeIf(String::isNotBlank) }
            ?.toSet()

        val relevantTxs = if (walletFilter == "Semua") {
            if (activeWalletNames == null) {
                sanitizedTxs
            } else {
                sanitizedTxs.filter { tx ->
                    val srcMatch = tx.accountName.trim().lowercase() in activeWalletNames
                    val destMatch = tx.type == TransactionType.TRANSFER &&
                        !isExternalTransferTarget(tx) &&
                        tx.toAccountName.trim().lowercase() in activeWalletNames
                    srcMatch || destMatch
                }
            }
        } else {
            val targetWallet = walletFilter.trim()
            sanitizedTxs.filter { tx ->
                tx.accountName.trim().equals(targetWallet, ignoreCase = true) ||
                    (tx.type == TransactionType.TRANSFER &&
                        !isExternalTransferTarget(tx) &&
                        tx.toAccountName.trim().equals(targetWallet, ignoreCase = true))
            }
        }

        val txsForRange = relevantTxs.ifEmpty { sanitizedTxs }
        val now = Calendar.getInstance()
        val latestTx = txsForRange.maxByOrNull { it.year * 10000 + it.monthIndex * 100 + it.dayOfMonth }
        val anchor = Calendar.getInstance().apply {
            if (latestTx != null) {
                setSafeDate(latestTx.year, latestTx.monthIndex, latestTx.dayOfMonth)
                if (timeInMillis < now.timeInMillis) {
                    timeInMillis = now.timeInMillis
                }
            } else {
                timeInMillis = now.timeInMillis
            }
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        val indoLocale = Locale.forLanguageTag("id-ID")
        val sdfFull = SimpleDateFormat("d MMM yyyy", indoLocale)
        val sdfShort = SimpleDateFormat("d MMM", indoLocale)

        val offsets: List<Int> = when (timeframe) {
            "7D" -> (6 downTo 0).toList()
            "1M" -> (29 downTo 0).toList()
            "3M" -> (89 downTo 0).toList()
            "YTD" -> {
                val daysDiff = (anchor.get(Calendar.DAY_OF_YEAR) - 1).coerceAtLeast(0)
                (daysDiff downTo 0).toList()
            }
            else -> { // "ALL"
                val earliestTx = txsForRange.minByOrNull { it.year * 10000 + it.monthIndex * 100 + it.dayOfMonth }
                val startCal = Calendar.getInstance().apply {
                    if (earliestTx != null) {
                        setSafeDate(earliestTx.year, earliestTx.monthIndex, earliestTx.dayOfMonth)
                    } else {
                        timeInMillis = anchor.timeInMillis
                        add(Calendar.MONTH, -6)
                    }
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                    set(Calendar.MILLISECOND, 999)
                }
                val totalDays = ((anchor.timeInMillis - startCal.timeInMillis + 43200000L) / 86400000L)
                    .toInt()
                    .coerceIn(6, 365)
                (totalDays downTo 0).toList()
            }
        }

        val reusableCal = Calendar.getInstance()
        val milestoneTimestamps = LongArray(offsets.size)
        val shortLabels = ArrayList<String>(offsets.size)
        val fullLabels = ArrayList<String>(offsets.size)
        for (i in offsets.indices) {
            reusableCal.timeInMillis = anchor.timeInMillis
            reusableCal.add(Calendar.DAY_OF_MONTH, -offsets[i])
            reusableCal.set(Calendar.HOUR_OF_DAY, 23)
            reusableCal.set(Calendar.MINUTE, 59)
            reusableCal.set(Calendar.SECOND, 59)
            reusableCal.set(Calendar.MILLISECOND, 999)
            milestoneTimestamps[i] = reusableCal.timeInMillis
            val dateObj = reusableCal.time
            fullLabels.add(sdfFull.format(dateObj))
            shortLabels.add(sdfShort.format(dateObj))
        }

        fun getTxNetCashflow(tx: Transaction): Double {
            return if (walletFilter == "Semua") {
                val sourceMatches = activeWalletNames == null ||
                    tx.accountName.trim().lowercase() in activeWalletNames
                when (tx.type) {
                    TransactionType.INCOME -> if (sourceMatches) tx.amount else 0.0
                    TransactionType.EXPENSE -> if (sourceMatches) -tx.amount else 0.0
                    TransactionType.TRANSFER -> {
                        val outflow = if (sourceMatches) -(tx.amount + tx.transferFee) else 0.0
                        val destMatches = !isExternalTransferTarget(tx) &&
                            (activeWalletNames == null || tx.toAccountName.trim().lowercase() in activeWalletNames)
                        val inflow = if (destMatches) tx.amount else 0.0
                        outflow + inflow
                    }
                }
            } else {
                val targetWallet = walletFilter.trim()
                val isSource = tx.accountName.trim().equals(targetWallet, ignoreCase = true)
                val isDest = tx.type == TransactionType.TRANSFER &&
                    !isExternalTransferTarget(tx) &&
                    tx.toAccountName.trim().equals(targetWallet, ignoreCase = true)
                when (tx.type) {
                    TransactionType.INCOME -> if (isSource) tx.amount else 0.0
                    TransactionType.EXPENSE -> if (isSource) -tx.amount else 0.0
                    TransactionType.TRANSFER -> {
                        val outflow = if (isSource) -(tx.amount + tx.transferFee) else 0.0
                        val inflow = if (isDest) tx.amount else 0.0
                        outflow + inflow
                    }
                }
            }
        }

        val sortedDescTxs = relevantTxs.map { tx ->
            Pair(getTxTimeMillis(tx), getTxNetCashflow(tx))
        }.sortedByDescending { it.first }

        val rawBalances = DoubleArray(offsets.size)
        var txPtr = 0
        var deltaAfter = 0.0
        for (i in offsets.indices.reversed()) {
            val milestoneMs = milestoneTimestamps[i]
            while (txPtr < sortedDescTxs.size && sortedDescTxs[txPtr].first > milestoneMs) {
                deltaAfter += sortedDescTxs[txPtr].second
                txPtr++
            }
            rawBalances[i] = if (isDebt) {
                (currentBalance + deltaAfter).coerceAtLeast(0.0)
            } else if (allowNegative) {
                currentBalance - deltaAfter
            } else {
                (currentBalance - deltaAfter).coerceAtLeast(0.0)
            }
        }

        val startVal = rawBalances.firstOrNull() ?: currentBalance
        return rawBalances.mapIndexed { index, bal ->
            val delta = bal - startVal
            val pct = if (startVal != 0.0) {
                (delta / kotlin.math.abs(startVal)) * 100.0
            } else if (bal > 0.0) {
                100.0
            } else if (bal < 0.0) {
                -100.0
            } else {
                0.0
            }
            FinancialDataPoint(
                dateLabel = fullLabels.getOrElse(index) { "" },
                shortDateLabel = shortLabels.getOrElse(index) { "" },
                value = bal,
                formattedValue = CurrencyHelper.formatRupiah(bal),
                percentChange = pct,
                deltaAmount = delta,
                timestampMs = milestoneTimestamps[index]
            )
        }
    }

    fun generateAllTimeframePoints(
        transactions: List<Transaction>,
        currentBalance: Double,
        walletFilter: String = "Semua",
        isDebt: Boolean = false,
        allowNegative: Boolean = false,
        wallets: List<AccountWallet>? = null
    ): Map<String, List<FinancialDataPoint>> {
        return listOf("7D", "1M", "3M", "YTD", "ALL").associateWith { tf ->
            generateFinancialPoints(
                timeframe = tf,
                transactions = transactions,
                currentBalance = currentBalance,
                walletFilter = walletFilter,
                isDebt = isDebt,
                allowNegative = allowNegative,
                wallets = wallets
            )
        }
    }

    fun generateNetWorthTimeframePoints(
        wallets: List<AccountWallet>,
        assets: List<AssetItem>,
        debts: List<DebtItem>,
        transactions: List<Transaction>,
        investmentAssets: List<InvestmentAsset> = emptyList(),
        investmentTrades: List<InvestmentTradeRecord> = emptyList()
    ): Map<String, List<FinancialDataPoint>> {
        val netWorthWallets = wallets.filterNot { it.excludeFromNetWorth }
        val totalWalletBal = netWorthWallets.sumOf { it.balance }
        val totalAssetsVal = assets.sumOf { it.realValue } + investmentAssets.sumOf { it.currentValue }
        val totalDebtVal = debts.filter { it.type == DebtType.BORROWED }.sumOf { it.totalAmount - it.paidAmount }

        val allAssetRecords = assets.flatMap { it.records }
        val allDebtRecords = debts.filter { it.type == DebtType.BORROWED }.flatMap { it.records }

        val precomputedLegacyAssetRecords = allAssetRecords.map {
            Pair(parseRecordTimeMillis(it.date, it.time), if (it.isIncrease) it.amount else -it.amount)
        }
        val precomputedTradeRecords = investmentTrades.map {
            Pair(it.tradeDate, if (it.tradeType == InvestmentTradeType.BUY) it.totalAmount else -it.totalAmount)
        }
        val precomputedAssetRecords = precomputedLegacyAssetRecords + precomputedTradeRecords
        val precomputedDebtRecords = allDebtRecords.map {
            Pair(parseRecordTimeMillis(it.date, it.time), if (it.type == "Pinjam Lagi") it.amount else -it.amount)
        }

        return listOf("7D", "1M", "3M", "YTD", "ALL").associateWith { tf ->
            val walletPoints = generateFinancialPoints(
                timeframe = tf,
                transactions = transactions,
                currentBalance = totalWalletBal,
                walletFilter = "Semua",
                isDebt = false,
                allowNegative = true,
                wallets = netWorthWallets
            )

            val rawNetWorthList = walletPoints.map { pt ->
                val milestoneMs = pt.timestampMs
                val assetDeltaAfter = precomputedAssetRecords.filter { it.first > milestoneMs }.sumOf { it.second }
                val assetAtMilestone = (totalAssetsVal - assetDeltaAfter).coerceAtLeast(0.0)

                val debtDeltaAfter = precomputedDebtRecords.filter { it.first > milestoneMs }.sumOf { it.second }
                val debtAtMilestone = (totalDebtVal - debtDeltaAfter).coerceAtLeast(0.0)

                pt.value + assetAtMilestone - debtAtMilestone
            }

            val startVal = rawNetWorthList.firstOrNull() ?: 0.0
            rawNetWorthList.mapIndexed { index, nw ->
                val delta = nw - startVal
                val pct = if (startVal != 0.0) {
                    (delta / kotlin.math.abs(startVal)) * 100.0
                } else if (nw > 0.0) {
                    100.0
                } else if (nw < 0.0) {
                    -100.0
                } else {
                    0.0
                }
                FinancialDataPoint(
                    dateLabel = walletPoints[index].dateLabel,
                    shortDateLabel = walletPoints[index].shortDateLabel,
                    value = nw,
                    formattedValue = CurrencyHelper.formatRupiah(nw),
                    percentChange = pct,
                    deltaAmount = delta,
                    timestampMs = walletPoints[index].timestampMs
                )
            }
        }
    }

    fun generateAssetsTimeframePoints(
        assets: List<AssetItem>,
        totalAssetsValue: Double,
        investmentTrades: List<InvestmentTradeRecord> = emptyList()
    ): Map<String, List<FinancialDataPoint>> {
        val allRecords = assets.flatMap { it.records }
        val precomputedRecords = allRecords.map {
            Pair(parseRecordTimeMillis(it.date, it.time), if (it.isIncrease) it.amount else -it.amount)
        } + investmentTrades.map {
            Pair(it.tradeDate, if (it.tradeType == InvestmentTradeType.BUY) it.totalAmount else -it.totalAmount)
        }
        return listOf("7D", "1M", "3M", "YTD", "ALL").associateWith { tf ->
            val basePoints = generateFinancialPoints(tf, emptyList(), totalAssetsValue)
            val rawList = basePoints.map { pt ->
                val milestoneMs = pt.timestampMs
                val deltaAfter = precomputedRecords.filter { it.first > milestoneMs }.sumOf { it.second }
                (totalAssetsValue - deltaAfter).coerceAtLeast(0.0)
            }
            val startVal = rawList.firstOrNull() ?: totalAssetsValue
            rawList.mapIndexed { index, v ->
                val delta = v - startVal
                val pct = if (startVal > 0.0) (delta / startVal) * 100.0 else 0.0
                FinancialDataPoint(
                    dateLabel = basePoints[index].dateLabel,
                    shortDateLabel = basePoints[index].shortDateLabel,
                    value = v,
                    formattedValue = CurrencyHelper.formatRupiah(v),
                    percentChange = pct,
                    deltaAmount = delta,
                    timestampMs = basePoints[index].timestampMs
                )
            }
        }
    }

    fun generateDebtsTimeframePoints(
        debts: List<DebtItem>,
        totalDebtsValue: Double
    ): Map<String, List<FinancialDataPoint>> {
        val borrowedDebts = debts.filter { it.type == DebtType.BORROWED }
        val allRecords = borrowedDebts.flatMap { it.records }
        val precomputedRecords = allRecords.map {
            Pair(parseRecordTimeMillis(it.date, it.time), if (it.type == "Pinjam Lagi") it.amount else -it.amount)
        }
        return listOf("7D", "1M", "3M", "YTD", "ALL").associateWith { tf ->
            val basePoints = generateFinancialPoints(tf, emptyList(), totalDebtsValue, isDebt = true)
            val rawList = basePoints.map { pt ->
                val milestoneMs = pt.timestampMs
                val deltaAfter = precomputedRecords.filter { it.first > milestoneMs }.sumOf { it.second }
                (totalDebtsValue - deltaAfter).coerceAtLeast(0.0)
            }
            val startVal = rawList.firstOrNull() ?: totalDebtsValue
            rawList.mapIndexed { index, v ->
                val delta = v - startVal
                val pct = if (startVal > 0.0) (delta / startVal) * 100.0 else 0.0
                FinancialDataPoint(
                    dateLabel = basePoints[index].dateLabel,
                    shortDateLabel = basePoints[index].shortDateLabel,
                    value = v,
                    formattedValue = CurrencyHelper.formatRupiah(v),
                    percentChange = pct,
                    deltaAmount = delta,
                    timestampMs = basePoints[index].timestampMs
                )
            }
        }
    }

    fun generateIndividualDebtTimeframePoints(debt: DebtItem): Map<String, List<FinancialDataPoint>> {
        val curRemaining = debt.remainingAmount
        val allRecords = debt.records
        val precomputedRecords = allRecords.map {
            Pair(parseRecordTimeMillis(it.date, it.time), if (it.type == "Pinjam Lagi") it.amount else -it.amount)
        }
        return listOf("7D", "1M", "3M", "YTD", "ALL").associateWith { tf ->
            val basePoints = generateFinancialPoints(tf, emptyList(), curRemaining, isDebt = true)
            val rawList = basePoints.map { pt ->
                val milestoneMs = pt.timestampMs
                val deltaAfter = precomputedRecords.filter { it.first > milestoneMs }.sumOf { it.second }
                (curRemaining - deltaAfter).coerceIn(0.0, debt.totalAmount.coerceAtLeast(curRemaining))
            }
            val startVal = rawList.firstOrNull() ?: curRemaining
            rawList.mapIndexed { index, v ->
                val delta = v - startVal
                val pct = if (startVal > 0.0) (delta / startVal) * 100.0 else 0.0
                FinancialDataPoint(
                    dateLabel = basePoints[index].dateLabel,
                    shortDateLabel = basePoints[index].shortDateLabel,
                    value = v,
                    formattedValue = CurrencyHelper.formatRupiah(v),
                    percentChange = pct,
                    deltaAmount = delta,
                    timestampMs = basePoints[index].timestampMs
                )
            }
        }
    }

    fun generateIndividualAssetTimeframePoints(asset: AssetItem): Map<String, List<FinancialDataPoint>> {
        val curVal = asset.realValue.coerceAtLeast(asset.value)
        val allRecords = asset.records
        val precomputedRecords = allRecords.map {
            Pair(parseRecordTimeMillis(it.date, it.time), if (it.isIncrease) it.amount else -it.amount)
        }
        return listOf("7D", "1M", "3M", "YTD", "ALL").associateWith { tf ->
            val basePoints = generateFinancialPoints(tf, emptyList(), curVal)
            val rawList = basePoints.map { pt ->
                val milestoneMs = pt.timestampMs
                val deltaAfter = precomputedRecords.filter { it.first > milestoneMs }.sumOf { it.second }
                (curVal - deltaAfter).coerceAtLeast(0.0)
            }
            val startVal = rawList.firstOrNull() ?: curVal
            rawList.mapIndexed { index, v ->
                val delta = v - startVal
                val pct = if (startVal > 0.0) (delta / startVal) * 100.0 else 0.0
                FinancialDataPoint(
                    dateLabel = basePoints[index].dateLabel,
                    shortDateLabel = basePoints[index].shortDateLabel,
                    value = v,
                    formattedValue = CurrencyHelper.formatRupiah(v),
                    percentChange = pct,
                    deltaAmount = delta,
                    timestampMs = basePoints[index].timestampMs
                )
            }
        }
    }

    fun generateInvestmentPortfolioTimeframePoints(
        assets: List<com.example.data.model.InvestmentAsset>
    ): Map<String, List<FinancialDataPoint>> {
        val now = System.currentTimeMillis()
        val totalCurrent = assets.sumOf { it.currentValue }.coerceAtLeast(0.0)
        val totalCapital = assets.sumOf { it.investedCapital }.coerceAtLeast(0.0)
        val weightedDailyPct = if (totalCurrent > 0.0) {
            assets.sumOf { (it.currentValue / totalCurrent) * it.dailyChangePercent }
        } else 0.0

        val timeframes = listOf(
            "24J" to 12,
            "7H" to 7,
            "30H" to 15,
            "1THN" to 12
        )

        return timeframes.associate { (label, pointCount) ->
            val windowMs = when (label) {
                "24J" -> 24L * 3600_000L
                "7H" -> 7L * 24L * 3600_000L
                "30H" -> 30L * 24L * 3600_000L
                else -> 365L * 24L * 3600_000L
            }
            val startTime = now - windowMs
            val dateFmt = java.text.SimpleDateFormat(
                if (label == "24J") "HH:mm" else "dd MMM",
                java.util.Locale.forLanguageTag("id-ID")
            )

            val list = List(pointCount) { idx ->
                val progress = if (pointCount <= 1) 1.0 else idx.toDouble() / (pointCount - 1).toDouble()
                val pointTs = startTime + (windowMs * progress).toLong()
                val activeAssetsAtTs = assets.filter { it.purchaseDate <= pointTs || label == "24J" }
                val capitalAtTs = activeAssetsAtTs.sumOf { it.investedCapital }
                val endValForActive = activeAssetsAtTs.sumOf { it.currentValue }
                val interpolated = if (label == "24J") {
                    val dayStartVal = if (weightedDailyPct != 0.0) {
                        totalCurrent / (1.0 + (weightedDailyPct / 100.0)).coerceAtLeast(0.1)
                    } else totalCurrent
                    dayStartVal + (totalCurrent - dayStartVal) * progress
                } else {
                    if (capitalAtTs > 0.0) {
                        capitalAtTs + (endValForActive - capitalAtTs) * progress
                    } else if (idx == pointCount - 1) {
                        totalCurrent
                    } else {
                        totalCapital + (totalCurrent - totalCapital) * progress
                    }
                }
                val safeVal = if (idx == pointCount - 1) totalCurrent else interpolated.coerceAtLeast(0.0)
                val firstBaseline = if (label == "24J") {
                    totalCurrent / (1.0 + (weightedDailyPct / 100.0)).coerceAtLeast(0.1)
                } else {
                    assets.filter { it.purchaseDate <= startTime }.sumOf { it.investedCapital }
                        .takeIf { it > 0.0 } ?: totalCapital
                }
                val delta = safeVal - firstBaseline
                val pct = if (firstBaseline > 0.0) (delta / firstBaseline) * 100.0 else 0.0
                val lbl = dateFmt.format(java.util.Date(pointTs))
                FinancialDataPoint(
                    dateLabel = lbl,
                    shortDateLabel = lbl,
                    value = safeVal,
                    formattedValue = CurrencyHelper.formatRupiah(safeVal),
                    percentChange = pct,
                    deltaAmount = delta,
                    timestampMs = pointTs
                )
            }
            label to list
        }
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
