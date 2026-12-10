package com.timelyproductivity.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.timelyproductivity.app.data.goal.priority.GoalPriority

@Composable
fun GoalPriority?.toColor(
    darkTheme: Boolean = isSystemInDarkTheme()
): Color {
    return when (this) {
        GoalPriority.HIGH ->
            if (darkTheme) HighPriorityDark else HighPriorityLight

        GoalPriority.MEDIUM ->
            if (darkTheme) MediumPriorityDark else MediumPriorityLight

        GoalPriority.LOW ->
            if (darkTheme) LowPriorityDark else LowPriorityLight

        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}