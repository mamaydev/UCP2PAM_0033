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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mamay.ternakku.R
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
    onDetail: (Int) -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.app_name),
                actions = {
                    IconButton(onClick = viewModel::muat) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.action_muat_ulang)
                        )
                    }
                    TextButton(onClick = onKeluar) {
                        Text(stringResource(R.string.action_keluar))
                    }
                }
            )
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
                when (val status = viewModel.status) {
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
}
