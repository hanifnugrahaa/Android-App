//package com.hanifnugraha.smartremoteac.ui.screens.adddevice
//
//import android.Manifest
//import android.util.Log
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonDefaults
//import androidx.compose.material3.Text
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.shadow
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.hilt.navigation.compose.hiltViewModel
//import androidx.navigation.NavController
//import androidx.navigation.compose.rememberNavController
//import com.hanifnugraha.smartremoteac.R
//import com.hanifnugraha.smartremoteac.ui.theme.SmartRemoteACTheme
//
//@Composable
//fun AddDeviceScreen(
//    navController: NavController,
//    // Kita akan butuh ViewModel untuk mengakses Repository
//    viewModel: AddDeviceViewModel = hiltViewModel()
//) {
//    // --- BAGIAN BARU: Logika untuk meminta izin ---
//    val permissionLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.RequestMultiplePermissions()
//    ) { permissions ->
//        val allPermissionsGranted = permissions.values.all { it }
//        if (allPermissionsGranted) {
//            Log.d("AddDeviceScreen", "Semua izin diberikan, memulai scan...")
//            // Panggil fungsi scan dari ViewModel
//            viewModel.startScanning()
//        } else {
//            Log.e("AddDeviceScreen", "Izin ditolak.")
//            // Tampilkan pesan ke pengguna bahwa izin dibutuhkan
//        }
//    }
//
//    // Daftar izin yang kita butuhkan
//    val permissions = arrayOf(
//        Manifest.permission.BLUETOOTH_SCAN,
//        Manifest.permission.BLUETOOTH_CONNECT,
//        Manifest.permission.ACCESS_FINE_LOCATION
//    )
//    // --- AKHIR BAGIAN BARU ---
//
//
//    Box(
//        modifier = Modifier.fillMaxSize()
//    ) {
//        Image(
//            painter = painterResource(id = R.drawable.login_background),
//            contentDescription = "Latar belakang",
//            modifier = Modifier.fillMaxSize(),
//            contentScale = ContentScale.Crop
//        )
//
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(horizontal = 32.dp),
//            verticalArrangement = Arrangement.Center,
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Text(
//                text = "LOGO",
//                fontSize = 64.sp,
//                fontWeight = FontWeight.ExtraBold,
//                color = Color.Black,
//            )
//            Spacer(modifier = Modifier.height(96.dp))
//            Text(
//                text = "Welcome,\nAutomatic AC Controller",
//                fontSize = 26.sp,
//                fontWeight = FontWeight.ExtraBold,
//                color = Color(0xFF328663),
//                textAlign = TextAlign.Start,
//                lineHeight = 36.sp
//            )
//            Spacer(modifier = Modifier.height(32.dp))
//            Button(
//                // --- BAGIAN YANG DIUBAH: onClick sekarang meminta izin ---
//                onClick = { permissionLauncher.launch(permissions) },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(50.dp)
//                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(25.dp)),
//                shape = RoundedCornerShape(25.dp),
//                colors = ButtonDefaults.buttonColors(
//                    containerColor = Color(0xFF47B888),
//                    contentColor = Color.White
//                )
//            ) {
//                Text(text = "Add Device", fontWeight = FontWeight.Bold, fontSize = 16.sp)
//            }
//        }
//    }
//
//    // --- BAGIAN BARU: Mengamati hasil scan dari ViewModel ---
//    val scanResults by viewModel.scanResults.collectAsState()
//
//    // LaunchedEffect digunakan untuk memproses hasil scan tanpa memblokir UI.
//    // Ini akan berjalan setiap kali `scanResults` berubah.
//    LaunchedEffect(scanResults) {
//        if (scanResults.isNotEmpty()) {
//            Log.d("AddDeviceScreen", "Hasil Scan Terbaru: ${scanResults.map { it.name ?: "Tanpa Nama" }}")
//            // Nanti, di sini kita akan menampilkan hasil scan ke UI.
//            // Untuk sekarang, cukup Logcat saja.
//        }
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun AddDevicePreview() {
//    SmartRemoteACTheme {
//        AddDeviceScreen(navController = rememberNavController())
//    }
//}