package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.geometry.Offset
import com.example.ui.components.FixedYellow
import com.example.ui.components.FixedYellowDark
import com.example.ui.components.FixedYellowLight
import com.example.ui.components.PengaturanTwoToneNavIcon
import com.example.ui.components.SettingsIconType
import com.example.ui.components.SettingsTwoToneIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import com.example.data.model.TransactionType
import com.example.util.CsvExportHelper
import com.example.util.PdfReportHelper
import com.example.util.TransactionMathHelper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.ui.dialogs.ManageCategoriesDialog
import com.example.ui.dialogs.ManageLabelsDialog
import com.example.ui.dialogs.RecurringTransactionDialog
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AvailableThemePalettes
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.TextWhite
import com.example.ui.theme.getTopHeaderGradient
import com.example.ui.viewmodel.FinanceViewModel

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import com.example.ui.components.AcaraTwoToneIcon
import com.example.ui.components.AnggaranTwoToneIcon
import com.example.ui.components.AsetTwoToneIcon
import com.example.ui.components.PerencanaTwoToneIcon
import com.example.ui.components.TabunganTwoToneIcon
import com.example.ui.components.resolveUniformQuickIconTone
import com.example.ui.theme.AppThemeState
import com.example.ui.theme.ThemeColorGroups
import com.example.ui.theme.ThemeColorOption
import com.example.ui.theme.contrastingContentColor
import com.example.ui.theme.findThemeColorOption
import com.example.ui.theme.getBalanceCardGradient
import com.example.ui.theme.getThemeColorByName
import com.example.util.CurrencyHelper
import kotlinx.coroutines.delay
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.AccountCircle

