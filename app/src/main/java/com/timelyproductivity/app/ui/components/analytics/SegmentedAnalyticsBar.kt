package com.timelyproductivity.app.ui.components.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SegmentedAnalyticsBar(
    segments: List<ProgressSegment>,
    modifier: Modifier = Modifier,
    barHeight: Dp = 12.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant
){
    val totalFraction = segments.sumOf {
        it.fraction.toDouble()
    }.toFloat()

    val remainingFraction = (1f - totalFraction).coerceAtLeast(0f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .clip(RoundedCornerShape(barHeight / 2))
            .background(trackColor)
    ) {
        segments.forEach { segment ->
            if (segment.fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(segment.fraction)
                        .background(segment.color)
                )
            }
        }

        if (remainingFraction > 0f) {
            Spacer(
                modifier = Modifier
                    .weight(remainingFraction)
                    .fillMaxHeight()
            )
        }
    }
}

data class ProgressSegment(
    val fraction: Float,
    val color: Color
)