//RemoteTestScreen.kt
package com.hanifnugraha.smartremoteac.ui.screens.remotetest

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.hanifnugraha.smartremoteac.ui.theme.SmartRemoteACTheme
import com.hanifnugraha.smartremoteac.viewmodel.RemoteTestUiState
import com.hanifnugraha.smartremoteac.viewmodel.RemoteTestViewModel
import com.hanifnugraha.smartremoteac.viewmodel.TestStage

@Composable
fun RemoteTestScreen(
    navController: NavController,
    viewModel: RemoteTestViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.navigateToRemote) {
        if (uiState.navigateToRemote) {
            navController.navigate("remote/${uiState.brandName}") {
                popUpTo("add_device") { inclusive = true }
            }
            viewModel.onNavigationComplete()
        }
    }

    // Menentukan aksi tombol "Ya" berdasarkan tahapan
    val onConfirmAction = when (uiState.testStage) {
        TestStage.AWAITING_FIRST_RESPONSE -> viewModel::onFirstConfirm
        TestStage.AWAITING_OFF_CONFIRMATION -> viewModel::onSecondConfirm // FIX: Memperbaiki typo nama stage
        else -> ({})
    }

    RemoteTestScreenContent(
        navController = navController,
        uiState = uiState,
        onNext = viewModel::nextConfiguration,
        onPrevious = viewModel::previousConfiguration,
        onPowerClick = viewModel::onPowerClick,
        onConfirmResponse = onConfirmAction,
        onDenyResponse = viewModel::onDenyResponse
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteTestScreenContent(
    navController: NavController,
    uiState: RemoteTestUiState,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onPowerClick: () -> Unit,
    onConfirmResponse: () -> Unit,
    onDenyResponse: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(uiState.brandName) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 32.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val isConfigured = uiState.testStage == TestStage.CONFIGURED

            // Teks instruksi dinamis
            val instructionText = when (uiState.testStage) {
                TestStage.AWAITING_FIRST_RESPONSE -> "Arahkan remote ke AC dan ketuk tombol. Pastikan AC merespons."
                TestStage.AWAITING_OFF_CONFIRMATION -> "Bagus! Sekarang, tekan lagi tombol Power untuk mematikan AC."
                TestStage.CONFIGURED -> "Konfigurasi berhasil! Ketuk tombol Power untuk melanjutkan."
            }

            Text(
                text = instructionText,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Teks progres hanya tampil saat pengujian
            AnimatedVisibility(visible = !isConfigured) {
                Text(
                    text = "Memeriksa konfigurasi yang tersedia ${uiState.currentConfig}/${uiState.totalConfigs}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.weight(1f)) // Spacer untuk mendorong konten ke tengah

            // Barisan tombol Power dan panah
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // ... (Kode Box untuk tombol Previous, Power, dan Next tidak berubah)
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (uiState.currentConfig > 1) {
                        IconButton(onClick = onPrevious, enabled = !isConfigured) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Previous")
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    LargeFloatingActionButton(onClick = onPowerClick, shape = CircleShape, containerColor = Color(0xFF1FDE8F)) {
                        Icon(Icons.Default.PowerSettingsNew, "Power", modifier = Modifier.size(48.dp), tint = Color.White)
                    }
                }
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    IconButton(onClick = onNext, enabled = !isConfigured) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, "Next")
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            val powerLabelText = if (isConfigured) "Selesai" else "Daya/Dingin/Otomatis"
            Text(
                text = powerLabelText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isConfigured) Color(0xFF1FDE8F) else Color.Gray
            )

            Spacer(modifier = Modifier.weight(1f)) // Spacer untuk mendorong konten ke tengah

            // REVISI: Tombol konfirmasi Ya/Tidak muncul di sini, BUKAN pop-up
            AnimatedVisibility(visible = uiState.isConfirmationSheetVisible) {
                ConfirmationButtons(
                    question = if (uiState.testStage == TestStage.AWAITING_FIRST_RESPONSE) "Perangkat merespons?" else "Apakah AC mati?",
                    onDeny = onDenyResponse,
                    onConfirm = onConfirmResponse
                )
            }
        }
    }
}


// Composable BARU untuk tombol konfirmasi
@Composable
fun ConfirmationButtons(question: String, onDeny: () -> Unit, onConfirm: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = question, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(0.8f),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(onClick = onDeny, modifier = Modifier.weight(1f).height(50.dp)) { Text("Tidak") }
            Button(onClick = onConfirm, modifier = Modifier.weight(1f).height(50.dp)) { Text("Ya") }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun RemoteTestScreenPreview() {
    SmartRemoteACTheme {
        RemoteTestScreenContent(
            navController = rememberNavController(),
            uiState = RemoteTestUiState(brandName = "Panasonic", currentConfig = 2, isConfirmationSheetVisible = true),
            onNext = {},
            onPrevious = {},
            onPowerClick = {},
            onConfirmResponse = {},
            onDenyResponse = {}
        )
    }
}