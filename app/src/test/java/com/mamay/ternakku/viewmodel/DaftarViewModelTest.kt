package com.mamay.ternakku.viewmodel

import com.mamay.ternakku.MainDispatcherRule
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.fakes.FakeRepositoryAuth
import com.mamay.ternakku.viewmodel.state.StatusAksi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DaftarViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeRepositoryAuth
    private lateinit var viewModel: DaftarViewModel

    @Before
    fun setUp() {
        repository = FakeRepositoryAuth()
        viewModel = DaftarViewModel(repository)
    }

    private fun isiFormValid() {
        viewModel.ubahUsername("ujiregister")
        viewModel.ubahEmail("uji.register@gmail.com")
        viewModel.ubahPassword("Register123")
        viewModel.ubahKonfirmasiPassword("Register123")
    }

    @Test
    fun fieldKosongMenampilkanSemuaErrorTanpaMemanggilRepository() {
        viewModel.daftar()

        assertTrue(viewModel.usernameError)
        assertTrue(viewModel.emailError)
        assertTrue(viewModel.passwordError)
        assertTrue(viewModel.konfirmasiError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun usernameKurangTigaKarakterMenampilkanError() {
        isiFormValid()
        viewModel.ubahUsername("ab")

        viewModel.daftar()

        assertTrue(viewModel.usernameError)
        assertFalse(viewModel.emailError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun usernameDenganSpasiMenampilkanError() {
        isiFormValid()
        viewModel.ubahUsername("dua kata")

        viewModel.daftar()

        assertTrue(viewModel.usernameError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun usernameDenganSimbolMenampilkanError() {
        isiFormValid()
        viewModel.ubahUsername("user_1")

        viewModel.daftar()

        assertTrue(viewModel.usernameError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun emailDomainTidakDiizinkanMenampilkanError() {
        isiFormValid()
        viewModel.ubahEmail("uji.register@ternakku.local")

        viewModel.daftar()

        assertTrue(viewModel.emailError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun emailTidakValidMenampilkanError() {
        isiFormValid()
        viewModel.ubahEmail("bukan-email")

        viewModel.daftar()

        assertTrue(viewModel.emailError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun passwordKurangEnamKarakterMenampilkanError() {
        isiFormValid()
        viewModel.ubahPassword("12345")
        viewModel.ubahKonfirmasiPassword("12345")

        viewModel.daftar()

        assertTrue(viewModel.passwordError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun usernameTerlaluPanjangMenampilkanError() {
        isiFormValid()
        viewModel.ubahUsername("a".repeat(51))

        viewModel.daftar()

        assertTrue(viewModel.usernameError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun passwordHanyaSpasiMenampilkanError() {
        isiFormValid()
        viewModel.ubahPassword("        ")
        viewModel.ubahKonfirmasiPassword("        ")

        viewModel.daftar()

        assertTrue(viewModel.passwordError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun passwordTerlaluPanjangMenampilkanError() {
        isiFormValid()
        viewModel.ubahPassword("a".repeat(73))
        viewModel.ubahKonfirmasiPassword("a".repeat(73))

        viewModel.daftar()

        assertTrue(viewModel.passwordError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun konfirmasiTidakCocokMenampilkanError() {
        isiFormValid()
        viewModel.ubahKonfirmasiPassword("Berbeda123")

        viewModel.daftar()

        assertTrue(viewModel.konfirmasiError)
        assertEquals(0, repository.jumlahDaftar)
    }

    @Test
    fun daftarSuksesMemanggilRepositoryDenganNilaiTrim() = runTest {
        viewModel.ubahUsername("  ujiregister  ")
        viewModel.ubahEmail("  uji.register@gmail.com  ")
        viewModel.ubahPassword("Register123")
        viewModel.ubahKonfirmasiPassword("Register123")

        viewModel.daftar()

        assertTrue(viewModel.status is StatusAksi.Sukses)
        assertEquals(1, repository.jumlahDaftar)
        assertEquals("ujiregister", repository.usernameDaftar)
        assertEquals("uji.register@gmail.com", repository.emailDaftar)
        assertEquals("Register123", repository.passwordDaftar)
    }

    @Test
    fun validasiServerMempertahankanPesan() = runTest {
        repository.hasilDaftar = Hasil.Gagal(JenisGalat.VALIDASI, "Email sudah digunakan")
        isiFormValid()

        viewModel.daftar()

        val status = viewModel.status as StatusAksi.Gagal
        assertEquals(JenisGalat.VALIDASI, status.jenis)
        assertEquals("Email sudah digunakan", status.pesanServer)
    }

    @Test
    fun jaringanGagalMenjadiJaringan() = runTest {
        repository.hasilDaftar = Hasil.Gagal(JenisGalat.JARINGAN)
        isiFormValid()

        viewModel.daftar()

        val status = viewModel.status as StatusAksi.Gagal
        assertEquals(JenisGalat.JARINGAN, status.jenis)
    }

    @Test
    fun mengubahInputMenghapusErrorLama() {
        viewModel.daftar()
        assertTrue(viewModel.usernameError)

        viewModel.ubahUsername("ujiregister")

        assertFalse(viewModel.usernameError)
    }
}
