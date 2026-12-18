package com.example.util

import com.example.data.model.AccountWallet
import com.example.data.model.AssetItem
import com.example.data.model.BudgetCategory
import com.example.data.model.DebtItem
import com.example.data.model.DebtType
import com.example.data.model.InvestmentAsset
import com.example.data.model.MainCategory
import com.example.data.model.SavingsGoal
import com.example.data.model.Transaction
import com.example.data.model.TransactionType
import kotlin.math.abs
import kotlin.math.roundToInt

data class HealthPillarReport(
    val name: String,
    val description: String,
    val score: Int,
    val maxScore: Int = 20,
    val statusLevel: Int // 1 = baik (hijau), 0 = cukup (kuning), -1 = perlu perhatian (merah)
)

data class FinancialHealthReport(
    val score: Int,
    val statusLabel: String,
    val statusLevel: Int,
    val savingsRatePct: Double,
    val netSurplus: Double,
    val prevNetDeltaPct: Double?,
    val hasPrevNetComparison: Boolean,
    val expenseChangePct: Double?,
    val trackedDaysCount: Int,
    val daysInMonth: Int,
    val longestStreakDays: Int,
    val incomeSourceCount: Int,
    val safeBudgetCount: Int,
    val totalBudgetCount: Int,
    val borrowedDebtTotal: Double,
    val debtRatioPct: Int,
    val pillars: List<HealthPillarReport>,
    val recommendationTitle: String,
    val recommendationDesc: String
)

data class MoneyPathSummary(
    val doneCount: Int,
    val totalCount: Int,
    val currentStageLabel: String,
    val nextStepTitle: String
)

object FinancialHealthHelper {

    private val moneyPathOrderedItems: List<Pair<String, String>> = listOf(
        "1_1" to "Catat transaksi pertama",
        "1_2" to "Catat 3 hari berturut-turut",
        "1_3" to "Catat sepuluh entri",
        "1_4" to "Tambahkan catatan ke entri",
        "1_5" to "Atur hari gajian atau auto-save",
        "2_1" to "Siapkan dana darurat 3-6 bulan",
        "2_2" to "Amankan asuransi & pos kesehatan",
        "2_3" to "Pisahkan dompet tabungan & operasional",
        "2_4" to "Catat pengeluaran & anggaran bulanan",
        "3_1" to "Daftar semua kewajiban & pinjaman",
        "3_2" to "Tentukan tenggat pelunasan utang",
        "3_3" to "Jaga arus kas tetap surplus",
        "3_4" to "Lakukan pembayaran cicilan tercatat",
        "4_1" to "Sisihkan minimal 10% pendapatan",
        "4_2" to "Tetapkan target tabungan spesifik",
        "4_3" to "Otomatisasi setoran tabungan gajian",
        "4_4" to "Catat setoran tabungan rutin",
        "5_1" to "Miliki aset investasi pertama",
        "5_2" to "Diversifikasi instrumen aset",
        "5_3" to "Evaluasi nilai pasar portofolio",
        "5_4" to "Kalahkan laju inflasi (portofolio hijau)",
        "6_1" to "Capai rasio tabungan >= 50%",
        "6_2" to "Hasil investasi 4% tutupi biaya hidup",
        "6_3" to "Dana investasi capai Rp100 Juta+",
        "6_4" to "Kemandirian finansial penuh (25x tahunan)"
    )

