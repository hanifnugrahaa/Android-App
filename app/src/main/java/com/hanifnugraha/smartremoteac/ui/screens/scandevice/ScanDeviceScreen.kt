package com.hanifnugraha.smartremoteac.ui.screens.scandevice

import android.Manifest
import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.hanifnugraha.smartremoteac.ui.theme.SmartRemoteACTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.delay

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanDeviceScreen(navController: NavController) {
    // Daftar izin yang kita butuhkan
    val permissionsToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        listOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
        )
    } else {
        listOf(
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    // State untuk mengelola permintaan izin
    val permissionState = rememberMultiplePermissionsState(permissions = permissionsToRequest)

    // LaunchedEffect untuk meminta izin saat layar pertama kali muncul
    LaunchedEffect(key1 = true) {
        if (!permissionState.allPermissionsGranted) {
            permissionState.launchMultiplePermissionRequest()
        }
    }

    Scaffold { innerPadding ->
        // Tampilkan UI berdasarkan status izin
        if (permissionState.allPermissionsGranted) {
            // Jika izin diberikan, tampilkan layar pencarian
            SearchingContent(navController = navController)
        } else {
            // Jika izin ditolak, tampilkan pesan
            PermissionDeniedContent(
                onGrantPermissionClick = { permissionState.launchMultiplePermissionRequest() },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun SearchingContent(navController: NavController) {
    // Simulasi pencarian perangkat selama 3 detik
    LaunchedEffect(key1 = Unit) {
        // TODO: Mulai scan BLE di sini
        delay(3000)
        navController.navigate("select_device")
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(scale)
                    .clip(CircleShape)
                    .background(Color(0xFF47B888))
            )
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Searching Icon",
                modifier = Modifier.size(80.dp),
                tint = Color.White
            )
        }

        Text(
            text = "Searching...",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 48.dp)
        )
    }
}

@Composable
fun PermissionDeniedContent(onGrantPermissionClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Izin Diperlukan", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Aplikasi ini memerlukan izin Bluetooth dan Lokasi untuk menemukan perangkat AC Controller Anda.")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onGrantPermissionClick) {
            Text("Berikan Izin")
        }
    }
}


@Preview(showBackground = true)
@Composable
fun ScanDeviceScreenPreview() {
    SmartRemoteACTheme {
        ScanDeviceScreen(navController = rememberNavController())
    }
}