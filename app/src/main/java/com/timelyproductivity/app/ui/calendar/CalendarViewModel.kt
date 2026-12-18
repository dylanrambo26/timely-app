package com.timelyproductivity.app.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timelyproductivity.app.data.analytics.AnalyticsRepository
import com.timelyproductivity.app.data.analytics.GoalCompletionCounts
import com.timelyproductivity.app.data.analytics.GoalTimeProgress
import com.timelyproductivity.app.data.analytics.toPercentages
import com.timelyproductivity.app.data.calendar.CalendarEventsRepository
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoalsRepository
import com.timelyproductivity.app.ui.home.GoalCompletionPercentages
import com.timelyproductivity.app.util.CALENDARGRIDSIZE
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class CalendarViewModel(
    val calendarEventsRepository: CalendarEventsRepository,
    val scheduledGoalsRepository: ScheduledGoalsRepository,
    val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _displayedMonth = MutableStateFlow(YearMonth.now())
    val displayedMonth = _displayedMonth.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())

    val calendarCells: List<LocalDate?>
        get() = generateCalendarCells(displayedMonth.value)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val selectedDayStatisticsFlow =
        _selectedDate.flatMapLatest { date ->
            combine(
                analyticsRepository.getGoalCompletionCounts(date, date),
                analyticsRepository.getGoalTimeProgress(date, date)
            ) { counts, timeProgress ->
                SelectedDayStatistics(
                    date = date,
                    goalCompletionCounts = counts,
                    goalTimeProgress = timeProgress
                )
            }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val datesWithGoals: StateFlow<Set<LocalDate>> =
        displayedMonth
            .flatMapLatest { month ->
                scheduledGoalsRepository.getDatesWithScheduledGoals(
                    month.atDay(1),
                    month.atEndOfMonth()
                )
            }
            .map { it.toSet() }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptySet()
            )

    val calendarUiState: StateFlow<CalendarUiState> = combine(
        _displayedMonth,
        datesWithGoals,
        selectedDayStatisticsFlow
    ) { month, datesWithGoals, statistics ->

        CalendarUiState(
            displayedMonth = month,
            selectedDate = statistics.date,
            calendarCells = generateCalendarCells(month),
            datesWithGoals = datesWithGoals,
            goalCompletionCounts = statistics.goalCompletionCounts,
            goalTimeProgress = statistics.goalTimeProgress
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CalendarUiState()
    )

    init {
        viewModelScope.launch {
            displayedMonth.collectLatest { month ->
                scheduledGoalsRepository.ensureRecurringGoalsScheduledForRange(
                    startDate = month.atDay(1),
                    endDate = month.atEndOfMonth()
                )
            }
        }
    }

    fun nextMonth(){
        _displayedMonth.update { it.plusMonths(1) }
    }

    fun previousMonth(){
        _displayedMonth.update { it.minusMonths(1) }
    }

    fun jumpToToday(){
        val today = LocalDate.now()
        jumpToMonth(YearMonth.from(today))
        selectDate(today)
    }

    fun jumpToMonth(month: YearMonth){
        _displayedMonth.value = month
    }

    fun selectDate(date: LocalDate){
        _selectedDate.value = date
    }

    fun generateCalendarCells(
        month: YearMonth
    ): List<LocalDate?>{
        val cells = mutableListOf<LocalDate?>()

        //get the local date for the first day of the month
        val firstOfMonth = month.atDay(1)

        //Make sunday index 0, every thing else is the same, find day of week for the 1st of the month
        val startIndex = firstOfMonth.dayOfWeek.value % 7

        //load empty cells from previous month
        repeat(startIndex){
            cells.add(null)
        }

        //Days of current month
        for(day in 1..month.lengthOfMonth()) {
            cells.add(month.atDay(day))
        }

        while (cells.size < CALENDARGRIDSIZE){
            cells.add(null)
        }

        return cells
    }

    fun viewGoalsForSelectedDate(onNavigate: (Int) -> Unit){
        viewModelScope.launch {

            val eventId = calendarEventsRepository.getOrCreateEventIdForDate(_selectedDate.value)
            onNavigate(eventId)
        }
    }
}

data class SelectedDayStatistics(
    val date: LocalDate,
    val goalCompletionCounts: GoalCompletionCounts,
    val goalTimeProgress: GoalTimeProgress
)

data class CalendarUiState(
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val calendarCells: List<LocalDate?> = emptyList(),
    val datesWithGoals: Set<LocalDate> = emptySet(),

    val goalCompletionCounts: GoalCompletionCounts = GoalCompletionCounts(),
    val goalTimeProgress: GoalTimeProgress = GoalTimeProgress()
){
    val goalCompletionPercentages: GoalCompletionPercentages
        get() = goalCompletionCounts.toPercentages()
}