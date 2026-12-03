package com.timelyproductivity.app.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.timelyproductivity.app.ui.components.ColorLegendColumn
import com.timelyproductivity.app.ui.components.LegendItem
import com.timelyproductivity.app.ui.components.analytics.CompletedGoalRatio
import com.timelyproductivity.app.ui.components.analytics.DonutChart
import com.timelyproductivity.app.ui.theme.TimeManagementAppTheme
import com.timelyproductivity.app.ui.theme.completedGoal

@Composable
fun CurrentDayProgressCard(
    completedPercentage: Float,
    partialPercentage: Float,
    unfinishedPercentage: Float,

    numCompletedGoals: Int,
    numTotalGoals: Int,
    numInProgressGoals: Int,
    numNotStartedGoals: Int
){
    Surface(
        modifier = Modifier.fillMaxWidth()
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
                DonutChart(
                    completedPercentage = completedPercentage,
                    partialPercentage = partialPercentage,
                    unfinishedPercentage = unfinishedPercentage,
                    completedGoalRatio = CompletedGoalRatio(
                        completedGoals = numCompletedGoals,
                        totalGoals = numTotalGoals
                    ),
                    modifier = Modifier
                        .size(140.dp)
                    ,
                    ringWidth = 18.dp,
                    outlineThickness = 1.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColorLegendColumn(
                        items = listOf(
                            LegendItem(
                                label = "$numCompletedGoals Completed",
                                color = MaterialTheme.colorScheme.completedGoal,
                            ),
                            LegendItem(
                                label = "$numInProgressGoals In Progress",
                                color = MaterialTheme.colorScheme.primary
                            ),
                            LegendItem(
                                label = "$numNotStartedGoals Not Started",
                                color = MaterialTheme.colorScheme.outline
                            )
                        ),
                        isCircleShape = true
                    )
                }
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
            completedPercentage = 40f,
            partialPercentage = 10f,
            unfinishedPercentage = 50f,
            numCompletedGoals = 8,
            numTotalGoals = 20,
            numInProgressGoals = 2,
            numNotStartedGoals = 10
        )
    }
}
