package com.mamay.ternakku.viewmodel.state

import com.mamay.ternakku.core.JenisGalat

sealed interface StatusUi<out T> {
    data object Loading : StatusUi<Nothing>
    data class Success<T>(val data: T) : StatusUi<T>
    data class Error(
        val jenis: JenisGalat,
        val pesanServer: String? = null
    ) : StatusUi<Nothing>
}
