package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BadgeProgress
import com.example.data.SnowyMood
import com.example.ui.MagicTaskUiState
import com.example.ui.components.SnowyOwlCanvas
import com.example.ui.components.TaskIconBadge
import com.example.ui.theme.ButtercreamGold
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.RainbowSpectrum
import com.example.ui.theme.RainbowTeal
import com.example.ui.theme.SoftLilac
import com.example.ui.theme.StardustGold
import com.example.ui.theme.VividRainbowGradient

@Composable
fun BadgesScreen(
    uiState: MagicTaskUiState,
    onReplayWeeklyEvolution: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedBadge by remember { mutableStateOf<BadgeProgress?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top bar: Virtual Badges + clean Sign Out button
            item(span = { GridItemSpan(maxLineSpan) }, key = "badges_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.badges_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    IconButton(
                        onClick = onSignOutClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = stringResource(R.string.sign_out_cd),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Summary Card: Stardust + Rainbow Streak
            item(span = { GridItemSpan(maxLineSpan) }, key = "summary_card") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, Brush.horizontalGradient(RainbowSpectrum)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = StardustGold,
                                    modifier = Modifier.size(24.dp),
                                )
                                Text(
                                    text = uiState.totalStardust.toString(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = stringResource(R.string.badges_stardust_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = RainbowTeal,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = "${uiState.activeStreakDays}/7",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = stringResource(R.string.badges_rainbow_week_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Snowy's 12-Stage Weekly Growth Card
            item(span = { GridItemSpan(maxLineSpan) }, key = "weekly_growth_card") {
                val stage = uiState.snowyGrowthStage
                val ratio = if (uiState.weeklyTotalCount > 0) {
                    (uiState.weeklyCompletedCount.toFloat() / uiState.weeklyTotalCount.toFloat()).coerceIn(0f, 1f)
                } else {
                    0f
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    border = BorderStroke(
                        width = if (uiState.isWeekComplete) 1.8.dp else 1.dp,
                        color = if (uiState.isWeekComplete) StardustGold else MaterialTheme.colorScheme.outline,
                    ),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_growth_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SnowyOwlCanvas(
                            mood = if (uiState.isWeekComplete) SnowyMood.WEEKEND_PLAY else SnowyMood.FED,
                            growthStage = stage,
                            size = 76.dp,
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Stage ${stage.stageNumber}/12 · ${stage.displayName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(
                                    R.string.badges_weekly_progress,
                                    uiState.weeklyCompletedCount,
                                    uiState.weeklyTotalCount,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(SoftLilac),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio.coerceAtLeast(0.05f))
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(Brush.horizontalGradient(VividRainbowGradient)),
                                )
                            }
                            if (uiState.isWeekComplete) {
                                FilledTonalButton(
                                    onClick = onReplayWeeklyEvolution,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .testTag("replay_growth_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text(stringResource(R.string.replay_growth_button))
                                }
                            }
                        }
                    }
                }
            }

            // Virtual Badge Cards
            if (uiState.badges.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "badges_empty") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.badges_empty_state),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp),
                        )
                    }
                }
            } else {
                items(uiState.badges, key = { it.badgeName }) { badge ->
                    BadgeCard(
                        badge = badge,
                        onClick = { selectedBadge = badge },
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }, key = "badges_bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    selectedBadge?.let { badge ->
        AlertDialog(
            onDismissRequest = { selectedBadge = null },
            title = {
                Text(
                    text = badge.badgeName,
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TaskIconBadge(iconKey = badge.iconKey, size = 64.dp)
                    Text(
                        text = if (badge.timesEarned > 0) {
                            stringResource(
                                R.string.badge_detail_earned,
                                badge.timesEarned,
                                badge.taskTitle,
                                badge.totalStardust,
                            )
                        } else {
                            stringResource(R.string.badge_detail_locked, badge.taskTitle)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedBadge = null }) {
                    Text(stringResource(R.string.action_done))
                }
            },
        )
    }
}

@Composable
private fun BadgeCard(
    badge: BadgeProgress,
    onClick: () -> Unit,
) {
    val unlocked = badge.timesEarned > 0
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (unlocked) 0.98f else 0.72f),
        border = BorderStroke(
            width = if (unlocked) 1.5.dp else 1.dp,
            color = if (unlocked) StardustGold else MaterialTheme.colorScheme.outline,
        ),
        shadowElevation = if (unlocked) 2.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("badge_card_${badge.badgeName}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .alpha(if (unlocked) 1f else 0.58f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TaskIconBadge(iconKey = badge.iconKey, size = 54.dp)

            Text(
                text = badge.badgeName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = badge.taskTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (unlocked) ButtercreamGold else MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = if (unlocked) {
                        stringResource(R.string.badge_earned_count, badge.timesEarned)
                    } else {
                        stringResource(R.string.badge_not_earned_yet)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) DeepIndigoInk else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}
