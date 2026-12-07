package com.mamay.ternakku.viewmodel

import com.mamay.ternakku.MainDispatcherRule
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.fakes.FakeRepositoryHewan
import com.mamay.ternakku.fakes.contohHewan
import com.mamay.ternakku.modeldata.StatusHewan
import com.mamay.ternakku.viewmodel.state.StatusAksi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class EntryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeRepositoryHewan
    private lateinit var viewModel: EntryViewModel

    @Before
    fun setUp() {
        repository = FakeRepositoryHewan()
        viewModel = EntryViewModel(repository)
    }

    @Test
    fun simpanDenganFormKosongTidakMemanggilRepository() = runTest {
        viewModel.simpan()

        assertTrue(viewModel.sudahCobaSimpan)
        assertFalse(viewModel.validasi.valid)
        assertEquals(0, repository.jumlahTambah)
    }

    @Test
    fun simpanDenganHargaTidakValidTidakMemanggilRepository() = runTest {
        viewModel.ubahNama("Domba Garut")
        viewModel.ubahJenis("Domba")
        viewModel.ubahHarga("0")

        viewModel.simpan()

        assertEquals(0, repository.jumlahTambah)
    }

    @Test
    fun simpanValidMemanggilRepositoryDanSukses() = runTest {
        repository.hasilTambah = Hasil.Sukses(contohHewan(id = 8, nama = "Domba Garut"))
        viewModel.ubahNama("Domba Garut")
        viewModel.ubahJenis("Domba")
        viewModel.ubahTanggal("2026-12-08")
        viewModel.ubahHarga("3500000")
        viewModel.ubahStatus(StatusHewan.TERSEDIA)

        viewModel.simpan()

        assertTrue(viewModel.statusSimpan is StatusAksi.Sukses)
        assertEquals(1, repository.jumlahTambah)
        assertEquals("Domba Garut", repository.formTambah?.nama)
        assertEquals(3500000, repository.formTambah?.hargaTeks?.toInt())
    }

    @Test
    fun gagalSimpanMenjadiStatusGagalServer() = runTest {
        repository.hasilTambah = Hasil.Gagal(JenisGalat.SERVER)
        viewModel.ubahNama("Domba Garut")
        viewModel.ubahJenis("Domba")
        viewModel.ubahHarga("3500000")

        viewModel.simpan()

        val status = viewModel.statusSimpan as StatusAksi.Gagal
        assertEquals(JenisGalat.SERVER, status.jenis)
    }

    @Test
    fun tanggalKosongTetapValid() = runTest {
        viewModel.ubahNama("Ayam Kampung")
        viewModel.ubahJenis("Ayam")
        viewModel.ubahHarga("150000")

        assertTrue(viewModel.validasi.valid)
        assertNull(repository.formTambah?.tanggalLahir)
    }

    @Test
    fun statusDapatDiubah() {
        viewModel.ubahStatus(StatusHewan.TERJUAL)
        assertEquals(StatusHewan.TERJUAL, viewModel.form.status)
    }
}
