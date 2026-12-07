package com.mamay.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.modeldata.FormHewan
import com.mamay.ternakku.modeldata.StatusHewan
import com.mamay.ternakku.modeldata.ValidasiForm
import com.mamay.ternakku.modeldata.validasi
import com.mamay.ternakku.repositori.RepositoryHewan
import com.mamay.ternakku.viewmodel.state.StatusAksi
import kotlinx.coroutines.launch

class EntryViewModel(
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    var form by mutableStateOf(FormHewan())
        private set

    var sudahCobaSimpan by mutableStateOf(false)
        private set

    var statusSimpan by mutableStateOf<StatusAksi>(StatusAksi.Idle)
        private set

    val validasi: ValidasiForm
        get() = form.validasi()

    fun ubahNama(nilai: String) {
        form = form.copy(nama = nilai)
    }

    fun ubahJenis(nilai: String) {
        form = form.copy(jenis = nilai)
    }

    fun ubahTanggal(nilai: String?) {
        form = form.copy(tanggalLahir = nilai)
    }

    fun ubahHarga(nilai: String) {
        form = form.copy(hargaTeks = nilai)
    }

    fun ubahStatus(nilai: StatusHewan) {
        form = form.copy(status = nilai)
    }

    fun simpan() {
        if (statusSimpan is StatusAksi.Memproses) return
        sudahCobaSimpan = true
        if (!validasi.valid) return

        viewModelScope.launch {
            statusSimpan = StatusAksi.Memproses
            statusSimpan = when (val hasil = repositoryHewan.tambah(form)) {
                is Hasil.Sukses -> StatusAksi.Sukses
                is Hasil.Gagal -> StatusAksi.Gagal(hasil.jenis, hasil.pesanServer)
            }
        }
    }
}
