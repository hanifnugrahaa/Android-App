package com.hanifnugraha.smartremoteac.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// Data class untuk menampung semua state (data) di layar login
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val loginError: String? = null // Menyimpan pesan error
)


@HiltViewModel
class LoginViewModel @Inject constructor() : ViewModel() {

    // StateFlow adalah penampung data modern yang observe oleh UI.
    // _uiState bersifat private agar hanya bisa diubah dari dalam ViewModel ini.
    private val _uiState = MutableStateFlow(LoginUiState())
    // uiState diekspos ke UI agar bisa dibaca (tapi tidak bisa diubah dari luar).
    val uiState = _uiState.asStateFlow()
    private val _navigateToHome = MutableStateFlow(false)
    val navigateToHome = _navigateToHome.asStateFlow()


    // Fungsi ini dipanggil oleh UI setiap teks username berubah
    fun onUsernameChanged(username: String) {
        _uiState.update { currentState ->
            currentState.copy(username = username, loginError = null)
        }
    }

    // Fungsi ini dipanggil oleh UI setiap  teks password berubah
    fun onPasswordChanged(password: String) {
        _uiState.update { currentState ->
            currentState.copy(password = password, loginError = null)
        }
    }



    fun onLoginSuccess() {
        _navigateToHome.value = false
    }

//    // Fungsi ini dipanggil oleh UI saat tombol login ditekan
//    fun login() {
//        val currentState = _uiState.value
//        if (currentState.username == "admin" && currentState.password == "admin") {
//            Log.d("LoginViewModel", "Login Berhasil, navigasi ke RemoteScreen")
//            _uiState.update { it.copy(loginError = null) }
//            _navigateToHome.value = true // Ini akan diobservasi di LoginScreen
//        } else {
//            Log.d("LoginViewModel", "Login Gagal")
//            _uiState.update { it.copy(loginError = "Username atau password salah") }
//        }
//    }

    // Ubah nama state navigasi agar lebih sesuai
    private val _navigateToRemote = MutableStateFlow(false)
    val navigateToRemote = _navigateToRemote.asStateFlow()

    // Ubah fungsi login agar memicu navigasi ke remote
    fun login() {
        val currentState = _uiState.value
        if (currentState.username == "admin" && currentState.password == "admin") {
            Log.d("LoginViewModel", "Login Berhasil, navigasi ke RemoteScreen")
            _uiState.update { it.copy(loginError = null) }
            _navigateToRemote.value = true // Beri sinyal untuk navigasi ke remote
        } else {
            Log.d("LoginViewModel", "Login Gagal")
            _uiState.update { it.copy(loginError = "Username atau password salah") }
        }
    }

    // Reset state navigasi ke remote
    fun onNavigateToRemoteComplete() {
        _navigateToRemote.value = false
    }
}