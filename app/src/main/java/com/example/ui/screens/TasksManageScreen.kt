package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CareType
import com.example.data.DefaultPresetTasks
import com.example.data.MagicTaskItem
import com.example.data.TaskIconKey
import com.example.ui.MagicTaskUiState
import com.example.ui.TaskFilter
import com.example.ui.components.TaskIconBadge
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.EnchantedViolet
import com.example.ui.theme.SoftLilac
import com.example.ui.theme.VividRainbowGradient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksManageScreen(
    uiState: MagicTaskUiState,
    onSelectFilter: (TaskFilter) -> Unit,
    onSaveTask: (
        editingTaskId: String?,
        title: String,
        badgeName: String,
        careType: CareType,
        iconKey: TaskIconKey,
        stardustReward: Int,
        activeDays: List<Int>,
        onSaved: () -> Unit,
    ) -> Unit,
    onDeleteTask: (MagicTaskItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<MagicTaskItem?>(null) }
    var pendingDeleteTask by remember { mutableStateOf<MagicTaskItem?>(null) }

    val filteredTasks = remember(uiState.allTasks, uiState.manageFilter) {
        when (uiState.manageFilter) {
            TaskFilter.ALL -> uiState.allTasks
            TaskFilter.DAILY -> uiState.allTasks.filter { !it.isWeekendOnly() }
            TaskFilter.WEEKEND -> uiState.allTasks.filter { it.isWeekendOnly() }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Clean Top Header: Manage Tasks + Add button
            item(key = "manage_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.manage_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Button(
                        onClick = {
                            editingTask = null
                            showEditorSheet = true
                        },
                        shape = RoundedCornerShape(24.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_task_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.manage_add_button),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // 2. Three Simple Filter Pills: All, Daily, Weekend
            item(key = "filter_pills") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilterPill(
                        label = stringResource(R.string.filter_all),
                        selected = uiState.manageFilter == TaskFilter.ALL,
                        onClick = { onSelectFilter(TaskFilter.ALL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("filter_all_pill"),
                    )
                    FilterPill(
                        label = stringResource(R.string.filter_daily),
                        selected = uiState.manageFilter == TaskFilter.DAILY,
                        onClick = { onSelectFilter(TaskFilter.DAILY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("filter_daily_pill"),
                    )
                    FilterPill(
                        label = stringResource(R.string.filter_weekend),
                        selected = uiState.manageFilter == TaskFilter.WEEKEND,
                        onClick = { onSelectFilter(TaskFilter.WEEKEND) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("filter_weekend_pill"),
                    )
                }
            }

            // 3. Airy List of Editable Task Cards
            if (filteredTasks.isEmpty()) {
                item(key = "empty_manage") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.manage_empty_state),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp),
                        )
                    }
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    ManageTaskRow(
                        task = task,
                        onEdit = {
                            editingTask = task
                            showEditorSheet = true
                        },
                        onDelete = { pendingDeleteTask = task },
                    )
                }
            }

            item(key = "manage_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showEditorSheet) {
        TaskEditorBottomSheet(
            initialTask = editingTask,
            onDismiss = { showEditorSheet = false },
            onSave = { title, badgeName, careType, iconKey, reward, days ->
                onSaveTask(
                    editingTask?.id,
                    title,
                    badgeName,
                    careType,
                    iconKey,
                    reward,
                    days,
                ) {
                    showEditorSheet = false
                }
            },
        )
    }

    pendingDeleteTask?.let { taskToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeleteTask = null },
            title = {
                Text(
                    text = stringResource(R.string.delete_task_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.delete_task_message, taskToDelete.title),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTask(taskToDelete)
                        pendingDeleteTask = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.testTag("confirm_delete_task_button"),
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTask = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(shape)
            .then(
                if (selected) {
                    Modifier.background(Brush.horizontalGradient(VividRainbowGradient))
                } else {
                    Modifier
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                        .border(1.dp, MaterialTheme.colorScheme.outline, shape)
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ManageTaskRow(
    task: MagicTaskItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 1.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("manage_task_row_${task.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TaskIconBadge(
                iconKey = task.iconKeyEnum(),
                size = 44.dp,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SoftLilac,
                ) {
                    Text(
                        text = task.scheduleLabel(),
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepIndigoInk,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("edit_task_button_${task.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.edit_task_cd, task.title),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_task_button_${task.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.delete_task_cd, task.title),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditorBottomSheet(
    initialTask: MagicTaskItem?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        badgeName: String,
        careType: CareType,
        iconKey: TaskIconKey,
        stardustReward: Int,
        activeDays: List<Int>,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(initialTask) { mutableStateOf(initialTask?.title.orEmpty()) }
    var badgeName by remember(initialTask) { mutableStateOf(initialTask?.badgeName.orEmpty()) }
    var selectedIcon by remember(initialTask) {
        mutableStateOf(initialTask?.iconKeyEnum() ?: TaskIconKey.STAR)
    }
    var selectedDays by remember(initialTask) {
        mutableStateOf(initialTask?.activeDays?.toSet() ?: DefaultPresetTasks.allDays.toSet())
    }
    var selectedCareType by remember(initialTask) {
        mutableStateOf(initialTask?.careTypeEnum() ?: CareType.FEED)
    }
    var stardustReward by remember(initialTask) {
        mutableIntStateOf(initialTask?.stardustReward ?: 20)
    }
    var showError by remember { mutableStateOf(false) }

    val dayLetters = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = if (initialTask == null) {
                    stringResource(R.string.editor_add_title)
                } else {
                    stringResource(R.string.editor_edit_title)
                },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    if (it.length <= 60) {
                        title = it
                        showError = false
                    }
                },
                label = { Text(stringResource(R.string.editor_task_name_label)) },
                singleLine = true,
                isError = showError && title.isBlank(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_name_input"),
            )

            OutlinedTextField(
                value = badgeName,
                onValueChange = { if (it.length <= 40) badgeName = it },
                label = { Text(stringResource(R.string.editor_badge_name_label)) },
                placeholder = { Text(stringResource(R.string.editor_badge_name_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("badge_name_input"),
            )

            // Icon selector
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(TaskIconKey.entries) { iconKey ->
                    val isSelected = iconKey == selectedIcon
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.5.dp, EnchantedViolet, CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { selectedIcon = iconKey },
                        contentAlignment = Alignment.Center,
                    ) {
                        TaskIconBadge(iconKey = iconKey, size = 40.dp)
                    }
                }
            }

            // Snowy Care Type (Feed Daily / Playtime / Vitamins)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                CareType.entries.forEach { care ->
                    val isSelected = care == selectedCareType
                    Surface(
                        onClick = {
                            selectedCareType = care
                            if (initialTask == null) {
                                selectedDays = if (care == CareType.FEED) {
                                    DefaultPresetTasks.allDays.toSet()
                                } else {
                                    DefaultPresetTasks.weekendDays.toSet()
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = care.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Day-of-week selector (M T W T F S S) + Quick Daily / Sat & Sun toggle
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.editor_days_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(
                            onClick = {
                                selectedDays = DefaultPresetTasks.allDays.toSet()
                                selectedCareType = CareType.FEED
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        ) {
                            Text(stringResource(R.string.filter_daily))
                        }
                        TextButton(
                            onClick = {
                                selectedDays = DefaultPresetTasks.weekendDays.toSet()
                                if (selectedCareType == CareType.FEED) {
                                    selectedCareType = CareType.VITAMINS
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        ) {
                            Text(stringResource(R.string.schedule_sat_sun))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    dayLetters.forEach { (dayNum, letter) ->
                        val active = dayNum in selectedDays
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) EnchantedViolet else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable {
                                    val next = selectedDays.toMutableSet()
                                    if (active && next.size > 1) {
                                        next.remove(dayNum)
                                    } else {
                                        next.add(dayNum)
                                    }
                                    selectedDays = next
                                }
                                .semantics { contentDescription = "Day $letter" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Stardust Reward Picker (15, 20, 25, 30)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.editor_stardust_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.weight(1f))
                listOf(15, 20, 25, 30).forEach { pts ->
                    val chosen = stardustReward == pts
                    Surface(
                        onClick = { stardustReward = pts },
                        shape = CircleShape,
                        color = if (chosen) EnchantedViolet else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = pts.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (chosen) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Save Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.horizontalGradient(VividRainbowGradient))
                    .clickable {
                        if (title.trim().isEmpty()) {
                            showError = true
                        } else {
                            onSave(
                                title.trim(),
                                badgeName.trim(),
                                selectedCareType,
                                selectedIcon,
                                stardustReward,
                                selectedDays.sorted(),
                            )
                        }
                    }
                    .testTag("save_task_button"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
            }
        }
    }
}
