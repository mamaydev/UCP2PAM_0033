package com.mamay.ternakku.modeldata

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggalLahir: String?,
    val harga: Int,
    val status: StatusHewan
)

fun DataHewan.keHewan(): Hewan = Hewan(
    id = id,
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir?.takeIf { it.isNotBlank() },
    harga = harga,
    status = StatusHewan.dariApi(status)
)
