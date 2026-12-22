package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import com.example.data.AppDatabase
import com.example.data.SettingsRepository
import com.example.data.TransactionRepository
import com.example.data.UserPreferences
import com.example.model.AppTab
import com.example.model.CategoryBreakdownItem
import com.example.model.CategoryHealthSignal
import com.example.model.DailySpendPoint
import com.example.model.DashboardRange
import com.example.model.DayPaceStatus
import com.example.model.ExpenseCategory
import com.example.model.LedgerViewMode
import com.example.model.PaceState
import com.example.model.ParsedSmsItem
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.TypeFilter
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.WarningAmber
import com.example.util.BackupExporter
import com.example.util.CurrencyUtils
import com.example.util.DriveUploadResult
import com.example.util.GoogleDriveUploader
import com.example.util.JalaliCalendar
import com.example.util.SmsInboxReader
import com.example.util.SmsParser
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DriveExportFormat {
  AI_MARKDOWN,
  CSV
}

@Immutable
data class DashboardSummary(
  val selectedYear: Int,
  val selectedMonth: Int,
  val selectedRange: DashboardRange,
  val totalIncome: Long,
  val totalExpense: Long,
  val netBalance: Long,
  val budgetToman: Long,
  val budgetProgress: Float,
  val savingsScore: Int,
  val dailyAvgExpense: Long,
  val dailyTarget: Long,
  val categoryBreakdown: List<CategoryBreakdownItem>,
  val healthSignals: List<CategoryHealthSignal>,
  val dailyActivityPoints: List<DailySpendPoint>,
  val paceStatuses: List<DayPaceStatus>,
  val recentTransactions: List<TransactionItem>,
  val transactionCount: Int,
  val daysWithActivity: Set<Int>
)

@Immutable
data class UndoEvent(
  val item: TransactionItem,
  val message: String
)

@Immutable
data class LedgerFilterState(
  val searchQuery: String = "",
  val typeFilter: TypeFilter = TypeFilter.ALL,
  val selectedCategory: ExpenseCategory? = null,
  val filterBySelectedMonth: Boolean = true,
  val filterByDay: Int? = null,
  val viewMode: LedgerViewMode = LedgerViewMode.LIST
)

class HesabyarViewModel(application: Application) : AndroidViewModel(application) {
  private val settingsRepo = SettingsRepository(application)
  private val dao = AppDatabase.getInstance(application).transactionDao()
  private val repo = TransactionRepository(dao, settingsRepo)

  private val today = JalaliCalendar.today()

  private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
  val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

  private val _selectedYearMonth = MutableStateFlow(today.year to today.month)
  val selectedYearMonth: StateFlow<Pair<Int, Int>> = _selectedYearMonth.asStateFlow()

  private val _selectedRange = MutableStateFlow(DashboardRange.MONTH)
  val selectedRange: StateFlow<DashboardRange> = _selectedRange.asStateFlow()

  private val _ledgerFilter = MutableStateFlow(LedgerFilterState())
  val ledgerFilter: StateFlow<LedgerFilterState> = _ledgerFilter.asStateFlow()

  private val _isDashboardLoading = MutableStateFlow(true)
  val isDashboardLoading: StateFlow<Boolean> = _isDashboardLoading.asStateFlow()

  private val _isLedgerLoading = MutableStateFlow(false)
  val isLedgerLoading: StateFlow<Boolean> = _isLedgerLoading.asStateFlow()

  private val _isSmsScanning = MutableStateFlow(false)
  val isSmsScanning: StateFlow<Boolean> = _isSmsScanning.asStateFlow()

  private val _smsPermissionGranted = MutableStateFlow(false)
  val smsPermissionGranted: StateFlow<Boolean> = _smsPermissionGranted.asStateFlow()

  private val _lastScanStats = MutableStateFlow<String?>(null)
  val lastScanStats: StateFlow<String?> = _lastScanStats.asStateFlow()

  private val _showEntrySheet = MutableStateFlow(false)
  val showEntrySheet: StateFlow<Boolean> = _showEntrySheet.asStateFlow()

