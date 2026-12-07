package com.mamay.ternakku.modeldata

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormHewanTest {

    private fun formValid() = FormHewan(
        nama = "Domba Garut",
        jenis = "Domba",
        tanggalLahir = "2024-01-15",
        hargaTeks = "3500000",
        status = StatusHewan.TERSEDIA
    )

    @Test
    fun formLengkapValid() {
        assertTrue(formValid().validasi().valid)
    }

    @Test
    fun namaKosongTidakValid() {
        val validasi = formValid().copy(nama = "   ").validasi()
        assertFalse(validasi.namaValid)
        assertFalse(validasi.valid)
    }

    @Test
    fun jenisKosongTidakValid() {
        assertFalse(formValid().copy(jenis = "").validasi().jenisValid)
    }

    @Test
    fun hargaNolAtauBukanAngkaTidakValid() {
        assertFalse(formValid().copy(hargaTeks = "0").validasi().hargaValid)
        assertFalse(formValid().copy(hargaTeks = "-5").validasi().hargaValid)
        assertFalse(formValid().copy(hargaTeks = "abc").validasi().hargaValid)
        assertFalse(formValid().copy(hargaTeks = "").validasi().hargaValid)
    }

    @Test
    fun tanggalKosongBoleh() {
        assertTrue(formValid().copy(tanggalLahir = null).validasi().valid)
    }

    @Test
    fun tanggalMasaDepanTidakValid() {
        assertFalse(formValid().copy(tanggalLahir = "2999-01-01").validasi().tanggalValid)
    }

    @Test
    fun namaTerlaluPanjangTidakValid() {
        assertFalse(formValid().copy(nama = "a".repeat(101)).validasi().namaValid)
    }

    @Test
    fun propertiValidasiMenggabungkanSemuaField() {
        val validasi = ValidasiForm(
            namaValid = true,
            jenisValid = false,
            hargaValid = true,
            tanggalValid = true
        )
        assertFalse(validasi.valid)
    }
}
