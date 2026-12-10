package com.mamay.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.modeldata.Hewan
import com.mamay.ternakku.repositori.RepositoryHewan
import com.mamay.ternakku.viewmodel.state.StatusUi
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    var status by mutableStateOf<StatusUi<List<Hewan>>>(StatusUi.Loading)
        private set

    var kueri by mutableStateOf("")
        private set

    val daftarTampil: List<Hewan>
        get() {
            val data = (status as? StatusUi.Success)?.data.orEmpty()
            val cari = kueri.trim()
            return if (cari.isEmpty()) {
                data
            } else {
                data.filter {
                    it.nama.contains(cari, ignoreCase = true) ||
                        it.jenis.contains(cari, ignoreCase = true)
                }
            }
        }

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            status = StatusUi.Loading
            status = when (val hasil = repositoryHewan.getSemua()) {
                is Hasil.Sukses -> StatusUi.Success(hasil.data)
                is Hasil.Gagal -> StatusUi.Error(hasil.jenis, hasil.pesanServer)
            }
        }
    }

    fun ubahKueri(nilai: String) {
        kueri = nilai.filter { it.isLetterOrDigit() || it == ' ' }
    }
}