@Composable
fun SettingsScreen(
    viewModel: FinanceViewModel,
    onBackupRestoreClick: () -> Unit,
    onOpenProfileSync: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    var sliderPosition by remember(settings.textSizePercent) { mutableFloatStateOf(settings.textSizePercent.toFloat()) }

    // Dialog state handlers
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeColorDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showExchangeRateDialog by remember { mutableStateOf(false) }
    var showMonthlyStartDayDialog by remember { mutableStateOf(false) }
    var showSmartNotificationsDialog by remember { mutableStateOf(false) }
    var showManageLabelsDialog by remember { mutableStateOf(false) }
    var showManageCategoriesDialog by remember { mutableStateOf(false) }
    var showRecurringDialog by remember { mutableStateOf(false) }
    var showManageTemplatesSheet by remember { mutableStateOf(false) }
    var showNavigationOrderDialog by remember { mutableStateOf(false) }
    var showPasscodeDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showAboutAppDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showNumberFormatDialog by remember { mutableStateOf(false) }
    var showDateFormatDialog by remember { mutableStateOf(false) }
    var showDailyReminderTimeDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showStartDayOfWeekDialog by remember { mutableStateOf(false) }
    var showBudgetWarningDialog by remember { mutableStateOf(false) }
    var showSavingsTargetDialog by remember { mutableStateOf(false) }

    val categories by viewModel.categories.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState()
    val (computedIncomeTotal, incomeBreakdown) = remember(allTransactions) {
        TransactionMathHelper.buildCategoryBreakdown(allTransactions, TransactionType.INCOME)
    }
    val (computedExpenseTotal, expenseBreakdown) = remember(allTransactions) {
        TransactionMathHelper.buildCategoryBreakdown(allTransactions, TransactionType.EXPENSE)
    }

    val handleExportPdf: () -> Unit = {
        val result = PdfReportHelper.generateAndSavePdf(
            context = context,
            periodLabel = "Rekap Money Tracker Lengkap",
            walletName = "Semua Akun",
            incomeTotal = computedIncomeTotal,
            expenseTotal = computedExpenseTotal,
            netCashFlow = computedIncomeTotal - computedExpenseTotal,
            savingsRate = if (computedIncomeTotal > 0) (((computedIncomeTotal - computedExpenseTotal) / computedIncomeTotal) * 100).toInt() else 0,
            expenseBreakdown = expenseBreakdown,
            incomeBreakdown = incomeBreakdown,
            transactions = allTransactions
        )
        if (result != null) {
            Toast.makeText(context, "Laporan PDF berhasil disimpan!", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(context, "Gagal membuat laporan PDF", Toast.LENGTH_SHORT).show()
        }
    }

    val handleExportCsv: () -> Unit = {
        val result = CsvExportHelper.generateAndSaveCsv(
            context = context,
            periodLabel = "Semua Data Money Tracker",
            transactions = allTransactions
        )
        if (result != null) {
            Toast.makeText(context, "Data Excel/CSV berhasil disimpan!", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(context, "Gagal mengekspor file CSV", Toast.LENGTH_SHORT).show()
        }
    }

    val totalAllBalance by viewModel.totalAllWalletsBalance.collectAsState()
    val monthlyIncome by viewModel.monthlyIncome.collectAsState()
    val monthlyExpense by viewModel.monthlyExpense.collectAsState()
    var showThemeUpdatedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(showThemeUpdatedBanner) {
        if (showThemeUpdatedBanner) {
            delay(2500)
            showThemeUpdatedBanner = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(getTopHeaderGradient(AccentBlue))
    ) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Header Toolbar with status bar padding for edge-to-edge
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkSurfaceElevated,
            border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PengaturanTwoToneNavIcon(
                    themeColor = AccentBlue,
                    isSelected = true,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pengaturan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Section 0: Akun Google & Sinkronisasi Cloud
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Akun & Sinkronisasi Cloud",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSubtle,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenProfileSync() }
                        .testTag("card_settings_account_sync"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val user = currentUser
                        if (user?.photoUrl != null) {
                            AsyncImage(
                                model = user.photoUrl,
                                contentDescription = "Foto profil akun Google",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, AccentBlue, CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(AccentBlue.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Akun & Sinkronisasi",
                                    tint = AccentBlue,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.displayName?.takeIf { it.isNotBlank() }
                                    ?: user?.email
                                    ?: "Mode Tamu (Lokal)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = user?.email?.takeIf { !user.displayName.isNullOrBlank() }
                                    ?: "Ketuk untuk login Google & sinkronisasi real-time",
                                fontSize = 11.5.sp,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            SyncStatusBadge(
                                syncStatus = syncStatus,
                                compact = false
                            )
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = "Buka Akun & Sinkronisasi",
                            tint = TextSubtle,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Section 1: Tampilan & Antarmuka
            item {
                Text(
                    text = "Tampilan & Antarmuka",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSubtle,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsItemClickable(
                            iconType = SettingsIconType.LANGUAGE,
                            title = "Bahasa",
                            subtitle = "Ubah bahasa aplikasi",
                            badgeValue = settings.language,
                            onClick = { showLanguageDialog = true }
                        )

                        SettingsItemSwitch(
                            iconType = SettingsIconType.DARK_MODE,
                            title = "Mode Gelap",
                            subtitle = "Beralih antara tema terang dan gelap",
                            checked = settings.isDarkMode,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(isDarkMode = it)) }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.THEME_COLOR,
                            title = "Warna Tema",
                            subtitle = "Sesuaikan warna utama aplikasi Anda",
                            trailingSwatchColor = AccentBlue,
                            modifier = Modifier.testTag("settings_item_warna_tema"),
                            onClick = { showThemeColorDialog = true }
                        )

                        SettingsItemSwitch(
                            iconType = SettingsIconType.VIBRATION,
                            title = "Getaran & Haptic Feedback",
                            subtitle = "Sensasi getar responsif saat menekan tombol & keypad",
                            checked = settings.hapticFeedbackEnabled,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(hapticFeedbackEnabled = it)) }
                        )

                        // Slider Ukuran Teks
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SettingsTwoToneIconBadge(
                                        iconType = SettingsIconType.TEXT_SIZE,
                                        tint = AccentBlue
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            "Ukuran Teks",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextWhite,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "Perbesar atau perkecil teks di seluruh aplikasi",
                                            fontSize = 11.sp,
                                            color = TextMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${sliderPosition.toInt()}%", fontSize = 12.sp, color = TextMuted, maxLines = 1, softWrap = false)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Slider(
                                value = sliderPosition,
                                onValueChange = {
                                    sliderPosition = it
                                    viewModel.updateSettings(settings.copy(textSizePercent = it.toInt()))
                                },
                                onValueChangeFinished = {
                                    viewModel.updateSettings(settings.copy(textSizePercent = sliderPosition.toInt()))
                                    Toast.makeText(context, "Ukuran teks diatur ke ${sliderPosition.toInt()}%", Toast.LENGTH_SHORT).show()
                                },
                                valueRange = 80f..140f,
                                colors = SliderDefaults.colors(
                                    thumbColor = AccentBlue,
                                    activeTrackColor = AccentBlue,
                                    inactiveTrackColor = DarkSurfaceElevated
                                )
                            )
                        }
                    }
                }
            }

            // Section 2: Preferensi Finansial
            item {
                Text(
                    text = "Preferensi Finansial",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSubtle,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsItemClickable(
                            iconType = SettingsIconType.CURRENCY,
                            title = "Mata Uang Utama",
                            subtitle = "Tetapkan mata uang saldo dan transaksi",
                            badgeValue = settings.primaryCurrency,
                            onClick = { showCurrencyDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.EXCHANGE_RATE,
                            title = "Kurs Mata Uang",
                            subtitle = "Tetapkan kurs konversi untuk pasangan mata uang",
                            onClick = { showExchangeRateDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.NUMBER_FORMAT,
                            title = "Format Angka",
                            subtitle = "Pemisah ribuan dan tampilan nominal",
                            badgeValue = settings.numberFormat,
                            onClick = { showNumberFormatDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.DATE_FORMAT,
                            title = "Format Tanggal",
                            subtitle = "Tampilan tanggal pada transaksi dan laporan",
                            badgeValue = settings.dateFormat,
                            onClick = { showDateFormatDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.START_DAY_WEEK,
                            title = "Hari Pertama Mingguan",
                            subtitle = "Awal perhitungan grafik dan tren mingguan",
                            badgeValue = settings.startDayOfWeek,
                            onClick = { showStartDayOfWeekDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.START_DAY_MONTH,
                            title = "Tanggal Mulai Bulanan / Gajian",
                            subtitle = "Sesuaikan siklus buku bulanan dengan tanggal gajian",
                            badgeValue = "Hari ${settings.monthlyStartDay}",
                            onClick = { showMonthlyStartDayDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.SAVINGS_TARGET,
                            title = "Target Rasio Menabung",
                            subtitle = "Target persentase tabungan dari pemasukan bulanan",
                            badgeValue = "${settings.targetSavingsPercent}%",
                            onClick = { showSavingsTargetDialog = true }
                        )

                        SettingsItemSwitch(
                            iconType = SettingsIconType.CASH_ACCOUNTS_ONLY,
                            title = "Akun Tunai Saja",
                            subtitle = "Kecualikan kartu kredit dari laporan arus kas",
                            checked = settings.cashAccountsOnly,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(cashAccountsOnly = it)) }
                        )

                        SettingsItemSwitch(
                            iconType = SettingsIconType.SHOW_PLANNED,
                            title = "Tampilkan Uang Terencana di Saldo",
                            subtitle = "Menambahkan proyeksi 30 hari ke depan pada nilai bersih",
                            checked = settings.showPlannedInBalance,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(showPlannedInBalance = it)) }
                        )
                    }
                }
            }

            // Section 3: Notifikasi & Peringatan
            item {
                Text(
                    text = "Notifikasi & Peringatan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSubtle,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsItemSwitch(
                            iconType = SettingsIconType.DAILY_REMINDER,
                            title = "Pengingat Catat Harian",
                            subtitle = if (settings.dailyReminderEnabled) "Aktif setiap pukul ${settings.dailyReminderTime}" else "Nonaktif",
                            checked = settings.dailyReminderEnabled,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(dailyReminderEnabled = it)) }
                        )

                        if (settings.dailyReminderEnabled) {
                            SettingsItemClickable(
                                iconType = SettingsIconType.REMINDER_TIME,
                                title = "Waktu Pengingat Harian",
                                subtitle = "Jam evaluasi dan pencatatan transaksi setiap hari",
                                badgeValue = settings.dailyReminderTime,
                                onClick = { showDailyReminderTimeDialog = true }
                            )
                        }

                        SettingsItemSwitch(
                            iconType = SettingsIconType.BUDGET_ALERT,
                            title = "Peringatan Anggaran",
                            subtitle = if (settings.budgetAlert) "Pemberitahuan saat anggaran mencapai ${settings.budgetWarningPercent}%" else "Nonaktif",
                            checked = settings.budgetAlert,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(budgetAlert = it)) }
                        )

                        if (settings.budgetAlert) {
                            SettingsItemClickable(
                                iconType = SettingsIconType.BUDGET_THRESHOLD,
                                title = "Ambang Batas Peringatan",
                                subtitle = "Persentase kuota anggaran untuk memicu peringatan",
                                badgeValue = "${settings.budgetWarningPercent}%",
                                onClick = { showBudgetWarningDialog = true }
                            )
                        }

                        SettingsItemSwitch(
                            iconType = SettingsIconType.BILL_REMINDER,
                            title = "Pengingat Tagihan & Tempo",
                            subtitle = if (settings.billReminder) "Aktif" else "Nonaktif",
                            checked = settings.billReminder,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(billReminder = it)) }
                        )

                        SettingsItemSwitch(
                            iconType = SettingsIconType.SAVE_REMINDER,
                            title = "Pengingat Menabung Rutin",
                            subtitle = if (settings.saveReminder) "Aktif" else "Nonaktif",
                            checked = settings.saveReminder,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(saveReminder = it)) }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.SMART_INSIGHTS,
                            title = "Smart Financial Insights",
                            subtitle = "Wawasan pengeluaran pintar & anomali berkala",
                            badgeValue = "Aktif",
                            onClick = { showSmartNotificationsDialog = true }
                        )
                    }
                }
            }

            // Section 4: Data & Kustomisasi
            item {
                Text(
                    text = "Data & Kustomisasi",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSubtle,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsItemClickable(
                            iconType = SettingsIconType.CATEGORIES,
                            title = "Kategori Transaksi",
                            subtitle = "Kelola kategori pengeluaran dan pemasukan",
                            onClick = { showManageCategoriesDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.LABELS,
                            title = "Label Transaksi",
                            subtitle = "Atur tag/label transaksi khusus",
                            onClick = { showManageLabelsDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.RECURRING,
                            title = "Transaksi Berulang",
                            subtitle = "Atur dan kelola pengeluaran/pemasukan rutin",
                            onClick = { showRecurringDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.TEMPLATE,
                            title = "Template",
                            subtitle = "${settings.transactionTemplates.size} tersimpan · ganti nama, urutkan, hapus",
                            onClick = { showManageTemplatesSheet = true },
                            modifier = Modifier.testTag("settings_item_templates")
                        )

                        SettingsItemSwitch(
                            iconType = SettingsIconType.TEMPLATE_ABOVE_CATEGORY,
                            title = "Tampilkan template di atas kategori",
                            subtitle = if (settings.showTemplatesAboveCategories) {
                                "Aktif: tampil langsung di atas daftar kategori"
                            } else {
                                "Mati: buka dari bookmark di daftar kategori"
                            },
                            checked = settings.showTemplatesAboveCategories,
                            onCheckedChange = { enabled ->
                                viewModel.setShowTemplatesAboveCategories(enabled)
                            }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.NAV_ORDER,
                            title = "Urutan Menu Utama",
                            subtitle = "Kustomisasi urutan tab navigasi bawah",
                            onClick = { showNavigationOrderDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.EXPORT_PDF,
                            title = "Ekspor Laporan PDF",
                            subtitle = "Simpan ringkasan keuangan lengkap ke dokumen PDF",
                            onClick = handleExportPdf
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.EXPORT_CSV,
                            title = "Ekspor Data Excel / CSV",
                            subtitle = "Unduh seluruh riwayat transaksi ke format CSV",
                            onClick = handleExportCsv
                        )
                    }
                }
            }

            // Section 5: Keamanan & Privasi
            item {
                Text(
                    text = "Keamanan & Privasi",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSubtle,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsItemSwitch(
                            iconType = SettingsIconType.APP_PASSCODE,
                            title = "Kode Sandi / PIN Aplikasi",
                            subtitle = if (settings.passcodeEnabled) "PIN aktif (${settings.appPasscode.ifEmpty { "1234" }}) · Mengunci saat dibuka" else "Amankan aplikasi dengan 4 digit PIN",
                            checked = settings.passcodeEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    showPasscodeDialog = true
                                } else {
                                    viewModel.updateSettings(settings.copy(passcodeEnabled = false))
                                    Toast.makeText(context, "Kode sandi dinonaktifkan", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )

                        SettingsItemSwitch(
                            iconType = SettingsIconType.HIDE_BALANCE,
                            title = "Mode Privasi (Sembunyikan Saldo)",
                            subtitle = "Sensor angka nominal saldo dengan '••••••' secara default",
                            checked = settings.defaultHideBalance,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(defaultHideBalance = it)) }
                        )

                        SettingsItemSwitch(
                            iconType = SettingsIconType.CONFIRM_DELETE,
                            title = "Konfirmasi Hapus Transaksi",
                            subtitle = "Tampilkan dialog konfirmasi saat menghapus entri keuangan",
                            checked = settings.confirmDeleteTransaction,
                            onCheckedChange = { viewModel.updateSettings(settings.copy(confirmDeleteTransaction = it)) }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.BACKUP_RESTORE,
                            title = "Cadangkan & Pulihkan",
                            subtitle = "Ekspor atau impor basis data lokal aplikasi (JSON)",
                            onClick = onBackupRestoreClick
                        )
                    }
                }
            }

            // Section 6: Informasi & Dukungan
            item {
                Text(
                    text = "Informasi & Dukungan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSubtle,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAboutAppDialog = true }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                SettingsTwoToneIconBadge(
                                    iconType = SettingsIconType.ABOUT_APP,
                                    tint = AccentBlue
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        "Tentang Money Tracker",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextWhite,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "Personal Finance Manager v2.33.0",
                                        fontSize = 11.sp,
                                        color = TextMuted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = DarkSurfaceElevated
                                ) {
                                    Text(
                                        text = "v2.33.0",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = AccentBlue,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                    contentDescription = null,
                                    tint = TextSubtle,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        SettingsItemClickable(
                            iconType = SettingsIconType.PRIVACY_POLICY,
                            title = "Kebijakan Privasi",
                            subtitle = "100% Offline-First, data aman di perangkat Anda",
                            onClick = { showPrivacyPolicyDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.FEEDBACK,
                            title = "Saran & Masukan",
                            subtitle = "Bagikan ide dan masukan untuk fitur berikutnya",
                            onClick = { showFeedbackDialog = true }
                        )

                        SettingsItemClickable(
                            iconType = SettingsIconType.SHARE,
                            title = "Bagikan ke Teman",
                            subtitle = "Bagikan aplikasi Money Tracker ke kerabat Anda",
                            onClick = {
                                try {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Money Tracker - Personal Finance Manager")
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "Yuk catat dan kelola keuangan pribadimu dengan mudah menggunakan Money Tracker! Praktis, modern, dan tanpa ribet."
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Bagikan Money Tracker"))
                                } catch (_: Exception) {
                                    android.widget.Toast.makeText(context, "Tidak dapat membagikan aplikasi", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }

            // Section 7: Zona Bahaya / Reset Data
            item {
                Text(
                    text = "Zona Bahaya",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ExpenseRed,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    SettingsItemClickable(
                        iconType = SettingsIconType.RESET_DATA,
                        title = "Reset Data Aplikasi",
                        subtitle = "Hapus semua riwayat transaksi, akun, aset, dan utang",
                        iconTint = ExpenseRed,
                        titleColor = ExpenseRed,
                        onClick = { showResetConfirmDialog = true }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Dialogs
        if (showLanguageDialog) {
            LanguageSelectionDialog(
                currentLanguage = settings.language,
                onDismiss = { showLanguageDialog = false },
                onSelectLanguage = { lang ->
                    viewModel.updateSettings(settings.copy(language = lang))
                    showLanguageDialog = false
                    Toast.makeText(context, "Bahasa diubah ke $lang", Toast.LENGTH_SHORT).show()
                }
            )
        }

        if (showThemeColorDialog) {
            ThemeColorSelectionDialog(
                currentThemeName = settings.themeColorName,
                totalBalance = totalAllBalance,
                monthlyIncome = monthlyIncome,
                monthlyExpense = monthlyExpense,
                onDismiss = { showThemeColorDialog = false },
                onSelectColor = { name ->
                    viewModel.updateSettings(settings.copy(themeColorName = name))
                    AppThemeState.currentAccentColor = getThemeColorByName(name)
                    AppThemeState.currentThemeName = name
                    showThemeColorDialog = false
                    showThemeUpdatedBanner = true
                }
            )
        }

        if (showCurrencyDialog) {
            CurrencySelectionDialog(
                currentCurrency = settings.primaryCurrency,
                onDismiss = { showCurrencyDialog = false },
                onSelectCurrency = { curr ->
                    viewModel.updateSettings(settings.copy(primaryCurrency = curr))
                    showCurrencyDialog = false
                    Toast.makeText(context, "Mata uang utama diatur ke $curr", Toast.LENGTH_SHORT).show()
                }
            )
        }

        if (showExchangeRateDialog) {
            ExchangeRateDialog(
                primaryCurrency = settings.primaryCurrency,
                onDismiss = { showExchangeRateDialog = false }
            )
        }

        if (showMonthlyStartDayDialog) {
            MonthlyStartDayDialog(
                currentDay = settings.monthlyStartDay,
                onDismiss = { showMonthlyStartDayDialog = false },
                onSelectDay = { day ->
                    viewModel.updateSettings(settings.copy(monthlyStartDay = day))
                    showMonthlyStartDayDialog = false
                    Toast.makeText(context, "Siklus bulanan dimulai tanggal $day", Toast.LENGTH_SHORT).show()
                }
            )
        }

        if (showSmartNotificationsDialog) {
            SmartNotificationsDialog(
                settings = settings,
                onSave = { updated ->
                    viewModel.updateSettings(updated)
                    showSmartNotificationsDialog = false
                },
                onDismiss = { showSmartNotificationsDialog = false }
            )
        }

        if (showNavigationOrderDialog) {
            com.example.ui.dialogs.MainMenuOrderSheet(
                viewModel = viewModel,
                onDismiss = { showNavigationOrderDialog = false }
            )
        }

        if (showPasscodeDialog) {
            PasscodeSetupDialog(
                currentPasscode = settings.appPasscode,
                onDismiss = { showPasscodeDialog = false },
                onPasscodeSet = { newPin ->
                    viewModel.updateSettings(settings.copy(passcodeEnabled = true, appPasscode = newPin))
                    showPasscodeDialog = false
                    Toast.makeText(context, "Kode sandi berhasil diatur ke '$newPin'!", Toast.LENGTH_LONG).show()
                }
            )
        }

        if (showFeedbackDialog) {
            FeedbackDialog(
                onDismiss = { showFeedbackDialog = false },
                onSubmit = {
                    showFeedbackDialog = false
                    Toast.makeText(context, "Terima kasih atas saran dan masukan Anda!", Toast.LENGTH_LONG).show()
                }
            )
        }

        if (showAboutAppDialog) {
            AboutAppDialog(
                onDismiss = { showAboutAppDialog = false }
            )
        }

        if (showResetConfirmDialog) {
            ResetDataConfirmDialog(
                onDismiss = { showResetConfirmDialog = false },
                onConfirmReset = { _ ->
                    showResetConfirmDialog = false
                    viewModel.resetAllData(createDefaultWallet = false)
                    Toast.makeText(context, "Semua data berhasil direset. Kembali ke tampilan awal.", Toast.LENGTH_LONG).show()
                }
            )
        }

        if (showManageLabelsDialog) {
            ManageLabelsDialog(
                viewModel = viewModel,
                onDismiss = { showManageLabelsDialog = false }
            )
        }

        if (showManageCategoriesDialog) {
            ManageCategoriesDialog(
                viewModel = viewModel,
                onDismiss = { showManageCategoriesDialog = false }
            )
        }

        if (showRecurringDialog) {
            RecurringTransactionDialog(
                viewModel = viewModel,
                onDismiss = { showRecurringDialog = false }
            )
        }

        if (showManageTemplatesSheet) {
            com.example.ui.dialogs.TemplatePickerSheet(
                templates = settings.transactionTemplates,
                categories = categories,
                isManageMode = true,
                onRenameTemplate = { id, newName ->
                    viewModel.renameTransactionTemplate(id, newName)
                    Toast.makeText(context, "Nama template diperbarui", Toast.LENGTH_SHORT).show()
                },
                onDeleteTemplate = { id ->
                    viewModel.deleteTransactionTemplate(id)
                    Toast.makeText(context, "Template dihapus", Toast.LENGTH_SHORT).show()
                },
                onReorderTemplates = { reordered ->
                    viewModel.reorderTransactionTemplates(reordered)
                },
                onDismiss = { showManageTemplatesSheet = false }
            )
        }

        if (showNumberFormatDialog) {
            NumberFormatDialog(
                currentFormat = settings.numberFormat,
                onDismiss = { showNumberFormatDialog = false },
                onSelectFormat = { fmt ->
                    viewModel.updateSettings(settings.copy(numberFormat = fmt))
                    showNumberFormatDialog = false
                    Toast.makeText(context, "Format angka diubah ke $fmt", Toast.LENGTH_SHORT).show()
                }
            )
        }

        if (showDateFormatDialog) {
            DateFormatDialog(
                currentFormat = settings.dateFormat,
                onDismiss = { showDateFormatDialog = false },
                onSelectFormat = { fmt ->
                    viewModel.updateSettings(settings.copy(dateFormat = fmt))
                    showDateFormatDialog = false
                    Toast.makeText(context, "Format tanggal diubah ke $fmt", Toast.LENGTH_SHORT).show()
                }
            )
        }

        if (showDailyReminderTimeDialog) {
            DailyReminderTimeDialog(
                currentTime = settings.dailyReminderTime,
                onDismiss = { showDailyReminderTimeDialog = false },
                onSelectTime = { time ->
                    viewModel.updateSettings(settings.copy(dailyReminderTime = time))
                    showDailyReminderTimeDialog = false
                    Toast.makeText(context, "Waktu pengingat disimpan: $time", Toast.LENGTH_SHORT).show()
                }
            )
        }

        if (showStartDayOfWeekDialog) {
            StartDayOfWeekDialog(
                currentDay = settings.startDayOfWeek,
                onDismiss = { showStartDayOfWeekDialog = false },
                onSelectDay = { day ->
                    viewModel.updateSettings(settings.copy(startDayOfWeek = day))
                    showStartDayOfWeekDialog = false
                    Toast.makeText(context, "Hari pertama dalam seminggu diatur ke $day", Toast.LENGTH_SHORT).show()
                }
            )
        }

        if (showBudgetWarningDialog) {
            BudgetWarningThresholdDialog(
                currentThreshold = settings.budgetWarningPercent,
                onDismiss = { showBudgetWarningDialog = false },
                onSelectThreshold = { pct ->
                    viewModel.updateSettings(settings.copy(budgetWarningPercent = pct))
                    showBudgetWarningDialog = false
                    Toast.makeText(context, "Ambang batas peringatan anggaran diatur ke $pct%", Toast.LENGTH_SHORT).show()
                }
            )
        }

        if (showSavingsTargetDialog) {
            SavingsTargetDialog(
                currentTarget = settings.targetSavingsPercent,
                onDismiss = { showSavingsTargetDialog = false },
                onSelectTarget = { pct ->
                    viewModel.updateSettings(settings.copy(targetSavingsPercent = pct))
                    showSavingsTargetDialog = false
                    Toast.makeText(context, "Target rasio menabung diatur ke $pct%", Toast.LENGTH_SHORT).show()
                }
            )
        }

        if (showPrivacyPolicyDialog) {
            PrivacyPolicyDialog(
                onDismiss = { showPrivacyPolicyDialog = false }
            )
        }
    }

    AnimatedVisibility(
        visible = showThemeUpdatedBanner,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 16.dp, vertical = 18.dp)
            .testTag("banner_theme_updated")
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF1E7E4E),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Berhasil",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Warna tema berhasil diperbarui!",
                    color = Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
    }
}

@Composable
fun SettingsTwoToneIconBadge(
    iconType: SettingsIconType? = null,
    icon: ImageVector? = null,
    tint: Color = AccentBlue,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = tint.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = modifier.size(32.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            if (iconType != null) {
                SettingsTwoToneIcon(
                    type = iconType,
                    themeColor = tint,
                    modifier = Modifier.size(20.dp)
                )
            } else if (icon != null) {
                Box(
                    modifier = Modifier.size(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(16.dp)
                    )
                    // Fixed yellow two-tone accent detail
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(6.dp)
                    ) {
                        drawCircle(color = FixedYellow, radius = size.minDimension / 2f)
                        drawCircle(color = Color.White, radius = size.minDimension * 0.25f, center = Offset(size.width * 0.35f, size.height * 0.35f))
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsItemClickable(
    iconType: SettingsIconType? = null,
    icon: ImageVector? = null,
    title: String,
    subtitle: String,
    badgeValue: String? = null,
    trailingSwatchColor: Color? = null,
    iconTint: Color = AccentBlue,
    titleColor: Color = TextWhite,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            SettingsTwoToneIconBadge(
                iconType = iconType,
                icon = icon,
                tint = iconTint
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    fontSize = 10.sp,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (trailingSwatchColor != null) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(trailingSwatchColor)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (badgeValue != null) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = DarkSurfaceElevated
                ) {
                    Text(
                        text = badgeValue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .widthIn(max = 120.dp)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = TextSubtle,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
fun SettingsItemSwitch(
    iconType: SettingsIconType? = null,
    icon: ImageVector? = null,
    title: String,
    subtitle: String,
    checked: Boolean,
    iconTint: Color = AccentBlue,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            SettingsTwoToneIconBadge(
                iconType = iconType,
                icon = icon,
                tint = iconTint
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    fontSize = 10.sp,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AccentBlue,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = DarkSurfaceElevated
            )
        )
    }
}

// -------------------------------------------------------------
// Dialogs for Settings Features
// -------------------------------------------------------------

@Composable
fun LanguageSelectionDialog(
    currentLanguage: String,
    onDismiss: () -> Unit,
    onSelectLanguage: (String) -> Unit
) {
    val languages = listOf("Indonesia", "English (US)", "Bahasa Jawa", "Bahasa Sunda")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Bahasa", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                languages.forEach { lang ->
                    val isSelected = currentLanguage.equals(lang, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLanguage(lang) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectLanguage(lang) },
                            colors = RadioButtonDefaults.colors(selectedColor = AccentBlue)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(lang, color = if (isSelected) AccentBlue else TextWhite, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = TextMuted)
            }
        },
        containerColor = DarkSurface
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ThemeColorSelectionDialog(
    currentThemeName: String,
    totalBalance: Double = 0.0,
    monthlyIncome: Double = 0.0,
    monthlyExpense: Double = 0.0,
    onDismiss: () -> Unit,
    onSelectColor: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var previewOption by remember(currentThemeName) {
        mutableStateOf(findThemeColorOption(currentThemeName))
    }
    val previewColor = previewOption.color
    val previewIconTone = resolveUniformQuickIconTone(previewColor)
    val applyTextColor = contrastingContentColor(previewColor)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (AppThemeState.isDarkMode) Color(0xFF15171C) else Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 38.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(TextSubtle.copy(alpha = 0.45f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 14.dp)
        ) {
            // Header
            Text(
                text = "Pilih Warna Tema",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Pratinjau warna, lalu terapkan ke seluruh aplikasi.",
                fontSize = 12.5.sp,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            // Live Interactive Preview Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, previewColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("theme_preview_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(getBalanceCardGradient(previewColor))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Total Saldo",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.78f),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = CurrencyHelper.formatRupiah(totalBalance),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.24f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(IncomeGreen.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowDownward,
                                            contentDescription = null,
                                            tint = IncomeGreen,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Pemasukan",
                                        fontSize = 10.5.sp,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = CurrencyHelper.formatRupiah(monthlyIncome),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IncomeGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.24f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(ExpenseRed.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ArrowUpward,
                                            contentDescription = null,
                                            tint = ExpenseRed,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Pengeluaran",
                                        fontSize = 10.5.sp,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = CurrencyHelper.formatRupiah(monthlyExpense),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ExpenseRed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // 5 Quick Action Icons Preview Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val quickItems: List<Pair<String, @Composable () -> Unit>> = listOf(
                            "Anggaran" to { AnggaranTwoToneIcon(themeColor = previewIconTone, modifier = Modifier.size(20.dp)) },
                            "Perencana" to { PerencanaTwoToneIcon(themeColor = previewIconTone, modifier = Modifier.size(20.dp)) },
                            "Acara" to { AcaraTwoToneIcon(themeColor = previewIconTone, modifier = Modifier.size(20.dp)) },
                            "Aset" to { AsetTwoToneIcon(themeColor = previewIconTone, modifier = Modifier.size(20.dp)) },
                            "Tabungan" to { TabunganTwoToneIcon(themeColor = previewIconTone, modifier = Modifier.size(20.dp)) }
                        )
                        quickItems.forEach { (label, iconContent) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Black.copy(alpha = 0.28f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    iconContent()
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = label,
                                        fontSize = 9.sp,
                                        color = Color.White.copy(alpha = 0.88f),
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Selected Theme Label Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("theme_preview_selected_label")
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(previewColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = previewOption.name,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = previewOption.group,
                    fontSize = 11.5.sp,
                    color = TextMuted,
                    fontWeight = FontWeight.Medium
                )
            }

            // Grouped Color Swatches
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThemeColorGroups.forEach { (groupName, options) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = groupName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = TextMuted
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            options.forEach { option ->
                                val isSelected = previewOption.name.equals(option.name, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .then(
                                            if (isSelected) {
                                                Modifier
                                                    .border(2.dp, TextWhite, RoundedCornerShape(14.dp))
                                                    .padding(3.dp)
                                            } else Modifier
                                        )
                                        .clip(RoundedCornerShape(if (isSelected) 11.dp else 14.dp))
                                        .background(option.color)
                                        .clickable { previewOption = option }
                                        .testTag("swatch_theme_${option.name}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "${option.name} dipilih",
                                            tint = contrastingContentColor(option.color),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Apply Theme CTA Button
            Button(
                onClick = { onSelectColor(previewOption.name) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = previewColor,
                    contentColor = applyTextColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_apply_theme")
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Terapkan Tema",
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            TextButton(
                onClick = {
                    if (!previewOption.name.equals(currentThemeName, ignoreCase = true)) {
                        previewOption = findThemeColorOption(currentThemeName)
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_revert_theme")
            ) {
                Text(
                    text = "Kembali ke $currentThemeName",
                    fontSize = 13.sp,
                    color = TextMuted,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CurrencySelectionDialog(
    currentCurrency: String,
    onDismiss: () -> Unit,
    onSelectCurrency: (String) -> Unit
) {
    val currencies = listOf(
        Pair("IDR", "Rupiah Indonesia (Rp)"),
        Pair("USD", "US Dollar ($)"),
        Pair("EUR", "Euro (€)"),
        Pair("SGD", "Singapore Dollar (S$)"),
        Pair("MYR", "Malaysian Ringgit (RM)"),
        Pair("JPY", "Japanese Yen (¥)")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mata Uang Utama", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                currencies.forEach { (code, desc) ->
                    val isSelected = currentCurrency.equals(code, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectCurrency(code) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectCurrency(code) },
                            colors = RadioButtonDefaults.colors(selectedColor = AccentBlue)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(code, fontWeight = FontWeight.Bold, color = if (isSelected) AccentBlue else TextWhite, fontSize = 14.sp)
                            Text(desc, color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextMuted)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun ExchangeRateDialog(
    primaryCurrency: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val rates = remember {
        listOf(
            Triple("USD / IDR", "Rp 15.850", "US Dollar"),
            Triple("SGD / IDR", "Rp 11.950", "Singapore Dollar"),
            Triple("EUR / IDR", "Rp 17.200", "Euro"),
            Triple("MYR / IDR", "Rp 3.580", "Malaysian Ringgit"),
            Triple("JPY / IDR", "Rp 103", "Japanese Yen")
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kurs Pasangan Mata Uang", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Kurs referensi acuan untuk konversi nilai akun valuta asing ke $primaryCurrency:",
                    color = TextMuted,
                    fontSize = 12.sp
                )
                rates.forEach { (pair, rate, name) ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pair, fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(name, color = TextMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(rate, fontWeight = FontWeight.SemiBold, color = AccentBlue, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    Toast.makeText(context, "Kurs berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Perbarui Kurs", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = TextMuted)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun MonthlyStartDayDialog(
    currentDay: Int,
    onDismiss: () -> Unit,
    onSelectDay: (Int) -> Unit
) {
    var selectedDay by remember { mutableIntStateOf(currentDay) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tanggal Mulai Siklus", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Sesuaikan tanggal awal siklus bulanan Anda (misal tanggal gajian):",
                    color = TextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (selectedDay > 1) selectedDay-- }
                    ) {
                        Text("-", fontSize = 24.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurfaceElevated,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "Tanggal $selectedDay",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = AccentBlue,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    IconButton(
                        onClick = { if (selectedDay < 31) selectedDay++ }
                    ) {
                        Text("+", fontSize = 24.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSelectDay(selectedDay) },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextMuted)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun SmartNotificationsDialog(
    settings: com.example.data.model.UserSettings,
    onSave: (com.example.data.model.UserSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var dailyReminder by remember(settings) { mutableStateOf(settings.dailyReminderEnabled) }
    var budgetAlert by remember(settings) { mutableStateOf(settings.budgetAlert) }
    var billReminder by remember(settings) { mutableStateOf(settings.billReminder) }
    var saveReminder by remember(settings) { mutableStateOf(settings.saveReminder) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Smart Notifications", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Notifikasi cerdas untuk membantu kestabilan finansial:", color = TextMuted, fontSize = 12.sp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pengingat Catat Harian", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Notifikasi harian pukul ${settings.dailyReminderTime} untuk mencatat transaksi", color = TextMuted, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(checked = dailyReminder, onCheckedChange = { dailyReminder = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Peringatan Batas Anggaran", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Peringatan saat pemakaian mencapai ${settings.budgetWarningPercent}% anggaran", color = TextMuted, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(checked = budgetAlert, onCheckedChange = { budgetAlert = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pengingat Tagihan & Berulang", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Notifikasi sebelum tanggal jatuh tempo transaksi rutin", color = TextMuted, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(checked = billReminder, onCheckedChange = { billReminder = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pengingat Tabungan & Payday", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Dorongan rutin untuk mencapai target tabungan Anda", color = TextMuted, fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(checked = saveReminder, onCheckedChange = { saveReminder = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        settings.copy(
                            dailyReminderEnabled = dailyReminder,
                            budgetAlert = budgetAlert,
                            billReminder = billReminder,
                            saveReminder = saveReminder
                        )
                    )
                    Toast.makeText(context, "Pengaturan notifikasi disimpan", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Simpan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextMuted)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun MainMenuOrderDialog(onDismiss: () -> Unit) {
    val items = listOf("Dashboard", "Ringkasan", "Transaksi", "Akun", "Perencana")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Menu Navigasi Utama", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Semua tab navigasi aktif di bilah navigasi bawah:", color = TextMuted, fontSize = 12.sp)
                items.forEachIndexed { idx, name ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DarkSurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("${idx + 1}.", color = AccentBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(name, color = TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = IncomeGreen, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)) {
                Text("Tutup", color = Color.White)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun PasscodeSetupDialog(
    currentPasscode: String = "",
    onDismiss: () -> Unit,
    onPasscodeSet: (String) -> Unit
) {
    var pin by remember { mutableStateOf(currentPasscode) }
    var pinConfirm by remember { mutableStateOf(currentPasscode) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur Kode Sandi PIN", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Masukkan 4 digit PIN untuk mengamankan aplikasi Money Tracker:", color = TextMuted, fontSize = 12.sp)

                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pin = it },
                    label = { Text("PIN (4 Digit)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = DarkSurfaceElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = pinConfirm,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pinConfirm = it },
                    label = { Text("Konfirmasi PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = DarkSurfaceElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(errorMsg ?: "", color = ExpenseRed, fontSize = 11.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pin.length < 4) {
                        errorMsg = "PIN harus terdiri dari 4 digit angka"
                    } else if (pin != pinConfirm) {
                        errorMsg = "Konfirmasi PIN tidak cocok"
                    } else {
                        onPasscodeSet(pin)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Simpan PIN", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextMuted)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun FeedbackDialog(
    onDismiss: () -> Unit,
    onSubmit: () -> Unit
) {
    var rating by remember { mutableIntStateOf(5) }
    var feedbackText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Saran & Masukan", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Beri penilaian pengalaman Anda menggunakan Money Tracker:", color = TextMuted, fontSize = 12.sp)

                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { rating = star }) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (star <= rating) Color(0xFFFBBF24) else DarkSurfaceElevated,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    label = { Text("Tulis ide atau saran Anda") },
                    placeholder = { Text("Contoh: Tambahkan ekspor laporan PDF...") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = DarkSurfaceElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Kirim Masukan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextMuted)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun AboutAppDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier.size(80.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "Logo Money Tracker",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Money Tracker", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Personal Finance Manager", color = TextMuted, fontSize = 12.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Money Tracker adalah aplikasi pencatatan keuangan pribadi modern untuk memantau transaksi harian, mengelola portofolio aset, anggaran bulanan, serta perencanaan arus kas secara presisi.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkCardBorder.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Versi", color = TextMuted, fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("2.33.0 (Build 2026.10)", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Penyimpanan", color = TextMuted, fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Offline-First Storage", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Keamanan", color = TextMuted, fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("100% Data Lokal Perangkat", color = IncomeGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tutup", color = Color.White)
            }
        },
        containerColor = DarkSurface
    )
}

// REQUIREMENT 4: RESET DATA CONFIRMATION DIALOG
@Composable
fun ResetDataConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmReset: (keepDefaultWallet: Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = ExpenseRed, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset Semua Data?", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Apakah Anda yakin ingin menghapus semua inputan? Semua transaksi, akun dompet, portofolio aset, catatan utang, anggaran, tagihan, dan perencanaan keuangan akan dihapus secara permanen.",
                    color = TextMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ExpenseRed.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "⚠️ Tindakan ini tidak dapat dibatalkan. Setelah reset, aplikasi akan kembali ke tampilan Selamat Datang untuk pengaturan ulang.",
                        color = ExpenseRed,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmReset(false) },
                colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed)
            ) {
                Text("Hapus Semua Data", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextMuted)
            }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun NumberFormatDialog(
    currentFormat: String,
    onDismiss: () -> Unit,
    onSelectFormat: (String) -> Unit
) {
    val formats = listOf(
        Pair("1.000.000 (Titik)", "Format standar Indonesia (Contoh: Rp 2.500.000)"),
        Pair("1,000,000 (Koma)", "Format internasional (Contoh: Rp 2,500,000)"),
        Pair("1 000 000 (Spasi)", "Format pemisah spasi (Contoh: Rp 2 500 000)"),
        Pair("Ringkas (1jt / 1.5M)", "Tampilan singkatan nominal (Contoh: Rp 2.5jt)")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Format Angka", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pilih gaya pemisah ribuan dan desimal:", color = TextMuted, fontSize = 12.sp)
                formats.forEach { (formatKey, description) ->
                    val isSelected = currentFormat == formatKey
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) AccentBlue.copy(alpha = 0.15f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectFormat(formatKey) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelectFormat(formatKey) },
                                colors = RadioButtonDefaults.colors(selectedColor = AccentBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(formatKey, color = if (isSelected) AccentBlue else TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(description, color = TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", color = TextMuted) }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun DateFormatDialog(
    currentFormat: String,
    onDismiss: () -> Unit,
    onSelectFormat: (String) -> Unit
) {
    val formats = listOf(
        Pair("DD/MM/YYYY", "Contoh: 28/10/2026"),
        Pair("DD MMM YYYY", "Contoh: 28 Okt 2026"),
        Pair("YYYY-MM-DD", "Contoh: 2026-10-28 (ISO)"),
        Pair("D MMMM YYYY", "Contoh: 28 Oktober 2026")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Format Tanggal", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pilih format tampilan tanggal di daftar transaksi dan laporan:", color = TextMuted, fontSize = 12.sp)
                formats.forEach { (formatKey, example) ->
                    val isSelected = currentFormat.equals(formatKey, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) AccentBlue.copy(alpha = 0.15f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectFormat(formatKey) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelectFormat(formatKey) },
                                colors = RadioButtonDefaults.colors(selectedColor = AccentBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(formatKey, color = if (isSelected) AccentBlue else TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(example, color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", color = TextMuted) }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun DailyReminderTimeDialog(
    currentTime: String,
    onDismiss: () -> Unit,
    onSelectTime: (String) -> Unit
) {
    val presetTimes = listOf(
        Pair("07:00", "Pagi (Memulai hari)"),
        Pair("12:30", "Siang (Setelah makan siang)"),
        Pair("18:30", "Sore (Pulang kerja)"),
        Pair("20:00", "Malam (Rekomendasi evaluasi)"),
        Pair("21:30", "Malam (Sebelum tidur)")
    )
    var customTimeInput by remember { mutableStateOf(currentTime) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Waktu Pengingat Harian", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pilih waktu notifikasi harian untuk mencatat pengeluaran Anda:", color = TextMuted, fontSize = 12.sp)

                presetTimes.forEach { (timeVal, desc) ->
                    val isSelected = currentTime == timeVal
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) AccentBlue.copy(alpha = 0.15f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTime(timeVal) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { onSelectTime(timeVal) },
                                    colors = RadioButtonDefaults.colors(selectedColor = AccentBlue)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(timeVal, color = if (isSelected) AccentBlue else TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(desc, color = TextMuted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = customTimeInput,
                    onValueChange = { if (it.length <= 5) customTimeInput = it },
                    label = { Text("Atur Jam Manual (HH:mm)") },
                    placeholder = { Text("Contoh: 19:45") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = DarkSurfaceElevated
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customTimeInput.isNotBlank()) onSelectTime(customTimeInput)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text("Terapkan", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextMuted) }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun StartDayOfWeekDialog(
    currentDay: String,
    onDismiss: () -> Unit,
    onSelectDay: (String) -> Unit
) {
    val options = listOf(
        Pair("Senin", "Standar Indonesia & ISO 8601 (Hari kerja awal)"),
        Pair("Minggu", "Standar Kalender Tradisional / AS")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hari Pertama Mingguan", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pilih hari awal pada tampilan Kalender dan Ringkasan mingguan:", color = TextMuted, fontSize = 12.sp)
                options.forEach { (day, desc) ->
                    val isSelected = currentDay.equals(day, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) AccentBlue.copy(alpha = 0.15f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectDay(day) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelectDay(day) },
                                colors = RadioButtonDefaults.colors(selectedColor = AccentBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(day, color = if (isSelected) AccentBlue else TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(desc, color = TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", color = TextMuted) }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun BudgetWarningThresholdDialog(
    currentThreshold: Int,
    onDismiss: () -> Unit,
    onSelectThreshold: (Int) -> Unit
) {
    val thresholds = listOf(
        Pair(50, "Peringatan Dini (50% anggaran terpakai)"),
        Pair(70, "Peringatan Waspada (70% anggaran terpakai)"),
        Pair(80, "Standar Money Tracker (80% anggaran terpakai)"),
        Pair(90, "Peringatan Kritis (90% anggaran terpakai)")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ambang Peringatan Anggaran", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Aplikasi akan memunculkan tanda waspada saat pengeluaran kategori mencapai:", color = TextMuted, fontSize = 12.sp)
                thresholds.forEach { (pct, desc) ->
                    val isSelected = currentThreshold == pct
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) AccentBlue.copy(alpha = 0.15f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) AccentBlue else DarkCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectThreshold(pct) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelectThreshold(pct) },
                                colors = RadioButtonDefaults.colors(selectedColor = AccentBlue)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("$pct%", color = if (isSelected) AccentBlue else TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(desc, color = TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", color = TextMuted) }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun SavingsTargetDialog(
    currentTarget: Int,
    onDismiss: () -> Unit,
    onSelectTarget: (Int) -> Unit
) {
    val targets = listOf(
        Pair(10, "10% dari penghasilan (Permulaan yang baik)"),
        Pair(20, "20% dari penghasilan (Standar 50/30/20 ideal)"),
        Pair(30, "30% dari penghasilan (Penghemat agresif)"),
        Pair(50, "50% dari penghasilan (Pecinta gaya hidup FIRE)")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Target Rasio Menabung", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Target rasio menabung bulanan yang dipantau pada kartu ringkasan:", color = TextMuted, fontSize = 12.sp)
                targets.forEach { (pct, desc) ->
                    val isSelected = currentTarget == pct
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) IncomeGreen.copy(alpha = 0.15f) else DarkSurfaceElevated,
                        border = BorderStroke(1.dp, if (isSelected) IncomeGreen else DarkCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTarget(pct) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelectTarget(pct) },
                                colors = RadioButtonDefaults.colors(selectedColor = IncomeGreen)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("$pct%", color = if (isSelected) IncomeGreen else TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(desc, color = TextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup", color = TextMuted) }
        },
        containerColor = DarkSurface
    )
}

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Policy, contentDescription = null, tint = IncomeGreen, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Kebijakan Privasi", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = IncomeGreen.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "100% Offline-First: Seluruh data keuangan Anda disimpan secara lokal di memori internal perangkat ini.",
                        color = IncomeGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Text("1. Kepemilikan Data Penuh", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "Money Tracker tidak memiliki server pihak ketiga yang mengumpulkan, membaca, atau menjual data transaksi, nominal saldo, riwayat akun dompet, maupun portofolio aset Anda.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )

                Text("2. Pencadangan Mandiri", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "Anda dapat mengekspor seluruh basis data ke dalam file JSON terenkripsi atau spreadsheet CSV/Excel kapan saja melalui menu Cadangkan & Pulihkan.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )

                Text("3. Keamanan Tambahan", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "Untuk melindungi privasi layar dari orang lain di sekitar Anda, aktifkan PIN Kode Sandi Aplikasi dan Mode Privasi Sembunyikan Saldo.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)) {
                Text("Saya Mengerti", color = Color.White)
            }
        },
        containerColor = DarkSurface
    )
}
