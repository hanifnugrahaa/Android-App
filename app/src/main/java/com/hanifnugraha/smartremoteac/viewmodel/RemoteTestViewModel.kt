package com.hanifnugraha.smartremoteac.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

// enum untuk representasi tahapan pengujian remote ac
enum class TestStage{
    AWAITING_FIRST_RESPONSE, // apakah AC merespons?
    AWAITING_OFF_CONFIRMATION,  // menunggu konfirmasi "apakah AC mati?"
    CONFIGURED             // selesai dan berhasil konfigurasi
}
data class RemoteTestUiState(
    val brandName: String = "AC",
    val currentConfig: Int = 1,
    val totalConfigs: Int = 30,
    val isConfirmationSheetVisible: Boolean = false,
    val testStage: TestStage = TestStage.AWAITING_FIRST_RESPONSE,
    val navigateToRemote: Boolean = false // state untuk memicu navigasi
)

@HiltViewModel
class RemoteTestViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(RemoteTestUiState())
    val uiState = _uiState.asStateFlow()

    init {
        // Ambil brandName dari argumen navigasi
        val brandName: String = savedStateHandle.get<String>("brandName") ?: "AC"
        _uiState.value = _uiState.value.copy(brandName = brandName)
    }


    fun nextConfiguration() {
        _uiState.update {
            if(it.currentConfig < it.totalConfigs){
              it.copy(currentConfig = it.currentConfig + 1, testStage = TestStage.AWAITING_FIRST_RESPONSE, isConfirmationSheetVisible = false)
            }else it.copy(testStage = TestStage.AWAITING_FIRST_RESPONSE)
        }
    }

    fun previousConfiguration() {
        val currentState = _uiState.value
        if (currentState.currentConfig > 1) {
            _uiState.value = currentState.copy(currentConfig = currentState.currentConfig - 1)
        }
    }

    // Aksi saat tombol power utama ditekan
    fun onPowerClick() {
        when(_uiState.value.testStage){
            TestStage.AWAITING_FIRST_RESPONSE -> {
                // TODO : Kirim sinyal IR (Power ON) untuk config saat ini
                _uiState.update { it.copy(isConfirmationSheetVisible = true) }
            }
            TestStage.AWAITING_OFF_CONFIRMATION -> {
                // TODO : Kirim sinyal IR (Power OFF) untuk config saat ini
                _uiState.update { it.copy(isConfirmationSheetVisible = true) }
            }
            TestStage.CONFIGURED ->
                _uiState.update { it.copy(navigateToRemote = true) }
        }
    }

    // Aksi saat tombol "Tidak" di sheet ditekan
    fun onDenyResponse() {
        // Langsung lanjut ke konfigurasi berikutnya tanpa menutup sheet
        nextConfiguration()
        // TODO: Kirim sinyal IR untuk konfigurasi baru di sini
    }

    fun onFirstConfirm(){
        _uiState.update { it.copy(testStage = TestStage.AWAITING_OFF_CONFIRMATION, isConfirmationSheetVisible = false) }

    }

    fun onSecondConfirm(){
        _uiState.update { it.copy(testStage = TestStage.CONFIGURED, isConfirmationSheetVisible = false) }
        // TODO: Simpan uiState.value.currentconfig yang berhasil ke DataStore
    }

    // Untuk mereset event navigasi setelah dijalankan
    fun onNavigationComplete() {
        _uiState.update { it.copy(navigateToRemote = false) }
    }
}