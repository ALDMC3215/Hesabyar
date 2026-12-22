package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.BrandIndigoDark
import com.example.ui.theme.BrandIndigoTint
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tabular
import com.example.util.CurrencyUtils
import com.example.util.JalaliCalendar
import com.example.util.JalaliDate

private enum class CalendarMode(val label: String) {
  DAY("روز"),
  MONTH("ماه"),
  YEAR("سال")
}

/**
 * Full Persian Shamsi (Jalali) calendar picker modal with accurate weekday headers (ش تا ج),
 * proper first-weekday RTL grid alignment, and distinct Today / Selected / Unavailable visuals.
 */
@Composable
fun FullCalendarPickerDialog(
  initialYear: Int,
  initialMonth: Int,
  daysWithActivity: Set<Int> = emptySet(),
  maxSelectableDate: JalaliDate? = null,
  onDismiss: () -> Unit,
  onSelectMonth: (year: Int, month: Int) -> Unit,
  onSelectDay: (year: Int, month: Int, day: Int) -> Unit
) {
  var viewYear by remember { mutableIntStateOf(initialYear) }
  var viewMonth by remember { mutableIntStateOf(initialMonth) }
  var selectedDay by remember { mutableStateOf<Int?>(null) }
  var mode by remember { mutableStateOf(CalendarMode.DAY) }

  val today = remember { JalaliCalendar.today() }
  val gridRows = remember(viewYear, viewMonth) { JalaliCalendar.buildMonthGrid(viewYear, viewMonth) }
  val shamsiHeader = JalaliCalendar.formatMonthHeaderFa(viewYear, viewMonth)

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 18.dp)
        .widthIn(max = 420.dp),
      shape = RoundedCornerShape(28.dp),
      color = SurfaceWhite,
      border = BorderStroke(1.dp, HairlineBorder)
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(18.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = shamsiHeader,
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary
            )
            Text(
              text = "تقویم شمسی",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.testTag("calendar_close_button")) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close), tint = TextSecondary)
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = SurfaceSubtle
        ) {
          Row(modifier = Modifier.padding(4.dp)) {
            CalendarMode.entries.forEach { m ->
              val selected = mode == m
              Surface(
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("calendar_mode_${m.name.lowercase()}"),
                shape = RoundedCornerShape(10.dp),
                color = if (selected) Obsidian else Color.Transparent,
                onClick = { mode = m }
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = m.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) Color.White else TextSecondary
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (mode) {
          CalendarMode.DAY -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              IconButton(onClick = {
                val (py, pm) = JalaliCalendar.previousMonth(viewYear, viewMonth)
                viewYear = py; viewMonth = pm; selectedDay = null
              }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = stringResource(R.string.cd_prev_month))
              }
              Text(
                text = shamsiHeader,
                style = MaterialTheme.typography.titleSmall.tabular(),
                fontWeight = FontWeight.Bold,
                color = TextPrimary
              )
              IconButton(onClick = {
                val (ny, nm) = JalaliCalendar.nextMonth(viewYear, viewMonth)
                viewYear = ny; viewMonth = nm; selectedDay = null
              }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = stringResource(R.string.cd_next_month))
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // RTL Persian weekday header row: شنبه تا جمعه
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("calendar_weekday_headers"),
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
                      val cellDate = JalaliDate(viewYear, viewMonth, d)
                      val isToday = viewYear == today.year && viewMonth == today.month && d == today.day
                      val isSelected = selectedDay == d
                      val hasActivity = viewYear == initialYear && viewMonth == initialMonth && d in daysWithActivity
                      val isUnavailable = maxSelectableDate != null && JalaliCalendar.isAfter(cellDate, maxSelectableDate)

                      Surface(
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp)
                          .semantics {
                            contentDescription = buildString {
                              append(cellDate.formatDayFullFa())
                              if (isToday) append("، امروز")
                              if (hasActivity) append("، دارای تراکنش")
                              if (isUnavailable) append("، غیرقابل انتخاب")
                            }
                          }
                          .testTag("calendar_day_${viewYear}_${viewMonth}_$d"),
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                          isUnavailable -> SurfaceSubtle.copy(alpha = 0.4f)
                          isSelected -> Obsidian
                          isToday -> BrandIndigoTint
                          else -> SurfaceSubtle.copy(alpha = 0.72f)
                        },
                        border = if (isToday && !isSelected) BorderStroke(1.5.dp, BrandIndigoDark) else null,
                        enabled = !isUnavailable,
                        onClick = { selectedDay = d }
                      ) {
                        Column(
                          horizontalAlignment = Alignment.CenterHorizontally,
                          verticalArrangement = Arrangement.Center
                        ) {
                          Text(
                            text = CurrencyUtils.toPersianDigits(d.toString()),
                            fontSize = 13.sp,
                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                              isUnavailable -> TextMuted.copy(alpha = 0.5f)
                              isSelected -> Color.White
                              isToday -> BrandIndigoDark
                              else -> TextPrimary
                            },
                            textAlign = TextAlign.Center
                          )
                          if (hasActivity && !isUnavailable) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                              modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color.White else BrandIndigoDark)
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          CalendarMode.MONTH -> {
            val monthGrid = (1..12).chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              monthGrid.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  row.forEach { m ->
                    val isSelected = viewMonth == m
                    Surface(
                      modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                      shape = RoundedCornerShape(14.dp),
                      color = if (isSelected) Obsidian else SurfaceSubtle,
                      onClick = {
                        viewMonth = m
                        selectedDay = null
                        mode = CalendarMode.DAY
                      }
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text(
                          text = JalaliCalendar.monthNameFa(m),
                          style = MaterialTheme.typography.labelLarge,
                          color = if (isSelected) Color.White else TextPrimary
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          CalendarMode.YEAR -> {
            val yearList = ((today.year - 4)..(today.year + 4)).toList().chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              yearList.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  row.forEach { y ->
                    val isSelected = viewYear == y
                    Surface(
                      modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                      shape = RoundedCornerShape(14.dp),
                      color = if (isSelected) Obsidian else SurfaceSubtle,
                      onClick = {
                        viewYear = y
                        selectedDay = null
                        mode = CalendarMode.MONTH
                      }
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text(
                          text = CurrencyUtils.toPersianDigits(y.toString()),
                          style = MaterialTheme.typography.titleSmall.tabular(),
                          color = if (isSelected) Color.White else TextPrimary
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(
            onClick = {
              viewYear = today.year
              viewMonth = today.month
              selectedDay = null
              onSelectMonth(today.year, today.month)
              onDismiss()
            },
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Text("امروز", color = BrandIndigoDark, fontWeight = FontWeight.Bold)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
              Text("انصراف", color = TextSecondary)
            }
            Button(
              onClick = {
                val chosenDay = selectedDay
                if (chosenDay != null) {
                  onSelectDay(viewYear, viewMonth, chosenDay)
                } else {
                  onSelectMonth(viewYear, viewMonth)
                }
                onDismiss()
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Obsidian),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("calendar_apply_button")
            ) {
              Text(if (selectedDay != null) "مشاهده روز" else "تأیید")
            }
          }
        }
      }
    }
  }
}
