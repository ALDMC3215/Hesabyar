package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TableRows
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ExpenseCategory
import com.example.model.LedgerViewMode
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.model.TypeFilter
import com.example.ui.components.BentoCard
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.CircularHeaderButton
import com.example.ui.components.EditorialTopBar
import com.example.ui.components.LedgerSkeletonList
import com.example.ui.theme.BrandIndigoDark
import com.example.ui.theme.BrandIndigoTint
import com.example.ui.theme.ExpenseRoseDark
import com.example.ui.theme.ExpenseRoseTint
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IncomeEmeraldDark
import com.example.ui.theme.IncomeEmeraldTint
import com.example.ui.theme.Obsidian
import com.example.ui.theme.RoseOnDark
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UndoTealOnDark
import com.example.ui.theme.rememberResponsiveMetrics
import com.example.ui.theme.tabular
import com.example.util.CurrencyUtils
import com.example.util.JalaliCalendar
import com.example.viewmodel.LedgerFilterState

@Composable
fun TransactionsScreen(
  transactions: List<TransactionItem>,
  filterState: LedgerFilterState,
  isLoading: Boolean,
  selectedYear: Int,
  selectedMonth: Int,
  bottomNavHeight: Dp = 88.dp,
  onStickySummaryMeasured: (Dp) -> Unit = {},
  onBack: () -> Unit,
  onOpenCalendarPicker: () -> Unit,
  onClearDayFilter: () -> Unit,
  onSearchChange: (String) -> Unit,
  onTypeFilterChange: (TypeFilter) -> Unit,
  onCategoryFilterChange: (ExpenseCategory?) -> Unit,
  onToggleMonthFilter: () -> Unit,
  onResetFilters: () -> Unit = {},
  onViewModeChange: (LedgerViewMode) -> Unit,
  onEdit: (TransactionItem) -> Unit,
  onDelete: (TransactionItem) -> Unit,
  modifier: Modifier = Modifier
) {
  var showCategoryMenu by remember { mutableStateOf(false) }
  val density = LocalDensity.current

  val hasActiveFilters = remember(filterState) {
    filterState.searchQuery.isNotBlank() ||
      filterState.typeFilter != TypeFilter.ALL ||
      filterState.selectedCategory != null ||
      filterState.filterByDay != null ||
      !filterState.filterBySelectedMonth
  }

  // Single-pass summary & date grouping for low GC overhead at 120Hz
  val ledgerStats = remember(transactions) {
    var inc = 0L
    var exp = 0L
    val map = LinkedHashMap<String, MutableList<TransactionItem>>()
    for (item in transactions) {
      if (item.type == TransactionType.INCOME) inc += item.amountToman else exp += item.amountToman
      map.getOrPut(item.dateKey) { mutableListOf() }.add(item)
    }
    Triple(map, inc, exp)
  }
  val groupedByDate = ledgerStats.first
  val filteredNet = ledgerStats.second - ledgerStats.third

  val monthLabel = remember(selectedYear, selectedMonth) {
    JalaliCalendar.formatMonthHeaderFa(selectedYear, selectedMonth)
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val metrics = rememberResponsiveMetrics(maxWidth)
    val hPad = metrics.screenPadding
    val isWideScreen = maxWidth >= 600.dp

    Column(modifier = Modifier.fillMaxSize()) {
      EditorialTopBar(
        title = "تراکنش‌ها",
        startIcon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
        startContentDescription = stringResource(R.string.cd_back),
        onStartClick = onBack,
        trailingActions = {
          CircularHeaderButton(
            icon = Icons.Rounded.CalendarMonth,
            contentDescription = "انتخاب تاریخ",
            onClick = onOpenCalendarPicker,
            tint = BrandIndigoDark
          )
          CircularHeaderButton(
            icon = if (filterState.viewMode == LedgerViewMode.LIST) Icons.Rounded.TableRows else Icons.Rounded.ViewAgenda,
            contentDescription = stringResource(R.string.cd_view_mode),
            onClick = {
              onViewModeChange(
                if (filterState.viewMode == LedgerViewMode.LIST) LedgerViewMode.TABLE else LedgerViewMode.LIST
              )
            },
            modifier = Modifier.testTag("ledger_view_toggle")
          )
        }
      )

      Spacer(modifier = Modifier.height(6.dp))

      // Comfortable 48dp segmented filter
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = hPad),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceSubtle
      ) {
        Row(modifier = Modifier.padding(4.dp)) {
          TypeFilter.entries.forEach { tf ->
            val selected = filterState.typeFilter == tf
            Surface(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("filter_type_${tf.name.lowercase()}"),
              shape = RoundedCornerShape(10.dp),
              color = if (selected) Obsidian else Color.Transparent,
              onClick = { onTypeFilterChange(tf) }
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                Text(
                  tf.labelEn,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (selected) Color.White else TextSecondary,
                  maxLines = 1
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = filterState.searchQuery,
        onValueChange = onSearchChange,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = hPad)
          .testTag("ledger_search_input"),
        placeholder = {
          Text(
            "جستجوی عنوان، دسته‌بندی یا مبلغ...",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
        trailingIcon = {
          if (filterState.searchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_clear), tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = SurfaceWhite,
          unfocusedContainerColor = SurfaceWhite,
          focusedBorderColor = Obsidian,
          unfocusedBorderColor = HairlineBorder
        )
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = hPad),
        horizontalArrangement = Arrangement.spacedBy(metrics.chipGap),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box {
          val catSelected = filterState.selectedCategory != null
          Surface(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("filter_category_chip"),
            shape = RoundedCornerShape(12.dp),
            color = if (catSelected) BrandIndigoTint else SurfaceWhite,
            border = BorderStroke(1.dp, if (catSelected) BrandIndigoDark else HairlineBorder),
            onClick = { showCategoryMenu = true }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = filterState.selectedCategory?.icon ?: Icons.Rounded.FilterList,
                contentDescription = null,
                tint = if (catSelected) BrandIndigoDark else TextSecondary,
                modifier = Modifier.size(17.dp)
              )
              Text(
                text = filterState.selectedCategory?.labelEn ?: "همه دسته‌ها",
                style = MaterialTheme.typography.labelMedium,
                color = if (catSelected) BrandIndigoDark else TextSecondary,
                maxLines = 1
              )
            }
          }
          DropdownMenu(
            expanded = showCategoryMenu,
            onDismissRequest = { showCategoryMenu = false },
            containerColor = SurfaceWhite
          ) {
            DropdownMenuItem(
              text = { Text("همه دسته‌ها", style = MaterialTheme.typography.bodyMedium, color = TextPrimary) },
              onClick = { onCategoryFilterChange(null); showCategoryMenu = false }
            )
            ExpenseCategory.entries.forEach { cat ->
              DropdownMenuItem(
                leadingIcon = { Icon(cat.icon, contentDescription = null, tint = cat.textColor, modifier = Modifier.size(18.dp)) },
                text = { Text(cat.labelEn, style = MaterialTheme.typography.bodyMedium, color = TextPrimary) },
                onClick = { onCategoryFilterChange(cat); showCategoryMenu = false }
              )
            }
          }
        }

        if (filterState.filterByDay != null) {
          Surface(
            modifier = Modifier.heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            color = Obsidian,
            onClick = onClearDayFilter
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Text(
                text = JalaliCalendar.formatDayShortFa(selectedYear, selectedMonth, filterState.filterByDay),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1
              )
              Icon(Icons.Rounded.Close, contentDescription = "پاک کردن فیلتر روز", tint = Color.White, modifier = Modifier.size(16.dp))
            }
          }
        } else {
          Surface(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("filter_month_scope_chip"),
            shape = RoundedCornerShape(12.dp),
            color = if (!filterState.filterBySelectedMonth) BrandIndigoTint else SurfaceWhite,
            border = BorderStroke(1.dp, if (!filterState.filterBySelectedMonth) BrandIndigoDark else HairlineBorder),
            onClick = onToggleMonthFilter
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = if (!filterState.filterBySelectedMonth) BrandIndigoDark else TextSecondary,
                modifier = Modifier.size(17.dp)
              )
              Text(
                text = if (filterState.filterBySelectedMonth) monthLabel else "همه ماه‌ها",
                style = MaterialTheme.typography.labelMedium,
                color = if (!filterState.filterBySelectedMonth) BrandIndigoDark else TextSecondary,
                maxLines = 1
              )
            }
          }
        }

        if (hasActiveFilters) {
          Surface(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("ledger_reset_filters"),
            shape = RoundedCornerShape(12.dp),
            color = ExpenseRoseTint,
            border = BorderStroke(1.dp, ExpenseRoseDark.copy(alpha = 0.28f)),
            onClick = onResetFilters
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
              Icon(Icons.Rounded.FilterListOff, contentDescription = null, tint = ExpenseRoseDark, modifier = Modifier.size(16.dp))
              Text("پاک کردن فیلترها", style = MaterialTheme.typography.labelMedium, color = ExpenseRoseDark, fontWeight = FontWeight.Bold, maxLines = 1)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      when {
        isLoading -> {
          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LedgerSkeletonList(count = 5, horizontalPadding = hPad)
          }
        }
        transactions.isEmpty() -> {
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = hPad, vertical = 12.dp),
            contentAlignment = Alignment.Center
          ) {
            BentoCard(shape = RoundedCornerShape(24.dp)) {
              Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = TextMuted, modifier = Modifier.size(38.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text("تراکنشی پیدا نشد", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = if (hasActiveFilters) {
                    "تراکنشی با فیلترهای فعلی مطابقت ندارد."
                  } else {
                    "برای این ماه تراکنشی ثبت نشده است. با دکمه + اولین تراکنش را ثبت کنید."
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary
                )
                if (hasActiveFilters) {
                  Spacer(modifier = Modifier.height(14.dp))
                  Button(
                    onClick = onResetFilters,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Obsidian),
                    modifier = Modifier
                      .heightIn(min = 48.dp)
                      .testTag("ledger_empty_reset_filters")
                  ) {
                    Icon(Icons.Rounded.FilterListOff, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("پاک کردن فیلترها", style = MaterialTheme.typography.labelLarge)
                  }
                }
              }
            }
          }
        }
        filterState.viewMode == LedgerViewMode.TABLE && isWideScreen -> {
          // Spacious multi-column table exclusively on wide layouts (>= 600dp)
          LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = hPad, end = hPad, bottom = 12.dp)
          ) {
            item(key = "table_header") {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = SurfaceSubtle,
                border = BorderStroke(1.dp, HairlineBorder)
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  Text("تاریخ", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.weight(0.18f), maxLines = 1)
                  Text("عنوان", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.weight(0.32f), maxLines = 1)
                  Text("دسته‌بندی", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.weight(0.18f), maxLines = 1)
                  Text("مبلغ (ت)", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.weight(0.24f), maxLines = 1)
                  Box(modifier = Modifier.size(48.dp))
                }
              }
            }
            items(transactions, key = { it.id }) { item ->
              val isIncome = item.type == TransactionType.INCOME
              Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceWhite,
                onClick = { onEdit(item) }
              ) {
                Column {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .heightIn(min = 58.dp)
                      .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                  ) {
                    Text(
                      JalaliCalendar.formatDayShortFa(item.jalaliYear, item.jalaliMonth, item.jalaliDay),
                      style = MaterialTheme.typography.labelSmall.tabular(),
                      color = TextSecondary,
                      maxLines = 1,
                      modifier = Modifier.weight(0.18f)
                    )
                    Text(
                      item.title,
                      style = MaterialTheme.typography.labelMedium,
                      color = TextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(0.32f)
                    )
                    Text(
                      item.category.labelEn,
                      style = MaterialTheme.typography.labelSmall,
                      color = item.category.textColor,
                      maxLines = 1,
                      modifier = Modifier.weight(0.18f)
                    )
                    Text(
                      CurrencyUtils.formatSignedToman(item.amountToman, isIncome, showUnit = true),
                      style = MaterialTheme.typography.labelMedium.tabular(),
                      fontWeight = FontWeight.Bold,
                      color = if (isIncome) IncomeEmeraldDark else ExpenseRoseDark,
                      modifier = Modifier.weight(0.24f),
                      maxLines = 1
                    )
                    TransactionRowMenuButton(
                      item = item,
                      onEdit = { onEdit(item) },
                      onDelete = { onDelete(item) }
                    )
                  }
                  HorizontalDivider(color = HairlineBorder)
                }
              }
            }
          }
        }
        filterState.viewMode == LedgerViewMode.TABLE -> {
          // On mobile (< 600dp), avoid squeezing 4 columns: render compact two-line ledger table cards
          LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = hPad, end = hPad, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(transactions, key = { it.id }) { item ->
              val isIncome = item.type == TransactionType.INCOME
              BentoCard(shape = RoundedCornerShape(16.dp), onClick = { onEdit(item) }) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                      text = item.title,
                      style = MaterialTheme.typography.labelLarge,
                      color = TextPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      text = "${JalaliCalendar.formatDayShortFa(item.jalaliYear, item.jalaliMonth, item.jalaliDay)} · ${item.category.labelEn}",
                      style = MaterialTheme.typography.labelSmall.tabular(),
                      color = TextSecondary,
                      maxLines = 1
                    )
                  }
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                  ) {
                    Icon(
                      imageVector = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                      contentDescription = item.type.labelEn,
                      tint = if (isIncome) IncomeEmeraldDark else ExpenseRoseDark,
                      modifier = Modifier.size(14.dp)
                    )
                    Text(
                      text = CurrencyUtils.formatSignedToman(item.amountToman, isIncome, showUnit = true),
                      style = MaterialTheme.typography.labelLarge.tabular(),
                      color = if (isIncome) IncomeEmeraldDark else ExpenseRoseDark,
                      maxLines = 1
                    )
                  }
                  TransactionRowMenuButton(
                    item = item,
                    onEdit = { onEdit(item) },
                    onDelete = { onDelete(item) }
                  )
                }
              }
            }
          }
        }
        else -> {
          LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = hPad, end = hPad, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            groupedByDate.forEach { (dateKey, dayItems) ->
              val sample = dayItems.first()
              val dayNet = dayItems.sumOf { if (it.type == TransactionType.INCOME) it.amountToman else -it.amountToman }
              item(key = "header_$dateKey") {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    JalaliCalendar.formatDayFullFa(sample.jalaliYear, sample.jalaliMonth, sample.jalaliDay),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (dayNet >= 0L) IncomeEmeraldTint else ExpenseRoseTint
                  ) {
                    Text(
                      CurrencyUtils.formatSignedToman(dayNet, dayNet >= 0L, showUnit = true),
                      style = MaterialTheme.typography.labelSmall.tabular(),
                      color = if (dayNet >= 0L) IncomeEmeraldDark else ExpenseRoseDark,
                      maxLines = 1,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                  }
                }
              }
              items(dayItems, key = { it.id }) { txn ->
                LedgerItemCard(item = txn, onEdit = { onEdit(txn) }, onDelete = { onDelete(txn) })
              }
            }
          }
        }
      }

      // Sticky summary bar measured dynamically so bottom nav & floating toast never overlap
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .onSizeChanged { size ->
            onStickySummaryMeasured(with(density) { size.height.toDp() })
          }
          .then(if (bottomNavHeight == 0.dp) Modifier.navigationBarsPadding() else Modifier)
          .padding(horizontal = hPad)
          .padding(top = 6.dp, bottom = if (bottomNavHeight > 0.dp) bottomNavHeight + 4.dp else 12.dp)
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          color = Obsidian
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              "${CurrencyUtils.toPersianDigits(transactions.size.toString())} تراکنش",
              style = MaterialTheme.typography.labelLarge.tabular(),
              color = Color.White.copy(alpha = 0.88f),
              maxLines = 1
            )
            Spacer(modifier = Modifier.width(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
              Icon(
                imageVector = if (filteredNet >= 0L) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                contentDescription = null,
                tint = if (filteredNet >= 0L) UndoTealOnDark else RoseOnDark,
                modifier = Modifier.size(16.dp)
              )
              Text(
                "خالص: ${CurrencyUtils.formatSignedToman(filteredNet, filteredNet >= 0L, showUnit = true)}",
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = if (filteredNet >= 0L) UndoTealOnDark else RoseOnDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LedgerItemCard(
  item: TransactionItem,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  val isIncome = item.type == TransactionType.INCOME
  BentoCard(shape = RoundedCornerShape(20.dp), onClick = onEdit) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      CategoryIconBadge(category = item.category, size = 42.dp, iconSize = 20.dp)

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            item.title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
          )
          if (item.source == "sms") {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(BrandIndigoTint)
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text("پیامک", fontSize = 10.sp, color = BrandIndigoDark, fontWeight = FontWeight.Bold)
            }
          }
        }
        Text(
          buildString {
            append(item.category.labelEn)
            if (item.timeText.isNotEmpty()) append(" · ${CurrencyUtils.toPersianDigits(item.timeText)}")
            if (item.note.isNotEmpty()) append(" · ${item.note}")
          },
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Column(horizontalAlignment = Alignment.End) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Icon(
            imageVector = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
            contentDescription = item.type.labelEn,
            tint = if (isIncome) IncomeEmeraldDark else ExpenseRoseDark,
            modifier = Modifier.size(14.dp)
          )
          Text(
            CurrencyUtils.formatSignedToman(item.amountToman, isIncome, showUnit = true),
            style = MaterialTheme.typography.labelLarge.tabular(),
            color = if (isIncome) IncomeEmeraldDark else TextPrimary,
            maxLines = 1
          )
        }
      }

      TransactionRowMenuButton(
        item = item,
        onEdit = onEdit,
        onDelete = onDelete
      )
    }
  }
}

