package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.AccountWallet
import com.example.data.model.AssetItem
import com.example.data.model.DebtItem
import com.example.data.model.DebtType
import com.example.data.model.InvestmentAsset
import com.example.data.model.Transaction
import com.example.data.model.TransactionType
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

data class PdfExportResult(
    val file: File,
    val uri: Uri,
    val fileName: String,
    val savedToDownloads: Boolean,
    val pageCount: Int = 1
)

data class PdfUpcomingBill(
    val dueDateLabel: String,
    val title: String,
    val category: String,
    val amount: Double,
    val isIncome: Boolean = false
)

data class PdfReportInput(
    val periodLabel: String,
    val selectedMonth: Int,
    val selectedYear: Int,
    val daysInMonth: Int,
    val walletName: String,
    val incomeTotal: Double,
    val expenseTotal: Double,
    val netCashFlow: Double,
    val savingsRate: Int,
    val netWorth: Double,
    val savingsAndAssetsTotal: Double,
    val debtsTotal: Double,
    val wallets: List<AccountWallet>,
    val assets: List<AssetItem>,
    val debts: List<DebtItem>,
    val upcomingBills: List<PdfUpcomingBill>,
    val moneyPathDone: Int,
    val moneyPathTotal: Int,
    val healthReport: FinancialHealthReport?,
    val expenseBreakdown: List<CategorySlice>,
    val incomeBreakdown: List<CategorySlice>,
    val transactions: List<Transaction>,
    val investmentAssets: List<InvestmentAsset> = emptyList()
)

