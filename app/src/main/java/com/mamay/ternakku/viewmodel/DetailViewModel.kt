package com.mamay.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.modeldata.Hewan
import com.mamay.ternakku.repositori.RepositoryHewan
import com.mamay.ternakku.uicontroller.route.DestinasiDetail
import com.mamay.ternakku.viewmodel.state.StatusAksi
import com.mamay.ternakku.viewmodel.state.StatusUi
import kotlinx.coroutines.launch

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    private val idHewan: Int = checkNotNull(
        savedStateHandle[DestinasiDetail.argIdHewan]
    )

    var status by mutableStateOf<StatusUi<Hewan>>(StatusUi.Loading)
        private set

    var statusHapus by mutableStateOf<StatusAksi>(StatusAksi.Idle)
        private set

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            status = StatusUi.Loading
            status = when (val hasil = repositoryHewan.getSatu(idHewan)) {
                is Hasil.Sukses -> StatusUi.Success(hasil.data)
                is Hasil.Gagal -> StatusUi.Error(hasil.jenis, hasil.pesanServer)
            }
        }
    }

    fun hapus() {
        if (statusHapus is StatusAksi.Memproses) return
        viewModelScope.launch {
            statusHapus = StatusAksi.Memproses
            statusHapus = when (val hasil = repositoryHewan.hapus(idHewan)) {
                is Hasil.Sukses -> StatusAksi.Sukses
                is Hasil.Gagal -> StatusAksi.Gagal(hasil.jenis, hasil.pesanServer)
            }
        }
    }
}