@Composable
private fun TransactionRowMenuButton(
  item: TransactionItem,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  var expanded by remember { mutableStateOf(false) }
  Box {
    IconButton(
      onClick = { expanded = true },
      modifier = Modifier.testTag("txn_menu_${item.id}")
    ) {
      Icon(
        imageVector = Icons.Rounded.MoreVert,
        contentDescription = "گزینه‌های تراکنش",
        tint = TextSecondary,
        modifier = Modifier.size(20.dp)
      )
    }
    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      containerColor = SurfaceWhite
    ) {
      DropdownMenuItem(
        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, tint = BrandIndigoDark, modifier = Modifier.size(18.dp)) },
        text = { Text("ویرایش", style = MaterialTheme.typography.bodyMedium, color = TextPrimary) },
        modifier = Modifier.testTag("txn_edit_${item.id}"),
        onClick = {
          expanded = false
          onEdit()
        }
      )
      DropdownMenuItem(
        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = ExpenseRoseDark, modifier = Modifier.size(18.dp)) },
        text = { Text("حذف", style = MaterialTheme.typography.bodyMedium, color = ExpenseRoseDark) },
        modifier = Modifier.testTag("txn_delete_${item.id}"),
        onClick = {
          expanded = false
          onDelete()
        }
      )
    }
  }
}
