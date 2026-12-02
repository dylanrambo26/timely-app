package com.timelyproductivity.app

import com.timelyproductivity.app.data.goal.GoalStatus
import com.timelyproductivity.app.data.goal.category.CategoryGoalCount
import com.timelyproductivity.app.data.goal.priority.GoalPriority
import com.timelyproductivity.app.data.goal.recurrence.RecurrenceRule
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoal
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoalsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

class FakeScheduledGoalsRepository : ScheduledGoalsRepository {
    val goals = mutableMapOf<Int, ScheduledGoal>()

    var updateCallCount = 0
    override suspend fun insertScheduledGoal(scheduledGoal: ScheduledGoal) {
        TODO("Not yet implemented")
    }

    override suspend fun updateScheduledGoal(scheduledGoal: ScheduledGoal) {
        updateCallCount++

        goals.replace(scheduledGoal.scheduledGoalId, scheduledGoal)
    }

    override suspend fun deleteScheduledGoal(scheduledGoal: ScheduledGoal) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteScheduledGoalsByGoalId(goalId: Int) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteFutureIncompleteRecurringGoalsByRecurrenceId(
        recurrenceRuleId: Int,
        startDate: LocalDate,
        completedStatus: GoalStatus,
        runningStatus: GoalStatus
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun getScheduledGoalOnce(id: Int): ScheduledGoal {
        return goals.getValue(id)
    }

    override fun getScheduledGoals(eventId: Int): Flow<List<ScheduledGoal>> {
        return flowOf(goals.values.filter { it.eventId == eventId })
    }

    override fun getScheduledGoal(id: Int): Flow<ScheduledGoal> {
        return flowOf(goals.getValue(id))
    }

    override suspend fun getScheduledGoalsOnce(eventId: Int): List<ScheduledGoal> {
        return goals.values.filter { it.eventId == eventId }
    }

    override suspend fun validInsertScheduledGoal(
        goalId: Int,
        eventId: Int
    ): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun validInsertScheduledGoals(
        goalIds: Set<Int>,
        eventId: Int
    ): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun isValidDurationForDate(
        goalTotalMinutes: Int,
        eventId: Int,
        excludedScheduledGoalId: Int?
    ): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun updateFutureScheduledGoalsFromEditedTemplate(
        goalId: Int,
        title: String,
        hours: Int,
        minutes: Int,
        startDate: LocalDate,
        categoryId: Int?,
        priority: GoalPriority?
    ) {
        TODO("Not yet implemented")
    }

    override fun getDatesWithScheduledGoals(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<LocalDate>> {
        TODO("Not yet implemented")
    }

    override suspend fun ensureRecurringGoalsScheduledForRange(
        startDate: LocalDate,
        endDate: LocalDate
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun scheduleRuleForRange(
        rule: RecurrenceRule,
        startDate: LocalDate,
        endDate: LocalDate
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun insertRecurrenceException(
        recurrenceRuleId: Int,
        date: LocalDate
    ) {
        TODO("Not yet implemented")
    }

    override fun getScheduledGoalCountsByCategory(): Flow<List<CategoryGoalCount>> {
        TODO("Not yet implemented")
    }

    override suspend fun updateManualTimeLog(
        scheduledGoalId: Int,
        completedMillis: Long
    ): Boolean {
        TODO("Not yet implemented")
    }
}