  private val _defaultEntryType = MutableStateFlow(TransactionType.EXPENSE)
  val defaultEntryType: StateFlow<TransactionType> = _defaultEntryType.asStateFlow()

  private val _editingTransaction = MutableStateFlow<TransactionItem?>(null)
  val editingTransaction: StateFlow<TransactionItem?> = _editingTransaction.asStateFlow()

  private val _showCalculatorModal = MutableStateFlow(false)
  val showCalculatorModal: StateFlow<Boolean> = _showCalculatorModal.asStateFlow()

  private val _showCalendarPicker = MutableStateFlow(false)
  val showCalendarPicker: StateFlow<Boolean> = _showCalendarPicker.asStateFlow()

  private val _smsInputText = MutableStateFlow("")
  val smsInputText: StateFlow<String> = _smsInputText.asStateFlow()

  private val _smsQueue = MutableStateFlow<List<ParsedSmsItem>>(emptyList())
  val smsQueue: StateFlow<List<ParsedSmsItem>> = _smsQueue.asStateFlow()

  private val _isDriveUploading = MutableStateFlow(false)
  val isDriveUploading: StateFlow<Boolean> = _isDriveUploading.asStateFlow()

  private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val toastMessage = _toastMessage.asSharedFlow()

  private val _undoEvent = MutableStateFlow<UndoEvent?>(null)
  val undoEvent: StateFlow<UndoEvent?> = _undoEvent.asStateFlow()

  val preferences: StateFlow<UserPreferences> = settingsRepo.preferences

  val allTransactions: StateFlow<List<TransactionItem>> = repo.allTransactions
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val dashboardSummary: StateFlow<DashboardSummary> = combine(
    allTransactions,
    _selectedYearMonth,
    _selectedRange,
    preferences
  ) { txns, (year, month), range, prefs ->
    val monthItems = txns.filter { it.jalaliYear == year && it.jalaliMonth == month }
    val daysWithActivity = monthItems.map { it.jalaliDay }.toSet()
    val daysInMo = JalaliCalendar.daysInMonth(year, month)

    val scopedItems = when (range) {
      DashboardRange.WEEK -> monthItems.filter { it.jalaliDay >= (today.day - 6).coerceAtLeast(1) }
      DashboardRange.MONTH -> monthItems
      DashboardRange.QUARTER -> txns.take(40)
      DashboardRange.ALL -> txns
    }

    val totalIncome = scopedItems.filter { it.type == TransactionType.INCOME }.sumOf { it.amountToman }
    val totalExpense = scopedItems.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountToman }
    val net = totalIncome - totalExpense
    val budgetBase = prefs.monthlyBudgetToman.coerceAtLeast(100_000L)
    val budget = when (range) {
      DashboardRange.WEEK -> (budgetBase / 4L).coerceAtLeast(100_000L)
      DashboardRange.QUARTER -> budgetBase * 2L
      DashboardRange.ALL -> budgetBase * 2L
      DashboardRange.MONTH -> budgetBase
    }
    val progress = (totalExpense.toFloat() / budget.toFloat()).coerceAtLeast(0f)

    val savingsScore = if (totalIncome > 0L) {
      val ratio = ((totalIncome - totalExpense).toFloat() / totalIncome.toFloat()).coerceIn(0f, 1f)
      (40 + (ratio * 58)).toInt().coerceIn(10, 99)
    } else if (totalExpense == 0L) 100 else 32

    val activeDaysCount = when (range) {
      DashboardRange.WEEK -> 7
      DashboardRange.MONTH -> today.day.coerceIn(1, daysInMo)
      else -> daysInMo.coerceAtLeast(1)
    }
    val dailyAvg = if (activeDaysCount > 0) totalExpense / activeDaysCount else 0L
    val dailyTarget = (budgetBase / daysInMo.toLong()).coerceAtLeast(50_000L)

