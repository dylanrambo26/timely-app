package com.timelyproductivity.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timelyproductivity.app.data.UserPreferencesRepository
import com.timelyproductivity.app.data.analytics.AnalyticsRepository
import com.timelyproductivity.app.data.analytics.GoalCompletionCounts
import com.timelyproductivity.app.data.analytics.GoalTimeProgress
import com.timelyproductivity.app.data.analytics.toPercentages
import com.timelyproductivity.app.data.calendar.CalendarEventsRepository
import com.timelyproductivity.app.data.goal.GoalStatus
import com.timelyproductivity.app.data.goal.category.GoalCategoriesRepository
import com.timelyproductivity.app.data.goal.category.GoalCategory
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoal
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoalsRepository
import com.timelyproductivity.app.ui.components.sorting.GoalSortOption
import com.timelyproductivity.app.ui.sorting.applySorting
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class HomeViewModel(
    private val calendarEventsRepository: CalendarEventsRepository,
    userPreferencesRepository: UserPreferencesRepository,
    goalCategoriesRepository: GoalCategoriesRepository,
    analyticsRepository: AnalyticsRepository,
    scheduledGoalsRepository: ScheduledGoalsRepository
) : ViewModel() {

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }

    private val today = LocalDate.now()

    private val todaysGoalsFlow = flow {
        val eventId = calendarEventsRepository
            .getOrCreateEventIdForDate(LocalDate.now())

        emitAll(
            scheduledGoalsRepository.getScheduledGoals(eventId)
        )
    }

    private val recommendedGoalsFlow = combine(
        todaysGoalsFlow,
        goalCategoriesRepository.getCategories(),
        userPreferencesRepository.currentTaskID
    ) { goals, categories, currentTaskId ->

        goals.getRecommendedGoals(
            currentTaskId = currentTaskId,
            categories = categories
        )
    }

    val homeUiState: StateFlow<HomeUiState> = combine(
        goalCategoriesRepository.getCategories(),
        userPreferencesRepository.useCategoryColorsEnabled,
        analyticsRepository.getGoalCompletionCounts(today, today),
        analyticsRepository.getGoalTimeProgress(today, today),
        recommendedGoalsFlow
    ) { categories, useCategoryColors, goalCompletionCounts, goalTimeProgress, recommendedGoals ->
        HomeUiState(
            goalCategories = categories,
            useCategoryColorsEnabled = useCategoryColors,
            goalCompletionCounts = goalCompletionCounts,
            goalTimeProgress = goalTimeProgress,
            recommendedGoals = recommendedGoals
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = HomeUiState()
    )

    fun viewGoalsForToday(onNavigate: (Int) -> Unit) {
        viewModelScope.launch {
            val eventId = calendarEventsRepository.getOrCreateEventIdForDate(LocalDate.now())
            onNavigate(eventId)
        }
    }
}

data class HomeUiState(
    val goalCategories: List<GoalCategory> = emptyList(),
    val useCategoryColorsEnabled: Boolean = false,

    val goalCompletionCounts: GoalCompletionCounts = GoalCompletionCounts(),
    val goalTimeProgress: GoalTimeProgress = GoalTimeProgress(),

    val recommendedGoals: List<ScheduledGoal> = emptyList()
){
    val goalCompletionPercentages: GoalCompletionPercentages
        get() = goalCompletionCounts.toPercentages()

    val recommendationState: RecommendationState
        get() = when{
            goalCompletionCounts.numTotalGoals == 0 ->
                RecommendationState.NO_GOALS
            goalCompletionCounts.numCompletedGoals == goalCompletionCounts.numTotalGoals ->
                RecommendationState.ALL_GOALS_COMPLETE
            recommendedGoals.isEmpty() -> RecommendationState.NO_RECOMMENDATIONS

            else -> RecommendationState.NORMAL
        }
}

data class GoalCompletionPercentages(
    val unfinishedPercentage: Float = 0f,
    val partialPercentage: Float = 0f,
    val completedPercentage: Float = 0f
)

fun List<ScheduledGoal>.getRecommendedGoals(
    currentTaskId: Int?,
    categories: List<GoalCategory>,
    limit: Int = 3
): List<ScheduledGoal>{
    return this.filter {
        it.status == GoalStatus.PAUSED || it.status == GoalStatus.NOT_STARTED
    }.filter {
        it.scheduledGoalId != currentTaskId
    }.applySorting(
        sortOption = GoalSortOption.PRIORITY,
        ascending = false,
        categories = categories
    ).take(limit)
}

enum class RecommendationState {
    NO_GOALS,
    ALL_GOALS_COMPLETE,
    NO_RECOMMENDATIONS,
    NORMAL
}