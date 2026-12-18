package com.timelyproductivity.app.ui.calendar

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.timelyproductivity.app.R
import com.timelyproductivity.app.data.analytics.GoalCompletionCounts
import com.timelyproductivity.app.data.analytics.GoalTimeProgress
import com.timelyproductivity.app.data.generateTestDatesWithScheduledGoals
import com.timelyproductivity.app.ui.AppViewModelProvider
import com.timelyproductivity.app.ui.TimelyScaffold
import com.timelyproductivity.app.ui.components.ColorLegendColumn
import com.timelyproductivity.app.ui.components.LegendItem
import com.timelyproductivity.app.ui.components.analytics.ProgressSegment
import com.timelyproductivity.app.ui.components.analytics.SegmentedAnalyticsBar
import com.timelyproductivity.app.ui.navigation.NavigationDest
import com.timelyproductivity.app.ui.theme.TimeManagementAppTheme
import com.timelyproductivity.app.ui.theme.activityGridYellow
import com.timelyproductivity.app.ui.theme.completedGoal
import com.timelyproductivity.app.util.MILLIS_IN_MINUTE
import com.timelyproductivity.app.util.formatLocalDateToDayOfWeekDate
import com.timelyproductivity.app.util.formatLocalDateToShorthandDate
import com.timelyproductivity.app.util.formatMinutesToDurationString
import com.timelyproductivity.app.util.formatYearMonthToMonthYearString
import com.timelyproductivity.app.util.generateCalendarCellsPreview
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object CalendarDestination : NavigationDest {
    override val route = "calendar"
    override val titleRes = R.string.calendar
}

@Composable
fun CalendarScreen(
    navigateToHome: () -> Unit,
    navigateToAnalytics: () -> Unit,
    onViewGoalsClicked: (Int?) -> Unit = {},
    calendarViewModel: CalendarViewModel = viewModel(factory = AppViewModelProvider.Factory),
){
    val calendarUiState by calendarViewModel.calendarUiState.collectAsState()
    CalendarScreenContent(
        calendarUiState = calendarUiState,
        navigateToHome = navigateToHome,
        navigateToAnalytics = navigateToAnalytics,
        onPrevMonth = calendarViewModel::previousMonth,
        onNextMonth = calendarViewModel::nextMonth,
        onDateSelected = calendarViewModel::selectDate,
        onViewGoalsClicked = {
            calendarViewModel.viewGoalsForSelectedDate { eventId ->
                onViewGoalsClicked(eventId)
            }
        },
        onJumpToToday = calendarViewModel::jumpToToday,
    )

}

