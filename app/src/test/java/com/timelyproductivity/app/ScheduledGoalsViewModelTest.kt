package com.timelyproductivity.app

import androidx.lifecycle.SavedStateHandle
import com.timelyproductivity.app.data.UserPreferencesRepository
import com.timelyproductivity.app.data.goal.GoalStatus
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoal
import com.timelyproductivity.app.ui.viewgoals.ScheduledGoalsListViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduledGoalsListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun setComplete_marksGoalAsCompleted() = runTest {
        val scheduledGoal = ScheduledGoal(
            scheduledGoalId = 1,
            eventId = 1,
            goalId = 1,
            scheduledGoalTitle = "Test",
            scheduledHours = 1,
            scheduledMinutes = 30,
            completedMillis = 0L,
            status = GoalStatus.NOT_STARTED
        )
        val fakeRepo = FakeScheduledGoalsRepository()
        fakeRepo.goals[scheduledGoal.scheduledGoalId] = scheduledGoal
        val viewModel = ScheduledGoalsListViewModel(
            savedStateHandle = SavedStateHandle(),
            userPreferencesRepository = UserPreferencesRepository(FakePreferencesDataStore()),
            goalCategoriesRepository = FakeGoalCategoriesRepository(),
            scheduledGoalsRepository = fakeRepo,
            calendarEventsRepository = FakeCalendarEventsRepository()
        )

        viewModel.setComplete(
            scheduledGoal = scheduledGoal,
            isCompleted = true
        )

        advanceUntilIdle()

        val updatedGoal = fakeRepo.getScheduledGoalOnce(scheduledGoal.scheduledGoalId)

        assertEquals(
            GoalStatus.COMPLETED,
            updatedGoal.status
        )

        assertEquals(
            1,
            fakeRepo.updateCallCount
        )
    }

    @Test
    fun setComplete_uncheckingPartiallyCompletedGoal_setsPaused() = runTest {
        val scheduledGoal = ScheduledGoal(
            scheduledHours = 1,
            scheduledMinutes = 30,
            completedMillis = 1_800_000L,
            status = GoalStatus.COMPLETED,
            eventId = 1,
            goalId = 1,
            scheduledGoalTitle = "Test2",
            scheduledGoalId = 2
        )

        val fakeRepo = FakeScheduledGoalsRepository()

        fakeRepo.goals[scheduledGoal.scheduledGoalId] = scheduledGoal
        val viewModel = ScheduledGoalsListViewModel(
            savedStateHandle = SavedStateHandle(),
            userPreferencesRepository = UserPreferencesRepository(FakePreferencesDataStore()),
            goalCategoriesRepository = FakeGoalCategoriesRepository(),
            scheduledGoalsRepository = fakeRepo,
            calendarEventsRepository = FakeCalendarEventsRepository()
        )

        viewModel.setComplete(
            scheduledGoal = scheduledGoal,
            isCompleted = false
        )

        advanceUntilIdle()

        val updatedGoal = fakeRepo.getScheduledGoalOnce(scheduledGoal.scheduledGoalId)

        assertEquals(
            GoalStatus.PAUSED,
            updatedGoal.status
        )

        assertEquals(
            1,
            fakeRepo.updateCallCount
        )
        // Actv

        // Assert
    }
}

