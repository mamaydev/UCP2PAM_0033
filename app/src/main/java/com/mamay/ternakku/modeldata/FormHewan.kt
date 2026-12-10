package com.mamay.ternakku.modeldata

import com.mamay.ternakku.core.Validasi

const val NAMA_MAKS = 100
const val HARGA_MAKS = 1_000_000_000

data class FormHewan(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String? = null,
    val hargaTeks: String = "",
    val status: StatusHewan = StatusHewan.TERSEDIA
)

data class ValidasiForm(
    val namaValid: Boolean = true,
    val jenisValid: Boolean = true,
    val hargaValid: Boolean = true,
    val tanggalValid: Boolean = true
) {
    val valid: Boolean get() = namaValid && jenisValid && hargaValid && tanggalValid
}

fun FormHewan.validasi(): ValidasiForm {
    val namaBersih = nama.trim()
    val jenisBersih = jenis.trim()
    val harga = hargaTeks.trim().toIntOrNull()
    return ValidasiForm(
        namaValid = namaBersih.isNotEmpty() &&
            namaBersih.length <= NAMA_MAKS &&
            Validasi.namaHewanValid(namaBersih),
        jenisValid = jenisHewanValid(jenisBersih),
        hargaValid = harga != null && harga in 1..HARGA_MAKS,
        tanggalValid = tanggalLahir == null || Validasi.tanggalValid(tanggalLahir)
    )
}

fun FormHewan.toBodyHewan(): BodyHewan = BodyHewan(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir?.takeIf { it.isNotBlank() },
    harga = hargaTeks.trim().toIntOrNull() ?: 0,
    status = status.nilaiApi.ifBlank { StatusHewan.TERSEDIA.nilaiApi }
)

fun Hewan.keForm(): FormHewan = FormHewan(
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir,
    hargaTeks = harga.toString(),
    status = if (status == StatusHewan.TIDAK_DIKENAL) StatusHewan.TERSEDIA else status
)
