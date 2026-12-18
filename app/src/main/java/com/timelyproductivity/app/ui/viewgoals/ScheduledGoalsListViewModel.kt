package com.timelyproductivity.app.ui.viewgoals

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timelyproductivity.app.R
import com.timelyproductivity.app.data.UserPreferencesRepository
import com.timelyproductivity.app.data.calendar.CalendarEventsRepository
import com.timelyproductivity.app.data.goal.Goal
import com.timelyproductivity.app.data.goal.GoalStatus
import com.timelyproductivity.app.data.goal.category.GoalCategoriesRepository
import com.timelyproductivity.app.data.goal.category.GoalCategory
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoal
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoalsRepository
import com.timelyproductivity.app.ui.filters.GoalFilterState
import com.timelyproductivity.app.ui.filters.applyFilters
import com.timelyproductivity.app.ui.sorting.applySorting
import com.timelyproductivity.app.util.MILLIS_IN_MINUTE
import com.timelyproductivity.app.util.MINUTES_IN_24_HOUR_DAY
import com.timelyproductivity.app.util.validateManualLogInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.coroutines.cancellation.CancellationException

class ScheduledGoalsListViewModel(
    savedStateHandle: SavedStateHandle,
    private val scheduledGoalsRepository: ScheduledGoalsRepository,
    private val calendarEventsRepository: CalendarEventsRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val goalCategoriesRepository: GoalCategoriesRepository
): ViewModel() {

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }

    private val eventIdFromRoute: Int? = savedStateHandle[ViewGoalsDestination.eventIdArg]
    var calendarEventId: Int = 0
        private set
    private val _calendarEventId = MutableStateFlow<Int?>(null)
    private val _date = MutableStateFlow<LocalDate?>(null)

    private val _filters = MutableStateFlow(GoalFilterState())

    private val _addExistingGoalUiState = MutableStateFlow(AddExistingGoalUiState())
    val addExistingGoalUiState: StateFlow<AddExistingGoalUiState> = _addExistingGoalUiState.asStateFlow()

    private val _manualTimeLogUiState = MutableStateFlow(ManualTimeLogUiState())
    val manualTimeLogUiState = _manualTimeLogUiState.asStateFlow()

    init{
        viewModelScope.launch {
            calendarEventId = eventIdFromRoute ?: calendarEventsRepository.getOrCreateEventIdForDate(LocalDate.now())

            _calendarEventId.value = calendarEventId
            _date.value = calendarEventsRepository.getEventById(calendarEventId)?.date
        }
    }

    val filters: StateFlow<GoalFilterState> = combine(
        _filters,
        userPreferencesRepository.goalSortOption,
        userPreferencesRepository.goalSortAscending
    ){localFilters, sortOption, sortAscending ->
        localFilters.copy(
            sortOption = sortOption,
            sortAscending = sortAscending
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
        initialValue = GoalFilterState()
    )

    val scheduledGoalsListUiState =
        _calendarEventId
            .filterNotNull()
            .flatMapLatest { eventId ->
                combine(
                    scheduledGoalsRepository.getScheduledGoals(eventId),
                    _date.filterNotNull(),
                    userPreferencesRepository.useCategoryColorsEnabled,
                    goalCategoriesRepository.getCategories()
                ){scheduledGoals, date, useCategoryColorsEnabled, goalCategories ->
                    val totalMinutes = scheduledGoals.sumOf {
                        val hours = it.scheduledHours
                        val minutes = it.scheduledMinutes

                        hours * 60 + minutes
                    }

                    ScheduledGoalsListUiState(
                        scheduledGoalsList = scheduledGoals,
                        categories = goalCategories,
                        calendarEventId = eventId,
                        date = date,
                        totalMinutes = totalMinutes,
                        remainingMinutesInDay = MINUTES_IN_24_HOUR_DAY - totalMinutes,
                        useCategoryColorsEnabled = useCategoryColorsEnabled
                    )
                }.combine(filters){uiState, filters ->
                    uiState.copy(
                        filteredScheduledGoals = uiState.scheduledGoalsList
                            .applyFilters(filters)
                            .applySorting(
                                sortOption = filters.sortOption,
                                ascending = filters.sortAscending,
                                categories = uiState.categories
                            )
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = ScheduledGoalsListUiState()
            )

    fun deleteScheduledGoal(scheduledGoal: ScheduledGoal){
        viewModelScope.launch {
            if(scheduledGoal.recurrenceRuleId != null){
                scheduledGoalsRepository.insertRecurrenceException(scheduledGoal.recurrenceRuleId, scheduledGoalsListUiState.value.date)
            }
            scheduledGoalsRepository.deleteScheduledGoal(scheduledGoal = scheduledGoal)
        }
    }

    suspend fun addScheduledGoalsFromExistingGoals(
        goalIds: Set<Int>,
        onNavigate: (Int) -> Unit = {}
    ){
        if(goalIds.isEmpty()) return

        val success = scheduledGoalsRepository.validInsertScheduledGoals(
            goalIds = goalIds,
            eventId = calendarEventId
        )

        _addExistingGoalUiState.update { state ->
            state.copy(
                showSelectionDurationError = !success,
                selectedGoalIds = if(success) emptySet() else state.selectedGoalIds,
                selectedMinutes = if(success) 0 else state.selectedMinutes
            )
        }

        if(success){
            onNavigate(calendarEventId)
        }
    }

    fun isPastDate(): Boolean{
        return _date.value?.isBefore(LocalDate.now()) ?: false
    }

    fun viewPreviousDay(onNavigate: (Int) -> Unit){
        viewModelScope.launch {
            val currentDate = scheduledGoalsListUiState.value.date ?: return@launch

            val previousDate = currentDate.minusDays(1)

            val previousEventId = calendarEventsRepository.getOrCreateEventIdForDate(previousDate)

            onNavigate(previousEventId)
        }
    }

    fun viewNextDay(onNavigate: (Int) -> Unit){
        viewModelScope.launch {
            val currentDate = scheduledGoalsListUiState.value.date ?: return@launch

            val nextDate = currentDate.plusDays(1)

            val previousEventId = calendarEventsRepository.getOrCreateEventIdForDate(nextDate)

            onNavigate(previousEventId)
        }
    }

    fun setComplete(scheduledGoal: ScheduledGoal, isCompleted: Boolean){
        viewModelScope.launch {
            val scheduledDurationMillis = (scheduledGoal.scheduledHours * 60L + scheduledGoal.scheduledMinutes) * 60000L

            val completedDuration = scheduledGoal.completedMillis >= scheduledDurationMillis

            //Naturally finished task that cannot be reactivated with checkbox
            if (!isCompleted && completedDuration){
                return@launch
            }

            val newStatus = if (isCompleted) {
                GoalStatus.COMPLETED
            } else {
                if (scheduledGoal.completedMillis > 0L) {
                    GoalStatus.PAUSED
                } else {
                    GoalStatus.NOT_STARTED
                }
            }

            scheduledGoalsRepository.updateScheduledGoal(scheduledGoal.copy(status = newStatus))
        }
    }

    fun updateFilters(newFilters: GoalFilterState){
        val currentFilters = filters.value

        _filters.value = newFilters

        viewModelScope.launch {
            if(newFilters.sortOption != currentFilters.sortOption){
                userPreferencesRepository.setGoalSortOption(
                    newFilters.sortOption
                )
            }

            if(newFilters.sortAscending != currentFilters.sortAscending){
                userPreferencesRepository.setGoalSortAscending(
                    newFilters.sortAscending
                )
            }
        }
    }

    fun toggleGoalSelection(
        goal: Goal,
        remainingMinutes: Int
    ){
        val state = _addExistingGoalUiState.value
        val goalId = goal.goalID
        val goalMinutes = goal.hours * 60 + goal.minutes

        //Deselect goal
        if (goalId in state.selectedGoalIds){
            _addExistingGoalUiState.update {
                it.copy(
                    selectedGoalIds = it.selectedGoalIds - goalId,
                    selectedMinutes =
                        (it.selectedMinutes - goalMinutes).coerceAtLeast(0),
                    showSelectionDurationError = false
                )
            }
            return
        }

        val newTotalMinutes = state.selectedMinutes + goal.hours * 60 + goal.minutes

        if (newTotalMinutes > remainingMinutes) {
            _addExistingGoalUiState.update {
                it.copy(showSelectionDurationError = true)
            }
        } else {
            _addExistingGoalUiState.update {
                it.copy(
                    selectedGoalIds = it.selectedGoalIds + goalId,
                    selectedMinutes = newTotalMinutes,
                    showSelectionDurationError = false
                )
            }
        }
    }

    fun updateManualLogHours(hours: String){
        _manualTimeLogUiState.update {
            it.copy(
                hours = hours,
                errorMessage = null
            )
        }
    }

    fun updateManualLogMinutes(minutes: String){
        _manualTimeLogUiState.update {
            it.copy(
                minutes = minutes,
                errorMessage = null
            )
        }
    }

    fun setManualLogToMaxDuration(scheduledGoal: ScheduledGoal){
        _manualTimeLogUiState.update {
            it.copy(
                hours = scheduledGoal.scheduledHours.toString(),
                minutes = scheduledGoal.scheduledMinutes.toString(),
                errorMessage = null
            )
        }
    }

    fun saveManualTimeLog(
        scheduledGoal: ScheduledGoal,
        onSuccess: () -> Unit
    ){
        val state = _manualTimeLogUiState.value

        val error = validateManualTimeLog(
            hours = state.hours,
            minutes = state.minutes,
            scheduledGoalDuration = scheduledGoal.scheduledHours * 60 + scheduledGoal.scheduledMinutes
        )

        if(error != null){
            _manualTimeLogUiState.update {
                it.copy(errorMessage = error)
            }
            return
        }

        val hours = state.hours.toLong()
        val minutes = state.minutes.toLong()

        val logDurationMillis = (hours * 60 + minutes) * MILLIS_IN_MINUTE

        viewModelScope.launch {
            _manualTimeLogUiState.update {
                it.copy(
                    isSaving = true,
                    errorMessage = null
                )
            }

            try {
                val success = scheduledGoalsRepository.updateManualTimeLog(
                    scheduledGoalId = scheduledGoal.scheduledGoalId,
                    completedMillis = logDurationMillis
                )

                if(success){
                    onSuccess()
                } else {
                    _manualTimeLogUiState.update {
                        it.copy(
                            errorMessage = R.string.manual_log_save_failed
                        )
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e

                _manualTimeLogUiState.update {
                    it.copy(
                        errorMessage = R.string.manual_log_save_failed
                    )
                }
            } finally {
                _manualTimeLogUiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }

    private fun validateManualTimeLog(
        hours: String,
        minutes: String,
        scheduledGoalDuration: Int,
    ): Int? {
        return validateManualLogInput(
            hours = hours,
            minutes = minutes,
            scheduledGoalDuration = scheduledGoalDuration
        )
    }

    fun initializeManualTimeLog(scheduledGoal: ScheduledGoal){
        val totalMinutes = scheduledGoal.completedMillis / MILLIS_IN_MINUTE

        _manualTimeLogUiState.value = ManualTimeLogUiState(
            hours = (totalMinutes / 60).toString(),
            minutes = (totalMinutes % 60).toString()
        )
    }

    fun resetGoalProgress(scheduledGoal: ScheduledGoal){
        viewModelScope.launch {
            scheduledGoalsRepository.updateManualTimeLog(
                scheduledGoalId = scheduledGoal.scheduledGoalId,
                completedMillis = 0L
            )
        }
    }
}

data class ScheduledGoalsListUiState(
    val scheduledGoalsList: List<ScheduledGoal> = emptyList(),
    val filteredScheduledGoals: List<ScheduledGoal> = emptyList(),
    val categories: List<GoalCategory> = emptyList(),
    val calendarEventId: Int? = null,
    val date: LocalDate = LocalDate.now(),
    val totalMinutes: Int = 0,
    val remainingMinutesInDay: Int = MINUTES_IN_24_HOUR_DAY - totalMinutes,
    val remainingTimeError: Boolean = false,
    val useCategoryColorsEnabled: Boolean = false
)


data class AddExistingGoalUiState(
    val selectedGoalIds: Set<Int> = emptySet(),
    val showSelectionDurationError: Boolean = false,
    val selectedMinutes: Int = 0,
)

data class ManualTimeLogUiState(
    val hours: String = "0",
    val minutes: String = "0",
    val errorMessage: Int? = null,
    val isSaving: Boolean = false,
)