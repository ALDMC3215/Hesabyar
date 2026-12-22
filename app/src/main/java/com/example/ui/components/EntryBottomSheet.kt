package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.ExpenseCategory
import com.example.model.TransactionItem
import com.example.model.TransactionType
import com.example.ui.theme.BrandIndigoDark
import com.example.ui.theme.BrandIndigoTint
import com.example.ui.theme.ExpenseRoseDark
import com.example.ui.theme.ExpenseRoseTint
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IncomeEmeraldDark
import com.example.ui.theme.IncomeEmeraldTint
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tabular
import com.example.util.CalculatorEngine
import com.example.util.CurrencyUtils
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEntryBottomSheet(
  editingItem: TransactionItem?,
  defaultType: TransactionType = TransactionType.EXPENSE,
  prefilledAmount: Long?,
  defaultYear: Int,
  defaultMonth: Int,
  onDismiss: () -> Unit,
  onSave: (TransactionItem) -> Unit,
  onDelete: ((TransactionItem) -> Unit)? = null
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val today = remember { JalaliCalendar.today() }
  val reducedMotion = rememberIsReducedMotion()
  val haptic = LocalHapticFeedback.current

  var type by remember(editingItem, defaultType) {
    mutableStateOf(editingItem?.type ?: defaultType)
  }
  var expression by remember(editingItem, prefilledAmount) {
    mutableStateOf((editingItem?.amountToman ?: prefilledAmount)?.toString() ?: "")
  }
  var title by remember(editingItem) { mutableStateOf(editingItem?.title ?: "") }
  var selectedCategory by remember(editingItem, defaultType) {
    mutableStateOf(
      editingItem?.category
        ?: if (defaultType == TransactionType.INCOME) ExpenseCategory.INCOME else ExpenseCategory.FOOD
    )
  }
  var selectedDate by remember(editingItem, defaultYear, defaultMonth) {
    mutableStateOf(
      if (editingItem != null) {
        JalaliDate(editingItem.jalaliYear, editingItem.jalaliMonth, editingItem.jalaliDay)
      } else {
        today
      }
    )
  }
  var note by remember(editingItem) { mutableStateOf(editingItem?.note ?: "") }
  var showKeypad by remember { mutableStateOf(true) }
  var showAllCategories by remember(editingItem) { mutableStateOf(editingItem != null) }
  var showDetails by remember(editingItem) { mutableStateOf(editingItem != null) }
  var showDatePicker by remember { mutableStateOf(false) }
  var showDeleteConfirm by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  val evalResult = remember(expression) { CalculatorEngine.evaluate(expression) }
  val activeColor by animateColorAsState(
    targetValue = if (type == TransactionType.EXPENSE) ExpenseRoseDark else IncomeEmeraldDark,
    animationSpec = if (reducedMotion) tween(0) else tween(180),
    label = "entryActiveColor"
  )
  val activeTint by animateColorAsState(
    targetValue = if (type == TransactionType.EXPENSE) ExpenseRoseTint else IncomeEmeraldTint,
    animationSpec = if (reducedMotion) tween(0) else tween(180),
    label = "entryActiveTint"
  )

  val quickCategories = remember(type, selectedCategory) {
    val base = if (type == TransactionType.INCOME) {
      listOf(ExpenseCategory.INCOME, ExpenseCategory.RECEIVABLE, ExpenseCategory.MISC)
    } else {
      listOf(ExpenseCategory.FOOD, ExpenseCategory.TRANSPORT, ExpenseCategory.BILLS, ExpenseCategory.SHOPPING)
    }
    if (selectedCategory in base) base else listOf(selectedCategory) + base.take(3)
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = SurfaceWhite,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .imePadding()
    ) {
      // Scrollable entry body
      Column(
        modifier = Modifier
          .weight(1f, fill = false)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (editingItem == null) "ثبت تراکنش جدید" else "ویرایش تراکنش",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
          )
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("entry_close_button")) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = TextSecondary)
          }
        }

        // Expense vs Income toggle
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = SurfaceSubtle
        ) {
          Row(modifier = Modifier.padding(4.dp)) {
            TransactionType.entries.forEach { t ->
              val selected = type == t
              val pillColor = if (t == TransactionType.EXPENSE) ExpenseRoseDark else IncomeEmeraldDark
              Surface(
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("entry_type_${t.name.lowercase()}"),
                shape = RoundedCornerShape(12.dp),
                color = if (selected) pillColor else Color.Transparent,
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  type = t
                  if (t == TransactionType.INCOME && selectedCategory.defaultType == TransactionType.EXPENSE) {
                    selectedCategory = ExpenseCategory.INCOME
                  } else if (t == TransactionType.EXPENSE && selectedCategory.defaultType == TransactionType.INCOME) {
                    selectedCategory = ExpenseCategory.FOOD
                  }
                }
              ) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = if (t == TransactionType.INCOME) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                    contentDescription = null,
                    tint = if (selected) Color.White else TextSecondary,
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(t.labelEn, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else TextSecondary)
                }
              }
            }
          }
        }

        // Amount Display + Built-in Calculator toggle (explicit LTR for numbers & operators)
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("entry_amount_display"),
          shape = RoundedCornerShape(20.dp),
          color = activeTint,
          border = BorderStroke(1.5.dp, activeColor.copy(alpha = 0.28f)),
          onClick = { showKeypad = !showKeypad }
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                  Text(
                    text = if (CalculatorEngine.hasOperator(expression)) {
                      CalculatorEngine.formatDisplayExpression(expression)
                    } else {
                      "مبلغ به تومان"
                    },
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = activeColor
                  )
                  Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                      text = if (expression.isEmpty()) "۰" else evalResult.displayText,
                      style = MaterialTheme.typography.headlineMedium.tabular(),
                      fontSize = 26.sp,
                      color = if (evalResult.isError) ExpenseRoseDark else TextPrimary,
                      maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "تومان",
                      style = MaterialTheme.typography.bodySmall,
                      color = TextSecondary,
                      modifier = Modifier.padding(bottom = 3.dp)
                    )
                  }
                }
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = SurfaceWhite) {
              Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Calculate, contentDescription = null, tint = activeColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  imageVector = if (showKeypad) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                  contentDescription = if (showKeypad) "بستن ماشین‌حساب" else "باز کردن ماشین‌حساب",
                  tint = TextSecondary,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }

        // Quick preset chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          listOf(100_000L to "+۱۰۰,۰۰۰", 500_000L to "+۵۰۰,۰۰۰", 1_000_000L to "+۱,۰۰۰,۰۰۰").forEach { (preset, label) ->
            Surface(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("entry_preset_$preset"),
              shape = RoundedCornerShape(12.dp),
              color = BrandIndigoTint,
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val currentVal = CalculatorEngine.evaluate(expression).value?.toLong() ?: 0L
                expression = (currentVal + preset).coerceAtLeast(0L).toString()
                errorText = null
              }
            ) {
              Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                Text(label, style = MaterialTheme.typography.labelMedium.tabular(), color = BrandIndigoDark, fontWeight = FontWeight.Bold)
              }
            }
          }
        }

        AnimatedVisibility(
          visible = showKeypad,
          enter = if (reducedMotion) fadeIn(tween(0)) else expandVertically() + fadeIn(),
          exit = if (reducedMotion) fadeOut(tween(0)) else shrinkVertically() + fadeOut()
        ) {
          CalculatorKeypad(
            onKey = { key ->
              errorText = null
              when (key) {
                "C" -> expression = ""
                "DEL" -> expression = CalculatorEngine.backspace(expression)
                "=" -> if (!evalResult.isError && evalResult.value != null && evalResult.asciiDisplayText.isNotEmpty()) {
                  expression = evalResult.asciiDisplayText
                }
                else -> expression = CalculatorEngine.appendToken(expression, key)
              }
            }
          )
        }

        // Frequent quick categories + expandable full category list
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("دسته‌بندی", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
          TextButton(
            onClick = { showAllCategories = !showAllCategories },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("entry_all_categories_toggle")
          ) {
            Text(
              text = if (showAllCategories) "دسته‌های پرتکرار" else "همه دسته‌ها",
              style = MaterialTheme.typography.labelMedium,
              color = BrandIndigoDark,
              fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = if (showAllCategories) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = null,
              tint = BrandIndigoDark,
              modifier = Modifier.size(18.dp)
            )
          }
        }

        val displayedCategories = if (showAllCategories) ExpenseCategory.entries else quickCategories
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          displayedCategories.forEach { cat ->
            val selected = selectedCategory == cat
            Surface(
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("entry_cat_${cat.id}"),
              shape = RoundedCornerShape(14.dp),
              color = if (selected) Obsidian else cat.tint,
              border = if (selected) null else BorderStroke(1.dp, cat.textColor.copy(alpha = 0.18f)),
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                selectedCategory = cat
                if (title.isBlank()) title = cat.suggestions.firstOrNull().orEmpty()
              }
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Icon(
                  imageVector = cat.icon,
                  contentDescription = null,
                  tint = if (selected) Color.White else cat.textColor,
                  modifier = Modifier.size(16.dp)
                )
                Text(
                  text = cat.labelEn,
                  style = MaterialTheme.typography.labelMedium,
                  color = if (selected) Color.White else TextPrimary,
                  maxLines = 1
                )
              }
            }
          }
        }

        // Progressive disclosure toggle for Title, Date & Note
        val dateSummary = if (selectedDate == today) "امروز" else selectedDate.formatDayShortFa()
        val titleSummary = title.trim().ifEmpty { selectedCategory.labelEn }
        val noteSummary = if (note.isBlank()) "بدون یادداشت" else "دارای یادداشت"

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("entry_details_toggle"),
          shape = RoundedCornerShape(16.dp),
          color = SurfaceSubtle.copy(alpha = 0.7f),
          border = BorderStroke(1.dp, HairlineBorder),
          onClick = { showDetails = !showDetails }
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(Icons.Rounded.Tune, contentDescription = null, tint = BrandIndigoDark, modifier = Modifier.size(18.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("جزئیات تراکنش (عنوان، تاریخ، یادداشت)", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
              Text(
                text = "$dateSummary · $titleSummary · $noteSummary",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Icon(
              imageVector = if (showDetails) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = null,
              tint = TextSecondary,
              modifier = Modifier.size(20.dp)
            )
          }
        }

        AnimatedVisibility(
          visible = showDetails,
          enter = if (reducedMotion) fadeIn(tween(0)) else expandVertically() + fadeIn(),
          exit = if (reducedMotion) fadeOut(tween(0)) else shrinkVertically() + fadeOut()
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = title,
              onValueChange = {
                title = it
                errorText = null
              },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("entry_title_input"),
              label = { Text("عنوان (مثلاً ناهار، اسنپ، حقوق)") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Obsidian,
                unfocusedBorderColor = HairlineBorder,
                focusedContainerColor = SurfaceSubtle.copy(alpha = 0.45f),
                unfocusedContainerColor = SurfaceSubtle.copy(alpha = 0.45f)
              )
            )

            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("entry_date_button"),
              shape = RoundedCornerShape(16.dp),
              color = SurfaceSubtle.copy(alpha = 0.65f),
              border = BorderStroke(1.dp, HairlineBorder),
              onClick = { showDatePicker = true }
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = BrandIndigoDark, modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("تاریخ شمسی", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
                Text(
                  text = selectedDate.formatDayFullFa(),
                  style = MaterialTheme.typography.labelLarge.tabular(),
                  color = TextPrimary
                )
              }
            }

            OutlinedTextField(
              value = note,
              onValueChange = { note = it },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("entry_note_input"),
              label = { Text("یادداشت اختیاری") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Obsidian,
                unfocusedBorderColor = HairlineBorder,
                focusedContainerColor = SurfaceSubtle.copy(alpha = 0.45f),
                unfocusedContainerColor = SurfaceSubtle.copy(alpha = 0.45f)
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
      }

      // Pinned footer: validation feedback + primary Save + Delete (in edit mode)
      HorizontalDivider(color = HairlineBorder)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(SurfaceWhite)
          .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        if (errorText != null) {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("entry_error_banner"),
            shape = RoundedCornerShape(12.dp),
            color = ExpenseRoseTint,
            border = BorderStroke(1.dp, ExpenseRoseDark.copy(alpha = 0.25f))
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = ExpenseRoseDark, modifier = Modifier.size(18.dp))
              Text(errorText.orEmpty(), style = MaterialTheme.typography.bodySmall, color = ExpenseRoseDark)
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          if (editingItem != null && onDelete != null) {
            OutlinedButton(
              onClick = { showDeleteConfirm = true },
              modifier = Modifier
                .heightIn(min = 52.dp)
                .testTag("entry_delete_button"),
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, ExpenseRoseDark.copy(alpha = 0.35f)),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = ExpenseRoseDark)
            ) {
              Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("حذف", style = MaterialTheme.typography.labelLarge)
            }
          }

          Button(
            onClick = {
              val amount = CalculatorEngine.evaluateToPositiveToman(expression)
              if (amount == null) {
                errorText = "لطفاً مبلغ معتبر و بزرگ‌تر از صفر وارد کنید"
              } else {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSave(
                  TransactionItem(
                    id = editingItem?.id ?: 0L,
                    title = title.trim().ifEmpty { selectedCategory.labelEn },
                    amountToman = amount,
                    type = type,
                    category = selectedCategory,
                    jalaliYear = selectedDate.year,
                    jalaliMonth = selectedDate.month,
                    jalaliDay = selectedDate.day,
                    timeText = editingItem?.timeText?.ifEmpty { JalaliCalendar.currentTimeFormatted() }
                      ?: JalaliCalendar.currentTimeFormatted(),
                    note = note.trim(),
                    source = editingItem?.source ?: "manual",
                    createdAtMillis = editingItem?.createdAtMillis ?: System.currentTimeMillis()
                  )
                )
              }
            },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 52.dp)
              .testTag("entry_save_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Obsidian)
          ) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (editingItem == null) "ثبت تراکنش" else "ذخیره تغییرات",
              style = MaterialTheme.typography.labelLarge
            )
          }
        }
      }
    }
  }

  if (showDatePicker) {
    EditorialDatePickerDialog(
      initialDate = selectedDate,
      onDismiss = { showDatePicker = false },
      onConfirm = { picked ->
        selectedDate = picked
        showDatePicker = false
      }
    )
  }

  if (showDeleteConfirm && editingItem != null && onDelete != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirm = false },
      containerColor = SurfaceWhite,
      shape = RoundedCornerShape(24.dp),
      title = { Text("حذف تراکنش؟", style = MaterialTheme.typography.titleMedium, color = TextPrimary) },
      text = {
        Text(
          "آیا مطمئن هستید که می‌خواهید «${editingItem.title}» را حذف کنید؟",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirm = false
            onDelete(editingItem)
          },
          colors = ButtonDefaults.buttonColors(containerColor = ExpenseRoseDark),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("entry_confirm_delete_button")
        ) {
          Text("حذف")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirm = false }, modifier = Modifier.heightIn(min = 48.dp)) {
          Text("انصراف", color = TextSecondary)
        }
      }
    )
  }
}

