//remoteviewmodel.kt
package com.hanifnugraha.smartremoteac.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hanifnugraha.smartremoteac.data.repository.UserPreferencesRepository // Pastikan path ini benar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Daftar mode yang tersedia
private val availableModes = listOf("Cool", "Fan", "Dry", "Auto", "Turbo", "Sleep", "Eco")
private val availableSpeeds = listOf("Auto", "Low", "Mid", "High")
private val availableTimers = listOf(0.0f, 0.5f, 1.0f, 1.5f, 2.0f, 3.0f, 4.0f, 5.0f) // Durasi dalam jam, 0.0f = Off
private val availableDirections = listOf("Up", "Mid", "Down")


data class RemoteUiState(
    val brandName: String = "Merk AC",
    val temperature: Int = 20,
    val powerOn: Boolean = true,
    val mode: String = "Cool",
    val speed: String = "Auto",
    val swingOn: Boolean = false,
    val timerHours: Float = 0.0f,
    val sleepOn: Boolean = false,
    val isTimerSheetVisible: Boolean = false,
    val acDirection: String = availableDirections.first()
)

@HiltViewModel
class RemoteViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(RemoteUiState())
    val uiState: StateFlow<RemoteUiState> = _uiState.asStateFlow()

    init {
        val brandName: String = savedStateHandle.get<String>("brandName") ?: "Merk AC"
        viewModelScope.launch {
            userPreferencesRepository.userPreferencesFlow.collect { preferences ->
                _uiState.value = _uiState.value.copy( // Gunakan copy agar tidak menimpa state sheet
                    brandName = brandName,
                    temperature = preferences.temperature,
                    powerOn = preferences.powerOn,
                    mode = preferences.mode,
                    speed = preferences.speed,
                    swingOn = preferences.swingOn,
                    timerHours = preferences.timerHours,
                    sleepOn = preferences.sleepOn,
                    acDirection = preferences.acDirection
                )
            }
        }
    }

    fun increaseTemperature() {
        viewModelScope.launch {
            val currentTemp = _uiState.value.temperature
            if (_uiState.value.powerOn && currentTemp < 30) {
                userPreferencesRepository.updateTemperature(currentTemp + 1)
            }
        }
    }

    fun decreaseTemperature() {
        viewModelScope.launch {
            val currentTemp = _uiState.value.temperature
            if (_uiState.value.powerOn && currentTemp > 16) {
                userPreferencesRepository.updateTemperature(currentTemp - 1)
            }
        }
    }

    fun togglePower() {
        viewModelScope.launch {
            userPreferencesRepository.updatePowerOn(!_uiState.value.powerOn)
        }
    }

    fun cycleMode() {
        viewModelScope.launch {
            if (_uiState.value.powerOn) {
                val currentIndex = availableModes.indexOf(_uiState.value.mode)
                val nextIndex = (currentIndex + 1) % availableModes.size
                userPreferencesRepository.updateMode(availableModes[nextIndex])
            }
        }
    }

    fun cycleSpeed() {
        viewModelScope.launch {
            if (_uiState.value.powerOn) {
                val currentIndex = availableSpeeds.indexOf(_uiState.value.speed)
                val nextIndex = (currentIndex + 1) % availableSpeeds.size
                userPreferencesRepository.updateSpeed(availableSpeeds[nextIndex])
            }
        }
    }

    fun toggleSwing() {
        viewModelScope.launch {
            if (_uiState.value.powerOn) {
                val isTurningSwingOn = !_uiState.value.swingOn
                // Jika menyalakan Swing, matikan pengaturan Arah manual
                if (isTurningSwingOn) {
                    userPreferencesRepository.updateAcDirection("Off")
                }
                userPreferencesRepository.updateSwingOn(isTurningSwingOn)
            }
        }
    }

    // Fungsi untuk menampilkan dan menyembunyikan bottom sheet
    fun showTimerSheet() {
        if (_uiState.value.powerOn) {
            _uiState.update { it.copy(isTimerSheetVisible = true) }
        }
    }

    fun hideTimerSheet() {
        _uiState.update { it.copy(isTimerSheetVisible = false) }
    }

    // Fungsi untuk mengatur timer dari pilihan di bottom sheet
    fun setTimer(hours: Float) {
        viewModelScope.launch {
            userPreferencesRepository.updateTimerHours(hours)
            hideTimerSheet() // Otomatis sembunyikan sheet setelah dipilih
        }
    }

    fun toggleSleep() {
        viewModelScope.launch {
            // Hanya jalankan jika AC menyala
            if (_uiState.value.powerOn) {
                val currentState = userPreferencesRepository.userPreferencesFlow.first()
                val isTurningSleepOn = !currentState.sleepOn

                if (isTurningSleepOn) {
                    // Jika akan mengaktifkan mode Sleep:
                    // 1. Simpan kecepatan saat ini (jika bukan "Low")
                    if (currentState.speed != "Low") {
                        userPreferencesRepository.updatePreSleepSpeed(currentState.speed)
                    }
                    // 2. Set kecepatan menjadi "Low"
                    userPreferencesRepository.updateSpeed("Low")
                    // 3. Aktifkan status Sleep
                    userPreferencesRepository.updateSleepOn(true)
                } else {
                    // Jika akan menonaktifkan mode Sleep:
                    // 1. Kembalikan kecepatan ke pengaturan yang disimpan sebelumnya
                    userPreferencesRepository.updateSpeed(currentState.preSleepSpeed)
                    // 2. Nonaktifkan status Sleep
                    userPreferencesRepository.updateSleepOn(false)
                }
            }
        }
    }

    fun cycleDirection() {
        if (_uiState.value.powerOn) {
            viewModelScope.launch {
                val currentDirection = _uiState.value.acDirection
                val currentIndex = availableDirections.indexOf(currentDirection)
                val nextIndex = (currentIndex + 1) % availableDirections.size
                val newDirection = availableDirections[nextIndex]

                userPreferencesRepository.updateAcDirection(newDirection)

                // Jika arah diatur manual (Up/Down), otomatis matikan Swing
                if (newDirection == "Up" || newDirection == "Down") {
                    userPreferencesRepository.updateSwingOn(false)
                }
            }
        }
    }

}