//package com.hanifnugraha.smartremoteac.data.repository
//
//import android.annotation.SuppressLint
//import android.bluetooth.BluetoothDevice
//import android.content.Context
//import android.util.Log
//import dagger.hilt.android.qualifiers.ApplicationContext
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import no.nordicsemi.android.ble.BleManager
//import no.nordicsemi.android.ble.ktx.stateAsFlow
//import no.nordicsemi.android.ble.ktx.state.ConnectionState
//import no.nordicsemi.android.ble.ktx.suspend
//import no.nordicsemi.android.ble.
//import javax.inject.Inject
//import javax.inject.Singleton
//
//// Data class untuk hasil scan, sekarang menyimpan objek BluetoothDevice asli
//data class DiscoveredDevice(val name: String, val address: String, val nativeDevice: BluetoothDevice)
//
//@Singleton
//class AcRemoteRepository @Inject constructor(
//    @ApplicationContext private val context: Context
//) {
//    // StateFlow untuk menampung hasil scan
//    private val _scanResults = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
//    val scanResults = _scanResults.asStateFlow()
//
//    // StateFlow untuk status koneksi, diambil dari BleManager
//    private var bleManager: DeviceBleManager? = null
//    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.DISCONNECTED)
//    val connectionStatus = _connectionStatus.asStateFlow()
//
//    private val scanner = BluetoothLeScannerCompat.getScanner()
//    private var isScanning = false
//
//    private val scanCallback = object : ScanCallback() {
//        @SuppressLint("MissingPermission")
//        override fun onScanResult(callbackType: Int, result: ScanResult) {
//            val currentList = _scanResults.value.toMutableList()
//            val deviceName = result.device.name
//            val deviceAddress = result.device.address
//
//            if (!deviceName.isNullOrBlank() && currentList.none { it.address == deviceAddress }) {
//                Log.d("AcRemoteRepo", "Device found: $deviceName ($deviceAddress)")
//                currentList.add(DiscoveredDevice(deviceName, deviceAddress, result.device))
//                _scanResults.value = currentList
//            }
//        }
//
//        override fun onScanFailed(errorCode: Int) {
//            Log.e("AcRemoteRepo", "Scan failed with error code: $errorCode")
//        }
//    }
//
//    @SuppressLint("MissingPermission")
//    fun startScan() {
//        if (isScanning) return
//        _scanResults.value = emptyList()
//        val settings = ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build()
//        scanner.startScan(null, settings, scanCallback)
//        isScanning = true
//    }
//
//    fun stopScan() {
//        if (!isScanning) return
//        scanner.stopScan(scanCallback)
//        isScanning = false
//    }
//
//    fun connect(device: DiscoveredDevice) {
//        stopScan()
//        bleManager = DeviceBleManager(context)
//        bleManager?.connect(device.nativeDevice)
//            ?.retry(3, 100)
//            .useAutoConnect(true)
//            .done { Log.d("AcRemoteRepo", "Connection request sent.") }
//            .fail { _, status -> Log.e("AcRemoteRepo", "Connection failed with status: $status") }
//            .enqueue()
//
//        bleManager?.stateAsFlow()?.onEach { state ->
//            when (state) {
//                is ConnectionState.Connecting -> _connectionStatus.value = ConnectionStatus.CONNECTING
//                is ConnectionState.Ready -> _connectionStatus.value = ConnectionStatus.CONNECTED
//                is ConnectionState.Disconnected -> _connectionStatus.value = ConnectionStatus.DISCONNECTED
//                is ConnectionState.Disconnecting -> _connectionStatus.value = ConnectionStatus.DISCONNECTED
//                is ConnectionState.Failed -> _connectionStatus.value = ConnectionStatus.FAILED
//            }
//        }?.launchIn(CoroutineScope(Dispatchers.Default))
//    }
//
//    fun disconnect() {
//        bleManager?.disconnect()?.enqueue()
//        bleManager = null
//    }
//
//    // Class internal untuk mengelola koneksi
//    private inner class DeviceBleManager(context: Context) : BleManager(context) {
//        override fun getMinLogPriority(): Int = Log.VERBOSE
//        override fun isRequiredServiceSupported(gatt: android.bluetooth.BluetoothGatt): Boolean = true
//        override fun initialize() { /* Inisialisasi service dan characteristic nanti di sini */ }
//        override fun onServicesInvalidated() { /* Handle jika service tidak valid */ }
//    }
//}