package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.FitPulseViewModel
import com.example.ui.MainTab
import com.example.ui.screens.FullScreenWorkoutTimer
import com.example.ui.screens.OnboardingAuthScreen
import com.example.ui.screens.ProgressTrackerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TimerTabScreen
import com.example.ui.screens.WorkoutsHomeScreen
import com.example.ui.theme.CoralDark
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.FitPulseTheme
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceWhite

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitPulseTheme {
                FitPulseApp()
            }
        }
    }
}

@Composable
fun FitPulseApp(viewModel: FitPulseViewModel = viewModel()) {
    val uiState by viewModel.mainState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val showAuthModal by viewModel.showAuthModalFromSettings.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val firebaseUser by viewModel.firebaseUser.collectAsStateWithLifecycle()
    val cloudSyncError by viewModel.cloudSyncError.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(cloudSyncError) {
        cloudSyncError?.let {
            snackbarHostState.showSnackbar("Cloud sync warning: $it")
            viewModel.clearCloudSyncError()
        }
    }

    if (!uiState.isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Slate50),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = CoralPrimary)
        }
        return
    }

    // 1. First Launch Onboarding / Auth / Safety Flow OR Settings Auth Modal
    if (!uiState.prefs.isOnboarded || showAuthModal) {
        OnboardingAuthScreen(
            prefs = uiState.prefs,
            isModalFromSettings = showAuthModal && uiState.prefs.isOnboarded,
            isFirebaseSignedIn = firebaseUser != null,
            firebaseUserEmail = firebaseUser?.email,
            onGoogleSignInSuccess = viewModel::onGoogleSignInSuccess,
            onContinueGuest = viewModel::continueAsGuest,
            onCompleteOnboarding = viewModel::completeOnboarding,
            onDismissModal = viewModel::closeAuthFlowFromSettings,
        )
        return
    }

    // 2. Full-Screen Interactive Workout Timer
    if (timerState.isFullScreenActive) {
        FullScreenWorkoutTimer(
            timerState = timerState,
            soundEnabled = uiState.prefs.soundEnabled,
            voiceCoachEnabled = uiState.prefs.voiceCoachEnabled,
            onToggleSound = { viewModel.setSoundEnabled(!uiState.prefs.soundEnabled) },
            onToggleVoiceCoach = { viewModel.setVoiceCoachEnabled(!uiState.prefs.voiceCoachEnabled) },
            onTogglePlayPause = viewModel::startOrToggleTimer,
            onPause = viewModel::pauseTimer,
            onSwapExercise = viewModel::swapCurrentExercise,
            onSkip = viewModel::skipCurrentPhase,
            onRestart = viewModel::restartTimer,
            onSaveProgress = viewModel::saveCompletedWorkout,
            onClose = viewModel::closeFullScreenTimer,
        )
        return
    }

    // 3. Adaptive 4-Tab Main Navigation Shell
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Slate50,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = SurfaceWhite,
                        tonalElevation = 3.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CoralDark,
                                    selectedTextColor = CoralDark,
                                    indicatorColor = CoralSoft,
                                    unselectedIconColor = Slate600,
                                    unselectedTextColor = Slate600,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = SurfaceWhite,
                        modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CoralDark,
                                    selectedTextColor = CoralDark,
                                    indicatorColor = CoralSoft,
                                    unselectedIconColor = Slate600,
                                    unselectedTextColor = Slate600,
                                ),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(modifier = Modifier.widthIn(max = 640.dp)) {
                        AnimatedContent(
                            targetState = selectedTab,
                            label = "main_tab_content",
                        ) { tab ->
                            when (tab) {
                                MainTab.WORKOUTS -> WorkoutsHomeScreen(
                                    uiState = uiState,
                                    isPlanUnlocked = viewModel::isPlanUnlocked,
                                    onStartPlan = { plan ->
                                        viewModel.selectPlanForTimer(
                                            plan = plan,
                                            autoStart = true,
                                            openFullScreen = true,
                                        )
                                    },
                                    onUnlockPlanToday = viewModel::unlockPlanForToday,
                                    onEnableProPreview = { viewModel.setProUnlocked(true) },
                                    onAddWaterCup = viewModel::addWaterCup,
                                    onRemoveWaterCup = viewModel::removeWaterCup,
                                    onSaveCustomRoutine = viewModel::saveCustomRoutine,
                                    onDeleteCustomRoutine = viewModel::deleteCustomRoutine,
                                    contentPadding = innerPadding,
                                )

                                MainTab.TIMER -> TimerTabScreen(
                                    timerState = timerState,
                                    prefs = uiState.prefs,
                                    customPlans = uiState.customPlans,
                                    isPlanUnlocked = viewModel::isPlanUnlocked,
                                    onSelectPlan = { plan ->
                                        viewModel.selectPlanForTimer(
                                            plan = plan,
                                            autoStart = false,
                                            openFullScreen = false,
                                        )
                                    },
                                    onToggleVoiceCoach = { viewModel.setVoiceCoachEnabled(!uiState.prefs.voiceCoachEnabled) },
                                    onToggleWarmUp = { viewModel.setIncludeWarmUp(!uiState.prefs.includeWarmUp) },
                                    onToggleCoolDown = { viewModel.setIncludeCoolDown(!uiState.prefs.includeCoolDown) },
                                    onStartWorkout = {
                                        viewModel.selectPlanForTimer(
                                            plan = timerState.activePlan,
                                            autoStart = true,
                                            openFullScreen = true,
                                        )
                                    },
                                    contentPadding = innerPadding,
                                )

                                MainTab.PROGRESS -> ProgressTrackerScreen(
                                    uiState = uiState,
                                    onLogWeighIn = viewModel::logWeighIn,
                                    onDeleteWeighIn = viewModel::deleteWeighIn,
                                    contentPadding = innerPadding,
                                )

                                MainTab.SETTINGS -> SettingsScreen(
                                    prefs = uiState.prefs,
                                    isFirebaseSignedIn = firebaseUser != null,
                                    firebaseUserEmail = firebaseUser?.email,
                                    onOpenAuthFlow = viewModel::openAuthFlowFromSettings,
                                    onSignOutToGuest = { viewModel.signOutToGuest(credentialManager) },
                                    onSetWeightUnit = viewModel::setWeightUnit,
                                    onSetWorkDuration = viewModel::setWorkDuration,
                                    onSetRestDuration = viewModel::setRestDuration,
                                    onSetSoundEnabled = viewModel::setSoundEnabled,
                                    onSetVoiceCoachEnabled = viewModel::setVoiceCoachEnabled,
                                    onSetIncludeWarmUp = viewModel::setIncludeWarmUp,
                                    onSetIncludeCoolDown = viewModel::setIncludeCoolDown,
                                    onToggleProPreview = viewModel::setProUnlocked,
                                    onResetProgress = viewModel::resetAllProgress,
                                    contentPadding = innerPadding,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.WORKOUTS -> if (selected) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter
    MainTab.TIMER -> if (selected) Icons.Filled.Timer else Icons.Outlined.Timer
    MainTab.PROGRESS -> if (selected) Icons.Filled.Insights else Icons.Outlined.Insights
    MainTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
}
