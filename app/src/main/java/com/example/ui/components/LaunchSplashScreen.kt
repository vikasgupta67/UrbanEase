package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LaunchSplashScreen(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val spacingPx = with(density) { 12.dp.toPx() }
  val slideVerticalPx = with(density) { 46.dp.toPx() }

  var wordmarkWidthPx by remember { mutableIntStateOf(0) }

  val logoScale = remember { Animatable(0.65f) }
  val logoAlpha = remember { Animatable(0f) }
  val logoSlideProgress = remember { Animatable(0f) }
  val urbanOffsetY = remember { Animatable(-slideVerticalPx) }
  val easeOffsetY = remember { Animatable(slideVerticalPx) }
  val wordmarkAlpha = remember { Animatable(0f) }
  val taglineAlpha = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    // Phase 1 (~0.65s): UE rounded-square logo appears dead center
    val scaleJob =
      launch {
        logoScale.animateTo(
          targetValue = 1f,
          animationSpec =
            spring(
              dampingRatio = Spring.DampingRatioMediumBouncy,
              stiffness = Spring.StiffnessMediumLow,
            ),
        )
      }
    val alphaJob = launch { logoAlpha.animateTo(1f, tween(350, easing = FastOutSlowInEasing)) }
    scaleJob.join()
    alphaJob.join()
    delay(220)

    // Phase 2 (~0.55s): Logo slides slightly to the left side
    logoSlideProgress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
    )

    // Phase 3 (~0.65s): "Urban" comes from upside & "Ease" comes from downside simultaneously on same line
    val urbanJob =
      launch {
        urbanOffsetY.animateTo(
          targetValue = 0f,
          animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        )
      }
    val easeJob =
      launch {
        easeOffsetY.animateTo(
          targetValue = 0f,
          animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        )
      }
    val fadeJob =
      launch {
        wordmarkAlpha.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        )
      }
    urbanJob.join()
    easeJob.join()
    fadeJob.join()

    // Phase 4 (~0.8s): Tagline fades in & holds cleanly, finishing well under 5 seconds total
    taglineAlpha.animateTo(1f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
    delay(550)
    onFinished()
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(PureWhite)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onFinished,
        )
        .testTag("launch_splash_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(horizontal = 24.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        val centerOffsetX =
          if (wordmarkWidthPx > 0) ((wordmarkWidthPx + spacingPx) / 2f) * (1f - logoSlideProgress.value)
          else 0f

        UrbanEaseLogoMark(
          size = 56.dp,
          cornerRadius = 14.dp,
          modifier =
            Modifier.graphicsLayer {
              translationX = centerOffsetX
              scaleX = logoScale.value
              scaleY = logoScale.value
              alpha = logoAlpha.value
            },
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.onSizeChanged { wordmarkWidthPx = it.width }
              .clipToBounds()
              .padding(vertical = 4.dp),
        ) {
          Text(
            text = "Urban",
            color = PrimaryText,
            style =
              MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                letterSpacing = (-0.5).sp,
              ),
            maxLines = 1,
            softWrap = false,
            modifier =
              Modifier.graphicsLayer {
                translationY = urbanOffsetY.value
                alpha = wordmarkAlpha.value
              },
          )
          Text(
            text = "Ease",
            color = BrandPurple,
            style =
              MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                letterSpacing = (-0.5).sp,
              ),
            maxLines = 1,
            softWrap = false,
            modifier =
              Modifier.graphicsLayer {
                translationY = easeOffsetY.value
                alpha = wordmarkAlpha.value
              },
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "Home Services, Made Easy",
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = SecondaryText,
        modifier = Modifier.alpha(taglineAlpha.value),
      )
    }
  }
}
