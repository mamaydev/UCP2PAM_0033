package com.mamay.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.Validasi
import com.mamay.ternakku.repositori.RepositoryAuth
import com.mamay.ternakku.viewmodel.state.StatusAksi
import kotlinx.coroutines.launch

class DaftarViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var username by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var konfirmasiPassword by mutableStateOf("")
        private set

    var usernameError by mutableStateOf(false)
        private set

    var emailError by mutableStateOf(false)
        private set

    var passwordError by mutableStateOf(false)
        private set

    var konfirmasiError by mutableStateOf(false)
        private set

    var status by mutableStateOf<StatusAksi>(StatusAksi.Idle)
        private set

    fun ubahUsername(nilai: String) {
        username = nilai
        usernameError = false
        resetStatusGalat()
    }

    fun ubahEmail(nilai: String) {
        email = nilai
        emailError = false
        resetStatusGalat()
    }

    fun ubahPassword(nilai: String) {
        password = nilai
        passwordError = false
        resetStatusGalat()
    }

    fun ubahKonfirmasiPassword(nilai: String) {
        konfirmasiPassword = nilai
        konfirmasiError = false
        resetStatusGalat()
    }

    fun daftar() {
        if (status is StatusAksi.Memproses) return

        val usernameValid = Validasi.usernameValid(username)
        val emailValid = Validasi.emailRegistrasiValid(email)
        val passwordValid = Validasi.passwordValid(password)
        val konfirmasiValid = konfirmasiPassword.isNotBlank() &&
            konfirmasiPassword == password

        usernameError = !usernameValid
        emailError = !emailValid
        passwordError = !passwordValid
        konfirmasiError = !konfirmasiValid

        if (!usernameValid || !emailValid || !passwordValid || !konfirmasiValid) return

        viewModelScope.launch {
            status = StatusAksi.Memproses
            when (val hasil = repositoryAuth.daftar(username.trim(), email.trim(), password)) {
                is Hasil.Sukses -> status = StatusAksi.Sukses
                is Hasil.Gagal -> status = StatusAksi.Gagal(hasil.jenis, hasil.pesanServer)
            }
        }
    }

    private fun resetStatusGalat() {
        if (status is StatusAksi.Gagal) status = StatusAksi.Idle
    }
}
