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
        assertTrue(Validasi.emailValid("uji.register.0808@ternakku.local"))
        assertTrue(Validasi.emailValid("user@mail.contoh.co.id"))
    }

    @Test
    fun emailTidakValid() {
        assertFalse(Validasi.emailValid(""))
        assertFalse(Validasi.emailValid("demo"))
        assertFalse(Validasi.emailValid("demo@"))
        assertFalse(Validasi.emailValid("demo@ternakku"))
        assertFalse(Validasi.emailValid("demo ternak@x.y"))
        // Kasus yang sebelumnya lolos regex klien tetapi ditolak server.
        assertFalse(Validasi.emailValid("a@b..c"))
        assertFalse(Validasi.emailValid("a@b.c"))
        assertFalse(Validasi.emailValid(".a@b.c"))
        assertFalse(Validasi.emailValid("a@-b.c"))
        assertFalse(Validasi.emailValid("a@b_c.d"))
        // Melebihi batas panjang RFC.
        assertFalse(
            Validasi.emailValid(
                "a".repeat(64) + "@" + "b".repeat(63) + "." +
                    "c".repeat(63) + "." + "d".repeat(63) + ".local"
            )
        )
    }

    @Test
    fun emailRegistrasiHanyaDomainDiizinkan() {
        assertTrue(Validasi.emailRegistrasiValid("toko@gmail.com"))
        assertTrue(Validasi.emailRegistrasiValid("toko@yahoo.com"))
        assertTrue(Validasi.emailRegistrasiValid("toko@yahoo.co.id"))
        assertTrue(Validasi.emailRegistrasiValid("toko@icloud.com"))
        assertFalse(Validasi.emailRegistrasiValid("demo@ternakku.local"))
        assertFalse(Validasi.emailRegistrasiValid("toko@gmai.com"))
        assertFalse(Validasi.emailRegistrasiValid("toko@outlook.com"))
    }

    @Test
    fun usernameValidMinimalTigaTanpaSpasi() {
        assertTrue(Validasi.usernameValid("demoternak"))
        assertTrue(Validasi.usernameValid("  abc  "))
        assertTrue(Validasi.usernameValid("a".repeat(50)))
        assertTrue(Validasi.usernameValid("Peternak01"))
    }

    @Test
    fun usernameTidakValid() {
        assertFalse(Validasi.usernameValid(""))
        assertFalse(Validasi.usernameValid("ab"))
        assertFalse(Validasi.usernameValid("dua kata"))
        assertFalse(Validasi.usernameValid("a".repeat(51)))
        assertFalse(Validasi.usernameValid("user_1"))
        assertFalse(Validasi.usernameValid("user-1"))
        assertFalse(Validasi.usernameValid("%$#@"))
    }

    @Test
    fun namaHewanHanyaHurufAngkaDanSpasi() {
        assertTrue(Validasi.namaHewanValid("Sapi Limousin"))
        assertTrue(Validasi.namaHewanValid("Domba2"))
        assertFalse(Validasi.namaHewanValid("Sapi@Rumah"))
        assertFalse(Validasi.namaHewanValid("Sapi_Rumah"))
        assertFalse(Validasi.namaHewanValid("Sapi & Domba"))
        assertFalse(Validasi.namaHewanValid(""))
    }

    @Test
    fun passwordValidMinimalEnam() {
        assertTrue(Validasi.passwordValid("123456"))
        assertFalse(Validasi.passwordValid("12345"))
        assertFalse(Validasi.passwordValid(""))
    }

    @Test
    fun passwordHanyaSpasiTidakValid() {
        assertFalse(Validasi.passwordValid("        "))
    }

    @Test
    fun passwordDibatasi72Byte() {
        assertTrue(Validasi.passwordValid("a".repeat(72)))
        assertFalse(Validasi.passwordValid("a".repeat(73)))
        assertTrue(Validasi.passwordValid("é".repeat(36)))
        assertFalse(Validasi.passwordValid("é".repeat(37)))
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

    @Test
    fun tanggalNonKanonikTidakValid() {
        assertFalse(Validasi.tanggalValid("2023-1-5"))
        assertFalse(Validasi.tanggalValid("2023-05-20xyz"))
        assertFalse(Validasi.tanggalValid("2023-05-20T10:00:00Z"))
        assertFalse(Validasi.tanggalValid("2023-05-20 "))
    }
}
