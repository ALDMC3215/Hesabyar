package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val ShimmerBase = Color(0xFFECEEF3)
private val ShimmerHighlight = Color(0xFFF9FAFC)

/**
 * Returns an animated progress State (0f..1f). Passing the State directly into drawBehind
 * avoids recomposing shimmer items on every frame at 120Hz.
 */
@Composable
fun rememberShimmerProgress(): State<Float> {
  val reducedMotion = rememberIsReducedMotion()
  if (reducedMotion) {
    return remember { mutableFloatStateOf(0.5f) }
  }
  val transition = rememberInfiniteTransition(label = "skeletonShimmer")
  return transition.animateFloat(
    initialValue = -0.4f,
    targetValue = 1.4f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1050, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "shimmerProgress"
  )
}

@Composable
fun ShimmerBox(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(10.dp),
  progress: State<Float> = rememberShimmerProgress()
) {
  val reducedMotion = rememberIsReducedMotion()
  Box(
    modifier = modifier
      .clip(shape)
      .drawBehind {
        if (reducedMotion) {
          drawRect(color = ShimmerBase)
        } else {
          val p = progress.value
          val startX = size.width * (p - 0.35f)
          val endX = size.width * (p + 0.35f)
          drawRect(
            brush = Brush.linearGradient(
              colors = listOf(ShimmerBase, ShimmerHighlight, ShimmerBase),
              start = Offset(startX, 0f),
              end = Offset(endX, size.height)
            )
          )
        }
      }
  )
}

@Composable
fun DashboardSkeletonContent(
  horizontalPadding: Dp = 18.dp,
  cardPadding: Dp = 20.dp,
  cardGap: Dp = 16.dp,
  modifier: Modifier = Modifier
) {
  val progress = rememberShimmerProgress()
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = horizontalPadding),
    verticalArrangement = Arrangement.spacedBy(cardGap)
  ) {
    BentoCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
      Column(modifier = Modifier.padding(cardPadding), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ShimmerBox(modifier = Modifier.width(120.dp).height(16.dp), progress = progress)
        ShimmerBox(modifier = Modifier.width(200.dp).height(34.dp), progress = progress)
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          ShimmerBox(modifier = Modifier.weight(1f).height(68.dp), shape = RoundedCornerShape(18.dp), progress = progress)
          ShimmerBox(modifier = Modifier.weight(1f).height(68.dp), shape = RoundedCornerShape(18.dp), progress = progress)
        }
        Spacer(modifier = Modifier.height(4.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth().height(10.dp), shape = RoundedCornerShape(999.dp), progress = progress)
      }
    }

    BentoCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
      Column(modifier = Modifier.padding(cardPadding), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ShimmerBox(modifier = Modifier.width(130.dp).height(20.dp), progress = progress)
        repeat(3) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              ShimmerBox(modifier = Modifier.size(36.dp), shape = RoundedCornerShape(12.dp), progress = progress)
              Spacer(modifier = Modifier.width(12.dp))
              ShimmerBox(modifier = Modifier.width(100.dp).height(16.dp), progress = progress)
              Spacer(modifier = Modifier.weight(1f))
              ShimmerBox(modifier = Modifier.width(80.dp).height(16.dp), progress = progress)
            }
            ShimmerBox(modifier = Modifier.fillMaxWidth().height(7.dp), shape = RoundedCornerShape(999.dp), progress = progress)
          }
        }
      }
    }

    BentoCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
      Column(modifier = Modifier.padding(cardPadding), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ShimmerBox(modifier = Modifier.width(120.dp).height(20.dp), progress = progress)
        repeat(3) {
          Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            ShimmerBox(modifier = Modifier.size(42.dp), shape = RoundedCornerShape(12.dp), progress = progress)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              ShimmerBox(modifier = Modifier.fillMaxWidth(0.55f).height(14.dp), progress = progress)
              ShimmerBox(modifier = Modifier.fillMaxWidth(0.35f).height(12.dp), progress = progress)
            }
            Spacer(modifier = Modifier.width(10.dp))
            ShimmerBox(modifier = Modifier.width(74.dp).height(16.dp), progress = progress)
          }
        }
      }
    }
  }
}

@Composable
fun LedgerSkeletonList(
  count: Int = 5,
  horizontalPadding: Dp = 18.dp,
  modifier: Modifier = Modifier
) {
  val progress = rememberShimmerProgress()
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = horizontalPadding),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    repeat(count) {
      BentoCard(shape = RoundedCornerShape(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          ShimmerBox(modifier = Modifier.size(42.dp), shape = RoundedCornerShape(12.dp), progress = progress)
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ShimmerBox(modifier = Modifier.fillMaxWidth(0.55f).height(14.dp), progress = progress)
            ShimmerBox(modifier = Modifier.fillMaxWidth(0.38f).height(11.dp), progress = progress)
          }
          Spacer(modifier = Modifier.width(12.dp))
          ShimmerBox(modifier = Modifier.width(72.dp).height(16.dp), progress = progress)
        }
      }
    }
  }
}

@Composable
fun SmsScanSkeletonCards(
  count: Int = 3,
  horizontalPadding: Dp = 18.dp,
  modifier: Modifier = Modifier
) {
  val progress = rememberShimmerProgress()
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = horizontalPadding),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    repeat(count) {
      BentoCard(shape = RoundedCornerShape(24.dp)) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            ShimmerBox(modifier = Modifier.width(64.dp).height(26.dp), shape = RoundedCornerShape(8.dp), progress = progress)
            ShimmerBox(modifier = Modifier.width(120.dp).height(16.dp), progress = progress)
          }
          ShimmerBox(modifier = Modifier.fillMaxWidth().height(42.dp), shape = RoundedCornerShape(12.dp), progress = progress)
          ShimmerBox(modifier = Modifier.fillMaxWidth(0.65f).height(14.dp), progress = progress)
          ShimmerBox(modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), progress = progress)
        }
      }
    }
  }
}
