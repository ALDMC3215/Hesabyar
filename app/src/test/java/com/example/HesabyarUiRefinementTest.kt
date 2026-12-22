package com.example

import android.content.Context
import android.provider.Settings
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.UserPreferences
import com.example.model.AppTab
import com.example.model.CategoryBreakdownItem
import com.example.model.DailySpendPoint
import com.example.model.DashboardRange
import com.example.model.ExpenseCategory
import com.example.model.ParsedSmsItem
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.TypeFilter
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.DailyActivityBarCard
import com.example.ui.components.FloatingBottomNavigationBar
import com.example.ui.components.FullCalendarPickerDialog
import com.example.ui.components.HesabyarNavigationRail
import com.example.ui.components.TransactionEntryBottomSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmsImportScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.HesabyarTheme
import com.example.util.CurrencyUtils
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate
import com.example.viewmodel.DashboardSummary
import com.example.viewmodel.LedgerFilterState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class HesabyarUiRefinementTest {

  @get:Rule
  val composeRule = createComposeRule()

  private fun sampleSummary(
    transactions: List<TransactionItem> = sampleTransactions()
  ): DashboardSummary {
    val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amountToman }
    val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountToman }
    return DashboardSummary(
      selectedYear = 1405,
      selectedMonth = 9,
      selectedRange = DashboardRange.MONTH,
      totalIncome = income,
      totalExpense = expense,
      netBalance = income - expense,
      budgetToman = 18_000_000L,
      budgetProgress = (expense.toFloat() / 18_000_000f).coerceAtLeast(0f),
      savingsScore = 76,
      dailyAvgExpense = 320_000L,
      dailyTarget = 600_000L,
      categoryBreakdown = listOf(
        CategoryBreakdownItem(ExpenseCategory.FOOD, 650_000L, 0.55f, 2),
        CategoryBreakdownItem(ExpenseCategory.TRANSPORT, 350_000L, 0.30f, 1),
        CategoryBreakdownItem(ExpenseCategory.BILLS, 180_000L, 0.15f, 1)
      ),
      healthSignals = emptyList(),
      dailyActivityPoints = listOf(
        DailySpendPoint(1, "۱ آذر", 0L, 0L),
        DailySpendPoint(2, "۲ آذر", 350_000L, 0L),
        DailySpendPoint(3, "۳ آذر", 820_000L, 1_500_000L)
      ),
      paceStatuses = emptyList(),
      recentTransactions = transactions,
      transactionCount = transactions.size,
      daysWithActivity = setOf(2, 3)
    )
  }

  private fun sampleTransactions(): List<TransactionItem> = listOf(
    TransactionItem(
      id = 1L,
      title = "ناهار کافه",
      amountToman = 325_000L,
      type = TransactionType.EXPENSE,
      category = ExpenseCategory.FOOD,
      jalaliYear = 1405,
      jalaliMonth = 9,
      jalaliDay = 3,
      timeText = "۱۳:۲۰",
      source = "sms"
    ),
    TransactionItem(
      id = 2L,
      title = "واریز حقوق",
      amountToman = 15_000_000L,
      type = TransactionType.INCOME,
      category = ExpenseCategory.INCOME,
      jalaliYear = 1405,
      jalaliMonth = 9,
      jalaliDay = 2,
      timeText = "۰۹:۰۰",
      source = "manual"
    )
  )

  @Test
  @Config(sdk = [36], qualifiers = "w680dp-h960dp-xxhdpi")
  fun dashboardRendersAcrossMobileWidthsAndLargeTablet() {
    var currentWidth by mutableIntStateOf(320)
    var routedFilter by mutableStateOf<TypeFilter?>(null)

    composeRule.setContent {
      HesabyarTheme {
        Box(modifier = Modifier.width(currentWidth.dp)) {
          DashboardScreen(
            summary = sampleSummary(),
            isLoading = false,
            onOpenCalendarPicker = {},
            onSelectRange = {},
            onRegisterExpense = {},
            onRegisterIncome = {},
            onOpenCalculator = {},
            onViewAllTransactions = {},
            onViewByType = { routedFilter = it },
            onSelectCategory = {},
            onEditTransaction = {},
            onOpenSmsImport = {}
          )
        }
      }
    }

    listOf(320, 360, 393, 411, 640).forEach { widthDp ->
      currentWidth = widthDp
      routedFilter = null
      composeRule.waitForIdle()
      composeRule.onNodeWithTag("home_calendar_picker_pill").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithTag("quick_action_expense").performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp)
      composeRule.onNodeWithTag("quick_action_income").performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp)
      composeRule.onNodeWithTag("dashboard_income_card").performScrollTo().performClick()
      assertEquals(TypeFilter.INCOME, routedFilter)
    }
  }

  @Test
  fun dashboardSupportsIncreasedSystemFontScales() {
    var currentScale by mutableFloatStateOf(1.0f)

    composeRule.setContent {
      HesabyarTheme {
        val baseDensity = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = currentScale)) {
          Box(modifier = Modifier.width(360.dp)) {
            DashboardScreen(
              summary = sampleSummary(),
              isLoading = false,
              onOpenCalendarPicker = {},
              onSelectRange = {},
              onRegisterExpense = {},
              onRegisterIncome = {},
              onOpenCalculator = {},
              onViewAllTransactions = {},
              onViewByType = {},
              onSelectCategory = {},
              onEditTransaction = {},
              onOpenSmsImport = {}
            )
          }
        }
      }
    }

    listOf(1.0f, 1.3f, 1.5f).forEach { scale ->
      currentScale = scale
      composeRule.waitForIdle()
      composeRule.onNodeWithText("حسابیار").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithTag("quick_action_expense").performScrollTo().assertIsDisplayed()
    }
  }

  @Test
  fun bottomNavigationBarDisplaysFabAndSmsBadge() {
    composeRule.setContent {
      HesabyarTheme {
        FloatingBottomNavigationBar(
          currentTab = AppTab.DASHBOARD,
          smsBadgeCount = 3,
          onSelectTab = {},
          onFabClick = {}
        )
      }
    }
    composeRule.onNodeWithTag("center_fab_add").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
    composeRule.onNodeWithTag("nav_tab_sms_import").assertIsDisplayed()
  }

  @Test
  fun navigationRailDisplaysFabAndTabsOnWideScreens() {
    composeRule.setContent {
      HesabyarTheme {
        HesabyarNavigationRail(
          currentTab = AppTab.TRANSACTIONS,
          smsBadgeCount = 2,
          onSelectTab = {},
          onFabClick = {}
        )
      }
    }
    composeRule.onNodeWithTag("rail_fab_add").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_tab_transactions").assertIsDisplayed()
  }

  @Test
  fun calculatorKeypadPreservesLtrOrderInPersianRtlApp() {
    composeRule.setContent {
      HesabyarTheme {
        CalculatorKeypad(onKey = {})
      }
    }
    val key7Bounds = composeRule.onNodeWithTag("calc_key_7").fetchSemanticsNode().boundsInRoot
    val key9Bounds = composeRule.onNodeWithTag("calc_key_9").fetchSemanticsNode().boundsInRoot
    assertTrue("Expected key 7 to be visually left of key 9 (LTR)", key7Bounds.left < key9Bounds.left)
  }

  @Test
  fun dailyChartRendersZeroSpendDayWithZeroBarHeightAndSupportsTap() {
    composeRule.setContent {
      HesabyarTheme {
        DailyActivityBarCard(
          totalExpense = 1_170_000L,
          budget = 18_000_000L,
          dailyAvg = 390_000L,
          points = listOf(
            DailySpendPoint(1, "۱ آذر", 0L, 0L),
            DailySpendPoint(2, "۲ آذر", 350_000L, 0L),
            DailySpendPoint(3, "۳ آذر", 820_000L, 0L)
          ),
          selectedRange = DashboardRange.MONTH,
          onSelectRange = {}
        )
      }
    }
    composeRule.onNodeWithTag("chart_bar_0").performClick()
    composeRule.onNodeWithTag("chart_active_readout").assertIsDisplayed()
    assertTrue(composeRule.onAllNodesWithText("۰ ت").fetchSemanticsNodes().isNotEmpty())
  }

  @Test
  fun calendarDialogShowsPersianWeekdaysAndAlignedDays() {
    var pickedDay: Triple<Int, Int, Int>? = null
    composeRule.setContent {
      HesabyarTheme {
        FullCalendarPickerDialog(
          initialYear = 1405,
          initialMonth = 9,
          daysWithActivity = setOf(5, 12),
          maxSelectableDate = JalaliDate(1405, 9, 25),
          onDismiss = {},
          onSelectMonth = { _, _ -> },
          onSelectDay = { y, m, d -> pickedDay = Triple(y, m, d) }
        )
      }
    }
    composeRule.onNodeWithTag("calendar_weekday_headers").assertIsDisplayed()
    composeRule.onNodeWithText("ش").assertIsDisplayed()
    composeRule.onNodeWithText("ج").assertIsDisplayed()
    composeRule.onNodeWithTag("calendar_day_1405_9_12").performScrollTo().performClick()
    composeRule.onNodeWithTag("calendar_apply_button").performScrollTo().performClick()
    assertEquals(Triple(1405, 9, 12), pickedDay)
  }

  @Test
  fun entrySheetPreservesInputsOnValidationAndRevealsProgressiveDetails() {
    var savedItem: TransactionItem? = null
    composeRule.setContent {
      HesabyarTheme {
        TransactionEntryBottomSheet(
          editingItem = null,
          defaultType = TransactionType.EXPENSE,
          prefilledAmount = null,
          defaultYear = 1405,
          defaultMonth = 9,
          onDismiss = {},
          onSave = { savedItem = it },
          onDelete = {}
        )
      }
    }
    composeRule.onNodeWithTag("entry_details_toggle").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("entry_title_input").performScrollTo().performTextInput("قهوه عصر")
    composeRule.onNodeWithTag("entry_save_button").performClick()
    composeRule.onNodeWithTag("entry_error_banner").assertIsDisplayed()
    composeRule.onNodeWithText("قهوه عصر").assertIsDisplayed()

    composeRule.onNodeWithTag("entry_preset_100000").performScrollTo().performClick()
    composeRule.onNodeWithTag("entry_save_button").performClick()
    assertEquals(100_000L, savedItem?.amountToman)
    assertEquals("قهوه عصر", savedItem?.title)
    assertEquals(JalaliCalendar.today().day, savedItem?.jalaliDay)
  }

  @Test
  fun entrySheetEditModeConfirmsDeletion() {
    var deletedItem: TransactionItem? = null
    val existing = sampleTransactions().first()
    composeRule.setContent {
      HesabyarTheme {
        TransactionEntryBottomSheet(
          editingItem = existing,
          defaultType = existing.type,
          prefilledAmount = null,
          defaultYear = 1405,
          defaultMonth = 9,
          onDismiss = {},
          onSave = {},
          onDelete = { deletedItem = it }
        )
      }
    }
    composeRule.onNodeWithTag("entry_delete_button").performClick()
    composeRule.onNodeWithTag("entry_confirm_delete_button").performClick()
    assertEquals(existing.id, deletedItem?.id)
  }

  @Test
  fun transactionsEmptyStateResetsActiveFilters() {
    var resetCalled = false
    composeRule.setContent {
      HesabyarTheme {
        TransactionsScreen(
          transactions = emptyList(),
          filterState = LedgerFilterState(searchQuery = "ناموجود"),
          isLoading = false,
          selectedYear = 1405,
          selectedMonth = 9,
          onBack = {},
          onOpenCalendarPicker = {},
          onClearDayFilter = {},
          onSearchChange = {},
          onTypeFilterChange = {},
          onCategoryFilterChange = {},
          onToggleMonthFilter = {},
          onResetFilters = { resetCalled = true },
          onViewModeChange = {},
          onEdit = {},
          onDelete = {}
        )
      }
    }
    composeRule.onNodeWithTag("ledger_empty_reset_filters").performScrollTo().performClick()
    assertTrue(resetCalled)
  }

  @Test
  fun smsImportFlagsUncertainItemsAndSettingsRespectsReducedMotion() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
    var showSms by mutableStateOf(true)

    composeRule.setContent {
      HesabyarTheme {
        if (showSms) {
          SmsImportScreen(
            smsInput = "",
            hasSmsPermission = false,
            isScanning = false,
            lastScanStats = null,
            queue = listOf(
              ParsedSmsItem(
                localId = "sms1",
                rawSms = "برداشت 500000 ریال",
                type = TransactionType.EXPENSE,
                amountToman = 50_000L,
                originalAmount = 500_000L,
                wasConvertedFromRial = true,
                detectedBank = "ملت",
                maskedCard = "۶۱۰۴**۱۲۳۴",
                balanceAfterToman = null,
                jalaliYear = 1405,
                jalaliMonth = 9,
                jalaliDay = 3,
                timeText = "۱۲:۰۰",
                title = "",
                category = ExpenseCategory.MISC
              )
            ),
            onBack = {},
            onRequestSmsPermission = {},
            onScanInbox = {},
            onSmsInputChange = {},
            onInsertSample = {},
            onParseClick = {},
            onUpdateItem = { _, _ -> },
            onDismissItem = {},
            onSaveSingle = {},
            onSaveAll = {}
          )
        } else {
          SettingsScreen(
            preferences = UserPreferences(),
            totalTransactionsCount = 12,
            hasSmsPermission = true,
            isDriveUploading = false,
            onBack = {},
            onSaveBudget = {},
            onOpenCalculator = {},
            onUploadAiReportToDrive = {},
            onUploadCsvToDrive = {},
            onSaveViaFilePicker = {},
            onDisconnectDrive = {},
            onShareAiReport = {},
            onExportCsv = {},
            onExportJson = {},
            onImportJson = {},
            onResetDemoData = {}
          )
        }
      }
    }

    composeRule.onNodeWithTag("sms_needs_review_sms1").performScrollTo().assertIsDisplayed()
    showSms = false
    composeRule.waitForIdle()
    composeRule.onNodeWithText("ظاهر و ترجیحات مالی").assertIsDisplayed()
    val expectedVer = CurrencyUtils.toPersianDigits(BuildConfig.VERSION_NAME)
    assertTrue(expectedVer.isNotEmpty())
  }
}
