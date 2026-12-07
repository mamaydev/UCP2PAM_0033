package com.mamay.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.modeldata.FormHewan
import com.mamay.ternakku.modeldata.Hewan
import com.mamay.ternakku.modeldata.StatusHewan
import com.mamay.ternakku.modeldata.ValidasiForm
import com.mamay.ternakku.modeldata.keForm
import com.mamay.ternakku.modeldata.validasi
import com.mamay.ternakku.repositori.RepositoryHewan
import com.mamay.ternakku.uicontroller.route.DestinasiEdit
import com.mamay.ternakku.viewmodel.state.StatusAksi
import com.mamay.ternakku.viewmodel.state.StatusUi
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    private val idHewan: Int = checkNotNull(
        savedStateHandle[DestinasiEdit.argIdHewan]
    )

    var statusMuat by mutableStateOf<StatusUi<Hewan>>(StatusUi.Loading)
        private set

    var form by mutableStateOf(FormHewan())
        private set

    var sudahCobaSimpan by mutableStateOf(false)
        private set

    var statusSimpan by mutableStateOf<StatusAksi>(StatusAksi.Idle)
        private set

    val validasi: ValidasiForm
        get() = form.validasi()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            statusMuat = StatusUi.Loading
            statusMuat = when (val hasil = repositoryHewan.getSatu(idHewan)) {
                is Hasil.Sukses -> {
                    form = hasil.data.keForm()
                    StatusUi.Success(hasil.data)
                }
                is Hasil.Gagal -> StatusUi.Error(hasil.jenis, hasil.pesanServer)
            }
        }
    }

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
            statusSimpan = when (val hasil = repositoryHewan.ubah(idHewan, form)) {
                is Hasil.Sukses -> StatusAksi.Sukses
                is Hasil.Gagal -> StatusAksi.Gagal(hasil.jenis, hasil.pesanServer)
            }
        }
    }
}
