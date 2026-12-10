package com.timelyproductivity.app.ui.currenttask

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import com.timelyproductivity.app.R
import com.timelyproductivity.app.data.scheduledgoal.ScheduledGoal
import com.timelyproductivity.app.data.testGoalCategoriesSizeThreeWithColor
import com.timelyproductivity.app.data.testScheduledGoalsWithCategoriesSizeFour
import com.timelyproductivity.app.ui.AppViewModelProvider
import com.timelyproductivity.app.ui.TimelyScaffold
import com.timelyproductivity.app.ui.components.PermissionsDialog
import com.timelyproductivity.app.ui.components.buttons.TwoActionButtonRow
import com.timelyproductivity.app.ui.components.filters.GoalFilteringControls
import com.timelyproductivity.app.ui.components.lists.ScheduledGoalList
import com.timelyproductivity.app.ui.components.settings.ReminderEditorDialog
import com.timelyproductivity.app.ui.components.settings.ReminderEditorUiState
import com.timelyproductivity.app.ui.filters.GoalFilterState
import com.timelyproductivity.app.ui.navigation.NavigationDest
import com.timelyproductivity.app.ui.theme.TimeManagementAppTheme
import com.timelyproductivity.app.ui.viewgoals.ScheduledGoalsListUiState
import com.timelyproductivity.app.ui.viewgoals.ScheduledGoalsListViewModel
import com.timelyproductivity.app.util.incompleteGoals

object CurrentTaskDestination : NavigationDest{
    override val route = "current_task"
    override val titleRes = R.string.change_current_task
    const val scheduledGoalIdArg = "scheduledGoalId"
    val routeWithArgs = "$route?$scheduledGoalIdArg={$scheduledGoalIdArg}"
}

