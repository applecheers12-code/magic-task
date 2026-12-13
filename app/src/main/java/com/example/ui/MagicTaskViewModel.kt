package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BadgeProgress
import com.example.data.CareType
import com.example.data.DayStreakInfo
import com.example.data.MagicTaskItem
import com.example.data.MagicTaskRepository
import com.example.data.SnowyGrowthStage
import com.example.data.SnowyMood
import com.example.data.TaskCompletion
import com.example.data.TaskIconKey
import com.example.data.UserProfile
import com.example.util.MagicSoundEngine
import com.example.util.UkClockSnapshot
import com.example.util.UkClockUtil
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskFilter { ALL, DAILY, WEEKEND }

enum class PreviewOverride { NONE, FEEDING_9PM, BEDTIME_950PM }

sealed interface CelebrationEvent {
    val triggerId: Long

    data class TaskBadge(
        val badgeName: String,
        val subtitle: String,
        val stardustDelta: Int,
        val careType: CareType,
        override val triggerId: Long = System.currentTimeMillis(),
    ) : CelebrationEvent

    data class DailyDance(
        val growthStage: SnowyGrowthStage,
        override val triggerId: Long = System.currentTimeMillis(),
    ) : CelebrationEvent

    data class WeeklyEvolution(
        val totalWeeklyTasks: Int,
        override val triggerId: Long = System.currentTimeMillis(),
    ) : CelebrationEvent
}

data class MagicTaskUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val ukClock: UkClockSnapshot = UkClockUtil.nowSnapshot(),
    val selectedDayOfWeek: Int = UkClockUtil.nowSnapshot().isoDayOfWeek,
    val selectedDateKey: String = UkClockUtil.nowSnapshot().dateKey,
    val isViewingToday: Boolean = true,
    val allTasks: List<MagicTaskItem> = emptyList(),
    val selectedDayTasks: List<MagicTaskItem> = emptyList(),
    val completedTaskIdsForSelectedDay: Set<String> = emptySet(),
    val dailyTotalCount: Int = 0,
    val dailyCompletedCount: Int = 0,
    val weekendTotalCount: Int = 0,
    val weekendCompletedCount: Int = 0,
    val weeklyCompletedCount: Int = 0,
    val weeklyTotalCount: Int = 0,
    val snowyGrowthStage: SnowyGrowthStage = SnowyGrowthStage.STAGE_1_DREAMY_EGG,
    val isWeekComplete: Boolean = false,
    val snowyMood: SnowyMood = SnowyMood.HUNGRY,
    val snowyStatusLine: String? = "Keep feeding me.",
    val bedtimeMode: Boolean = false,
    val activeReminderBanner: String? = null,
    val soundEnabled: Boolean = true,
    val previewOverride: PreviewOverride = PreviewOverride.NONE,
    val totalStardust: Int = 0,
    val weekStreak: List<DayStreakInfo> = emptyList(),
    val activeStreakDays: Int = 0,
    val badges: List<BadgeProgress> = emptyList(),
    val manageFilter: TaskFilter = TaskFilter.ALL,
)

sealed interface StreamResult<out T> {
    data object Loading : StreamResult<Nothing>
    data class Success<T>(val data: T) : StreamResult<T>
    data class Error(val message: String) : StreamResult<Nothing>
}

