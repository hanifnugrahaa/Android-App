package com.hanifnugraha.smartremoteac.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale // Import yang dibutuhkan
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.hanifnugraha.smartremoteac.R
import com.hanifnugraha.smartremoteac.ui.theme.SmartRemoteACTheme
import com.hanifnugraha.smartremoteac.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    navController: NavController, // Tambahkan NavController untuk navigasi nanti
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Gambar latar belakang
        androidx.compose.foundation.Image(
            painter = painterResource(id = R.drawable.livingroom_background),
            contentDescription = "Latar belakang home screen",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Column utama dengan konten
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            GreetingSection(name = uiState.userName)
            Spacer(modifier = Modifier.height(24.dp))
            AcStatusCard(
                temperature = uiState.currentTemperature,
                mode = uiState.currentMode,
                onClick = { /* Nanti akan navigasi ke ControlScreen */ }
            )
            Spacer(modifier = Modifier.height(24.dp))
            DeviceSectionHeader(deviceCount = uiState.deviceCount)
            Spacer(modifier = Modifier.height(16.dp))
            UsageGraphCard(usageData = uiState.electricityUsage)
        }
    }
}


@Composable
fun GreetingSection(name: String) {

    Column {
        Text(
            text = "Hello, $name!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Good to see you again",
            fontSize = 16.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun AcStatusCard(temperature: Int, mode: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E).copy(alpha = 0.8f)) // Diberi sedikit transparansi
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Air Conditioner", color = Color.White, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "$temperature°C",
                color = Color(0xFF6AE2A6),
                fontSize = 60.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AcUnit,
                    contentDescription = "AC Mode",
                    tint = Color(0xFF6AE2A6)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(mode, color = Color(0xFF6AE2A6), fontSize = 18.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun DeviceSectionHeader(deviceCount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$deviceCount Devices",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "See all",
            color = Color(0xFF6AE2A6),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun UsageGraphCard(usageData: List<Float>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E).copy(alpha = 0.8f)) // Diberi sedikit transparansi
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Usage electricity", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                val maxUsage = usageData.maxOrNull() ?: 1f
                usageData.forEach { data ->
                    val barHeight = (data / maxUsage).coerceIn(0.05f, 1f) // Pastikan bar punya tinggi minimum
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                            .fillMaxHeight(fraction = barHeight)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(Color(0xFF6AE2A6))
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    SmartRemoteACTheme {
        // Kita butuh NavController palsu untuk preview
        HomeScreen(navController = rememberNavController())
    }
}