    val expenseByCat = scopedItems
      .filter { it.type == TransactionType.EXPENSE }
      .groupBy { it.category }
      .map { (cat, list) ->
        val sum = list.sumOf { it.amountToman }
        CategoryBreakdownItem(
          category = cat,
          amountToman = sum,
          percentage = if (totalExpense > 0L) (sum.toFloat() / totalExpense.toFloat()) * 100f else 0f,
          count = list.size
        )
      }
      .sortedByDescending { it.amountToman }

    val watchedCats = listOf(
      ExpenseCategory.FOOD to 0.22f,
      ExpenseCategory.SHOPPING to 0.30f,
      ExpenseCategory.TRANSPORT to 0.14f,
      ExpenseCategory.BILLS to 0.18f,
      ExpenseCategory.HEALTH to 0.16f
    )
    val spendMap = expenseByCat.associate { it.category to it.amountToman }
    val healthSignals = watchedCats.map { (cat, share) ->
      val spent = spendMap[cat] ?: 0L
      val target = (budget * share).toLong().coerceAtLeast(100_000L)
      val ratio = spent.toFloat() / target.toFloat()
      val inRange = ratio <= 1.0f
      val color = when {
        ratio > 1.05f -> WarningAmber
        ratio > 0.85f -> ExpenseRose
        cat == ExpenseCategory.FOOD -> IncomeEmerald
        cat == ExpenseCategory.TRANSPORT -> BrandIndigo
        else -> IncomeEmerald
      }
      CategoryHealthSignal(cat, spent, target, color, inRange)
    }

