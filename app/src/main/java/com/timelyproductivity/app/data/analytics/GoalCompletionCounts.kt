package com.timelyproductivity.app.data.analytics

import com.timelyproductivity.app.ui.home.GoalCompletionPercentages

data class GoalCompletionCounts(
    val numTotalGoals: Int = 0,
    val numCompletedGoals: Int = 0,
    val numInProgressGoals: Int = 0,
    val numNotStartedGoals: Int = 0,
)

fun GoalCompletionCounts.toPercentages(): GoalCompletionPercentages{
    if(numTotalGoals == 0){
        return GoalCompletionPercentages()
    }

    return GoalCompletionPercentages(
        unfinishedPercentage = numNotStartedGoals.toFloat() / numTotalGoals * 100f,
        partialPercentage = numInProgressGoals.toFloat() / numTotalGoals * 100f,
        completedPercentage = numCompletedGoals.toFloat() / numTotalGoals * 100f
    )
}
