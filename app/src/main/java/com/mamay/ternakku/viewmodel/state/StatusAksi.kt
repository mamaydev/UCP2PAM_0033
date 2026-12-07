package com.mamay.ternakku.viewmodel.state

import com.mamay.ternakku.core.JenisGalat

sealed interface StatusAksi {
    data object Idle : StatusAksi
    data object Memproses : StatusAksi
    data object Sukses : StatusAksi
    data class Gagal(
        val jenis: JenisGalat,
        val pesanServer: String? = null
    ) : StatusAksi
}