@Composable
fun CalendarScreenContent(
    calendarUiState: CalendarUiState,
    navigateToHome: () -> Unit,
    navigateToAnalytics: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit = {},
    onViewGoalsClicked: () -> Unit,
    onJumpToToday: () -> Unit,
){
    TimelyScaffold(
        topBarTitle = stringResource(R.string.calendar),
        onHomeClick = navigateToHome,
        onAnalyticsClick = navigateToAnalytics
    ) { innerPadding ->
        CalendarBody(
            calendarUiState = calendarUiState,
            onPrevMonth = onPrevMonth,
            onNextMonth = onNextMonth,
            onDateSelected = onDateSelected,
            onViewGoalsClicked = onViewGoalsClicked,
            onJumpToToday = onJumpToToday,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun CalendarBody(
    calendarUiState: CalendarUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onDateSelected: (LocalDate) -> Unit = {},
    onViewGoalsClicked: () -> Unit = {},
    modifier: Modifier = Modifier
){
    val indicatorSize = 5.dp
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CalendarHeader(
                    previousMonthClicked = onPrevMonth,
                    nextMonthClicked = onNextMonth,
                    displayedMonth = calendarUiState.displayedMonth,
                )
                WeekdayHeader()
                CalendarGrid(
                    calendarCells = calendarUiState.calendarCells,
                    selectedDate = calendarUiState.selectedDate,
                    datesWithGoals = calendarUiState.datesWithGoals,
                    onDateSelected = onDateSelected,
                    indicatorSize = indicatorSize
                )
                HorizontalDivider()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    ColorLegendColumn(
                        items = listOf(
                            LegendItem(
                                label = "Has Scheduled Goals",
                                color = MaterialTheme.colorScheme.inversePrimary
                            )
                        ),
                        isCircleShape = true,
                        textStyle = MaterialTheme.typography.labelSmall,
                        colorBoxSize = indicatorSize
                    )
                    Spacer(modifier = Modifier.weight(1f))

                    val today = LocalDate.now()
                    val showJumpToToday =
                        calendarUiState.selectedDate != today || calendarUiState.displayedMonth != YearMonth.from(today)
                    if (showJumpToToday) {
                        TextButton(
                            onClick = onJumpToToday
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = "calendar icon",
                                    modifier = Modifier.size(16.dp)
                                )

                                Text(
                                    text = "Jump to today",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                        }
                    } else {
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        SelectedDayOverview(
            selectedDate = calendarUiState.selectedDate,
            onViewGoalsClicked = onViewGoalsClicked,
            numGoalsScheduledText = calendarUiState.goalCompletionCounts.numTotalGoals.toString(),
            numGoalsCompletedText = calendarUiState.goalCompletionCounts.numCompletedGoals.toString(),
            plannedTimeText = formatMinutesToDurationString(calendarUiState.goalTimeProgress.scheduledMinutes),
            goalCompletionPercentage = calendarUiState.goalCompletionPercentages.completedPercentage
        )
    }
}

//TODO Edit strings to have selected date values
@Composable
fun SelectedDayOverview(
    selectedDate: LocalDate,
    onViewGoalsClicked: () -> Unit = {},

    numGoalsScheduledText: String,
    numGoalsCompletedText: String,
    plannedTimeText: String,

    goalCompletionPercentage: Float

){
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp, top = 8.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = formatLocalDateToDayOfWeekDate(selectedDate),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Selected day overview",
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OverviewStatisticSurface(
                    labelText = "Scheduled",
                    numberText = numGoalsScheduledText,
                    numberColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                OverviewStatisticSurface(
                    labelText = "Completed",
                    numberText = numGoalsCompletedText,
                    numberColor = MaterialTheme.colorScheme.completedGoal,
                    modifier = Modifier.weight(1f)
                )
                OverviewStatisticSurface(
                    labelText = "Planned Time",
                    numberText = plannedTimeText,
                    numberColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
            val formattedDate = formatLocalDateToShorthandDate(selectedDate, "Today's")
            val completionColor = when{
                goalCompletionPercentage < 39.9f -> MaterialTheme.colorScheme.error
                goalCompletionPercentage < 70.0f -> MaterialTheme.colorScheme.activityGridYellow
                else -> MaterialTheme.colorScheme.completedGoal
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Goal completion",
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    text = "${String.format(Locale.ROOT, "%.1f", goalCompletionPercentage)}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = completionColor
                )
            }

            SegmentedAnalyticsBar(
                segments = listOf(
                    ProgressSegment(
                        fraction = goalCompletionPercentage / 100f,
                        color = completionColor
                    )
                )
            )

            FilledTonalButton(
                onClick = onViewGoalsClicked,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = "List icon",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "View $formattedDate goals"
                )
            }
        }
    }
}

@Composable
fun OverviewStatisticSurface(
    numberColor: Color,
    numberText: String,

    labelText: String,

    modifier: Modifier = Modifier
){
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 4.dp,
                vertical = 12.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ){
            Text(
                text = numberText,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium,
                color = numberColor
            )
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CalendarCell(
    date: LocalDate?,
    selectedDate: LocalDate?,
    hasScheduledGoals: Boolean,
    onClick: (LocalDate) -> Unit,
    indicatorSize: Dp,
    modifier: Modifier = Modifier
){
    val today = LocalDate.now()
    val isToday = date == today
    val isSelected = date != null && date == selectedDate

    val cellColor = if(isSelected){
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }

    val scheduledDotColor = MaterialTheme.colorScheme.inversePrimary
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(cellColor)
            .padding(3.dp)
            .then(
                if (isToday && !isSelected) {
                    Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp)
                    )
                } else {
                    Modifier
                }
            )
            .clickable(enabled = date != null) {
                date?.let(onClick)
            },
        contentAlignment = Alignment.Center
    ) {
        if (date != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(date.dayOfMonth.toString())

                if(hasScheduledGoals){
                    Box(
                        modifier = Modifier
                            .size(indicatorSize)
                            .background(color = scheduledDotColor, shape = CircleShape)
                    )
                }
                else{
                    Spacer(Modifier.height(indicatorSize))
                }

            }
        }
    }
}

