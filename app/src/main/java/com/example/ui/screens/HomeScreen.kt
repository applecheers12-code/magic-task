package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.CareType
import com.example.data.DayStreakInfo
import com.example.data.MagicTaskItem
import com.example.data.SnowyMood
import com.example.ui.MagicTaskUiState
import com.example.ui.PreviewOverride
import com.example.ui.components.SnowyOwlCanvas
import com.example.ui.theme.ButtercreamGold
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.EnchantedViolet
import com.example.ui.theme.RainbowSpectrum
import com.example.ui.theme.RainbowTeal
import com.example.ui.theme.SoftLilac
import com.example.ui.theme.StardustGold

@Composable
fun HomeScreen(
    uiState: MagicTaskUiState,
    onToggleTask: (MagicTaskItem) -> Unit,
    onSelectDay: (Int) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onPlayDanceMelody: () -> Unit,
    onPreviewFeeding: () -> Unit,
    onPreviewBedtime: () -> Unit,
    onClearPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showClockDialog by remember { mutableStateOf(false) }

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
            // 1. Clean Top Bar: Magic Task + UK Clock Pill + Stardust Pill
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Tappable Live UK Clock Pill
                        Surface(
                            onClick = { showClockDialog = true },
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("uk_clock_pill"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = if (uiState.bedtimeMode) Icons.Rounded.Bedtime else Icons.Rounded.Schedule,
                                    contentDescription = stringResource(R.string.uk_clock_cd),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = uiState.ukClock.formattedTime,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        // Golden Stardust Counter Pill
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = ButtercreamGold,
                            border = BorderStroke(1.dp, StardustGold.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("stardust_counter_pill"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = stringResource(R.string.stardust_cd),
                                    tint = StardustGold,
                                    modifier = Modifier.size(17.dp),
                                )
                                Text(
                                    text = uiState.totalStardust.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepIndigoInk,
                                )
                            }
                        }
                    }
                }
            }

            // 2. Hero Centerpiece: Snowy the Fairy Owl + Live Status Pill + Rainbow Streak Bar
            item(key = "snowy_hero") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SnowyOwlCanvas(
                        mood = uiState.snowyMood,
                        growthStage = uiState.snowyGrowthStage,
                        size = 180.dp,
                        onTapSnowy = if (uiState.snowyMood == SnowyMood.DANCING) onPlayDanceMelody else null,
                    )

                    if (uiState.snowyStatusLine != null) {
                        Spacer(modifier = Modifier.height(6.dp))

                        // Glowing Nurturing Status Pill (hidden once all tasks are completed!)
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            shadowElevation = 2.dp,
                            border = BorderStroke(
                                1.2.dp,
                                Brush.horizontalGradient(RainbowSpectrum),
                            ),
                            modifier = Modifier.testTag("snowy_status_pill"),
                        ) {
                            Text(
                                text = uiState.snowyStatusLine,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Clean 12-Stage Weekly Growth Badge Pill
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier.testTag("snowy_stage_pill"),
                    ) {
                        Text(
                            text = "Stage ${uiState.snowyGrowthStage.stageNumber}/12 · ${uiState.snowyGrowthStage.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Compact 7-day Rainbow Streak Bar (M T W T F S S)
                    RainbowWeekStrip(
                        weekStreak = uiState.weekStreak,
                        selectedDayOfWeek = uiState.selectedDayOfWeek,
                        onSelectDay = onSelectDay,
                    )
                }
            }

            // 3. Gentle 9:00 PM Feeding or 9:50 PM Good-Night Banner (only shown when active)
            if (uiState.activeReminderBanner != null) {
                item(key = "reminder_banner") {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (uiState.bedtimeMode) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                ButtercreamGold
                            },
                            border = BorderStroke(
                                1.dp,
                                if (uiState.bedtimeMode) MaterialTheme.colorScheme.outline else StardustGold,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = if (uiState.bedtimeMode) Icons.Rounded.MusicNote else Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (uiState.bedtimeMode) MaterialTheme.colorScheme.secondary else StardustGold,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = uiState.activeReminderBanner,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (uiState.bedtimeMode) MaterialTheme.colorScheme.onPrimaryContainer else DeepIndigoInk,
                                    modifier = Modifier.weight(1f),
                                )
                                if (uiState.previewOverride != PreviewOverride.NONE) {
                                    TextButton(onClick = onClearPreview) {
                                        Text(stringResource(R.string.clock_live_button))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Loading / Error / Clean Today's Task Cards
            if (uiState.isLoading) {
                item(key = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else if (uiState.errorMessage != null) {
                item(key = "error") {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else if (uiState.selectedDayTasks.isEmpty()) {
                item(key = "empty") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.home_empty_tasks),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp),
                        )
                    }
                }
            } else {
                items(uiState.selectedDayTasks, key = { it.id }) { task ->
                    val isDone = task.id in uiState.completedTaskIdsForSelectedDay
                    SimpleMagicTaskCard(
                        task = task,
                        isCompleted = isDone,
                        bedtimeMode = uiState.bedtimeMode,
                        onToggle = { onToggleTask(task) },
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showClockDialog) {
        UkClockReminderDialog(
            formattedUkTime = uiState.ukClock.formattedTime,
            soundEnabled = uiState.soundEnabled,
            previewOverride = uiState.previewOverride,
            onToggleSound = onToggleSound,
            onPreviewFeeding = {
                onPreviewFeeding()
                showClockDialog = false
            },
            onPreviewBedtime = {
                onPreviewBedtime()
                showClockDialog = false
            },
            onResetLive = {
                onClearPreview()
                showClockDialog = false
            },
            onDismiss = { showClockDialog = false },
        )
    }
}

@Composable
private fun RainbowWeekStrip(
    weekStreak: List<DayStreakInfo>,
    selectedDayOfWeek: Int,
    onSelectDay: (Int) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        weekStreak.forEachIndexed { index, day ->
            val rainbowColor = RainbowSpectrum[index % RainbowSpectrum.size]
            val isSelected = day.dayOfWeek == selectedDayOfWeek
            val pillColor = if (day.hasProgress || isSelected) {
                rainbowColor
            } else {
                rainbowColor.copy(alpha = 0.35f)
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(pillColor)
                    .then(
                        if (isSelected) {
                            Modifier.border(2.5.dp, EnchantedViolet, CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onSelectDay(day.dayOfWeek) }
                    .semantics {
                        contentDescription = "${day.dayName}, ${day.completedCount} of ${day.scheduledCount} completed"
                    }
                    .testTag("day_pill_${day.dayOfWeek}"),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = day.shortLetter,
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepIndigoInk,
                    )
                    if (day.isFullyComplete) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(EnchantedViolet),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleMagicTaskCard(
    task: MagicTaskItem,
    isCompleted: Boolean,
    bedtimeMode: Boolean,
    onToggle: () -> Unit,
) {
    val checkScale by animateFloatAsState(
        targetValue = if (isCompleted) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "check_scale",
    )

    val borderColor by animateColorAsState(
        targetValue = if (isCompleted) RainbowTeal else MaterialTheme.colorScheme.outline,
        label = "card_border",
    )

    val careType = task.careTypeEnum()

    Surface(
        onClick = { if (!isCompleted) onToggle() },
        enabled = !isCompleted,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (bedtimeMode) 0.92f else 0.98f),
        border = BorderStroke(1.5.dp, borderColor),
        shadowElevation = if (isCompleted) 1.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_task_card_${task.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Large kid-friendly check circle (48dp touch area)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .scale(checkScale)
                    .clip(CircleShape)
                    .background(if (isCompleted) RainbowTeal else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (isCompleted) RainbowTeal else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.task_done_cd),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isCompleted) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            // Clean minimal care hint only for Weekend Playtime / Heart Vitamins
            if (careType != CareType.FEED) {
                val pillBg = if (careType == CareType.PLAYTIME) SoftLilac else Color(0xFFFFE4EC)
                val pillIcon = if (careType == CareType.PLAYTIME) Icons.Rounded.MusicNote else Icons.Rounded.Favorite
                val pillIconTint = if (careType == CareType.PLAYTIME) EnchantedViolet else Color(0xFFF43F5E)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = pillBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = pillIcon,
                            contentDescription = null,
                            tint = pillIconTint,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = careType.shortHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepIndigoInk,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UkClockReminderDialog(
    formattedUkTime: String,
    soundEnabled: Boolean,
    previewOverride: PreviewOverride,
    onToggleSound: (Boolean) -> Unit,
    onPreviewFeeding: () -> Unit,
    onPreviewBedtime: () -> Unit,
    onResetLive: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Snowy's UK Clock · $formattedUkTime",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.clock_dialog_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(R.string.clock_voice_reminders),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = onToggleSound,
                        modifier = Modifier.testTag("sound_toggle_switch"),
                    )
                }

                FilledTonalButton(
                    onClick = onPreviewFeeding,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preview_9pm_button"),
                ) {
                    Text(stringResource(R.string.clock_preview_9pm))
                }

                FilledTonalButton(
                    onClick = onPreviewBedtime,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preview_950pm_button"),
                ) {
                    Text(stringResource(R.string.clock_preview_950pm))
                }

                if (previewOverride != PreviewOverride.NONE) {
                    TextButton(
                        onClick = onResetLive,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.clock_return_live))
                    }
                }

                Text(
                    text = "Magic Task v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_done))
            }
        },
    )
}
