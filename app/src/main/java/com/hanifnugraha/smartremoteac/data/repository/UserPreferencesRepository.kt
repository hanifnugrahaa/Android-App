package com.hanifnugraha.smartremoteac.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.floatPreferencesKey
import kotlin.concurrent.timer

// Membuat instance DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class UserPreferencesRepository(private val context: Context) {

    // Membuat "kunci" untuk setiap data yang akan kita simpan
    private object PreferencesKeys {
        val TEMPERATURE = intPreferencesKey("temperature")
        val POWER_ON = booleanPreferencesKey("power_on")
        val MODE = stringPreferencesKey("mode")
        val SPEED = stringPreferencesKey("speed")
        val SWING_ON = booleanPreferencesKey("swing_on")
        val TIMER_HOURS = floatPreferencesKey("timer_hours")
        val SLEEP_ON = booleanPreferencesKey("sleep_on")
        val PRE_SLEEP_SPEED = stringPreferencesKey("pre_sleep_speed")
        val AC_DIRECTION = stringPreferencesKey("ac_direction")
    }

    // Flow untuk membaca semua data pengaturan
    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .map { preferences ->
            val temperature = preferences[PreferencesKeys.TEMPERATURE] ?: 20
            val powerOn = preferences[PreferencesKeys.POWER_ON] ?: true
            val mode = preferences[PreferencesKeys.MODE] ?: "Cool"
            val speed = preferences[PreferencesKeys.SPEED] ?: "Auto"
            val swingOn = preferences[PreferencesKeys.SWING_ON] ?: false
            val timerHours = preferences[PreferencesKeys.TIMER_HOURS] ?: 0.0f
            val sleepOn = preferences[PreferencesKeys.SLEEP_ON] ?: false
            val preSleepSpeed = preferences[PreferencesKeys.PRE_SLEEP_SPEED] ?: "Auto"
            val acDirection = preferences[PreferencesKeys.AC_DIRECTION] ?: "Auto"// <-- 2. Baca data
            UserPreferences(temperature, powerOn, mode, speed, swingOn, timerHours, sleepOn, preSleepSpeed, acDirection)
        }

    // Fungsi untuk menyimpan setiap perubahan
    suspend fun updateTemperature(temperature: Int) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEMPERATURE] = temperature
        }
    }

    suspend fun updatePowerOn(powerOn: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.POWER_ON] = powerOn
        }
    }

    suspend fun updateMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MODE] = mode
        }
    }

    suspend fun updateSpeed(speed: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SPEED] = speed
        }
    }

    suspend fun updateSwingOn(swingOn: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SWING_ON] = swingOn
        }
    }

    suspend fun updateTimerHours(hours: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TIMER_HOURS] = hours
        }
    }


    suspend fun updateSleepOn(sleepOn: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SLEEP_ON] = sleepOn
        }
    }

    // <-- 3. Fungsi baru untuk menyimpan speed pra-Sleep
    suspend fun updatePreSleepSpeed(speed: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PRE_SLEEP_SPEED] = speed
        }
    }

    suspend fun updateAcDirection(direction: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AC_DIRECTION] = direction
        }
    }
}

// Data class sederhana untuk menampung semua preferensi
data class UserPreferences(
    val temperature: Int,
    val powerOn: Boolean,
    val mode: String,
    val speed: String,
    val swingOn: Boolean,
    val timerHours: Float,
    val sleepOn: Boolean,
    val preSleepSpeed: String,
    val acDirection: String
)