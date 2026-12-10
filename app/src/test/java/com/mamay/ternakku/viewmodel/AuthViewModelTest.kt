package com.mamay.ternakku.viewmodel

import com.mamay.ternakku.MainDispatcherRule
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.fakes.FakeRepositoryAuth
import com.mamay.ternakku.fakes.FakeSesiRepository
import com.mamay.ternakku.repositori.SesiLogin
import com.mamay.ternakku.viewmodel.state.StatusAksi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeRepositoryAuth
    private lateinit var sesi: FakeSesiRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        repository = FakeRepositoryAuth()
        sesi = FakeSesiRepository()
        viewModel = AuthViewModel(repository, sesi)
    }

    @Test
    fun fieldKosongMenampilkanErrorTanpaMemanggilRepository() {
        viewModel.masuk()
        assertTrue(viewModel.emailError)
        assertTrue(viewModel.passwordError)
        assertEquals(0, repository.dipanggil)
    }

    @Test
    fun emailTidakValidMenampilkanError() {
        viewModel.ubahEmail("bukan-email")
        viewModel.ubahPassword("rahasia123")
        viewModel.masuk()
        assertTrue(viewModel.emailError)
        assertFalse(viewModel.passwordError)
        assertEquals(0, repository.dipanggil)
    }

    @Test
    fun passwordTerlaluPanjangMenampilkanError() {
        viewModel.ubahEmail("demo@ternakku.local")
        viewModel.ubahPassword("a".repeat(73))

        viewModel.masuk()

        assertFalse(viewModel.emailError)
        assertTrue(viewModel.passwordError)
        assertEquals(0, repository.dipanggil)
    }

    @Test
    fun passwordHanyaSpasiMenampilkanError() {
        viewModel.ubahEmail("demo@ternakku.local")
        viewModel.ubahPassword("        ")

        viewModel.masuk()

        assertTrue(viewModel.passwordError)
        assertEquals(0, repository.dipanggil)
    }

    @Test
    fun loginSuksesMenyimpanSesi() = runTest {
        repository.hasil = Hasil.Sukses(SesiLogin("token-abc", "demoternak"))
        viewModel.ubahEmail("demo@ternakku.local")
        viewModel.ubahPassword("DemoTernak123")

        viewModel.masuk()

        assertTrue(viewModel.status is StatusAksi.Sukses)
        assertEquals("token-abc", sesi.token)
        assertEquals("demoternak", sesi.username)
        assertEquals(1, sesi.jumlahSimpan)
    }

    @Test
    fun kredensialSalahMenjadiValidasi() = runTest {
        repository.hasil = Hasil.Gagal(JenisGalat.VALIDASI, "Email atau password salah")
        viewModel.ubahEmail("demo@ternakku.local")
        viewModel.ubahPassword("salah")

        viewModel.masuk()

        val status = viewModel.status as StatusAksi.Gagal
        assertEquals(JenisGalat.VALIDASI, status.jenis)
        assertEquals(null, sesi.token)
    }

    @Test
    fun jaringanGagalMenjadiJaringan() = runTest {
        repository.hasil = Hasil.Gagal(JenisGalat.JARINGAN)
        viewModel.ubahEmail("demo@ternakku.local")
        viewModel.ubahPassword("DemoTernak123")

        viewModel.masuk()

        val status = viewModel.status as StatusAksi.Gagal
        assertEquals(JenisGalat.JARINGAN, status.jenis)
    }

    @Test
    fun ubahEmailMenghapusStatusErrorLama() {
        viewModel.masuk()
        assertTrue(viewModel.emailError)
        viewModel.ubahEmail("demo@ternakku.local")
        assertFalse(viewModel.emailError)
    }
}
