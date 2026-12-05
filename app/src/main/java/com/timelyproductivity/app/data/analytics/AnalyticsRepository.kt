package com.timelyproductivity.app.data.analytics

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface AnalyticsRepository {
    fun getCompletedGoalsCount(startDate: LocalDate, endDate: LocalDate): Flow<Int>
    fun getTotalCompletedMillis(startDate: LocalDate, endDate: LocalDate): Flow<Long>
    fun getTotalScheduledMillisForCompleteGoals(startDate: LocalDate, endDate: LocalDate): Flow<Long>
    fun getPartialCompletedMillis(startDate: LocalDate, endDate: LocalDate): Flow<Long>
    fun getUnfinishedMillis(startDate: LocalDate, endDate: LocalDate): Flow<Long>
    fun getCompletedScheduledMillis(startDate: LocalDate, endDate: LocalDate): Flow<Long>

    fun getDailyAnalytics(startDate: LocalDate, endDate: LocalDate): Flow<List<DailyAnalytics>>
    fun getCategoryStats(startDate: LocalDate, endDate: LocalDate): Flow<List<CategoryActivity>>

    fun getGoalCompletionCounts(startDate: LocalDate, endDate: LocalDate): Flow<GoalCompletionCounts>

    fun getGoalTimeProgress(startDate: LocalDate, endDate: LocalDate): Flow<GoalTimeProgress>
}