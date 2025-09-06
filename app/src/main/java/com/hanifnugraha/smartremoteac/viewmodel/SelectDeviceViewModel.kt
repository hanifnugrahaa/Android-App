package com.hanifnugraha.smartremoteac.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hanifnugraha.smartremoteac.data.repository.AcRemoteRepository
import com.hanifnugraha.smartremoteac.data.repository.ConnectionStatus
import com.hanifnugraha.smartremoteac.data.repository.DiscoveredDevice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SelectDeviceUiState(
    val foundDevices: List<DiscoveredDevice> = emptyList(),
    // Tambahkan status koneksi ke UI State
    val connectionStatus: ConnectionStatus = ConnectionStatus.DISCONNECTED
)

@HiltViewModel
class SelectDeviceViewModel @Inject constructor(
    private val repository: AcRemoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SelectDeviceUiState())
    val uiState: StateFlow<SelectDeviceUiState> = _uiState.asStateFlow()

    private var scanJob: Job? = null
    private var connectJob: Job? = null

    init {
        startScanning()
        observeConnectionStatus()
    }

    private fun startScanning() {
        scanJob?.cancel()
        scanJob = viewModelScope.launch {
            repository.startScan().collect { device ->
                _uiState.update { currentState ->
                    val newList = currentState.foundDevices.toMutableList()
                    if (newList.none { it.address == device.address }) {
                        newList.add(device)
                    }
                    currentState.copy(foundDevices = newList)
                }
            }
        }
    }

    // FUNGSI BARU: Untuk memulai koneksi
    fun connectToDevice(device: DiscoveredDevice) { // <-- Parameter diubah
        connectJob?.cancel()
        connectJob = viewModelScope.launch {
            repository.connect(device) // <-- Kirim seluruh objek device
        }
    }

    // FUNGSI BARU: Untuk mengamati status dari repository
    private fun observeConnectionStatus() {
        viewModelScope.launch {
            repository.connectionStatus.collect { status ->
                _uiState.update { it.copy(connectionStatus = status) }
            }
        }
    }
}