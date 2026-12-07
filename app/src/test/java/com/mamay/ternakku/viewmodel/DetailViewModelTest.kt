package com.mamay.ternakku.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.mamay.ternakku.MainDispatcherRule
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.fakes.FakeRepositoryHewan
import com.mamay.ternakku.fakes.contohHewan
import com.mamay.ternakku.uicontroller.route.DestinasiDetail
import com.mamay.ternakku.viewmodel.state.StatusAksi
import com.mamay.ternakku.viewmodel.state.StatusUi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeRepositoryHewan

    @Before
    fun setUp() {
        repository = FakeRepositoryHewan()
    }

    private fun handle(id: Int = 1) = SavedStateHandle(
        mapOf(DestinasiDetail.argIdHewan to id)
    )

    @Test
    fun memuatDetailSaatDibuat() = runTest {
        repository.hasilSatu = Hasil.Sukses(contohHewan(id = 9, nama = "Sapi Limousin"))

        val viewModel = DetailViewModel(handle(9), repository)

        val status = viewModel.status as StatusUi.Success
        assertEquals(9, status.data.id)
        assertEquals("Sapi Limousin", status.data.nama)
    }

    @Test
    fun detailTidakDitemukanMenjadiError404() = runTest {
        repository.hasilSatu = Hasil.Gagal(JenisGalat.TIDAK_DITEMUKAN)

        val viewModel = DetailViewModel(handle(), repository)

        val status = viewModel.status as StatusUi.Error
        assertEquals(JenisGalat.TIDAK_DITEMUKAN, status.jenis)
    }

    @Test
    fun hapusSuksesMenghasilkanStatusSukses() = runTest {
        repository.hasilSatu = Hasil.Sukses(contohHewan(id = 4))
        repository.hasilHapus = Hasil.Sukses(Unit)
        val viewModel = DetailViewModel(handle(4), repository)

        viewModel.hapus()

        assertTrue(viewModel.statusHapus is StatusAksi.Sukses)
        assertEquals(1, repository.jumlahHapus)
        assertEquals(4, repository.idHapus)
    }

    @Test
    fun hapusGagalMenghasilkanStatusGagal() = runTest {
        repository.hasilSatu = Hasil.Sukses(contohHewan())
        repository.hasilHapus = Hasil.Gagal(JenisGalat.SERVER)
        val viewModel = DetailViewModel(handle(), repository)

        viewModel.hapus()

        val status = viewModel.statusHapus as StatusAksi.Gagal
        assertEquals(JenisGalat.SERVER, status.jenis)
    }

    @Test
    fun muatUlangSetelahErrorBisaSukses() = runTest {
        repository.hasilSatu = Hasil.Gagal(JenisGalat.JARINGAN)
        val viewModel = DetailViewModel(handle(), repository)
        assertTrue(viewModel.status is StatusUi.Error)

        repository.hasilSatu = Hasil.Sukses(contohHewan())
        viewModel.muat()

        assertTrue(viewModel.status is StatusUi.Success)
    }
}
