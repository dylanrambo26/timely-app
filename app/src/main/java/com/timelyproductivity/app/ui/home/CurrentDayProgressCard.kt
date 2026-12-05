package com.timelyproductivity.app.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.timelyproductivity.app.data.analytics.GoalCompletionCounts
import com.timelyproductivity.app.data.analytics.GoalTimeProgress
import com.timelyproductivity.app.ui.components.ColorLegendColumn
import com.timelyproductivity.app.ui.components.LegendItem
import com.timelyproductivity.app.ui.components.analytics.CompletedGoalRatio
import com.timelyproductivity.app.ui.components.analytics.DonutChart
import com.timelyproductivity.app.ui.components.analytics.ProgressSegment
import com.timelyproductivity.app.ui.components.analytics.SegmentedAnalyticsBar
import com.timelyproductivity.app.ui.components.time.DisplayTime
import com.timelyproductivity.app.ui.theme.TimeManagementAppTheme
import com.timelyproductivity.app.ui.theme.completedGoal
import com.timelyproductivity.app.ui.theme.timeProgress
import com.timelyproductivity.app.util.MILLIS_IN_MINUTE
import java.util.Locale

@Composable
fun CurrentDayProgressCard(
    goalCompletionCounts: GoalCompletionCounts,
    goalCompletionPercentages: GoalCompletionPercentages,
    goalTimeProgress: GoalTimeProgress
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
                text = "Today's Progress",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ){
                if(goalCompletionCounts.numTotalGoals == 0){
                    Text(
                        text = "No goals scheduled today."
                    )
                } else {
                    DonutChart(
                        completedPercentage = goalCompletionPercentages.completedPercentage,
                        partialPercentage = goalCompletionPercentages.partialPercentage,
                        unfinishedPercentage = goalCompletionPercentages.unfinishedPercentage,
                        completedGoalRatio = CompletedGoalRatio(
                            completedGoals = goalCompletionCounts.numCompletedGoals,
                            totalGoals = goalCompletionCounts.numTotalGoals
                        ),
                        modifier = Modifier
                            .size(140.dp)
                        ,
                        ringWidth = 18.dp,
                        outlineThickness = 1.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ColorLegendColumn(
                            items = listOf(
                                LegendItem(
                                    label = "${goalCompletionCounts.numCompletedGoals} Completed",
                                    color = MaterialTheme.colorScheme.completedGoal,
                                ),
                                LegendItem(
                                    label = "${goalCompletionCounts.numInProgressGoals} In Progress",
                                    color = MaterialTheme.colorScheme.primary
                                ),
                                LegendItem(
                                    label = "${goalCompletionCounts.numNotStartedGoals} Not Started",
                                    color = MaterialTheme.colorScheme.outline
                                )
                            ),
                            isCircleShape = true
                        )
                    }
                }
            }
            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Time Logged",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "${String.format(Locale.ROOT, "%.1f", goalTimeProgress.loggedTimePercentage)}%",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.timeProgress
                )
            }

            SegmentedAnalyticsBar(
                segments = listOf(
                    ProgressSegment(
                        fraction = goalTimeProgress.loggedTimeFraction,
                        color = MaterialTheme.colorScheme.timeProgress
                    )
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DisplayTime(
                    duration = goalTimeProgress.loggedMinutes,
                    title = "Logged:"
                )
                DisplayTime(
                    duration = goalTimeProgress.remainingMinutes,
                    title = "Unlogged:"
                )
            }
        }
    }
}

@Preview(
    name = "Dark Theme",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true
)
@Composable
fun CurrentDayProgressCardPreviewDark(){
    TimeManagementAppTheme {
        CurrentDayProgressCard(
            goalCompletionCounts = GoalCompletionCounts(
                numCompletedGoals = 8,
                numTotalGoals = 20,
                numInProgressGoals = 2,
                numNotStartedGoals = 10
            ),

            goalCompletionPercentages = GoalCompletionPercentages(
                completedPercentage = 40f,
                partialPercentage = 10f,
                unfinishedPercentage = 50f,
            ),
            goalTimeProgress = GoalTimeProgress(
                loggedMillis = 60* MILLIS_IN_MINUTE,
                totalScheduledMillis = 120 * MILLIS_IN_MINUTE
            )
        )
    }
}
