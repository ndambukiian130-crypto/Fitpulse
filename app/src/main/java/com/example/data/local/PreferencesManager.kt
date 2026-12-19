package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.FitnessLevel
import com.example.data.model.UserPreferences
import com.example.data.model.VerificationChannel
import com.example.data.model.WeightUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.fitPulseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fitpulse_prefs"
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val IS_ONBOARDED = booleanPreferencesKey("is_onboarded")
        val IS_GUEST_MODE = booleanPreferencesKey("is_guest_mode")
        val IS_SIGNED_IN = booleanPreferencesKey("is_signed_in")
        val USER_NAME = stringPreferencesKey("user_name")
        val CONTACT_VALUE = stringPreferencesKey("contact_value")
        val VERIFICATION_CHANNEL = stringPreferencesKey("verification_channel")
        val IS_CONTACT_VERIFIED = booleanPreferencesKey("is_contact_verified")
        val PASSWORD_HASH = stringPreferencesKey("password_hash")
        val TWO_FACTOR_ENABLED = booleanPreferencesKey("two_factor_enabled")
        val BACKUP_CODE = stringPreferencesKey("backup_code")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val CURRENT_WEIGHT_KG = floatPreferencesKey("current_weight_kg")
        val GOAL_WEIGHT_KG = floatPreferencesKey("goal_weight_kg")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val FITNESS_LEVEL = stringPreferencesKey("fitness_level")
        val WORK_DURATION_SEC = intPreferencesKey("work_duration_sec")
        val REST_DURATION_SEC = intPreferencesKey("rest_duration_sec")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOICE_COACH_ENABLED = booleanPreferencesKey("voice_coach_enabled")
        val INCLUDE_WARM_UP = booleanPreferencesKey("include_warm_up")
        val INCLUDE_COOL_DOWN = booleanPreferencesKey("include_cool_down")
        val IS_PRO_UNLOCKED = booleanPreferencesKey("is_pro_unlocked")
        val SAFETY_ACCEPTED = booleanPreferencesKey("safety_accepted")
    }

    val userPreferences: Flow<UserPreferences> = context.fitPulseDataStore.data.map { prefs ->
        val channelName = prefs[Keys.VERIFICATION_CHANNEL] ?: VerificationChannel.EMAIL.name
        val unitName = prefs[Keys.WEIGHT_UNIT] ?: WeightUnit.KG.name
        val levelName = prefs[Keys.FITNESS_LEVEL] ?: FitnessLevel.BEGINNER.name

        UserPreferences(
            isOnboarded = prefs[Keys.IS_ONBOARDED] ?: false,
            isGuestMode = prefs[Keys.IS_GUEST_MODE] ?: false,
            isSignedIn = prefs[Keys.IS_SIGNED_IN] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "Athlete",
            contactValue = prefs[Keys.CONTACT_VALUE] ?: "",
            verificationChannel = runCatching { VerificationChannel.valueOf(channelName) }
                .getOrDefault(VerificationChannel.EMAIL),
            isContactVerified = prefs[Keys.IS_CONTACT_VERIFIED] ?: false,
            passwordHash = prefs[Keys.PASSWORD_HASH] ?: "",
            twoFactorEnabled = prefs[Keys.TWO_FACTOR_ENABLED] ?: false,
            backupCode = prefs[Keys.BACKUP_CODE] ?: "",
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            currentWeightKg = prefs[Keys.CURRENT_WEIGHT_KG] ?: 74f,
            goalWeightKg = prefs[Keys.GOAL_WEIGHT_KG] ?: 66f,
            weightUnit = runCatching { WeightUnit.valueOf(unitName) }.getOrDefault(WeightUnit.KG),
            fitnessLevel = runCatching { FitnessLevel.valueOf(levelName) }.getOrDefault(FitnessLevel.BEGINNER),
            workDurationSec = (prefs[Keys.WORK_DURATION_SEC] ?: 40).coerceIn(15, 90),
            restDurationSec = (prefs[Keys.REST_DURATION_SEC] ?: 15).coerceIn(5, 60),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            voiceCoachEnabled = prefs[Keys.VOICE_COACH_ENABLED] ?: true,
            includeWarmUp = prefs[Keys.INCLUDE_WARM_UP] ?: true,
            includeCoolDown = prefs[Keys.INCLUDE_COOL_DOWN] ?: true,
            isProUnlocked = prefs[Keys.IS_PRO_UNLOCKED] ?: false,
            safetyAccepted = prefs[Keys.SAFETY_ACCEPTED] ?: false,
        )
    }

    suspend fun saveAccountMetadata(
        name: String,
        contact: String,
        channel: VerificationChannel,
        passwordRaw: String,
        verified: Boolean,
        twoFactorEnabled: Boolean,
        backupCode: String,
        biometricEnabled: Boolean,
    ) {
        // TODO: Connect backend/provider — replace local SHA-256 auth record with real server-side auth & OTP verification
        val hash = if (passwordRaw.isNotEmpty()) sha256("fitpulse::$passwordRaw") else ""
        context.fitPulseDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim().ifBlank { "Athlete" }
            prefs[Keys.CONTACT_VALUE] = contact.trim()
            prefs[Keys.VERIFICATION_CHANNEL] = channel.name
            prefs[Keys.IS_CONTACT_VERIFIED] = verified
            if (hash.isNotEmpty()) prefs[Keys.PASSWORD_HASH] = hash
            prefs[Keys.IS_SIGNED_IN] = true
            prefs[Keys.IS_GUEST_MODE] = false
            prefs[Keys.TWO_FACTOR_ENABLED] = twoFactorEnabled
            prefs[Keys.BACKUP_CODE] = backupCode
            prefs[Keys.BIOMETRIC_ENABLED] = biometricEnabled
        }
    }

    suspend fun continueAsGuest() {
        context.fitPulseDataStore.edit { prefs ->
            prefs[Keys.IS_GUEST_MODE] = true
            prefs[Keys.IS_SIGNED_IN] = false
            prefs[Keys.USER_NAME] = prefs[Keys.USER_NAME] ?: "Guest"
        }
    }

    suspend fun saveProfileAndStart(
        name: String,
        currentWeightKg: Float,
        goalWeightKg: Float,
        weightUnit: WeightUnit,
        fitnessLevel: FitnessLevel,
        safetyAccepted: Boolean,
    ) {
        context.fitPulseDataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name.trim().ifBlank { "Athlete" }
            prefs[Keys.CURRENT_WEIGHT_KG] = currentWeightKg.coerceIn(25f, 300f)
            prefs[Keys.GOAL_WEIGHT_KG] = goalWeightKg.coerceIn(25f, 300f)
            prefs[Keys.WEIGHT_UNIT] = weightUnit.name
            prefs[Keys.FITNESS_LEVEL] = fitnessLevel.name
            prefs[Keys.SAFETY_ACCEPTED] = safetyAccepted
            prefs[Keys.IS_ONBOARDED] = safetyAccepted
        }
    }

    suspend fun updateCurrentWeightKg(weightKg: Float) {
        context.fitPulseDataStore.edit { prefs ->
            prefs[Keys.CURRENT_WEIGHT_KG] = weightKg.coerceIn(25f, 300f)
        }
    }

    suspend fun setWeightUnit(unit: WeightUnit) {
        context.fitPulseDataStore.edit { prefs -> prefs[Keys.WEIGHT_UNIT] = unit.name }
    }

    suspend fun setWorkDuration(seconds: Int) {
        context.fitPulseDataStore.edit { prefs -> prefs[Keys.WORK_DURATION_SEC] = seconds.coerceIn(15, 90) }
    }

    suspend fun setRestDuration(seconds: Int) {
        context.fitPulseDataStore.edit { prefs -> prefs[Keys.REST_DURATION_SEC] = seconds.coerceIn(5, 60) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.fitPulseDataStore.edit { prefs -> prefs[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVoiceCoachEnabled(enabled: Boolean) {
        context.fitPulseDataStore.edit { prefs -> prefs[Keys.VOICE_COACH_ENABLED] = enabled }
    }

    suspend fun setIncludeWarmUp(enabled: Boolean) {
        context.fitPulseDataStore.edit { prefs -> prefs[Keys.INCLUDE_WARM_UP] = enabled }
    }

    suspend fun setIncludeCoolDown(enabled: Boolean) {
        context.fitPulseDataStore.edit { prefs -> prefs[Keys.INCLUDE_COOL_DOWN] = enabled }
    }

    suspend fun setTwoFactorEnabled(enabled: Boolean, backupCode: String) {
        context.fitPulseDataStore.edit { prefs ->
            prefs[Keys.TWO_FACTOR_ENABLED] = enabled
            if (backupCode.isNotBlank()) prefs[Keys.BACKUP_CODE] = backupCode
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.fitPulseDataStore.edit { prefs -> prefs[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setProUnlocked(unlocked: Boolean) {
        // TODO: Connect Google Play Billing — replace local preview flag with real subscription entitlement verification
        context.fitPulseDataStore.edit { prefs -> prefs[Keys.IS_PRO_UNLOCKED] = unlocked }
    }

    suspend fun signOutToGuest() {
        context.fitPulseDataStore.edit { prefs ->
            prefs[Keys.IS_SIGNED_IN] = false
            prefs[Keys.IS_GUEST_MODE] = true
            prefs[Keys.IS_CONTACT_VERIFIED] = false
        }
    }

    suspend fun resetProgressKeepOnboarding() {
        context.fitPulseDataStore.edit { prefs ->
            prefs[Keys.IS_PRO_UNLOCKED] = false
        }
    }

    fun verifyPassword(inputRaw: String, storedHash: String): Boolean {
        if (storedHash.isBlank()) return true
        return sha256("fitpulse::$inputRaw") == storedHash
    }

    private fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