@Composable
private fun EditorialDatePickerDialog(
  initialDate: JalaliDate,
  onDismiss: () -> Unit,
  onConfirm: (JalaliDate) -> Unit
) {
  val today = remember { JalaliCalendar.today() }
  var year by remember { mutableIntStateOf(initialDate.year) }
  var month by remember { mutableIntStateOf(initialDate.month) }
  var day by remember { mutableIntStateOf(initialDate.day) }
  val maxDays = JalaliCalendar.daysInMonth(year, month)
  if (day > maxDays) day = maxDays
  val gridRows = remember(year, month) { JalaliCalendar.buildMonthGrid(year, month) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 18.dp)
        .widthIn(max = 420.dp),
      shape = RoundedCornerShape(26.dp),
      color = SurfaceWhite,
      border = BorderStroke(1.dp, HairlineBorder)
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(18.dp)
      ) {
        Text("انتخاب تاریخ شمسی", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = {
            val (py, pm) = JalaliCalendar.previousMonth(year, month)
            year = py; month = pm
          }) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = stringResource(R.string.cd_prev_month))
          }
          Text(
            text = JalaliCalendar.formatMonthHeaderFa(year, month),
            style = MaterialTheme.typography.titleSmall.tabular(),
            fontWeight = FontWeight.Bold,
            color = TextPrimary
          )
          IconButton(onClick = {
            val (ny, nm) = JalaliCalendar.nextMonth(year, month)
            year = ny; month = nm
          }) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = stringResource(R.string.cd_next_month))
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Persian weekday headers: ش ی د س چ پ ج (aligned RTL)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          JalaliCalendar.weekDaysShortFa.forEach { w ->
            Box(modifier = Modifier.weight(1f).padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
              Text(
                text = w,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = TextMuted
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          gridRows.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              week.forEach { d ->
                if (d == null) {
                  Spacer(modifier = Modifier.weight(1f).heightIn(min = 48.dp))
                } else {
                  val isSelected = d == day
                  val isToday = year == today.year && month == today.month && d == today.day
                  Surface(
                    modifier = Modifier
                      .weight(1f)
                      .heightIn(min = 48.dp)
                      .semantics {
                        contentDescription = buildString {
                          append(JalaliCalendar.formatDayFullFa(year, month, d))
                          if (isToday) append("، امروز")
                        }
                      },
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                      isSelected -> Obsidian
                      isToday -> BrandIndigoTint
                      else -> SurfaceSubtle
                    },
                    border = if (isToday && !isSelected) BorderStroke(1.5.dp, BrandIndigoDark) else null,
                    onClick = { day = d }
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = CurrencyUtils.toPersianDigits(d.toString()),
                        fontSize = 13.sp,
                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                          isSelected -> Color.White
                          isToday -> BrandIndigoDark
                          else -> TextPrimary
                        },
                        textAlign = TextAlign.Center
                      )
                    }
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(
            onClick = {
              year = today.year; month = today.month; day = today.day
            },
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Text("امروز", color = BrandIndigoDark, fontWeight = FontWeight.Bold)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("انصراف", color = TextSecondary) }
            Button(
              onClick = { onConfirm(JalaliDate(year, month, day)) },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Obsidian),
              modifier = Modifier.heightIn(min = 48.dp)
            ) {
              Text("تأیید")
            }
          }
        }
      }
    }
  }
}
