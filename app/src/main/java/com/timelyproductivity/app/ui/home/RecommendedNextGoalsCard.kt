package com.timelyproductivity.app.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LabelImportant
import androidx.compose.material.icons.filled.Start
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.timelyproductivity.app.data.goal.category.GoalCategory
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoal
import com.timelyproductivity.app.data.testGoalCategoriesSizeThreeWithColor
import com.timelyproductivity.app.data.testScheduledGoalsWithCategoriesSizeFour
import com.timelyproductivity.app.ui.components.time.DisplayTime
import com.timelyproductivity.app.ui.theme.TimeManagementAppTheme
import com.timelyproductivity.app.ui.theme.toColor
import com.timelyproductivity.app.util.MILLIS_IN_MINUTE
import com.timelyproductivity.app.util.enumNameToFirstLetterCapitalized

@Composable
fun RecommendedNextGoalsCard(
    recommendedGoals: List<ScheduledGoal>,
    recommendationState: RecommendationState = RecommendationState.NORMAL,
    categories: List<GoalCategory> = emptyList(),
    onNavigateToCurrentTaskScreenClicked: (Int) -> Unit = {}
){
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ){
            Text(
                text = "Up Next",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            when(recommendationState){
                RecommendationState.NO_GOALS -> {
                    Text(
                        text = "Nothing scheduled"
                    )
                }

                RecommendationState.ALL_GOALS_COMPLETE -> {
                    Text(
                        text = "You're all caught up"
                    )
                }

                RecommendationState.NO_RECOMMENDATIONS -> {
                    Text(
                        text = "No more tasks to recommend"
                    )
                }

                RecommendationState.NORMAL -> {
                    Text(
                        text = "Based on your goal priorities",
                        style = MaterialTheme.typography.bodySmall,
                    )

                    recommendedGoals.take(3).forEachIndexed { index, goal ->
                        if(index > 0){
                            HorizontalDivider()
                        }

                        RecommendedGoalItem(
                            onNavigateToCurrentTaskScreenClicked = {
                                onNavigateToCurrentTaskScreenClicked(
                                    goal.scheduledGoalId
                                )
                            },
                            scheduledGoal = goal,
                            categoryName = categories.firstOrNull {
                                it.categoryId == goal.scheduledCategoryId
                            }?.name
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecommendedGoalItem(
    onNavigateToCurrentTaskScreenClicked: () -> Unit,
    scheduledGoal: ScheduledGoal,
    categoryName: String? = null,
    modifier: Modifier = Modifier
){
    val scheduledMinutes = scheduledGoal.scheduledHours * 60 + scheduledGoal.scheduledMinutes

    val remainingMinutes = (scheduledMinutes - scheduledGoal.completedMillis / MILLIS_IN_MINUTE).coerceAtLeast(0L).toInt()

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = scheduledGoal.scheduledGoalTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.LabelImportant,
                    contentDescription = "Priority level",
                    tint = scheduledGoal.scheduledPriority.toColor(),
                    modifier = Modifier.size(16.dp)
                )
                val priority = scheduledGoal.scheduledPriority

                Text(
                    text = "${
                        priority?.toString()?.enumNameToFirstLetterCapitalized() ?: "No"
                    } priority",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheduledGoal.scheduledPriority.toColor()
                )

                if(categoryName != null){
                    Text(
                        text = "· ${
                            categoryName.enumNameToFirstLetterCapitalized()
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            DisplayTime(
                duration = remainingMinutes,
                title = "Remaining:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(
            onClick = onNavigateToCurrentTaskScreenClicked,
        ) {
            Icon(
                imageVector = Icons.Default.Start,
                contentDescription = "Go to current task screen"
            )
        }
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun RecommendedGoalItemPreview(){
    TimeManagementAppTheme {
        RecommendedGoalItem(
            scheduledGoal = testScheduledGoalsWithCategoriesSizeFour[0],
            categoryName = "category",
            onNavigateToCurrentTaskScreenClicked = {}
        )
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun RecommendedNextGoalsCardPreview(){
    TimeManagementAppTheme {
        RecommendedNextGoalsCard(
            recommendedGoals = testScheduledGoalsWithCategoriesSizeFour.filter {
                it.scheduledPriority != null
            },

            categories = testGoalCategoriesSizeThreeWithColor,
            recommendationState = RecommendationState.NO_GOALS
        )
    }
}