    fun computeMoneyPathCheckMap(
        allTransactions: List<Transaction>,
        periodTransactions: List<Transaction>,
        wallets: List<AccountWallet>,
        debts: List<DebtItem>,
        savingsGoals: List<SavingsGoal>,
        assets: List<AssetItem>,
        budgets: List<BudgetCategory>,
        recurringTransactions: List<com.example.data.model.RecurringTransaction>,
        settings: com.example.data.model.UserSettings,
        currentIncome: Double,
        currentExpense: Double,
        investmentAssets: List<InvestmentAsset> = emptyList()
    ): Map<String, Boolean> {
        val totalWalletBal = wallets.filterNot { it.excludeFromNetWorth }.sumOf { it.balance }
        val totalAssetVal = assets.sumOf { it.realValue } + investmentAssets.sumOf { it.currentValue }
        val totalGainLoss = assets.sumOf { it.unrealizedGainLoss } + investmentAssets.sumOf { it.unrealizedProfitLoss }
        val hasAnyAsset = assets.isNotEmpty() || investmentAssets.isNotEmpty()
        val distinctAssetInstrumentCount = (
            assets.map { it.assetType.trim().lowercase() } +
                investmentAssets.map { it.assetType.displayName.trim().lowercase() }
            ).filter { it.isNotBlank() }.distinct().size
        val streak = calculateConsecutiveStreak(periodTransactions.map { it.dayOfMonth }.toSet())
        val sr = if (currentIncome > 0.0) (currentIncome - currentExpense) / currentIncome else 0.0

        return mapOf(
            "1_1" to allTransactions.isNotEmpty(),
            "1_2" to (streak >= 3),
            "1_3" to (allTransactions.size >= 10),
            "1_4" to allTransactions.any { it.note.isNotBlank() },
            "1_5" to (settings.monthlyStartDay != 1 || settings.paydayAutoSaveEnabled),
            "2_1" to ((currentExpense > 0.0 && totalWalletBal >= currentExpense * 3.0) || savingsGoals.any { it.name.contains("darurat", true) && it.currentAmount > 0.0 }),
            "2_2" to (recurringTransactions.any { it.category.contains("Kesehatan", true) || it.title.contains("Asuransi", true) || it.title.contains("BPJS", true) } ||
                allTransactions.any { it.category.contains("Kesehatan", true) || it.title.contains("Asuransi", true) || it.title.contains("BPJS", true) }),
            "2_3" to (wallets.size >= 2),
            "2_4" to (budgets.isNotEmpty() || periodTransactions.any { it.type == TransactionType.EXPENSE }),
            "3_1" to (debts.isNotEmpty() || recurringTransactions.any { it.category.contains("Utang", true) || it.category.contains("Cicilan", true) }),
            "3_2" to (debts.isNotEmpty() && debts.all { it.dueDate.isNotBlank() }),
            "3_3" to (currentIncome > 0.0 && currentIncome >= currentExpense),
            "3_4" to debts.any { it.paidAmount > 0.0 },
            "4_1" to (sr >= 0.10),
            "4_2" to savingsGoals.isNotEmpty(),
            "4_3" to settings.paydayAutoSaveEnabled,
            "4_4" to savingsGoals.any { it.records.isNotEmpty() },
            "5_1" to hasAnyAsset,
            "5_2" to (distinctAssetInstrumentCount >= 2),
            "5_3" to (totalAssetVal > 0.0),
            "5_4" to (hasAnyAsset && totalGainLoss > 0.0),
            "6_1" to (sr >= 0.50),
            "6_2" to (currentExpense > 0.0 && (totalAssetVal * 0.04 / 12.0) >= currentExpense),
            "6_3" to (totalAssetVal >= 100_000_000.0),
            "6_4" to (currentExpense > 0.0 && (totalWalletBal + totalAssetVal) >= (currentExpense * 12.0 * 25.0))
        )
    }

    fun calculateMoneyPathProgress(
        allTransactions: List<Transaction>,
        periodTransactions: List<Transaction>,
        wallets: List<AccountWallet>,
        debts: List<DebtItem>,
        savingsGoals: List<SavingsGoal>,
        assets: List<AssetItem>,
        budgets: List<BudgetCategory>,
        recurringTransactions: List<com.example.data.model.RecurringTransaction>,
        settings: com.example.data.model.UserSettings,
        currentIncome: Double,
        currentExpense: Double,
        investmentAssets: List<InvestmentAsset> = emptyList()
    ): MoneyPathSummary {
        val checkMap = computeMoneyPathCheckMap(
            allTransactions = allTransactions,
            periodTransactions = periodTransactions,
            wallets = wallets,
            debts = debts,
            savingsGoals = savingsGoals,
            assets = assets,
            budgets = budgets,
            recurringTransactions = recurringTransactions,
            settings = settings,
            currentIncome = currentIncome,
            currentExpense = currentExpense,
            investmentAssets = investmentAssets
        )
        val done = moneyPathOrderedItems.count { (id, _) -> checkMap[id] == true }
        val firstPending = moneyPathOrderedItems.firstOrNull { (id, _) -> checkMap[id] != true }?.second ?: "Semua langkah utama tercapai!"
        val stage = when {
            done < 5 -> "1 · Arus kas"
            done < 9 -> "2 · Perlindungan"
            done < 13 -> "3 · Utang"
            done < 17 -> "4 · Menabung"
            done < 21 -> "5 · Berkembang"
            else -> "6 · Kebebasan"
        }
        return MoneyPathSummary(
            doneCount = done,
            totalCount = moneyPathOrderedItems.size,
            currentStageLabel = stage,
            nextStepTitle = firstPending
        )
    }

