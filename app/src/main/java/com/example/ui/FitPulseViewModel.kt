package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.SoundCueManager
import com.example.audio.VoiceCoachManager
import com.example.data.local.CustomRoutineEntity
import com.example.data.local.FitPulseDatabase
import com.example.data.local.PreferencesManager
import com.example.data.local.WeighInEntity
import com.example.data.local.WorkoutLogEntity
import com.example.data.model.Exercise
import com.example.data.model.ExerciseLibrary
import com.example.data.model.FitnessLevel
import com.example.data.model.UserPreferences
import com.example.data.model.VerificationChannel
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutCatalog
import com.example.data.model.WorkoutPlan
import com.example.data.model.calculateMetCalories
import com.example.data.remote.AuthResult
import com.example.data.remote.SupabaseAuthService
import com.example.data.remote.SupabaseSession
import com.example.data.remote.TotpEnrollment
import com.example.data.repository.FitPulseRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    WORKOUTS("Workouts"),
    TIMER("Timer"),
    PROGRESS("Progress"),
    SETTINGS("Settings"),
}

enum class TimerPhase {
    IDLE,
    WARM_UP,
    WORK,
    REST,
    COOL_DOWN,
    COMPLETE,
}

data class TimerUiState(
    val activePlan: WorkoutPlan = WorkoutCatalog.allPlans.first(),
    val activeExercises: List<Exercise> = WorkoutCatalog.allPlans.first().exercises,
    val phase: TimerPhase = TimerPhase.IDLE,
    val currentExerciseIndex: Int = 0,
    val remainingSeconds: Int = 40,
    val totalPhaseSeconds: Int = 40,
    val isRunning: Boolean = false,
    val elapsedWorkSeconds: Int = 0,
    val elapsedTotalSeconds: Int = 0,
    val exactCalories: Float = 0f,
    val caloriesBurned: Int = 0,
    val isSavedToProgress: Boolean = false,
    val isFullScreenActive: Boolean = false,
    val halfwayAnnounced: Boolean = false,
)

data class DashboardStats(
    val streakDays: Int = 0,
    val weeklyActiveMinutes: Int = 0,
    val weeklyCalories: Int = 0,
    val completedDateKeys: Set<String> = emptySet(),
    val unlockedPlanIdsToday: Set<String> = emptySet(),
    val waterCupsToday: Int = 0,
    val waterTargetCups: Int = 8,
)

data class MainUiState(
    val prefs: UserPreferences = UserPreferences(),
    val workoutLogs: List<WorkoutLogEntity> = emptyList(),
    val weighIns: List<WeighInEntity> = emptyList(),
    val customPlans: List<WorkoutPlan> = emptyList(),
    val stats: DashboardStats = DashboardStats(),
    val isLoaded: Boolean = false,
)

private data class CoreBundle(
    val prefs: UserPreferences,
    val logs: List<WorkoutLogEntity>,
    val weighIns: List<WeighInEntity>,
    val unlockedIds: Set<String>,
)

class FitPulseViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FitPulseDatabase.getInstance(application)
    private val prefsManager = PreferencesManager(application)
    private val repository = FitPulseRepository(db.fitPulseDao(), prefsManager)
    private val soundCueManager = SoundCueManager()
    private val voiceCoach = VoiceCoachManager(application)
    val supabaseAuth = SupabaseAuthService()

    private var activeSupabaseSession: SupabaseSession? = null
    private val _supabaseBusy = MutableStateFlow(false)
    val supabaseBusy: StateFlow<Boolean> = _supabaseBusy.asStateFlow()

    private val _supabaseError = MutableStateFlow<String?>(null)
    val supabaseError: StateFlow<String?> = _supabaseError.asStateFlow()

    private val _totpEnrollment = MutableStateFlow<TotpEnrollment?>(null)
    val totpEnrollment: StateFlow<TotpEnrollment?> = _totpEnrollment.asStateFlow()

    val isSupabaseConfigured: Boolean
        get() = supabaseAuth.isConfigured

    private var timerJob: Job? = null

    private val coreFlow = combine(
        repository.userPreferences,
        repository.workoutLogs,
        repository.weighIns,
        repository.observeTodayUnlocks(),
    ) { prefs, logs, weighIns, unlocks ->
        CoreBundle(
            prefs = prefs,
            logs = logs,
            weighIns = weighIns,
            unlockedIds = unlocks.map { it.planId }.toSet(),
        )
    }

    val mainState: StateFlow<MainUiState> = combine(
        coreFlow,
        repository.observeTodayWater(),
        repository.customRoutines,
    ) { core, water, routines ->
        val customPlans = routines.map { mapCustomRoutineToPlan(it, core.prefs) }
        MainUiState(
            prefs = core.prefs,
            workoutLogs = core.logs,
            weighIns = core.weighIns,
            customPlans = customPlans,
            stats = DashboardStats(
                streakDays = FitPulseRepository.computeCurrentStreakDays(core.logs),
                weeklyActiveMinutes = FitPulseRepository.computeWeeklyActiveMinutes(core.logs),
                weeklyCalories = FitPulseRepository.computeWeeklyCalories(core.logs),
                completedDateKeys = core.logs.map { it.dateKey }.toSet(),
                unlockedPlanIdsToday = core.unlockedIds,
                waterCupsToday = water?.cups ?: 0,
                waterTargetCups = water?.targetCups ?: 8,
            ),
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(),
    )

    private val _selectedTab = MutableStateFlow(MainTab.WORKOUTS)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _timerState = MutableStateFlow(TimerUiState())
    val timerState: StateFlow<TimerUiState> = _timerState.asStateFlow()

    private val _showAuthModalFromSettings = MutableStateFlow(false)
    val showAuthModalFromSettings: StateFlow<Boolean> = _showAuthModalFromSettings.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearCloudSyncError() {
        _cloudSyncError.value = null
    }

    fun openAuthFlowFromSettings() {
        _showAuthModalFromSettings.value = true
    }

    fun closeAuthFlowFromSettings() {
        _showAuthModalFromSettings.value = false
    }

    fun isPlanUnlocked(plan: WorkoutPlan): Boolean {
        if (!plan.isPro || plan.isCustom) return true
        val state = mainState.value
        return state.prefs.isProUnlocked || state.stats.unlockedPlanIdsToday.contains(plan.id)
    }

    fun unlockPlanForToday(planId: String) {
        viewModelScope.launch {
            repository.unlockPlanForToday(planId)
            _snackbarMessage.value = "24-hour preview unlocked! Enjoy your workout."
        }
    }

    fun setProUnlocked(unlocked: Boolean) {
        viewModelScope.launch {
            repository.preferencesManager.setProUnlocked(unlocked)
            _snackbarMessage.value = if (unlocked) {
                "Pro preview activated — all plans unlocked."
            } else {
                "Pro preview disabled."
            }
        }
    }

    // --- Daily Water Tracker ---
    fun addWaterCup() {
        val current = mainState.value.stats.waterCupsToday
        viewModelScope.launch {
            repository.setWaterCupsToday(current + 1)
        }
    }

    fun removeWaterCup() {
        val current = mainState.value.stats.waterCupsToday
        if (current <= 0) return
        viewModelScope.launch {
            repository.setWaterCupsToday(current - 1)
        }
    }

    // --- Custom Routine Builder ---
    fun saveCustomRoutine(name: String, exerciseIds: List<String>) {
        viewModelScope.launch {
            repository.saveCustomRoutine(name, exerciseIds)
            _snackbarMessage.value = "Custom routine \"$name\" saved!"
        }
    }

    fun deleteCustomRoutine(id: Long) {
        viewModelScope.launch {
            repository.deleteCustomRoutine(id)
            _snackbarMessage.value = "Custom routine deleted."
        }
    }

    // --- Auth & Onboarding (Supabase + Offline Fallback) ---
    fun clearSupabaseError() {
        _supabaseError.value = null
    }

    fun startSupabaseSignUp(
        name: String,
        email: String,
        password: String,
        onProceedToOtp: () -> Unit,
    ) {
        if (!supabaseAuth.isConfigured) {
            onProceedToOtp()
            return
        }
        viewModelScope.launch {
            _supabaseBusy.value = true
            _supabaseError.value = null
            when (val res = supabaseAuth.signUpWithEmail(name, email, password)) {
                is AuthResult.Success -> {
                    activeSupabaseSession = res.data
                    _snackbarMessage.value = "Verification email sent to $email."
                    onProceedToOtp()
                }
                is AuthResult.Error -> _supabaseError.value = res.message
            }
            _supabaseBusy.value = false
        }
    }

    fun startSupabaseSignIn(
        email: String,
        password: String,
        onSuccess: (needsMfa: Boolean, factorId: String?) -> Unit,
    ) {
        if (!supabaseAuth.isConfigured) {
            onSuccess(false, null)
            return
        }
        viewModelScope.launch {
            _supabaseBusy.value = true
            _supabaseError.value = null
            when (val res = supabaseAuth.signInWithEmail(email, password)) {
                is AuthResult.Success -> {
                    activeSupabaseSession = res.data
                    val mfa = supabaseAuth.checkMfaRequired(res.data.accessToken)
                    if (mfa is AuthResult.Success && mfa.data.needsSecondFactor) {
                        onSuccess(true, mfa.data.totpFactorId)
                    } else {
                        repository.saveAccount(
                            name = res.data.fullName.ifBlank { "Athlete" },
                            contact = res.data.email,
                            channel = VerificationChannel.EMAIL,
                            passwordRaw = "",
                            verified = true,
                            twoFactorEnabled = false,
                            backupCode = "",
                            biometricEnabled = mainState.value.prefs.biometricEnabled,
                        )
                        _showAuthModalFromSettings.value = false
                        _snackbarMessage.value = "Signed in with Supabase!"
                        onSuccess(false, null)
                    }
                }
                is AuthResult.Error -> _supabaseError.value = res.message
            }
            _supabaseBusy.value = false
        }
    }

    fun verifySupabaseEmailOtp(
        email: String,
        token: String,
        onVerified: () -> Unit,
    ) {
        if (!supabaseAuth.isConfigured) {
            onVerified()
            return
        }
        viewModelScope.launch {
            _supabaseBusy.value = true
            _supabaseError.value = null
            when (val res = supabaseAuth.verifyEmailCode(email, token)) {
                is AuthResult.Success -> {
                    if (res.data != null) activeSupabaseSession = res.data
                    onVerified()
                }
                is AuthResult.Error -> _supabaseError.value = res.message
            }
            _supabaseBusy.value = false
        }
    }

    fun enrollSupabaseTotp() {
        val token = activeSupabaseSession?.accessToken ?: return
        if (!supabaseAuth.isConfigured) return
        viewModelScope.launch {
            _supabaseBusy.value = true
            when (val res = supabaseAuth.enrollTotp2FA(token)) {
                is AuthResult.Success -> _totpEnrollment.value = res.data
                is AuthResult.Error -> _supabaseError.value = res.message
            }
            _supabaseBusy.value = false
        }
    }

    fun verifySupabaseTotp(factorId: String, code: String, onSuccess: () -> Unit) {
        val token = activeSupabaseSession?.accessToken ?: return
        viewModelScope.launch {
            _supabaseBusy.value = true
            _supabaseError.value = null
            when (val res = supabaseAuth.verifyTotpCode(token, factorId, code)) {
                is AuthResult.Success -> {
                    val updatedSession = res.data ?: activeSupabaseSession
                    if (updatedSession != null) {
                        activeSupabaseSession = updatedSession
                        repository.saveAccount(
                            name = updatedSession.fullName.ifBlank { "Athlete" },
                            contact = updatedSession.email,
                            channel = VerificationChannel.EMAIL,
                            passwordRaw = "",
                            verified = true,
                            twoFactorEnabled = true,
                            backupCode = mainState.value.prefs.backupCode,
                            biometricEnabled = mainState.value.prefs.biometricEnabled,
                        )
                    }
                    _totpEnrollment.value = null
                    _showAuthModalFromSettings.value = false
                    onSuccess()
                }
                is AuthResult.Error -> _supabaseError.value = res.message
            }
            _supabaseBusy.value = false
        }
    }

    fun saveSimulatedAccount(
        name: String,
        contact: String,
        channel: VerificationChannel,
        passwordRaw: String,
        twoFactorEnabled: Boolean,
        backupCode: String,
        biometricEnabled: Boolean,
    ) {
        viewModelScope.launch {
            repository.saveAccount(
                name = name,
                contact = contact,
                channel = channel,
                passwordRaw = passwordRaw,
                verified = true,
                twoFactorEnabled = twoFactorEnabled,
                backupCode = backupCode,
                biometricEnabled = biometricEnabled,
            )
            _showAuthModalFromSettings.value = false
            _snackbarMessage.value = if (supabaseAuth.isConfigured) {
                "Account verified via Supabase Auth."
            } else {
                "Account verified via ${channel.label} (local demo)."
            }
        }
    }

    fun verifyExistingPassword(inputRaw: String): Boolean =
        repository.preferencesManager.verifyPassword(inputRaw, mainState.value.prefs.passwordHash)

    fun continueAsGuest() {
        viewModelScope.launch {
            repository.preferencesManager.continueAsGuest()
        }
    }

    fun completeOnboarding(
        name: String,
        currentWeightKg: Float,
        goalWeightKg: Float,
        weightUnit: WeightUnit,
        fitnessLevel: FitnessLevel,
    ) {
        viewModelScope.launch {
            repository.completeProfileAndStart(
                name = name,
                currentWeightKg = currentWeightKg,
                goalWeightKg = goalWeightKg,
                weightUnit = weightUnit,
                fitnessLevel = fitnessLevel,
                safetyAccepted = true,
            )
            _selectedTab.value = MainTab.WORKOUTS
        }
    }

    // --- Progress & Weight ---
    fun logWeighIn(displayValue: Float, note: String = "") {
        viewModelScope.launch {
            val unit = mainState.value.prefs.weightUnit
            val kg = unit.toKg(displayValue)
            repository.logWeighIn(kg, note)
            _snackbarMessage.value = "Weigh-in saved: ${unit.formatFromKg(kg)}"
        }
    }

    fun deleteWeighIn(id: Long) {
        viewModelScope.launch { repository.deleteWeighIn(id) }
    }

    // --- Settings ---
    fun setWeightUnit(unit: WeightUnit) {
        viewModelScope.launch { repository.preferencesManager.setWeightUnit(unit) }
    }

    fun setWorkDuration(seconds: Int) {
        viewModelScope.launch {
            repository.preferencesManager.setWorkDuration(seconds)
            if (_timerState.value.phase == TimerPhase.IDLE) {
                _timerState.update { it.copy(remainingSeconds = seconds, totalPhaseSeconds = seconds) }
            }
        }
    }

    fun setRestDuration(seconds: Int) {
        viewModelScope.launch { repository.preferencesManager.setRestDuration(seconds) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.preferencesManager.setSoundEnabled(enabled) }
    }

    fun setVoiceCoachEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferencesManager.setVoiceCoachEnabled(enabled)
            if (!enabled) voiceCoach.stop()
        }
    }

    fun setIncludeWarmUp(enabled: Boolean) {
        viewModelScope.launch { repository.preferencesManager.setIncludeWarmUp(enabled) }
    }

    fun setIncludeCoolDown(enabled: Boolean) {
        viewModelScope.launch { repository.preferencesManager.setIncludeCoolDown(enabled) }
    }

    fun setTwoFactorEnabled(enabled: Boolean, backupCode: String = "") {
        viewModelScope.launch {
            repository.preferencesManager.setTwoFactorEnabled(enabled, backupCode)
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferencesManager.setBiometricEnabled(enabled)
            _snackbarMessage.value = if (enabled) "Biometric unlock enabled." else "Biometric unlock disabled."
        }
    }

    fun signOutToGuest() {
        viewModelScope.launch {
            supabaseAuth.signOut(activeSupabaseSession?.accessToken)
            activeSupabaseSession = null
            _totpEnrollment.value = null
            repository.preferencesManager.signOutToGuest()
            _snackbarMessage.value = "Switched to Offline Guest mode."
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _snackbarMessage.value = "Workout logs, weigh-ins, water, and routines cleared."
        }
    }

    // --- Interactive Interval Timer ---
    fun selectPlanForTimer(plan: WorkoutPlan, autoStart: Boolean = false, openFullScreen: Boolean = false) {
        timerJob?.cancel()
        voiceCoach.stop()
        val prefs = mainState.value.prefs
        val startPhase = when {
            !autoStart -> TimerPhase.IDLE
            prefs.includeWarmUp -> TimerPhase.WARM_UP
            else -> TimerPhase.WORK
        }
        val startSec = when (startPhase) {
            TimerPhase.WARM_UP -> 60
            else -> prefs.workDurationSec
        }
        _timerState.value = TimerUiState(
            activePlan = plan,
            activeExercises = plan.exercises.toMutableList(),
            phase = startPhase,
            currentExerciseIndex = 0,
            remainingSeconds = startSec,
            totalPhaseSeconds = startSec,
            isRunning = autoStart,
            elapsedWorkSeconds = 0,
            elapsedTotalSeconds = 0,
            exactCalories = 0f,
            caloriesBurned = 0,
            isSavedToProgress = false,
            isFullScreenActive = openFullScreen,
            halfwayAnnounced = false,
        )
        if (autoStart) {
            if (prefs.soundEnabled) soundCueManager.playPhaseGo()
            if (prefs.voiceCoachEnabled) {
                val prompt = if (startPhase == TimerPhase.WARM_UP) {
                    "Starting 60 second dynamic warm up. March and roll your shoulders."
                } else {
                    "Go! ${plan.exercises.first().name}"
                }
                voiceCoach.speak(prompt)
            }
            startTickLoop()
        }
    }

    fun closeFullScreenTimer() {
        timerJob?.cancel()
        voiceCoach.stop()
        _timerState.update { it.copy(isRunning = false, isFullScreenActive = false) }
    }

    fun pauseTimer() {
        if (_timerState.value.isRunning) {
            timerJob?.cancel()
            voiceCoach.stop()
            _timerState.update { it.copy(isRunning = false) }
        }
    }

    fun swapCurrentExercise() {
        val current = _timerState.value
        if (current.phase == TimerPhase.WARM_UP || current.phase == TimerPhase.COOL_DOWN) return
        val idx = current.currentExerciseIndex
        val ex = current.activeExercises.getOrNull(idx) ?: return
        val replacement = ExerciseLibrary.resolveSwap(ex) ?: return
        val updatedList = current.activeExercises.toMutableList().apply {
            this[idx] = replacement
        }
        _timerState.update { it.copy(activeExercises = updatedList) }
        if (mainState.value.prefs.voiceCoachEnabled) {
            voiceCoach.speak("Swapped to ${replacement.name}")
        }
        _snackbarMessage.value = "Swapped to ${replacement.name}"
    }

    fun startOrToggleTimer() {
        val current = _timerState.value
        val prefs = mainState.value.prefs
        when (current.phase) {
            TimerPhase.IDLE -> selectPlanForTimer(current.activePlan, autoStart = true, openFullScreen = true)
            TimerPhase.COMPLETE -> selectPlanForTimer(current.activePlan, autoStart = true, openFullScreen = true)
            else -> {
                val nextRunning = !current.isRunning
                _timerState.update { it.copy(isRunning = nextRunning) }
                if (nextRunning) startTickLoop() else {
                    timerJob?.cancel()
                    voiceCoach.stop()
                }
            }
        }
    }

    fun skipCurrentPhase() {
        val current = _timerState.value
        if (current.phase == TimerPhase.IDLE) {
            startOrToggleTimer()
            return
        }
        if (current.phase == TimerPhase.COMPLETE) return
        advancePhase()
    }

    fun restartTimer() {
        selectPlanForTimer(
            _timerState.value.activePlan,
            autoStart = false,
            openFullScreen = _timerState.value.isFullScreenActive,
        )
    }

    fun saveCompletedWorkout() {
        val current = _timerState.value
        if (current.isSavedToProgress) return
        viewModelScope.launch {
            val prefs = mainState.value.prefs
            val totalSeconds = current.elapsedTotalSeconds.coerceAtLeast(
                current.activeExercises.size * prefs.workDurationSec
            )
            val fallbackCal = current.activePlan.estimatedCaloriesForWeight(
                prefs.currentWeightKg,
                prefs.workDurationSec,
                prefs.restDurationSec,
            )
            val calories = current.caloriesBurned.coerceAtLeast((fallbackCal * 0.4f).toInt().coerceAtLeast(10))
            repository.logWorkout(
                planId = current.activePlan.id,
                planTitle = current.activePlan.title,
                durationSeconds = totalSeconds,
                caloriesBurned = calories,
                exercisesCompleted = current.activeExercises.size,
            )
            _timerState.update { it.copy(isSavedToProgress = true) }
            _snackbarMessage.value = "Workout saved! +$calories kcal logged."
        }
    }

    private fun startTickLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerState.value.isRunning &&
                _timerState.value.phase in setOf(TimerPhase.WARM_UP, TimerPhase.WORK, TimerPhase.REST, TimerPhase.COOL_DOWN)
            ) {
                delay(1000L)
                val current = _timerState.value
                if (!current.isRunning) break
                val prefs = mainState.value.prefs

                val nextRemaining = current.remainingSeconds - 1
                val activeEx = when (current.phase) {
                    TimerPhase.WARM_UP -> ExerciseLibrary.warmUpExercise
                    TimerPhase.COOL_DOWN -> ExerciseLibrary.coolDownExercise
                    TimerPhase.REST -> null
                    else -> current.activeExercises.getOrNull(current.currentExerciseIndex)
                }
                val met = activeEx?.metValue ?: 1.8f
                val kcalThisSec = calculateMetCalories(met, prefs.currentWeightKg, 1) * prefs.fitnessLevel.calorieMultiplier
                val newExact = current.exactCalories + kcalThisSec
                val newWorkElapsed = if (current.phase == TimerPhase.WORK) current.elapsedWorkSeconds + 1 else current.elapsedWorkSeconds
                val newTotalElapsed = current.elapsedTotalSeconds + 1

                // Halfway voice prompt during WORK
                var halfwayDone = current.halfwayAnnounced
                if (current.phase == TimerPhase.WORK && !halfwayDone &&
                    current.totalPhaseSeconds >= 20 &&
                    nextRemaining == current.totalPhaseSeconds / 2
                ) {
                    halfwayDone = true
                    if (prefs.voiceCoachEnabled) voiceCoach.speak("Halfway there, keep breathing!")
                }

                // Final 3-2-1 countdown cues
                if (nextRemaining in 1..3) {
                    if (prefs.soundEnabled) soundCueManager.playCountdownTick()
                    if (prefs.voiceCoachEnabled) voiceCoach.speak("$nextRemaining", flush = true)
                }

                if (nextRemaining <= 0) {
                    _timerState.update {
                        it.copy(
                            elapsedWorkSeconds = newWorkElapsed,
                            elapsedTotalSeconds = newTotalElapsed,
                            exactCalories = newExact,
                            caloriesBurned = newExact.toInt(),
                            halfwayAnnounced = false,
                        )
                    }
                    advancePhase()
                } else {
                    _timerState.update {
                        it.copy(
                            remainingSeconds = nextRemaining,
                            elapsedWorkSeconds = newWorkElapsed,
                            elapsedTotalSeconds = newTotalElapsed,
                            exactCalories = newExact,
                            caloriesBurned = newExact.toInt(),
                            halfwayAnnounced = halfwayDone,
                        )
                    }
                }
            }
        }
    }

    private fun advancePhase() {
        val current = _timerState.value
        val prefs = mainState.value.prefs
        val exercises = current.activeExercises
        val isLastExercise = current.currentExerciseIndex >= exercises.lastIndex

        when (current.phase) {
            TimerPhase.WARM_UP -> {
                if (prefs.soundEnabled) soundCueManager.playPhaseGo()
                if (prefs.voiceCoachEnabled) voiceCoach.speak("Go! ${exercises.first().name}")
                _timerState.update {
                    it.copy(
                        phase = TimerPhase.WORK,
                        currentExerciseIndex = 0,
                        remainingSeconds = prefs.workDurationSec,
                        totalPhaseSeconds = prefs.workDurationSec,
                        halfwayAnnounced = false,
                    )
                }
            }

            TimerPhase.WORK -> {
                if (isLastExercise) {
                    if (prefs.includeCoolDown) {
                        if (prefs.soundEnabled) soundCueManager.playRestChime()
                        if (prefs.voiceCoachEnabled) voiceCoach.speak("Awesome work! Starting 30 second cool down stretch.")
                        _timerState.update {
                            it.copy(
                                phase = TimerPhase.COOL_DOWN,
                                remainingSeconds = 30,
                                totalPhaseSeconds = 30,
                                halfwayAnnounced = false,
                            )
                        }
                    } else {
                        finishWorkout()
                    }
                } else {
                    val nextEx = exercises[current.currentExerciseIndex + 1]
                    if (prefs.soundEnabled) soundCueManager.playRestChime()
                    if (prefs.voiceCoachEnabled) voiceCoach.speak("Rest. Next up: ${nextEx.name}")
                    _timerState.update {
                        it.copy(
                            phase = TimerPhase.REST,
                            remainingSeconds = prefs.restDurationSec,
                            totalPhaseSeconds = prefs.restDurationSec,
                            halfwayAnnounced = false,
                        )
                    }
                }
            }

            TimerPhase.REST -> {
                val nextIdx = (current.currentExerciseIndex + 1).coerceAtMost(exercises.lastIndex)
                val nextEx = exercises[nextIdx]
                if (prefs.soundEnabled) soundCueManager.playPhaseGo()
                if (prefs.voiceCoachEnabled) voiceCoach.speak("Go! ${nextEx.name}")
                _timerState.update {
                    it.copy(
                        phase = TimerPhase.WORK,
                        currentExerciseIndex = nextIdx,
                        remainingSeconds = prefs.workDurationSec,
                        totalPhaseSeconds = prefs.workDurationSec,
                        halfwayAnnounced = false,
                    )
                }
            }

            TimerPhase.COOL_DOWN -> finishWorkout()
            else -> Unit
        }
    }

    private fun finishWorkout() {
        timerJob?.cancel()
        val prefs = mainState.value.prefs
        if (prefs.soundEnabled) soundCueManager.playWorkoutComplete()
        if (prefs.voiceCoachEnabled) voiceCoach.speak("Workout complete! Great job!")
        _timerState.update {
            it.copy(
                phase = TimerPhase.COMPLETE,
                isRunning = false,
                remainingSeconds = 0,
                caloriesBurned = maxOf(it.caloriesBurned, 10),
            )
        }
    }

    private fun mapCustomRoutineToPlan(entity: CustomRoutineEntity, prefs: UserPreferences): WorkoutPlan {
        val exercises = entity.exerciseIdsCsv
            .split(",")
            .mapNotNull { ExerciseLibrary.findById(it.trim()) }
            .ifEmpty { listOf(ExerciseLibrary.jumpingJacks) }
        val totalSec = exercises.size * (prefs.workDurationSec + prefs.restDurationSec)
        val estMin = kotlin.math.ceil(totalSec / 60f).toInt().coerceAtLeast(1)
        val estCal = exercises.sumOf {
            calculateMetCalories(it.metValue, prefs.currentWeightKg, prefs.workDurationSec).toDouble()
        }.toInt().coerceAtLeast(10)

        return WorkoutPlan(
            id = "custom_${entity.id}",
            title = entity.name,
            subtitle = "Custom routine • ${exercises.size} moves saved locally.",
            category = "Custom Routine",
            difficulty = "Custom",
            durationMinutes = estMin,
            estimatedCalories = estCal,
            isPro = false,
            bannerRes = R.drawable.img_hiit_torch_1797658038359,
            exercises = exercises,
            isCustom = true,
            customDbId = entity.id,
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        soundCueManager.release()
        voiceCoach.release()
    }

    companion object {
        fun generateOtpCode(): String = (100000..999999).random().toString()
        fun generateBackupCode(): String {
            val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
            val p1 = (1..4).map { chars.random() }.joinToString("")
            val p2 = (1..4).map { chars.random() }.joinToString("")
            return "$p1-$p2"
        }
    }
}
