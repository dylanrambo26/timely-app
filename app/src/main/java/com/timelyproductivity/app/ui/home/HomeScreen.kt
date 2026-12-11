package com.timelyproductivity.app.ui.home

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.timelyproductivity.app.R
import com.timelyproductivity.app.TimelyBottomAppBar
import com.timelyproductivity.app.data.analytics.GoalCompletionCounts
import com.timelyproductivity.app.data.analytics.GoalTimeProgress
import com.timelyproductivity.app.data.goal.Goal
import com.timelyproductivity.app.data.goal.GoalStatus
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoal
import com.timelyproductivity.app.data.testGoalCategoriesSizeThreeWithColor
import com.timelyproductivity.app.ui.AppViewModelProvider
import com.timelyproductivity.app.ui.currenttask.CurrentTaskUiState
import com.timelyproductivity.app.ui.currenttask.CurrentTaskViewModel
import com.timelyproductivity.app.ui.navigation.NavigationDest
import com.timelyproductivity.app.ui.theme.TimeManagementAppTheme
import com.timelyproductivity.app.util.MILLIS_IN_MINUTE
import kotlin.math.log


object HomeDestination : NavigationDest {
    override val route = "home"
    override val titleRes = R.string.app_name
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToViewGoals: (Int) -> Unit,
    navigateToCalendar: () -> Unit,
    navigateToAnalytics: () -> Unit,
    navigateToSettings: () -> Unit,
    navigateToChangeCurrentTask: () -> Unit,
    navigateToRecommendedGoal: (Int) -> Unit,
    navigateToManageReusableGoals: () -> Unit,
    modifier: Modifier = Modifier,
    currentTaskViewModel: CurrentTaskViewModel = viewModel(factory = AppViewModelProvider.Factory),
    homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
){
    val currentTaskUiState by currentTaskViewModel.currentTaskUiState.collectAsState()
    val homeUiState by homeViewModel.homeUiState.collectAsState()
    HomeScreenContent(
        currentTaskUiState = currentTaskUiState,
        homeUiState = homeUiState,
        navigateToCalendar = navigateToCalendar,
        navigateToSettings = navigateToSettings,
        navigateToAnalytics = navigateToAnalytics,
        onPauseButtonClicked = { currentTaskViewModel.pauseTask() },
        onResumeButtonClicked = { currentTaskUiState.currentTask?.let { currentTaskViewModel.startTaskTimer(it) } },
        onViewButtonClicked = {
            homeViewModel.viewGoalsForToday{ eventId ->
                navigateToViewGoals(eventId)
            }
        },
        onManageReusableGoalsClicked = navigateToManageReusableGoals,
        onCurrentTaskClicked = navigateToChangeCurrentTask,
        navigateToRecommendedGoal = navigateToRecommendedGoal,
        onCompleteChange = currentTaskViewModel::setCurrentTaskComplete,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    navigateToSettings: () -> Unit,
    navigateToCalendar: () -> Unit,
    navigateToAnalytics: () -> Unit,

    currentTaskUiState: CurrentTaskUiState,
    homeUiState: HomeUiState,
    onPauseButtonClicked: () -> Unit,
    onResumeButtonClicked: () -> Unit,
    onViewButtonClicked: () -> Unit,
    onCurrentTaskClicked: () -> Unit,
    navigateToRecommendedGoal: (Int) -> Unit,
    onManageReusableGoalsClicked: () -> Unit,
    onCompleteChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
){
    Scaffold(
        //Top bar and bottom bar persist through each navigation
        topBar = {
            MediumTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text(
                        text = "Welcome, User", //TODO change later to supply actual username
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                actions = {
                    //Settings Button
                    IconButton(
                        onClick = navigateToSettings
                    )
                    {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings Button"
                        )
                    }
                }

            )
        },
        bottomBar = {
            TimelyBottomAppBar(
                onCalendarClick = navigateToCalendar,
                onAnalyticsClick = navigateToAnalytics,
                onHomeClick = {}
            )
        },
        floatingActionButton = {

        },
        floatingActionButtonPosition = FabPosition.End

    ){ innerPadding ->
        HomeBody(
            currentTaskUiState = currentTaskUiState,
            homeUiState = homeUiState,
            modifier = modifier.padding(innerPadding),
            onPauseButtonClicked = onPauseButtonClicked,
            onResumeButtonClicked = onResumeButtonClicked,
            onViewButtonClicked = onViewButtonClicked,
            onManageReusableGoalsClicked = onManageReusableGoalsClicked,
            onCurrentTaskClicked = onCurrentTaskClicked,
            navigateToRecommendedGoal = navigateToRecommendedGoal,
            onCompleteChange = onCompleteChange,
        )
    }
}

