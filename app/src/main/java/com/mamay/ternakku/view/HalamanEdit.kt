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
import com.mamay.ternakku.view.components.ErrorScreen
import com.mamay.ternakku.view.components.FormHewanBody
import com.mamay.ternakku.view.components.LoadingScreen
import com.mamay.ternakku.view.components.TernakTopAppBar
import com.mamay.ternakku.view.components.pesanGalat
import com.mamay.ternakku.viewmodel.EditViewModel
import com.mamay.ternakku.viewmodel.PenyediaViewModel
import com.mamay.ternakku.viewmodel.state.StatusAksi
import com.mamay.ternakku.viewmodel.state.StatusUi

@Composable
fun EditScreen(
    onKembali: () -> Unit,
    onSimpanSelesai: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusMuat = viewModel.statusMuat
    val statusSimpan = viewModel.statusSimpan
    val galatSimpan = statusSimpan as? StatusAksi.Gagal
    val pesan = if (galatSimpan != null) pesanGalat(galatSimpan.jenis) else null

    LaunchedEffect(statusMuat) {
        val status = statusMuat
        if (status is StatusUi.Error && status.jenis == JenisGalat.SESI_BERAKHIR) {
            onSesiBerakhir()
        }
    }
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
                title = stringResource(R.string.judul_ubah_hewan),
                canNavigateBack = true,
                navigateUp = onKembali
            )
        }
    ) { innerPadding ->
        when (val status = statusMuat) {
            is StatusUi.Loading -> LoadingScreen(Modifier.padding(innerPadding))
            is StatusUi.Error -> ErrorScreen(
                jenis = status.jenis,
                onRetry = viewModel::muat,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUi.Success -> FormHewanBody(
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
}
