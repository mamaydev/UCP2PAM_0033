package com.mamay.ternakku.modeldata

/** Pilihan tetap jenis hewan; harus sama dengan daftar di backend. */
val DAFTAR_JENIS = listOf(
    "Sapi",
    "Kambing",
    "Domba",
    "Ayam",
    "Bebek",
    "Kerbau",
    "Kuda"
)

fun jenisHewanValid(nilai: String): Boolean = nilai.trim() in DAFTAR_JENIS