    fun calculateConsecutiveStreak(trackedDays: Set<Int>): Int {
        if (trackedDays.isEmpty()) return 0
        val sorted = trackedDays.sorted()
        var longest = 1
        var current = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1) {
                current++
                if (current > longest) longest = current
            } else {
                current = 1
            }
        }
        return longest
    }

    fun calculate(
        periodTransactions: List<Transaction>,
        prevPeriodTransactions: List<Transaction>,
        allTransactions: List<Transaction>,
        wallets: List<AccountWallet>,
        assets: List<AssetItem>,
        debts: List<DebtItem>,
        budgets: List<BudgetCategory>,
        categories: List<MainCategory>,
        selectedMonth: Int,
        selectedYear: Int,
        daysInMonth: Int,
        targetSavingsPercent: Int = 20,
        budgetWarningPercent: Int = 80,
        investmentAssets: List<InvestmentAsset> = emptyList()
    ): FinancialHealthReport {
        val currentIncome = periodTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val currentExpense = periodTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        val netSurplus = currentIncome - currentExpense

        val prevIncome = prevPeriodTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val prevExpense = prevPeriodTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        val prevNet = prevIncome - prevExpense

        val hasPrevNetComparison = prevIncome > 0.0 || prevExpense > 0.0
        val prevNetDeltaPct: Double? = if (hasPrevNetComparison && abs(prevNet) > 0.0) {
            ((netSurplus - prevNet) / abs(prevNet)) * 100.0
        } else if (hasPrevNetComparison && prevNet == 0.0 && netSurplus != 0.0) {
            if (netSurplus > 0) 100.0 else -100.0
        } else {
            null
        }

        val savingsRatePct = if (currentIncome > 0.0) {
            ((currentIncome - currentExpense) / currentIncome) * 100.0
        } else {
            0.0
        }

        // Pillar 1: Tingkat Tabungan (0..20)
        val safeTargetPct = targetSavingsPercent.coerceIn(5, 80).toDouble()
        val pillar1Score = when {
            currentIncome <= 0.0 && currentExpense <= 0.0 -> 0
            currentIncome <= 0.0 -> 2
            savingsRatePct >= safeTargetPct * 1.5 -> 20
            savingsRatePct >= safeTargetPct -> 17
            savingsRatePct >= safeTargetPct * 0.5 -> 12
            savingsRatePct > 0.0 -> 8
            else -> 3
        }
        val pillar1Desc = if (currentIncome > 0.0) {
            "${String.format(java.util.Locale.US, "%.1f", savingsRatePct)}% disimpan (Target min ${safeTargetPct.toInt()}%)"
        } else {
            "Belum ada pemasukan tercatat di periode ini"
        }
        val pillar1 = HealthPillarReport(
            name = "Tingkat Tabungan",
            description = pillar1Desc,
            score = pillar1Score,
            statusLevel = if (pillar1Score >= 15) 1 else if (pillar1Score >= 8) 0 else -1
        )

        // Pillar 2: Kontrol Pengeluaran (0..20)
        val expenseChangePct: Double? = if (prevExpense > 0.0) {
            ((currentExpense - prevExpense) / prevExpense) * 100.0
        } else {
            null
        }
        val pillar2Score = when {
            currentExpense <= 0.0 && currentIncome <= 0.0 -> 0
            expenseChangePct != null -> when {
                expenseChangePct <= -10.0 -> 20
                expenseChangePct <= 0.0 -> 17
                expenseChangePct <= 15.0 -> 13
                expenseChangePct <= 35.0 -> 8
                else -> 4
            }
            currentIncome > 0.0 -> when {
                currentExpense <= currentIncome * 0.5 -> 18
                currentExpense <= currentIncome * 0.8 -> 14
                currentExpense <= currentIncome -> 10
                else -> 5
            }
            else -> 8
        }
        val pillar2Desc = when {
            expenseChangePct != null && expenseChangePct <= 0.0 ->
                "Hemat ${String.format(java.util.Locale.US, "%.1f", abs(expenseChangePct))}% dibanding periode lalu"
            expenseChangePct != null ->
                "Naik +${String.format(java.util.Locale.US, "%.1f", expenseChangePct)}% dibanding periode lalu"
            currentIncome > 0.0 ->
                "Rasio belanja ${(if (currentIncome > 0) (currentExpense / currentIncome * 100).roundToInt() else 0)}% dari pemasukan"
            else -> "Belum ada pembanding pengeluaran"
        }
        val pillar2 = HealthPillarReport(
            name = "Kontrol Pengeluaran",
            description = pillar2Desc,
            score = pillar2Score,
            statusLevel = if (pillar2Score >= 15) 1 else if (pillar2Score >= 9) 0 else -1
        )

        // Pillar 3: Konsistensi Pelacakan (0..20)
        val trackedDays = periodTransactions.map { it.dayOfMonth }.toSet()
        val safeDaysInMonth = daysInMonth.coerceAtLeast(28)
        val longestStreak = calculateConsecutiveStreak(trackedDays)
        val trackedRatio = trackedDays.size.toFloat() / safeDaysInMonth.toFloat()
        val pillar3Score = when {
            trackedDays.isEmpty() -> 0
            longestStreak >= 14 || trackedRatio >= 0.65f -> 20
            longestStreak >= 7 || trackedRatio >= 0.40f -> 15
            longestStreak >= 3 || trackedDays.size >= 5 -> 10
            else -> 5
        }
        val pillar3Desc = "${trackedDays.size} dari $safeDaysInMonth hari aktif (Streak: $longestStreak hr)"
        val pillar3 = HealthPillarReport(
            name = "Konsistensi Pelacakan",
            description = pillar3Desc,
            score = pillar3Score,
            statusLevel = if (pillar3Score >= 15) 1 else if (pillar3Score >= 8) 0 else -1
        )

        // Pillar 4: Diversifikasi Pendapatan (0..20)
        val incomeCategories = periodTransactions
            .filter { it.type == TransactionType.INCOME }
            .map { it.category.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        val incomeSourceCount = incomeCategories.size
        val activePositiveWallets = wallets.count { it.balance > 0.0 }
        val pillar4Score = when {
            incomeSourceCount >= 3 -> 20
            incomeSourceCount == 2 -> 16
            incomeSourceCount == 1 && activePositiveWallets >= 2 -> 13
            incomeSourceCount == 1 -> 10
            activePositiveWallets >= 1 -> 5
            else -> 0
        }
        val pillar4Desc = if (incomeSourceCount > 0) {
            "$incomeSourceCount sumber pemasukan · $activePositiveWallets dompet aktif"
        } else {
            "Belum ada sumber pemasukan pada periode ini"
        }
        val pillar4 = HealthPillarReport(
            name = "Diversifikasi Pendapatan",
            description = pillar4Desc,
            score = pillar4Score,
            statusLevel = if (pillar4Score >= 15) 1 else if (pillar4Score >= 8) 0 else -1
        )

        // Pillar 5: Progres Anggaran & Rasio Utang (0..20)
        val totalWalletBalance = wallets.filterNot { it.excludeFromNetWorth }.sumOf { it.balance }
        val totalAssetVal = assets.sumOf { it.realValue } + investmentAssets.sumOf { it.currentValue }
        val totalWealthBase = (totalWalletBalance + totalAssetVal).coerceAtLeast(0.0)
        val borrowedDebtTotal = debts
            .filter { it.type == DebtType.BORROWED }
            .sumOf { it.remainingAmount }
        val debtRatioPct = if (borrowedDebtTotal <= 0.0) {
            0
        } else if (totalWealthBase > 0.0) {
            ((borrowedDebtTotal / totalWealthBase) * 100.0).roundToInt().coerceAtLeast(0)
        } else {
            100
        }

        val computedBudgets = budgets.map { b ->
            BudgetMathHelper.computeBudgetItem(
                budget = b,
                allTransactions = allTransactions,
                wallets = wallets,
                allCategories = categories,
                selectedMonth = selectedMonth,
                selectedYear = selectedYear
            )
        }
        val safeBudgetCount = computedBudgets.count { it.rawPercentInt < budgetWarningPercent }
        val totalBudgetCount = computedBudgets.size
        val pillar5Score = if (totalBudgetCount > 0) {
            val budgetRatioScore = ((safeBudgetCount.toFloat() / totalBudgetCount.toFloat()) * 14f).roundToInt()
            val debtBonus = when {
                debtRatioPct <= 20 -> 6
                debtRatioPct <= 45 -> 4
                debtRatioPct <= 70 -> 2
                else -> 0
            }
            (budgetRatioScore + debtBonus).coerceIn(0, 20)
        } else {
            when {
                borrowedDebtTotal <= 0.0 && currentIncome > 0.0 -> 16
                debtRatioPct <= 25 -> 14
                debtRatioPct <= 50 -> 10
                else -> 5
            }
        }
        val pillar5Desc = if (totalBudgetCount > 0) {
            "$safeBudgetCount dari $totalBudgetCount anggaran aman · Beban utang $debtRatioPct%"
        } else {
            "Belum ada anggaran aktif · Beban utang $debtRatioPct%"
        }
        val pillar5 = HealthPillarReport(
            name = "Progres Anggaran",
            description = pillar5Desc,
            score = pillar5Score,
            statusLevel = if (pillar5Score >= 15) 1 else if (pillar5Score >= 9) 0 else -1
        )

        val pillars = listOf(pillar1, pillar2, pillar3, pillar4, pillar5)
        val totalScore = pillars.sumOf { it.score }.coerceIn(0, 100)

        val (statusLabel, statusLevel) = when {
            totalScore >= 80 -> "Sangat Baik" to 1
            totalScore >= 60 -> "Baik" to 1
            totalScore >= 40 -> "Cukup" to 0
            else -> "Perlu Perhatian" to -1
        }

        val weakest = pillars.minByOrNull { it.score }
        val (recTitle, recDesc) = when (weakest?.name) {
            "Tingkat Tabungan" -> "Tingkatkan Rasio Tabungan" to
                "Sisihkan minimal ${safeTargetPct.toInt()}% dari pemasukan secara otomatis di awal bulan agar dana cadangan cepat bertumbuh."
            "Kontrol Pengeluaran" -> "Kendalikan Pengeluaran Harian" to
                "Evaluasi kategori pengeluaran terbesar Anda dan tetapkan batas harian untuk menjaga arus kas tetap surplus."
            "Konsistensi Pelacakan" -> "Bangun Kebiasaan Catat Harian" to
                "Mencatat transaksi secara rutin 7 hari berturut-turut akan meningkatkan skor pelacakan dan akurasi anggaran Anda."
            "Diversifikasi Pendapatan" -> "Perluas Sumber Pemasukan" to
                "Pertimbangkan menambah pos pendapatan tambahan seperti hasil investasi, dividen, atau proyek sampingan."
            else -> if (totalBudgetCount == 0) {
                "Buat Anggaran Kategori" to
                    "Tambahkan anggaran untuk kategori belanja utama Anda agar pengeluaran lebih terukur dan terkendali."
            } else {
                "Jaga Batas Anggaran & Utang" to
                    "Pastikan penggunaan tiap anggaran berada di bawah $budgetWarningPercent% dan prioritaskan pelunasan cicilan berbunga tinggi."
            }
        }

        val emergencyMonths = if (currentExpense > 0.0) {
            (totalWalletBalance / currentExpense).coerceAtLeast(0.0)
        } else if (totalWalletBalance > 0.0) {
            12.0
        } else {
            0.0
        }

        return FinancialHealthReport(
            score = totalScore,
            statusLabel = statusLabel,
            statusLevel = statusLevel,
            savingsRatePct = savingsRatePct,
            netSurplus = netSurplus,
            prevNetDeltaPct = prevNetDeltaPct,
            hasPrevNetComparison = hasPrevNetComparison,
            expenseChangePct = expenseChangePct,
            trackedDaysCount = trackedDays.size,
            daysInMonth = safeDaysInMonth,
            longestStreakDays = longestStreak,
            incomeSourceCount = incomeSourceCount,
            safeBudgetCount = safeBudgetCount,
            totalBudgetCount = totalBudgetCount,
            borrowedDebtTotal = borrowedDebtTotal,
            debtRatioPct = debtRatioPct,
            pillars = pillars,
            recommendationTitle = recTitle,
            recommendationDesc = recDesc
        )
    }
}
