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
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lazyscroll.app.core.model.DiagnosticSnapshot
import com.lazyscroll.app.ui.theme.LazyScrollThemeTokens

private val cardGradients = listOf(
    listOf(Color(0xFF1F1638), Color(0xFF0E1428)),
    listOf(Color(0xFF112A36), Color(0xFF0D1420)),
    listOf(Color(0xFF2B1830), Color(0xFF10131C)),
    listOf(Color(0xFF152A22), Color(0xFF0C1418)),
    listOf(Color(0xFF2C2214), Color(0xFF11131A)),
    listOf(Color(0xFF19223B), Color(0xFF0D0F18)),
    listOf(Color(0xFF2A1626), Color(0xFF10131D)),
    listOf(Color(0xFF102A33), Color(0xFF0C131C)),
    listOf(Color(0xFF221A3C), Color(0xFF0F121D)),
    listOf(Color(0xFF192B1F), Color(0xFF0D1418)),
    listOf(Color(0xFF2B1F16), Color(0xFF101219)),
    listOf(Color(0xFF162438), Color(0xFF0B0E16))
)

@Composable
fun TestPlaygroundScreen(
    permissionEnabled: Boolean,
    reverseDirection: Boolean,
    diagnostics: DiagnosticSnapshot,
    onSetPlaygroundActive: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val colors = LazyScrollThemeTokens.colors
    val pagerState = rememberPagerState(pageCount = { cardGradients.size })

    DisposableEffect(Unit) {
        onSetPlaygroundActive(true)
        onDispose { onSetPlaygroundActive(false) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            val gradient = cardGradients[pageIndex % cardGradients.size]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(gradient))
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
                        tint = Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = "${pageIndex + 1} / ${cardGradients.size}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (permissionEnabled) {
                            "Press your physical volume buttons now"
                        } else {
                            "Swipe vertically or enable Accessibility Service to test volume buttons"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                    val nextBtn = if (reverseDirection) "Volume Up" else "Volume Down"
                    val prevBtn = if (reverseDirection) "Volume Down" else "Volume Up"
                    Text(
                        text = "$nextBtn → Next card   ·   $prevBtn → Previous card",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondaryAccent,
                        textAlign = TextAlign.Center
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        // Top back overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF0B0D12).copy(alpha = 0.65f)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF0B0D12).copy(alpha = 0.65f)
            ) {
                Text(
                    text = "Test Playground",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Live in-memory diagnostic panel at bottom
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0B0D12).copy(alpha = 0.82f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "LIVE DIAGNOSTICS (in-memory only)",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondaryAccent,
                    fontWeight = FontWeight.SemiBold
                )
                DiagRow("Last button", diagnostics.lastButton)
                DiagRow("Press type", diagnostics.lastPressType)
                DiagRow("Action", diagnostics.lastAction)
                DiagRow("Gesture", diagnostics.gestureStatus)
                DiagRow(
                    "Response time",
                    diagnostics.responseTimeMs?.let { "$it ms" } ?: "—"
                )
            }
        }
    }
}

@Composable
private fun DiagRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.68f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            fontWeight = FontWeight.Medium
        )
    }
}
