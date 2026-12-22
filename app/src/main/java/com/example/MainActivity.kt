package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppTab
import com.example.model.TransactionType
import com.example.ui.components.FloatingBottomNavigationBar
import com.example.ui.components.FloatingToastBanner
import com.example.ui.components.FullCalendarPickerDialog
import com.example.ui.components.HesabyarNavigationRail
import com.example.ui.components.MiniCalculatorDialog
import com.example.ui.components.TransactionEntryBottomSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmsImportScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.AppCanvas
import com.example.ui.theme.HesabyarTheme
import com.example.util.GoogleDriveUploader
import com.example.viewmodel.DriveExportFormat
import com.example.viewmodel.HesabyarViewModel
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  private val viewModel: HesabyarViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      HesabyarTheme {
        HesabyarApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun HesabyarApp(viewModel: HesabyarViewModel) {
  val context = LocalContext.current
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val summary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
  val filteredTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
  val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
  val ledgerFilter by viewModel.ledgerFilter.collectAsStateWithLifecycle()
  val selectedYearMonth by viewModel.selectedYearMonth.collectAsStateWithLifecycle()
  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val smsInput by viewModel.smsInputText.collectAsStateWithLifecycle()
  val smsQueue by viewModel.smsQueue.collectAsStateWithLifecycle()
  val isDashboardLoading by viewModel.isDashboardLoading.collectAsStateWithLifecycle()
  val isLedgerLoading by viewModel.isLedgerLoading.collectAsStateWithLifecycle()
  val isSmsScanning by viewModel.isSmsScanning.collectAsStateWithLifecycle()
  val smsPermissionGranted by viewModel.smsPermissionGranted.collectAsStateWithLifecycle()
  val lastScanStats by viewModel.lastScanStats.collectAsStateWithLifecycle()
  val showEntrySheet by viewModel.showEntrySheet.collectAsStateWithLifecycle()
  val defaultEntryType by viewModel.defaultEntryType.collectAsStateWithLifecycle()
  val editingTransaction by viewModel.editingTransaction.collectAsStateWithLifecycle()
  val showCalculator by viewModel.showCalculatorModal.collectAsStateWithLifecycle()
  val showCalendarPicker by viewModel.showCalendarPicker.collectAsStateWithLifecycle()
  val isDriveUploading by viewModel.isDriveUploading.collectAsStateWithLifecycle()
  val undoEvent by viewModel.undoEvent.collectAsStateWithLifecycle()

  var activeToast by remember { mutableStateOf<String?>(null) }
  var prefilledCalcAmount by remember { mutableStateOf<Long?>(null) }
  var pendingDriveFormat by remember { mutableStateOf<DriveExportFormat?>(null) }
  var inMemoryDriveToken by remember { mutableStateOf<String?>(null) }
  var measuredBottomNavHeight by remember { mutableStateOf(88.dp) }
  var measuredStickySummaryHeight by remember { mutableStateOf(0.dp) }

  fun clearCachedDriveToken(@Suppress("UNUSED_PARAMETER") token: String) {
    inMemoryDriveToken = null
  }

  val driveAuthLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartIntentSenderForResult()
  ) { activityResult ->
    val format = pendingDriveFormat ?: DriveExportFormat.AI_MARKDOWN
    pendingDriveFormat = null
    if (activityResult.resultCode != Activity.RESULT_OK || activityResult.data == null) {
      viewModel.notifyMessage("مجوز گوگل درایو لغو شد")
      return@rememberLauncherForActivityResult
    }
    try {
      val authResult = Identity.getAuthorizationClient(context)
        .getAuthorizationResultFromIntent(activityResult.data)
      val token = authResult.accessToken
      if (!token.isNullOrBlank()) {
        inMemoryDriveToken = token
        viewModel.markDriveConnected()
        viewModel.uploadReportToDrive(
          accessToken = token,
          format = format,
          onAuthExpired = { expired -> clearCachedDriveToken(expired) }
        )
      } else {
        viewModel.notifyMessage("توکن دسترسی گوگل درایو دریافت نشد")
      }
    } catch (e: ApiException) {
      viewModel.notifyMessage("خطا در ورود به درایو (کد ${e.statusCode}). از ذخیره دستی استفاده کنید.")
    }
  }

  fun authorizeAndUploadToDrive(format: DriveExportFormat) {
    val authRequest = AuthorizationRequest.builder()
      .setRequestedScopes(listOf(Scope(GoogleDriveUploader.DRIVE_FILE_SCOPE)))
      .build()
    Identity.getAuthorizationClient(context)
      .authorize(authRequest)
      .addOnSuccessListener { result ->
        if (result.hasResolution() && result.pendingIntent != null) {
          pendingDriveFormat = format
          driveAuthLauncher.launch(
            IntentSenderRequest.Builder(result.pendingIntent!!.intentSender).build()
          )
        } else {
          val token = result.accessToken
          if (!token.isNullOrBlank()) {
            inMemoryDriveToken = token
            viewModel.markDriveConnected()
            viewModel.uploadReportToDrive(
              accessToken = token,
              format = format,
              onAuthExpired = { expired -> clearCachedDriveToken(expired) }
            )
          } else {
            viewModel.notifyMessage("دریافت مجوز گوگل درایو انجام نشد")
          }
        }
      }
      .addOnFailureListener { err ->
        viewModel.notifyMessage(
          "گوگل درایو در دسترس نیست (${err.localizedMessage ?: "خطا"}). از ذخیره دستی استفاده کنید."
        )
      }
  }

  val smsPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    viewModel.onSmsPermissionResult(granted, context)
  }

  LaunchedEffect(Unit) {
    val alreadyGranted = ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.READ_SMS
    ) == PackageManager.PERMISSION_GRANTED
    if (alreadyGranted) {
      viewModel.onSmsPermissionResult(true, context)
    } else {
      smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
    }
  }

  LaunchedEffect(Unit) {
    viewModel.toastMessage.collect { msg -> activeToast = msg }
  }

  LaunchedEffect(activeToast) {
    if (activeToast != null) {
      delay(2600L)
      activeToast = null
    }
  }

  LaunchedEffect(undoEvent) {
    if (undoEvent != null) {
      delay(4500L)
      viewModel.dismissUndo()
    }
  }

  val csvExportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/csv")
  ) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { stream ->
          stream.write(viewModel.buildCsvExport().toByteArray(Charsets.UTF_8))
        }
        viewModel.notifyMessage("فایل CSV ذخیره شد (تومان)")
      }.onFailure {
        viewModel.notifyMessage("خطا در ذخیره فایل CSV")
      }
    }
  }

  val jsonExportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json")
  ) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { stream ->
          stream.write(viewModel.buildJsonExport().toByteArray(Charsets.UTF_8))
        }
        viewModel.notifyMessage("پشتیبان JSON ذخیره شد")
      }.onFailure {
        viewModel.notifyMessage("خطا در ذخیره فایل پشتیبان")
      }
    }
  }

  val jsonImportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      runCatching {
        val text = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
          it.readText()
        }.orEmpty()
        viewModel.importJsonBackup(text)
      }.onFailure {
        viewModel.notifyMessage("خطا در باز کردن فایل پشتیبان")
      }
    }
  }

  if (currentTab != AppTab.DASHBOARD) {
    BackHandler { viewModel.selectTab(AppTab.DASHBOARD) }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(AppCanvas)
  ) {
    val useNavigationRail = maxWidth >= 600.dp
    val effectiveBottomNavClearance = if (useNavigationRail) 0.dp else measuredBottomNavHeight
    val stickyHeightForCurrentTab = if (currentTab == AppTab.TRANSACTIONS) measuredStickySummaryHeight else 0.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (useNavigationRail) {
        HesabyarNavigationRail(
          currentTab = currentTab,
          smsBadgeCount = smsQueue.size,
          onSelectTab = viewModel::selectTab,
          onFabClick = {
            prefilledCalcAmount = null
            viewModel.openNewEntrySheet(TransactionType.EXPENSE)
          }
        )
      }

      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxSize(),
        contentAlignment = Alignment.TopCenter
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = if (useNavigationRail) 980.dp else 560.dp)
            .statusBarsPadding()
            .displayCutoutPadding()
        ) {
          val stateHolder = rememberSaveableStateHolder()
          stateHolder.SaveableStateProvider(key = currentTab.route) {
            when (currentTab) {
              AppTab.DASHBOARD -> DashboardScreen(
                summary = summary,
                isLoading = isDashboardLoading,
                bottomOverlayClearance = effectiveBottomNavClearance,
                onOpenCalendarPicker = viewModel::openCalendarPicker,
                onSelectRange = viewModel::selectRange,
                onRegisterExpense = {
                  prefilledCalcAmount = null
                  viewModel.openNewEntrySheet(TransactionType.EXPENSE)
                },
                onRegisterIncome = {
                  prefilledCalcAmount = null
                  viewModel.openNewEntrySheet(TransactionType.INCOME)
                },
                onOpenCalculator = viewModel::openCalculator,
                onViewAllTransactions = { viewModel.selectTab(AppTab.TRANSACTIONS) },
                onViewByType = viewModel::openTransactionsFiltered,
                onSelectCategory = viewModel::filterLedgerByCategory,
                onEditTransaction = viewModel::openEditEntrySheet,
                onOpenSmsImport = { viewModel.selectTab(AppTab.SMS_IMPORT) }
              )

              AppTab.TRANSACTIONS -> TransactionsScreen(
                transactions = filteredTransactions,
                filterState = ledgerFilter,
                isLoading = isLedgerLoading,
                selectedYear = selectedYearMonth.first,
                selectedMonth = selectedYearMonth.second,
                bottomNavHeight = effectiveBottomNavClearance,
                onStickySummaryMeasured = { measuredStickySummaryHeight = it },
                onBack = { viewModel.selectTab(AppTab.DASHBOARD) },
                onOpenCalendarPicker = viewModel::openCalendarPicker,
                onClearDayFilter = viewModel::clearDayFilter,
                onSearchChange = viewModel::updateSearchQuery,
                onTypeFilterChange = viewModel::updateTypeFilter,
                onCategoryFilterChange = viewModel::updateCategoryFilter,
                onToggleMonthFilter = viewModel::toggleMonthFilter,
                onResetFilters = viewModel::resetLedgerFilters,
                onViewModeChange = viewModel::setViewMode,
                onEdit = viewModel::openEditEntrySheet,
                onDelete = viewModel::deleteTransactionWithUndo
              )

              AppTab.SMS_IMPORT -> SmsImportScreen(
                smsInput = smsInput,
                hasSmsPermission = smsPermissionGranted,
                isScanning = isSmsScanning,
                lastScanStats = lastScanStats,
                queue = smsQueue,
                bottomOverlayClearance = effectiveBottomNavClearance,
                onBack = { viewModel.selectTab(AppTab.DASHBOARD) },
                onRequestSmsPermission = { smsPermissionLauncher.launch(Manifest.permission.READ_SMS) },
                onScanInbox = { viewModel.scanDeviceSmsInbox(context) },
                onSmsInputChange = viewModel::updateSmsInput,
                onInsertSample = viewModel::insertSampleSms,
                onParseClick = viewModel::parseSmsInput,
                onUpdateItem = viewModel::updateQueuedSms,
                onDismissItem = viewModel::dismissQueuedSms,
                onSaveSingle = viewModel::saveSingleQueuedSms,
                onSaveAll = viewModel::saveAllQueuedSms
              )

              AppTab.SETTINGS -> SettingsScreen(
                preferences = preferences,
                totalTransactionsCount = allTransactions.size,
                hasSmsPermission = smsPermissionGranted,
                isDriveUploading = isDriveUploading,
                bottomOverlayClearance = effectiveBottomNavClearance,
                onBack = { viewModel.selectTab(AppTab.DASHBOARD) },
                onSaveBudget = viewModel::updateMonthlyBudget,
                onOpenCalculator = viewModel::openCalculator,
                onRequestSmsPermission = { smsPermissionLauncher.launch(Manifest.permission.READ_SMS) },
                onOpenSmsScanner = { viewModel.selectTab(AppTab.SMS_IMPORT) },
                onUploadAiReportToDrive = {
                  authorizeAndUploadToDrive(DriveExportFormat.AI_MARKDOWN)
                },
                onUploadCsvToDrive = {
                  authorizeAndUploadToDrive(DriveExportFormat.CSV)
                },
                onSaveViaFilePicker = {
                  csvExportLauncher.launch("hesabyar_drive_report_${selectedYearMonth.first}_${selectedYearMonth.second}.csv")
                },
                onDisconnectDrive = {
                  inMemoryDriveToken?.let { clearCachedDriveToken(it) }
                  viewModel.disconnectDrive()
                },
                onShareAiReport = {
                  val report = viewModel.buildAiMonthlyReport()
                  val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "گزارش ماهانه حسابیار (تومان)")
                    putExtra(Intent.EXTRA_TEXT, report)
                  }
                  context.startActivity(Intent.createChooser(sendIntent, "ارسال گزارش به Gemini، Dots یا گوگل درایو"))
                },
                onExportCsv = {
                  csvExportLauncher.launch("hesabyar_report_${selectedYearMonth.first}_${selectedYearMonth.second}.csv")
                },
                onExportJson = {
                  jsonExportLauncher.launch("hesabyar_backup_${selectedYearMonth.first}_${selectedYearMonth.second}.json")
                },
                onImportJson = {
                  jsonImportLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                onResetDemoData = viewModel::resetToDemoData
              )
            }
          }

          // Coordinated bottom overlays: toast sits cleanly above sticky summary and bottom nav without overlap
          Column(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .then(if (useNavigationRail) Modifier.navigationBarsPadding() else Modifier)
              .padding(bottom = effectiveBottomNavClearance + stickyHeightForCurrentTab + 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            FloatingToastBanner(
              message = undoEvent?.message ?: activeToast,
              undoLabel = if (undoEvent != null) "بازگردانی" else null,
              onUndo = if (undoEvent != null) viewModel::undoDelete else null,
              onDismiss = {
                if (undoEvent != null) viewModel.dismissUndo() else activeToast = null
              }
            )
          }

          if (!useNavigationRail) {
            FloatingBottomNavigationBar(
              currentTab = currentTab,
              smsBadgeCount = smsQueue.size,
              onSelectTab = viewModel::selectTab,
              onFabClick = {
                prefilledCalcAmount = null
                viewModel.openNewEntrySheet(TransactionType.EXPENSE)
              },
              onHeightMeasured = { measuredBottomNavHeight = it },
              modifier = Modifier.align(Alignment.BottomCenter)
            )
          }
        }
      }
    }
  }

  if (showCalendarPicker) {
    FullCalendarPickerDialog(
      initialYear = selectedYearMonth.first,
      initialMonth = selectedYearMonth.second,
      daysWithActivity = summary.daysWithActivity,
      onDismiss = viewModel::closeCalendarPicker,
      onSelectMonth = { y, m -> viewModel.jumpToMonth(y, m) },
      onSelectDay = { y, m, d -> viewModel.jumpToDay(y, m, d) }
    )
  }

  if (showEntrySheet) {
    TransactionEntryBottomSheet(
      editingItem = editingTransaction,
      defaultType = defaultEntryType,
      prefilledAmount = prefilledCalcAmount,
      defaultYear = selectedYearMonth.first,
      defaultMonth = selectedYearMonth.second,
      onDismiss = {
        prefilledCalcAmount = null
        viewModel.closeEntrySheet()
      },
      onSave = { item ->
        prefilledCalcAmount = null
        viewModel.saveTransaction(item)
      },
      onDelete = { item ->
        prefilledCalcAmount = null
        viewModel.closeEntrySheet()
        viewModel.deleteTransactionWithUndo(item)
      }
    )
  }

  if (showCalculator) {
    MiniCalculatorDialog(
      onDismiss = viewModel::closeCalculator,
      onUseAmount = { computedAmount ->
        viewModel.closeCalculator()
        prefilledCalcAmount = computedAmount
        viewModel.openNewEntrySheet(TransactionType.EXPENSE)
      }
    )
  }
}
