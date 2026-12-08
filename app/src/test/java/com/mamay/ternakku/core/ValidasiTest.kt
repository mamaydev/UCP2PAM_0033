package com.mamay.ternakku.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ValidasiTest {

    @Test
    fun emailValid() {
        assertTrue(Validasi.emailValid("demo@ternakku.local"))
        assertTrue(Validasi.emailValid("  demo@ternakku.local  "))
    }

    @Test
    fun emailTidakValid() {
        assertFalse(Validasi.emailValid(""))
        assertFalse(Validasi.emailValid("demo"))
        assertFalse(Validasi.emailValid("demo@"))
        assertFalse(Validasi.emailValid("demo@ternakku"))
        assertFalse(Validasi.emailValid("demo ternak@x.y"))
    }

    @Test
    fun usernameValidMinimalTigaTanpaSpasi() {
        assertTrue(Validasi.usernameValid("demoternak"))
        assertTrue(Validasi.usernameValid("  abc  "))
    }

    @Test
    fun usernameTidakValid() {
        assertFalse(Validasi.usernameValid(""))
        assertFalse(Validasi.usernameValid("ab"))
        assertFalse(Validasi.usernameValid("dua kata"))
    }

    @Test
    fun passwordValidMinimalDelapan() {
        assertTrue(Validasi.passwordValid("12345678"))
        assertFalse(Validasi.passwordValid("1234567"))
        assertFalse(Validasi.passwordValid(""))
    }

    @Test
    fun tanggalMasaLaluValid() {
        assertTrue(Validasi.tanggalValid("2023-05-20"))
    }

    @Test
    fun tanggalHariIniValid() {
        val hariIni = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        assertTrue(Validasi.tanggalValid(hariIni))
    }

    @Test
    fun tanggalMasaDepanTidakValid() {
        assertFalse(Validasi.tanggalValid("2999-01-01"))
    }

    @Test
    fun tanggalFormatSalahTidakValid() {
        assertFalse(Validasi.tanggalValid("2023-13-01"))
        assertFalse(Validasi.tanggalValid("20-05-2023"))
        assertFalse(Validasi.tanggalValid(""))
    }
}