    val groupedByDay = monthItems.groupBy { it.jalaliDay }
    val startDay = if (range == DashboardRange.WEEK) (today.day - 6).coerceAtLeast(1) else 1
    val endDay = if (year == today.year && month == today.month) today.day.coerceIn(7, daysInMo) else daysInMo
    val activityPoints = (startDay..endDay).map { day ->
      val dayTxns = groupedByDay[day].orEmpty()
      DailySpendPoint(
        day = day,
        label = JalaliCalendar.formatDayShortFa(year, month, day),
        expenseToman = dayTxns.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountToman },
        incomeToman = dayTxns.filter { it.type == TransactionType.INCOME }.sumOf { it.amountToman }
      )
    }

    val paceEnd = if (year == today.year && month == today.month) today.day else daysInMo
    val paceStart = (paceEnd - 6).coerceAtLeast(1)
    val paceStatuses = (paceStart..paceEnd).map { d ->
      val dayExp = groupedByDay[d].orEmpty().filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountToman }
      val state = when {
        dayExp > dailyTarget * 2L -> PaceState.OVER_BUDGET
        dayExp > dailyTarget -> PaceState.NEAR_LIMIT
        dayExp == 0L -> PaceState.NO_SPEND
        else -> PaceState.UNDER_BUDGET
      }
      DayPaceStatus(d, CurrencyUtils.toPersianDigits(d.toString()), dayExp, state)
    }

    DashboardSummary(
      selectedYear = year,
      selectedMonth = month,
      selectedRange = range,
      totalIncome = totalIncome,
      totalExpense = totalExpense,
      netBalance = net,
      budgetToman = budget,
      budgetProgress = progress,
      savingsScore = savingsScore,
      dailyAvgExpense = dailyAvg,
      dailyTarget = dailyTarget,
      categoryBreakdown = expenseByCat,
      healthSignals = healthSignals,
      dailyActivityPoints = activityPoints,
      paceStatuses = paceStatuses,
      recentTransactions = scopedItems.take(6),
      transactionCount = scopedItems.size,
      daysWithActivity = daysWithActivity
    )
  }.flowOn(Dispatchers.Default).stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = DashboardSummary(
      selectedYear = today.year,
      selectedMonth = today.month,
      selectedRange = DashboardRange.MONTH,
      totalIncome = 0L,
      totalExpense = 0L,
      netBalance = 0L,
      budgetToman = settingsRepo.preferences.value.monthlyBudgetToman,
      budgetProgress = 0f,
      savingsScore = 0,
      dailyAvgExpense = 0L,
      dailyTarget = 600_000L,
      categoryBreakdown = emptyList(),
      healthSignals = emptyList(),
      dailyActivityPoints = emptyList(),
      paceStatuses = emptyList(),
      recentTransactions = emptyList(),
      transactionCount = 0,
      daysWithActivity = emptySet()
    )
  )

  val filteredTransactions: StateFlow<List<TransactionItem>> = combine(
    allTransactions,
    _selectedYearMonth,
    _ledgerFilter
  ) { txns, (year, month), filter ->
    val query = filter.searchQuery.trim().lowercase()
    val normalizedDigitsQuery = CurrencyUtils.normalizeDigits(query)
    txns.filter { item ->
      val monthOk = !filter.filterBySelectedMonth || (item.jalaliYear == year && item.jalaliMonth == month)
      val dayOk = filter.filterByDay == null || (item.jalaliYear == year && item.jalaliMonth == month && item.jalaliDay == filter.filterByDay)
      val typeOk = when (filter.typeFilter) {
        TypeFilter.ALL -> true
        TypeFilter.INCOME -> item.type == TransactionType.INCOME
        TypeFilter.EXPENSE -> item.type == TransactionType.EXPENSE
      }
      val catOk = filter.selectedCategory == null || item.category == filter.selectedCategory
      val searchOk = query.isEmpty() ||
        item.title.lowercase().contains(query) ||
        item.category.labelEn.lowercase().contains(query) ||
        item.note.lowercase().contains(query) ||
        (normalizedDigitsQuery.isNotEmpty() && item.amountToman.toString().contains(normalizedDigitsQuery))
      monthOk && dayOk && typeOk && catOk && searchOk
    }
  }.flowOn(Dispatchers.Default).stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList()
  )

  init {
    viewModelScope.launch {
      withContext(Dispatchers.IO) {
        repo.ensureSeededIfNeeded()
      }
      _isDashboardLoading.value = false
    }
  }

  private fun pulseDashboardLoading(durationMs: Long = 180L) {
    viewModelScope.launch {
      _isDashboardLoading.value = true
      delay(durationMs)
      _isDashboardLoading.value = false
    }
  }

  fun selectTab(tab: AppTab) {
    _currentTab.value = tab
  }

  fun selectRange(range: DashboardRange) {
    _selectedRange.value = range
  }

  fun openCalendarPicker() {
    _showCalendarPicker.value = true
  }

  fun closeCalendarPicker() {
    _showCalendarPicker.value = false
  }

  fun jumpToMonth(year: Int, month: Int) {
    _selectedYearMonth.value = year to month
    _ledgerFilter.value = _ledgerFilter.value.copy(filterByDay = null)
  }

  fun jumpToDay(year: Int, month: Int, day: Int) {
    _selectedYearMonth.value = year to month
    _ledgerFilter.value = _ledgerFilter.value.copy(
      filterBySelectedMonth = true,
      filterByDay = day,
      typeFilter = TypeFilter.ALL,
      selectedCategory = null
    )
    _currentTab.value = AppTab.TRANSACTIONS
  }

  fun clearDayFilter() {
    _ledgerFilter.value = _ledgerFilter.value.copy(filterByDay = null)
  }

  fun openNewEntrySheet(type: TransactionType = TransactionType.EXPENSE) {
    _defaultEntryType.value = type
    _editingTransaction.value = null
    _showEntrySheet.value = true
  }

  fun openEditEntrySheet(item: TransactionItem) {
    _defaultEntryType.value = item.type
    _editingTransaction.value = item
    _showEntrySheet.value = true
  }

  fun closeEntrySheet() {
    _showEntrySheet.value = false
    _editingTransaction.value = null
  }

  fun openCalculator() {
    _showCalculatorModal.value = true
  }

  fun closeCalculator() {
    _showCalculatorModal.value = false
  }

  fun saveTransaction(item: TransactionItem) {
    viewModelScope.launch {
      if (item.id == 0L) {
        repo.insert(item)
        _selectedYearMonth.value = item.jalaliYear to item.jalaliMonth
        _toastMessage.tryEmit("تراکنش ثبت شد")
      } else {
        repo.update(item)
        _toastMessage.tryEmit("تراکنش ویرایش شد")
      }
      closeEntrySheet()
    }
  }

  fun deleteTransactionWithUndo(item: TransactionItem) {
    viewModelScope.launch {
      repo.deleteById(item.id)
      _undoEvent.value = UndoEvent(item, "«${item.title}» حذف شد")
    }
  }

  fun undoDelete() {
    val event = _undoEvent.value ?: return
    _undoEvent.value = null
    viewModelScope.launch {
      repo.restoreDeleted(event.item)
      _toastMessage.tryEmit("تراکنش بازیابی شد")
    }
  }

  fun dismissUndo() {
    _undoEvent.value = null
  }

  fun updateSearchQuery(query: String) {
    _ledgerFilter.value = _ledgerFilter.value.copy(searchQuery = query)
  }

  fun updateTypeFilter(filter: TypeFilter) {
    _ledgerFilter.value = _ledgerFilter.value.copy(typeFilter = filter)
  }

  fun updateCategoryFilter(category: ExpenseCategory?) {
    _ledgerFilter.value = _ledgerFilter.value.copy(selectedCategory = category)
  }

  fun toggleMonthFilter() {
    val current = _ledgerFilter.value
    _ledgerFilter.value = current.copy(
      filterBySelectedMonth = !current.filterBySelectedMonth,
      filterByDay = null
    )
  }

  fun setViewMode(mode: LedgerViewMode) {
    _ledgerFilter.value = _ledgerFilter.value.copy(viewMode = mode)
  }

  fun filterLedgerByCategory(category: ExpenseCategory) {
    _ledgerFilter.value = _ledgerFilter.value.copy(
      typeFilter = TypeFilter.EXPENSE,
      selectedCategory = category,
      filterBySelectedMonth = true,
      filterByDay = null
    )
    _currentTab.value = AppTab.TRANSACTIONS
  }

  fun openTransactionsFiltered(typeFilter: TypeFilter) {
    _ledgerFilter.value = _ledgerFilter.value.copy(
      typeFilter = typeFilter,
      selectedCategory = null,
      filterBySelectedMonth = true,
      filterByDay = null
    )
    _currentTab.value = AppTab.TRANSACTIONS
  }

  fun resetLedgerFilters() {
    _ledgerFilter.value = LedgerFilterState(viewMode = _ledgerFilter.value.viewMode)
  }

  // SMS Permission & Google Messages Inbox Scanning
  fun onSmsPermissionResult(granted: Boolean, context: Context) {
    _smsPermissionGranted.value = granted
    if (granted) {
      scanDeviceSmsInbox(context)
    } else {
      _toastMessage.tryEmit("دسترسی به پیامک رد شد — می‌توانید پیامک را دستی وارد کنید")
    }
  }

  fun scanDeviceSmsInbox(context: Context) {
    viewModelScope.launch {
      _isSmsScanning.value = true
      val result = SmsInboxReader.readBankMessages(context)
      _isSmsScanning.value = false
      if (result.permissionMissing) {
        _smsPermissionGranted.value = false
        _toastMessage.tryEmit("برای خواندن پیامک بانکی به مجوز پیامک نیاز است")
        return@launch
      }
      _smsPermissionGranted.value = true
      if (result.items.isEmpty()) {
        _lastScanStats.value = "${CurrencyUtils.toPersianDigits(result.totalScanned.toString())} پیامک بررسی شد · تراکنش بانکی یافت نشد"
        _toastMessage.tryEmit("پیامک بانکی جدیدی پیدا نشد")
      } else {
        _smsQueue.value = result.items
        _lastScanStats.value = "${CurrencyUtils.toPersianDigits(result.items.size.toString())} پیامک بانکی از ${CurrencyUtils.toPersianDigits(result.totalScanned.toString())} پیامک (تبدیل به تومان)"
        _toastMessage.tryEmit("${CurrencyUtils.toPersianDigits(result.items.size.toString())} پیامک بانکی خوانده شد")
      }
    }
  }

  fun updateSmsInput(text: String) {
    _smsInputText.value = text
  }

  fun insertSampleSms() {
    _smsInputText.value = SmsParser.sampleSmsBundle
    _toastMessage.tryEmit("پیامک‌های نمونه قرار گرفت")
  }

  fun parseSmsInput() {
    val input = _smsInputText.value
    if (input.isBlank()) {
      _toastMessage.tryEmit("ابتدا متن پیامک بانکی را وارد کنید")
      return
    }
    viewModelScope.launch {
      _isSmsScanning.value = true
      val parsed = withContext(Dispatchers.Default) {
        SmsParser.parseMultiple(input)
      }
      _isSmsScanning.value = false
      if (parsed.isEmpty()) {
        _toastMessage.tryEmit("تراکنش معتبری در متن پیدا نشد")
      } else {
        _smsQueue.value = parsed
        _lastScanStats.value = "${CurrencyUtils.toPersianDigits(parsed.size.toString())} پیامک پردازش شد (تبدیل خودکار به تومان)"
        _toastMessage.tryEmit("${CurrencyUtils.toPersianDigits(parsed.size.toString())} تراکنش شناسایی شد")
      }
    }
  }

  fun updateQueuedSms(localId: String, transform: (ParsedSmsItem) -> ParsedSmsItem) {
    _smsQueue.value = _smsQueue.value.map { if (it.localId == localId) transform(it) else it }
  }

  fun dismissQueuedSms(localId: String) {
    _smsQueue.value = _smsQueue.value.filterNot { it.localId == localId }
  }

  fun saveSingleQueuedSms(localId: String) {
    val item = _smsQueue.value.firstOrNull { it.localId == localId } ?: return
    val finalTitle = item.title.trim().ifEmpty { item.category.labelEn }
    viewModelScope.launch {
      repo.insert(
        TransactionItem(
          title = finalTitle,
          amountToman = item.amountToman,
          type = item.type,
          category = item.category,
          jalaliYear = item.jalaliYear,
          jalaliMonth = item.jalaliMonth,
          jalaliDay = item.jalaliDay,
          timeText = item.timeText,
          note = "${item.detectedBank} · کارت ${item.maskedCard}",
          source = "sms"
        )
      )
      _smsQueue.value = _smsQueue.value.filterNot { it.localId == localId }
      _selectedYearMonth.value = item.jalaliYear to item.jalaliMonth
      _toastMessage.tryEmit("«$finalTitle» ثبت شد (${CurrencyUtils.formatToman(item.amountToman)})")
    }
  }

  fun saveAllQueuedSms() {
    val queue = _smsQueue.value
    if (queue.isEmpty()) return
    viewModelScope.launch {
      val entities = queue.map { item ->
        TransactionItem(
          title = item.title.trim().ifEmpty { item.category.labelEn },
          amountToman = item.amountToman,
          type = item.type,
          category = item.category,
          jalaliYear = item.jalaliYear,
          jalaliMonth = item.jalaliMonth,
          jalaliDay = item.jalaliDay,
          timeText = item.timeText,
          note = "${item.detectedBank} · کارت ${item.maskedCard}",
          source = "sms"
        )
      }
      repo.insertAll(entities)
      val latest = queue.first()
      _selectedYearMonth.value = latest.jalaliYear to latest.jalaliMonth
      _smsQueue.value = emptyList()
      _smsInputText.value = ""
      _toastMessage.tryEmit("${CurrencyUtils.toPersianDigits(entities.size.toString())} تراکنش ثبت شد")
    }
  }

  fun updateMonthlyBudget(budgetToman: Long) {
    settingsRepo.setMonthlyBudget(budgetToman)
    _toastMessage.tryEmit("بودجه ماهانه به‌روزرسانی شد")
  }

  fun buildCsvExport(): String = BackupExporter.toCsvWithBom(allTransactions.value)

  fun buildJsonExport(): String =
    BackupExporter.toJson(allTransactions.value, preferences.value.monthlyBudgetToman)

  fun buildAiMonthlyReport(): String {
    val (y, m) = _selectedYearMonth.value
    return BackupExporter.toAiMonthlyReportMarkdown(
      allTransactions.value,
      y,
      m,
      preferences.value.monthlyBudgetToman
    )
  }

  fun markDriveConnected() {
    settingsRepo.setDriveConnected(true)
  }

  fun disconnectDrive() {
    settingsRepo.setDriveConnected(false)
    _toastMessage.tryEmit("اتصال گوگل درایو قطع شد")
  }

  fun uploadReportToDrive(
    accessToken: String,
    format: DriveExportFormat,
    onAuthExpired: (String) -> Unit
  ) {
    if (_isDriveUploading.value) return
    val (y, m) = _selectedYearMonth.value
    val monthTag = "${y}_${m.toString().padStart(2, '0')}"
    val (fileName, mimeType, content, description) = when (format) {
      DriveExportFormat.AI_MARKDOWN -> Quad(
        "hesabyar_ai_report_$monthTag.md",
        "text/markdown",
        buildAiMonthlyReport(),
        "گزارش ماهانه حسابیار به تومان (ت) آماده برای Gemini و Dots."
      )
      DriveExportFormat.CSV -> Quad(
        "hesabyar_ledger_$monthTag.csv",
        "text/csv",
        buildCsvExport(),
        "خروجی جدول تراکنش‌های حسابیار به تومان (ت)."
      )
    }

    viewModelScope.launch {
      _isDriveUploading.value = true
      val result = GoogleDriveUploader.uploadTextFile(
        accessToken = accessToken,
        fileName = fileName,
        mimeType = mimeType,
        content = content,
        description = description
      )
      _isDriveUploading.value = false
      when (result) {
        is DriveUploadResult.Success -> {
          settingsRepo.recordDriveUpload(result.fileName, System.currentTimeMillis())
          _toastMessage.tryEmit("فایل «${result.fileName}» در گوگل درایو ذخیره شد")
        }
        is DriveUploadResult.AuthExpired -> {
          onAuthExpired(accessToken)
          _toastMessage.tryEmit(result.message)
        }
        is DriveUploadResult.Failure -> {
          _toastMessage.tryEmit("خطا در آپلود درایو: ${result.message}")
        }
      }
    }
  }

  private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

  fun importJsonBackup(rawJson: String) {
    viewModelScope.launch {
      runCatching {
        val result = withContext(Dispatchers.Default) {
          BackupExporter.fromJson(rawJson)
        }
        if (result.transactions.isEmpty()) {
          _toastMessage.tryEmit("فایل پشتیبان خالی یا نامعتبر است")
          return@launch
        }
        withContext(Dispatchers.IO) {
          repo.replaceAll(result.transactions)
        }
        result.monthlyBudgetToman?.let { settingsRepo.setMonthlyBudget(it) }
        val newest = result.transactions.maxByOrNull { it.createdAtMillis }
        if (newest != null) {
          _selectedYearMonth.value = newest.jalaliYear to newest.jalaliMonth
        }
        _toastMessage.tryEmit("${CurrencyUtils.toPersianDigits(result.transactions.size.toString())} تراکنش بازیابی شد")
      }.onFailure {
        _toastMessage.tryEmit("خطا در خواندن فایل پشتیبان JSON")
      }
    }
  }

  fun resetToDemoData() {
    viewModelScope.launch {
      repo.resetToDemoData()
      val t = JalaliCalendar.today()
      _selectedYearMonth.value = t.year to t.month
      _smsQueue.value = emptyList()
      _ledgerFilter.value = LedgerFilterState()
      pulseDashboardLoading(400L)
      _toastMessage.tryEmit("داده‌های نمونه بازنشانی شد")
    }
  }

  fun notifyMessage(msg: String) {
    _toastMessage.tryEmit(msg)
  }
}
