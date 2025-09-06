//AddDeviceScreen.kt
package com.hanifnugraha.smartremoteac.ui.screens.adddevice

// --- PERUBAHAN --- (Import untuk permission launcher sudah tidak dibutuhkan di sini)
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.hanifnugraha.smartremoteac.ui.theme.SmartRemoteACTheme
import com.hanifnugraha.smartremoteac.R

@Composable
fun AddDeviceScreen(
    navController: NavController // Parameter ini sudah benar
) {

    // Sekarang kita cek versi Android sebelum menentukan izin apa yang akan diminta
    val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        // Untuk Android 12 (API 31) dan lebih baru
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT
        )
    } else {
        // Untuk Android 11 (API 30) dan lebih lama
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        // Cek apakah semua izin yang DIMINTA telah diberikan
        val allPermissionsGranted = permissionsMap.values.all { it }
        if (allPermissionsGranted) {
            navController.navigate("select_device")
        } else {
            // Handle izin ditolak
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(id = R.drawable.login_background),
            contentDescription = "Latar belakang",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "LOGO",
                fontSize = 64.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,

                )
            Spacer(modifier = Modifier.height(96.dp))
            Text(
                text = "Welcome,\nAutomatic AC Controller",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF328663),
                textAlign = TextAlign.Start,
                lineHeight = 36.sp
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { permissionLauncher.launch(permissions) }, // Ini sudah benar
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(25.dp)),
                shape = RoundedCornerShape(25.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF47B888),
                    contentColor = Color.White
                )
            ) {
                Text(text = "Add Device", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddDevicePreview() {
    SmartRemoteACTheme {
        // --- PERUBAHAN --- (onClick di preview sekarang kosong)
        AddDeviceScreen(navController = rememberNavController())
    }
}