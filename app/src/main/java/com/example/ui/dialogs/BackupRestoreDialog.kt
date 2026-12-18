package com.example.ui.dialogs

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkCardSubtle
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.SegmentAccountBlue
import com.example.ui.theme.SegmentAssetGreen
import com.example.ui.theme.SegmentDebtRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.FinanceViewModel
import com.example.util.CategoryIconHelper
import com.example.util.ImageUploadHelper
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupRestoreDialog(
    viewModel: FinanceViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val transactions by viewModel.allTransactions.collectAsState()
    val wallets by viewModel.wallets.collectAsState()
    val assets by viewModel.assets.collectAsState()
    val investmentAssets by viewModel.investmentAssets.collectAsState()
    val debts by viewModel.debts.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val plannedItems by viewModel.plannedItems.collectAsState()
    val budgets by viewModel.budgets.collectAsState()
    val recurringTransactions by viewModel.recurringTransactions.collectAsState()
    val savingsGoals by viewModel.savingsGoals.collectAsState()
    val events by viewModel.events.collectAsState()
    val timelineScenarios by viewModel.timelineScenarios.collectAsState()
    val labels by viewModel.labels.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val customLogosCount = remember(wallets, assets, debts, recurringTransactions) {
        var count = 0
        wallets.forEach { if (it.iconName.startsWith("custom:") || it.iconName.contains("custom_icons")) count++ }
        assets.forEach { if (it.iconUri.startsWith("custom:") || it.iconUri.contains("custom_icons")) count++ }
        debts.forEach { if (it.institutionLogo.startsWith("custom:") || it.institutionLogo.contains("custom_icons")) count++ }
        recurringTransactions.forEach { if (it.logoName.startsWith("custom:") || it.logoName.contains("custom_icons")) count++ }
        val localFilesCount = ImageUploadHelper.getCustomIconsDir(context).listFiles()?.size ?: 0
        maxOf(count, localFilesCount)
    }

    val stockAssetsCount = remember(assets) {
        assets.count { it.isStock && (it.lotCount > 0 || it.averagePrice > 0) }
    }

    val customCategoryColorsCount = remember(categories) {
        categories.count { !it.isDeleted && CategoryIconHelper.isExplicitCustomColor(it.colorHex) }
    }

    val templatesCount = remember(settings.transactionTemplates) {
        settings.transactionTemplates.size
    }

    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    var pendingTxCount by remember { mutableStateOf(0) }
    var pendingWalletCount by remember { mutableStateOf(0) }
    var pendingAssetCount by remember { mutableStateOf(0) }
    var pendingInvestmentAssetCount by remember { mutableStateOf(0) }
    var pendingDebtCount by remember { mutableStateOf(0) }
    var pendingCategoryCount by remember { mutableStateOf(0) }
    var pendingCategoryColorCount by remember { mutableStateOf(0) }
    var pendingTemplateCount by remember { mutableStateOf(0) }
    var pendingPlanCount by remember { mutableStateOf(0) }
    var pendingBudgetCount by remember { mutableStateOf(0) }
    var pendingRecurringCount by remember { mutableStateOf(0) }
    var pendingSavingsCount by remember { mutableStateOf(0) }
    var pendingEventCount by remember { mutableStateOf(0) }
    var pendingScenarioCount by remember { mutableStateOf(0) }
    var pendingLogoCount by remember { mutableStateOf(0) }
    var pendingHasSettings by remember { mutableStateOf(false) }

    var replaceExistingChoice by remember { mutableStateOf(false) } // false = merge, true = replace
    var showImportConfirmDialog by remember { mutableStateOf(false) }

    var lastActionStatus by remember { mutableStateOf<String?>(null) }

    // SAF Document Creators and Openers
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val jsonString = viewModel.exportTransactionsJson(context)
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(jsonString.toByteArray(Charsets.UTF_8))
                    outputStream.flush()
                }
                val logoNote = if (customLogosCount > 0) ", $customLogosCount logo kustom" else ""
                val stockNote = if (stockAssetsCount > 0) ", $stockAssetsCount posisi lot & average saham" else ""
                val invNote = if (investmentAssets.isNotEmpty()) ", ${investmentAssets.size} portofolio investasi" else ""
                val scenarioNote = if (timelineScenarios.isNotEmpty()) ", ${timelineScenarios.size} jalan uang" else ""
                val colorNote = if (customCategoryColorsCount > 0) ", $customCategoryColorsCount warna kategori kustom" else ""
                val templateNote = if (templatesCount > 0) ", $templatesCount template transaksi" else ""
                lastActionStatus = "Cadangan berhasil! Data transaksi, akun, aset$invNote$logoNote, utang, kategori$colorNote$templateNote, perencanaan, berulang, acara, tabungan$scenarioNote, & pengaturan tersimpan."
                Toast.makeText(
                    context,
                    "Berhasil mencadangkan ${transactions.size} transaksi, ${wallets.size} akun, ${assets.size} aset$invNote$stockNote$logoNote, ${debts.size} utang, ${categories.size} kategori$colorNote, $templatesCount template, ${recurringTransactions.size} berulang, ${events.size} acara, ${savingsGoals.size} tabungan$scenarioNote, dan seluruh pengaturan!",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                lastActionStatus = "Gagal mencadangkan: ${e.localizedMessage}"
                Toast.makeText(context, "Gagal mencadangkan: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                }
                if (content.isNullOrBlank()) {
                    Toast.makeText(context, "File JSON kosong!", Toast.LENGTH_SHORT).show()
                    return@rememberLauncherForActivityResult
                }

                // Inspect JSON to count all data entities
                val trimmed = content.trim()
                var txCount = 0
                var walletCount = 0
                var assetCount = 0
                var invAssetCount = 0
                var debtCount = 0
                var catCount = 0
                var catColorCount = 0
                var tplCount = 0
                var planCount = 0
                var budgetCount = 0
                var recurringCount = 0
                var savingsCount = 0
                var eventCount = 0
                var scenarioCount = 0
                var logoCount = 0
                var hasSettings = false

                if (trimmed.startsWith("[")) {
                    txCount = JSONArray(trimmed).length()
                } else {
                    val obj = JSONObject(trimmed)
                    txCount = obj.optJSONArray("transactions")?.length() ?: 0
                    walletCount = obj.optJSONArray("wallets")?.length() ?: 0
                    assetCount = obj.optJSONArray("assets")?.length() ?: 0
                    invAssetCount = obj.optJSONArray("investmentAssets")?.length() ?: 0
                    debtCount = obj.optJSONArray("debts")?.length() ?: 0
                    val catArr = obj.optJSONArray("categories")
                    catCount = catArr?.length() ?: 0
                    if (catArr != null) {
                        for (i in 0 until catArr.length()) {
                            val co = catArr.getJSONObject(i)
                            if (CategoryIconHelper.isExplicitCustomColor(co.optLong("colorHex", 0L))) {
                                catColorCount++
                            }
                        }
                    }
                    val rawPlannedCount = obj.optJSONArray("plannedItems")?.length() ?: 0
                    val fpArr = obj.optJSONArray("financialPlans")
                    var fpItemsOrPlansCount = 0
                    if (fpArr != null) {
                        var sumItems = 0
                        for (i in 0 until fpArr.length()) {
                            sumItems += fpArr.optJSONObject(i)?.optJSONArray("items")?.length() ?: 0
                        }
                        fpItemsOrPlansCount = if (sumItems > 0) sumItems else fpArr.length()
                    }
                    planCount = if (rawPlannedCount > 0) rawPlannedCount else fpItemsOrPlansCount
                    budgetCount = obj.optJSONArray("budgets")?.length() ?: 0
                    recurringCount = obj.optJSONArray("recurringTransactions")?.length()
                        ?: obj.optJSONArray("recurring")?.length()
                        ?: 0
                    savingsCount = obj.optJSONArray("savingsGoals")?.length() ?: 0
                    eventCount = obj.optJSONArray("events")?.length() ?: 0
                    scenarioCount = obj.optJSONArray("timelineScenarios")?.length() ?: 0
                    val sObj = obj.optJSONObject("settings")
                    hasSettings = sObj != null
                    tplCount = sObj?.optJSONArray("transactionTemplates")?.length()
                        ?: obj.optJSONArray("transactionTemplates")?.length()
                        ?: 0

                    val logosObj = obj.optJSONObject("customLogos")
                    val distinctLogos = mutableSetOf<String>()
                    if (logosObj != null) {
                        val itKey = logosObj.keys()
                        while (itKey.hasNext()) {
                            distinctLogos.add(itKey.next())
                        }
                    }
                    val wArr = obj.optJSONArray("wallets")
                    if (wArr != null) {
                        for (i in 0 until wArr.length()) {
                            val wo = wArr.getJSONObject(i)
                            val k = wo.optString("customLogoKey", "")
                            if (k.isNotBlank()) distinctLogos.add(k)
                        }
                    }
                    val aArr = obj.optJSONArray("assets")
                    if (aArr != null) {
                        for (i in 0 until aArr.length()) {
                            val ao = aArr.getJSONObject(i)
                            val k = ao.optString("customLogoKey", "")
                            if (k.isNotBlank()) distinctLogos.add(k)
                        }
                    }
                    val dArr = obj.optJSONArray("debts")
                    if (dArr != null) {
                        for (i in 0 until dArr.length()) {
                            val doItem = dArr.getJSONObject(i)
                            val k = doItem.optString("customLogoKey", "")
                            if (k.isNotBlank()) distinctLogos.add(k)
                        }
                    }
                    val rArr = obj.optJSONArray("recurringTransactions") ?: obj.optJSONArray("recurring")
                    if (rArr != null) {
                        for (i in 0 until rArr.length()) {
                            val roItem = rArr.getJSONObject(i)
                            val k = roItem.optString("customLogoKey", "")
                            if (k.isNotBlank()) distinctLogos.add(k)
                        }
                    }
                    logoCount = distinctLogos.size
                }

                if (txCount == 0 && walletCount == 0 && assetCount == 0 && invAssetCount == 0 && debtCount == 0 && catCount == 0 && tplCount == 0 && planCount == 0 && budgetCount == 0 && recurringCount == 0 && savingsCount == 0 && eventCount == 0 && scenarioCount == 0 && logoCount == 0 && !hasSettings) {
                    Toast.makeText(context, "Tidak ditemukan data keuangan yang valid dalam file JSON", Toast.LENGTH_LONG).show()
                    return@rememberLauncherForActivityResult
                }

                pendingImportJson = content
                pendingTxCount = txCount
                pendingWalletCount = walletCount
                pendingAssetCount = assetCount
                pendingInvestmentAssetCount = invAssetCount
                pendingDebtCount = debtCount
                pendingCategoryCount = catCount
                pendingCategoryColorCount = catColorCount
                pendingTemplateCount = tplCount
                pendingPlanCount = planCount
                pendingBudgetCount = budgetCount
                pendingRecurringCount = recurringCount
                pendingSavingsCount = savingsCount
                pendingEventCount = eventCount
                pendingScenarioCount = scenarioCount
                pendingLogoCount = logoCount
                pendingHasSettings = hasSettings
                replaceExistingChoice = false
                showImportConfirmDialog = true
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal membuka file: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun shareJsonFile() {
        try {
            val jsonString = viewModel.exportTransactionsJson(context)
            val fileName = "keuangan_cadangan_lengkap_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"
            val cacheFile = File(context.cacheDir, fileName)
            FileOutputStream(cacheFile).use { fos ->
                fos.write(jsonString.toByteArray(Charsets.UTF_8))
                fos.flush()
            }

            val uri = try {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
            } catch (e: Exception) {
                null
            }

            val intent = Intent(Intent.ACTION_SEND).apply {
                if (uri != null) {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, jsonString)
                    putExtra(Intent.EXTRA_SUBJECT, fileName)
                }
            }
            context.startActivity(Intent.createChooser(intent, "Bagikan Cadangan Keuangan Lengkap"))
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal membagikan: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkBackground,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AccentBlue.copy(alpha = 0.2f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = null,
                                tint = AccentBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Cadangkan & Pulihkan",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                        Text(
                            text = "Riwayat, akun, aset, utang, kategori & warna, template, rencana, berulang, acara, tabungan, & pengaturan (.json)",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("backup_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup",
                        tint = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Current Data Scope Card: shows all entities (transactions, wallets, assets, debts, categories+colors, templates, plans, budgets, settings)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("backup_scope_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = IncomeGreen.copy(alpha = 0.15f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = IncomeGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Cakupan Cadangan Lengkap",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                            Text(
                                text = "Seluruh data riwayat & pengaturan dicadangkan utuh:",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Row 1: Transaksi, Akun, Aset, Utang
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${transactions.size}", fontWeight = FontWeight.Bold, color = AccentBlue, fontSize = 15.sp, maxLines = 1)
                                Text("Transaksi", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${wallets.size}", fontWeight = FontWeight.Bold, color = SegmentAccountBlue, fontSize = 15.sp, maxLines = 1)
                                Text("Akun", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${assets.size}", fontWeight = FontWeight.Bold, color = SegmentAssetGreen, fontSize = 15.sp, maxLines = 1)
                                Text("Aset", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${debts.size}", fontWeight = FontWeight.Bold, color = SegmentDebtRed, fontSize = 15.sp, maxLines = 1)
                                Text("Utang", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 2: Kategori, Perencanaan, Anggaran, Berulang
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${categories.size}", fontWeight = FontWeight.Bold, color = Color(0xFFF59E0B), fontSize = 15.sp, maxLines = 1)
                                Text("Kategori", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${plannedItems.size}", fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6), fontSize = 15.sp, maxLines = 1)
                                Text("Rencana", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${budgets.size}", fontWeight = FontWeight.Bold, color = IncomeGreen, fontSize = 15.sp, maxLines = 1)
                                Text("Anggaran", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${recurringTransactions.size}", fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8), fontSize = 15.sp, maxLines = 1)
                                Text("Berulang", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 3: Acara, Tabungan, Template, Pengaturan
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${events.size}", fontWeight = FontWeight.Bold, color = Color(0xFFEC4899), fontSize = 15.sp, maxLines = 1)
                                Text("Acara", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${savingsGoals.size}", fontWeight = FontWeight.Bold, color = Color(0xFF10B981), fontSize = 15.sp, maxLines = 1)
                                Text("Tabungan", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("backup_scope_templates_tile")
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$templatesCount", fontWeight = FontWeight.Bold, color = Color(0xFFA855F7), fontSize = 15.sp, maxLines = 1)
                                Text("Template", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Lengkap", fontWeight = FontWeight.Bold, color = AccentBlue, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Pengaturan", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 4: Portofolio Investasi, Jalan Uang, Label, Logo Kustom
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("backup_scope_investment_tile")
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${investmentAssets.size}", fontWeight = FontWeight.Bold, color = IncomeGreen, fontSize = 15.sp, maxLines = 1)
                                Text("Investasi", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("backup_scope_scenarios_tile")
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${timelineScenarios.size}", fontWeight = FontWeight.Bold, color = Color(0xFF60A5FA), fontSize = 15.sp, maxLines = 1)
                                Text("Jalan Uang", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${labels.size}", fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24), fontSize = 15.sp, maxLines = 1)
                                Text("Label", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$customLogosCount", fontWeight = FontWeight.Bold, color = Color(0xFF06B6D4), fontSize = 15.sp, maxLines = 1)
                                Text("Logo Kustom", fontSize = 10.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    if (investmentAssets.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = IncomeGreen.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("backup_investment_assets_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = "Portofolio Investasi",
                                    tint = IncomeGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${investmentAssets.size} Aset Portofolio Investasi (Saham, Reksadana, Obligasi) ikut dicadangkan",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = IncomeGreen
                                )
                            }
                        }
                    }

                    if (customCategoryColorsCount > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("backup_custom_category_colors_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = "Warna Kategori Kustom",
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "$customCategoryColorsCount Warna Kategori Kustom ikut dicadangkan",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFFBBF24)
                                )
                            }
                        }
                    }

                    if (templatesCount > 0) {
                        Spacer(modifier = Modifier.height(if (customCategoryColorsCount > 0) 6.dp else 10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFA855F7).copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA855F7).copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("backup_templates_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = "Template Transaksi",
                                    tint = Color(0xFFA855F7),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "$templatesCount Template Transaksi & preferensi posisi ikut dicadangkan",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFC084FC)
                                )
                            }
                        }
                    }

                    if (customLogosCount > 0) {
                        Spacer(modifier = Modifier.height(if (customCategoryColorsCount > 0 || templatesCount > 0) 6.dp else 10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF06B6D4).copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF06B6D4).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF06B6D4),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "$customLogosCount Logo Kustom (Akun & Aset) ikut dicadangkan",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF06B6D4)
                                )
                            }
                        }
                    }

                    if (stockAssetsCount > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF2563EB).copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2563EB).copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = Color(0xFF60A5FA),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "$stockAssetsCount Aset Saham: Jumlah Lot & Average Beli tercadangkan utuh",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF93C5FD)
                                )
                            }
                        }
                    }
                }
            }

            if (lastActionStatus != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IncomeGreen.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = IncomeGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = lastActionStatus ?: "",
                            fontSize = 12.sp,
                            color = IncomeGreen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 1: Ekspor Semua Data
            Text(
                text = "CADANGKAN SEMUA DATA",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSubtle,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Simpan Cadangan ke Penyimpanan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite
                    )
                    Text(
                        text = "Mencadangkan seluruh riwayat transaksi, dompet & akun, aset investasi, utang piutang, kategori & warna kustom, template transaksi, berulang, acara, tabungan, anggaran, serta pengaturan ke file .json.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    Button(
                        onClick = {
                            val defaultName = "keuangan_cadangan_lengkap_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.json"
                            exportLauncher.launch(defaultName)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                            .testTag("backup_export_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Cadangkan Seluruh Data (.JSON)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { shareJsonFile() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                            .testTag("backup_share_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Bagikan File Cadangan",
                            fontSize = 13.sp,
                            color = TextWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 2: Pulihkan Data
            Text(
                text = "PULIHKAN DATA",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSubtle,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Pulihkan dari File Cadangan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWhite
                    )
                    Text(
                        text = "Pilih file .json cadangan untuk memulihkan transaksi, akun, aset, utang, kategori & warna kustom, template transaksi, berulang, acara, tabungan, serta pengaturan Anda.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    Button(
                        onClick = {
                            importLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                            .testTag("backup_import_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pilih File .JSON untuk Dipulihkan",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = TextSubtle,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Anda dapat memilih untuk menggabungkan (merge) atau menggantikan semua data saat memulihkan.",
                            fontSize = 11.sp,
                            color = TextSubtle
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Import Options & Confirmation Dialog
    if (showImportConfirmDialog && pendingImportJson != null) {
        AlertDialog(
            onDismissRequest = {
                showImportConfirmDialog = false
                pendingImportJson = null
            },
            containerColor = DarkSurfaceElevated,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FileUpload,
                        contentDescription = null,
                        tint = IncomeGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Konfirmasi Pemulihan Data",
                        color = TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Ditemukan data dalam file cadangan:",
                        color = TextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (pendingTxCount > 0) {
                                Text("• $pendingTxCount Catatan Transaksi", color = TextWhite, fontSize = 12.sp)
                            }
                            if (pendingWalletCount > 0) {
                                Text("• $pendingWalletCount Akun / Dompet", color = SegmentAccountBlue, fontSize = 12.sp)
                            }
                            if (pendingAssetCount > 0) {
                                Text("• $pendingAssetCount Aset & Harta (termasuk posisi lot & average saham)", color = SegmentAssetGreen, fontSize = 12.sp)
                            }
                            if (pendingInvestmentAssetCount > 0) {
                                Text("• $pendingInvestmentAssetCount Aset Portofolio Investasi (Saham, Reksadana, Obligasi)", color = IncomeGreen, fontSize = 12.sp)
                            }
                            if (pendingDebtCount > 0) {
                                Text("• $pendingDebtCount Catatan Utang Piutang", color = SegmentDebtRed, fontSize = 12.sp)
                            }
                            if (pendingCategoryCount > 0) {
                                Text("• $pendingCategoryCount Kategori & Subkategori (Kustom)", color = Color(0xFFF59E0B), fontSize = 12.sp)
                            }
                            if (pendingCategoryColorCount > 0) {
                                Text("• $pendingCategoryColorCount Warna Kategori Kustom", color = Color(0xFFFBBF24), fontSize = 12.sp)
                            }
                            if (pendingTemplateCount > 0) {
                                Text("• $pendingTemplateCount Template Transaksi", color = Color(0xFFC084FC), fontSize = 12.sp)
                            }
                            if (pendingPlanCount > 0) {
                                Text("• $pendingPlanCount Pos Perencanaan Keuangan", color = Color(0xFF8B5CF6), fontSize = 12.sp)
                            }
                            if (pendingBudgetCount > 0) {
                                Text("• $pendingBudgetCount Anggaran Bulanan", color = IncomeGreen, fontSize = 12.sp)
                            }
                            if (pendingRecurringCount > 0) {
                                Text("• $pendingRecurringCount Transaksi Berulang & Langganan", color = Color(0xFF38BDF8), fontSize = 12.sp)
                            }
                            if (pendingEventCount > 0) {
                                Text("• $pendingEventCount Acara & Biaya Terencana", color = Color(0xFFEC4899), fontSize = 12.sp)
                            }
                            if (pendingSavingsCount > 0) {
                                Text("• $pendingSavingsCount Tujuan & Catatan Tabungan", color = Color(0xFF10B981), fontSize = 12.sp)
                            }
                            if (pendingScenarioCount > 0) {
                                Text("• $pendingScenarioCount Skenario Jalan Uang", color = Color(0xFF60A5FA), fontSize = 12.sp)
                            }
                            if (pendingLogoCount > 0) {
                                Text("• $pendingLogoCount Logo Kustom (Akun & Aset)", color = Color(0xFF06B6D4), fontSize = 12.sp)
                            }
                            if (pendingHasSettings) {
                                Text("• Pengaturan & Preferensi Lengkap", color = AccentBlue, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Pilih metode pemulihan data:",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Option 1: Merge
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (!replaceExistingChoice) AccentBlue.copy(alpha = 0.15f) else DarkCardSubtle,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (!replaceExistingChoice) AccentBlue else DarkCardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { replaceExistingChoice = false }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = !replaceExistingChoice,
                                onClick = { replaceExistingChoice = false },
                                colors = RadioButtonDefaults.colors(selectedColor = AccentBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Gabungkan Data (Merge)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                                Text(
                                    text = "Menambahkan riwayat, akun, aset, utang, berulang, acara, tabungan, kategori & warna kustom, template transaksi, & perencanaan baru tanpa menghapus data yang ada.",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Option 2: Replace
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (replaceExistingChoice) ExpenseRed.copy(alpha = 0.15f) else DarkCardSubtle,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (replaceExistingChoice) ExpenseRed else DarkCardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { replaceExistingChoice = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = replaceExistingChoice,
                                onClick = { replaceExistingChoice = true },
                                colors = RadioButtonDefaults.colors(selectedColor = ExpenseRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ganti Seluruh Data (Replace)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhite
                                )
                                Text(
                                    text = "Menghapus data saat ini dan menggantikan dengan seluruh riwayat & pengaturan dari file cadangan.",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    if (replaceExistingChoice) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = ExpenseRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Peringatan: Seluruh data saat ini akan digantikan.",
                                color = ExpenseRed,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val content = pendingImportJson
                        if (content != null) {
                            val result = viewModel.importTransactionsFromJson(content, replaceExistingChoice, context)
                            result.onSuccess { summary ->
                                val details = mutableListOf<String>()
                                if (summary.transactionCount > 0) details.add("${summary.transactionCount} transaksi")
                                if (summary.walletCount > 0) details.add("${summary.walletCount} akun")
                                if (summary.assetCount > 0) details.add("${summary.assetCount} aset")
                                if (summary.investmentAssetCount > 0) details.add("${summary.investmentAssetCount} portofolio investasi")
                                if (summary.debtCount > 0) details.add("${summary.debtCount} utang")
                                if (summary.logoCount > 0) details.add("${summary.logoCount} logo akun/aset")
                                if (summary.categoryCount > 0) details.add("${summary.categoryCount} kategori")
                                if (summary.customCategoryColorCount > 0) details.add("${summary.customCategoryColorCount} warna kategori")
                                if (summary.templateCount > 0) details.add("${summary.templateCount} template")
                                if (summary.planCount > 0) details.add("${summary.planCount} rencana")
                                if (summary.budgetCount > 0) details.add("${summary.budgetCount} anggaran")
                                if (summary.recurringCount > 0) details.add("${summary.recurringCount} berulang")
                                if (summary.eventCount > 0) details.add("${summary.eventCount} acara")
                                if (summary.savingsGoalCount > 0) details.add("${summary.savingsGoalCount} tabungan")
                                if (summary.timelineScenarioCount > 0) details.add("${summary.timelineScenarioCount} jalan uang")
                                if (summary.settingsRestored) details.add("pengaturan")
                                val msg = "Berhasil memulihkan: ${details.joinToString(", ")}!"
                                lastActionStatus = msg
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }.onFailure { err ->
                                lastActionStatus = "Gagal memulihkan: ${err.localizedMessage}"
                                Toast.makeText(context, "Gagal memulihkan: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                        }
                        showImportConfirmDialog = false
                        pendingImportJson = null
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("backup_confirm_restore_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (replaceExistingChoice) ExpenseRed else IncomeGreen
                    )
                ) {
                    Text(
                        text = if (replaceExistingChoice) "Ganti Sekarang" else "Pulihkan & Gabungkan",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImportConfirmDialog = false
                    pendingImportJson = null
                }) {
                    Text("Batal", color = TextSubtle, maxLines = 1, softWrap = false)
                }
            }
        )
    }
}
