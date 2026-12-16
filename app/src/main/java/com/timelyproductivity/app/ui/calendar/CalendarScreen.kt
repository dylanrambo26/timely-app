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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.timelyproductivity.app.data.generateTestDatesWithScheduledGoals
import com.timelyproductivity.app.ui.AppViewModelProvider
import com.timelyproductivity.app.ui.TimelyScaffold
import com.timelyproductivity.app.ui.components.ColorLegendColumn
import com.timelyproductivity.app.ui.components.LegendItem
import com.timelyproductivity.app.ui.navigation.NavigationDest
import com.timelyproductivity.app.ui.theme.TimeManagementAppTheme
import com.timelyproductivity.app.ui.theme.selectedDate
import com.timelyproductivity.app.util.formatLocalDateToShorthandDate
import com.timelyproductivity.app.util.formatYearMonthToMonthYearString
import com.timelyproductivity.app.util.generateCalendarCellsPreview
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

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
    val datesWithGoals by calendarViewModel.datesWithGoals.collectAsState()
    val displayedMonth by calendarViewModel.displayedMonth.collectAsState()
    CalendarScreenContent(
        navigateToHome = navigateToHome,
        navigateToAnalytics = navigateToAnalytics,
        selectedDate = calendarViewModel.selectedDate,
        calendarCells = calendarViewModel.calendarCells,
        displayedMonth = displayedMonth,
        onPrevMonth = calendarViewModel::previousMonth,
        onNextMonth = calendarViewModel::nextMonth,
        onDateSelected = calendarViewModel::selectDate,
        onViewGoalsClicked = {
            calendarViewModel.viewGoalsForSelectedDate { eventId ->
                onViewGoalsClicked(eventId)
            }
        },
        onJumpToToday = calendarViewModel::jumpToToday,
        datesWithGoals = datesWithGoals
    )

}

@Composable
fun CalendarScreenContent(
    navigateToHome: () -> Unit,
    navigateToAnalytics: () -> Unit,
    selectedDate: LocalDate,
    calendarCells: List<LocalDate?> = emptyList(),
    displayedMonth: YearMonth = YearMonth.now(),
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit = {},
    onViewGoalsClicked: () -> Unit,
    onJumpToToday: () -> Unit,
    datesWithGoals: Set<LocalDate>

){
    TimelyScaffold(
        topBarTitle = stringResource(R.string.calendar),
        onHomeClick = navigateToHome,
        onAnalyticsClick = navigateToAnalytics
    ) { innerPadding ->
        CalendarBody(
            displayedMonth = displayedMonth,
            calendarCells = calendarCells,
            selectedDate = selectedDate,
            onPrevMonth = onPrevMonth,
            onNextMonth = onNextMonth,
            onDateSelected = onDateSelected,
            onViewGoalsClicked = onViewGoalsClicked,
            datesWithGoals = datesWithGoals,
            onJumpToToday = onJumpToToday,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun CalendarBody(
    calendarCells: List<LocalDate?> = emptyList(),
    datesWithGoals: Set<LocalDate>,
    selectedDate: LocalDate = LocalDate.now(),
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onDateSelected: (LocalDate) -> Unit = {},
    displayedMonth: YearMonth = YearMonth.now(),
    onViewGoalsClicked: () -> Unit = {},
    modifier: Modifier = Modifier
){
    val indicatorSize = 5.dp
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ){
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CalendarHeader(
                previousMonthClicked = onPrevMonth,
                nextMonthClicked = onNextMonth,
                displayedMonth = displayedMonth,
                selectedDate = selectedDate,
                onJumpToToday = onJumpToToday
            )
            WeekdayHeader()
            CalendarGrid(
                calendarCells = calendarCells,
                selectedDate = selectedDate,
                datesWithGoals = datesWithGoals,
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
                    items = listOf(LegendItem(label = "Has Scheduled Goals", color = MaterialTheme.colorScheme.inversePrimary)),
                    isCircleShape = true,
                    textStyle = MaterialTheme.typography.labelSmall,
                    colorBoxSize = indicatorSize
                )
                Spacer(modifier = Modifier.weight(1f))

                val today = LocalDate.now()
                val showJumpToToday = selectedDate != today || displayedMonth != YearMonth.from(today)
                if(showJumpToToday){
                    TextButton(
                        onClick = onJumpToToday
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ){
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
                }
                else{
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            /*GoalInformation(
                selectedDate = selectedDate,
                onViewGoalsClicked = onViewGoalsClicked
            )*/
        }
    }
}

//TODO Edit strings to have selected date values
@Composable
fun GoalInformation(
    selectedDate: LocalDate,
    onViewGoalsClicked: () -> Unit = {},
){
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
        ) {
            val formattedDate = formatLocalDateToShorthandDate(selectedDate, "Today's")
            IconButton(
                onClick = {
                    onViewGoalsClicked()
                },
                modifier = Modifier.size(100.dp)
            ) {

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = "View $formattedDate goals",
                    modifier = Modifier
                        .size(100.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "View $formattedDate Goals",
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
    indicatorSize: Dp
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
        modifier = Modifier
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
){
    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
    ) {
        val visibleCalendarCells = calendarCells
            .chunked(7)
            .dropLastWhile { week ->
                week.all { it == null }
            }
            .flatten()

        items(visibleCalendarCells){ date ->
            CalendarCell(
                date = date,
                selectedDate = selectedDate,
                hasScheduledGoals = date in datesWithGoals,
                onClick = onDateSelected,
                indicatorSize = indicatorSize
            )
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
        listOf("Su","Mo","Tu","We","Th","Fr","Sa").forEach { day ->
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ){
                Text(day)
            }
        }
    }
}

@Composable
fun CalendarHeader(
    previousMonthClicked: () -> Unit = {},
    nextMonthClicked: () -> Unit = {},
    onJumpToToday: () -> Unit = {},
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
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
    name = "Galaxy S23+",
    showBackground = true,
    showSystemUi = true,
    //device = "spec:width=393dp,height=2000dp,dpi=393",
    device = "spec:width=393dp,height=803dp,dpi=393",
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
            navigateToHome = {},
            navigateToAnalytics = {},
            selectedDate = today.plusDays(0),
            calendarCells = generateCalendarCellsPreview(month = month),
            displayedMonth = month,
            onPrevMonth = {},
            onNextMonth = {},
            onViewGoalsClicked = {},
            onDateSelected = {},
            datesWithGoals = generateTestDatesWithScheduledGoals(
                startDate = today.withDayOfMonth(1),
                endDate = today.with(TemporalAdjusters.lastDayOfMonth())
            ),
            onJumpToToday = {}
        )
    }
}