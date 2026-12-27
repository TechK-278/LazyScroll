package com.lazyscroll.app.ui.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val title: String,
    val description: String,
    val visualType: Int
)

private val onboardingPages = listOf(
    OnboardingPage(
        title = "Scroll without lifting a finger",
        description = "Navigate your favourite short videos using your phone's volume buttons.",
        visualType = 0
    ),
    OnboardingPage(
        title = "Your buttons, your rules",
        description = "Customise what happens when you press, hold or double press your volume buttons.",
        visualType = 1
    ),
    OnboardingPage(
        title = "Your privacy comes first",
        description = "LazyScroll works locally on your device. Understand and control the permissions it uses.",
        visualType = 2
    )
)

@Composable
fun OnboardingScreen(
    reducedAnimations: Boolean,
    onFinished: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            if (!isLastPage) {
                TextButton(onClick = onFinished) {
                    Text(
                        text = "Skip",
                        color = colors.textSecondary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { index ->
            val page = onboardingPages[index]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                when (page.visualType) {
                    0 -> PhoneScrollVisual(reducedAnimations)
                    1 -> VolumeControlsVisual()
                    else -> PrivacyShieldVisual()
                }

                Spacer(modifier = Modifier.height(44.dp))

                Text(
                    text = page.title,
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = page.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(onboardingPages.size) { index ->
                val selected = pagerState.currentPage == index
                val width by animateDpAsState(
                    targetValue = if (selected) 28.dp else 8.dp,
                    label = "indicator_width"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(8.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(if (selected) colors.accent else colors.divider)
                )
            }
        }

        Button(
            onClick = {
                if (isLastPage) {
                    onFinished()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.accent,
                contentColor = colors.background
            )
        ) {
            Text(
                text = if (isLastPage) "Get Started" else "Next",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PhoneScrollVisual(reducedAnimations: Boolean) {
    val colors = LazyScrollThemeTokens.colors
    val progress = if (reducedAnimations) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "swipe_demo")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "swipe_y"
        )
        anim
    }

    Box(
        modifier = Modifier
            .size(190.dp)
            .clip(CircleShape)
            .background(colors.surface),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(150.dp)) {
            val phoneWidth = size.width * 0.54f
            val phoneHeight = size.height * 0.86f
            val left = (size.width - phoneWidth) / 2f
            val top = (size.height - phoneHeight) / 2f

            // Phone frame
            drawRoundRect(
                color = colors.textPrimary,
                topLeft = Offset(left, top),
                size = Size(phoneWidth, phoneHeight),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 6f)
            )

            // Side volume buttons (pulse Vol Down on swipe)
            val volX = left + phoneWidth + 10f
            drawLine(
                color = colors.textSecondary,
                start = Offset(volX, top + phoneHeight * 0.24f),
                end = Offset(volX, top + phoneHeight * 0.36f),
                strokeWidth = 7f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = colors.accent,
                start = Offset(volX, top + phoneHeight * 0.42f),
                end = Offset(volX, top + phoneHeight * 0.55f),
                strokeWidth = 9f,
                cap = StrokeCap.Round
            )

            // Animated vertical swipe line inside screen
            val cx = left + phoneWidth / 2f
            val startY = top + phoneHeight * 0.72f
            val endY = top + phoneHeight * 0.28f
            val currentY = startY + (endY - startY) * progress

            drawLine(
                color = colors.secondaryAccent.copy(alpha = 0.35f),
                start = Offset(cx, startY),
                end = Offset(cx, endY),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = colors.accent,
                radius = 12f,
                center = Offset(cx, currentY)
            )
        }
    }
}

@Composable
private fun VolumeControlsVisual() {
    val colors = LazyScrollThemeTokens.colors
    Box(
        modifier = Modifier
            .size(190.dp)
            .clip(CircleShape)
            .background(colors.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(56.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceElevated)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Tap", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.accent.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Hold", style = MaterialTheme.typography.labelMedium, color = colors.accent)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceElevated)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("2×", style = MaterialTheme.typography.labelMedium, color = colors.secondaryAccent)
                }
            }
        }
    }
}

@Composable
private fun PrivacyShieldVisual() {
    val colors = LazyScrollThemeTokens.colors
    Box(
        modifier = Modifier
            .size(190.dp)
            .clip(CircleShape)
            .background(colors.surface),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(colors.success.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = colors.success,
                modifier = Modifier.size(56.dp)
            )
        }
    }
}
