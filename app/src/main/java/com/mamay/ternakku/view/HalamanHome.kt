package com.mamay.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mamay.ternakku.R
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.view.components.DialogKonfirmasi
import com.mamay.ternakku.view.components.EmptyScreen
import com.mamay.ternakku.view.components.ErrorScreen
import com.mamay.ternakku.view.components.KartuHewan
import com.mamay.ternakku.view.components.LoadingScreen
import com.mamay.ternakku.view.components.TernakTopAppBar
import com.mamay.ternakku.viewmodel.HomeViewModel
import com.mamay.ternakku.viewmodel.PenyediaViewModel
import com.mamay.ternakku.viewmodel.state.StatusUi

@Composable
fun HomeScreen(
    onTambah: () -> Unit,
    onDetail: (Int) -> Unit,
    onKeluar: () -> Unit,
    onSesiBerakhir: () -> Unit,
    modifier: Modifier = Modifier,
    username: String? = null,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilDialogKeluar by rememberSaveable { mutableStateOf(false) }
    val status = viewModel.status

    LaunchedEffect(status) {
        if (status is StatusUi.Error && status.jenis == JenisGalat.SESI_BERAKHIR) {
            onSesiBerakhir()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.app_name),
                subtitle = username
                    ?.takeIf { it.isNotBlank() }
                    ?.let { stringResource(R.string.sapaan_pengguna, it) },
                actions = {
                    IconButton(onClick = viewModel::muat) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.action_muat_ulang)
                        )
                    }
                    TextButton(onClick = { tampilDialogKeluar = true }) {
                        Text(stringResource(R.string.action_keluar))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onTambah) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.cd_tambah_hewan)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = viewModel.kueri,
                onValueChange = viewModel::ubahKueri,
                placeholder = { Text(stringResource(R.string.placeholder_cari)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_medium),
                        vertical = dimensionResource(R.dimen.spacing_medium)
                    )
            )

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
                    is StatusUi.Success -> {
                        val daftar = viewModel.daftarTampil
                        if (daftar.isEmpty()) {
                            EmptyScreen(
                                pesan = stringResource(
                                    if (viewModel.kueri.isBlank()) R.string.pesan_data_kosong
                                    else R.string.pesan_cari_kosong
                                )
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    horizontal = dimensionResource(R.dimen.padding_medium),
                                    vertical = dimensionResource(R.dimen.spacing_small)
                                ),
                                verticalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.spacing_medium)
                                ),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(items = daftar, key = { it.id }) { hewan ->
                                    KartuHewan(
                                        hewan = hewan,
                                        onClick = { onDetail(hewan.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (tampilDialogKeluar) {
        DialogKonfirmasi(
            judul = stringResource(R.string.pesan_konfirmasi_keluar_judul),
            isi = stringResource(R.string.pesan_konfirmasi_keluar_isi),
            teksKonfirmasi = stringResource(R.string.action_ya),
            teksBatal = stringResource(R.string.action_batal),
            onKonfirmasi = {
                tampilDialogKeluar = false
                onKeluar()
            },
            onBatal = { tampilDialogKeluar = false }
        )
    }
}