@Composable
fun CalendarGrid(
    calendarCells: List<LocalDate?>,
    datesWithGoals: Set<LocalDate>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    indicatorSize: Dp
) {
    val weeks = calendarCells
        .chunked(7)
        .dropLastWhile { week ->
            week.all { it == null }
        }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        weeks.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                week.forEach { date ->
                    CalendarCell(
                        date = date,
                        selectedDate = selectedDate,
                        hasScheduledGoals = date in datesWithGoals,
                        onClick = onDateSelected,
                        indicatorSize = indicatorSize,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Fill any missing cells in the final week
                repeat(7 - week.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun WeekdayHeader(
    modifier: Modifier = Modifier
){
    Row(
        modifier = modifier
            .fillMaxWidth()
    ){
        listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat").forEach { day ->
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ){
                Text(
                    text = day,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun CalendarHeader(
    previousMonthClicked: () -> Unit = {},
    nextMonthClicked: () -> Unit = {},
    displayedMonth: YearMonth,
    modifier: Modifier = Modifier
){

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalIconButton(
            onClick = previousMonthClicked
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.previous_month)
            )
        }

        Text(
            text = formatYearMonthToMonthYearString(displayedMonth),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge
        )

        FilledTonalIconButton(
            onClick = nextMonthClicked
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.next_month)
            )
        }
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun SelectedDayOverviewPreview(){
    TimeManagementAppTheme(
        darkTheme = true,
        dynamicColor = false
    ) {
        SelectedDayOverview(
            selectedDate = LocalDate.now().plusDays(3),
            onViewGoalsClicked = {},
            plannedTimeText = "4h 30m",
            numGoalsScheduledText = "2",
            numGoalsCompletedText = "5",
            goalCompletionPercentage = 40.0f
        )
    }
}

@Preview(
    name = "Galaxy S23+",
    showBackground = true,
    showSystemUi = true,
    //device = "spec:width=393dp,height=2000dp,dpi=393",
    device = "spec:width=393dp,height=1000dp,dpi=393",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun CalendarScreenPreview(){
    TimeManagementAppTheme(
        darkTheme = true,
        dynamicColor = false
    ) {
        val today = LocalDate.now()
        val month = YearMonth.now()
        CalendarScreenContent(
            calendarUiState = CalendarUiState(
                selectedDate = today.plusDays(0),
                calendarCells = generateCalendarCellsPreview(month = month),
                displayedMonth = month,
                datesWithGoals = generateTestDatesWithScheduledGoals(
                    startDate = today.withDayOfMonth(1),
                    endDate = today.with(TemporalAdjusters.lastDayOfMonth())
                ),
                goalCompletionCounts = GoalCompletionCounts(
                    numTotalGoals = 5,
                    numCompletedGoals = 2
                ),
                goalTimeProgress = GoalTimeProgress(
                    totalScheduledMillis = MILLIS_IN_MINUTE * 4 * 60
                )
            ),
            navigateToHome = {},
            navigateToAnalytics = {},

            onPrevMonth = {},
            onNextMonth = {},
            onViewGoalsClicked = {},
            onDateSelected = {},
            onJumpToToday = {}
        )
    }
}