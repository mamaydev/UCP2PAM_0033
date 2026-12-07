package com.mamay.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mamay.ternakku.R
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.core.formatAngka
import com.mamay.ternakku.core.formatTanggalIso
import com.mamay.ternakku.modeldata.Hewan
import com.mamay.ternakku.modeldata.StatusHewan
import com.mamay.ternakku.view.components.BadgeStatus
import com.mamay.ternakku.view.components.DialogKonfirmasi
import com.mamay.ternakku.view.components.ErrorScreen
import com.mamay.ternakku.view.components.LoadingScreen
import com.mamay.ternakku.view.components.TernakTopAppBar
import com.mamay.ternakku.view.components.pesanGalat
import com.mamay.ternakku.viewmodel.DetailViewModel
import com.mamay.ternakku.viewmodel.PenyediaViewModel
import com.mamay.ternakku.viewmodel.state.StatusAksi
import com.mamay.ternakku.viewmodel.state.StatusUi

@Composable
fun DetailScreen(
    onKembali: () -> Unit,
    onUbah: (Int) -> Unit,
    onHapusSelesai: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val status = viewModel.status
    val statusHapus = viewModel.statusHapus
    val galatHapus = statusHapus as? StatusAksi.Gagal
    val pesanHapus = if (galatHapus != null) pesanGalat(galatHapus.jenis) else null
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilDialogHapus by rememberSaveable { mutableStateOf(false) }
    val hewan = (status as? StatusUi.Success)?.data

    LaunchedEffect(status) {
        if (status is StatusUi.Error && status.jenis == JenisGalat.SESI_BERAKHIR) {
            onSesiBerakhir()
        }
    }

    LaunchedEffect(statusHapus) {
        when (val hasil = statusHapus) {
            is StatusAksi.Sukses -> onHapusSelesai()
            is StatusAksi.Gagal -> when (hasil.jenis) {
                JenisGalat.SESI_BERAKHIR -> onSesiBerakhir()
                JenisGalat.TIDAK_DITEMUKAN -> {
                    pesanHapus?.let { snackbarHostState.showSnackbar(it) }
                    onHapusSelesai()
                }
                else -> pesanHapus?.let { snackbarHostState.showSnackbar(it) }
            }
            else -> Unit
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.judul_detail_hewan),
                canNavigateBack = true,
                navigateUp = onKembali,
                actions = {
                    if (hewan != null) {
                        IconButton(
                            onClick = { onUbah(hewan.id) },
                            enabled = statusHapus !is StatusAksi.Memproses
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.action_ubah)
                            )
                        }
                        IconButton(
                            onClick = { tampilDialogHapus = true },
                            enabled = statusHapus !is StatusAksi.Memproses
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.action_hapus)
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (statusHapus is StatusAksi.Memproses) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (status) {
                    is StatusUi.Loading -> LoadingScreen()
                    is StatusUi.Error -> ErrorScreen(
                        jenis = status.jenis,
                        onRetry = viewModel::muat
                    )
                    is StatusUi.Success -> DetailBody(hewan = status.data)
                }
            }
        }
    }

    if (tampilDialogHapus && hewan != null) {
        DialogKonfirmasi(
            judul = stringResource(R.string.pesan_konfirmasi_hapus_judul),
            isi = stringResource(R.string.pesan_konfirmasi_hapus_isi, hewan.nama),
            teksKonfirmasi = stringResource(R.string.action_hapus),
            teksBatal = stringResource(R.string.action_batal),
            onKonfirmasi = {
                tampilDialogHapus = false
                viewModel.hapus()
            },
            onBatal = { tampilDialogHapus = false }
        )
    }
}

@Composable
private fun DetailBody(
    hewan: Hewan,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_large))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )
            BadgeStatus(status = hewan.status)
        }

        BarisDetail(
            label = stringResource(R.string.label_nama),
            nilai = hewan.nama
        )
        BarisDetail(
            label = stringResource(R.string.label_jenis),
            nilai = hewan.jenis
        )
        BarisDetail(
            label = stringResource(R.string.label_tanggal_lahir),
            nilai = formatTanggalIso(hewan.tanggalLahir) ?: stringResource(R.string.nilai_kosong)
        )
        BarisDetail(
            label = stringResource(R.string.label_harga),
            nilai = stringResource(R.string.format_rupiah, formatAngka(hewan.harga))
        )
        BarisDetail(
            label = stringResource(R.string.label_status),
            nilai = stringResource(
                when (hewan.status) {
                    StatusHewan.TERSEDIA -> R.string.status_tersedia
                    StatusHewan.TERJUAL -> R.string.status_terjual
                    StatusHewan.TIDAK_DIKENAL -> R.string.status_tidak_dikenal
                }
            )
        )
    }
}

@Composable
private fun BarisDetail(
    label: String,
    nilai: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
