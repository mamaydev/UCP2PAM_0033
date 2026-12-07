package com.mamay.ternakku.view

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mamay.ternakku.R
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.view.components.FormHewanBody
import com.mamay.ternakku.view.components.TernakTopAppBar
import com.mamay.ternakku.view.components.pesanGalat
import com.mamay.ternakku.viewmodel.EntryViewModel
import com.mamay.ternakku.viewmodel.PenyediaViewModel
import com.mamay.ternakku.viewmodel.state.StatusAksi

@Composable
fun EntryScreen(
    onKembali: () -> Unit,
    onSimpanSelesai: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSimpan = viewModel.statusSimpan
    val galat = statusSimpan as? StatusAksi.Gagal
    val pesan = if (galat != null) pesanGalat(galat.jenis) else null

    LaunchedEffect(statusSimpan) {
        when (val status = statusSimpan) {
            is StatusAksi.Sukses -> onSimpanSelesai()
            is StatusAksi.Gagal ->
                if (status.jenis == JenisGalat.SESI_BERAKHIR) onSesiBerakhir()
            else -> Unit
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.judul_tambah_hewan),
                canNavigateBack = true,
                navigateUp = onKembali
            )
        }
    ) { innerPadding ->
        FormHewanBody(
            form = viewModel.form,
            validasi = viewModel.validasi,
            sudahCobaSimpan = viewModel.sudahCobaSimpan,
            sedangMemproses = statusSimpan is StatusAksi.Memproses,
            pesanGalat = pesan,
            onNamaChange = viewModel::ubahNama,
            onJenisChange = viewModel::ubahJenis,
            onTanggalChange = viewModel::ubahTanggal,
            onHargaChange = viewModel::ubahHarga,
            onStatusChange = viewModel::ubahStatus,
            onSimpan = viewModel::simpan,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
