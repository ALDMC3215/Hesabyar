package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.model.DashboardRange
import com.example.model.ExpenseCategory
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.TypeFilter
import com.example.ui.components.BentoCard
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.DailyActivityBarCard
import com.example.ui.components.DashboardSkeletonContent
import com.example.ui.components.rememberIsReducedMotion
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.BrandIndigoDark
import com.example.ui.theme.BrandIndigoTint
import com.example.ui.theme.ExpenseRose
import com.example.ui.theme.ExpenseRoseDark
import com.example.ui.theme.ExpenseRoseTint
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.IncomeEmeraldDark
import com.example.ui.theme.IncomeEmeraldTint
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrackNeutral
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberDark
import com.example.ui.theme.WarningAmberTint
import com.example.ui.theme.rememberResponsiveMetrics
import com.example.ui.theme.tabular
import com.example.util.CurrencyUtils
import com.example.util.JalaliCalendar
import com.example.viewmodel.DashboardSummary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
  summary: DashboardSummary,
  isLoading: Boolean,
  bottomOverlayClearance: Dp = 96.dp,
  onOpenCalendarPicker: () -> Unit,
  onSelectRange: (DashboardRange) -> Unit,
  onRegisterExpense: () -> Unit,
  onRegisterIncome: () -> Unit,
  onOpenCalculator: () -> Unit,
  onViewAllTransactions: () -> Unit,
  onViewByType: (TypeFilter) -> Unit,
  onSelectCategory: (ExpenseCategory) -> Unit,
  onEditTransaction: (TransactionItem) -> Unit,
  onOpenSmsImport: () -> Unit,
  modifier: Modifier = Modifier
) {
  val monthTitle = remember(summary.selectedYear, summary.selectedMonth) {
    JalaliCalendar.formatMonthHeaderFa(summary.selectedYear, summary.selectedMonth)
  }
  val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
  val reducedMotion = rememberIsReducedMotion()
  var categoriesExpanded by rememberSaveable { mutableStateOf(false) }

  val animatedBudgetProgress by animateFloatAsState(
    targetValue = summary.budgetProgress.coerceIn(0f, 1f),
    animationSpec = if (reducedMotion) tween(0) else tween(360),
    label = "budgetProgressAnim"
  )
  val budgetPct = remember(summary.budgetProgress) {
    (summary.budgetProgress * 100f).coerceIn(0f, 999f)
  }
  val budgetBarColor = when {
    budgetPct > 100f -> ExpenseRose
    budgetPct > 80f -> WarningAmber
    else -> BrandIndigo
  }
  val budgetStatusTextColor = when {
    budgetPct > 100f -> ExpenseRoseDark
    budgetPct > 80f -> WarningAmberDark
    else -> BrandIndigoDark
  }
  val budgetStatusLabel = when {
    budgetPct > 100f -> "بیش از بودجه (${CurrencyUtils.formatPercent(budgetPct)})"
    budgetPct > 80f -> "نزدیک سقف (${CurrencyUtils.formatPercent(budgetPct)})"
    else -> "${CurrencyUtils.formatPercent(budgetPct)} مصرف‌شده"
  }

  val netLabel = when (summary.selectedRange) {
    DashboardRange.MONTH -> "خالص دخل و خرج این ماه"
    DashboardRange.WEEK -> "خالص دخل و خرج ۷ روز اخیر"
    DashboardRange.QUARTER -> "خالص دخل و خرج ۳ ماه اخیر"
    DashboardRange.ALL -> "خالص دخل و خرج کل دوره"
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val metrics = rememberResponsiveMetrics(maxWidth)
    val hPad = metrics.screenPadding
    val cPad = metrics.cardPadding
    val cGap = metrics.cardGap
    val isTwoPane = maxWidth >= 600.dp

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(
        top = 8.dp,
        bottom = bottomOverlayClearance + navBottomInset + 18.dp
      ),
      verticalArrangement = Arrangement.spacedBy(cGap)
    ) {
      // A. Compact top app bar: title + period picker only
      item(key = "header") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = hPad, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "حسابیار",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            maxLines = 1
          )

          Surface(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("home_calendar_picker_pill"),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, HairlineBorder),
            onClick = onOpenCalendarPicker
          ) {
            Row(
              modifier = Modifier.padding(
                horizontal = if (metrics.isCompact) 12.dp else 14.dp,
                vertical = 10.dp
              ),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = "انتخاب دوره زمانی",
                tint = BrandIndigoDark,
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = monthTitle,
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = TextPrimary,
                maxLines = 1
              )
              Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }

      if (isLoading) {
        item(key = "skeleton") {
          DashboardSkeletonContent(
            horizontalPadding = hPad,
            cardPadding = cPad,
            cardGap = cGap
          )
        }
      } else if (isTwoPane) {
        // Adaptive 2-column dashboard for 600dp+ tablets/foldables
        item(key = "two_pane_main") {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = hPad),
            horizontalArrangement = Arrangement.spacedBy(cGap),
            verticalAlignment = Alignment.Top
          ) {
            Column(
              modifier = Modifier.weight(1.05f),
              verticalArrangement = Arrangement.spacedBy(cGap)
            ) {
              HeroBalanceCard(
                summary = summary,
                netLabel = netLabel,
                balanceFontSize = metrics.balanceFontSize,
                pillAmountFontSize = metrics.pillAmountFontSize,
                isCompact = metrics.isCompact,
                cardPadding = cPad,
                budgetBarColor = budgetBarColor,
                budgetStatusTextColor = budgetStatusTextColor,
                budgetStatusLabel = budgetStatusLabel,
                budgetPct = budgetPct,
                animatedBudgetProgress = animatedBudgetProgress,
                onViewByType = onViewByType
              )
              QuickActionsCard(
                isCompact = false,
                cardPadding = cPad,
                onRegisterExpense = onRegisterExpense,
                onRegisterIncome = onRegisterIncome,
                onOpenSmsImport = onOpenSmsImport,
                onOpenCalculator = onOpenCalculator
              )
              DailyActivityBarCard(
                totalExpense = summary.totalExpense,
                budget = summary.budgetToman,
                dailyAvg = summary.dailyAvgExpense,
                points = summary.dailyActivityPoints,
                selectedRange = summary.selectedRange,
                onSelectRange = onSelectRange,
                cardPadding = cPad
              )
            }

            Column(
              modifier = Modifier.weight(0.95f),
              verticalArrangement = Arrangement.spacedBy(cGap)
            ) {
              CategoryBreakdownCard(
                summary = summary,
                cardPadding = cPad,
                expanded = categoriesExpanded,
                onToggleExpanded = { categoriesExpanded = !categoriesExpanded },
                onSelectCategory = onSelectCategory
              )
              RecentActivityCard(
                summary = summary,
                cardPadding = cPad,
                onViewAllTransactions = onViewAllTransactions,
                onEditTransaction = onEditTransaction
              )
            }
          }
        }
      } else {
        // Mobile viewport priority order: Summary -> Quick Actions -> Daily Chart -> Categories -> Recent
        item(key = "hero_balance") {
          HeroBalanceCard(
            summary = summary,
            netLabel = netLabel,
            balanceFontSize = metrics.balanceFontSize,
            pillAmountFontSize = metrics.pillAmountFontSize,
            isCompact = metrics.isCompact,
            cardPadding = cPad,
            budgetBarColor = budgetBarColor,
            budgetStatusTextColor = budgetStatusTextColor,
            budgetStatusLabel = budgetStatusLabel,
            budgetPct = budgetPct,
            animatedBudgetProgress = animatedBudgetProgress,
            onViewByType = onViewByType,
            modifier = Modifier.padding(horizontal = hPad)
          )
        }

        item(key = "quick_actions") {
          QuickActionsCard(
            isCompact = metrics.isCompact,
            cardPadding = cPad,
            onRegisterExpense = onRegisterExpense,
            onRegisterIncome = onRegisterIncome,
            onOpenSmsImport = onOpenSmsImport,
            onOpenCalculator = onOpenCalculator,
            modifier = Modifier.padding(horizontal = hPad)
          )
        }

        item(key = "daily_chart") {
          DailyActivityBarCard(
            totalExpense = summary.totalExpense,
            budget = summary.budgetToman,
            dailyAvg = summary.dailyAvgExpense,
            points = summary.dailyActivityPoints,
            selectedRange = summary.selectedRange,
            onSelectRange = onSelectRange,
            cardPadding = cPad,
            modifier = Modifier.padding(horizontal = hPad)
          )
        }

        item(key = "categories") {
          CategoryBreakdownCard(
            summary = summary,
            cardPadding = cPad,
            expanded = categoriesExpanded,
            onToggleExpanded = { categoriesExpanded = !categoriesExpanded },
            onSelectCategory = onSelectCategory,
            modifier = Modifier.padding(horizontal = hPad)
          )
        }

        item(key = "recent_txns") {
          RecentActivityCard(
            summary = summary,
            cardPadding = cPad,
            onViewAllTransactions = onViewAllTransactions,
            onEditTransaction = onEditTransaction,
            modifier = Modifier.padding(horizontal = hPad)
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroBalanceCard(
  summary: DashboardSummary,
  netLabel: String,
  balanceFontSize: TextUnit,
  pillAmountFontSize: TextUnit,
  isCompact: Boolean,
  cardPadding: Dp,
  budgetBarColor: Color,
  budgetStatusTextColor: Color,
  budgetStatusLabel: String,
  budgetPct: Float,
  animatedBudgetProgress: Float,
  onViewByType: (TypeFilter) -> Unit,
  modifier: Modifier = Modifier
) {
  val isSurplus = summary.netBalance >= 0L
  BentoCard(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(cardPadding)
    ) {
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = netLabel,
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (isSurplus) IncomeEmeraldTint else ExpenseRoseTint
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Icon(
              imageVector = if (isSurplus) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
              contentDescription = null,
              tint = if (isSurplus) IncomeEmeraldDark else ExpenseRoseDark,
              modifier = Modifier.size(14.dp)
            )
            Text(
              text = if (isSurplus) "مازاد دوره" else "کسری دوره",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (isSurplus) IncomeEmeraldDark else ExpenseRoseDark
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = CurrencyUtils.formatToman(summary.netBalance),
        style = MaterialTheme.typography.displaySmall.tabular(),
        fontSize = balanceFontSize,
        color = if (isSurplus) TextPrimary else ExpenseRoseDark
      )

      Spacer(modifier = Modifier.height(16.dp))

      if (isCompact) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          BalanceFlowPill(
            label = "مجموع واریز",
            amountText = CurrencyUtils.formatToman(summary.totalIncome),
            icon = Icons.Rounded.ArrowDownward,
            accent = IncomeEmeraldDark,
            tint = IncomeEmeraldTint,
            amountFontSize = pillAmountFontSize,
            isRowLayout = true,
            onClick = { onViewByType(TypeFilter.INCOME) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dashboard_income_card")
          )
          BalanceFlowPill(
            label = "مجموع برداشت",
            amountText = CurrencyUtils.formatToman(summary.totalExpense),
            icon = Icons.Rounded.ArrowUpward,
            accent = ExpenseRoseDark,
            tint = ExpenseRoseTint,
            amountFontSize = pillAmountFontSize,
            isRowLayout = true,
            onClick = { onViewByType(TypeFilter.EXPENSE) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dashboard_expense_card")
          )
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          BalanceFlowPill(
            label = "مجموع واریز",
            amountText = CurrencyUtils.formatToman(summary.totalIncome),
            icon = Icons.Rounded.ArrowDownward,
            accent = IncomeEmeraldDark,
            tint = IncomeEmeraldTint,
            amountFontSize = pillAmountFontSize,
            isRowLayout = false,
            onClick = { onViewByType(TypeFilter.INCOME) },
            modifier = Modifier
              .weight(1f)
              .testTag("dashboard_income_card")
          )
          BalanceFlowPill(
            label = "مجموع برداشت",
            amountText = CurrencyUtils.formatToman(summary.totalExpense),
            icon = Icons.Rounded.ArrowUpward,
            accent = ExpenseRoseDark,
            tint = ExpenseRoseTint,
            amountFontSize = pillAmountFontSize,
            isRowLayout = false,
            onClick = { onViewByType(TypeFilter.EXPENSE) },
            modifier = Modifier
              .weight(1f)
              .testTag("dashboard_expense_card")
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "سقف بودجه (${CurrencyUtils.formatToman(summary.budgetToman)})",
          style = MaterialTheme.typography.bodySmall.tabular(),
          color = TextSecondary
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          if (budgetPct > 80f) {
            Icon(
              imageVector = Icons.Rounded.WarningAmber,
              contentDescription = null,
              tint = budgetStatusTextColor,
              modifier = Modifier.size(14.dp)
            )
          }
          Text(
            text = budgetStatusLabel,
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = budgetStatusTextColor,
            fontWeight = FontWeight.Bold
          )
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(9.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(TrackNeutral)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(animatedBudgetProgress)
            .fillMaxHeight()
            .clip(RoundedCornerShape(999.dp))
            .background(budgetBarColor)
        )
      }
    }
  }
}

@Composable
private fun BalanceFlowPill(
  label: String,
  amountText: String,
  icon: ImageVector,
  accent: Color,
  tint: Color,
  amountFontSize: TextUnit,
  isRowLayout: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier.heightIn(min = 52.dp),
    shape = RoundedCornerShape(16.dp),
    color = tint,
    onClick = onClick
  ) {
    if (isRowLayout) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
          Text(text = label, style = MaterialTheme.typography.labelLarge, color = accent)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = amountText,
          style = MaterialTheme.typography.titleSmall.tabular(),
          fontSize = amountFontSize,
          fontWeight = FontWeight.Bold,
          color = TextPrimary
        )
      }
    } else {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
          Text(text = label, style = MaterialTheme.typography.labelMedium, color = accent)
        }
        Text(
          text = amountText,
          style = MaterialTheme.typography.titleSmall.tabular(),
          fontSize = amountFontSize,
          fontWeight = FontWeight.Bold,
          color = TextPrimary
        )
      }
    }
  }
}

