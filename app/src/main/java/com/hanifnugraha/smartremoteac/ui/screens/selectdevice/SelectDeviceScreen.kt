//SelectDeviceScreen.kt
package com.hanifnugraha.smartremoteac.ui.screens.selectdevice

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.hanifnugraha.smartremoteac.R
import com.hanifnugraha.smartremoteac.data.repository.ConnectionStatus
import com.hanifnugraha.smartremoteac.data.repository.DiscoveredDevice
import com.hanifnugraha.smartremoteac.ui.theme.SmartRemoteACTheme
import com.hanifnugraha.smartremoteac.viewmodel.SelectDeviceUiState
import com.hanifnugraha.smartremoteac.viewmodel.SelectDeviceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectDeviceScreen(
    navController: NavController,
    viewModel: SelectDeviceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.connectionStatus) {
        if (uiState.connectionStatus == ConnectionStatus.CONNECTED) {
            navController.navigate("select_ac")
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Set Up Your Device") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.foundDevices.isEmpty() && uiState.connectionStatus != ConnectionStatus.CONNECTING) {
                Text("Scanning for devices...")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.foundDevices) { device ->
                        DeviceItem(
                            deviceName = device.name,
                            onClick = {
                                // Panggil fungsi connect di ViewModel
                                viewModel.connectToDevice(device)
                            }
                        )
                    }
                }
            }

            // Tampilkan loading indicator saat proses connecting
            if (uiState.connectionStatus == ConnectionStatus.CONNECTING) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Connecting...")
                }
            }
        }
    }
}

// --- FUNGSI BARU YANG DITAMBAHKAN ---
@Composable
fun DeviceItem(deviceName: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF47B888))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // NOTE: Pastikan gambar 'ic_remote.png' ada di folder res/drawable Anda
        Image(
            painter = painterResource(id = R.drawable.ic_remote),
            contentDescription = "Remote Icon",
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = deviceName,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
// --- AKHIR FUNGSI BARU ---

@Preview(showBackground = true)
@Composable
fun SelectDeviceScreenPreview() {
    SmartRemoteACTheme {
        // Preview dengan data dummy untuk melihat tampilan DeviceItem
        val dummyState = SelectDeviceUiState(
            foundDevices = listOf(DiscoveredDevice("Smart AC Remote", "00:11:22:33"))
        )
        // Anda perlu sedikit modifikasi untuk preview jika ViewModel butuh parameter
        // Untuk sekarang, kita bisa preview DeviceItem-nya langsung
        DeviceItem(deviceName = "Smart AC Remote Preview", onClick = {})
    }
}