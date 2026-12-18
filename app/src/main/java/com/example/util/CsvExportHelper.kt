package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.Transaction
import com.example.data.model.TransactionType
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CsvExportResult(
    val file: File,
    val uri: Uri,
    val fileName: String,
    val totalRecords: Int
)

object CsvExportHelper {

    fun generateAndSaveCsv(
        context: Context,
        periodLabel: String,
        transactions: List<Transaction>
    ): CsvExportResult? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val cleanPeriod = periodLabel.replace(" ", "_").replace("/", "-")
            val fileName = "MoneyTracker_${cleanPeriod}_$timeStamp.csv"

            val cacheDir = File(context.cacheDir, "exports")
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
            }

            val file = File(cacheDir, fileName)
            FileOutputStream(file).use { fos ->
                // Write UTF-8 BOM so Excel opens non-ASCII and commas flawlessly
                fos.write(0xEF)
                fos.write(0xBB)
                fos.write(0xBF)

                OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                    // CSV Header
                    writer.write("Tanggal,Waktu,Deskripsi,Kategori,Subkategori,Dompet/Akun,Tipe Transaksi,Nominal (IDR),Catatan,Label,Tujuan Transfer,Biaya Transfer (IDR)\n")

                    transactions.forEach { tx ->
                        val dateFormatted = String.format(Locale.US, "%04d-%02d-%02d", tx.year, tx.monthIndex, tx.dayOfMonth)
                        val typeLabel = when (tx.type) {
                            TransactionType.INCOME -> "Pemasukan"
                            TransactionType.EXPENSE -> "Pengeluaran"
                            TransactionType.TRANSFER -> "Transfer"
                        }
                        val escapedTitle = escapeCsv(tx.title)
                        val escapedCategory = escapeCsv(tx.category)
                        val escapedSubcategory = escapeCsv(tx.subcategory)
                        val escapedAccount = escapeCsv(tx.accountName)
                        val escapedNote = escapeCsv(tx.note)
                        val escapedLabel = escapeCsv(tx.label)
                        val escapedToAccount = escapeCsv(tx.toAccountName)

                        val line = listOf(
                            dateFormatted,
                            tx.time,
                            escapedTitle,
                            escapedCategory,
                            escapedSubcategory,
                            escapedAccount,
                            typeLabel,
                            String.format(Locale.US, "%.2f", tx.amount),
                            escapedNote,
                            escapedLabel,
                            escapedToAccount,
                            String.format(Locale.US, "%.2f", tx.transferFee)
                        ).joinToString(",")

                        writer.write(line + "\n")
                    }
                    writer.flush()
                }
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            CsvExportResult(
                file = file,
                uri = uri,
                fileName = fileName,
                totalRecords = transactions.size
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun generateExcelWorkbookCsv(
        context: Context,
        periodLabel: String,
        wallets: List<com.example.data.model.AccountWallet>,
        assets: List<com.example.data.model.AssetItem>,
        debts: List<com.example.data.model.DebtItem>,
        budgets: List<com.example.data.model.BudgetCategory>,
        transactions: List<Transaction>,
        investmentAssets: List<com.example.data.model.InvestmentAsset> = emptyList()
    ): CsvExportResult? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val cleanPeriod = periodLabel.replace(" ", "_").replace("/", "-")
            val fileName = "MoneyTracker_Workbook_${cleanPeriod}_$timeStamp.csv"

            val cacheDir = File(context.cacheDir, "exports")
            if (!cacheDir.exists()) cacheDir.mkdirs()

            val file = File(cacheDir, fileName)
            FileOutputStream(file).use { fos ->
                fos.write(0xEF)
                fos.write(0xBB)
                fos.write(0xBF)

                OutputStreamWriter(fos, StandardCharsets.UTF_8).use { writer ->
                    writer.write("=== LAPORAN BUKU KERJA KEUANGAN ($periodLabel) ===\n\n")

                    writer.write("[AKUN & DOMPET]\n")
                    writer.write("Nama Akun,Tipe,Saldo (IDR),Mata Uang\n")
                    wallets.forEach { w ->
                        writer.write("${escapeCsv(w.name)},${escapeCsv(w.bankType)},${String.format(Locale.US, "%.2f", w.balance)},${w.currency}\n")
                    }

                    writer.write("\n[ASET & INVESTASI]\n")
                    writer.write("Nama Aset,Kelas,Platform,Nilai Pasar (IDR)\n")
                    investmentAssets.forEach { inv ->
                        val invName = if (inv.cleanTicker.isNotBlank()) "${inv.name} (${inv.cleanTicker})" else inv.name
                        writer.write("${escapeCsv(invName)},${escapeCsv(inv.assetType.displayName)},${escapeCsv(inv.effectivePlatformName)},${String.format(Locale.US, "%.2f", inv.currentValue)}\n")
                    }
                    assets.forEach { a ->
                        writer.write("${escapeCsv(a.name)},${escapeCsv(a.assetType)},${escapeCsv(a.platform)},${String.format(Locale.US, "%.2f", a.realValue)}\n")
                    }

                    writer.write("\n[UTANG & PIUTANG]\n")
                    writer.write("Nama,Arah,Total (IDR),Terbayar (IDR),Sisa (IDR),Cicilan Bulanan (IDR),Jatuh Tempo\n")
                    debts.forEach { d ->
                        val dir = if (d.type == com.example.data.model.DebtType.BORROWED) "Utang" else "Piutang"
                        writer.write("${escapeCsv(d.name)},$dir,${String.format(Locale.US, "%.2f", d.totalAmount)},${String.format(Locale.US, "%.2f", d.paidAmount)},${String.format(Locale.US, "%.2f", d.remainingAmount)},${String.format(Locale.US, "%.2f", d.monthlyPayment)},${escapeCsv(d.dueDate)}\n")
                    }

                    writer.write("\n[ANGGARAN]\n")
                    writer.write("Nama Anggaran,Kategori,Alokasi (IDR),Frekuensi\n")
                    budgets.forEach { b ->
                        writer.write("${escapeCsv(b.displayName)},${escapeCsv(b.targetCategories.joinToString("; "))},${String.format(Locale.US, "%.2f", b.allocated)},${escapeCsv(b.frequency)}\n")
                    }

                    writer.write("\n[TRANSAKSI]\n")
                    writer.write("Tanggal,Waktu,Deskripsi,Kategori,Subkategori,Dompet/Akun,Tipe Transaksi,Nominal (IDR),Catatan,Label,Tujuan Transfer,Biaya Transfer (IDR)\n")
                    transactions.forEach { tx ->
                        val dateFormatted = String.format(Locale.US, "%04d-%02d-%02d", tx.year, tx.monthIndex, tx.dayOfMonth)
                        val typeLabel = when (tx.type) {
                            TransactionType.INCOME -> "Pemasukan"
                            TransactionType.EXPENSE -> "Pengeluaran"
                            TransactionType.TRANSFER -> "Transfer"
                        }
                        val line = listOf(
                            dateFormatted,
                            tx.time,
                            escapeCsv(tx.title),
                            escapeCsv(tx.category),
                            escapeCsv(tx.subcategory),
                            escapeCsv(tx.accountName),
                            typeLabel,
                            String.format(Locale.US, "%.2f", tx.amount),
                            escapeCsv(tx.note),
                            escapeCsv(tx.label),
                            escapeCsv(tx.toAccountName),
                            String.format(Locale.US, "%.2f", tx.transferFee)
                        ).joinToString(",")
                        writer.write(line + "\n")
                    }
                    writer.flush()
                }
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            CsvExportResult(
                file = file,
                uri = uri,
                fileName = fileName,
                totalRecords = transactions.size
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun escapeCsv(text: String): String {
        if (text.isEmpty()) return ""
        val needsQuotes = text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r")
        return if (needsQuotes) {
            "\"" + text.replace("\"", "\"\"") + "\""
        } else {
            text
        }
    }

    fun shareCsv(context: Context, uri: Uri, fileName: String) {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Keuangan CSV: $fileName")
                putExtra(Intent.EXTRA_TEXT, "Berikut adalah file ekspor data transaksi Money Tracker format spreadsheet (CSV).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Bagikan Data Transaksi (Excel/Sheets)")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal membagikan file CSV: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun openCsv(context: Context, uri: Uri) {
        try {
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "text/csv")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(viewIntent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Tidak ditemukan aplikasi pembuka spreadsheet (Excel/Sheets)", Toast.LENGTH_SHORT).show()
        }
    }
}
