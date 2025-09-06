package com.hanifnugraha.smartremoteac.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hanifnugraha.smartremoteac.data.repository.AcRemoteRepository
import com.hanifnugraha.smartremoteac.data.repository.DiscoveredDevice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddDeviceViewModel @Inject constructor(
    private val repository: AcRemoteRepository
) : ViewModel() {

    private val _scanResults = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    val scanResults: StateFlow<List<DiscoveredDevice>> = _scanResults.asStateFlow()

    fun startScanning() {
        viewModelScope.launch {
            Log.d("AddDeviceVM", "Collecting scan results from AndroidX...")
            repository.startScan().collect { device ->
                _scanResults.update { currentList ->
                    if (currentList.none { it.address == device.address }) {
                        currentList + device
                    } else {
                        currentList
                    }
                }
            }
        }
    }
}