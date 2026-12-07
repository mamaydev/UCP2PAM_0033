package com.mamay.ternakku.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.mamay.ternakku.MainDispatcherRule
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.fakes.FakeRepositoryHewan
import com.mamay.ternakku.fakes.contohHewan
import com.mamay.ternakku.uicontroller.route.DestinasiEdit
import com.mamay.ternakku.viewmodel.state.StatusAksi
import com.mamay.ternakku.viewmodel.state.StatusUi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EditViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeRepositoryHewan

    @Before
    fun setUp() {
        repository = FakeRepositoryHewan()
    }

    private fun handle(id: Int = 2) = SavedStateHandle(
        mapOf(DestinasiEdit.argIdHewan to id)
    )

    @Test
    fun prefillFormDariDetail() = runTest {
        repository.hasilSatu = Hasil.Sukses(
            contohHewan(id = 2, nama = "Kambing Etawa", jenis = "Kambing", harga = 4_500_000)
        )

        val viewModel = EditViewModel(handle(2), repository)

        assertTrue(viewModel.statusMuat is StatusUi.Success)
        assertEquals("Kambing Etawa", viewModel.form.nama)
        assertEquals("Kambing", viewModel.form.jenis)
        assertEquals("4500000", viewModel.form.hargaTeks)
    }

    @Test
    fun detailTidakDitemukanMenjadiError() = runTest {
        repository.hasilSatu = Hasil.Gagal(JenisGalat.TIDAK_DITEMUKAN)

        val viewModel = EditViewModel(handle(), repository)

        val status = viewModel.statusMuat as StatusUi.Error
        assertEquals(JenisGalat.TIDAK_DITEMUKAN, status.jenis)
    }

    @Test
    fun simpanValidMemakaiIdYangBenar() = runTest {
        repository.hasilSatu = Hasil.Sukses(contohHewan(id = 2, nama = "Kambing Etawa", jenis = "Kambing"))
        repository.hasilUbah = Hasil.Sukses(contohHewan(id = 2))
        val viewModel = EditViewModel(handle(2), repository)

        viewModel.ubahHarga("4750000")
        viewModel.simpan()

        assertTrue(viewModel.statusSimpan is StatusAksi.Sukses)
        assertEquals(1, repository.jumlahUbah)
        assertEquals(2, repository.idUbah)
        assertEquals("4750000", repository.formUbah?.hargaTeks)
    }

    @Test
    fun simpanInvalidTidakMemanggilRepository() = runTest {
        repository.hasilSatu = Hasil.Sukses(contohHewan(id = 2))
        val viewModel = EditViewModel(handle(2), repository)

        viewModel.ubahNama("")
        viewModel.simpan()

        assertTrue(viewModel.sudahCobaSimpan)
        assertFalse(viewModel.validasi.valid)
        assertEquals(0, repository.jumlahUbah)
    }

    @Test
    fun gagalSimpanMenjadiStatusGagal() = runTest {
        repository.hasilSatu = Hasil.Sukses(contohHewan(id = 2))
        repository.hasilUbah = Hasil.Gagal(JenisGalat.SERVER)
        val viewModel = EditViewModel(handle(2), repository)

        viewModel.simpan()

        val status = viewModel.statusSimpan as StatusAksi.Gagal
        assertEquals(JenisGalat.SERVER, status.jenis)
    }
}