@Composable
private fun QuickActionsCard(
  isCompact: Boolean,
  cardPadding: Dp,
  onRegisterExpense: () -> Unit,
  onRegisterIncome: () -> Unit,
  onOpenSmsImport: () -> Unit,
  onOpenCalculator: () -> Unit,
  modifier: Modifier = Modifier
) {
  BentoCard(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(cardPadding),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Text(
        text = "دسترسی سریع",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
      )

      if (isCompact) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickActionButton(
              label = "ثبت هزینه",
              icon = Icons.Rounded.ArrowUpward,
              accent = ExpenseRoseDark,
              tint = ExpenseRoseTint,
              onClick = onRegisterExpense,
              testTag = "quick_action_expense",
              modifier = Modifier.weight(1f)
            )
            QuickActionButton(
              label = "ثبت واریز",
              icon = Icons.Rounded.ArrowDownward,
              accent = IncomeEmeraldDark,
              tint = IncomeEmeraldTint,
              onClick = onRegisterIncome,
              testTag = "quick_action_income",
              modifier = Modifier.weight(1f)
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            QuickActionButton(
              label = "اسکن پیامک",
              icon = Icons.Rounded.Sms,
              accent = BrandIndigoDark,
              tint = BrandIndigoTint,
              onClick = onOpenSmsImport,
              testTag = "quick_action_sms",
              modifier = Modifier.weight(1f)
            )
            QuickActionButton(
              label = "ماشین‌حساب",
              icon = Icons.Rounded.Calculate,
              accent = TextPrimary,
              tint = SurfaceSubtle,
              onClick = onOpenCalculator,
              testTag = "quick_action_calc",
              modifier = Modifier.weight(1f)
            )
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          QuickActionButton(
            label = "ثبت هزینه",
            icon = Icons.Rounded.ArrowUpward,
            accent = ExpenseRoseDark,
            tint = ExpenseRoseTint,
            onClick = onRegisterExpense,
            testTag = "quick_action_expense",
            modifier = Modifier.weight(1f)
          )
          QuickActionButton(
            label = "ثبت واریز",
            icon = Icons.Rounded.ArrowDownward,
            accent = IncomeEmeraldDark,
            tint = IncomeEmeraldTint,
            onClick = onRegisterIncome,
            testTag = "quick_action_income",
            modifier = Modifier.weight(1f)
          )
          QuickActionButton(
            label = "پیامک بانکی",
            icon = Icons.Rounded.Sms,
            accent = BrandIndigoDark,
            tint = BrandIndigoTint,
            onClick = onOpenSmsImport,
            testTag = "quick_action_sms",
            modifier = Modifier.weight(1f)
          )
          QuickActionButton(
            label = "ماشین‌حساب",
            icon = Icons.Rounded.Calculate,
            accent = TextPrimary,
            tint = SurfaceSubtle,
            onClick = onOpenCalculator,
            testTag = "quick_action_calc",
            modifier = Modifier.weight(1f)
          )
        }
      }
    }
  }
}

