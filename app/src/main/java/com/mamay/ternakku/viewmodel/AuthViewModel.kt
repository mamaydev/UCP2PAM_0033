package com.mamay.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.Validasi
import com.mamay.ternakku.repositori.RepositoryAuth
import com.mamay.ternakku.repositori.SesiRepository
import com.mamay.ternakku.viewmodel.state.StatusAksi
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val sesiRepository: SesiRepository
) : ViewModel() {

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var emailError by mutableStateOf(false)
        private set

    var passwordError by mutableStateOf(false)
        private set

    var status by mutableStateOf<StatusAksi>(StatusAksi.Idle)
        private set

    fun ubahEmail(nilai: String) {
        email = nilai
        emailError = false
    }

    fun ubahPassword(nilai: String) {
        password = nilai
        passwordError = false
    }

    fun masuk() {
        if (status is StatusAksi.Memproses) return

        val emailValid = Validasi.emailValid(email)
        val passwordValid = password.isNotBlank() && !Validasi.passwordTerlaluPanjang(password)
        emailError = !emailValid
        passwordError = !passwordValid
        if (!emailValid || !passwordValid) return

        viewModelScope.launch {
            status = StatusAksi.Memproses
            when (val hasil = repositoryAuth.login(email, password)) {
                is Hasil.Sukses -> {
                    sesiRepository.simpanSesi(hasil.data.token, hasil.data.username)
                    status = StatusAksi.Sukses
                }
                is Hasil.Gagal -> {
                    status = StatusAksi.Gagal(hasil.jenis, hasil.pesanServer)
                }
            }
        }
    }
}
