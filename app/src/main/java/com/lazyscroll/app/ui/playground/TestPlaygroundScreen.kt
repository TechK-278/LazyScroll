package com.lazyscroll.app.ui.playground

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.model.DiagnosticSnapshot
import com.lazyscroll.app.ui.theme.LazyScrollSpacing
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

private const val PLAYGROUND_PAGE_COUNT = 12

@Composable
fun TestPlaygroundScreen(
    permissionEnabled: Boolean,
    reverseDirection: Boolean,
    diagnostics: DiagnosticSnapshot,
    onSetPlaygroundActive: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val pagerState = rememberPagerState(pageCount = { PLAYGROUND_PAGE_COUNT })

    DisposableEffect(Unit) {
        onSetPlaygroundActive(true)
        onDispose { onSetPlaygroundActive(false) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            // Subtle alternating tonal surfaces derived strictly from semantic theme tokens
            val pageBg = when (pageIndex % 3) {
                0 -> colors.background
                1 -> colors.surfaceContainer
                else -> colors.primaryContainer.copy(alpha = if (colors.isDark) 0.42f else 0.55f)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(pageBg)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = colors.textSecondary.copy(alpha = 0.55f),
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "${pageIndex + 1} / $PLAYGROUND_PAGE_COUNT",
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.textPrimary
                    )
                    Text(
                        text = if (permissionEnabled) {
                            "Press your physical volume buttons to scroll"
                        } else {
                            "Swipe vertically or enable Accessibility Service to test buttons"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    val nextBtn = if (reverseDirection) "Volume Up" else "Volume Down"
                    val prevBtn = if (reverseDirection) "Volume Down" else "Volume Up"
                    Text(
                        text = "$nextBtn → Next   ·   $prevBtn → Previous",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                        textAlign = TextAlign.Center
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = colors.textSecondary.copy(alpha = 0.55f),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Top overlay chrome using theme tokens
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.5f))
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(LazyScrollSpacing.MinTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "Test Playground",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Clean bottom diagnostic panel (in-memory only)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(LazyScrollSpacing.RadiusMedium),
            color = colors.surface.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Diagnostics (in-memory only)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary
                )
                DiagRow("Last button", diagnostics.lastButton)
                DiagRow("Press type", diagnostics.lastPressType)
                DiagRow("Action", diagnostics.lastAction)
                DiagRow("Gesture", diagnostics.gestureStatus)
                DiagRow("Response time", diagnostics.responseTimeMs?.let { "$it ms" } ?: "—")
            }
        }
    }
}

@Composable
private fun DiagRow(label: String, value: String) {
    val colors = LazyScrollThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary
        )
    }
}
