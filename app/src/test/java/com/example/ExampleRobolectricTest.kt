package com.example

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    com.example.data.repository.FinanceRepository.clearSharedContextForTests()
    com.example.data.local.AppDatabase.resetInstanceForTests()
    context.deleteDatabase("money_tracker_room.db")
    java.io.File(context.filesDir, "finance_database.json").delete()
  }

  @After
  fun tearDown() {
    com.example.data.repository.FinanceRepository.clearSharedContextForTests()
    com.example.data.local.AppDatabase.resetInstanceForTests()
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Money Tracker", appName)
  }

  @Test
  fun `pdf report helper handles generation gracefully without crashing`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val result = com.example.util.PdfReportHelper.generateAndSavePdf(
      context = context,
      periodLabel = "Oktober 2026",
      walletName = "Semua Dompet",
      incomeTotal = 5000000.0,
      expenseTotal = 2500000.0,
      netCashFlow = 2500000.0,
      savingsRate = 50,
      expenseBreakdown = emptyList(),
      incomeBreakdown = emptyList(),
      transactions = emptyList()
    )
    if (result != null) {
      org.junit.Assert.assertTrue(result.file.exists())
      org.junit.Assert.assertTrue(result.fileName.endsWith(".pdf"))
    }
  }

  @Test
  fun `export and import json with custom logos works with android context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.addAsset(
      com.example.data.model.AssetItem(
        name = "Saham Bank BRI",
        tickerSymbol = "BBRI.JK",
        assetType = "Saham",
        value = 6510000.0,
        lotCount = 14.0,
        averagePrice = 4650.0,
        currentPrice = 4650.0
      )
    )
    repository.initContext(context)
    val json = repository.exportTransactionsJson(context)
    org.junit.Assert.assertTrue(json.contains("\"customLogos\""))
    org.junit.Assert.assertTrue(json.contains("\"totalCustomLogos\""))

    val result = repository.importTransactionsFromJson(json, replaceExisting = false)
    org.junit.Assert.assertTrue(result.isSuccess)

    // Verify stock lotCount and averagePrice are exported and restored
    org.junit.Assert.assertTrue(json.contains("\"lotCount\""))
    org.junit.Assert.assertTrue(json.contains("\"averagePrice\""))
    val restoredAssets = repository.assets.value
    val bbri = restoredAssets.find { it.tickerSymbol.contains("BBRI") }
    org.junit.Assert.assertNotNull(bbri)
    org.junit.Assert.assertEquals(14.0, bbri!!.lotCount, 0.001)
    org.junit.Assert.assertEquals(4650.0, bbri.averagePrice, 0.001)
  }

  @Test
  fun `selecting wallet filter updates selectedWalletFilter state and filters transactions correctly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    val viewModel = com.example.ui.viewmodel.FinanceViewModel(repository)

    // Initially "Semua"
    assertEquals("Semua", viewModel.selectedWalletFilter.value)

    // Select specific wallet
    viewModel.selectWalletFilter("BCA")
    assertEquals("BCA", viewModel.selectedWalletFilter.value)

    // Revert back
    viewModel.selectWalletFilter("Semua")
    assertEquals("Semua", viewModel.selectedWalletFilter.value)
  }

  @Test
  fun `export and import json preserves berulang acara tabungan and payday autosave`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)

    repository.addRecurringTransaction(
      com.example.data.model.RecurringTransaction(
        id = "rec-backup-1",
        title = "Spotify Duo",
        amount = 71500.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        category = "Bills & Fees",
        subcategory = "Langganan",
        accountName = "BRI Utama",
        dayOfMonth = 15,
        frequency = "Setiap bulan",
        startDate = "15/11/2026",
        endCondition = "AFTER_COUNT",
        endAfterCount = 12,
        logoName = "Spotify",
        skippedCount = 1,
        reminderEnabled = true,
        reminderOptions = listOf("Pada hari jatuh tempo", "1 hari sebelumnya")
      )
    )
    repository.addEvent(
      com.example.data.model.EventItem(
        id = "ev-backup-1",
        name = "Liburan Bali",
        eventType = "Perjalanan",
        targetBudget = 5000000.0,
        startDate = "20/11/2026",
        endDate = "25/11/2026",
        plannedExpenses = listOf(
          com.example.data.model.EventPlannedExpense(
            id = "pe-1",
            name = "Tiket Pesawat",
            category = "Transport",
            amount = 1500000.0,
            isPaid = true
          )
        ),
        isCompleted = false
      )
    )
    repository.addSavingsGoal(
      com.example.data.model.SavingsGoal(
        id = "sg-backup-1",
        name = "Dana Darurat",
        targetAmount = 10000000.0,
        currentAmount = 500000.0,
        startDate = "01/11/2026",
        targetDate = "01/11/2027",
        records = listOf(
          com.example.data.model.SavingsRecord(
            id = "sr-1",
            amount = 500000.0,
            isWithdraw = false,
            note = "Setoran awal",
            dateStr = "01/11/2026",
            walletName = ""
          )
        )
      )
    )
    repository.updatePaydayAutoSave(enabled = true, percent = 15)

    val json = repository.exportTransactionsJson(context)
    org.junit.Assert.assertTrue(json.contains("\"totalSavingsGoals\""))
    org.junit.Assert.assertTrue(json.contains("\"totalEvents\""))
    org.junit.Assert.assertTrue(json.contains("Spotify Duo"))
    org.junit.Assert.assertTrue(json.contains("Tiket Pesawat"))
    org.junit.Assert.assertTrue(json.contains("Setoran awal"))

    val freshRepo = com.example.data.repository.FinanceRepository()
    freshRepo.initContext(context)
    val result = freshRepo.importTransactionsFromJson(json, replaceExisting = true, ctx = context)
    org.junit.Assert.assertTrue(result.isSuccess)
    val summary = result.getOrThrow()
    org.junit.Assert.assertTrue(summary.recurringCount >= 1)
    org.junit.Assert.assertTrue(summary.eventCount >= 1)
    org.junit.Assert.assertTrue(summary.savingsGoalCount >= 1)

    val restoredRec = freshRepo.recurringTransactions.value.find { it.id == "rec-backup-1" }
    org.junit.Assert.assertNotNull(restoredRec)
    assertEquals("Spotify", restoredRec!!.logoName)
    assertEquals("AFTER_COUNT", restoredRec.endCondition)
    assertEquals(12, restoredRec.endAfterCount)
    assertEquals(1, restoredRec.skippedCount)
    org.junit.Assert.assertTrue(restoredRec.reminderEnabled)

    val restoredEvent = freshRepo.events.value.find { it.id == "ev-backup-1" }
    org.junit.Assert.assertNotNull(restoredEvent)
    assertEquals("Perjalanan", restoredEvent!!.eventType)
    assertEquals(1, restoredEvent.plannedExpenses.size)
    assertEquals("Tiket Pesawat", restoredEvent.plannedExpenses.first().name)
    org.junit.Assert.assertTrue(restoredEvent.plannedExpenses.first().isPaid)

    val restoredGoal = freshRepo.savingsGoals.value.find { it.id == "sg-backup-1" }
    org.junit.Assert.assertNotNull(restoredGoal)
    assertEquals(1, restoredGoal!!.records.size)
    assertEquals("Setoran awal", restoredGoal.records.first().note)
    org.junit.Assert.assertTrue(freshRepo.settings.value.paydayAutoSaveEnabled)
    assertEquals(15, freshRepo.settings.value.paydayAutoSavePercent)
  }

  @Test
  fun `financial health helper computes streak and pillar scores from real data`() {
    assertEquals(0, com.example.util.FinancialHealthHelper.calculateConsecutiveStreak(emptySet()))
    assertEquals(4, com.example.util.FinancialHealthHelper.calculateConsecutiveStreak(setOf(1, 2, 4, 5, 6, 7, 10, 11)))

    val txs = listOf(
      com.example.data.model.Transaction(
        id = "t1", title = "Gaji", category = "Gaji", amount = 10_000_000.0,
        type = com.example.data.model.TransactionType.INCOME, accountName = "BRI Utama",
        dayOfMonth = 1, monthIndex = 11, year = 2026
      ),
      com.example.data.model.Transaction(
        id = "t2", title = "Bonus", category = "Investasi", amount = 2_000_000.0,
        type = com.example.data.model.TransactionType.INCOME, accountName = "BCA",
        dayOfMonth = 2, monthIndex = 11, year = 2026
      ),
      com.example.data.model.Transaction(
        id = "t3", title = "Makan", category = "Makanan", amount = 3_000_000.0,
        type = com.example.data.model.TransactionType.EXPENSE, accountName = "BRI Utama",
        dayOfMonth = 3, monthIndex = 11, year = 2026
      )
    )
    val wallets = listOf(
      com.example.data.model.AccountWallet(id = "w1", name = "BRI Utama", balance = 9_000_000.0),
      com.example.data.model.AccountWallet(id = "w2", name = "BCA", balance = 5_000_000.0)
    )

    val report = com.example.util.FinancialHealthHelper.calculate(
      periodTransactions = txs,
      prevPeriodTransactions = emptyList(),
      allTransactions = txs,
      wallets = wallets,
      assets = emptyList(),
      debts = emptyList(),
      budgets = emptyList(),
      categories = emptyList(),
      selectedMonth = 11,
      selectedYear = 2026,
      daysInMonth = 30
    )

    assertEquals(5, report.pillars.size)
    assertEquals(9_000_000.0, report.netSurplus, 0.01)
    assertEquals(75.0, report.savingsRatePct, 0.01)
    assertEquals(3, report.longestStreakDays)
    assertEquals(2, report.incomeSourceCount)
    org.junit.Assert.assertTrue(report.score in 50..100)
  }

  @Test
  fun `storage helper persists menu order hidden items and timeline scenarios`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val scenarios = listOf(
      com.example.data.model.TimelineScenarioItem(
        id = "sc-1",
        amount = 22_000_000.0,
        isIncome = false,
        note = "Beli Motor Tunai",
        date = "15/11/2026",
        recurrence = "Hanya sekali"
      )
    )
    val settings = com.example.data.model.UserSettings(
      mainMenuOrder = listOf("acara", "tabungan", "anggaran"),
      hiddenMenuItems = listOf("berulang")
    )

    val payload = com.example.data.repository.FinanceStorageHelper.PersistentData(
      transactions = emptyList(),
      wallets = emptyList(),
      assets = emptyList(),
      debts = emptyList(),
      budgets = emptyList(),
      recurringTransactions = emptyList(),
      plannedItems = emptyList(),
      planTitle = "Rencana Uji",
      labels = emptyList(),
      settings = settings,
      timelineScenarios = scenarios
    )

    com.example.data.repository.FinanceStorageHelper.saveData(context, payload)
    val loaded = com.example.data.repository.FinanceStorageHelper.loadData(context)
    org.junit.Assert.assertNotNull(loaded)
    assertEquals(listOf("acara", "tabungan", "anggaran"), loaded!!.settings.mainMenuOrder)
    assertEquals(listOf("berulang"), loaded.settings.hiddenMenuItems)
    assertEquals(1, loaded.timelineScenarios.size)
    assertEquals("Beli Motor Tunai", loaded.timelineScenarios.first().note)
    assertEquals(22_000_000.0, loaded.timelineScenarios.first().amount, 0.01)
  }

  @Test
  fun `import json replaceExisting clears existing data on explicit empty collections`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)

    val emptyBackupJson = """
      {
        "app": "MoneyTracker",
        "version": 3,
        "transactions": [],
        "recurringTransactions": [],
        "events": [],
        "savingsGoals": [],
        "debts": [],
        "budgets": []
      }
    """.trimIndent()

    val result = repository.importTransactionsFromJson(emptyBackupJson, replaceExisting = true, ctx = context)
    org.junit.Assert.assertTrue(result.isSuccess)
    assertEquals(0, repository.transactions.value.size)
    assertEquals(0, repository.recurringTransactions.value.size)
    assertEquals(0, repository.events.value.size)
    assertEquals(0, repository.savingsGoals.value.size)
    assertEquals(0, repository.debts.value.size)
    assertEquals(0, repository.budgets.value.size)
  }

  @Test
  fun `budget math helper computes monday to sunday weekly transactions accurately`() {
    val now = java.util.Calendar.getInstance()
    val startOfWeek = (now.clone() as java.util.Calendar).apply {
      val diffFromMonday = (get(java.util.Calendar.DAY_OF_WEEK) - java.util.Calendar.MONDAY + 7) % 7
      add(java.util.Calendar.DAY_OF_MONTH, -diffFromMonday)
    }
    val outsideWeek = (startOfWeek.clone() as java.util.Calendar).apply {
      add(java.util.Calendar.DAY_OF_MONTH, -3)
    }

    val budget = com.example.data.model.BudgetCategory(
      id = "b-week",
      category = "Makanan",
      allocated = 500_000.0,
      frequency = "Mingguan"
    )

    val txInWeek = com.example.data.model.Transaction(
      id = "w-in",
      title = "Sarapan",
      category = "Makanan",
      amount = 150_000.0,
      type = com.example.data.model.TransactionType.EXPENSE,
      accountName = "BRI Utama",
      dayOfMonth = now.get(java.util.Calendar.DAY_OF_MONTH),
      monthIndex = now.get(java.util.Calendar.MONTH) + 1,
      year = now.get(java.util.Calendar.YEAR)
    )
    val txOutWeek = com.example.data.model.Transaction(
      id = "w-out",
      title = "Minggu Lalu",
      category = "Makanan",
      amount = 200_000.0,
      type = com.example.data.model.TransactionType.EXPENSE,
      accountName = "BRI Utama",
      dayOfMonth = outsideWeek.get(java.util.Calendar.DAY_OF_MONTH),
      monthIndex = outsideWeek.get(java.util.Calendar.MONTH) + 1,
      year = outsideWeek.get(java.util.Calendar.YEAR)
    )

    val computed = com.example.util.BudgetMathHelper.computeBudgetItem(
      budget = budget,
      allTransactions = listOf(txInWeek, txOutWeek),
      wallets = emptyList(),
      allCategories = emptyList(),
      selectedMonth = now.get(java.util.Calendar.MONTH) + 1,
      selectedYear = now.get(java.util.Calendar.YEAR)
    )

    assertEquals(150_000.0, computed.spent, 0.01)
    assertEquals(350_000.0, computed.remaining, 0.01)
  }

  @Test
  fun `debt record with tanpa akun stays only in debt records and removes wallet tx on edit`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)

    repository.addWallet(
      com.example.data.model.AccountWallet(
        name = "BRI Utama",
        balance = 2_000_000.0
      )
    )
    val wallet = repository.wallets.value.first()
    val initialWalletBal = wallet.balance

    val testDebt = com.example.data.model.DebtItem(
      id = "debt-no-acc-test",
      name = "Pinjaman Tanpa Akun Test",
      type = com.example.data.model.DebtType.BORROWED,
      totalAmount = 1_000_000.0,
      paidAmount = 0.0,
      dueDate = "31 Des 2026",
      startDate = "1 Nov 2026",
      linkedWalletName = wallet.name
    )
    repository.addDebt(testDebt, depositToWalletName = null)

    // 1. Add record with "Tanpa Akun" (empty sourceWalletName, null affectWalletName)
    val noAccRecord = com.example.data.model.DebtRecord(
      id = "rec-no-acc-1",
      debtId = testDebt.id,
      type = "Pembayaran",
      amount = 200_000.0,
      date = "16 Nov 2026",
      time = "15.40",
      sourceWalletName = "",
      note = "Bayar tunai di luar dompet"
    )
    repository.addDebtRecord(testDebt.id, noAccRecord, affectWalletName = null)
    repository.syncDebtPaymentsWithTransactions()

    val afterAddWallet = repository.wallets.value.first { it.id == wallet.id }
    assertEquals(initialWalletBal, afterAddWallet.balance, 0.01)
    org.junit.Assert.assertFalse(
      repository.transactions.value.any { it.id == "debt_rec_${noAccRecord.id}" }
    )
    val debtAfterAdd = repository.debts.value.first { it.id == testDebt.id }
    assertEquals(200_000.0, debtAfterAdd.paidAmount, 0.01)
    assertEquals(1, debtAfterAdd.records.size)

    // 2. Edit record to use a real wallet -> wallet balance drops and tx appears
    repository.updateDebtRecord(
      testDebt.id,
      noAccRecord.copy(sourceWalletName = wallet.name)
    )
    val afterLinkWallet = repository.wallets.value.first { it.id == wallet.id }
    assertEquals(initialWalletBal - 200_000.0, afterLinkWallet.balance, 0.01)
    val linkedTx = repository.transactions.value.find { it.id == "debt_rec_${noAccRecord.id}" }
    org.junit.Assert.assertNotNull(linkedTx)
    assertEquals(wallet.name, linkedTx!!.accountName)

    // 3. Edit record back to "Tanpa Akun" -> wallet balance reverts and tx disappears completely
    repository.updateDebtRecord(
      testDebt.id,
      noAccRecord.copy(sourceWalletName = "")
    )
    repository.syncDebtPaymentsWithTransactions()
    val afterUnlinkWallet = repository.wallets.value.first { it.id == wallet.id }
    assertEquals(initialWalletBal, afterUnlinkWallet.balance, 0.01)
    org.junit.Assert.assertFalse(
      repository.transactions.value.any { it.id == "debt_rec_${noAccRecord.id}" }
    )
    val debtAfterUnlink = repository.debts.value.first { it.id == testDebt.id }
    assertEquals(1, debtAfterUnlink.records.size)
    assertEquals("", debtAfterUnlink.records.first().sourceWalletName)
  }

  @Test
  fun `safe to spend calculator computes shopping balance unpaid bills and daily limit deterministically`() {
    val nowCal = java.util.Calendar.getInstance().apply {
      set(java.util.Calendar.YEAR, 2026)
      set(java.util.Calendar.MONTH, java.util.Calendar.NOVEMBER)
      set(java.util.Calendar.DAY_OF_MONTH, 10)
      set(java.util.Calendar.HOUR_OF_DAY, 9)
      set(java.util.Calendar.MINUTE, 0)
    }
    val wallets = listOf(
      com.example.data.model.AccountWallet(
        id = "w1",
        name = "BRI Utama",
        balance = 3_000_000.0,
        excludeFromBudget = false
      ),
      com.example.data.model.AccountWallet(
        id = "w2",
        name = "Tabungan Tersembunyi",
        balance = 5_000_000.0,
        excludeFromBudget = true
      )
    )
    val recurring = listOf(
      // Due day 15 (>= 10 and < 25), unpaid -> deducted (500k)
      com.example.data.model.RecurringTransaction(
        id = "r1",
        title = "Listrik PLN",
        amount = 500_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        category = "Bills & Fees",
        accountName = "BRI Utama",
        dayOfMonth = 15,
        isActive = true,
        lastProcessedMonthYear = ""
      ),
      // Already paid this month (11/2026) -> NOT deducted
      com.example.data.model.RecurringTransaction(
        id = "r2",
        title = "WiFi Indihome",
        amount = 350_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        category = "Bills & Fees",
        accountName = "BRI Utama",
        dayOfMonth = 20,
        isActive = true,
        lastProcessedMonthYear = "11/2026"
      )
    )
    val todayTx = listOf(
      com.example.data.model.Transaction(
        id = "tx1",
        title = "Makan Siang",
        category = "Food & Drink",
        amount = 50_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        accountName = "BRI Utama",
        dayOfMonth = 10,
        monthIndex = 11,
        year = 2026
      )
    )
    val settings = com.example.data.model.UserSettings(
      monthlyStartDay = 25,
      paydayAutoSaveEnabled = true,
      paydayAutoSavePercent = 10
    )

    val summary = com.example.util.SafeToSpendCalculator.calculate(
      wallets = wallets,
      transactions = todayTx,
      recurringTransactions = recurring,
      upcomingItems = emptyList(),
      savingsGoals = emptyList(),
      settings = settings,
      nowCal = nowCal
    )

    // Shopping balance only counts non-excluded wallet (3,000,000)
    assertEquals(3_000_000.0, summary.shoppingBalance, 0.01)
    assertEquals(500_000.0, summary.unpaidBillsBeforePayday, 0.01)
    assertEquals(1, summary.billCountBeforePayday)
    // Payday auto-save reserve = 10% of 3,000,000 = 300,000
    assertEquals(300_000.0, summary.goalReserves, 0.01)
    // Free until payday = 3,000,000 - 500,000 - 300,000 = 2,200,000
    assertEquals(2_200_000.0, summary.freeUntilPayday, 0.01)
    // Days until payday (Nov 10 -> Nov 25) = 15
    assertEquals(15, summary.daysUntilPayday)
    assertEquals(2_200_000.0 / 15.0, summary.dailySafeToSpend, 0.5)
    assertEquals(50_000.0, summary.spentToday, 0.01)
    assertEquals(1, summary.shoppingWalletCount)
  }

  @Test
  fun `statistik and dashboard widget config persist and survive json backup restore`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)

    val customStatOrder = listOf("CASH_FLOW", "TREND_INCOME", "TREND_EXPENSE")
    val customHiddenStats = listOf("EXPENSE_PER_LABEL", "NET_WORTH_TREND")
    val customDashOrder = listOf("BUDGET", "SAFE_TO_SPEND", "SPENDING_ACTIVITY", "UPCOMING")
    val customHiddenDash = listOf("UPCOMING")

    repository.updateStatistikConfig(
      order = customStatOrder,
      hidden = customHiddenStats,
      sideBySide = true
    )
    repository.updateDashboardWidgets(
      order = customDashOrder,
      hidden = customHiddenDash
    )

    val updated = repository.settings.value
    assertEquals(customStatOrder, updated.statistikCardsOrder)
    assertEquals(customHiddenStats, updated.hiddenStatistikCards)
    assertEquals(true, updated.trenBerdampinganEnabled)
    assertEquals(customDashOrder, updated.dashboardWidgetsOrder)
    assertEquals(customHiddenDash, updated.hiddenDashboardWidgets)

    val backupJson = repository.exportTransactionsJson(context)

    // Mutate settings to defaults, then restore from backup JSON
    repository.updateStatistikConfig(
      order = com.example.data.model.defaultStatistikCardOrder,
      hidden = emptyList(),
      sideBySide = false
    )
    repository.updateDashboardWidgets(
      order = com.example.data.model.defaultDashboardWidgetOrder,
      hidden = emptyList()
    )

    val restoreResult = repository.importTransactionsFromJson(
      jsonStr = backupJson,
      replaceExisting = true,
      ctx = context
    )
    org.junit.Assert.assertTrue(restoreResult.isSuccess)

    val restored = repository.settings.value
    assertEquals(customStatOrder, restored.statistikCardsOrder)
    assertEquals(customHiddenStats, restored.hiddenStatistikCards)
    assertEquals(true, restored.trenBerdampinganEnabled)
    assertEquals(customDashOrder, restored.dashboardWidgetsOrder)
    assertEquals(customHiddenDash, restored.hiddenDashboardWidgets)
  }

  @Test
  fun `fresh repository starts empty for onboarding and reset returns to welcome screen`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)

    assertEquals(false, repository.settings.value.hasCompletedOnboarding)
    org.junit.Assert.assertTrue(repository.wallets.value.isEmpty())
    org.junit.Assert.assertTrue(repository.transactions.value.isEmpty())

    repository.completeOnboarding(
      currencyCode = "IDR",
      accountName = "BCA Utama",
      accountType = "Bank",
      accountIconName = "Bank",
      initialBalance = 5_000_000.0,
      paydayDay = 25,
      monthlyIncome = 8_000_000.0,
      bills = listOf(
        com.example.data.model.OnboardingBillInput(
          id = "bill_1",
          title = "Listrik",
          amount = 450_000.0,
          dayOfMonth = 10,
          reminderEnabled = false
        )
      ),
      budgets = listOf(
        com.example.data.model.OnboardingBudgetInput(
          categoryName = "Food & Drink",
          matchCategories = listOf("Food & Drink"),
          amount = 1_500_000.0
        )
      ),
      createMonthlyPlan = true
    )

    assertEquals(true, repository.settings.value.hasCompletedOnboarding)
    assertEquals(1, repository.wallets.value.size)
    assertEquals("BCA Utama", repository.wallets.value.first().name)
    assertEquals(1, repository.recurringTransactions.value.size)
    assertEquals(1, repository.budgets.value.size)
    assertEquals(1, repository.financialPlans.value.size)

    repository.resetAllData(createDefaultWallet = false)

    assertEquals(false, repository.settings.value.hasCompletedOnboarding)
    org.junit.Assert.assertTrue(repository.wallets.value.isEmpty())
    org.junit.Assert.assertTrue(repository.transactions.value.isEmpty())
    org.junit.Assert.assertTrue(repository.budgets.value.isEmpty())
    org.junit.Assert.assertTrue(repository.recurringTransactions.value.isEmpty())
  }

  @Test
  fun `recurring transfer persists toAccountName and moves balance between source and destination wallets`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)

    repository.addWallet(com.example.data.model.AccountWallet(name = "BRI Utama", balance = 5_000_000.0))
    repository.addWallet(com.example.data.model.AccountWallet(name = "Tabungan Mandiri", balance = 1_000_000.0))

    val recurringTransfer = com.example.data.model.RecurringTransaction(
      id = "rec-transfer-1",
      title = "Tabungan Rutin Bulanan",
      amount = 750_000.0,
      type = com.example.data.model.TransactionType.TRANSFER,
      category = "Transfer",
      accountName = "BRI Utama",
      toAccountName = "Tabungan Mandiri",
      dayOfMonth = 20,
      frequency = "Setiap bulan",
      startDate = "20/11/2026",
      isActive = true,
      autoDeduct = true
    )
    repository.addRecurringTransaction(
      recurring = recurringTransfer,
      checkImmediateProcess = false
    )

    val saved = repository.recurringTransactions.value.first { it.id == "rec-transfer-1" }
    assertEquals("BRI Utama", saved.accountName)
    assertEquals("Tabungan Mandiri", saved.toAccountName)

    // Process the recurring transfer and confirm both wallets update properly
    val processed = repository.processRecurringTransaction("rec-transfer-1", month = 11, year = 2026, dayOverride = 20)
    org.junit.Assert.assertTrue(processed)

    val sourceWallet = repository.wallets.value.first { it.name == "BRI Utama" }
    val destWallet = repository.wallets.value.first { it.name == "Tabungan Mandiri" }
    assertEquals(4_250_000.0, sourceWallet.balance, 0.01)
    assertEquals(1_750_000.0, destWallet.balance, 0.01)

    val generatedTx = repository.transactions.value.first { it.title == "Tabungan Rutin Bulanan" }
    assertEquals(com.example.data.model.TransactionType.TRANSFER, generatedTx.type)
    assertEquals("BRI Utama", generatedTx.accountName)
    assertEquals("Tabungan Mandiri", generatedTx.toAccountName)

    // Export & import JSON roundtrip preserves toAccountName
    val backupJson = repository.exportTransactionsJson(context)
    val freshRepo = com.example.data.repository.FinanceRepository()
    freshRepo.initContext(context)
    val restoreResult = freshRepo.importTransactionsFromJson(backupJson, replaceExisting = true, ctx = context)
    org.junit.Assert.assertTrue(restoreResult.isSuccess)

    val restoredRec = freshRepo.recurringTransactions.value.first { it.id == "rec-transfer-1" }
    assertEquals("Tabungan Mandiri", restoredRec.toAccountName)
  }

  @Test
  fun `summaryWalletFilter stays isolated from transaction selectedWalletFilter and resets cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    val viewModel = com.example.ui.viewmodel.FinanceViewModel(repository)

    assertEquals("Semua", viewModel.selectedWalletFilter.value)
    assertEquals("Semua", viewModel.summaryWalletFilter.value)

    // Selecting a wallet in Transaksi must NOT affect Ringkasan
    viewModel.selectWalletFilter("BCA")
    assertEquals("BCA", viewModel.selectedWalletFilter.value)
    assertEquals("Semua", viewModel.summaryWalletFilter.value)

    // Filtering inside Ringkasan must NOT mutate Transaksi's selectedWalletFilter
    viewModel.selectSummaryWalletFilter("BRI Utama")
    assertEquals("BRI Utama", viewModel.summaryWalletFilter.value)
    assertEquals("BCA", viewModel.selectedWalletFilter.value)

    // Resetting Ringkasan returns it to "Semua" while preserving Transaksi filter
    viewModel.resetSummaryWalletFilter()
    assertEquals("Semua", viewModel.summaryWalletFilter.value)
    assertEquals("BCA", viewModel.selectedWalletFilter.value)
  }

  @Test
  fun `widget data helper computes live snapshot toggles privacy and inflates widget remote views`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences("money_tracker_widget_prefs", Context.MODE_PRIVATE).edit().clear().commit()

    val cal = java.util.Calendar.getInstance()
    val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
    val month = cal.get(java.util.Calendar.MONTH) + 1
    val year = cal.get(java.util.Calendar.YEAR)

    val wallets = listOf(
      com.example.data.model.AccountWallet(id = "w1", name = "BCA", balance = 4_000_000.0),
      com.example.data.model.AccountWallet(id = "w2", name = "GoPay", balance = 1_000_000.0)
    )
    val txs = listOf(
      com.example.data.model.Transaction(
        id = "tx1",
        title = "Gaji",
        category = "Salary",
        amount = 8_000_000.0,
        type = com.example.data.model.TransactionType.INCOME,
        accountName = "BCA",
        dayOfMonth = day,
        monthIndex = month,
        year = year
      ),
      com.example.data.model.Transaction(
        id = "tx2",
        title = "Makan Siang",
        category = "Food & Drink",
        amount = 150_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        accountName = "GoPay",
        dayOfMonth = day,
        monthIndex = month,
        year = year
      )
    )
    val budgets = listOf(
      com.example.data.model.BudgetCategory(
        id = "b1",
        name = "Kuliner",
        category = "Food & Drink",
        allocated = 1_000_000.0,
        frequency = "Bulanan",
        categories = listOf("Food & Drink")
      )
    )

    com.example.data.repository.FinanceStorageHelper.saveData(
      context,
      com.example.data.repository.FinanceStorageHelper.PersistentData(
        transactions = txs,
        wallets = wallets,
        assets = emptyList(),
        debts = emptyList(),
        budgets = budgets,
        recurringTransactions = emptyList(),
        plannedItems = emptyList(),
        planTitle = "Rencana Bulanan",
        labels = listOf("Pribadi"),
        settings = com.example.data.model.UserSettings(defaultHideBalance = false)
      )
    )

    val snapshot = com.example.widget.WidgetDataHelper.loadSnapshot(context)
    assertEquals(5_000_000.0, snapshot.totalWalletBalance, 0.01)
    assertEquals(5_000_000.0, snapshot.netWorth, 0.01)
    assertEquals(8_000_000.0, snapshot.monthlyIncome, 0.01)
    assertEquals(150_000.0, snapshot.monthlyExpense, 0.01)
    assertEquals(150_000.0, snapshot.todayExpense, 0.01)
    assertEquals(true, snapshot.hasBudgets)
    assertEquals(15, snapshot.budgetPercent)
    assertEquals(2, snapshot.topWallets.size)
    assertEquals(false, snapshot.isBalanceHidden)

    // Toggle balance visibility via widget helper
    com.example.widget.WidgetDataHelper.toggleBalanceHidden(context)
    val hiddenSnapshot = com.example.widget.WidgetDataHelper.loadSnapshot(context)
    assertEquals(true, hiddenSnapshot.isBalanceHidden)
    assertEquals("Rp •••••••", com.example.widget.WidgetDataHelper.formatAmountOrMasked(5_000_000.0, true))

    // Verify all 3 widget RemoteViews inflate cleanly and bind real values (first visible mode)
    com.example.widget.WidgetDataHelper.toggleBalanceHidden(context) // revert back to visible
    val container = android.widget.FrameLayout(context)
    val balanceView = com.example.widget.BalanceSummaryWidgetProvider.buildRemoteViews(context).apply(context, container)
    assertEquals(
      "Rp5.000.000",
      balanceView.findViewById<android.widget.TextView>(R.id.tv_widget_total_balance).text.toString()
    )

    val quickView = com.example.widget.QuickEntryWidgetProvider.buildRemoteViews(context).apply(context, container)
    assertEquals(
      "Hari ini: -Rp150K",
      quickView.findViewById<android.widget.TextView>(R.id.tv_quick_today_expense).text.toString()
    )

    val walletBudgetView = com.example.widget.WalletBudgetWidgetProvider.buildRemoteViews(context).apply(context, container)
    assertEquals(
      "15%",
      walletBudgetView.findViewById<android.widget.TextView>(R.id.tv_budget_percent).text.toString()
    )
    assertEquals(
      "BCA",
      walletBudgetView.findViewById<android.widget.TextView>(R.id.tv_wallet_1_name).text.toString()
    )

    // Verify safe broadcast/update helper does not throw
    com.example.widget.WidgetUpdateHelper.updateAllWidgets(context)
  }

  @Test
  fun `reordering added and renamed categories persists and restores via backup merge and replace`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)

    // 1. Add a custom category
    val customCategory = com.example.data.model.MainCategory(
      id = "cat_custom_hobby",
      name = "Hobi & Koleksi",
      type = com.example.data.model.TransactionType.EXPENSE,
      iconName = "SportsEsports",
      subcategories = listOf(
        com.example.data.model.SubcategoryItem(id = "sub_hobby_1", name = "Gunpla", iconName = "SportsEsports"),
        com.example.data.model.SubcategoryItem(id = "sub_hobby_2", name = "Komik", iconName = "MenuBook")
      )
    )
    repository.addCategory(customCategory)

    // 2. Rename an existing category & one of its subcategories
    val existingFood = repository.categories.value.first { it.id == "cat_food" }
    val renamedSub = existingFood.subcategories.first().copy(name = "Warung & Resto")
    repository.updateCategory(
      existingFood.copy(
        name = "Kuliner Harian",
        subcategories = listOf(renamedSub) + existingFood.subcategories.drop(1)
      )
    )

    // 3. Reorder categories (move custom category to index 0) and subcategories
    val currentCats = repository.categories.value
    val movedCustomFirst = listOf(currentCats.first { it.id == "cat_custom_hobby" }) +
      currentCats.filterNot { it.id == "cat_custom_hobby" }
    repository.reorderCategories(movedCustomFirst)
    repository.reorderSubcategories(
      "cat_custom_hobby",
      listOf(
        com.example.data.model.SubcategoryItem(id = "sub_hobby_2", name = "Komik", iconName = "MenuBook"),
        com.example.data.model.SubcategoryItem(id = "sub_hobby_1", name = "Gunpla", iconName = "SportsEsports")
      )
    )

    assertEquals("cat_custom_hobby", repository.categories.value.first().id)
    assertEquals("Komik", repository.categories.value.first().subcategories.first().name)

    // 4. Export backup JSON ("Cadangkan")
    val backupJson = repository.exportTransactionsJson(context)
    org.junit.Assert.assertTrue(backupJson.contains("Hobi & Koleksi"))
    org.junit.Assert.assertTrue(backupJson.contains("Kuliner Harian"))
    org.junit.Assert.assertTrue(backupJson.contains("Warung & Resto"))

    // 5. Restore on a fresh repository using MERGE mode (default in BackupRestoreDialog)
    val mergeRepo = com.example.data.repository.FinanceRepository()
    mergeRepo.initContext(context)
    mergeRepo.resetAllData(createDefaultWallet = false)
    val mergeResult = mergeRepo.importTransactionsFromJson(backupJson, replaceExisting = false, ctx = context)
    org.junit.Assert.assertTrue(mergeResult.isSuccess)

    val mergedCats = mergeRepo.categories.value
    // No duplicate cat_food — renamed in place!
    assertEquals(1, mergedCats.count { it.id == "cat_food" })
    assertEquals("Kuliner Harian", mergedCats.first { it.id == "cat_food" }.name)
    assertEquals("Warung & Resto", mergedCats.first { it.id == "cat_food" }.subcategories.first().name)
    // Added category + reordered position + reordered subcategories preserved
    assertEquals("cat_custom_hobby", mergedCats.first().id)
    assertEquals("Hobi & Koleksi", mergedCats.first().name)
    assertEquals(listOf("Komik", "Gunpla"), mergedCats.first().subcategories.map { it.name })

    // 6. Restore using REPLACE mode
    val replaceRepo = com.example.data.repository.FinanceRepository()
    replaceRepo.initContext(context)
    replaceRepo.resetAllData(createDefaultWallet = false)
    val replaceResult = replaceRepo.importTransactionsFromJson(backupJson, replaceExisting = true, ctx = context)
    org.junit.Assert.assertTrue(replaceResult.isSuccess)

    val replacedCats = replaceRepo.categories.value
    assertEquals("cat_custom_hobby", replacedCats.first().id)
    assertEquals("Kuliner Harian", replacedCats.first { it.id == "cat_food" }.name)
    assertEquals(listOf("Komik", "Gunpla"), replacedCats.first().subcategories.map { it.name })
  }

  @Test
  fun `account chart calculates exact wallet balance progression across transfers assets debts and deleted wallets`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    repository.resetAllData(createDefaultWallet = false)

    // Setup initial wallets: BCA (5_000_000), BRI (2_000_000) -> total initial = 7_000_000
    repository.addWallet(com.example.data.model.AccountWallet(id = "w_bca", name = "BCA", balance = 5_000_000.0))
    repository.addWallet(com.example.data.model.AccountWallet(id = "w_bri", name = "BRI", balance = 2_000_000.0))
    repository.addAsset(com.example.data.model.AssetItem(id = "a_gold", name = "Emas Antam", value = 1_000_000.0))
    repository.addDebt(
      com.example.data.model.DebtItem(
        id = "d_loan",
        name = "Pinjaman Bank",
        totalAmount = 3_000_000.0,
        paidAmount = 0.0,
        dueDate = "31 Des 2026",
        type = com.example.data.model.DebtType.BORROWED
      )
    )

    fun daysAgoCal(daysAgo: Int): Triple<Int, Int, Int> {
      val c = java.util.Calendar.getInstance()
      c.add(java.util.Calendar.DAY_OF_MONTH, -daysAgo)
      return Triple(
        c.get(java.util.Calendar.DAY_OF_MONTH),
        c.get(java.util.Calendar.MONTH) + 1,
        c.get(java.util.Calendar.YEAR)
      )
    }

    val (d5, m5, y5) = daysAgoCal(5)
    val (d4, m4, y4) = daysAgoCal(4)
    val (d3, m3, y3) = daysAgoCal(3)
    val (d2, m2, y2) = daysAgoCal(2)
    val (d1, m1, y1) = daysAgoCal(1)

    // 5 days ago: Income +3_000_000 into BCA -> total wallets = 10_000_000
    repository.addTransaction(
      com.example.data.model.Transaction(
        id = "t_inc",
        title = "Gaji",
        category = "Salary",
        amount = 3_000_000.0,
        type = com.example.data.model.TransactionType.INCOME,
        accountName = "BCA",
        dayOfMonth = d5,
        monthIndex = m5,
        year = y5,
        time = "09:00"
      )
    )

    // 4 days ago: Internal transfer BCA -> BRI 1_500_000 with fee 6_500 -> total wallets = 9_993_500
    repository.addTransaction(
      com.example.data.model.Transaction(
        id = "t_internal",
        title = "Transfer ke BRI",
        category = "Transfer",
        amount = 1_500_000.0,
        type = com.example.data.model.TransactionType.TRANSFER,
        accountName = "BCA",
        toAccountName = "BRI",
        transferFee = 6_500.0,
        dayOfMonth = d4,
        monthIndex = m4,
        year = y4,
        time = "10:00"
      )
    )

    // 3 days ago: Transfer to Asset 1_000_000 from BRI -> total wallets = 8_993_500
    repository.addTransaction(
      com.example.data.model.Transaction(
        id = "t_asset",
        title = "Transfer ke Emas Antam",
        category = "Asset",
        amount = 1_000_000.0,
        type = com.example.data.model.TransactionType.TRANSFER,
        accountName = "BRI",
        toAccountName = "",
        targetAssetId = "a_gold",
        targetAssetName = "Emas Antam",
        dayOfMonth = d3,
        monthIndex = m3,
        year = y3,
        time = "11:00"
      )
    )

    // 2 days ago: Bayar Utang (recorded as TRANSFER with targetDebtId) 500_000 from BCA -> total wallets = 8_493_500
    repository.addTransaction(
      com.example.data.model.Transaction(
        id = "t_debt",
        title = "Bayar Utang Pinjaman Bank",
        category = "Pembayaran Utang",
        amount = 500_000.0,
        type = com.example.data.model.TransactionType.TRANSFER,
        accountName = "BCA",
        toAccountName = "Pinjaman Bank",
        targetDebtId = "d_loan",
        targetDebtName = "Pinjaman Bank",
        dayOfMonth = d2,
        monthIndex = m2,
        year = y2,
        time = "12:00"
      )
    )

    // 1 day ago: Sell part of Asset (+400_000 back into BRI) via addAssetRecord -> total wallets = 8_893_500
    val monthNames = listOf("", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
    repository.addAssetRecord(
      assetId = "a_gold",
      record = com.example.data.model.AssetRecord(
        id = "rec_sell_1",
        assetId = "a_gold",
        tag = "Sold",
        isIncrease = false,
        amount = 400_000.0,
        sourceWalletName = "BRI",
        date = "$d1 ${monthNames[m1]} $y1",
        time = "14:00",
        note = "Jual sebagian emas"
      ),
      updateWalletBalance = true
    )

    // Also add a deleted wallet's old transaction that should NOT affect active wallets
    repository.addTransaction(
      com.example.data.model.Transaction(
        id = "t_deleted_wallet",
        title = "Saldo dompet lama",
        category = "Salary",
        amount = 4_000_000.0,
        type = com.example.data.model.TransactionType.INCOME,
        accountName = "Dompet Dihapus",
        dayOfMonth = d3,
        monthIndex = m3,
        year = y3,
        time = "08:00"
      )
    )

    val viewModel = com.example.ui.viewmodel.FinanceViewModel(repository)
    // Filter Transactions tab by a single wallet; accountChartPoints MUST still show all wallets combined
    viewModel.selectWalletFilter("BCA")

    val wallets = repository.wallets.value
    val txs = repository.transactions.value
    val expectedTotalBalance = wallets.sumOf { it.balance }
    assertEquals(8_893_500.0, expectedTotalBalance, 0.01)

    val points7D = com.example.util.ChartDataHelper.generateAllTimeframePoints(
      transactions = txs,
      currentBalance = expectedTotalBalance,
      walletFilter = "Semua",
      allowNegative = true,
      wallets = wallets
    )["7D"]!!

    // 7D indices: 0=6d ago, 1=5d ago, 2=4d ago, 3=3d ago, 4=2d ago, 5=1d ago, 6=today
    assertEquals(7, points7D.size)
    assertEquals(7_000_000.0, points7D[0].value, 0.01)  // initial balance before d5 income
    assertEquals(10_000_000.0, points7D[1].value, 0.01) // after +3_000_000 income
    assertEquals(9_993_500.0, points7D[2].value, 0.01)  // after internal transfer fee -6_500
    assertEquals(8_993_500.0, points7D[3].value, 0.01)  // after asset transfer -1_000_000 (deleted wallet ignored)
    assertEquals(8_493_500.0, points7D[4].value, 0.01)  // after debt payment -500_000
    assertEquals(8_893_500.0, points7D[5].value, 0.01)  // after asset sale +400_000
    assertEquals(8_893_500.0, points7D[6].value, 0.01)  // today == current total wallet balance
    assertEquals(1_893_500.0, points7D[6].deltaAmount, 0.01)
    assertEquals((1_893_500.0 / 7_000_000.0) * 100.0, points7D[6].percentChange, 0.001)

    // Verify ALL timeframes end at the exact current wallet balance
    val allPointsMap = com.example.util.ChartDataHelper.generateAllTimeframePoints(
      transactions = txs,
      currentBalance = expectedTotalBalance,
      walletFilter = "Semua",
      allowNegative = true,
      wallets = wallets
    )
    listOf("7D", "1M", "3M", "YTD", "ALL").forEach { tf ->
      val pts = allPointsMap[tf]!!
      assertEquals(expectedTotalBalance, pts.last().value, 0.01)
    }

    // Verify net worth chart cancels out wallet <-> asset transfers cleanly
    val netWorth7D = com.example.util.ChartDataHelper.generateNetWorthTimeframePoints(
      wallets = wallets,
      assets = repository.assets.value,
      debts = repository.debts.value,
      transactions = txs
    )["7D"]!!
    // Initial Net Worth: 7_000_000 (wallets) + 1_000_000 (asset) - 3_000_000 (debt) = 5_000_000
    assertEquals(5_000_000.0, netWorth7D[0].value, 0.01)
    // After +3M salary: 8_000_000
    assertEquals(8_000_000.0, netWorth7D[1].value, 0.01)
    // After transfer fee 6.5k: 7_993_500
    assertEquals(7_993_500.0, netWorth7D[2].value, 0.01)
    // After wallet -> asset transfer: stays flat at 7_993_500
    assertEquals(7_993_500.0, netWorth7D[3].value, 0.01)
    // After wallet -> debt payment: stays flat at 7_993_500
    assertEquals(7_993_500.0, netWorth7D[4].value, 0.01)
  }

  @Test
  fun `account chart supports negative wallet balances and viewModel ignores transaction wallet filter`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    repository.resetAllData(createDefaultWallet = false)

    repository.addWallet(com.example.data.model.AccountWallet(id = "w1", name = "BCA", balance = 1_000_000.0))
    repository.addWallet(com.example.data.model.AccountWallet(id = "w2", name = "BRI", balance = 500_000.0))

    val cal = java.util.Calendar.getInstance()
    val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
    val month = cal.get(java.util.Calendar.MONTH) + 1
    val year = cal.get(java.util.Calendar.YEAR)

    repository.addTransaction(
      com.example.data.model.Transaction(
        id = "t_neg_1",
        title = "Tagihan Besar",
        category = "Bills & Fees",
        amount = 2_000_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        accountName = "BCA",
        dayOfMonth = day,
        monthIndex = month,
        year = year
      )
    )
    // Total balance is now -500_000 (initial 1_500_000 - 2_000_000)
    assertEquals(-500_000.0, repository.wallets.value.sumOf { it.balance }, 0.01)

    val viewModel = com.example.ui.viewmodel.FinanceViewModel(repository)
    viewModel.selectWalletFilter("BRI") // Only BRI selected in Transactions tab

    // Wait briefly for Dispatchers.Default emission in accountChartPoints
    var points7D: List<com.example.ui.components.FinancialDataPoint>? = null
    for (attempt in 0 until 40) {
      val map = viewModel.accountChartPoints.value
      if (map["7D"]?.isNotEmpty() == true) {
        points7D = map["7D"]
        break
      }
      Thread.sleep(25)
    }
    org.junit.Assert.assertNotNull(points7D)
    val pts = points7D!!
    assertEquals(1_500_000.0, pts.first().value, 0.01)
    assertEquals(-500_000.0, pts.last().value, 0.01)
    assertEquals(-2_000_000.0, pts.last().deltaAmount, 0.01)
  }

  @Test
  fun `recurring deterministic occurrence id obeys firestore constraints and blocks same-device double processing`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    repository.resetAllData(createDefaultWallet = false)

    repository.addWallet(com.example.data.model.AccountWallet(id = "w-bca", name = "BCA", balance = 2_000_000.0))

    val longId = "rec_" + "x".repeat(140)
    val txId1 = com.example.data.local.RoomEntityMappers.buildRecurringOccurrenceTxId(
      recurringId = longId,
      month = 11,
      year = 2026,
      day = 15,
      frequency = "Setiap bulan"
    )
    val txId2 = com.example.data.local.RoomEntityMappers.buildRecurringOccurrenceTxId(
      recurringId = longId,
      month = 11,
      year = 2026,
      day = 15,
      frequency = "Setiap bulan"
    )
    assertEquals(txId1, txId2)
    org.junit.Assert.assertTrue(txId1.length in 1..128)
    org.junit.Assert.assertTrue(txId1.matches(Regex("^[a-zA-Z0-9_\\-]+$")))

    val rule = com.example.data.model.RecurringTransaction(
      id = "rec-netflix",
      title = "Netflix",
      amount = 186_000.0,
      type = com.example.data.model.TransactionType.EXPENSE,
      category = "Entertainment",
      accountName = "BCA",
      dayOfMonth = 10,
      frequency = "Setiap bulan",
      isActive = true,
      autoDeduct = true
    )
    repository.addRecurringTransaction(rule, checkImmediateProcess = false)

    val firstRun = repository.checkAndExecuteDueRecurringTransactions(15, 11, 2026)
    val secondRun = repository.checkAndExecuteDueRecurringTransactions(15, 11, 2026)
    val manualTapAfterProcessed = repository.processRecurringTransaction("rec-netflix", month = 11, year = 2026)

    assertEquals(1, firstRun)
    assertEquals(0, secondRun)
    org.junit.Assert.assertFalse(manualTapAfterProcessed)
    assertEquals(1, repository.transactions.value.size)
    assertEquals(
      "recur_rec-netflix_2026-11",
      repository.transactions.value.first().id
    )
    assertEquals("11/2026", repository.recurringTransactions.value.first().lastProcessedMonthYear)
    assertEquals(1_814_000.0, repository.wallets.value.first { it.name == "BCA" }.balance, 0.01)
  }

  @Test
  fun `two devices running concurrently against shared cloud claim only create one recurring transaction`() {
    val context = ApplicationProvider.getApplicationContext<Context>()

    // Simulated shared Firestore server state enforcing atomic optimistic transaction claim
    val cloudLock = Any()
    val cloudTransactions = mutableMapOf<String, com.example.data.local.TransactionEntity>()
    val cloudRecurring = mutableMapOf<String, com.example.data.local.RecurringEntity>()
    val claimAttemptCount = java.util.concurrent.atomic.AtomicInteger(0)

    val sharedGateway = object : com.example.data.sync.RecurringCloudGateway {
      override fun isSignedInAndOnline(): Boolean = true
      override fun hasCompletedInitialCloudSync(): Boolean = true
      override suspend fun tryClaimRecurringOccurrence(
        txEntity: com.example.data.local.TransactionEntity,
        updatedRecurringEntity: com.example.data.local.RecurringEntity,
        expectedCycleKey: String
      ): com.example.data.sync.RecurringCloudClaimResult {
        // Introduce slight scheduling jitter to force genuine interleaving between Device A and Device B
        Thread.sleep(15)
        claimAttemptCount.incrementAndGet()
        synchronized(cloudLock) {
          val existingTx = cloudTransactions[txEntity.id]
          val existingRec = cloudRecurring[updatedRecurringEntity.id]
          if (existingTx != null && !existingTx.isDeleted) {
            return com.example.data.sync.RecurringCloudClaimResult.AlreadyClaimed(existingTx, existingRec)
          }
          if (existingRec != null && (existingRec.isDeleted || existingRec.lastProcessedMonthYear == expectedCycleKey)) {
            return com.example.data.sync.RecurringCloudClaimResult.AlreadyClaimed(existingTx, existingRec)
          }
          cloudTransactions[txEntity.id] = txEntity
          cloudRecurring[updatedRecurringEntity.id] = updatedRecurringEntity
          return com.example.data.sync.RecurringCloudClaimResult.Claimed
        }
      }
    }

    val rule = com.example.data.model.RecurringTransaction(
      id = "rec-internet-1",
      title = "IndiHome Fiber",
      amount = 350_000.0,
      type = com.example.data.model.TransactionType.EXPENSE,
      category = "Bills & Fees",
      accountName = "BCA",
      dayOfMonth = 10,
      frequency = "Setiap bulan",
      isActive = true,
      autoDeduct = true,
      lastProcessedMonthYear = ""
    )

    val deviceA = com.example.data.repository.FinanceRepository()
    deviceA.initContext(context)
    deviceA.resetAllData(createDefaultWallet = false)
    deviceA.addWallet(com.example.data.model.AccountWallet(id = "w-bca", name = "BCA", balance = 1_000_000.0))
    deviceA.addRecurringTransaction(rule, checkImmediateProcess = false)
    deviceA.setRecurringCloudGatewayForTests(sharedGateway)

    val deviceB = com.example.data.repository.FinanceRepository()
    deviceB.resetAllData(createDefaultWallet = false)
    deviceB.addWallet(com.example.data.model.AccountWallet(id = "w-bca", name = "BCA", balance = 1_000_000.0))
    deviceB.addRecurringTransaction(rule, checkImmediateProcess = false)
    deviceB.setRecurringCloudGatewayForTests(sharedGateway)

    val counts = kotlinx.coroutines.runBlocking {
      val aDeferred = async(kotlinx.coroutines.Dispatchers.IO) {
        deviceA.checkAndExecuteDueRecurringTransactionsSafely(15, 11, 2026)
      }
      val bDeferred = async(kotlinx.coroutines.Dispatchers.IO) {
        deviceB.checkAndExecuteDueRecurringTransactionsSafely(15, 11, 2026)
      }
      aDeferred.await() to bDeferred.await()
    }

    // Strictly ONE device won the claim; the other device received AlreadyClaimed
    assertEquals(1, counts.first + counts.second)
    assertEquals(1, cloudTransactions.size)
    org.junit.Assert.assertTrue(cloudTransactions.containsKey("recur_rec-internet-1_2026-11"))
    assertEquals("11/2026", cloudRecurring["rec-internet-1"]?.lastProcessedMonthYear)

    // Both devices now reflect the single occurrence & consistent lastProcessedMonthYear
    assertEquals(1, deviceA.transactions.value.size)
    assertEquals(1, deviceB.transactions.value.size)
    assertEquals("recur_rec-internet-1_2026-11", deviceA.transactions.value.first().id)
    assertEquals("recur_rec-internet-1_2026-11", deviceB.transactions.value.first().id)
    assertEquals("11/2026", deviceA.recurringTransactions.value.first().lastProcessedMonthYear)
    assertEquals("11/2026", deviceB.recurringTransactions.value.first().lastProcessedMonthYear)

    // Winner wallet deducted once (650k), loser never mutated its local wallet prematurely (1M before wallet sync)
    val winnerWallet = if (counts.first == 1) deviceA.wallets.value.first() else deviceB.wallets.value.first()
    val loserWallet = if (counts.first == 1) deviceB.wallets.value.first() else deviceA.wallets.value.first()
    assertEquals(650_000.0, winnerWallet.balance, 0.01)
    assertEquals(1_000_000.0, loserWallet.balance, 0.01)
  }

  @Test
  fun `device b defers recurring execution until initial google cloud sync completes`() {
    var cloudSyncCompleted = false
    val claimCalls = java.util.concurrent.atomic.AtomicInteger(0)

    val delayedSyncGateway = object : com.example.data.sync.RecurringCloudGateway {
      override fun isSignedInAndOnline(): Boolean = true
      override fun hasCompletedInitialCloudSync(): Boolean = cloudSyncCompleted
      override suspend fun tryClaimRecurringOccurrence(
        txEntity: com.example.data.local.TransactionEntity,
        updatedRecurringEntity: com.example.data.local.RecurringEntity,
        expectedCycleKey: String
      ): com.example.data.sync.RecurringCloudClaimResult {
        claimCalls.incrementAndGet()
        return com.example.data.sync.RecurringCloudClaimResult.Claimed
      }
    }

    val deviceB = com.example.data.repository.FinanceRepository()
    deviceB.resetAllData(createDefaultWallet = false)
    deviceB.addWallet(com.example.data.model.AccountWallet(id = "w-bca", name = "BCA", balance = 1_000_000.0))
    val staleLocalRule = com.example.data.model.RecurringTransaction(
      id = "rec-pln-1",
      title = "Token Listrik",
      amount = 200_000.0,
      type = com.example.data.model.TransactionType.EXPENSE,
      category = "Bills & Fees",
      accountName = "BCA",
      dayOfMonth = 5,
      frequency = "Setiap bulan",
      isActive = true,
      autoDeduct = true,
      lastProcessedMonthYear = "" // Stale local state before sync
    )
    deviceB.addRecurringTransaction(staleLocalRule, checkImmediateProcess = false)
    deviceB.setRecurringCloudGatewayForTests(delayedSyncGateway)

    // Startup check runs BEFORE initial cloud sync finishes -> MUST defer and NOT create a local duplicate
    val earlyExecuted = deviceB.checkAndExecuteDueRecurringTransactions(15, 11, 2026)
    assertEquals(0, earlyExecuted)
    assertEquals(0, claimCalls.get())
    assertEquals(0, deviceB.transactions.value.size)
    assertEquals(1_000_000.0, deviceB.wallets.value.first().balance, 0.01)

    // Cloud sync pulls Device A's authoritative state showing 11/2026 was already processed
    deviceB.updateRecurringTransaction(staleLocalRule.copy(lastProcessedMonthYear = "11/2026"))
    cloudSyncCompleted = true

    kotlinx.coroutines.runBlocking {
      deviceB.handleCloudReconcileCompleted(overrideDay = 15, overrideMonth = 11, overrideYear = 2026)
    }

    // Even after cloud reconcile completes, 0 duplicate claims were issued
    assertEquals(0, claimCalls.get())
    assertEquals(0, deviceB.transactions.value.size)
    assertEquals(1_000_000.0, deviceB.wallets.value.first().balance, 0.01)
  }

  @Test
  fun `cleanupDuplicateRecurringTransactions removes legacy duplicates without touching manual transactions`() {
    val repository = com.example.data.repository.FinanceRepository()
    repository.resetAllData(createDefaultWallet = false)
    repository.addWallet(com.example.data.model.AccountWallet(id = "w1", name = "BCA", balance = 1_000_000.0))

    val rule = com.example.data.model.RecurringTransaction(
      id = "rec-spotify",
      title = "Spotify Family",
      amount = 86_000.0,
      type = com.example.data.model.TransactionType.EXPENSE,
      category = "Entertainment",
      accountName = "BCA",
      dayOfMonth = 15,
      frequency = "Setiap bulan",
      lastProcessedMonthYear = "11/2026"
    )
    repository.addRecurringTransaction(rule, checkImmediateProcess = false)

    // Legacy duplicate #1 & #2 from old random-UUID bug across 2 devices
    val legacyAuto1 = com.example.data.model.Transaction(
      id = "legacy-uuid-1",
      title = "Spotify Family",
      category = "Entertainment",
      amount = 86_000.0,
      type = com.example.data.model.TransactionType.EXPENSE,
      accountName = "BCA",
      dayOfMonth = 15,
      monthIndex = 11,
      year = 2026,
      note = "Otomatis dari Transaksi Berulang",
      recurrence = "Setiap bulan (Tgl 15)",
      updatedAt = 1_000L
    )
    val legacyAuto2 = legacyAuto1.copy(
      id = "legacy-uuid-2",
      updatedAt = 2_000L
    )
    // Legitimate manual transaction on the exact same day/amount/category/wallet
    val legitimateManual = com.example.data.model.Transaction(
      id = "manual-uuid-1",
      title = "Spotify Family",
      category = "Entertainment",
      amount = 86_000.0,
      type = com.example.data.model.TransactionType.EXPENSE,
      accountName = "BCA",
      dayOfMonth = 15,
      monthIndex = 11,
      year = 2026,
      note = "Bayar manual untuk teman",
      recurrence = "Tidak pernah",
      updatedAt = 3_000L
    )

    repository.addTransaction(legacyAuto1)
    repository.addTransaction(legacyAuto2)
    repository.addTransaction(legitimateManual)
    assertEquals(3, repository.transactions.value.size)

    val detected = repository.findDuplicateRecurringTransactions()
    assertEquals(1, detected.size)
    assertEquals("legacy-uuid-2", detected.first().duplicate.id)
    assertEquals("legacy-uuid-1", detected.first().original.id)

    // Safe cleanup adjusting double-deducted balance once
    val removedCount = repository.cleanupDuplicateRecurringTransactions(adjustWalletBalance = true)
    assertEquals(1, removedCount)

    val remainingIds = repository.transactions.value.map { it.id }.toSet()
    assertEquals(setOf("legacy-uuid-1", "manual-uuid-1"), remainingIds)
    // Balance went 1_000_000 - (3 * 86_000) = 742_000, then +86_000 restored = 828_000 (2 valid tx retained)
    assertEquals(828_000.0, repository.wallets.value.first().balance, 0.01)
  }

  @Test
  fun `category color editing persists via repository room mapper and resolves globally`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)

    val foodCat = repository.categories.value.firstOrNull {
      it.name.equals("Food & Dining", ignoreCase = true) && it.type == com.example.data.model.TransactionType.EXPENSE
    } ?: com.example.data.model.MainCategory(
      id = "cat-food-color-test",
      name = "Food & Dining",
      type = com.example.data.model.TransactionType.EXPENSE,
      iconName = "Restaurant"
    ).also { repository.addCategory(it) }

    val customViolet = 0xFF8B5CF6L
    repository.updateCategory(foodCat.copy(colorHex = customViolet))

    val updatedCat = repository.categories.value.first { it.id == foodCat.id }
    assertEquals(customViolet, updatedCat.colorHex)
    assertEquals(
      androidx.compose.ui.graphics.Color(customViolet),
      com.example.util.CategoryIconHelper.resolveCategoryColor(updatedCat)
    )
    assertEquals(
      androidx.compose.ui.graphics.Color(customViolet),
      com.example.util.CategoryIconHelper.getCategoryColor("Food & Dining", com.example.data.model.TransactionType.EXPENSE)
    )

    // Verify Room Entity mapper preserves explicit custom color and treats legacy 0xFF3B82F6L as unset (0L)
    val entity = com.example.data.local.RoomEntityMappers.run { updatedCat.toEntity() }
    val restoredFromEntity = com.example.data.local.RoomEntityMappers.run { entity.toDomain() }
    assertEquals(customViolet, restoredFromEntity.colorHex)

    val legacyEntity = entity.copy(color = com.example.util.CategoryIconHelper.LEGACY_PLACEHOLDER_CATEGORY_COLOR)
    val restoredLegacy = com.example.data.local.RoomEntityMappers.run { legacyEntity.toDomain() }
    assertEquals(0L, restoredLegacy.colorHex)

    // Resetting color back to 0L restores default auto color
    repository.updateCategory(updatedCat.copy(colorHex = 0L))
    assertEquals(
      com.example.util.CategoryIconHelper.getDefaultCategoryColor("Food & Dining", com.example.data.model.TransactionType.EXPENSE),
      com.example.util.CategoryIconHelper.getCategoryColor("Food & Dining", com.example.data.model.TransactionType.EXPENSE)
    )
  }

  @Test
  fun `transaction templates save rename reorder delete and backup round-trip correctly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)

    val viewModel = com.example.ui.viewmodel.FinanceViewModel(repository)

    val tpl1 = com.example.data.model.TransactionTemplate(
      id = "tpl-kopi",
      name = "Ngopi Pagi",
      category = "Food & Dining",
      subcategory = "Kopi & Kafe",
      amount = 28_000.0,
      rememberAmount = true,
      type = com.example.data.model.TransactionType.EXPENSE,
      accountName = "BCA",
      note = "Es kopi susu",
      label = "Harian, Jajan"
    )
    val tpl2 = com.example.data.model.TransactionTemplate(
      id = "tpl-gaji",
      name = "Gaji Bulanan",
      category = "Salary",
      amount = 0.0,
      rememberAmount = false,
      type = com.example.data.model.TransactionType.INCOME,
      accountName = "BRI"
    )

    viewModel.saveTransactionTemplate(tpl1)
    viewModel.saveTransactionTemplate(tpl2)
    viewModel.setShowTemplatesAboveCategories(true)

    assertEquals(2, repository.settings.value.transactionTemplates.size)
    assertEquals(true, repository.settings.value.showTemplatesAboveCategories)

    // Rename & Reorder
    viewModel.renameTransactionTemplate("tpl-kopi", "Kopi Kantor")
    viewModel.reorderTransactionTemplates(listOf(tpl2, tpl1.copy(name = "Kopi Kantor")))

    val reordered = repository.settings.value.transactionTemplates
    assertEquals("tpl-gaji", reordered[0].id)
    assertEquals("tpl-kopi", reordered[1].id)
    assertEquals("Kopi Kantor", reordered[1].name)

    // Settings JSON mapper round-trip
    val serializedSettings = com.example.data.local.RoomEntityMappers.serializeUserSettings(repository.settings.value)
    val parsedSettings = com.example.data.local.RoomEntityMappers.parseUserSettings(serializedSettings)
    assertEquals(true, parsedSettings.showTemplatesAboveCategories)
    assertEquals(2, parsedSettings.transactionTemplates.size)
    assertEquals("Kopi Kantor", parsedSettings.transactionTemplates[1].name)
    assertEquals(false, parsedSettings.transactionTemplates[0].rememberAmount)

    // Full JSON backup export & import round-trip
    val backupJson = repository.exportTransactionsJson(context)
    viewModel.deleteTransactionTemplate("tpl-kopi")
    assertEquals(1, repository.settings.value.transactionTemplates.size)

    val importResult = repository.importTransactionsFromJson(backupJson, replaceExisting = true)
    org.junit.Assert.assertTrue(importResult.isSuccess)
    assertEquals(2, repository.settings.value.transactionTemplates.size)
    assertEquals(true, repository.settings.value.showTemplatesAboveCategories)
  }

  @Test
  fun `backup and restore preserves edited category colors and templates in replace and merge modes`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val deviceA = com.example.data.repository.FinanceRepository()
    deviceA.initContext(context)

    val foodCatA = deviceA.categories.value.first {
      it.name.equals("Food & Drink", ignoreCase = true) && it.type == com.example.data.model.TransactionType.EXPENSE
    }
    val customViolet = 0xFF8B5CF6L
    deviceA.updateCategory(foodCatA.copy(colorHex = customViolet))

    val customCatA = com.example.data.model.MainCategory(
      id = "cat-custom-backup",
      name = "Hobi Fotografi",
      type = com.example.data.model.TransactionType.EXPENSE,
      iconName = "Devices",
      colorHex = 0xFFE11D48L
    )
    deviceA.addCategory(customCatA)

    val tplA = com.example.data.model.TransactionTemplate(
      id = "tpl-device-a",
      name = "Kopi Susu",
      category = "Food & Drink",
      subcategory = "Cafe & Coffee",
      amount = 25_000.0,
      rememberAmount = true,
      type = com.example.data.model.TransactionType.EXPENSE,
      accountName = "BCA",
      note = "Pagi"
    )
    deviceA.saveTransactionTemplate(tplA)
    deviceA.setShowTemplatesAboveCategories(true)

    val backupJson = deviceA.exportTransactionsJson(context)
    org.junit.Assert.assertTrue(backupJson.contains("\"totalCustomCategoryColors\""))
    org.junit.Assert.assertTrue(backupJson.contains("\"totalTemplates\""))
    org.junit.Assert.assertTrue(backupJson.contains("Hobi Fotografi"))
    org.junit.Assert.assertTrue(backupJson.contains("Kopi Susu"))

    // 1. Restore on Device B using MERGE mode when Device B already has its own template & another category color
    com.example.data.repository.FinanceRepository.clearSharedContextForTests()
    com.example.data.local.AppDatabase.resetInstanceForTests()
    context.deleteDatabase("money_tracker_room.db")
    java.io.File(context.filesDir, "finance_database.json").delete()

    val deviceB = com.example.data.repository.FinanceRepository()
    deviceB.initContext(context)
    val shoppingCatB = deviceB.categories.value.first {
      it.name.equals("Shopping", ignoreCase = true) && it.type == com.example.data.model.TransactionType.EXPENSE
    }
    val customEmerald = 0xFF10B981L
    deviceB.updateCategory(shoppingCatB.copy(colorHex = customEmerald))

    val tplB = com.example.data.model.TransactionTemplate(
      id = "tpl-device-b",
      name = "Isi Bensin",
      category = "Transport",
      amount = 50_000.0,
      rememberAmount = true,
      type = com.example.data.model.TransactionType.EXPENSE,
      accountName = "BRI"
    )
    deviceB.saveTransactionTemplate(tplB)

    val mergeResult = deviceB.importTransactionsFromJson(backupJson, replaceExisting = false, ctx = context)
    org.junit.Assert.assertTrue(mergeResult.isSuccess)
    val mergeSummary = mergeResult.getOrThrow()
    assertEquals(2, mergeSummary.customCategoryColorCount)
    assertEquals(1, mergeSummary.templateCount)

    // Both Device A's edited category colors AND Device B's local category color are preserved
    val mergedFood = deviceB.categories.value.first {
      it.name.equals("Food & Drink", ignoreCase = true) && it.type == com.example.data.model.TransactionType.EXPENSE
    }
    val mergedCustom = deviceB.categories.value.firstOrNull { it.id == customCatA.id }
    val mergedShopping = deviceB.categories.value.first {
      it.name.equals("Shopping", ignoreCase = true) && it.type == com.example.data.model.TransactionType.EXPENSE
    }
    assertEquals(customViolet, mergedFood.colorHex)
    org.junit.Assert.assertNotNull(mergedCustom)
    assertEquals(0xFFE11D48L, mergedCustom!!.colorHex)
    assertEquals(customEmerald, mergedShopping.colorHex)
    assertEquals(
      androidx.compose.ui.graphics.Color(customViolet),
      com.example.util.CategoryIconHelper.getCategoryColor("Food & Drink", com.example.data.model.TransactionType.EXPENSE)
    )

    // Both Device B's existing template and Device A's backed-up template are merged
    val mergedTemplates = deviceB.settings.value.transactionTemplates
    assertEquals(2, mergedTemplates.size)
    org.junit.Assert.assertTrue(mergedTemplates.any { it.id == "tpl-device-b" && it.name == "Isi Bensin" })
    org.junit.Assert.assertTrue(mergedTemplates.any { it.id == "tpl-device-a" && it.name == "Kopi Susu" })
    org.junit.Assert.assertTrue(deviceB.settings.value.showTemplatesAboveCategories)

    // 2. Restore using REPLACE mode replaces with exact backed-up colors and templates
    val replaceResult = deviceB.importTransactionsFromJson(backupJson, replaceExisting = true, ctx = context)
    org.junit.Assert.assertTrue(replaceResult.isSuccess)
    val replaceSummary = replaceResult.getOrThrow()
    assertEquals(2, replaceSummary.customCategoryColorCount)
    assertEquals(1, replaceSummary.templateCount)
    assertEquals(1, deviceB.settings.value.transactionTemplates.size)
    assertEquals("tpl-device-a", deviceB.settings.value.transactionTemplates.first().id)
    assertEquals(customViolet, deviceB.categories.value.first { it.id == foodCatA.id }.colorHex)
    val replacedShopping = deviceB.categories.value.first {
      it.name.equals("Shopping", ignoreCase = true) && it.type == com.example.data.model.TransactionType.EXPENSE
    }
    assertEquals(0L, replacedShopping.colorHex)
  }

  @Test
  fun `theme palette groups preserve legacy lookup and compute accessible contrast`() {
    assertEquals(7, com.example.ui.theme.ThemeColorGroups.size)
    assertEquals(27, com.example.ui.theme.AvailableThemePalettes.size)

    // Backward-compatible legacy name lookup
    assertEquals(
      androidx.compose.ui.graphics.Color(0xFF6B8E74),
      com.example.ui.theme.getThemeColorByName("Hijau Sage")
    )
    assertEquals(
      androidx.compose.ui.graphics.Color(0xFF2F70F2),
      com.example.ui.theme.getThemeColorByName("Money Tracker Blue")
    )

    // Contrast check for bright yellow swatch vs deep navy swatch
    val yellowOption = com.example.ui.theme.findThemeColorOption("Kuning Bunga Matahari")
    val navyOption = com.example.ui.theme.findThemeColorOption("Biru Dongker")
    assertEquals(
      androidx.compose.ui.graphics.Color(0xFF0F172A),
      com.example.ui.theme.contrastingContentColor(yellowOption.color)
    )
    assertEquals(
      androidx.compose.ui.graphics.Color.White,
      com.example.ui.theme.contrastingContentColor(navyOption.color)
    )
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `theme color bottom sheet previews swatch and applies theme`() {
    var appliedTheme = ""
    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        com.example.ui.screens.ThemeColorSelectionDialog(
          currentThemeName = "Biru Dongker",
          totalBalance = 12_500_000.0,
          monthlyIncome = 8_000_000.0,
          monthlyExpense = 3_200_000.0,
          onDismiss = {},
          onSelectColor = { appliedTheme = it }
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Pilih Warna Tema").assertIsDisplayed()
    composeTestRule.onNodeWithTag("theme_preview_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("swatch_theme_Zamrud").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("btn_apply_theme").performClick()
    composeTestRule.waitForIdle()

    assertEquals("Zamrud", appliedTheme)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `earnings summary card renders segmented donut daily metrics and projection`() {
    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          com.example.ui.screens.summary.StatEarningsSummaryCard(
            currentIncome = 10_000_000.0,
            currentExpense = 5_600_000.0,
            prevIncome = 8_000_000.0,
            prevExpense = 6_080_000.0,
            daysInMonth = 30,
            prevDaysInMonth = 31,
            selectedMonth = 4,
            selectedYear = 2025,
            monthName = "Apr",
            expenseSlices = listOf(
              com.example.util.CategorySlice("Other", 3_100_000.0, 55.3f, androidx.compose.ui.graphics.Color(0xFF0B0E11)),
              com.example.util.CategorySlice("Shopping", 900_000.0, 16.1f, androidx.compose.ui.graphics.Color(0xFFB43ED8)),
              com.example.util.CategorySlice("Groceries", 900_000.0, 16.1f, androidx.compose.ui.graphics.Color(0xFF39C14A)),
              com.example.util.CategorySlice("Transport", 700_000.0, 12.5f, androidx.compose.ui.graphics.Color(0xFF3A434E))
            )
          )
        }
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("card_earnings_summary").assertIsDisplayed()
    composeTestRule.onNodeWithText("Ringkasan Penghasilan").assertIsDisplayed()
    composeTestRule.onAllNodesWithText("44%")[0].assertIsDisplayed()
    composeTestRule.onNodeWithText("Dihemat siklus ini").assertIsDisplayed()
    composeTestRule.onNodeWithText("44% dihemat").assertIsDisplayed()
    composeTestRule.onNodeWithText("PENGHASILAN / HARI").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("DIHABISKAN / HARI").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Dengan kecepatan ini", substring = true).performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `repository bug fixes verify wallet cascade stock lots cleanup debt guard and batch category delta`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    repository.resetAllData(createDefaultWallet = false)

    val wallet = com.example.data.model.AccountWallet(
      id = "w-old",
      name = "Dompet Lama",
      balance = 1_000_000.0,
      excludeFromNetWorth = false
    )
    val hiddenWallet = com.example.data.model.AccountWallet(
      id = "w-hidden",
      name = "Brankas",
      balance = 5_000_000.0,
      excludeFromNetWorth = true
    )
    repository.addWallet(wallet)
    repository.addWallet(hiddenWallet)
    repository.selectWalletFilter("Dompet Lama")

    // 1. batchUpdateCategory updates wallet balance when type changes EXPENSE -> INCOME
    val tx = com.example.data.model.Transaction(
      id = "tx-batch-1",
      title = "Bonus Proyek",
      category = "Food & Drink",
      amount = 200_000.0,
      type = com.example.data.model.TransactionType.EXPENSE,
      accountName = "Dompet Lama",
      dayOfMonth = 5,
      monthIndex = 4,
      year = 2025
    )
    repository.addTransaction(tx)
    assertEquals(800_000.0, repository.wallets.value.first { it.id == "w-old" }.balance, 0.01)
    repository.batchUpdateCategory(setOf("tx-batch-1"), newCategory = "Salary")
    assertEquals(1_200_000.0, repository.wallets.value.first { it.id == "w-old" }.balance, 0.01)

    // 2. deleteTransaction on debt_init_ must not alter debt.paidAmount
    val debt = com.example.data.model.DebtItem(
      id = "d-guard",
      name = "Pinjaman Usaha",
      type = com.example.data.model.DebtType.BORROWED,
      totalAmount = 2_000_000.0,
      paidAmount = 500_000.0,
      dueDate = "30 Des 2026",
      linkedWalletName = "Dompet Lama"
    )
    repository.addDebt(debt, depositToWalletName = "Dompet Lama")
    assertEquals(500_000.0, repository.debts.value.first { it.id == "d-guard" }.paidAmount, 0.01)
    repository.deleteTransaction("debt_init_d-guard")
    assertEquals(500_000.0, repository.debts.value.first { it.id == "d-guard" }.paidAmount, 0.01)

    // 3. Stock updateAssetRecord recalculates lotCount & value; deleteAssetRecord(false) removes linked tx
    val stockRec = com.example.data.model.AssetRecord(
      id = "ar-1",
      assetId = "ast-stock",
      tag = "Buy",
      isIncrease = true,
      amount = 1_000_000.0,
      lotCount = 2.0,
      pricePerUnit = 5_000.0,
      sourceWalletName = "Dompet Lama"
    )
    val stockAsset = com.example.data.model.AssetItem(
      id = "ast-stock",
      name = "BBCA",
      tickerSymbol = "BBCA.JK",
      assetType = "Saham",
      value = 5_000_000.0,
      lotCount = 10.0,
      averagePrice = 5_000.0,
      currentPrice = 5_000.0,
      records = emptyList()
    )
    repository.addAsset(stockAsset)
    repository.addAssetRecord("ast-stock", stockRec, updateWalletBalance = true)
    val afterAddStock = repository.assets.value.first { it.id == "ast-stock" }
    assertEquals(12.0, afterAddStock.lotCount, 0.001)

    repository.updateAssetRecord(
      assetId = "ast-stock",
      oldRecord = stockRec,
      updatedRecord = stockRec.copy(lotCount = 5.0, amount = 2_500_000.0),
      updateWalletBalance = true
    )
    val afterEditStock = repository.assets.value.first { it.id == "ast-stock" }
    assertEquals(15.0, afterEditStock.lotCount, 0.001)
    assertEquals(7_500_000.0, afterEditStock.value, 0.01)

    repository.deleteAssetRecord("ast-stock", "ar-1", revertWalletBalance = false)
    org.junit.Assert.assertFalse(repository.transactions.value.any { it.id == "asset_rec_ar-1" })

    // 4. updateWallet rename cascades across recurring, budgets, debts, goals, templates, and filter
    repository.addRecurringTransaction(
      com.example.data.model.RecurringTransaction(
        id = "rec-cas",
        title = "Listrik",
        amount = 100_000.0,
        category = "Bills & Fees",
        accountName = "Dompet Lama",
        dayOfMonth = 10
      ),
      checkImmediateProcess = false
    )
    repository.addBudget(
      com.example.data.model.BudgetCategory(
        id = "bud-cas",
        category = "Bills & Fees",
        allocated = 500_000.0,
        accountNames = listOf("Dompet Lama")
      )
    )
    repository.saveTransactionTemplate(
      com.example.data.model.TransactionTemplate(
        id = "tpl-cas",
        name = "Bayar Listrik",
        category = "Bills & Fees",
        accountName = "Dompet Lama"
      )
    )

    repository.updateWallet(wallet.copy(name = "Dompet Baru"))
    assertEquals("Dompet Baru", repository.selectedWalletFilter.value)
    assertEquals("Dompet Baru", repository.transactions.value.first { it.id == "tx-batch-1" }.accountName)
    assertEquals("Dompet Baru", repository.recurringTransactions.value.first { it.id == "rec-cas" }.accountName)
    assertEquals("Dompet Baru", repository.budgets.value.first { it.id == "bud-cas" }.accountNames.first())
    assertEquals("Dompet Baru", repository.debts.value.first { it.id == "d-guard" }.linkedWalletName)
    assertEquals("Dompet Baru", repository.settings.value.transactionTemplates.first { it.id == "tpl-cas" }.accountName)

    // 5. Net Worth Chart excludes excludeFromNetWorth wallets
    val points = com.example.util.ChartDataHelper.generateNetWorthTimeframePoints(
      wallets = repository.wallets.value,
      assets = emptyList(),
      debts = emptyList(),
      transactions = emptyList()
    )
    val latestPoint = points["7D"]?.lastOrNull()
    org.junit.Assert.assertNotNull(latestPoint)
    // Only non-excluded wallet balance counts toward Net Worth
    val expectedIncludedBalance = repository.wallets.value.filterNot { it.excludeFromNetWorth }.sumOf { it.balance }
    assertEquals(expectedIncludedBalance, latestPoint!!.value, 0.01)

    // 6. Recurring dayOverride processing is idempotent
    val viewModel = com.example.ui.viewmodel.FinanceViewModel(repository)
    viewModel.processRecurringTransaction("rec-cas", dayOverride = 12)
    viewModel.processRecurringTransaction("rec-cas", dayOverride = 12)
    val recurTxs = repository.transactions.value.filter { it.title == "Listrik" }
    assertEquals(1, recurTxs.size)
  }

  @Test
  fun `generateFinancialReportPdf creates multi-page valid PDF with all report sections`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val wallets = listOf(
      com.example.data.model.AccountWallet(id = "w1", name = "BCA", balance = 12_000_000.0),
      com.example.data.model.AccountWallet(id = "w2", name = "Cash", balance = 3_000_000.0)
    )
    val assets = listOf(
      com.example.data.model.AssetItem(
        id = "a1",
        name = "Emas Antam",
        assetType = "Gold",
        value = 10_000_000.0,
        lotCount = 5.0,
        averagePrice = 1_800_000.0,
        currentPrice = 2_000_000.0
      )
    )
    val debts = listOf(
      com.example.data.model.DebtItem(
        id = "d1",
        name = "Kredit Motor",
        type = com.example.data.model.DebtType.BORROWED,
        totalAmount = 6_000_000.0,
        paidAmount = 2_000_000.0,
        dueDate = "15 Des 2026"
      )
    )
    val bills = listOf(
      com.example.util.PdfUpcomingBill(
        dueDateLabel = "25 Nov 2026",
        title = "Listrik PLN",
        category = "Bills & Fees",
        amount = 450_000.0,
        isIncome = false
      )
    )
    val txs = (1..38).map { idx ->
      val day = ((idx - 1) % 28) + 1
      val isIncome = idx == 1 || idx == 20
      com.example.data.model.Transaction(
        id = "tx-pdf-$idx",
        title = if (isIncome) "Gaji Bulanan $idx" else "Transaksi Harian $idx",
        category = if (isIncome) "Salary" else if (idx % 2 == 0) "Food & Drink" else "Transport",
        amount = if (isIncome) 15_000_000.0 else 120_000.0,
        type = if (isIncome) com.example.data.model.TransactionType.INCOME else com.example.data.model.TransactionType.EXPENSE,
        accountName = if (idx % 2 == 0) "BCA" else "Cash",
        note = "Catatan transaksi ke-$idx",
        dayOfMonth = day,
        monthIndex = 11,
        year = 2026
      )
    }
    val (_, expenseBreakdown) = com.example.util.TransactionMathHelper.buildCategoryBreakdown(
      txs, com.example.data.model.TransactionType.EXPENSE
    )
    val (_, incomeBreakdown) = com.example.util.TransactionMathHelper.buildCategoryBreakdown(
      txs, com.example.data.model.TransactionType.INCOME
    )
    val healthReport = com.example.util.FinancialHealthHelper.calculate(
      periodTransactions = txs,
      prevPeriodTransactions = emptyList(),
      allTransactions = txs,
      wallets = wallets,
      assets = assets,
      debts = debts,
      budgets = emptyList(),
      categories = emptyList(),
      selectedMonth = 11,
      selectedYear = 2026,
      daysInMonth = 30
    )

    val result = com.example.util.PdfReportHelper.generateFinancialReportPdf(
      context = context,
      input = com.example.util.PdfReportInput(
        periodLabel = "Nov 2026",
        selectedMonth = 11,
        selectedYear = 2026,
        daysInMonth = 30,
        walletName = "Semua",
        incomeTotal = 30_000_000.0,
        expenseTotal = 4_320_000.0,
        netCashFlow = 25_680_000.0,
        savingsRate = 85,
        netWorth = 21_000_000.0,
        savingsAndAssetsTotal = 25_000_000.0,
        debtsTotal = 4_000_000.0,
        wallets = wallets,
        assets = assets,
        debts = debts,
        upcomingBills = bills,
        moneyPathDone = 9,
        moneyPathTotal = 25,
        healthReport = healthReport,
        expenseBreakdown = expenseBreakdown,
        incomeBreakdown = incomeBreakdown,
        transactions = txs
      )
    )

    if (result != null) {
      org.junit.Assert.assertTrue(result.file.exists())
      org.junit.Assert.assertTrue("Expected multi-page PDF, got ${result.pageCount}", result.pageCount >= 2)
      val header = result.file.readBytes().take(5).toByteArray().decodeToString()
      assertEquals("%PDF-", header)
    }
  }

  @Test
  fun `money path progress and excel workbook export compute expected metrics and sections`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val wallets = listOf(
      com.example.data.model.AccountWallet(id = "w1", name = "BCA", balance = 10_000_000.0),
      com.example.data.model.AccountWallet(id = "w2", name = "Mandiri", balance = 5_000_000.0)
    )
    val assets = listOf(
      com.example.data.model.AssetItem(
        id = "a1",
        name = "BBCA",
        assetType = "Saham",
        value = 8_000_000.0,
        lotCount = 10.0,
        averagePrice = 700_000.0,
        currentPrice = 800_000.0
      )
    )
    val debts = listOf(
      com.example.data.model.DebtItem(
        id = "d1",
        name = "Cicilan",
        type = com.example.data.model.DebtType.BORROWED,
        totalAmount = 2_000_000.0,
        paidAmount = 500_000.0,
        dueDate = "20 Des 2026"
      )
    )
    val budgets = listOf(
      com.example.data.model.BudgetCategory(
        id = "b1",
        category = "Food & Drink",
        allocated = 2_000_000.0,
        spent = 600_000.0
      )
    )
    val txs = listOf(
      com.example.data.model.Transaction(
        id = "tx1",
        title = "Gaji",
        category = "Salary",
        amount = 8_000_000.0,
        type = com.example.data.model.TransactionType.INCOME,
        accountName = "BCA",
        note = "Gaji bulan ini",
        dayOfMonth = 1,
        monthIndex = 11,
        year = 2026
      ),
      com.example.data.model.Transaction(
        id = "tx2",
        title = "Makan Siang",
        category = "Food & Drink",
        amount = 50_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        accountName = "BCA",
        note = "Warteg",
        dayOfMonth = 2,
        monthIndex = 11,
        year = 2026
      )
    )

    val pathSummary = com.example.util.FinancialHealthHelper.calculateMoneyPathProgress(
      allTransactions = txs,
      periodTransactions = txs,
      wallets = wallets,
      debts = debts,
      savingsGoals = emptyList(),
      assets = assets,
      budgets = budgets,
      recurringTransactions = emptyList(),
      settings = com.example.data.model.UserSettings(),
      currentIncome = 8_000_000.0,
      currentExpense = 50_000.0
    )
    assertEquals(25, pathSummary.totalCount)
    org.junit.Assert.assertTrue(pathSummary.doneCount in 1..25)

    val workbookResult = com.example.util.CsvExportHelper.generateExcelWorkbookCsv(
      context = context,
      periodLabel = "Nov 2026",
      wallets = wallets,
      assets = assets,
      debts = debts,
      budgets = budgets,
      transactions = txs
    )
    org.junit.Assert.assertNotNull(workbookResult)
    val csvContent = workbookResult!!.file.readText(Charsets.UTF_8)
    org.junit.Assert.assertTrue(csvContent.contains("[AKUN & DOMPET]"))
    org.junit.Assert.assertTrue(csvContent.contains("[ASET & INVESTASI]"))
    org.junit.Assert.assertTrue(csvContent.contains("[UTANG & PIUTANG]"))
    org.junit.Assert.assertTrue(csvContent.contains("[ANGGARAN]"))
    org.junit.Assert.assertTrue(csvContent.contains("[TRANSAKSI]"))
    org.junit.Assert.assertTrue(csvContent.contains("Makan Siang"))
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `export report and pdf ready bottom sheets display expected copy and trigger callbacks`() {
    var pdfSelected = false
    var readyConfirmed = false

    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        Column {
          com.example.ui.screens.summary.EksporLaporanSheet(
            periodLabel = "Nov 2026",
            transactionCount = 12,
            onSelectPdfPreview = { pdfSelected = true },
            onExportExcelWorkbook = {},
            onExportExcelCsv = {},
            onDismiss = {}
          )
          com.example.ui.screens.summary.LaporanProfesionalReadySheet(
            onGetMyReport = { readyConfirmed = true },
            onDismiss = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Ekspor Laporan").assertIsDisplayed()
    composeTestRule.onNodeWithText("Dokumen PDF").assertIsDisplayed()
    composeTestRule.onNodeWithText("Spreadsheet Excel").assertIsDisplayed()
    composeTestRule.onNodeWithText("File CSV").assertIsDisplayed()

    composeTestRule.onNodeWithTag("btn_export_option_pdf").performClick()
    composeTestRule.waitForIdle()
    org.junit.Assert.assertTrue(pdfSelected)

    composeTestRule.onNodeWithText("Laporan Profesional Anda Siap").assertIsDisplayed()
    composeTestRule.onNodeWithTag("btn_get_my_report").performClick()
    composeTestRule.waitForIdle()
    org.junit.Assert.assertTrue(readyConfirmed)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w412dp-h915dp")
  fun `pdf preview shows visible print and share buttons on 6_7 inch screen and summary defaults to laporan`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    val viewModel = com.example.ui.viewmodel.FinanceViewModel(repository)
    assertEquals(1, viewModel.summaryTab.value)

    // Switch away then verify Ringkasan defaults back to Laporan when setSummaryTab(1) is called
    viewModel.setSummaryTab(0)
    assertEquals(0, viewModel.summaryTab.value)
    viewModel.setSummaryTab(1)
    assertEquals(1, viewModel.summaryTab.value)

    val dummyPdf = java.io.File(context.cacheDir, "test_preview.pdf").apply {
      writeText("%PDF-1.4\n%%EOF")
    }
    val pdfResult = com.example.util.PdfExportResult(
      file = dummyPdf,
      uri = android.net.Uri.fromFile(dummyPdf),
      fileName = "test_preview.pdf",
      savedToDownloads = false,
      pageCount = 1
    )

    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        com.example.ui.screens.summary.PdfPreviewScreenDialog(
          exportResult = pdfResult,
          periodLabel = "Nov 2026",
          onDismiss = {}
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Laporan Keuangan").assertIsDisplayed()
    composeTestRule.onNodeWithTag("btn_print_pdf").assertIsDisplayed()
    composeTestRule.onNodeWithTag("btn_share_pdf_viewer").assertIsDisplayed()
    composeTestRule.onNodeWithText("Cetak").assertIsDisplayed()
    composeTestRule.onNodeWithText("Bagikan").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w412dp-h915dp")
  fun `main screen tabs and account subtabs render without clipping on 6_7 inch screen`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    repository.addWallet(com.example.data.model.AccountWallet(id = "w1", name = "BCA Utama", balance = 7_500_000.0))
    repository.addAsset(com.example.data.model.AssetItem(id = "a1", name = "Emas Antam", assetType = "Emas", value = 5_000_000.0))
    repository.addDebt(com.example.data.model.DebtItem(id = "d1", name = "Cicilan", type = com.example.data.model.DebtType.BORROWED, totalAmount = 1_500_000.0, paidAmount = 500_000.0, dueDate = "31 Des 2026"))
    val viewModel = com.example.ui.viewmodel.FinanceViewModel(repository)

    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        com.example.ui.screens.MainScreen(viewModel = viewModel)
      }
    }
    composeTestRule.waitForIdle()

    // Verify all 5 bottom navigation items fit visibly on 6.7-inch screen
    composeTestRule.onNodeWithTag("nav_tab_transaksi").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_dasbor").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_ringkasan").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_akun").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_pengaturan").assertIsDisplayed()

    // Navigate through Dasbor -> Ringkasan -> Akun -> Pengaturan
    composeTestRule.onNodeWithTag("nav_tab_dasbor").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("nav_tab_ringkasan").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Laporan").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_akun").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onAllNodesWithText("Nilai Bersih")[0].assertIsDisplayed()
    composeTestRule.onAllNodesWithText("Aset")[0].assertIsDisplayed()
    composeTestRule.onAllNodesWithText("Utang")[0].assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_tab_pengaturan").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onAllNodesWithText("Pengaturan")[0].assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w412dp-h915dp")
  fun `dialogs date range picker and story modal fit on 6_7 inch screen at 135 percent font scale`() {
    val sampleTxs = listOf(
      com.example.data.model.Transaction(
        id = "tx1",
        title = "Makan Malam",
        category = "Food & Drink",
        amount = 185_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        accountName = "BCA",
        dayOfMonth = 12,
        monthIndex = 11,
        year = 2026
      )
    )
    val dummyCategories = listOf(
      com.example.data.model.MainCategory(
        id = "cat_food",
        name = "Food & Drink",
        type = com.example.data.model.TransactionType.EXPENSE,
        iconName = "Restaurant"
      ),
      com.example.data.model.MainCategory(
        id = "cat_salary",
        name = "Salary",
        type = com.example.data.model.TransactionType.INCOME,
        iconName = "Payments"
      )
    )
    val activeScreenIndex = androidx.compose.runtime.mutableIntStateOf(0)

    composeTestRule.setContent {
      val baseDensity = LocalDensity.current
      CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.35f)) {
        com.example.ui.theme.MyApplicationTheme {
          when (activeScreenIndex.intValue) {
            0 -> com.example.ui.dialogs.DateRangePickerDialog(
              currentYear = 2026,
              initialMonth = 11,
              onDismiss = {},
              onConfirm = {}
            )
            1 -> com.example.ui.dialogs.MonthYearPickerDialog(
              currentMonth = 11,
              currentYear = 2026,
              onDismiss = {},
              onSelectMonthYear = { _, _ -> }
            )
            2 -> com.example.ui.dialogs.CategoryPickerSubDialog(
              currentCategory = "Food & Drink",
              categories = dummyCategories,
              onDismiss = {}
            )
            3 -> com.example.ui.dialogs.RecurrencePickerSubDialog(
              currentRecurrence = "Setiap bulan",
              onRecurrenceSelected = {},
              onDismiss = {}
            )
            4 -> com.example.ui.screens.summary.BukuHarianStoryDialog(
              monthLabel = "Nov 2026",
              periodTransactions = sampleTxs,
              prevPeriodTransactions = emptyList(),
              incomeTotal = 8_000_000.0,
              expenseTotal = 185_000.0,
              expenseSlices = listOf(
                com.example.util.CategorySlice("Food & Drink", 185_000.0, 100f, androidx.compose.ui.graphics.Color(0xFF39C14A))
              ),
              daysInMonth = 30,
              onDismiss = {}
            )
            else -> com.example.ui.screens.summary.SummaryKalenderView(
              selectedMonth = 11,
              selectedYear = 2026,
              monthName = "November",
              transactions = sampleTxs
            )
          }
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Pilih rentang").assertIsDisplayed()
    composeTestRule.onNodeWithText("Simpan").assertIsDisplayed()

    composeTestRule.runOnUiThread { activeScreenIndex.intValue = 1 }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Pilih Periode").assertIsDisplayed()
    composeTestRule.onNodeWithText("Terapkan").assertIsDisplayed()

    composeTestRule.runOnUiThread { activeScreenIndex.intValue = 2 }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Pilih Kategori").assertIsDisplayed()
    composeTestRule.onNodeWithText("Pengeluaran").assertIsDisplayed()
    composeTestRule.onNodeWithText("Pemasukan").assertIsDisplayed()
    composeTestRule.onNodeWithText("Transfer").assertIsDisplayed()

    composeTestRule.runOnUiThread { activeScreenIndex.intValue = 3 }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Pengulangan").assertIsDisplayed()
    composeTestRule.onNodeWithText("Setiap bulan").assertIsDisplayed()

    composeTestRule.runOnUiThread { activeScreenIndex.intValue = 4 }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Buku harian uang Anda").assertIsDisplayed()

    composeTestRule.runOnUiThread { activeScreenIndex.intValue = 5 }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("November 2026").assertIsDisplayed()
  }

  @Test
  fun `wealth level calculation computes runway months tier and target accurately from real data`() {
    val txs = listOf(
      com.example.data.model.Transaction(
        id = "tx_exp_1",
        title = "Belanja",
        category = "Food & Drink",
        amount = 4_000_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        accountName = "BCA",
        dayOfMonth = 10,
        monthIndex = 11,
        year = 2026
      )
    )
    // 18_000_000 / 4_000_000 = 4.5 months => LV 3 ("Ruang bernafas", next target = 6 * 4M = 24M, 50%)
    val summary = com.example.ui.components.calculateWealthLevelSummary(
      totalWalletBalance = 10_000_000.0,
      totalAssets = 8_000_000.0,
      transactions = txs
    )
    assertEquals(3, summary.level)
    assertEquals("Ruang bernafas", summary.title)
    assertEquals("DIATAS RATA-RATA", summary.statusBadge)
    assertEquals(4.5, summary.runwayMonths, 0.01)
    assertEquals(24_000_000.0, summary.nextTargetAmount, 0.1)
    assertEquals(50, summary.progressPercent)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w412dp-h915dp")
  fun `account screen renders wealth level switcher group toggles sortable lists and debt summary card`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    repository.addWallet(
      com.example.data.model.AccountWallet(
        id = "w_bank",
        name = "BCA Utama",
        bankType = "Bank",
        balance = 12_000_000.0
      )
    )
    repository.addWallet(
      com.example.data.model.AccountWallet(
        id = "w_save",
        name = "Celengan Darurat",
        bankType = "Tabungan",
        balance = 6_000_000.0,
        excludeFromBudget = true
      )
    )
    repository.addTransaction(
      com.example.data.model.Transaction(
        id = "tx_food_1",
        title = "Makan Siang",
        category = "Makanan",
        amount = 4_500_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        accountName = "BCA Utama",
        dayOfMonth = 12,
        monthIndex = 12,
        year = 2026
      )
    )
    repository.addAsset(
      com.example.data.model.AssetItem(
        id = "a_bbri",
        name = "BBRI Saham",
        group = "Investasi",
        assetType = "Saham",
        platform = "Stockbit",
        value = 8_000_000.0
      )
    )
    repository.addDebt(
      com.example.data.model.DebtItem(
        id = "d_borrowed",
        name = "Cicilan Laptop",
        type = com.example.data.model.DebtType.BORROWED,
        totalAmount = 10_000_000.0,
        paidAmount = 2_500_000.0,
        dueDate = "31 Des 2026"
      )
    )
    val viewModel = com.example.ui.viewmodel.FinanceViewModel(repository)

    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        com.example.ui.screens.AccountScreen(
          viewModel = viewModel,
          onAddWalletClick = {},
          onAddAssetClick = {},
          onAddDebtClick = {},
          onPayDebtClick = {}
        )
      }
    }
    composeTestRule.waitForIdle()

    // Default sub-tab in FinanceViewModel is 1 (Akun); navigate to Sub-tab 0 (Nilai Bersih)
    composeTestRule.onNodeWithTag("sub_tab_nilai_bersih").performClick()
    composeTestRule.waitForIdle()

    // Sub-tab 0: Nilai Bersih mode switcher & Wealth Level Hero Card
    composeTestRule.onNodeWithTag("chart_mode_nilai_bersih").assertIsDisplayed()
    composeTestRule.onNodeWithTag("chart_mode_akun").assertIsDisplayed()
    composeTestRule.onNodeWithTag("card_wealth_level").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("MASA BERTAHAN").assertIsDisplayed()

    // Switch hero mode to Akun on sub-tab 0 (scroll back to top hero card)
    composeTestRule.onNodeWithTag("chart_mode_akun").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    val expectedWalletCount = viewModel.wallets.value.size
    composeTestRule.onAllNodesWithText("Total Saldo Akun · $expectedWalletCount Dompet")[0].assertIsDisplayed()

    // Sub-tab 1: Akun (Dompet) - Available balance + Group toggle + Last Tx preview
    composeTestRule.onNodeWithTag("sub_tab_akun").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Total Saldo Tersedia · $expectedWalletCount Dompet").assertIsDisplayed()
    composeTestRule.onNodeWithTag("btn_group_wallets").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("btn_group_wallets").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onAllNodesWithText("Makanan")[0].performScrollTo().assertIsDisplayed()

    // Sub-tab 2: Aset - Group toggle + List sortable headers (Nama, Saldo, %)
    composeTestRule.onNodeWithTag("sub_tab_aset").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("btn_group_assets").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("btn_toggle_asset_list").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Nama").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Saldo").assertIsDisplayed()
    composeTestRule.onNodeWithText("%").assertIsDisplayed()

    // Sub-tab 3: Utang - "Rencana pelunasan" + Debt Group Summary Card + Sortable List headers
    composeTestRule.onNodeWithTag("sub_tab_utang").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Rencana pelunasan").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("card_debt_group_dipinjam").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("sudah dibayar", substring = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("btn_toggle_debt_list").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Sisa").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("LUNAS").assertIsDisplayed()
  }

  @Test
  fun `investment asset calculations and IDX TradingView formatting work accurately`() {
    val bbca = com.example.data.model.InvestmentAsset(
      id = "inv_bbca",
      name = "Bank Central Asia Tbk",
      ticker = "bbca",
      assetType = com.example.data.model.InvestmentAssetType.SAHAM,
      platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
      quantity = 10.0, // 10 lots = 1,000 shares
      averageBuyPrice = 9000.0,
      currentPrice = 9500.0
    )
    assertEquals(100.0, bbca.shareMultiplier, 0.001)
    assertEquals(1000.0, bbca.totalUnitsOrShares, 0.001)
    assertEquals(9_000_000.0, bbca.investedCapital, 0.01)
    assertEquals(9_500_000.0, bbca.currentValue, 0.01)
    assertEquals(500_000.0, bbca.unrealizedProfitLoss, 0.01)
    assertEquals("IDX:BBCA", bbca.idxSymbol)
    assertEquals("IDX:BBCA", com.example.util.TradingViewHelper.formatIdxStockSymbol("bbca"))
    assertEquals("Stockbit", bbca.effectivePlatformName)

    val mutualFund = com.example.data.model.InvestmentAsset(
      id = "inv_rd",
      name = "Sucorinvest Equity Fund",
      ticker = "",
      assetType = com.example.data.model.InvestmentAssetType.REKSADANA_SAHAM,
      platform = com.example.data.model.InvestmentPlatform.LAINNYA,
      customPlatform = "Mandiri Sekuritas",
      quantity = 1000.0,
      averageBuyPrice = 2000.0,
      currentPrice = 1900.0
    )
    assertEquals(1.0, mutualFund.shareMultiplier, 0.001)
    assertEquals(2_000_000.0, mutualFund.investedCapital, 0.01)
    assertEquals(1_900_000.0, mutualFund.currentValue, 0.01)
    assertEquals(-100_000.0, mutualFund.unrealizedProfitLoss, 0.01)
    assertEquals("Mandiri Sekuritas", mutualFund.effectivePlatformName)

    val lightChartHtml = com.example.util.TradingViewHelper.generateAdvancedChartHtml("IDX:BBCA", isDarkTheme = false)
    val darkTapeHtml = com.example.util.TradingViewHelper.generateTickerTapeHtml(isDarkTheme = true)
    assert(lightChartHtml.contains("\"theme\": \"light\""))
    assert(lightChartHtml.contains("IDX:BBCA"))
    assert(darkTapeHtml.contains("IDX:COMPOSITE"))
    assert(darkTapeHtml.contains("\"colorTheme\": \"dark\""))
  }

  @Test
  fun `room migration 3 to 4 creates investment_assets table without wiping v3 data`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val dbName = "migration_3_4_test.db"
    context.deleteDatabase(dbName)

    val helper = androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory().create(
      androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
        .name(dbName)
        .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(3) {
          override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
            db.execSQL(
              """
              CREATE TABLE IF NOT EXISTS `wallets` (
                `id` TEXT NOT NULL,
                `name` TEXT NOT NULL,
                `bankType` TEXT NOT NULL,
                `balance` REAL NOT NULL,
                `accountNumber` TEXT NOT NULL,
                `isDefault` INTEGER NOT NULL,
                `colorHex` INTEGER NOT NULL,
                `iconName` TEXT NOT NULL,
                `excludeFromNetWorth` INTEGER NOT NULL,
                `institutionLogo` TEXT NOT NULL,
                `sortOrder` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                `isDeleted` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
              )
              """.trimIndent()
            )
            db.execSQL(
              """
              INSERT INTO `wallets` VALUES (
                'w1', 'BCA Utama', 'Bank', 5000000.0, '1234', 1, 0, 'Bank', 0, '', 0, 1000, 0
              )
              """.trimIndent()
            )
          }

          override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
        })
        .build()
    )

    try {
      val db = helper.writableDatabase
      com.example.data.local.AppDatabase.MIGRATION_3_4.migrate(db)

      // Verify pre-existing wallet row is intact after MIGRATION_3_4
      db.query("SELECT name, balance FROM wallets WHERE id = 'w1'").use { cursor ->
        assert(cursor.moveToFirst())
        assertEquals("BCA Utama", cursor.getString(0))
        assertEquals(5000000.0, cursor.getDouble(1), 0.01)
      }

      // Verify investment_assets table exists and accepts rows
      db.execSQL(
        """
        INSERT INTO `investment_assets` (
          `id`, `name`, `ticker`, `assetType`, `platform`, `customPlatform`,
          `quantity`, `averageBuyPrice`, `currentPrice`, `purchaseDate`, `updatedAt`, `isDeleted`
        ) VALUES (
          'inv_ori', 'ORI025', '', 'OBLIGASI', 'BIBIT', NULL,
          10.0, 1000000.0, 1020000.0, 1700000000000, 1700000000000, 0
        )
        """.trimIndent()
      )
      db.query("SELECT name, assetType, platform FROM investment_assets WHERE id = 'inv_ori'").use { cursor ->
        assert(cursor.moveToFirst())
        assertEquals("ORI025", cursor.getString(0))
        assertEquals("OBLIGASI", cursor.getString(1))
        assertEquals("BIBIT", cursor.getString(2))
      }
    } finally {
      helper.close()
      context.deleteDatabase(dbName)
    }

    // Also verify fresh Room v4 instance initializes investmentAssetDao cleanly
    val roomDb = com.example.data.local.AppDatabase.getInstance(context)
    val entity = com.example.data.local.InvestmentAssetEntity(
      id = "inv_bbca_room",
      name = "Bank Central Asia",
      ticker = "BBCA",
      assetType = "SAHAM",
      platform = "STOCKBIT",
      customPlatform = null,
      quantity = 5.0,
      averageBuyPrice = 9000.0,
      currentPrice = 9500.0,
      purchaseDate = 1_700_000_000_000L,
      updatedAt = 1_700_000_000_000L,
      isDeleted = false
    )
    roomDb.investmentAssetDao().upsert(entity)
    val loaded = roomDb.investmentAssetDao().getAllRaw()
    assertEquals(1, loaded.size)
    assertEquals("BBCA", loaded.first().ticker)
  }

  @Test
  fun `viewModel investment portfolio filtering price update and summary calculations`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.example.ui.viewmodel.FinanceViewModel()
    viewModel.initStorage(context)

    val baselineAssetsTotal = viewModel.totalAssetsValue.value

    val stock = com.example.data.model.InvestmentAsset(
      id = "inv_bbri",
      name = "Bank Rakyat Indonesia Tbk",
      ticker = "BBRI",
      assetType = com.example.data.model.InvestmentAssetType.SAHAM,
      platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
      quantity = 5.0, // 500 shares
      averageBuyPrice = 4000.0,
      currentPrice = 4200.0
    )
    val rdpu = com.example.data.model.InvestmentAsset(
      id = "inv_rdpu",
      name = "Sucorinvest Money Market",
      ticker = "",
      assetType = com.example.data.model.InvestmentAssetType.REKSADANA_PASAR_UANG,
      platform = com.example.data.model.InvestmentPlatform.BIBIT,
      quantity = 1000.0,
      averageBuyPrice = 1500.0,
      currentPrice = 1600.0
    )

    viewModel.addInvestmentAsset(stock)
    viewModel.addInvestmentAsset(rdpu)

    // Total investment value = (500 * 4200 = 2,100,000) + (1000 * 1600 = 1,600,000) = 3,700,000
    assertEquals(2, viewModel.investmentAssets.value.size)
    assertEquals(3_700_000.0, viewModel.investmentAssets.value.sumOf { it.currentValue }, 0.01)

    // Update price manually for BBRI to 4500 -> new BBRI value = 2,250,000
    viewModel.updateInvestmentAssetCurrentPrice("inv_bbri", 4500.0)
    val updatedBbri = viewModel.investmentAssets.value.first { it.id == "inv_bbri" }
    assertEquals(4500.0, updatedBbri.currentPrice, 0.01)
    assertEquals(2_250_000.0, updatedBbri.currentValue, 0.01)

    // Filter by BIBIT
    viewModel.setInvestmentPlatformFilter(com.example.data.model.InvestmentPlatform.BIBIT)
    composeTestRule.setContent {
      val filtered by viewModel.filteredInvestmentAssets.collectAsState()
      val totalAssets by viewModel.totalAssetsValue.collectAsState()
      androidx.compose.material3.Text("filtered:${filtered.size};total:${totalAssets.toLong()}")
    }
    composeTestRule.waitForIdle()
    val expectedCombined = (baselineAssetsTotal + 2_250_000.0 + 1_600_000.0).toLong()
    composeTestRule.onNodeWithText("filtered:1;total:$expectedCombined").assertIsDisplayed()
  }

  @Test
  fun `addEditInvestmentAssetSheet dynamically switches Lot vs Unit labels and custom platform input`() {
    var savedAsset: com.example.data.model.InvestmentAsset? = null
    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        com.example.ui.dialogs.AddEditInvestmentAssetSheet(
          existingAsset = null,
          onSave = { savedAsset = it },
          onDismiss = {}
        )
      }
    }
    composeTestRule.waitForIdle()

    // Default type is SAHAM -> label is Jumlah Lot (1 Lot = 100 lembar)
    composeTestRule.onNodeWithText("Jumlah Lot (1 Lot = 100 lembar)", useUnmergedTree = true).performScrollTo().assertIsDisplayed()

    // Switch type to REKSADANA_SAHAM -> label updates to Jumlah Unit
    composeTestRule.onNodeWithTag("chip_asset_type_REKSADANA_SAHAM").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Jumlah Unit", useUnmergedTree = true).performScrollTo().assertIsDisplayed()

    // Select Platform Lainnya -> custom platform field appears
    composeTestRule.onNodeWithTag("chip_platform_LAINNYA").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("input_custom_platform").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("input_investment_name").performScrollTo().performTextInput("Sucorinvest Equity")
    composeTestRule.onNodeWithTag("input_custom_platform").performScrollTo().performTextInput("Mirae Asset")
    composeTestRule.onNodeWithTag("input_investment_quantity").performScrollTo().performTextInput("500")
    composeTestRule.onNodeWithTag("input_investment_avg_price").performScrollTo().performTextInput("2500")
    composeTestRule.onNodeWithTag("input_investment_current_price").performScrollTo().performTextInput("2700")
    composeTestRule.onNodeWithTag("btn_save_investment_asset").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals("Sucorinvest Equity", savedAsset?.name)
    assertEquals("Mirae Asset", savedAsset?.effectivePlatformName)
    assertEquals(com.example.data.model.InvestmentAssetType.REKSADANA_SAHAM, savedAsset?.assetType)
    assertEquals(500.0, savedAsset?.quantity ?: 0.0, 0.01)
    assertEquals(1_350_000.0, savedAsset?.currentValue ?: 0.0, 0.01)
  }

  @Test
  fun `investmentPortfolioSection and detailSheet support filtering and updating current price`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val viewModel = com.example.ui.viewmodel.FinanceViewModel()
    viewModel.initStorage(context)

    viewModel.addInvestmentAsset(
      com.example.data.model.InvestmentAsset(
        id = "inv_tlkm",
        name = "Telkom Indonesia Tbk",
        ticker = "TLKM",
        assetType = com.example.data.model.InvestmentAssetType.SAHAM,
        platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
        quantity = 10.0,
        averageBuyPrice = 3000.0,
        currentPrice = 3100.0
      )
    )
    viewModel.addInvestmentAsset(
      com.example.data.model.InvestmentAsset(
        id = "inv_ori25",
        name = "ORI025",
        ticker = "",
        assetType = com.example.data.model.InvestmentAssetType.OBLIGASI,
        platform = com.example.data.model.InvestmentPlatform.BIBIT,
        quantity = 5.0,
        averageBuyPrice = 1_000_000.0,
        currentPrice = 1_000_000.0
      )
    )

    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        val selectedId by viewModel.selectedInvestmentAssetIdForDetail.collectAsState()
        val allAssets by viewModel.investmentAssets.collectAsState()
        val filtered by viewModel.filteredInvestmentAssets.collectAsState()
        val summary by viewModel.filteredInvestmentPortfolioSummary.collectAsState()
        val platformFilter by viewModel.selectedInvestmentPlatformFilter.collectAsState()
        val typeFilter by viewModel.selectedInvestmentTypeFilter.collectAsState()

        val selected = allAssets.find { it.id == selectedId }
        if (selected != null) {
          com.example.ui.screens.InvestmentAssetDetailSheet(
            asset = selected,
            isBalanceHidden = false,
            onBack = { viewModel.selectInvestmentAssetForDetail(null) },
            onUpdateCurrentPrice = { viewModel.updateInvestmentAssetCurrentPrice(selected.id, it) },
            onEditAsset = {},
            onDeleteAsset = { viewModel.deleteInvestmentAsset(selected.id) }
          )
        } else {
          Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            com.example.ui.screens.InvestmentPortfolioSection(
              summary = summary,
              assets = filtered,
              allAssetsCount = allAssets.size,
              selectedPlatformFilter = platformFilter,
              selectedTypeFilter = typeFilter,
              isBalanceHidden = false,
              onSelectPlatformFilter = { viewModel.setInvestmentPlatformFilter(it) },
              onSelectTypeFilter = { viewModel.setInvestmentTypeFilter(it) },
              onClearFilters = { viewModel.clearInvestmentFilters() },
              onAddInvestmentClick = {},
              onAssetClick = { viewModel.selectInvestmentAssetForDetail(it.id) }
            )
          }
        }
      }
    }
    composeTestRule.waitForIdle()

    // Both cards visible initially
    composeTestRule.onNodeWithTag("investment_portfolio_summary_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("investment_asset_card_inv_tlkm").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("investment_asset_card_inv_ori25").performScrollTo().assertIsDisplayed()

    // Filter by STOCKBIT -> only TLKM visible
    composeTestRule.onNodeWithTag("filter_platform_STOCKBIT").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("investment_asset_card_inv_tlkm").performScrollTo().assertIsDisplayed()

    // Click TLKM -> Detail screen opens with Update Harga Terkini
    composeTestRule.onNodeWithTag("investment_asset_card_inv_tlkm").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("screen_investment_asset_detail").assertIsDisplayed()
    composeTestRule.onNodeWithText("IDX:TLKM", substring = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("btn_open_update_price_dialog").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("input_update_current_price").performTextReplacement("3500")
    composeTestRule.onNodeWithTag("btn_confirm_update_price").performClick()
    composeTestRule.waitForIdle()

    // New value = 10 lot * 100 * 3500 = Rp3.500.000
    assertEquals(3500.0, viewModel.investmentAssets.value.first { it.id == "inv_tlkm" }.currentPrice, 0.01)
    assertEquals(3_500_000.0, viewModel.investmentAssets.value.first { it.id == "inv_tlkm" }.currentValue, 0.01)
  }

  @Test
  fun `full backup export and restore preserves every module including investmentAssets timelineScenarios and settings in replace and merge modes`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    repository.resetAllData(createDefaultWallet = false)

    repository.addWallet(
      com.example.data.model.AccountWallet(
        id = "w_bca_full",
        name = "BCA Utama",
        bankType = "Bank",
        balance = 12_500_000.0
      )
    )
    repository.addTransaction(
      com.example.data.model.Transaction(
        id = "tx_full_1",
        title = "Kopi Pagi",
        category = "Food & Drink",
        amount = 35_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        accountName = "BCA Utama",
        dayOfMonth = 12,
        monthIndex = 11,
        year = 2026,
        label = "Prioritas"
      )
    )
    repository.addAsset(
      com.example.data.model.AssetItem(
        id = "ast_gold_full",
        name = "Emas Antam",
        group = "Investasi",
        assetType = "Emas",
        value = 5_000_000.0
      )
    )
    repository.addInvestmentAsset(
      com.example.data.model.InvestmentAsset(
        id = "inv_bbca_full",
        name = "Bank Central Asia",
        ticker = "BBCA",
        assetType = com.example.data.model.InvestmentAssetType.SAHAM,
        platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
        quantity = 10.0,
        averageBuyPrice = 9_000.0,
        currentPrice = 9_500.0
      )
    )
    repository.addInvestmentAsset(
      com.example.data.model.InvestmentAsset(
        id = "inv_rd_full",
        name = "Sucorinvest Equity Fund",
        ticker = "",
        assetType = com.example.data.model.InvestmentAssetType.REKSADANA_SAHAM,
        platform = com.example.data.model.InvestmentPlatform.BIBIT,
        quantity = 1_000.0,
        averageBuyPrice = 2_000.0,
        currentPrice = 2_200.0
      )
    )
    repository.addInvestmentAsset(
      com.example.data.model.InvestmentAsset(
        id = "inv_ori_full",
        name = "ORI025",
        ticker = "",
        assetType = com.example.data.model.InvestmentAssetType.OBLIGASI,
        platform = com.example.data.model.InvestmentPlatform.LAINNYA,
        customPlatform = "Sekuritas Lokal",
        quantity = 5.0,
        averageBuyPrice = 1_000_000.0,
        currentPrice = 1_050_000.0
      )
    )
    repository.updateInvestmentAssetCurrentPrice("inv_bbca_full", 9_800.0)

    repository.addDebt(
      com.example.data.model.DebtItem(
        id = "debt_full_1",
        name = "Cicilan Laptop",
        type = com.example.data.model.DebtType.BORROWED,
        totalAmount = 10_000_000.0,
        paidAmount = 2_000_000.0,
        dueDate = "31/12/2026"
      )
    )
    repository.addCategory(
      com.example.data.model.MainCategory(
        id = "cat_backup_custom",
        name = "Koleksi Hobi",
        type = com.example.data.model.TransactionType.EXPENSE,
        iconName = "Devices",
        colorHex = 0xFF9333EAL
      )
    )
    repository.addBudget(
      com.example.data.model.BudgetCategory(
        id = "bdg_full_1",
        category = "Food & Drink",
        allocated = 2_000_000.0,
        name = "Makan Bulanan"
      )
    )
    repository.addRecurringTransaction(
      com.example.data.model.RecurringTransaction(
        id = "rec_full_1",
        title = "Internet Rumah",
        amount = 350_000.0,
        type = com.example.data.model.TransactionType.EXPENSE,
        category = "Bills & Fees",
        accountName = "BCA Utama",
        dayOfMonth = 20
      ),
      checkImmediateProcess = false
    )
    val createdPlan = repository.createFinancialPlan(
      monthIndex = 12,
      year = 2026,
      mode = com.example.data.model.NewPlanStartMode.EMPTY,
      customTitle = "Rencana Desember"
    )
    repository.addPlannedItem(
      com.example.data.model.PlannedItem(
        id = "plan_item_full_1",
        name = "Alokasi Saham",
        category = "Investasi",
        amount = 1_500_000.0,
        section = com.example.data.model.PlanSectionType.SAVINGS
      )
    )
    repository.addSavingsGoal(
      com.example.data.model.SavingsGoal(
        id = "sg_full_1",
        name = "Dana Pendidikan",
        targetAmount = 20_000_000.0,
        currentAmount = 3_000_000.0,
        startDate = "01/11/2026",
        targetDate = "01/11/2028"
      )
    )
    repository.addEvent(
      com.example.data.model.EventItem(
        id = "ev_full_1",
        name = "Mudik Lebaran",
        eventType = "Keluarga",
        targetBudget = 4_000_000.0,
        startDate = "10/04/2026",
        endDate = "15/04/2026"
      )
    )
    repository.addTimelineScenario(
      com.example.data.model.TimelineScenarioItem(
        id = "scen_full_1",
        amount = 5_000_000.0,
        isIncome = true,
        note = "Bonus Tahunan",
        date = "25/12/2026",
        recurrence = "Hanya sekali"
      )
    )
    repository.addLabel("Prioritas")
    repository.saveTransactionTemplate(
      com.example.data.model.TransactionTemplate(
        id = "tpl_full_1",
        name = "Sarapan Cepat",
        category = "Food & Drink",
        amount = 20_000.0,
        accountName = "BCA Utama"
      )
    )
    repository.setShowTemplatesAboveCategories(true)
    repository.updateSettings(
      repository.settings.value.copy(
        isDarkMode = false,
        themeColorName = "Hijau Sage",
        primaryCurrency = "USD",
        textSizePercent = 110,
        hasCompletedOnboarding = true
      )
    )

    val json = repository.exportTransactionsJson(context)
    org.junit.Assert.assertTrue(json.contains("\"totalInvestmentAssets\": 3"))
    org.junit.Assert.assertTrue(json.contains("\"totalTimelineScenarios\": 1"))
    org.junit.Assert.assertTrue(json.contains("\"totalLabels\""))
    org.junit.Assert.assertTrue(json.contains("BBCA"))
    org.junit.Assert.assertTrue(json.contains("Sekuritas Lokal"))
    org.junit.Assert.assertTrue(json.contains("Bonus Tahunan"))

    // 1. Wipe all data and verify Replace mode restores every module cleanly
    repository.resetAllData(createDefaultWallet = false)
    assertEquals(0, repository.investmentAssets.value.size)
    assertEquals(0, repository.transactions.value.size)
    assertEquals(0, repository.timelineScenarios.value.size)

    val replaceResult = repository.importTransactionsFromJson(json, replaceExisting = true, ctx = context)
    org.junit.Assert.assertTrue(replaceResult.isSuccess)
    val replaceSummary = replaceResult.getOrThrow()
    assertEquals(3, replaceSummary.investmentAssetCount)
    assertEquals(1, replaceSummary.timelineScenarioCount)
    assertEquals(1, replaceSummary.walletCount)
    assertEquals(1, replaceSummary.transactionCount)
    assertEquals(1, replaceSummary.assetCount)
    assertEquals(1, replaceSummary.debtCount)
    assertEquals(1, replaceSummary.budgetCount)
    assertEquals(1, replaceSummary.recurringCount)
    assertEquals(1, replaceSummary.savingsGoalCount)
    assertEquals(1, replaceSummary.eventCount)
    assertEquals(1, replaceSummary.templateCount)
    org.junit.Assert.assertTrue(replaceSummary.settingsRestored)

    val restoredBbca = repository.investmentAssets.value.find { it.id == "inv_bbca_full" }
    val restoredOri = repository.investmentAssets.value.find { it.id == "inv_ori_full" }
    org.junit.Assert.assertNotNull(restoredBbca)
    assertEquals(9_800.0, restoredBbca!!.currentPrice, 0.01)
    org.junit.Assert.assertNotNull(restoredOri)
    assertEquals("Sekuritas Lokal", restoredOri!!.effectivePlatformName)

    org.junit.Assert.assertTrue(repository.timelineScenarios.value.any { it.id == "scen_full_1" && it.note == "Bonus Tahunan" })
    org.junit.Assert.assertTrue(repository.labels.value.contains("Prioritas"))
    org.junit.Assert.assertTrue(repository.financialPlans.value.any { it.id == createdPlan.id && it.items.any { item -> item.id == "plan_item_full_1" } })
    org.junit.Assert.assertTrue(repository.plannedItems.value.any { it.id == "plan_item_full_1" })
    assertEquals(false, repository.settings.value.isDarkMode)
    assertEquals("Hijau Sage", repository.settings.value.themeColorName)
    assertEquals("USD", repository.settings.value.primaryCurrency)
    assertEquals(110, repository.settings.value.textSizePercent)
    org.junit.Assert.assertTrue(repository.settings.value.hasCompletedOnboarding)
    org.junit.Assert.assertTrue(repository.settings.value.showTemplatesAboveCategories)

    // 2. Verify Merge mode restores missing assets, keeps local-only assets, and obeys Last-Write-Wins
    Thread.sleep(10)
    repository.deleteInvestmentAsset("inv_ori_full")
    repository.updateInvestmentAssetCurrentPrice("inv_bbca_full", 9_950.0)
    repository.addInvestmentAsset(
      com.example.data.model.InvestmentAsset(
        id = "inv_local_extra",
        name = "Bank Mandiri Tbk",
        ticker = "BMRI",
        assetType = com.example.data.model.InvestmentAssetType.SAHAM,
        platform = com.example.data.model.InvestmentPlatform.AJAIB,
        quantity = 4.0,
        averageBuyPrice = 6_000.0,
        currentPrice = 6_300.0
      )
    )

    val mergeResult = repository.importTransactionsFromJson(json, replaceExisting = false, ctx = context)
    org.junit.Assert.assertTrue(mergeResult.isSuccess)
    assertEquals(4, repository.investmentAssets.value.size)
    // Local edit (9_950) was newer than backup (9_800), so local edit stays intact
    assertEquals(9_950.0, repository.investmentAssets.value.first { it.id == "inv_bbca_full" }.currentPrice, 0.01)
    org.junit.Assert.assertTrue(repository.investmentAssets.value.any { it.id == "inv_ori_full" })
    org.junit.Assert.assertTrue(repository.investmentAssets.value.any { it.id == "inv_local_extra" })

    // When backup has a newer updatedAt, Merge updates the matching investment asset
    val futureTs = System.currentTimeMillis() + 60_000L
    val newerBackupObj = org.json.JSONObject(json)
    val invArr = newerBackupObj.getJSONArray("investmentAssets")
    for (i in 0 until invArr.length()) {
      val itemObj = invArr.getJSONObject(i)
      if (itemObj.getString("id") == "inv_bbca_full") {
        itemObj.put("currentPrice", 10_250.0)
        itemObj.put("updatedAt", futureTs)
      }
    }
    val mergeNewerResult = repository.importTransactionsFromJson(newerBackupObj.toString(), replaceExisting = false, ctx = context)
    org.junit.Assert.assertTrue(mergeNewerResult.isSuccess)
    assertEquals(10_250.0, repository.investmentAssets.value.first { it.id == "inv_bbca_full" }.currentPrice, 0.01)
  }

  @Test
  fun `backupRestoreDialog displays investment portfolio and timeline scenario scope counts`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    repository.addInvestmentAsset(
      com.example.data.model.InvestmentAsset(
        id = "inv_ui_bbca",
        name = "Bank Central Asia",
        ticker = "BBCA",
        assetType = com.example.data.model.InvestmentAssetType.SAHAM,
        platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
        quantity = 2.0,
        averageBuyPrice = 9_000.0,
        currentPrice = 9_400.0
      )
    )
    repository.addTimelineScenario(
      com.example.data.model.TimelineScenarioItem(
        id = "scen_ui_1",
        amount = 1_500_000.0,
        isIncome = false,
        note = "Servis Motor",
        date = "15/12/2026"
      )
    )
    val viewModel = com.example.ui.viewmodel.FinanceViewModel(repository)

    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        com.example.ui.dialogs.BackupRestoreDialog(
          viewModel = viewModel,
          onDismiss = {}
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("backup_scope_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("backup_scope_investment_tile").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("backup_scope_scenarios_tile").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("backup_investment_assets_badge").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("backup_export_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("backup_import_button").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `marketDataService parsers decode live stock mutual fund crypto and gold JSON payloads`() {
    val tvSearchJson = """
      {"symbols":[
        {"symbol":"BBCA","exchange":"IDX","description":"Bank Central Asia Tbk"},
        {"symbol":"AAPL","exchange":"NASDAQ","description":"Apple Inc."}
      ]}
    """.trimIndent()
    val idxParsed = com.example.util.MarketDataService.parseTradingViewSearchJson(
      tvSearchJson,
      com.example.util.StockMarketRegion.IDX
    )
    assertEquals(1, idxParsed.size)
    assertEquals("BBCA", idxParsed[0].ticker)
    assertEquals("Bank Central Asia Tbk", idxParsed[0].companyName)

    val tvScanJson = """
      {"data":[
        {"s":"IDX:BBRI","d":["BBRI","Bank Rakyat Indonesia",3850.0,1.85,"IDR"]}
      ]}
    """.trimIndent()
    val scanQuotes = com.example.util.MarketDataService.parseTradingViewScanQuotes(tvScanJson)
    assertEquals(3850.0, scanQuotes["IDX:BBRI"]?.nativePrice ?: 0.0, 0.01)
    assertEquals(1.85, scanQuotes["BBRI"]?.changePercent ?: 0.0, 0.01)

    val yahooJson = """
      {"chart":{"result":[{"meta":{"regularMarketPrice":2650.0,"chartPreviousClose":2600.0,"longName":"Gold Futures"}}]}}
    """.trimIndent()
    val yahooParsed = com.example.util.MarketDataService.parseYahooChartJson(yahooJson)
    org.junit.Assert.assertNotNull(yahooParsed)
    assertEquals(2650.0, yahooParsed!!.first, 0.01)
    assertEquals("Gold Futures", yahooParsed.third)

    val bibitJson = """
      {"data":[
        {"id":"RD832","symbol":"RD832","name":"Majoris Pasar Uang Syariah Indonesia","investment_manager":{"name":"PT Majoris Asset Management"},"nav":{"value":1513.36,"date":"2026-12-16"},"type":"Money Market","shariah":true}
      ]}
    """.trimIndent()
    val bibitParsed = com.example.util.MarketDataService.parseBibitProductsJson(bibitJson)
    assertEquals(1, bibitParsed.size)
    assertEquals("Majoris Pasar Uang Syariah Indonesia", bibitParsed[0].name)
    assertEquals("PT Majoris Asset Management", bibitParsed[0].investmentManager)
    assertEquals(1513.36, bibitParsed[0].navPrice, 0.01)
    assertEquals(com.example.data.model.InvestmentAssetType.REKSADANA_PASAR_UANG, bibitParsed[0].assetType)

    val risanJson = """
      [{"code":"SCMMF","nama":"Sucorinvest Money Market Fund","mi":"PT Sucorinvest Asset Management","nab":1862.45,"jenis":"Pasar Uang"}]
    """.trimIndent()
    val risanParsed = com.example.util.MarketDataService.parseRisanReksadanaJson(risanJson)
    assertEquals(1, risanParsed.size)
    assertEquals(1862.45, risanParsed[0].navPrice, 0.01)

    val cgSearchJson = """{"coins":[{"id":"bitcoin","symbol":"btc","name":"Bitcoin"}]}"""
    val cgCoins = com.example.util.MarketDataService.parseCoinGeckoSearchJson(cgSearchJson)
    assertEquals(1, cgCoins.size)
    assertEquals("BTC", cgCoins[0].symbol)

    val cgPriceJson = """{"bitcoin":{"idr":1520000000.0,"usd":93200.0,"idr_24h_change":2.35}}"""
    val cgPrices = com.example.util.MarketDataService.parseCoinGeckoSimplePriceJson(cgPriceJson)
    assertEquals(1_520_000_000.0, cgPrices["bitcoin"]?.idrPrice ?: 0.0, 0.01)
    assertEquals(2.35, cgPrices["bitcoin"]?.change24hPercent ?: 0.0, 0.01)
  }

  @Test
  fun `room MIGRATION_4_5 preserves v4 investment_assets and adds extended columns`() {
    val dbFile = ApplicationProvider.getApplicationContext<Context>().getDatabasePath("test_mig_4_5.db")
    dbFile.delete()
    val sqlite = android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(dbFile, null)
    sqlite.execSQL(
      """
      CREATE TABLE investment_assets (
        id TEXT NOT NULL PRIMARY KEY,
        name TEXT NOT NULL,
        ticker TEXT NOT NULL,
        assetType TEXT NOT NULL,
        platform TEXT NOT NULL,
        customPlatform TEXT,
        quantity REAL NOT NULL,
        averageBuyPrice REAL NOT NULL,
        currentPrice REAL NOT NULL,
        purchaseDate INTEGER NOT NULL,
        updatedAt INTEGER NOT NULL,
        isDeleted INTEGER NOT NULL
      )
      """.trimIndent()
    )
    sqlite.execSQL(
      """
      INSERT INTO investment_assets VALUES (
        'v4_bbca', 'Bank Central Asia', 'BBCA', 'SAHAM', 'STOCKBIT', NULL,
        5.0, 9000.0, 9500.0, 1700000000000, 1700000000000, 0
      )
      """.trimIndent()
    )
    val wrapper = object : androidx.sqlite.db.SupportSQLiteDatabase {
      override fun compileStatement(sql: String) = throw UnsupportedOperationException()
      override fun beginTransaction() = sqlite.beginTransaction()
      override fun beginTransactionNonExclusive() = sqlite.beginTransactionNonExclusive()
      override fun beginTransactionWithListener(transactionListener: android.database.sqlite.SQLiteTransactionListener) = Unit
      override fun beginTransactionWithListenerNonExclusive(transactionListener: android.database.sqlite.SQLiteTransactionListener) = Unit
      override fun endTransaction() = sqlite.endTransaction()
      override fun setTransactionSuccessful() = sqlite.setTransactionSuccessful()
      override fun inTransaction() = sqlite.inTransaction()
      override val isDbLockedByCurrentThread get() = sqlite.isDbLockedByCurrentThread
      override fun yieldIfContendedSafely() = sqlite.yieldIfContendedSafely()
      override fun yieldIfContendedSafely(sleepAfterYieldDelayMillis: Long) = sqlite.yieldIfContendedSafely(sleepAfterYieldDelayMillis)
      override var version: Int
        get() = sqlite.version
        set(value) { sqlite.version = value }
      override val maximumSize get() = sqlite.maximumSize
      override fun setMaximumSize(numBytes: Long) = sqlite.setMaximumSize(numBytes)
      override var pageSize: Long
        get() = sqlite.pageSize
        set(value) { sqlite.pageSize = value }
      override fun query(query: String) = sqlite.rawQuery(query, null)
      override fun query(query: String, bindArgs: Array<out Any?>) = sqlite.rawQuery(query, Array(bindArgs.size) { bindArgs[it]?.toString() ?: "" })
      override fun query(query: androidx.sqlite.db.SupportSQLiteQuery) = throw UnsupportedOperationException()
      override fun query(query: androidx.sqlite.db.SupportSQLiteQuery, cancellationSignal: android.os.CancellationSignal?) = throw UnsupportedOperationException()
      override fun insert(table: String, conflictAlgorithm: Int, values: android.content.ContentValues) = sqlite.insertWithOnConflict(table, null, values, conflictAlgorithm)
      override fun delete(table: String, whereClause: String?, whereArgs: Array<out Any?>?) = sqlite.delete(table, whereClause, whereArgs?.map { it?.toString() }?.toTypedArray())
      override fun update(table: String, conflictAlgorithm: Int, values: android.content.ContentValues, whereClause: String?, whereArgs: Array<out Any?>?) = sqlite.updateWithOnConflict(table, values, whereClause, whereArgs?.map { it?.toString() }?.toTypedArray(), conflictAlgorithm)
      override fun execSQL(sql: String) = sqlite.execSQL(sql)
      override fun execSQL(sql: String, bindArgs: Array<out Any?>) = sqlite.execSQL(sql, bindArgs)
      override val isReadOnly get() = sqlite.isReadOnly
      override val isOpen get() = sqlite.isOpen
      override fun needUpgrade(newVersion: Int) = sqlite.needUpgrade(newVersion)
      override val path get() = sqlite.path
      override fun setLocale(locale: java.util.Locale) = sqlite.setLocale(locale)
      override fun setMaxSqlCacheSize(cacheSize: Int) = sqlite.setMaxSqlCacheSize(cacheSize)
      override fun setForeignKeyConstraintsEnabled(enable: Boolean) = sqlite.setForeignKeyConstraintsEnabled(enable)
      override fun enableWriteAheadLogging() = sqlite.enableWriteAheadLogging()
      override fun disableWriteAheadLogging() = sqlite.disableWriteAheadLogging()
      override val isWriteAheadLoggingEnabled get() = sqlite.isWriteAheadLoggingEnabled
      override val attachedDbs get() = sqlite.attachedDbs
      override val isDatabaseIntegrityOk get() = sqlite.isDatabaseIntegrityOk
      override fun close() = sqlite.close()
    }
    com.example.data.local.AppDatabase.MIGRATION_4_5.migrate(wrapper)

    val cursor = sqlite.rawQuery("SELECT name, market, currency, interestRate, isAutoLivePrice FROM investment_assets WHERE id = 'v4_bbca'", null)
    org.junit.Assert.assertTrue(cursor.moveToFirst())
    assertEquals("Bank Central Asia", cursor.getString(0))
    assertEquals("IDX", cursor.getString(1))
    assertEquals("IDR", cursor.getString(2))
    assertEquals(0.0, cursor.getDouble(3), 0.001)
    assertEquals(1, cursor.getInt(4))
    cursor.close()
    sqlite.close()
    dbFile.delete()
  }

  @Test
  fun `adding investment asset with wallet deduction updates wallet balance creates linked transaction and survives backup roundtrip`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = com.example.data.repository.FinanceRepository()
    repository.initContext(context)
    repository.resetAllData(createDefaultWallet = false)

    repository.addWallet(
      com.example.data.model.AccountWallet(
        id = "w_bibit_source",
        name = "BCA Invest",
        bankType = "Bank",
        balance = 10_000_000.0
      )
    )

    val emasAsset = com.example.data.model.InvestmentAsset(
      id = "inv_emas_1",
      name = "Emas Antam",
      ticker = "XAU",
      assetType = com.example.data.model.InvestmentAssetType.EMAS,
      platform = com.example.data.model.InvestmentPlatform.PLUANG,
      quantity = 2.0,
      averageBuyPrice = 1_500_000.0,
      currentPrice = 1_550_000.0,
      market = "IDX",
      unitMode = "GRAM",
      investmentManager = "Emas Antam",
      dailyChangePercent = 0.75,
      isAutoLivePrice = true
    )

    // Total cost = 2 * 1,500,000 + 5,000 admin fee = 3,005,000 -> remaining BCA balance = 6,995,000
    repository.addInvestmentAsset(
      asset = emasAsset,
      deductFromWalletName = "BCA Invest",
      adminFee = 5_000.0
    )

    val updatedWallet = repository.wallets.value.first { it.id == "w_bibit_source" }
    assertEquals(6_995_000.0, updatedWallet.balance, 0.01)

    val linkedTx = repository.transactions.value.firstOrNull { it.targetAssetId == "inv_emas_1" }
    org.junit.Assert.assertNotNull(linkedTx)
    assertEquals(3_000_000.0, linkedTx!!.amount, 0.01)
    assertEquals(5_000.0, linkedTx.transferFee, 0.01)

    // Add Deposito with interestRate & maturityDate then verify JSON export & restore
    val deposito = com.example.data.model.InvestmentAsset(
      id = "inv_dep_1",
      name = "Deposito SeaBank",
      assetType = com.example.data.model.InvestmentAssetType.DEPOSITO,
      platform = com.example.data.model.InvestmentPlatform.LAINNYA,
      customPlatform = "SeaBank",
      quantity = 1.0,
      averageBuyPrice = 5_000_000.0,
      currentPrice = 5_000_000.0,
      interestRate = 6.0,
      maturityDate = 1_800_000_000_000L,
      notes = "Auto rollover"
    )
    repository.addInvestmentAsset(deposito)

    val exported = repository.exportTransactionsJson(context)
    repository.resetAllData(createDefaultWallet = false)
    val restoreRes = repository.importTransactionsFromJson(exported, replaceExisting = true, ctx = context)
    org.junit.Assert.assertTrue(restoreRes.isSuccess)

    val restoredEmas = repository.investmentAssets.value.find { it.id == "inv_emas_1" }
    val restoredDep = repository.investmentAssets.value.find { it.id == "inv_dep_1" }
    org.junit.Assert.assertNotNull(restoredEmas)
    assertEquals("GRAM", restoredEmas!!.unitMode)
    assertEquals("Emas Antam", restoredEmas.investmentManager)
    assertEquals(0.75, restoredEmas.dailyChangePercent, 0.001)
    org.junit.Assert.assertNotNull(restoredDep)
    assertEquals(6.0, restoredDep!!.interestRate, 0.001)
    assertEquals(1_800_000_000_000L, restoredDep.maturityDate)
    assertEquals("Auto rollover", restoredDep.notes)
  }

  @Test
  fun `categoryPickerSheet and compositionCategoryFilter work end to end`() {
    var pickedCategory: com.example.data.model.InvestmentAssetType? = null
    val viewModel = com.example.ui.viewmodel.FinanceViewModel().apply {
      initStorage(ApplicationProvider.getApplicationContext())
    }
    viewModel.addInvestmentAsset(
      com.example.data.model.InvestmentAsset(
        id = "inv_comp_emas",
        name = "Emas Antam",
        ticker = "XAU",
        assetType = com.example.data.model.InvestmentAssetType.EMAS,
        platform = com.example.data.model.InvestmentPlatform.PLUANG,
        quantity = 1.0,
        averageBuyPrice = 1_500_000.0,
        currentPrice = 1_550_000.0
      )
    )
    viewModel.addInvestmentAsset(
      com.example.data.model.InvestmentAsset(
        id = "inv_comp_crypto",
        name = "Bitcoin",
        ticker = "BTC",
        assetType = com.example.data.model.InvestmentAssetType.CRYPTO,
        platform = com.example.data.model.InvestmentPlatform.PLUANG,
        quantity = 0.01,
        averageBuyPrice = 1_400_000_000.0,
        currentPrice = 1_500_000_000.0
      )
    )

    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        val showPickerState = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
        val filtered by viewModel.filteredInvestmentAssets.collectAsState()
        val allAssets by viewModel.investmentAssets.collectAsState()
        val summary by viewModel.filteredInvestmentPortfolioSummary.collectAsState()
        val compCat by viewModel.selectedCompositionCategory.collectAsState()

        if (showPickerState.value) {
          com.example.ui.dialogs.AddAssetCategoryPickerSheet(
            onSelectCategory = {
              pickedCategory = it
              showPickerState.value = false
            },
            onDismiss = { showPickerState.value = false }
          )
        } else {
          Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            com.example.ui.screens.InvestmentPortfolioSection(
              summary = summary,
              assets = filtered,
              allAssetsCount = allAssets.size,
              selectedPlatformFilter = null,
              selectedTypeFilter = null,
              isBalanceHidden = false,
              onSelectPlatformFilter = {},
              onSelectTypeFilter = {},
              onClearFilters = { viewModel.clearInvestmentFilters() },
              onAddInvestmentClick = {},
              onAssetClick = {},
              allPortfolioAssets = allAssets,
              selectedCompositionCategory = compCat,
              onSelectCompositionCategory = { viewModel.setCompositionCategoryFilter(it) }
            )
          }
        }
      }
    }
    composeTestRule.waitForIdle()

    // Select Crypto from category picker
    composeTestRule.onNodeWithTag("picker_category_CRYPTO").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(com.example.data.model.InvestmentAssetType.CRYPTO, pickedCategory)

    // Filter composition by EMAS -> Crypto card disappears, Emas card stays visible
    composeTestRule.onNodeWithTag("portfolio_composition_card").performScrollTo()
    composeTestRule.onNodeWithTag("composition_pill_EMAS").performScrollTo().performClick()
    composeTestRule.mainClock.advanceTimeBy(150)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("investment_asset_card_inv_comp_emas").performScrollTo().assertIsDisplayed()
    assertEquals(1, viewModel.filteredInvestmentAssets.value.size)
  }

  @Test
  fun `investmentJournalView_paginatesAtTenItemsPerPage_acrossPagesAndFilters`() {
    val sampleAsset = com.example.data.model.InvestmentAsset(
      id = "inv_pag_1",
      name = "BBCA",
      ticker = "BBCA",
      assetType = com.example.data.model.InvestmentAssetType.SAHAM,
      platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
      quantity = 1.0,
      averageBuyPrice = 9000.0,
      currentPrice = 9500.0
    )
    val baseTime = 1_750_000_000_000L
    val trades = (1..23).map { idx ->
      com.example.data.model.InvestmentTradeRecord(
        id = "trade_$idx",
        assetId = sampleAsset.id,
        assetName = "BBCA #$idx",
        ticker = "BBCA",
        assetType = com.example.data.model.InvestmentAssetType.SAHAM,
        tradeType = if (idx <= 2) com.example.data.model.InvestmentTradeType.SELL else com.example.data.model.InvestmentTradeType.BUY,
        quantity = 1.0,
        pricePerUnit = 9000.0,
        totalAmount = 900_000.0,
        walletName = "BCA",
        tradeDate = baseTime + idx * 1000L
      )
    }

    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          com.example.ui.screens.InvestmentJournalView(
            trades = trades,
            portfolioAssets = listOf(sampleAsset),
            isBalanceHidden = false,
            onRevertTrade = {},
            onBulkDeleteTrades = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("journal_pagination_info").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Menampilkan 1-10 dari 23 riwayat").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Hal 1/3").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("journal_trade_card_trade_23").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("journal_trade_card_trade_13").assertDoesNotExist()

    composeTestRule.onNodeWithTag("btn_next_page").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Menampilkan 11-20 dari 23 riwayat").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Hal 2/3").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("journal_trade_card_trade_13").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("journal_trade_card_trade_23").assertDoesNotExist()

    composeTestRule.onNodeWithTag("journal_pagination_controls").performScrollTo()
    composeTestRule.onNodeWithTag("btn_page_3").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Menampilkan 21-23 dari 23 riwayat").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Hal 3/3").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("journal_trade_card_trade_1").performScrollTo().assertIsDisplayed()

    // Filtering by Jual (2 items) resets back to page 1/1
    composeTestRule.onNodeWithText("Riwayat & Jurnal").performScrollTo()
    composeTestRule.onNodeWithTag("journal_filter_2").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Menampilkan 1-2 dari 2 riwayat").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Hal 1/1").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `unifiedAssets_syncIntoNetWorthBarsAndFinancialHealthReport`() {
    val wallets = listOf(com.example.data.model.AccountWallet(id = "w1", name = "BCA", balance = 10_000_000.0))
    val legacyAssets = listOf(
      com.example.data.model.AssetItem(
        id = "a1",
        name = "Rumah",
        value = 50_000_000.0,
        group = "Properti",
        assetType = "Properti"
      )
    )
    val invAssets = listOf(
      com.example.data.model.InvestmentAsset(
        id = "i1",
        name = "BBCA",
        ticker = "BBCA",
        assetType = com.example.data.model.InvestmentAssetType.SAHAM,
        platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
        quantity = 1.0,
        averageBuyPrice = 8000.0,
        currentPrice = 10_000.0 // 1 lot = 100 * 10,000 = 1,000,000
      )
    )
    val debts = listOf(
      com.example.data.model.DebtItem(
        id = "d1",
        name = "Cicilan",
        totalAmount = 5_000_000.0,
        paidAmount = 0.0,
        dueDate = "28 Apr 2026",
        type = com.example.data.model.DebtType.BORROWED
      )
    )

    val bars = com.example.util.ChartDataHelper.getMonthlyNetWorthBars(
      wallets = wallets,
      assets = legacyAssets,
      debts = debts,
      transactions = emptyList(),
      investmentAssets = invAssets
    )
    // Net worth = 10M + 50M + 1M - 5M = 56M
    assertEquals(56_000_000.0, bars.last().value, 0.01)

    val pathMap = com.example.util.FinancialHealthHelper.computeMoneyPathCheckMap(
      allTransactions = emptyList(),
      periodTransactions = emptyList(),
      wallets = wallets,
      debts = debts,
      savingsGoals = emptyList(),
      assets = legacyAssets,
      budgets = emptyList(),
      recurringTransactions = emptyList(),
      settings = com.example.data.model.UserSettings(),
      currentIncome = 10_000_000.0,
      currentExpense = 4_000_000.0,
      investmentAssets = invAssets
    )
    assertEquals(true, pathMap["5_1"])
    assertEquals(true, pathMap["5_2"]) // Properti + Saham = 2 distinct asset instruments
    assertEquals(true, pathMap["5_4"]) // Investment profit +200k > 0
  }

  @Test
  fun `updateInvestmentTrade_updatesTradeAssetPositionAndWalletBalance`() {
    val repo = com.example.data.repository.FinanceRepository()
    repo.addWallet(com.example.data.model.AccountWallet(id = "w_bca", name = "BCA", balance = 10_000_000.0))

    val assetId = repo.addInvestmentAsset(
      asset = com.example.data.model.InvestmentAsset(
        id = "inv_bbca_edit",
        name = "Bank Central Asia",
        ticker = "BBCA",
        assetType = com.example.data.model.InvestmentAssetType.SAHAM,
        platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
        quantity = 2.0, // 2 lot = 200 lembar
        averageBuyPrice = 9000.0,
        currentPrice = 9500.0
      ),
      deductFromWalletName = "BCA",
      adminFee = 0.0
    )

    val initialTrade = repo.investmentTrades.value.first { it.assetId == assetId }
    // Initial: 2 lot @ 9000 = 1,800,000 -> BCA = 8,200,000
    assertEquals(8_200_000.0, repo.wallets.value.first { it.name == "BCA" }.balance, 0.01)

    // Edit trade to 3 lot @ 8500 (2,550,000), currentPrice = 9800, adminFee = 10,000, note edited
    val newTimestamp = 1_780_000_000_000L
    repo.updateInvestmentTrade(
      tradeId = initialTrade.id,
      updatedQuantity = 3.0,
      updatedPricePerUnit = 8500.0,
      updatedCurrentPricePerUnit = 9800.0,
      updatedAdminFee = 10_000.0,
      updatedAdminFeeAsExpense = false,
      updatedWalletName = "BCA",
      updatedTradeDate = newTimestamp,
      updatedNote = "Revisi beli BBCA"
    )

    val updatedAsset = repo.investmentAssets.value.first { it.id == assetId }
    assertEquals(3.0, updatedAsset.quantity, 0.0001)
    // Total cost = 2,550,000 + 10,000 = 2,560,000; 300 lembar -> avg = 2,560,000 / 300 = 8533.333...
    assertEquals(2_560_000.0 / 300.0, updatedAsset.averageBuyPrice, 0.01)
    assertEquals(9800.0, updatedAsset.currentPrice, 0.01)

    val updatedTrade = repo.investmentTrades.value.first { it.id == initialTrade.id }
    assertEquals(3.0, updatedTrade.quantity, 0.0001)
    assertEquals(8500.0, updatedTrade.pricePerUnit, 0.01)
    assertEquals(2_560_000.0, updatedTrade.totalAmount, 0.01)
    assertEquals("Revisi beli BBCA", updatedTrade.note)
    assertEquals(newTimestamp, updatedTrade.tradeDate)

    // BCA wallet: 10,000,000 - 2,560,000 = 7,440,000
    assertEquals(7_440_000.0, repo.wallets.value.first { it.name == "BCA" }.balance, 0.01)
    // Linked transaction count for this asset must remain 1 (no duplicates)
    assertEquals(1, repo.transactions.value.count { it.targetAssetId == assetId })
  }

  @Test
  fun `addAssetTransferTransaction_recordsExactUnitsPricesAndAppearsInAssetHistory`() {
    val repo = com.example.data.repository.FinanceRepository()
    repo.addWallet(com.example.data.model.AccountWallet(id = "w_mandiri", name = "Mandiri", balance = 20_000_000.0))

    val assetId = repo.addInvestmentAsset(
      asset = com.example.data.model.InvestmentAsset(
        id = "inv_bmri_trf",
        name = "Bank Mandiri",
        ticker = "BMRI",
        assetType = com.example.data.model.InvestmentAssetType.SAHAM,
        platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
        quantity = 1.0, // 1 lot = 100 lembar
        averageBuyPrice = 5000.0,
        currentPrice = 5200.0
      ),
      deductFromWalletName = null
    )

    val tx = com.example.data.model.Transaction(
      id = "tx_asset_trf_001",
      title = "Top up BMRI",
      category = "Asset",
      amount = 1_100_000.0, // 2 lot * 100 * 5500
      type = com.example.data.model.TransactionType.TRANSFER,
      accountName = "Mandiri",
      dayOfMonth = 15,
      monthIndex = 5,
      year = 2026,
      dayOfWeekName = "Jum",
      time = "10:15",
      note = "Beli rutin bulanan",
      label = "Investasi, Rutin",
      transferFee = 5_000.0,
      targetAssetId = assetId,
      targetAssetName = "Bank Mandiri"
    )

    repo.addAssetTransferTransaction(
      tx = tx,
      assetQuantity = 2.0,
      buyPricePerUnit = 5500.0,
      currentPricePerUnit = 5800.0,
      assetShareMultiplier = 100.0
    )

    // Wallet deducted: 1,100,000 + 5,000 fee = 1,105,000 -> 18,895,000
    assertEquals(18_895_000.0, repo.wallets.value.first { it.name == "Mandiri" }.balance, 0.01)

    // Transaction preserved with date, time, label, note
    val savedTx = repo.transactions.value.first { it.id == "tx_asset_trf_001" }
    assertEquals("Investasi, Rutin", savedTx.label)
    assertEquals("10:15", savedTx.time)
    assertEquals("Beli rutin bulanan", savedTx.note)

    // Asset updated: 1 + 2 = 3 lot (300 lembar), currentPrice = 5800
    val inv = repo.investmentAssets.value.first { it.id == assetId }
    assertEquals(3.0, inv.quantity, 0.0001)
    assertEquals(5800.0, inv.currentPrice, 0.01)
    // Invested: (100 * 5000 = 500k) + (200 * 5500 + 5k = 1,105k) = 1,605k / 300 = 5350
    assertEquals(5350.0, inv.averageBuyPrice, 0.01)

    // Asset menu history (investmentTrades) has this exact trade record
    val historyTrade = repo.investmentTrades.value.first { it.linkedTxId == "tx_asset_trf_001" }
    assertEquals(2.0, historyTrade.quantity, 0.0001)
    assertEquals(5500.0, historyTrade.pricePerUnit, 0.01)
    assertEquals(1_105_000.0, historyTrade.totalAmount, 0.01)
    assertEquals("Beli rutin bulanan", historyTrade.note)
  }

  @Test
  fun `investmentJournalView_rendersEditButtonsForTradeAndLegacyRecords`() {
    val asset = com.example.data.model.InvestmentAsset(
      id = "inv_edit_ui",
      name = "Telkom Indonesia",
      ticker = "TLKM",
      assetType = com.example.data.model.InvestmentAssetType.SAHAM,
      platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
      quantity = 2.0,
      averageBuyPrice = 3000.0,
      currentPrice = 3200.0
    )
    val trade = com.example.data.model.InvestmentTradeRecord(
      id = "trade_edit_1",
      assetId = asset.id,
      assetName = asset.name,
      ticker = asset.ticker,
      assetType = asset.assetType,
      tradeType = com.example.data.model.InvestmentTradeType.BUY,
      quantity = 2.0,
      pricePerUnit = 3000.0,
      totalAmount = 600_000.0,
      walletName = "BCA",
      tradeDate = 1_770_000_000_000L
    )
    val legacyAsset = com.example.data.model.AssetItem(
      id = "legacy_edit_1",
      name = "Emas Antam",
      group = "Investasi",
      assetType = "Emas",
      value = 5_000_000.0,
      platform = "Pegadaian"
    )
    val legacyRec = com.example.data.model.AssetRecord(
      id = "leg_rec_1",
      assetId = legacyAsset.id,
      tag = "Buy",
      isIncrease = true,
      amount = 5_000_000.0,
      sourceWalletName = "BCA",
      date = "10 Mei 2026",
      time = "09.30"
    )

    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          com.example.ui.screens.InvestmentJournalView(
            trades = listOf(trade),
            portfolioAssets = listOf(asset),
            isBalanceHidden = false,
            onRevertTrade = {},
            onBulkDeleteTrades = {},
            legacyAssetRecords = listOf(legacyAsset to legacyRec),
            wallets = listOf(com.example.data.model.AccountWallet(id = "w1", name = "BCA", balance = 5_000_000.0))
          )
        }
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("btn_edit_trade_trade_edit_1").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("btn_edit_legacy_record_leg_rec_1").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("btn_edit_trade_trade_edit_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("sheet_edit_investment_trade").assertIsDisplayed()
    composeTestRule.onNodeWithTag("input_edit_trade_qty").assertIsDisplayed()
    composeTestRule.onNodeWithTag("input_edit_trade_price").assertIsDisplayed()
    composeTestRule.onNodeWithTag("input_edit_trade_current_price").assertIsDisplayed()
  }

  @Test
  fun `addTransactionDialog_assetTransferModeDisplaysAssetPositionFields`() {
    val repo = com.example.data.repository.FinanceRepository()
    repo.addWallet(com.example.data.model.AccountWallet(id = "w1", name = "BCA", balance = 10_000_000.0))
    repo.addInvestmentAsset(
      asset = com.example.data.model.InvestmentAsset(
        id = "inv_ui_trf",
        name = "Bank Rakyat Indonesia",
        ticker = "BBRI",
        assetType = com.example.data.model.InvestmentAssetType.SAHAM,
        platform = com.example.data.model.InvestmentPlatform.STOCKBIT,
        quantity = 1.0,
        averageBuyPrice = 4000.0,
        currentPrice = 4200.0,
        isAutoLivePrice = false
      )
    )
    val vm = com.example.ui.viewmodel.FinanceViewModel(repo)

    composeTestRule.setContent {
      com.example.ui.theme.MyApplicationTheme {
        com.example.ui.dialogs.AddTransactionDialog(
          viewModel = vm,
          initialCategory = "Asset",
          onDismiss = {}
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("card_transfer_asset_details").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("input_transfer_asset_qty").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("input_transfer_asset_buy_price").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("input_transfer_asset_current_price").performScrollTo().assertIsDisplayed()
  }
}