object PdfReportHelper {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 32f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN * 2)
    private const val MAX_Y = PAGE_HEIGHT - 38f

    private val SLATE_900 = Color.rgb(15, 23, 42)
    private val SLATE_800 = Color.rgb(30, 41, 59)
    private val SLATE_700 = Color.rgb(51, 65, 85)
    private val SLATE_500 = Color.rgb(100, 116, 139)
    private val SLATE_400 = Color.rgb(148, 163, 184)
    private val SLATE_200 = Color.rgb(226, 232, 240)
    private val SLATE_100 = Color.rgb(241, 245, 249)
    private val SLATE_50 = Color.rgb(248, 250, 252)

    private val GREEN_600 = Color.rgb(22, 163, 74)
    private val GREEN_700 = Color.rgb(21, 128, 61)
    private val GREEN_500 = Color.rgb(16, 185, 129)
    private val GREEN_50 = Color.rgb(240, 253, 244)

    private val RED_500 = Color.rgb(239, 68, 68)
    private val RED_700 = Color.rgb(185, 28, 28)
    private val RED_50 = Color.rgb(254, 242, 242)

    private val BLUE_600 = Color.rgb(37, 99, 235)
    private val AMBER_600 = Color.rgb(217, 119, 6)
    private val AMBER_50 = Color.rgb(255, 251, 235)

    private val MONTH_NAMES_FULL = listOf(
        "", "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val MONTH_NAMES_SHORT = listOf(
        "", "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun generateAndSavePdf(
        context: Context,
        periodLabel: String,
        walletName: String,
        incomeTotal: Double,
        expenseTotal: Double,
        netCashFlow: Double,
        savingsRate: Int,
        expenseBreakdown: List<CategorySlice>,
        incomeBreakdown: List<CategorySlice>,
        transactions: List<Transaction>
    ): PdfExportResult? {
        val cal = Calendar.getInstance()
        val m = cal.get(Calendar.MONTH) + 1
        val y = cal.get(Calendar.YEAR)
        val dim = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return generateFinancialReportPdf(
            context = context,
            input = PdfReportInput(
                periodLabel = periodLabel,
                selectedMonth = m,
                selectedYear = y,
                daysInMonth = dim,
                walletName = walletName,
                incomeTotal = incomeTotal,
                expenseTotal = expenseTotal,
                netCashFlow = netCashFlow,
                savingsRate = savingsRate,
                netWorth = netCashFlow.coerceAtLeast(0.0),
                savingsAndAssetsTotal = netCashFlow.coerceAtLeast(0.0),
                debtsTotal = 0.0,
                wallets = emptyList(),
                assets = emptyList(),
                debts = emptyList(),
                upcomingBills = emptyList(),
                moneyPathDone = 0,
                moneyPathTotal = 25,
                healthReport = null,
                expenseBreakdown = expenseBreakdown,
                incomeBreakdown = incomeBreakdown,
                transactions = transactions
            )
        )
    }

    fun generateFinancialReportPdf(
        context: Context,
        input: PdfReportInput
    ): PdfExportResult? {
        var pdfDocument: PdfDocument? = null
        return try {
            pdfDocument = PdfDocument()

            val regularPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_700
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 9f
            }
            val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_900
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 9f
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
            }
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.75f
                color = SLATE_200
            }

            val genDate = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
            val reportPeriodDisplay = if (input.periodLabel.contains("Tahun") || input.periodLabel.contains("-")) {
                input.periodLabel
            } else {
                "${MONTH_NAMES_FULL.getOrElse(input.selectedMonth) { "Month" }} ${input.selectedYear}"
            }

            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            var currentPage = pdfDocument.startPage(pageInfo)
            var canvas: Canvas = currentPage.canvas
            var yPos = MARGIN

            fun drawPageFooter(pNum: Int) {
                strokePaint.color = SLATE_200
                strokePaint.strokeWidth = 0.6f
                canvas.drawLine(MARGIN, PAGE_HEIGHT - 26f, MARGIN + CONTENT_WIDTH, PAGE_HEIGHT - 26f, strokePaint)

                regularPaint.color = SLATE_400
                regularPaint.textSize = 7.5f
                regularPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(
                    "Money Tracker · Financial Report ($reportPeriodDisplay)",
                    MARGIN,
                    PAGE_HEIGHT - 14f,
                    regularPaint
                )
                regularPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("Page $pNum", MARGIN + CONTENT_WIDTH, PAGE_HEIGHT - 14f, regularPaint)
                regularPaint.textAlign = Paint.Align.LEFT
            }

            fun startNextPage(continuationLabel: String? = null) {
                drawPageFooter(pageNumber)
                pdfDocument.finishPage(currentPage)

                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                currentPage = pdfDocument.startPage(pageInfo)
                canvas = currentPage.canvas
                yPos = MARGIN

                // Subtle top running header on pages 2+
                regularPaint.color = SLATE_400
                regularPaint.textSize = 7.5f
                regularPaint.textAlign = Paint.Align.LEFT
                val topLeft = if (continuationLabel != null) {
                    "Financial Report · $reportPeriodDisplay · $continuationLabel"
                } else {
                    "Financial Report · $reportPeriodDisplay"
                }
                canvas.drawText(topLeft, MARGIN, yPos + 6f, regularPaint)
                regularPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("Money Tracker", MARGIN + CONTENT_WIDTH, yPos + 6f, regularPaint)
                regularPaint.textAlign = Paint.Align.LEFT
                yPos += 12f
                strokePaint.color = SLATE_200
                strokePaint.strokeWidth = 0.6f
                canvas.drawLine(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos, strokePaint)
                yPos += 12f
            }

            fun ensureSpace(neededHeight: Float, continuationLabel: String? = null) {
                if (yPos + neededHeight > MAX_Y) {
                    startNextPage(continuationLabel)
                }
            }

            fun drawSectionDivider() {
                yPos += 6f
                strokePaint.color = SLATE_200
                strokePaint.strokeWidth = 0.6f
                canvas.drawLine(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos, strokePaint)
                yPos += 12f
            }

            fun drawSectionTitle(title: String) {
                boldPaint.color = SLATE_500
                boldPaint.textSize = 8f
                boldPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(title, MARGIN, yPos, boldPaint)
                yPos += 12f
            }

            fun wrapLines(text: String, paint: Paint, maxWidth: Float): List<String> {
                if (text.isBlank()) return emptyList()
                val words = text.split(" ")
                val lines = mutableListOf<String>()
                var current = StringBuilder()
                for (w in words) {
                    val candidate = if (current.isEmpty()) w else "$current $w"
                    if (paint.measureText(candidate) <= maxWidth) {
                        current = StringBuilder(candidate)
                    } else {
                        if (current.isNotEmpty()) lines.add(current.toString())
                        current = StringBuilder(w)
                    }
                }
                if (current.isNotEmpty()) lines.add(current.toString())
                return lines
            }

            fun drawWrappedText(
                text: String,
                x: Float,
                maxWidth: Float,
                paint: Paint,
                lineHeight: Float = 11f
            ) {
                val lines = wrapLines(text, paint, maxWidth)
                for (line in lines) {
                    canvas.drawText(line, x, yPos, paint)
                    yPos += lineHeight
                }
            }

            // ==================== 1. HEADER ====================
            boldPaint.color = SLATE_900
            boldPaint.textSize = 20f
            boldPaint.textAlign = Paint.Align.LEFT
            canvas.drawText("Financial Report", MARGIN, yPos + 16f, boldPaint)

            regularPaint.color = SLATE_500
            regularPaint.textSize = 8.5f
            canvas.drawText(
                "Money Tracker · Personal Finance Summary" +
                    if (input.walletName != "Semua") " · ${input.walletName}" else "",
                MARGIN,
                yPos + 29f,
                regularPaint
            )

            boldPaint.color = SLATE_900
            boldPaint.textSize = 10f
            boldPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(reportPeriodDisplay, MARGIN + CONTENT_WIDTH, yPos + 13f, boldPaint)

            regularPaint.color = SLATE_500
            regularPaint.textSize = 8f
            regularPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Generated $genDate", MARGIN + CONTENT_WIDTH, yPos + 25f, regularPaint)
            regularPaint.textAlign = Paint.Align.LEFT
            boldPaint.textAlign = Paint.Align.LEFT

            yPos += 38f
            strokePaint.color = SLATE_900
            strokePaint.strokeWidth = 1f
            canvas.drawLine(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos, strokePaint)
            yPos += 14f

            // ==================== 2. TOP 5-COLUMN KPI SUMMARY ====================
            val kpiColW = CONTENT_WIDTH / 5f
            val netSign = if (input.netCashFlow >= 0) "+" else "-"
            val kpiItems = listOf(
                Triple("INCOME", CurrencyHelper.formatRupiah(input.incomeTotal), SLATE_900),
                Triple("EXPENSES", CurrencyHelper.formatRupiah(input.expenseTotal), SLATE_900),
                Triple(
                    "NET",
                    "$netSign${CurrencyHelper.formatRupiah(abs(input.netCashFlow))}",
                    if (input.netCashFlow >= 0) GREEN_700 else RED_700
                ),
                Triple("NET WORTH", CurrencyHelper.formatRupiah(input.netWorth), SLATE_900),
                Triple(
                    "DEBTS",
                    CurrencyHelper.formatRupiah(input.debtsTotal),
                    if (input.debtsTotal > 0) RED_700 else SLATE_900
                )
            )
            kpiItems.forEachIndexed { idx, (label, value, color) ->
                val x = MARGIN + idx * kpiColW
                regularPaint.color = SLATE_500
                regularPaint.textSize = 7f
                canvas.drawText(label, x, yPos, regularPaint)

                boldPaint.color = color
                boldPaint.textSize = 10f
                val clipped = clipTextToWidth(value, boldPaint, kpiColW - 6f)
                canvas.drawText(clipped, x, yPos + 13f, boldPaint)
            }
            yPos += 20f
            drawSectionDivider()

            // ==================== 3. NET WORTH & WEALTH LEVEL ====================
            ensureSpace(72f)
            drawSectionTitle("NET WORTH & WEALTH LEVEL")

            val liquidTotal = input.wallets.filterNot { it.excludeFromNetWorth }.sumOf { it.balance }
                .let { if (it > 0.0 || input.wallets.isNotEmpty()) it else input.savingsAndAssetsTotal }
            val avgMonthlyExp = input.expenseTotal.coerceAtLeast(1.0)
            val emergencyMonths = if (input.expenseTotal > 0.0) {
                (liquidTotal / avgMonthlyExp).coerceAtLeast(0.0)
            } else if (liquidTotal > 0.0) {
                12.0
            } else {
                0.0
            }
            val (wealthLevelLabel, wealthDesc) = when {
                emergencyMonths >= 12.0 -> "Lv 5 · Kebebasan" to
                    "You are at Level 5 — strong financial independence with over a year of liquid coverage."
                emergencyMonths >= 6.0 -> "Lv 4 · Stabil" to
                    "You are at Level 4 — stable financial cushion covering 6+ months of living expenses."
                emergencyMonths >= 2.0 -> "Lv 3 · Ruang bernapas" to
                    "You are at Level 3 — you have a financial cushion and breathing room. Keep building toward your next milestone."
                emergencyMonths >= 0.5 -> "Lv 2 · Fondasi awal" to
                    "You are at Level 2 — building your initial safety buffer. Aim for 3 to 6 months of expenses."
                else -> "Lv 1 · Mulai melangkah" to
                    "You are at Level 1 — focus on building positive monthly cash flow and an emergency buffer."
            }

            val nwColW = CONTENT_WIDTH / 4f
            val nwItems = listOf(
                "NET WORTH" to CurrencyHelper.formatRupiah(input.netWorth),
                "SAVINGS & ASSETS" to CurrencyHelper.formatRupiah(input.savingsAndAssetsTotal),
                "WEALTH LEVEL" to wealthLevelLabel,
                "EMERGENCY FUND" to "${String.format(Locale.US, "%.1f", emergencyMonths)} months"
            )
            nwItems.forEachIndexed { idx, (lbl, valStr) ->
                val x = MARGIN + idx * nwColW
                regularPaint.color = SLATE_500
                regularPaint.textSize = 7f
                canvas.drawText(lbl, x, yPos, regularPaint)

                boldPaint.color = SLATE_900
                boldPaint.textSize = 10f
                canvas.drawText(clipTextToWidth(valStr, boldPaint, nwColW - 8f), x, yPos + 13f, boldPaint)
            }
            yPos += 26f
            regularPaint.color = GREEN_700
            regularPaint.textSize = 7.8f
            drawWrappedText(wealthDesc, MARGIN, CONTENT_WIDTH, regularPaint, 10f)
            drawSectionDivider()

            // ==================== 4. CASH FLOW ====================
            ensureSpace(88f)
            drawSectionTitle("CASH FLOW")
            regularPaint.color = SLATE_500
            regularPaint.textSize = 8f
            canvas.drawText("Where your money came from and where it went.", MARGIN, yPos - 2f, regularPaint)
            yPos += 10f

            val maxFlow = maxOf(input.incomeTotal, input.expenseTotal, 1.0)
            val barTrackX = MARGIN + 56f
            val barMaxW = CONTENT_WIDTH - 146f

            // Income Bar
            regularPaint.color = SLATE_700
            regularPaint.textSize = 8.5f
            canvas.drawText("Income", MARGIN, yPos + 10f, regularPaint)
            val incBarW = ((input.incomeTotal / maxFlow).toFloat().coerceIn(0.02f, 1f)) * barMaxW
            fillPaint.color = GREEN_500
            canvas.drawRoundRect(RectF(barTrackX, yPos, barTrackX + incBarW, yPos + 13f), 2.5f, 2.5f, fillPaint)
            boldPaint.color = SLATE_900
            boldPaint.textSize = 8.5f
            boldPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(CurrencyHelper.formatRupiah(input.incomeTotal), MARGIN + CONTENT_WIDTH, yPos + 10f, boldPaint)
            boldPaint.textAlign = Paint.Align.LEFT
            yPos += 18f

            // Expenses Bar
            regularPaint.color = SLATE_700
            regularPaint.textSize = 8.5f
            canvas.drawText("Expenses", MARGIN, yPos + 10f, regularPaint)
            val expBarW = ((input.expenseTotal / maxFlow).toFloat().coerceIn(0.02f, 1f)) * barMaxW
            fillPaint.color = RED_500
            canvas.drawRoundRect(RectF(barTrackX, yPos, barTrackX + expBarW, yPos + 13f), 2.5f, 2.5f, fillPaint)
            boldPaint.color = SLATE_900
            boldPaint.textSize = 8.5f
            boldPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(CurrencyHelper.formatRupiah(input.expenseTotal), MARGIN + CONTENT_WIDTH, yPos + 10f, boldPaint)
            boldPaint.textAlign = Paint.Align.LEFT
            yPos += 22f

            val avgDailySpend = if (input.daysInMonth > 0) input.expenseTotal / input.daysInMonth.toDouble() else 0.0
            regularPaint.color = SLATE_500
            regularPaint.textSize = 8f
            val cashFlowNote = "Net balance of $netSign${CurrencyHelper.formatRupiah(abs(input.netCashFlow))} (${if (input.savingsRate >= 0) "+" else ""}${input.savingsRate}% savings rate). Avg daily spending: ${CurrencyHelper.formatRupiah(avgDailySpend)}."
            drawWrappedText(cashFlowNote, MARGIN, CONTENT_WIDTH, regularPaint, 10f)
            drawSectionDivider()

            // ==================== 5. FINANCIAL HEALTH ====================
            ensureSpace(64f)
            drawSectionTitle("FINANCIAL HEALTH")

            val healthScore = input.healthReport?.score ?: when {
                input.savingsRate >= 25 -> 85
                input.savingsRate >= 10 -> 70
                input.incomeTotal > 0 -> 55
                else -> 40
            }
            val healthColor = when {
                healthScore >= 75 -> GREEN_500
                healthScore >= 50 -> AMBER_600
                else -> RED_500
            }
            val healthStatus = input.healthReport?.statusLabel ?: if (healthScore >= 75) "Sangat Baik" else "Cukup"

            boldPaint.color = SLATE_900
            boldPaint.textSize = 22f
            canvas.drawText("$healthScore", MARGIN, yPos + 18f, boldPaint)

            val hBarX = MARGIN + 38f
            val hBarW = CONTENT_WIDTH - 38f
            fillPaint.color = SLATE_100
            canvas.drawRoundRect(RectF(hBarX, yPos + 4f, hBarX + hBarW, yPos + 11f), 3.5f, 3.5f, fillPaint)
            fillPaint.color = healthColor
            val hFillW = (healthScore / 100f).coerceIn(0.03f, 1f) * hBarW
            canvas.drawRoundRect(RectF(hBarX, yPos + 4f, hBarX + hFillW, yPos + 11f), 3.5f, 3.5f, fillPaint)

            // Pillar legend dots under the bar
            val trackedDaysSet = input.transactions.map { it.dayOfMonth }.toSet()
            val legendY = yPos + 24f
            val pillarDots = listOf(
                Triple("Savings ${input.savingsRate}%", if (input.savingsRate >= 20) GREEN_600 else AMBER_600, 0f),
                Triple("Tracked ${trackedDaysSet.size}d", if (trackedDaysSet.size >= 7) GREEN_600 else AMBER_600, 95f),
                Triple("Debts ${CurrencyHelper.formatCompactRupiah(input.debtsTotal)}", if (input.debtsTotal <= 0) GREEN_600 else RED_700, 185f),
                Triple("Status: $healthStatus", healthColor, 295f)
            )
            pillarDots.forEach { (text, dotColor, offset) ->
                val dx = hBarX + offset
                fillPaint.color = dotColor
                canvas.drawCircle(dx + 3f, legendY - 2.5f, 2.5f, fillPaint)
                regularPaint.color = SLATE_500
                regularPaint.textSize = 7.5f
                canvas.drawText(text, dx + 8f, legendY, regularPaint)
            }
            yPos += 32f
            drawSectionDivider()

            // ==================== 6. EXPENSE BREAKDOWN ====================
            ensureSpace(56f)
            drawSectionTitle("EXPENSE BREAKDOWN")
            drawCategoryBreakdownTable(
                canvas = canvas,
                slices = input.expenseBreakdown,
                totalAmount = input.expenseTotal,
                colLabel = "Category",
                emptyLabel = "No expense transactions recorded in this period.",
                defaultBarColor = RED_500,
                startY = yPos,
                regularPaint = regularPaint,
                boldPaint = boldPaint,
                fillPaint = fillPaint,
                strokePaint = strokePaint,
                ensureSpace = { needed -> ensureSpace(needed, "Expense Breakdown") },
                getCurrentCanvas = { canvas },
                getYPos = { yPos },
                setYPos = { yPos = it }
            )
            drawSectionDivider()

            // ==================== 7. INCOME SOURCES ====================
            ensureSpace(56f)
            drawSectionTitle("INCOME SOURCES")
            drawCategoryBreakdownTable(
                canvas = canvas,
                slices = input.incomeBreakdown,
                totalAmount = input.incomeTotal,
                colLabel = "Source",
                emptyLabel = "No income transactions recorded in this period.",
                defaultBarColor = GREEN_500,
                startY = yPos,
                regularPaint = regularPaint,
                boldPaint = boldPaint,
                fillPaint = fillPaint,
                strokePaint = strokePaint,
                ensureSpace = { needed -> ensureSpace(needed, "Income Sources") },
                getCurrentCanvas = { canvas },
                getYPos = { yPos },
                setYPos = { yPos = it }
            )
            drawSectionDivider()

            // ==================== 8. BALANCE SHEET ====================
            ensureSpace(72f)
            drawSectionTitle("BALANCE SHEET")

            // 8a. Accounts
            boldPaint.color = SLATE_800
            boldPaint.textSize = 8.5f
            canvas.drawText("Accounts", MARGIN, yPos, boldPaint)
            yPos += 10f

            regularPaint.color = SLATE_500
            regularPaint.textSize = 7.5f
            canvas.drawText("Account", MARGIN, yPos, regularPaint)
            canvas.drawText("Type", MARGIN + 260f, yPos, regularPaint)
            regularPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Balance", MARGIN + CONTENT_WIDTH, yPos, regularPaint)
            regularPaint.textAlign = Paint.Align.LEFT
            yPos += 5f
            strokePaint.color = SLATE_200
            canvas.drawLine(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos, strokePaint)
            yPos += 11f

            if (input.wallets.isEmpty()) {
                regularPaint.color = SLATE_400
                regularPaint.textSize = 8f
                canvas.drawText("No accounts configured.", MARGIN, yPos, regularPaint)
                yPos += 13f
            } else {
                input.wallets.forEach { w ->
                    ensureSpace(15f, "Balance Sheet")
                    regularPaint.color = SLATE_800
                    regularPaint.textSize = 8.2f
                    canvas.drawText(clipTextToWidth(w.name, regularPaint, 240f), MARGIN, yPos, regularPaint)
                    regularPaint.color = SLATE_500
                    canvas.drawText(w.bankType, MARGIN + 260f, yPos, regularPaint)
                    boldPaint.color = SLATE_900
                    boldPaint.textSize = 8.2f
                    boldPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(CurrencyHelper.formatRupiah(w.balance), MARGIN + CONTENT_WIDTH, yPos, boldPaint)
                    boldPaint.textAlign = Paint.Align.LEFT
                    yPos += 13f
                }
            }
            yPos += 6f

            // 8b. Assets
            ensureSpace(36f, "Balance Sheet")
            boldPaint.color = SLATE_800
            boldPaint.textSize = 8.5f
            canvas.drawText("Assets", MARGIN, yPos, boldPaint)
            yPos += 10f

            regularPaint.color = SLATE_500
            regularPaint.textSize = 7.5f
            canvas.drawText("Asset", MARGIN, yPos, regularPaint)
            canvas.drawText("Class", MARGIN + 260f, yPos, regularPaint)
            regularPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Value", MARGIN + CONTENT_WIDTH, yPos, regularPaint)
            regularPaint.textAlign = Paint.Align.LEFT
            yPos += 5f
            canvas.drawLine(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos, strokePaint)
            yPos += 11f

            if (input.assets.isEmpty() && input.investmentAssets.isEmpty()) {
                regularPaint.color = SLATE_400
                regularPaint.textSize = 8f
                canvas.drawText("No assets recorded.", MARGIN, yPos, regularPaint)
                yPos += 13f
            } else {
                input.investmentAssets.forEach { inv ->
                    ensureSpace(15f, "Balance Sheet")
                    val label = if (inv.cleanTicker.isNotBlank()) "${inv.name} (${inv.cleanTicker})" else inv.name
                    val classLabel = "${inv.assetType.displayName} • ${inv.effectivePlatformName}"
                    regularPaint.color = SLATE_800
                    regularPaint.textSize = 8.2f
                    canvas.drawText(clipTextToWidth(label, regularPaint, 240f), MARGIN, yPos, regularPaint)
                    regularPaint.color = SLATE_500
                    canvas.drawText(clipTextToWidth(classLabel, regularPaint, 130f), MARGIN + 260f, yPos, regularPaint)
                    boldPaint.color = SLATE_900
                    boldPaint.textSize = 8.2f
                    boldPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(CurrencyHelper.formatRupiah(inv.currentValue), MARGIN + CONTENT_WIDTH, yPos, boldPaint)
                    boldPaint.textAlign = Paint.Align.LEFT
                    yPos += 13f
                }
                input.assets.forEach { a ->
                    ensureSpace(15f, "Balance Sheet")
                    regularPaint.color = SLATE_800
                    regularPaint.textSize = 8.2f
                    canvas.drawText(clipTextToWidth(a.name, regularPaint, 240f), MARGIN, yPos, regularPaint)
                    regularPaint.color = SLATE_500
                    canvas.drawText(a.assetType, MARGIN + 260f, yPos, regularPaint)
                    boldPaint.color = SLATE_900
                    boldPaint.textSize = 8.2f
                    boldPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(CurrencyHelper.formatRupiah(a.realValue), MARGIN + CONTENT_WIDTH, yPos, boldPaint)
                    boldPaint.textAlign = Paint.Align.LEFT
                    yPos += 13f
                }
            }
            yPos += 6f

            // 8c. Debts
            ensureSpace(36f, "Balance Sheet")
            boldPaint.color = SLATE_800
            boldPaint.textSize = 8.5f
            canvas.drawText("Debts", MARGIN, yPos, boldPaint)
            yPos += 10f

            regularPaint.color = SLATE_500
            regularPaint.textSize = 7.5f
            canvas.drawText("Debt", MARGIN, yPos, regularPaint)
            canvas.drawText("Direction", MARGIN + 170f, yPos, regularPaint)
            regularPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Remaining", MARGIN + 320f, yPos, regularPaint)
            canvas.drawText("Monthly", MARGIN + 425f, yPos, regularPaint)
            canvas.drawText("Next Due", MARGIN + CONTENT_WIDTH, yPos, regularPaint)
            regularPaint.textAlign = Paint.Align.LEFT
            yPos += 5f
            canvas.drawLine(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos, strokePaint)
            yPos += 11f

            if (input.debts.isEmpty()) {
                regularPaint.color = SLATE_400
                regularPaint.textSize = 8f
                canvas.drawText("No active debts recorded.", MARGIN, yPos, regularPaint)
                yPos += 13f
            } else {
                input.debts.forEach { d ->
                    ensureSpace(15f, "Balance Sheet")
                    regularPaint.color = SLATE_800
                    regularPaint.textSize = 8.2f
                    canvas.drawText(clipTextToWidth(d.name, regularPaint, 160f), MARGIN, yPos, regularPaint)
                    regularPaint.color = SLATE_500
                    canvas.drawText(if (d.type == DebtType.BORROWED) "Owed" else "Lent", MARGIN + 170f, yPos, regularPaint)

                    boldPaint.color = if (d.remainingAmount > 0 && d.type == DebtType.BORROWED) RED_700 else SLATE_900
                    boldPaint.textSize = 8.2f
                    boldPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(CurrencyHelper.formatRupiah(d.remainingAmount), MARGIN + 320f, yPos, boldPaint)

                    regularPaint.color = SLATE_700
                    regularPaint.textAlign = Paint.Align.RIGHT
                    val monthlyTxt = if (d.monthlyPayment > 0) CurrencyHelper.formatRupiah(d.monthlyPayment) else "-"
                    canvas.drawText(monthlyTxt, MARGIN + 425f, yPos, regularPaint)
                    canvas.drawText(d.dueDate.ifBlank { "-" }, MARGIN + CONTENT_WIDTH, yPos, regularPaint)
                    regularPaint.textAlign = Paint.Align.LEFT
                    boldPaint.textAlign = Paint.Align.LEFT
                    yPos += 13f
                }
            }
            drawSectionDivider()

            // ==================== 9. UPCOMING BILLS · NEXT 30 DAYS ====================
            ensureSpace(58f)
            drawSectionTitle("UPCOMING BILLS · NEXT 30 DAYS")
            regularPaint.color = SLATE_500
            regularPaint.textSize = 7.5f
            canvas.drawText("Due", MARGIN, yPos, regularPaint)
            canvas.drawText("Bill", MARGIN + 90f, yPos, regularPaint)
            canvas.drawText("Category", MARGIN + 320f, yPos, regularPaint)
            regularPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Amount", MARGIN + CONTENT_WIDTH, yPos, regularPaint)
            regularPaint.textAlign = Paint.Align.LEFT
            yPos += 5f
            canvas.drawLine(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos, strokePaint)
            yPos += 11f

            val billsTotal = input.upcomingBills.sumOf { it.amount }
            if (input.upcomingBills.isEmpty()) {
                regularPaint.color = SLATE_400
                regularPaint.textSize = 8f
                canvas.drawText("No upcoming bills in the next 30 days.", MARGIN, yPos, regularPaint)
                yPos += 13f
            } else {
                input.upcomingBills.take(8).forEach { bill ->
                    ensureSpace(15f, "Upcoming Bills")
                    regularPaint.color = SLATE_500
                    regularPaint.textSize = 8.2f
                    canvas.drawText(bill.dueDateLabel, MARGIN, yPos, regularPaint)
                    regularPaint.color = SLATE_800
                    canvas.drawText(clipTextToWidth(bill.title, regularPaint, 220f), MARGIN + 90f, yPos, regularPaint)
                    regularPaint.color = SLATE_500
                    canvas.drawText(clipTextToWidth(bill.category, regularPaint, 110f), MARGIN + 320f, yPos, regularPaint)
                    boldPaint.color = SLATE_900
                    boldPaint.textSize = 8.2f
                    boldPaint.textAlign = Paint.Align.RIGHT
                    canvas.drawText(CurrencyHelper.formatRupiah(bill.amount), MARGIN + CONTENT_WIDTH, yPos, boldPaint)
                    boldPaint.textAlign = Paint.Align.LEFT
                    yPos += 13f
                }
                regularPaint.color = SLATE_500
                regularPaint.textSize = 7.8f
                canvas.drawText(
                    "${input.upcomingBills.size} payments · ${CurrencyHelper.formatRupiah(billsTotal)} total · 30-day window",
                    MARGIN,
                    yPos + 2f,
                    regularPaint
                )
                yPos += 12f
            }
            drawSectionDivider()

            // ==================== 10. MONEY PATH ====================
            ensureSpace(46f)
            drawSectionTitle("MONEY PATH")
            val mpPct = if (input.moneyPathTotal > 0) {
                ((input.moneyPathDone.toFloat() / input.moneyPathTotal.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
            } else 0
            boldPaint.color = SLATE_900
            boldPaint.textSize = 9.5f
            canvas.drawText("${input.moneyPathDone} of ${input.moneyPathTotal} steps done", MARGIN, yPos, boldPaint)
            regularPaint.color = SLATE_500
            regularPaint.textSize = 8.5f
            regularPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("$mpPct%", MARGIN + CONTENT_WIDTH, yPos, regularPaint)
            regularPaint.textAlign = Paint.Align.LEFT
            yPos += 6f

            fillPaint.color = SLATE_100
            canvas.drawRoundRect(RectF(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + 6f), 3f, 3f, fillPaint)
            fillPaint.color = SLATE_800
            val mpW = (mpPct / 100f).coerceIn(0.02f, 1f) * CONTENT_WIDTH
            canvas.drawRoundRect(RectF(MARGIN, yPos, MARGIN + mpW, yPos + 6f), 3f, 3f, fillPaint)
            yPos += 14f
            drawSectionDivider()

            // ==================== 11. SPENDING BY DAY OF WEEK ====================
            ensureSpace(145f)
            drawSectionTitle("SPENDING BY DAY OF WEEK")
            regularPaint.color = SLATE_500
            regularPaint.textSize = 8f
            canvas.drawText("Total spent per weekday for the period.", MARGIN, yPos - 2f, regularPaint)
            yPos += 9f

            val dowTotals = DoubleArray(7) { 0.0 }
            val tempCal = Calendar.getInstance()
            input.transactions.filter { it.type == TransactionType.EXPENSE }.forEach { tx ->
                tempCal.set(tx.year, (tx.monthIndex - 1).coerceIn(0, 11), tx.dayOfMonth)
                val dow = tempCal.get(Calendar.DAY_OF_WEEK)
                val idx = if (dow == Calendar.SUNDAY) 6 else dow - 2
                if (idx in 0..6) dowTotals[idx] += tx.amount
            }
            val dowShort = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
            val dowFull = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            val dowMax = dowTotals.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
            val dowPeakIdx = dowTotals.indices.maxByOrNull { dowTotals[it] } ?: 0
            val dowBarStartX = MARGIN + 26f
            val dowBarMaxW = CONTENT_WIDTH - 115f

            dowTotals.forEachIndexed { idx, amt ->
                regularPaint.color = if (idx == dowPeakIdx && amt > 0) RED_700 else SLATE_700
                regularPaint.textSize = 8f
                canvas.drawText(dowShort[idx], MARGIN, yPos + 8f, regularPaint)

                fillPaint.color = SLATE_100
                canvas.drawRoundRect(RectF(dowBarStartX, yPos + 1f, dowBarStartX + dowBarMaxW, yPos + 10f), 2f, 2f, fillPaint)
                if (amt > 0) {
                    val bw = ((amt / dowMax).toFloat().coerceIn(0.02f, 1f)) * dowBarMaxW
                    fillPaint.color = if (idx == dowPeakIdx) RED_500 else SLATE_800
                    canvas.drawRoundRect(RectF(dowBarStartX, yPos + 1f, dowBarStartX + bw, yPos + 10f), 2f, 2f, fillPaint)
                }

                boldPaint.color = if (idx == dowPeakIdx && amt > 0) RED_700 else SLATE_900
                boldPaint.textSize = 8f
                boldPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(CurrencyHelper.formatRupiah(amt), MARGIN + CONTENT_WIDTH, yPos + 8f, boldPaint)
                boldPaint.textAlign = Paint.Align.LEFT
                yPos += 14f
            }

            val dowTotalSum = dowTotals.sum()
            val dowAvg = dowTotalSum / 7.0
            val weekdayAvg = dowTotals.take(5).sum() / 5.0
            val weekendAvg = dowTotals.drop(5).sum() / 2.0
            yPos += 2f
            regularPaint.color = SLATE_500
            regularPaint.textSize = 7.8f
            canvas.drawText(
                "Peak day: ${dowFull[dowPeakIdx]} · Average: ${CurrencyHelper.formatRupiah(dowAvg)} · Weekend: ${CurrencyHelper.formatRupiah(weekendAvg)} vs. Weekday: ${CurrencyHelper.formatRupiah(weekdayAvg)}",
                MARGIN,
                yPos,
                regularPaint
            )
            yPos += 8f
            drawSectionDivider()

            // ==================== 12. DAILY ACTIVITY ====================
            ensureSpace(155f)
            drawSectionTitle("DAILY ACTIVITY")

            val calHeaders = listOf("M", "T", "W", "T", "F", "S", "S")
            val cellGap = 4f
            val cellW = (CONTENT_WIDTH - cellGap * 6) / 7f
            val cellH = 20f

            calHeaders.forEachIndexed { c, h ->
                regularPaint.color = SLATE_500
                regularPaint.textSize = 7.5f
                regularPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(h, MARGIN + c * (cellW + cellGap) + cellW / 2f, yPos, regularPaint)
            }
            regularPaint.textAlign = Paint.Align.LEFT
            yPos += 6f

            val firstDayCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, input.selectedYear)
                set(Calendar.MONTH, (input.selectedMonth - 1).coerceIn(0, 11))
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val firstDow = firstDayCal.get(Calendar.DAY_OF_WEEK)
            val startOffset = if (firstDow == Calendar.SUNDAY) 6 else firstDow - 2
            val totalCells = startOffset + input.daysInMonth
            val totalRows = (totalCells + 6) / 7

            for (row in 0 until totalRows) {
                ensureSpace(cellH + 4f, "Daily Activity")
                for (col in 0 until 7) {
                    val cellIdx = row * 7 + col
                    val dayNum = cellIdx - startOffset + 1
                    val cx = MARGIN + col * (cellW + cellGap)
                    if (dayNum in 1..input.daysInMonth) {
                        val isTracked = dayNum in trackedDaysSet
                        fillPaint.color = if (isTracked) SLATE_900 else SLATE_100
                        canvas.drawRoundRect(RectF(cx, yPos, cx + cellW, yPos + cellH), 3f, 3f, fillPaint)

                        val numPaint = if (isTracked) boldPaint else regularPaint
                        numPaint.color = if (isTracked) Color.WHITE else SLATE_700
                        numPaint.textSize = 8f
                        numPaint.textAlign = Paint.Align.CENTER
                        canvas.drawText("$dayNum", cx + cellW / 2f, yPos + 13f, numPaint)
                        numPaint.textAlign = Paint.Align.LEFT
                    }
                }
                yPos += cellH + 4f
            }
            drawSectionDivider()

            // ==================== 13. TRACKING ====================
            ensureSpace(48f)
            drawSectionTitle("TRACKING")

            val bestStreak = FinancialHealthHelper.calculateConsecutiveStreak(trackedDaysSet)
            val currentStreak = calculateTailStreak(trackedDaysSet)
            val trackColW = CONTENT_WIDTH / 4f
            val trackingItems = listOf(
                "DAYS TRACKED" to "${trackedDaysSet.size} / ${input.daysInMonth}",
                "BEST STREAK" to "$bestStreak days",
                "CURRENT STREAK" to "$currentStreak days",
                "ENTRIES" to "${input.transactions.size}"
            )
            trackingItems.forEachIndexed { idx, (lbl, valStr) ->
                val x = MARGIN + idx * trackColW
                regularPaint.color = SLATE_500
                regularPaint.textSize = 7f
                canvas.drawText(lbl, x, yPos, regularPaint)
                boldPaint.color = SLATE_900
                boldPaint.textSize = 11f
                canvas.drawText(valStr, x, yPos + 14f, boldPaint)
            }
            yPos += 22f
            drawSectionDivider()

            // ==================== 14. INSIGHTS ====================
            ensureSpace(64f)
            drawSectionTitle("INSIGHTS")

            val insights = buildInsightsList(input, trackedDaysSet)
            insights.forEach { (accentColor, title, badge, body) ->
                val bodyLines = wrapLines(body, regularPaint.apply { textSize = 8f }, CONTENT_WIDTH - 24f)
                val boxH = 26f + (bodyLines.size * 10.5f)
                ensureSpace(boxH + 8f, "Insights")

                fillPaint.color = SLATE_50
                val boxRect = RectF(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + boxH)
                canvas.drawRoundRect(boxRect, 5f, 5f, fillPaint)
                strokePaint.color = SLATE_200
                canvas.drawRoundRect(boxRect, 5f, 5f, strokePaint)

                // Colored indicator dot
                fillPaint.color = accentColor
                canvas.drawCircle(MARGIN + 11f, yPos + 12.5f, 3f, fillPaint)

                boldPaint.color = SLATE_900
                boldPaint.textSize = 8.8f
                canvas.drawText(title, MARGIN + 19f, yPos + 15f, boldPaint)

                boldPaint.color = accentColor
                boldPaint.textSize = 8f
                boldPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(badge, MARGIN + CONTENT_WIDTH - 10f, yPos + 15f, boldPaint)
                boldPaint.textAlign = Paint.Align.LEFT

                var ty = yPos + 27f
                regularPaint.color = SLATE_700
                regularPaint.textSize = 8f
                bodyLines.forEach { line ->
                    canvas.drawText(line, MARGIN + 12f, ty, regularPaint)
                    ty += 10.5f
                }

                yPos += boxH + 6f
            }
            drawSectionDivider()

            // ==================== 15. PLANNER NOTES ====================
            ensureSpace(58f)
            drawSectionTitle("PLANNER NOTES")
            val plannerNotes = buildPlannerNotes(input, trackedDaysSet, emergencyMonths, billsTotal)
            plannerNotes.forEach { note ->
                regularPaint.color = SLATE_700
                regularPaint.textSize = 8.2f
                val lines = wrapLines("• $note", regularPaint, CONTENT_WIDTH - 6f)
                ensureSpace(lines.size * 11f + 4f, "Planner Notes")
                lines.forEach { line ->
                    canvas.drawText(line, MARGIN + 2f, yPos, regularPaint)
                    yPos += 11f
                }
                yPos += 1.5f
            }
            drawSectionDivider()

            // ==================== 16. TRANSACTIONS ====================
            ensureSpace(52f)
            drawSectionTitle("TRANSACTIONS")

            fun drawTxTableHeader() {
                fillPaint.color = SLATE_100
                canvas.drawRect(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos + 16f, fillPaint)
                boldPaint.color = SLATE_500
                boldPaint.textSize = 7.5f
                canvas.drawText("Date", MARGIN + 4f, yPos + 11f, boldPaint)
                canvas.drawText("Category", MARGIN + 52f, yPos + 11f, boldPaint)
                canvas.drawText("Account", MARGIN + 185f, yPos + 11f, boldPaint)
                canvas.drawText("Note", MARGIN + 280f, yPos + 11f, boldPaint)
                boldPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("Amount", MARGIN + CONTENT_WIDTH - 4f, yPos + 11f, boldPaint)
                boldPaint.textAlign = Paint.Align.LEFT
                yPos += 19f
            }

            drawTxTableHeader()

            val sortedTx = input.transactions.sortedWith(
                compareBy<Transaction> { it.year }
                    .thenBy { it.monthIndex }
                    .thenBy { it.dayOfMonth }
                    .thenBy { TransactionMathHelper.parseTimeToSeconds(it.time) }
            )

            if (sortedTx.isEmpty()) {
                regularPaint.color = SLATE_400
                regularPaint.textSize = 8.2f
                canvas.drawText("No transactions recorded in this period.", MARGIN + 4f, yPos + 8f, regularPaint)
                yPos += 18f
            } else {
                val txRowH = 15f
                sortedTx.forEachIndexed { idx, tx ->
                    if (yPos + txRowH > MAX_Y) {
                        startNextPage("Transactions")
                        drawTxTableHeader()
                    }
                    if (idx % 2 == 1) {
                        fillPaint.color = SLATE_50
                        canvas.drawRect(MARGIN, yPos - 2f, MARGIN + CONTENT_WIDTH, yPos + txRowH - 2f, fillPaint)
                    }

                    regularPaint.textSize = 8f
                    regularPaint.color = SLATE_500
                    val mShort = MONTH_NAMES_SHORT.getOrElse(tx.monthIndex) { "" }
                    canvas.drawText("${tx.dayOfMonth} $mShort", MARGIN + 4f, yPos + 9f, regularPaint)

                    regularPaint.color = SLATE_800
                    val catDisplay = if (tx.subcategory.isNotBlank()) "${tx.category} · ${tx.subcategory}" else tx.category
                    canvas.drawText(clipTextToWidth(catDisplay, regularPaint, 126f), MARGIN + 52f, yPos + 9f, regularPaint)

                    regularPaint.color = SLATE_500
                    val accDisplay = if (tx.type == TransactionType.TRANSFER && tx.toAccountName.isNotBlank()) {
                        "${tx.accountName} → ${tx.toAccountName}"
                    } else {
                        tx.accountName
                    }
                    canvas.drawText(clipTextToWidth(accDisplay, regularPaint, 88f), MARGIN + 185f, yPos + 9f, regularPaint)

                    regularPaint.color = SLATE_700
                    val noteDisplay = tx.note.ifBlank { tx.title }
                    canvas.drawText(clipTextToWidth(noteDisplay, regularPaint, 145f), MARGIN + 280f, yPos + 9f, regularPaint)

                    boldPaint.textSize = 8f
                    boldPaint.textAlign = Paint.Align.RIGHT
                    boldPaint.color = when (tx.type) {
                        TransactionType.INCOME -> GREEN_700
                        TransactionType.EXPENSE -> RED_700
                        TransactionType.TRANSFER -> BLUE_600
                    }
                    val prefix = when (tx.type) {
                        TransactionType.INCOME -> "+"
                        TransactionType.EXPENSE -> "-"
                        TransactionType.TRANSFER -> ""
                    }
                    canvas.drawText(
                        "$prefix${CurrencyHelper.formatRupiah(tx.amount)}",
                        MARGIN + CONTENT_WIDTH - 4f,
                        yPos + 9f,
                        boldPaint
                    )
                    boldPaint.textAlign = Paint.Align.LEFT

                    yPos += txRowH
                }
            }

            // Final summary disclaimer paragraph
            yPos += 12f
            ensureSpace(32f, "Summary")
            strokePaint.color = SLATE_200
            canvas.drawLine(MARGIN, yPos, MARGIN + CONTENT_WIDTH, yPos, strokePaint)
            yPos += 10f
            regularPaint.color = SLATE_400
            regularPaint.textSize = 7.5f
            val footerNote = "${input.transactions.size} transactions · Income ${CurrencyHelper.formatRupiah(input.incomeTotal)} · Expenses ${CurrencyHelper.formatRupiah(input.expenseTotal)} · Net $netSign${CurrencyHelper.formatRupiah(abs(input.netCashFlow))}. Based on active transaction entries in the selected currency; transfers between accounts are excluded from totals."
            drawWrappedText(footerNote, MARGIN, CONTENT_WIDTH, regularPaint, 9.5f)

            drawPageFooter(pageNumber)
            pdfDocument.finishPage(currentPage)

            val cleanPeriod = input.periodLabel.replace("[^a-zA-Z0-9]".toRegex(), "_")
            val timestamp = System.currentTimeMillis() % 100000
            val fileName = "Financial_Report_${cleanPeriod}_$timestamp.pdf"

            val documentsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.cacheDir
            if (!documentsDir.exists()) documentsDir.mkdirs()
            val file = File(documentsDir, fileName)

            try {
                FileOutputStream(file).use { out ->
                    pdfDocument.writeTo(out)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                pdfDocument.close()
                return null
            } finally {
                pdfDocument.close()
            }

            var savedToDownloads = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                try {
                    val resolver = context.contentResolver
                    val contentValues = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/MoneyTracker")
                    }
                    val downloadUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    if (downloadUri != null) {
                        resolver.openOutputStream(downloadUri)?.use { out ->
                            file.inputStream().use { inputStream ->
                                inputStream.copyTo(out)
                            }
                        }
                        savedToDownloads = true
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            val contentUri = try {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            } catch (e: Exception) {
                Uri.fromFile(file)
            }

            PdfExportResult(
                file = file,
                uri = contentUri,
                fileName = fileName,
                savedToDownloads = savedToDownloads,
                pageCount = pageNumber
            )
        } catch (t: Throwable) {
            t.printStackTrace()
            try {
                pdfDocument?.close()
            } catch (_: Exception) {
            }
            null
        }
    }

    private fun drawCategoryBreakdownTable(
        canvas: Canvas,
        slices: List<CategorySlice>,
        totalAmount: Double,
        colLabel: String,
        emptyLabel: String,
        defaultBarColor: Int,
        startY: Float,
        regularPaint: Paint,
        boldPaint: Paint,
        fillPaint: Paint,
        strokePaint: Paint,
        ensureSpace: (Float) -> Unit,
        getCurrentCanvas: () -> Canvas,
        getYPos: () -> Float,
        setYPos: (Float) -> Unit
    ) {
        var y = startY
        var activeCanvas = canvas

        regularPaint.color = SLATE_500
        regularPaint.textSize = 7.5f
        activeCanvas.drawText("#", MARGIN, y, regularPaint)
        activeCanvas.drawText(colLabel, MARGIN + 20f, y, regularPaint)
        regularPaint.textAlign = Paint.Align.RIGHT
        activeCanvas.drawText("Amount", MARGIN + 345f, y, regularPaint)
        activeCanvas.drawText("Share", MARGIN + 405f, y, regularPaint)
        regularPaint.textAlign = Paint.Align.LEFT
        y += 5f
        strokePaint.color = SLATE_200
        activeCanvas.drawLine(MARGIN, y, MARGIN + CONTENT_WIDTH, y, strokePaint)
        y += 11f
        setYPos(y)

        if (slices.isEmpty()) {
            regularPaint.color = SLATE_400
            regularPaint.textSize = 8f
            activeCanvas.drawText(emptyLabel, MARGIN, y, regularPaint)
            setYPos(y + 12f)
            return
        }

        val barStartX = MARGIN + 415f
        val barMaxW = CONTENT_WIDTH - 415f

        slices.forEachIndexed { idx, slice ->
            ensureSpace(15f)
            activeCanvas = getCurrentCanvas()
            y = getYPos()

            regularPaint.color = SLATE_400
            regularPaint.textSize = 8f
            activeCanvas.drawText("${idx + 1}", MARGIN, y, regularPaint)

            regularPaint.color = SLATE_800
            activeCanvas.drawText(clipTextToWidth(slice.category, regularPaint, 230f), MARGIN + 20f, y, regularPaint)

            regularPaint.color = SLATE_900
            regularPaint.textAlign = Paint.Align.RIGHT
            activeCanvas.drawText(CurrencyHelper.formatRupiah(slice.amount), MARGIN + 345f, y, regularPaint)

            regularPaint.color = SLATE_500
            val pctStr = String.format(Locale.US, "%.1f%%", slice.percentage)
            activeCanvas.drawText(pctStr, MARGIN + 405f, y, regularPaint)
            regularPaint.textAlign = Paint.Align.LEFT

            val sliceColorInt = android.graphics.Color.argb(
                255,
                (slice.color.red * 255).toInt(),
                (slice.color.green * 255).toInt(),
                (slice.color.blue * 255).toInt()
            )
            fillPaint.color = SLATE_100
            activeCanvas.drawRoundRect(RectF(barStartX, y - 6f, barStartX + barMaxW, y - 1f), 2f, 2f, fillPaint)
            fillPaint.color = if (sliceColorInt != 0) sliceColorInt else defaultBarColor
            val bw = (slice.percentage / 100f).coerceIn(0.02f, 1f) * barMaxW
            activeCanvas.drawRoundRect(RectF(barStartX, y - 6f, barStartX + bw, y - 1f), 2f, 2f, fillPaint)

            y += 14f
            setYPos(y)
        }

        ensureSpace(18f)
        activeCanvas = getCurrentCanvas()
        y = getYPos()
        strokePaint.color = SLATE_200
        activeCanvas.drawLine(MARGIN, y - 6f, MARGIN + CONTENT_WIDTH, y - 6f, strokePaint)
        boldPaint.color = SLATE_900
        boldPaint.textSize = 8.2f
        activeCanvas.drawText("Total", MARGIN + 20f, y + 4f, boldPaint)
        boldPaint.textAlign = Paint.Align.RIGHT
        activeCanvas.drawText(CurrencyHelper.formatRupiah(totalAmount), MARGIN + 345f, y + 4f, boldPaint)
        activeCanvas.drawText("100%", MARGIN + 405f, y + 4f, boldPaint)
        boldPaint.textAlign = Paint.Align.LEFT
        setYPos(y + 12f)
    }

    private fun calculateTailStreak(trackedDays: Set<Int>): Int {
        if (trackedDays.isEmpty()) return 0
        val sorted = trackedDays.sorted()
        var streak = 1
        for (i in sorted.lastIndex downTo 1) {
            if (sorted[i] == sorted[i - 1] + 1) streak++ else break
        }
        return streak
    }

    private data class InsightEntry(
        val accentColor: Int,
        val title: String,
        val badge: String,
        val body: String
    )

    private fun buildInsightsList(
        input: PdfReportInput,
        trackedDaysSet: Set<Int>
    ): List<InsightEntry> {
        val list = mutableListOf<InsightEntry>()

        val srPct = if (input.incomeTotal > 0.0) ((input.netCashFlow / input.incomeTotal) * 100.0) else 0.0
        when {
            input.incomeTotal > 0.0 && srPct >= 20.0 -> list.add(
                InsightEntry(
                    GREEN_600,
                    "Strong Savings Rate",
                    String.format(Locale.US, "%.1f%%", srPct),
                    "You're saving ${CurrencyHelper.formatRupiah(input.netCashFlow)} — well above the recommended 20% benchmark. This surplus strengthens your financial buffer and supports long-term goals."
                )
            )
            input.incomeTotal > 0.0 && srPct > 0.0 -> list.add(
                InsightEntry(
                    AMBER_600,
                    "Moderate Savings Buffer",
                    String.format(Locale.US, "%.1f%%", srPct),
                    "Your net surplus is ${CurrencyHelper.formatRupiah(input.netCashFlow)}. Pushing your savings rate closer to 20% will accelerate emergency fund growth."
                )
            )
            else -> list.add(
                InsightEntry(
                    RED_700,
                    "Cash Flow Deficit",
                    String.format(Locale.US, "%.1f%%", srPct),
                    "Expenses exceed income by ${CurrencyHelper.formatRupiah(abs(input.netCashFlow))}. Review non-essential categories to restore positive monthly cash flow."
                )
            )
        }

        val topSlice = input.expenseBreakdown.firstOrNull()
        if (topSlice != null && topSlice.percentage >= 30f) {
            val pctStr = String.format(Locale.US, "%.1f%%", topSlice.percentage)
            list.add(
                InsightEntry(
                    AMBER_600,
                    "High Category Concentration",
                    "${topSlice.category} · $pctStr",
                    "${topSlice.category} represents $pctStr of total expenses (${CurrencyHelper.formatRupiah(topSlice.amount)}). When one category dominates, small adjustments there have an outsized impact."
                )
            )
        }

        val trackedRatio = if (input.daysInMonth > 0) (trackedDaysSet.size * 100) / input.daysInMonth else 0
        if (trackedRatio < 50) {
            list.add(
                InsightEntry(
                    AMBER_600,
                    "Tracking Gaps Detected",
                    "${trackedDaysSet.size} / ${input.daysInMonth} days",
                    "With $trackedRatio% of days recorded, the report may under-represent actual spending. Logging expenses daily ensures more accurate forecasts."
                )
            )
        } else {
            list.add(
                InsightEntry(
                    GREEN_600,
                    "Consistent Daily Tracking",
                    "${trackedDaysSet.size} / ${input.daysInMonth} days",
                    "You logged entries across $trackedRatio% of the month, giving high confidence to your spending averages and health score."
                )
            )
        }

        val outflows = input.transactions.filter { it.type == TransactionType.EXPENSE }
        val inflows = input.transactions.filter { it.type == TransactionType.INCOME }
        val avgOutflow = if (outflows.isNotEmpty()) outflows.sumOf { it.amount } / outflows.size else 0.0
        list.add(
            InsightEntry(
                BLUE_600,
                "Transaction Summary",
                "${input.transactions.size} records",
                "Average expense: ${CurrencyHelper.formatRupiah(avgOutflow)} across ${outflows.size} outflows, ${inflows.size} income entries recorded."
            )
        )

        return list
    }

    private fun buildPlannerNotes(
        input: PdfReportInput,
        trackedDaysSet: Set<Int>,
        emergencyMonths: Double,
        billsTotal: Double
    ): List<String> {
        val notes = mutableListOf<String>()
        if (input.incomeTotal > 0) {
            if (input.savingsRate >= 20) {
                notes.add("Savings rate at ${input.savingsRate}% — above the 20% guide. Keep the surplus moving into a goal or cushion.")
            } else {
                notes.add("Savings rate at ${input.savingsRate}% — below the 20% guide. Look for quick cuts in top discretionary categories.")
            }
        }
        notes.add(
            if (emergencyMonths >= 6.0) {
                "Runway: ${String.format(Locale.US, "%.1f", emergencyMonths)} months — exceeds the 6-month stability benchmark."
            } else {
                "Runway: ${String.format(Locale.US, "%.1f", emergencyMonths)} months — a solid cushion. Six months is the next milestone."
            }
        )
        val activeDebtsWithPayment = input.debts.count { it.monthlyPayment > 0 && it.remainingAmount > 0 }
        if (activeDebtsWithPayment > 0) {
            notes.add("$activeDebtsWithPayment debt(s) carry a monthly payment — keep them factored into your runway and upcoming budget.")
        }
        val topExp = input.expenseBreakdown.firstOrNull()
        if (topExp != null) {
            notes.add("${topExp.category} took ${topExp.percentage.roundToInt()}% of spending. Review subcategories if this exceeds a third of outflows.")
        }
        notes.add("Tracked ${trackedDaysSet.size} of ${input.daysInMonth} days. Logging more days makes every trend line above more reliable.")
        if (input.upcomingBills.isNotEmpty()) {
            notes.add("${CurrencyHelper.formatRupiah(billsTotal)} from ${input.upcomingBills.size} upcoming bill(s) in the next 30 days — keep at least that much liquid.")
        }
        return notes
    }

    private fun clipTextToWidth(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        val ellipsis = "…"
        var end = text.length
        while (end > 0 && paint.measureText(text.substring(0, end) + ellipsis) > maxWidth) {
            end--
        }
        return if (end > 0) text.substring(0, end) + ellipsis else ellipsis
    }

    fun printPdf(context: Context, file: File, jobName: String) {
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                openPdf(context, uri)
                return
            }
            val adapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder(file.name)
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    try {
                        FileInputStream(file).use { input ->
                            FileOutputStream(destination.fileDescriptor).use { output ->
                                val buf = ByteArray(8192)
                                var len: Int
                                while (input.read(buf).also { len = it } > 0) {
                                    if (cancellationSignal?.isCanceled == true) {
                                        callback.onWriteCancelled()
                                        return
                                    }
                                    output.write(buf, 0, len)
                                }
                            }
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    }
                }
            }
            printManager.print(jobName, adapter, PrintAttributes.Builder().build())
        } catch (e: Exception) {
            e.printStackTrace()
            try {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                openPdf(context, uri)
            } catch (_: Exception) {
                Toast.makeText(context, "Gagal membuka dialog cetak", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openPdf(context: Context, uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Buka Laporan PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Tidak ada aplikasi pembaca PDF yang ditemukan", Toast.LENGTH_SHORT).show()
        }
    }

    fun sharePdf(context: Context, uri: Uri, periodLabel: String) {
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Keuangan $periodLabel")
                putExtra(Intent.EXTRA_TEXT, "Berikut adalah Laporan Keuangan Money Tracker untuk periode $periodLabel.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Bagikan Laporan PDF")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membagikan PDF", Toast.LENGTH_SHORT).show()
        }
    }
}
