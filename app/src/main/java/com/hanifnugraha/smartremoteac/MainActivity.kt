// MainActivity.kt
package com.hanifnugraha.smartremoteac

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.hanifnugraha.smartremoteac.ui.navigation.AppNavigation
import dagger.hilt.android.AndroidEntryPoint
import com.hanifnugraha.smartremoteac.ui.theme.SmartRemoteACTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartRemoteACTheme {
                AppNavigation() // Panggil fungsi navigasi utama kita
            }
        }
    }
}

