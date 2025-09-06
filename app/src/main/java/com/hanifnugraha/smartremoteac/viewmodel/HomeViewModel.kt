package com.hanifnugraha.smartremoteac.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// Data class untuk menampung semua data yang dibutuhkan oleh Home Screen
data class HomeUiState(
    val userName: String = "John",
    val currentTemperature: Int = 22,
    val currentMode: String = "Cool",
    val deviceCount: Int = 4,
    // Data penggunaan listrik untuk 7 hari terakhir (dalam Watt-hour)
    val electricityUsage: List<Float> = listOf(300f, 450f, 600f, 250f, 150f, 100f, 50f)
)

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    // untuk, fungsi-fungsi mengambil data real dari ESP32
    // akan ada di sini.
}