@Composable
fun CurrentTaskScreen(
    scheduledGoalsListViewModel: ScheduledGoalsListViewModel = viewModel(factory = AppViewModelProvider.Factory),
    currentTaskViewModel: CurrentTaskViewModel = viewModel(factory = AppViewModelProvider.Factory),
    navigateToHome: () -> Unit,
    navigateBack: () -> Unit,
    preselectedGoalId: Int? = null
){
    val scheduledGoalsListUiState by scheduledGoalsListViewModel.scheduledGoalsListUiState.collectAsState()
    val filters by scheduledGoalsListViewModel.filters.collectAsState()
    val currentTaskUiState by currentTaskViewModel.currentTaskUiState.collectAsState()
    val reminderEditorUiState by currentTaskViewModel.reminderEditorUiState.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current

    var hasPreselectedGoal by rememberSaveable(preselectedGoalId) {
        mutableStateOf(false)
    }

    LaunchedEffect(
        preselectedGoalId,
        scheduledGoalsListUiState.scheduledGoalsList
    ) {
        if(preselectedGoalId != null && !hasPreselectedGoal){
            val goal = scheduledGoalsListUiState.scheduledGoalsList
                .incompleteGoals()
                .firstOrNull{
                    it.scheduledGoalId == preselectedGoalId
                }

            if(goal != null){
                currentTaskViewModel.selectGoal(goal)
                hasPreselectedGoal = true
            }

        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver{_, event ->
            if (event == Lifecycle.Event.ON_RESUME){
                currentTaskViewModel.onAppResumed()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(currentTaskUiState.taskStartState) {
        if (currentTaskUiState.taskStartState == TaskStartState.STARTED){
            currentTaskViewModel.resetTaskStartState()
            navigateToHome()
        }
    }

    TimelyScaffold(
        topBarTitle = stringResource(R.string.change_current_task),
        showBottomBar = false
    ) { innerPadding ->
        CurrentTaskBody(
            scheduledGoalsListUiState = scheduledGoalsListUiState,
            onSaveCurrentTaskPressed = {scheduledGoal ->
                currentTaskViewModel.startTaskTimer(scheduledGoal)
            },
            needsExactAlarmPermission = currentTaskViewModel::needsExactAlarmPermission,
            navigateBack = navigateBack,
            onGoalSelected = currentTaskViewModel::selectGoal,
            currentTaskUiState = currentTaskUiState,

            reminderEditorUiState = reminderEditorUiState,
            onCustomizeReminders = currentTaskViewModel::customizeReminder,
            onFinishCustomizeReminders = currentTaskViewModel::finishCustomizingReminders,
            onAddReminder = currentTaskViewModel::openAddReminderDialog,
            onEditReminder = currentTaskViewModel::openEditReminderDialog,
            onDeleteReminder = currentTaskViewModel::deleteReminder,

            onReminderInputChanged = currentTaskViewModel::updateReminderInput,
            onSaveReminder = currentTaskViewModel::saveReminder,
            onDismissReminderDialog = currentTaskViewModel::closeReminderDialog,

            filters = filters,
            onFiltersChanged = scheduledGoalsListViewModel::updateFilters,

            preselectedGoalId = preselectedGoalId,

            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun CurrentTaskBody(
    currentTaskUiState: CurrentTaskUiState,
    onGoalSelected: (ScheduledGoal) -> Unit,
    scheduledGoalsListUiState: ScheduledGoalsListUiState,
    onSaveCurrentTaskPressed: (ScheduledGoal) -> Unit,
    needsExactAlarmPermission: () -> Boolean,
    navigateBack: () -> Unit,

    reminderEditorUiState: ReminderEditorUiState,
    onCustomizeReminders: () -> Unit,
    onFinishCustomizeReminders: () -> Unit,
    onAddReminder: () -> Unit,
    onEditReminder: (Int) -> Unit,
    onDeleteReminder: (Int) -> Unit,

    onReminderInputChanged: (String) -> Unit,
    onSaveReminder: () -> Unit,
    onDismissReminderDialog: () -> Unit,
    modifier: Modifier = Modifier,

    filters: GoalFilterState = GoalFilterState(),

    preselectedGoalId: Int? = null,
    onFiltersChanged: (GoalFilterState) -> Unit,
){
    var goalWaitingForPermissions by remember {
        mutableStateOf<ScheduledGoal?>(null)
    }

    var showPermissionsDialog by remember {
        mutableStateOf(false)
    }

    val context = LocalContext.current
    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { _ ->
            goalWaitingForPermissions?.let { goal ->
                onSaveCurrentTaskPressed(goal)
            }

            goalWaitingForPermissions = null
        }

    if(showPermissionsDialog){
        PermissionsDialog(
            onDismiss = {
                showPermissionsDialog = false
                goalWaitingForPermissions = null
            },
            onContinue = {
                showPermissionsDialog = false

                val goal = goalWaitingForPermissions

                if (goal != null){
                    val needsNotificationPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED

                    if(needsNotificationPermission){
                        notificationPermissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    } else {
                        goalWaitingForPermissions = null
                        onSaveCurrentTaskPressed(goal)
                    }
                }
            }
        )
    }

    if(reminderEditorUiState.isVisible){
        ReminderEditorDialog(
            editorUiState = reminderEditorUiState,
            onInputChanged = onReminderInputChanged,
            onSave = onSaveReminder,
            onDismiss = onDismissReminderDialog
        )
    }

    val listState = rememberLazyListState()
    val displayedGoals = scheduledGoalsListUiState.filteredScheduledGoals.incompleteGoals()
    var hasScrolledToGoal by rememberSaveable(preselectedGoalId) {
        mutableStateOf(false)
    }

    LaunchedEffect(preselectedGoalId, displayedGoals) {
        if(preselectedGoalId != null && !hasScrolledToGoal){
            val selectedIndex = displayedGoals.indexOfFirst {
                it.scheduledGoalId == preselectedGoalId
            }

            if(selectedIndex >= 0){
                listState.animateScrollToItem(selectedIndex)
                hasScrolledToGoal = true
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val selectedGoal = scheduledGoalsListUiState.scheduledGoalsList
            .firstOrNull{
                it.scheduledGoalId == currentTaskUiState.selectedGoal?.scheduledGoalId
            }
        GoalFilteringControls(
            filters = filters,
            onFiltersChanged = onFiltersChanged,
            categories = scheduledGoalsListUiState.categories,
            showCompletionFilter = false,
            resultCount = scheduledGoalsListUiState.filteredScheduledGoals.size,
            totalCount = scheduledGoalsListUiState.scheduledGoalsList.size
        )

        //Display a goal list filtered for goals that are paused and not started only
        ScheduledGoalList(
            goals = displayedGoals,
            listState = listState,
            categories = scheduledGoalsListUiState.categories,
            selectedGoalId = currentTaskUiState.selectedGoal?.scheduledGoalId,
            onGoalClick = {scheduledGoal ->
                onGoalSelected(scheduledGoal)
            },
            addCategoryColors = scheduledGoalsListUiState.useCategoryColorsEnabled,
            showCountdownReminders = currentTaskUiState.countdownRemindersEnabled,
            countdownReminders = currentTaskUiState.countdownReminders,
            isCustomizingReminders = currentTaskUiState.isCustomizingReminders,
            onCustomizeReminders = onCustomizeReminders,
            onFinishCustomizeReminders = onFinishCustomizeReminders,
            onAddReminder = onAddReminder,
            onEditReminder = onEditReminder,
            onDeleteReminder = onDeleteReminder,
            modifier = Modifier
                .weight(1f)
                .padding(dimensionResource(R.dimen.padding_medium)),
        )
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.padding_medium_large)),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),

            )

        TwoActionButtonRow(
            outlinedButtonText = stringResource(R.string.cancel),
            onOutlinedButtonClicked = navigateBack,
            buttonText = stringResource(R.string.save_current_task),
            onButtonClicked = {
                selectedGoal?.let {goal ->
                    val needsNotificationPermission =
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED

                    val requiresExactAlarmPermission = needsExactAlarmPermission()
                    if(needsNotificationPermission || requiresExactAlarmPermission){
                        goalWaitingForPermissions = goal
                        showPermissionsDialog = true
                    } else {
                        onSaveCurrentTaskPressed(goal)
                    }
                }
            },
            buttonEnabled = selectedGoal != null,
            buttonFontSize = 12.sp
        )
    }

}
@Preview(showBackground = true)
@Composable
fun CurrentTaskBodyPreview(){
    TimeManagementAppTheme {
        CurrentTaskBody(
            scheduledGoalsListUiState = ScheduledGoalsListUiState(
                scheduledGoalsList = testScheduledGoalsWithCategoriesSizeFour,
                filteredScheduledGoals = testScheduledGoalsWithCategoriesSizeFour,
                categories = testGoalCategoriesSizeThreeWithColor,
                useCategoryColorsEnabled = true,
            ),
            onSaveCurrentTaskPressed = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.padding_medium)),
            needsExactAlarmPermission = {false},
            navigateBack = {},
            onGoalSelected = {},
            currentTaskUiState = CurrentTaskUiState(
                selectedGoal = testScheduledGoalsWithCategoriesSizeFour[0],
                countdownReminders = setOf(1,5,10),
                countdownRemindersEnabled = true
            ),
            onCustomizeReminders = {},
            onDeleteReminder = {},
            onAddReminder = {},
            onEditReminder = {},
            onDismissReminderDialog = {},
            onSaveReminder = {},
            onReminderInputChanged = {},
            reminderEditorUiState = ReminderEditorUiState(),
            onFinishCustomizeReminders = {},
            onFiltersChanged = {}
        )
    }
}