@Composable
private fun QuickActionButton(
  label: String,
  icon: ImageVector,
  accent: Color,
  tint: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .heightIn(min = 56.dp)
      .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    color = tint,
    onClick = onClick
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(20.dp)
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = accent,
        maxLines = 1
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryBreakdownCard(
  summary: DashboardSummary,
  cardPadding: Dp,
  expanded: Boolean,
  onToggleExpanded: () -> Unit,
  onSelectCategory: (ExpenseCategory) -> Unit,
  modifier: Modifier = Modifier
) {
  val reducedMotion = rememberIsReducedMotion()
  val allCats = summary.categoryBreakdown
  val topThree = allCats.take(3)
  val remaining = if (allCats.size > 3) allCats.drop(3) else emptyList()

  BentoCard(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(cardPadding)
    ) {
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Text(
          text = "بیشترین هزینه‌ها",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary
        )
        Text(
          text = "میانگین روزانه ${CurrencyUtils.formatCompactToman(summary.dailyAvgExpense)} تومان",
          style = MaterialTheme.typography.bodySmall.tabular(),
          color = TextMuted
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (allCats.isEmpty()) {
        Text(
          text = "در این دوره هنوز هزینه‌ای ثبت نشده است.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          topThree.forEach { catItem ->
            CategoryBreakdownRow(catItem = catItem, onClick = { onSelectCategory(catItem.category) })
          }
        }

        if (remaining.isNotEmpty()) {
          AnimatedVisibility(
            visible = expanded,
            enter = if (reducedMotion) fadeIn(tween(0)) else expandVertically() + fadeIn(),
            exit = if (reducedMotion) fadeOut(tween(0)) else shrinkVertically() + fadeOut()
          ) {
            Column(
              modifier = Modifier.padding(top = 12.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              remaining.forEach { catItem ->
                CategoryBreakdownRow(catItem = catItem, onClick = { onSelectCategory(catItem.category) })
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("dashboard_expand_categories"),
            shape = RoundedCornerShape(12.dp),
            color = SurfaceSubtle,
            onClick = onToggleExpanded
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = if (expanded) {
                  "بستن جزئیات دسته‌بندی‌ها"
                } else {
                  "مشاهده ${CurrencyUtils.toPersianDigits(remaining.size.toString())} دسته‌بندی دیگر"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = BrandIndigoDark
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = BrandIndigoDark,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CategoryBreakdownRow(
  catItem: com.example.model.CategoryBreakdownItem,
  onClick: () -> Unit
) {
  val frac = (catItem.percentage / 100f).coerceIn(0.04f, 1f)
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      CategoryIconBadge(category = catItem.category, size = 36.dp, iconSize = 18.dp)
      Text(
        text = catItem.category.labelEn,
        style = MaterialTheme.typography.titleSmall,
        color = TextPrimary,
        modifier = Modifier.weight(1f)
      )
      Text(
        text = CurrencyUtils.formatToman(catItem.amountToman),
        style = MaterialTheme.typography.labelLarge.tabular(),
        color = TextPrimary
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .height(7.dp)
          .clip(RoundedCornerShape(999.dp))
          .background(TrackNeutral)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(frac)
            .fillMaxHeight()
            .clip(RoundedCornerShape(999.dp))
            .background(catItem.category.color)
        )
      }
      Text(
        text = CurrencyUtils.formatPercent(catItem.percentage),
        style = MaterialTheme.typography.labelSmall.tabular(),
        color = TextMuted
      )
    }
  }
}

@Composable
private fun RecentActivityCard(
  summary: DashboardSummary,
  cardPadding: Dp,
  onViewAllTransactions: () -> Unit,
  onEditTransaction: (TransactionItem) -> Unit,
  modifier: Modifier = Modifier
) {
  BentoCard(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
    Column(modifier = Modifier.padding(vertical = 16.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = cardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "تراکنش‌های اخیر",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          modifier = Modifier.weight(1f)
        )
        Row(
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onViewAllTransactions)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("dashboard_view_all_button"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("مشاهده همه", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = BrandIndigoDark)
          Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = BrandIndigoDark,
            modifier = Modifier.size(16.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      if (summary.recentTransactions.isEmpty()) {
        Text(
          text = "هنوز تراکنشی ثبت نشده است. از دکمه‌های دسترسی سریع استفاده کنید.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          modifier = Modifier.padding(horizontal = cardPadding, vertical = 12.dp)
        )
      } else {
        val preview = summary.recentTransactions.take(4)
        preview.forEachIndexed { idx, txn ->
          val isIncome = txn.type == TransactionType.INCOME
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 64.dp)
              .clickable { onEditTransaction(txn) }
              .padding(horizontal = cardPadding, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            CategoryIconBadge(category = txn.category, size = 42.dp, iconSize = 20.dp)
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
              Text(
                text = txn.title,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
              )
              Text(
                text = "${txn.category.labelEn} · ${JalaliCalendar.formatDayShortFa(txn.jalaliYear, txn.jalaliMonth, txn.jalaliDay)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
              )
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Icon(
                imageVector = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                contentDescription = if (isIncome) "واریز" else "برداشت",
                tint = if (isIncome) IncomeEmeraldDark else ExpenseRoseDark,
                modifier = Modifier.size(14.dp)
              )
              Text(
                text = CurrencyUtils.formatSignedToman(txn.amountToman, isIncome, showUnit = true),
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = if (isIncome) IncomeEmeraldDark else TextPrimary
              )
            }
          }
          if (idx < preview.lastIndex) {
            HorizontalDivider(
              color = HairlineBorder,
              modifier = Modifier.padding(horizontal = cardPadding)
            )
          }
        }
      }
    }
  }
}
