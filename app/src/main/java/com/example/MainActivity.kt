package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth.signOutFromGoogle
import com.example.ui.CelebrationBanner
import com.example.ui.MagicTaskViewModel
import com.example.ui.components.StardustBurstOverlay
import com.example.ui.components.StardustSkyBackground
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BadgesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.TasksManageScreen
import com.example.ui.theme.ButtercreamGold
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.MagicTaskTheme
import com.example.ui.theme.StardustGold
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay

enum class MagicTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("home", R.string.tab_home, Icons.Rounded.Home, Icons.Outlined.Home),
    TASKS("tasks", R.string.tab_tasks, Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle),
    BADGES("badges", R.string.tab_badges, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MagicTaskRoot()
        }
    }
}

@Composable
fun MagicTaskRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        MagicTaskTheme(bedtimeMode = false) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            )
        }
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            MagicTaskSignedInShell(uid = uid)
        }
    }
}

@Composable
private fun MagicTaskSignedInShell(uid: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MagicTaskViewModel = viewModel(
        key = uid,
        factory = MagicTaskViewModel.Factory(context, uid),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MagicTab.HOME) }
    var activeCelebration by remember { mutableStateOf<CelebrationBanner?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.celebrationEvents.collect { banner ->
            activeCelebration = banner
        }
    }

    LaunchedEffect(activeCelebration?.triggerId) {
        if (activeCelebration != null) {
            delay(2_200L)
            activeCelebration = null
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Return to Home when pressing system Back from secondary tabs
    BackHandler(enabled = currentTab != MagicTab.HOME) {
        currentTab = MagicTab.HOME
    }

    MagicTaskTheme(bedtimeMode = uiState.bedtimeMode) {
        StardustSkyBackground(bedtimeMode = uiState.bedtimeMode) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            MagicTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useNavigationRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    tonalElevation = 0.dp,
                                ) {
                                    MagicTab.entries.forEach { tab ->
                                        val selected = tab == currentTab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = stringResource(tab.labelRes),
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = stringResource(tab.labelRes),
                                                    style = MaterialTheme.typography.labelMedium,
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                        )
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            when (currentTab) {
                                MagicTab.HOME -> HomeScreen(
                                    uiState = uiState,
                                    onToggleTask = viewModel::toggleTaskCompletion,
                                    onSelectDay = viewModel::selectDay,
                                    onToggleSound = viewModel::toggleSoundEnabled,
                                    onPreviewFeeding = viewModel::triggerFeedingPreview,
                                    onPreviewBedtime = viewModel::triggerBedtimePreview,
                                    onClearPreview = viewModel::clearPreviewOverride,
                                )
                                MagicTab.TASKS -> TasksManageScreen(
                                    uiState = uiState,
                                    onSelectFilter = viewModel::setManageFilter,
                                    onSaveTask = viewModel::saveTask,
                                    onDeleteTask = viewModel::deleteTask,
                                )
                                MagicTab.BADGES -> BadgesScreen(
                                    uiState = uiState,
                                    onSignOutClick = {
                                        signOutFromGoogle(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }

                // Joyful Stardust Burst & Floating Virtual Badge Toast Overlay
                StardustBurstOverlay(triggerId = activeCelebration?.triggerId)

                AnimatedVisibility(
                    visible = activeCelebration != null,
                    enter = fadeIn() + slideInVertically { -it },
                    exit = fadeOut() + slideOutVertically { -it },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 12.dp, start = 20.dp, end = 20.dp),
                ) {
                    activeCelebration?.let { banner ->
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = ButtercreamGold,
                            border = BorderStroke(1.5.dp, StardustGold),
                            shadowElevation = 6.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = StardustGold,
                                    modifier = Modifier.size(22.dp),
                                )
                                Column {
                                    Text(
                                        text = "${banner.title} (+${banner.stardustDelta})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepIndigoInk,
                                    )
                                    Text(
                                        text = banner.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DeepIndigoInk,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