/**
 * @param onViewButtonClicked - function that will navigate to Add Log screen when clicked
 * @param modifier
 */
@Composable
fun HomeBody(
    currentTaskUiState: CurrentTaskUiState,
    homeUiState: HomeUiState,
    onPauseButtonClicked: () -> Unit = {},
    onResumeButtonClicked: () -> Unit = {},
    onViewButtonClicked: () -> Unit = {},
    onCurrentTaskClicked: () -> Unit = {},
    navigateToRecommendedGoal: (Int) -> Unit,
    onManageReusableGoalsClicked: () -> Unit = {},
    onCompleteChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
){
    var isQuickNavigationExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    Column (
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ){
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val category = homeUiState.goalCategories.firstOrNull(){
                    it.categoryId == currentTaskUiState.currentTask?.scheduledCategoryId
                }

                item{
                    if(currentTaskUiState.currentTask != null) {
                        CurrentTaskCard(
                            scheduledGoal = currentTaskUiState.currentTask,
                            useCategoryColorsEnabled = homeUiState.useCategoryColorsEnabled,
                            category = category,
                            onCompleteChange = onCompleteChange,
                            onPauseButtonClicked = onPauseButtonClicked,
                            onResumeButtonClicked = onResumeButtonClicked
                        )
                    } else {
                        Text(
                            text = "No current task selected. Click \"Change Current Task\" button to select one.",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                item{
                    CurrentDayProgressCard(
                        goalCompletionCounts = homeUiState.goalCompletionCounts,
                        goalCompletionPercentages = homeUiState.goalCompletionPercentages,
                        goalTimeProgress = homeUiState.goalTimeProgress,

                    )
                }

                item {
                    RecommendedNextGoalsCard(
                        recommendedGoals = homeUiState.recommendedGoals,
                        categories = homeUiState.goalCategories,
                        onNavigateToCurrentTaskScreenClicked = navigateToRecommendedGoal,
                        recommendationState = homeUiState.recommendationState
                    )
                }
            }
            ExtendedFloatingActionButton(
                onClick = {
                    isQuickNavigationExpanded = !isQuickNavigationExpanded
                },
                icon = {
                    Icon(
                        imageVector = if(isQuickNavigationExpanded){
                            Icons.Default.ExpandMore
                        } else {
                            Icons.Default.ExpandLess
                        },
                        contentDescription = if(isQuickNavigationExpanded){
                            "Hide Quick Actions"
                        } else {
                            "Show Quick Actions"
                        }
                    )
                },
                text = {
                    Text(
                        text = if(isQuickNavigationExpanded){
                            "Hide"
                        } else {
                            "Quick Actions"
                        }
                    )
                },
                contentColor = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(alignment = Alignment.BottomEnd)
                    .padding(16.dp)
                    .animateContentSize(
                        animationSpec = tween(durationMillis = 250)
                    )
            )
        }

        QuickNavigationPanel(
            onViewGoalsClicked = onViewButtonClicked,
            onManageReusableGoalsClicked = onManageReusableGoalsClicked,
            onChangeCurrentTaskClicked = onCurrentTaskClicked,
            isExpanded = isQuickNavigationExpanded
        )
    }
}

@Composable
fun QuickNavigationPanel(
    isExpanded: Boolean,
    onViewGoalsClicked: () -> Unit,
    onManageReusableGoalsClicked: () -> Unit,
    onChangeCurrentTaskClicked: () -> Unit,
    modifier: Modifier = Modifier
){

    AnimatedVisibility(
        visible = isExpanded,
        modifier = modifier,
        enter = expandVertically(
            expandFrom = Alignment.Bottom,
            animationSpec = tween(durationMillis = 250)
        ),
        exit = shrinkVertically(
            shrinkTowards = Alignment.Bottom,
            animationSpec = tween(durationMillis = 250)
        )
    ) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                contentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            modifier = Modifier.padding(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                ) {
                    IconButton(
                        onClick = onViewGoalsClicked,
                        modifier = Modifier.size(75.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = stringResource(R.string.view_todays_goals),
                            modifier = Modifier
                                .size(75.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.view_todays_goals),
                        textAlign = TextAlign.Center
                    )
                }

                //Manage Reusable Goals Button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                ) {
                    IconButton(
                        onClick = onManageReusableGoalsClicked,
                        modifier = Modifier.size(75.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(R.string.manage_reusable_goals),
                            modifier = Modifier
                                .size(75.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.manage_reusable_goals),
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onChangeCurrentTaskClicked,
                        modifier = Modifier.size(75.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SyncAlt,
                            contentDescription = "Change current task",
                            modifier = Modifier.size(75.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = stringResource(R.string.change_current_task),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeBodyPreview(){
    TimeManagementAppTheme{
        val goal = Goal(
            goalID = 7,
            goalTitle = "Test Goal",
            hours = 1,
            minutes = 30,
        )
        HomeBody(
            currentTaskUiState = CurrentTaskUiState(
                ScheduledGoal(
                        scheduledGoalId = 12,
                        eventId = 3,
                        goalId = 7,
                        status = GoalStatus.COMPLETED,
                        startTimeMillis = 123456789L,
                        completedMillis = 600000L,
                        scheduledGoalTitle = goal.goalTitle,
                        scheduledHours = goal.hours,
                        scheduledMinutes = goal.minutes,
                    )
                ),
            homeUiState = HomeUiState(
                goalCategories = testGoalCategoriesSizeThreeWithColor,
                useCategoryColorsEnabled = true
            ),
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.padding_medium)),
            navigateToRecommendedGoal = {}
        )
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
fun HomeContentPreview(){
    TimeManagementAppTheme(
        darkTheme = true,
        dynamicColor = false
    ){
        val goal = Goal(
            goalID = 7,
            goalTitle = "Test Goal",
            hours = 1,
            minutes = 30
        )

        val scheduledGoal = ScheduledGoal(
            scheduledGoalId = 12,
            eventId = 3,
            goalId = 7,
            status = GoalStatus.PAUSED,
            startTimeMillis = System.currentTimeMillis(),
            completedMillis = 600000L,
            scheduledGoalTitle = goal.goalTitle,
            scheduledHours = goal.hours,
            scheduledMinutes = goal.minutes,
            scheduledCategoryId = testGoalCategoriesSizeThreeWithColor[0].categoryId
        )

        HomeScreenContent(
            navigateToSettings = {},
            navigateToCalendar = {},
            navigateToAnalytics = {},
            onCompleteChange = {},
            onResumeButtonClicked = {},
            onViewButtonClicked = {},
            onCurrentTaskClicked = {},
            onManageReusableGoalsClicked = {},
            onPauseButtonClicked = {},
            currentTaskUiState = CurrentTaskUiState(
                currentTask = scheduledGoal
            ),
            homeUiState = HomeUiState(
                goalCategories = testGoalCategoriesSizeThreeWithColor,
                useCategoryColorsEnabled = true,
                goalCompletionCounts = GoalCompletionCounts(
                    numCompletedGoals = 10,
                    numInProgressGoals = 2,
                    numNotStartedGoals = 5,
                    numTotalGoals = 17
                ),
                goalTimeProgress = GoalTimeProgress(
                    loggedMillis = 30 * MILLIS_IN_MINUTE,
                    totalScheduledMillis = 60 * MILLIS_IN_MINUTE
                )
            ),
            navigateToRecommendedGoal = {}
        )
    }
}


