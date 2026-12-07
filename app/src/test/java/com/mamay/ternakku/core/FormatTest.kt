package com.mamay.ternakku.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FormatTest {

    @Test
    fun angkaMemakaiPemisahRibuanIndonesia() {
        assertEquals("45.000.000", formatAngka(45_000_000))
    }

    @Test
    fun tanggalIsoMenjadiTanggalIndonesia() {
        assertEquals("20 Mei 2023", formatTanggalIso("2023-05-20"))
    }

    @Test
    fun tanggalNullMenjadiNull() {
        assertNull(formatTanggalIso(null))
        assertNull(formatTanggalIso(""))
    }

    @Test
    fun tanggalTidakValidMenjadiNull() {
        assertNull(formatTanggalIso("bukan-tanggal"))
    }

    @Test
    fun konversiMillisDanIsoBolakBalik() {
        val millis = tanggalIsoKeMillis("2024-01-15")
        assertNotNull(millis)
        assertEquals("2024-01-15", millisKeTanggalIso(millis!!))
    }

    @Test
    fun tanggalIsoInvalidMenghasilkanNull() {
        assertNull(tanggalIsoKeMillis("2024-13-01"))
    }
}