class MagicTaskViewModel(
    private val uid: String,
    private val repository: MagicTaskRepository,
    private val soundEngine: MagicSoundEngine,
) : ViewModel() {

    private val selectedDayOffsetFlow = MutableStateFlow<Int?>(null) // null = follow today's UK day
    private val manageFilterFlow = MutableStateFlow(TaskFilter.ALL)
    private val previewOverrideFlow = MutableStateFlow(PreviewOverride.NONE)

    private val _celebrationQueue = MutableStateFlow<List<CelebrationEvent>>(emptyList())
    val activeCelebration: StateFlow<CelebrationEvent?> = _celebrationQueue
        .map { it.firstOrNull() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), null)

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    private val inFlightTaskKeys = mutableSetOf<String>()
    private var lastFeedingReminderDateKey: String? = null
    private var lastBedtimeReminderDateKey: String? = null

    private val ukClockFlow: StateFlow<UkClockSnapshot> = flow {
        while (true) {
            emit(UkClockUtil.nowSnapshot())
            delay(1_000L)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = UkClockUtil.nowSnapshot(),
    )

    private val profileStream: StateFlow<StreamResult<UserProfile?>> = repository.observeProfile(uid)
        .map<UserProfile?, StreamResult<UserProfile?>> { StreamResult.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(StreamResult.Error((firestoreError ?: error).localizedMessage ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), StreamResult.Loading)

    private val tasksStream: StateFlow<StreamResult<List<MagicTaskItem>>> = repository.observeTasks(uid)
        .map<List<MagicTaskItem>, StreamResult<List<MagicTaskItem>>> { StreamResult.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(StreamResult.Error((firestoreError ?: error).localizedMessage ?: "Failed to load tasks"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), StreamResult.Loading)

    private val completionsStream: StateFlow<StreamResult<List<TaskCompletion>>> = repository.observeCompletions(uid)
        .map<List<TaskCompletion>, StreamResult<List<TaskCompletion>>> { StreamResult.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(StreamResult.Error((firestoreError ?: error).localizedMessage ?: "Failed to load progress"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), StreamResult.Loading)

    private val uiControlsFlow = combine(
        ukClockFlow,
        selectedDayOffsetFlow,
        manageFilterFlow,
        previewOverrideFlow,
    ) { clock, selectedDay, filter, preview ->
        UiControls(clock, selectedDay, filter, preview)
    }

    val uiState: StateFlow<MagicTaskUiState> = combine(
        profileStream,
        tasksStream,
        completionsStream,
        uiControlsFlow,
    ) { profileRes, tasksRes, completionsRes, controls ->
        val isLoading = tasksRes is StreamResult.Loading || completionsRes is StreamResult.Loading
        val errorMsg = (tasksRes as? StreamResult.Error)?.message
            ?: (completionsRes as? StreamResult.Error)?.message
            ?: (profileRes as? StreamResult.Error)?.message

        val profile = (profileRes as? StreamResult.Success)?.data
        val tasks = (tasksRes as? StreamResult.Success)?.data.orEmpty()
        val completions = (completionsRes as? StreamResult.Success)?.data.orEmpty()
        val clock = controls.clock

        val selectedDow = controls.selectedDayOfWeek ?: clock.isoDayOfWeek
        val selectedSlot = clock.weekDays.firstOrNull { it.isoDayOfWeek == selectedDow }
            ?: clock.weekDays.firstOrNull { it.isToday }
        val selectedDateKey = selectedSlot?.dateKey ?: clock.dateKey
        val isViewingToday = selectedDateKey == clock.dateKey

        val selectedDayTasks = tasks.filter { selectedDow in it.activeDays }
        val completionsForSelectedDay = completions.filter { it.dateKey == selectedDateKey }
        val completedIdsSelected = completionsForSelectedDay.map { it.taskId }.toSet()

        val completionsForToday = completions.filter { it.dateKey == clock.dateKey }
        val todayCompletedCount = completionsForToday.size

        val dailyTasks = selectedDayTasks.filter { it.careTypeEnum() == CareType.FEED }
        val weekendTasks = selectedDayTasks.filter { it.careTypeEnum() != CareType.FEED }
        val dailyDone = dailyTasks.count { it.id in completedIdsSelected }
        val weekendDone = weekendTasks.count { it.id in completedIdsSelected }

        val effectiveBedtime = when (controls.previewOverride) {
            PreviewOverride.BEDTIME_950PM -> true
            PreviewOverride.FEEDING_9PM -> false
            PreviewOverride.NONE -> clock.isBedtime950Pm
        }
        val effectiveFeedingAlert = when (controls.previewOverride) {
            PreviewOverride.FEEDING_9PM -> true
            PreviewOverride.BEDTIME_950PM -> false
            PreviewOverride.NONE -> clock.isApproaching9Pm && todayCompletedCount == 0
        }

        val isSelectedDayComplete = selectedDayTasks.isNotEmpty() &&
            selectedDayTasks.all { it.id in completedIdsSelected }

        val snowyMood = when {
            effectiveBedtime && selectedDayTasks.isNotEmpty() && !isSelectedDayComplete -> SnowyMood.SAD_BEDTIME
            effectiveBedtime -> SnowyMood.SLEEPY
            isSelectedDayComplete -> SnowyMood.DANCING
            effectiveFeedingAlert -> SnowyMood.FEEDING_REMINDER
            dailyTasks.isNotEmpty() && dailyDone >= dailyTasks.size -> SnowyMood.FED
            else -> SnowyMood.HUNGRY
        }

        val snowyStatusLine: String? = when (snowyMood) {
            SnowyMood.DANCING -> null
            SnowyMood.SLEEPY -> null
            SnowyMood.SAD_BEDTIME -> "Keep going tomorrow"
            SnowyMood.FEEDING_REMINDER,
            SnowyMood.HUNGRY,
            SnowyMood.FED,
            SnowyMood.WEEKEND_PLAY -> if (selectedDayTasks.isEmpty()) {
                "Add a task to care for Snowy!"
            } else {
                "Keep feeding me."
            }
        }

        val reminderBanner = when {
            effectiveBedtime -> "Soft Lullaby Chime · Quiet Bedtime Mode (Voice Off)"
            effectiveFeedingAlert -> "Almost 9:00 PM UK — Your owl needs feeding!"
            else -> null
        }

        val totalStardust = completions.sumOf { it.stardustEarned }

        val completionsByDate = completions.groupBy { it.dateKey }
        val weekStreak = clock.weekDays.map { slot ->
            val scheduled = tasks.count { slot.isoDayOfWeek in it.activeDays }
            val done = completionsByDate[slot.dateKey]?.size ?: 0
            DayStreakInfo(
                dayOfWeek = slot.isoDayOfWeek,
                shortLetter = slot.shortLetter,
                dayName = slot.dayName,
                dateKey = slot.dateKey,
                isToday = slot.isToday,
                completedCount = done,
                scheduledCount = scheduled,
            )
        }
        val activeStreakDays = weekStreak.count { it.hasProgress }
        val weeklyCompletedCount = weekStreak.sumOf { it.completedCount }
        val weeklyTotalCount = weekStreak.sumOf { it.scheduledCount }
        val snowyGrowthStage = SnowyGrowthStage.fromWeeklyProgress(weeklyCompletedCount, weeklyTotalCount)
        val isWeekComplete = weeklyTotalCount > 0 && weeklyCompletedCount >= weeklyTotalCount

        // Build virtual badge catalog combining defined tasks + any historical completions
        val completionsByBadge = completions.groupBy { it.badgeName }
        val knownBadges = linkedMapOf<String, BadgeProgress>()
        tasks.forEach { task ->
            val earnedList = completionsByBadge[task.badgeName].orEmpty()
            knownBadges[task.badgeName] = BadgeProgress(
                badgeName = task.badgeName,
                taskTitle = task.title,
                iconKey = task.iconKeyEnum(),
                careType = task.careTypeEnum(),
                timesEarned = earnedList.size,
                totalStardust = earnedList.sumOf { it.stardustEarned },
            )
        }
        completionsByBadge.forEach { (badgeName, list) ->
            if (badgeName !in knownBadges && list.isNotEmpty()) {
                val sample = list.first()
                knownBadges[badgeName] = BadgeProgress(
                    badgeName = badgeName,
                    taskTitle = sample.taskTitle,
                    iconKey = TaskIconKey.fromRaw(sample.iconKey),
                    careType = CareType.fromRaw(sample.careType),
                    timesEarned = list.size,
                    totalStardust = list.sumOf { it.stardustEarned },
                )
            }
        }

        val soundEnabled = profile?.soundEnabled ?: true

        // Automatic live UK clock sound triggers (once per UK day)
        if (!isLoading && soundEnabled && controls.previewOverride == PreviewOverride.NONE) {
            if (clock.isBedtime950Pm && lastBedtimeReminderDateKey != clock.dateKey) {
                lastBedtimeReminderDateKey = clock.dateKey
                soundEngine.playBedtimeLullaby()
            } else if (clock.isApproaching9Pm && todayCompletedCount == 0 && lastFeedingReminderDateKey != clock.dateKey) {
                lastFeedingReminderDateKey = clock.dateKey
                soundEngine.playFeedingReminder()
            }
        }

        MagicTaskUiState(
            isLoading = isLoading,
            errorMessage = errorMsg,
            ukClock = clock,
            selectedDayOfWeek = selectedDow,
            selectedDateKey = selectedDateKey,
            isViewingToday = isViewingToday,
            allTasks = tasks,
            selectedDayTasks = selectedDayTasks,
            completedTaskIdsForSelectedDay = completedIdsSelected,
            dailyTotalCount = dailyTasks.size,
            dailyCompletedCount = dailyDone,
            weekendTotalCount = weekendTasks.size,
            weekendCompletedCount = weekendDone,
            weeklyCompletedCount = weeklyCompletedCount,
            weeklyTotalCount = weeklyTotalCount,
            snowyGrowthStage = snowyGrowthStage,
            isWeekComplete = isWeekComplete,
            snowyMood = snowyMood,
            snowyStatusLine = snowyStatusLine,
            bedtimeMode = effectiveBedtime,
            activeReminderBanner = reminderBanner,
            soundEnabled = soundEnabled,
            previewOverride = controls.previewOverride,
            totalStardust = totalStardust,
            weekStreak = weekStreak,
            activeStreakDays = activeStreakDays,
            badges = knownBadges.values.toList(),
            manageFilter = controls.filter,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MagicTaskUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultTasksSeeded().onFailure { err ->
                _snackbarMessages.tryEmit(err.localizedMessage ?: "Could not load default tasks.")
            }
        }
    }

    fun selectDay(isoDayOfWeek: Int) {
        val todayDow = ukClockFlow.value.isoDayOfWeek
        selectedDayOffsetFlow.value = if (isoDayOfWeek == todayDow) null else isoDayOfWeek
    }

    fun setManageFilter(filter: TaskFilter) {
        manageFilterFlow.value = filter
    }

    fun toggleSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEnabled(enabled).onFailure {
                _snackbarMessages.tryEmit("Could not update sound setting.")
            }
        }
    }

    fun triggerFeedingPreview() {
        previewOverrideFlow.value = PreviewOverride.FEEDING_9PM
        soundEngine.playFeedingReminder()
    }

    fun triggerBedtimePreview() {
        previewOverrideFlow.value = PreviewOverride.BEDTIME_950PM
        soundEngine.playBedtimeLullaby()
    }

    fun clearPreviewOverride() {
        previewOverrideFlow.value = PreviewOverride.NONE
    }

    fun playDanceMelody() {
        if (uiState.value.soundEnabled) {
            soundEngine.playDanceMelody()
        }
    }

    fun replayWeeklyEvolution() {
        enqueueCelebrations(
            listOf(
                CelebrationEvent.WeeklyEvolution(
                    totalWeeklyTasks = uiState.value.weeklyTotalCount,
                )
            )
        )
    }

    fun dismissCurrentCelebration() {
        val currentQueue = _celebrationQueue.value
        if (currentQueue.isEmpty()) return
        val remaining = currentQueue.drop(1)
        _celebrationQueue.value = remaining
        remaining.firstOrNull()?.let { nextEvent ->
            playSoundForCelebration(nextEvent)
        }
    }

    private fun enqueueCelebrations(events: List<CelebrationEvent>) {
        if (events.isEmpty()) return
        val wasEmpty = _celebrationQueue.value.isEmpty()
        _celebrationQueue.value = _celebrationQueue.value + events
        if (wasEmpty) {
            playSoundForCelebration(events.first())
        }
    }

    private fun playSoundForCelebration(event: CelebrationEvent) {
        if (!uiState.value.soundEnabled) return
        when (event) {
            is CelebrationEvent.TaskBadge -> soundEngine.playSparkleChime()
            is CelebrationEvent.DailyDance -> soundEngine.playDanceMelody()
            is CelebrationEvent.WeeklyEvolution -> soundEngine.playWeeklyEvolutionFanfare()
        }
    }

    /**
     * Marks an unchecked task as complete.
     * Once ticked complete, tasks cannot be unticked to re-feed Snowy for the same day.
     */
    fun toggleTaskCompletion(task: MagicTaskItem) {
        val state = uiState.value
        val alreadyDone = task.id in state.completedTaskIdsForSelectedDay
        if (alreadyDone) return

        val flightKey = "${state.selectedDateKey}_${task.id}"
        if (!inFlightTaskKeys.add(flightKey)) return

        viewModelScope.launch {
            try {
                repository.toggleCompletion(task, state.selectedDateKey, currentlyCompleted = false)
                    .onSuccess { isNowComplete ->
                        if (isNowComplete) {
                            val now = System.currentTimeMillis()
                            val eventsToQueue = mutableListOf<CelebrationEvent>()

                            // 1. Always show the task's Badge Earned Cartoon Pop-Up first
                            val careType = task.careTypeEnum()
                            val careMsg = when (careType) {
                                CareType.FEED -> "Snowy is munching the yummy star-berry!"
                                CareType.VITAMINS -> "Snowy is eating glowing heart vitamins!"
                                CareType.PLAYTIME -> "Snowy loves bouncing & playing!"
                            }
                            eventsToQueue.add(
                                CelebrationEvent.TaskBadge(
                                    badgeName = task.badgeName,
                                    subtitle = careMsg,
                                    stardustDelta = task.stardustReward,
                                    careType = careType,
                                    triggerId = now,
                                )
                            )

                            val isInCurrentWeek = state.weekStreak.any { it.dateKey == state.selectedDateKey }
                            val projectedWeeklyDone = if (isInCurrentWeek) {
                                state.weeklyCompletedCount + 1
                            } else {
                                state.weeklyCompletedCount
                            }
                            val projectedStage = SnowyGrowthStage.fromWeeklyProgress(
                                completed = projectedWeeklyDone,
                                total = state.weeklyTotalCount,
                            )

                            // 2. If this was the final task for the day, queue the Daily Victory Dance next!
                            val remainingUnfinishedForDay = state.selectedDayTasks.count {
                                it.id != task.id && it.id !in state.completedTaskIdsForSelectedDay
                            }
                            if (state.selectedDayTasks.isNotEmpty() && remainingUnfinishedForDay == 0) {
                                eventsToQueue.add(
                                    CelebrationEvent.DailyDance(
                                        growthStage = projectedStage,
                                        triggerId = now + 1L,
                                    )
                                )
                            }

                            // 3. If this also finishes 100% of the entire UK week, queue the 12-stage Evolution!
                            val justFinishedEntireWeek = isInCurrentWeek &&
                                !state.isWeekComplete &&
                                state.weeklyTotalCount > 0 &&
                                projectedWeeklyDone >= state.weeklyTotalCount
                            if (justFinishedEntireWeek) {
                                eventsToQueue.add(
                                    CelebrationEvent.WeeklyEvolution(
                                        totalWeeklyTasks = state.weeklyTotalCount,
                                        triggerId = now + 2L,
                                    )
                                )
                            }

                            enqueueCelebrations(eventsToQueue)
                        }
                    }
                    .onFailure { err ->
                        _snackbarMessages.tryEmit(err.localizedMessage ?: "Couldn't save progress.")
                    }
            } finally {
                inFlightTaskKeys.remove(flightKey)
            }
        }
    }

    fun saveTask(
        editingTaskId: String?,
        title: String,
        badgeName: String,
        careType: CareType,
        iconKey: TaskIconKey,
        stardustReward: Int,
        activeDays: List<Int>,
        onSaved: () -> Unit,
    ) {
        viewModelScope.launch {
            val result = if (editingTaskId == null) {
                val nextOrder = (uiState.value.allTasks.maxOfOrNull { it.sortOrder } ?: -1) + 1
                repository.addTask(
                    title = title,
                    badgeName = badgeName,
                    careType = careType,
                    iconKey = iconKey,
                    stardustReward = stardustReward,
                    activeDays = activeDays,
                    sortOrder = nextOrder,
                )
            } else {
                repository.updateTask(
                    taskId = editingTaskId,
                    title = title,
                    badgeName = badgeName,
                    careType = careType,
                    iconKey = iconKey,
                    stardustReward = stardustReward,
                    activeDays = activeDays,
                )
            }
            result
                .onSuccess {
                    onSaved()
                    _snackbarMessages.tryEmit(if (editingTaskId == null) "Task added!" else "Task updated!")
                }
                .onFailure { err ->
                    _snackbarMessages.tryEmit(err.localizedMessage ?: "Could not save task.")
                }
        }
    }

    fun deleteTask(task: MagicTaskItem) {
        viewModelScope.launch {
            repository.deleteTask(task.id)
                .onSuccess {
                    _snackbarMessages.tryEmit("Removed ${task.title}")
                }
                .onFailure { err ->
                    _snackbarMessages.tryEmit(err.localizedMessage ?: "Could not delete task.")
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }

    private data class UiControls(
        val clock: UkClockSnapshot,
        val selectedDayOfWeek: Int?,
        val filter: TaskFilter,
        val previewOverride: PreviewOverride,
    )

    class Factory(
        private val context: Context,
        private val uid: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appCtx = context.applicationContext
            return MagicTaskViewModel(
                uid = uid,
                repository = MagicTaskRepository(appCtx),
                soundEngine = MagicSoundEngine(appCtx),
            ) as T
        }
    }
}
