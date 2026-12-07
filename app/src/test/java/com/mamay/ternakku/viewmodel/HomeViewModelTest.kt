package com.mamay.ternakku.viewmodel

import com.mamay.ternakku.MainDispatcherRule
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.fakes.FakeRepositoryHewan
import com.mamay.ternakku.fakes.contohHewan
import com.mamay.ternakku.viewmodel.state.StatusUi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeRepositoryHewan

    @Before
    fun setUp() {
        repository = FakeRepositoryHewan()
    }

    @Test
    fun memuatDaftarSaatDibuat() = runTest {
        repository.hasilSemua = Hasil.Sukses(
            listOf(contohHewan(1), contohHewan(2, nama = "Kambing Etawa", jenis = "Kambing"))
        )

        val viewModel = HomeViewModel(repository)

        val status = viewModel.status as StatusUi.Success
        assertEquals(2, status.data.size)
        assertEquals(2, viewModel.daftarTampil.size)
    }

    @Test
    fun daftarKosongTetapSukses() = runTest {
        repository.hasilSemua = Hasil.Sukses(emptyList())

        val viewModel = HomeViewModel(repository)

        assertTrue(viewModel.status is StatusUi.Success)
        assertEquals(0, viewModel.daftarTampil.size)
    }

    @Test
    fun gagalMemuatMenjadiError() = runTest {
        repository.hasilSemua = Hasil.Gagal(JenisGalat.JARINGAN)

        val viewModel = HomeViewModel(repository)

        val status = viewModel.status as StatusUi.Error
        assertEquals(JenisGalat.JARINGAN, status.jenis)
        assertEquals(0, viewModel.daftarTampil.size)
    }

    @Test
    fun filterNamaTidakSensitifHuruf() = runTest {
        repository.hasilSemua = Hasil.Sukses(
            listOf(
                contohHewan(1, nama = "Sapi Limousin", jenis = "Sapi"),
                contohHewan(2, nama = "Kambing Etawa", jenis = "Kambing")
            )
        )
        val viewModel = HomeViewModel(repository)

        viewModel.ubahKueri("sapi")

        assertEquals(1, viewModel.daftarTampil.size)
        assertEquals("Sapi Limousin", viewModel.daftarTampil.first().nama)
    }

    @Test
    fun filterJenisTidakSensitifHuruf() = runTest {
        repository.hasilSemua = Hasil.Sukses(
            listOf(
                contohHewan(1, nama = "Sapi Limousin", jenis = "Sapi"),
                contohHewan(2, nama = "Kambing Etawa", jenis = "Kambing")
            )
        )
        val viewModel = HomeViewModel(repository)

        viewModel.ubahKueri("KAMBING")

        assertEquals(1, viewModel.daftarTampil.size)
        assertEquals("Kambing Etawa", viewModel.daftarTampil.first().nama)
    }

    @Test
    fun filterTanpaHasilMenghasilkanDaftarKosong() = runTest {
        repository.hasilSemua = Hasil.Sukses(listOf(contohHewan()))
        val viewModel = HomeViewModel(repository)

        viewModel.ubahKueri("zzz")

        assertTrue(viewModel.daftarTampil.isEmpty())
    }

    @Test
    fun kueriKosongMenampilkanSemua() = runTest {
        repository.hasilSemua = Hasil.Sukses(listOf(contohHewan(1), contohHewan(2, nama = "Ayam")))
        val viewModel = HomeViewModel(repository)

        viewModel.ubahKueri("   ")

        assertEquals(2, viewModel.daftarTampil.size)
    }

    @Test
    fun muatUlangSetelahErrorBisaSukses() = runTest {
        repository.hasilSemua = Hasil.Gagal(JenisGalat.SERVER)
        val viewModel = HomeViewModel(repository)
        assertTrue(viewModel.status is StatusUi.Error)

        repository.hasilSemua = Hasil.Sukses(listOf(contohHewan()))
        viewModel.muat()

        assertTrue(viewModel.status is StatusUi.Success)
        assertEquals(1, viewModel.daftarTampil.size)
    }
}
