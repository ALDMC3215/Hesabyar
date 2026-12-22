package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DailySpendPoint
import com.example.model.DashboardRange
import com.example.ui.theme.BarMuted
import com.example.ui.theme.BrandIndigoDark
import com.example.ui.theme.BrandIndigoTint
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrackNeutral
import com.example.ui.theme.WarningAmberDark
import com.example.ui.theme.tabular
import com.example.util.CurrencyUtils

/**
 * Restrained Persian daily spending bar chart with true zero-height zero-spend days,
 * readable Y-axis reference labels, legend, reduced-motion awareness, and WCAG AA accessibility.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyActivityBarCard(
  totalExpense: Long,
  budget: Long,
  dailyAvg: Long,
  points: List<DailySpendPoint>,
  selectedRange: DashboardRange,
  onSelectRange: (DashboardRange) -> Unit,
  cardPadding: Dp = 20.dp,
  modifier: Modifier = Modifier
) {
  val reducedMotion = rememberIsReducedMotion()
  val haptic = LocalHapticFeedback.current

  var selectedIdx by remember(points) {
    val peak = points.indices.maxByOrNull { points[it].expenseToman } ?: 0
    mutableIntStateOf(peak)
  }
  val activePoint = points.getOrNull(selectedIdx)
  val maxExpense = remember(points) { points.maxOfOrNull { it.expenseToman } ?: 0L }
  val maxVal = remember(maxExpense, dailyAvg) {
    maxOf(maxExpense, dailyAvg, 100_000L).toFloat()
  }
  val pctOfGoal = remember(totalExpense, budget) {
    if (budget > 0L) ((totalExpense.toFloat() / budget.toFloat()) * 100f).toInt() else 0
  }
  val avgFrac = remember(dailyAvg, maxVal) {
    (dailyAvg.toFloat() / maxVal).coerceIn(0f, 0.94f)
  }

  BentoCard(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
    Column(modifier = Modifier.padding(cardPadding)) {
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "روند هزینه روزانه",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1
          )
          Text(
            text = "${CurrencyUtils.formatToman(totalExpense)} از ${CurrencyUtils.formatCompactToman(budget)} تومان",
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = BrandIndigoTint
        ) {
          Text(
            text = "${CurrencyUtils.toPersianDigits(pctOfGoal.toString())}٪ بودجه",
            style = MaterialTheme.typography.labelSmall.tabular(),
            fontWeight = FontWeight.Bold,
            color = BrandIndigoDark,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Active bar readout + clear legend
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically
      ) {
        if (activePoint != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Obsidian,
            modifier = Modifier.testTag("chart_active_readout")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = activePoint.label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1
              )
              Text(
                text = CurrencyUtils.formatToman(activePoint.expenseToman),
                style = MaterialTheme.typography.labelMedium.tabular(),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
              )
            }
          }
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(BrandIndigoDark)
            )
            Text("انتخاب‌شده", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .width(12.dp)
                .height(2.dp)
                .background(WarningAmberDark)
            )
            Text(
              text = "میانگین ${CurrencyUtils.formatCompactToman(dailyAvg)}",
              style = MaterialTheme.typography.labelSmall.tabular(),
              fontWeight = FontWeight.Bold,
              color = WarningAmberDark,
              maxLines = 1
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      if (points.isNotEmpty()) {
        val barAreaHeight = 122.dp
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(barAreaHeight),
          verticalAlignment = Alignment.Bottom
        ) {
          // Y-axis reference labels
          Column(
            modifier = Modifier
              .fillMaxHeight()
              .padding(end = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End
          ) {
            Text(
              text = CurrencyUtils.formatCompactToman(maxVal.toLong()),
              style = MaterialTheme.typography.labelSmall.tabular(),
              fontSize = 10.sp,
              color = TextMuted,
              maxLines = 1
            )
            Text(
              text = CurrencyUtils.formatCompactToman((maxVal / 2f).toLong()),
              style = MaterialTheme.typography.labelSmall.tabular(),
              fontSize = 10.sp,
              color = TextMuted,
              maxLines = 1
            )
            Text(
              text = "۰",
              style = MaterialTheme.typography.labelSmall.tabular(),
              fontSize = 10.sp,
              color = TextMuted,
              maxLines = 1
            )
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .height(barAreaHeight)
              .drawWithCache {
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                val dashStroke = 1.5.dp.toPx()
                val baseStroke = 1.dp.toPx()
                onDrawBehind {
                  if (dailyAvg > 0L) {
                    val yLine = size.height * (1f - avgFrac)
                    drawLine(
                      color = WarningAmberDark,
                      start = Offset(0f, yLine),
                      end = Offset(size.width, yLine),
                      strokeWidth = dashStroke,
                      pathEffect = dashEffect
                    )
                  }
                  drawLine(
                    color = TrackNeutral,
                    start = Offset(0f, size.height - 1f),
                    end = Offset(size.width, size.height - 1f),
                    strokeWidth = baseStroke
                  )
                }
              }
          ) {
            Row(
              modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 2.dp),
              horizontalArrangement = Arrangement.spacedBy(if (points.size > 16) 3.dp else 5.dp),
              verticalAlignment = Alignment.Bottom
            ) {
              points.forEachIndexed { idx, pt ->
                // Zero transactions strictly render as zero height (0f)
                val targetFrac = if (pt.expenseToman <= 0L) {
                  0f
                } else {
                  (pt.expenseToman.toFloat() / maxVal).coerceIn(0.06f, 1f)
                }
                val animatedFrac by animateFloatAsState(
                  targetValue = targetFrac,
                  animationSpec = if (reducedMotion) snap() else tween(durationMillis = 260),
                  label = "barFrac_$idx"
                )
                val isSelected = idx == selectedIdx
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics {
                      selected = isSelected
                      contentDescription = "${pt.label}: ${CurrencyUtils.formatToman(pt.expenseToman)}"
                    }
                    .testTag("chart_bar_$idx")
                    .clickable {
                      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      selectedIdx = idx
                    },
                  contentAlignment = Alignment.BottomCenter
                ) {
                  if (animatedFrac > 0f) {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(animatedFrac)
                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                        .background(if (isSelected) BrandIndigoDark else BarMuted)
                    )
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 36.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(points.first().label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = TextMuted, maxLines = 1)
          if (points.size > 2) {
            Text(points[points.size / 2].label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = TextMuted, maxLines = 1)
          }
          Text(points.last().label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = TextMuted, maxLines = 1)
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceSubtle
      ) {
        Row(modifier = Modifier.padding(4.dp)) {
          DashboardRange.entries.forEach { range ->
            val selected = selectedRange == range
            Surface(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("dashboard_range_${range.name.lowercase()}"),
              shape = RoundedCornerShape(10.dp),
              color = if (selected) Obsidian else Color.Transparent,
              onClick = { onSelectRange(range) }
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                  text = range.labelEn,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  color = if (selected) Color.White else TextSecondary,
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
}
