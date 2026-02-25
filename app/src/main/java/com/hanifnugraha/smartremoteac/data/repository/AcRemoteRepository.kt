package com.hanifnugraha.smartremoteac.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject
import javax.inject.Singleton

enum class ConnectionStatus {
    DISCONNECTED, CONNECTING, CONNECTED, FAILED
}

data class DiscoveredDevice(val name: String, val address: String)

@Singleton
class AcRemoteRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val _scanResults = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    val scanResults = _scanResults.asStateFlow()

    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.DISCONNECTED)
    val connectionStatus = _connectionStatus.asStateFlow()

    fun startScan(): Flow<DiscoveredDevice> {
        return emptyFlow()
    }

    fun stopScan() {
    }

    fun connect(device: DiscoveredDevice) {
    }

    fun disconnect() {
    }
}