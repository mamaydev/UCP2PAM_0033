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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mamay.ternakku.R
import com.mamay.ternakku.core.formatAngka
import com.mamay.ternakku.core.formatTanggalIso
import com.mamay.ternakku.modeldata.Hewan
import com.mamay.ternakku.view.components.BadgeStatus
import com.mamay.ternakku.view.components.ErrorScreen
import com.mamay.ternakku.view.components.LoadingScreen
import com.mamay.ternakku.view.components.TernakTopAppBar
import com.mamay.ternakku.viewmodel.DetailViewModel
import com.mamay.ternakku.viewmodel.PenyediaViewModel
import com.mamay.ternakku.viewmodel.state.StatusUi

@Composable
fun DetailScreen(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.judul_detail_hewan),
                canNavigateBack = true,
                navigateUp = onKembali
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (val status = viewModel.status) {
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
                    com.mamay.ternakku.modeldata.StatusHewan.TERSEDIA -> R.string.status_tersedia
                    com.mamay.ternakku.modeldata.StatusHewan.TERJUAL -> R.string.status_terjual
                    com.mamay.ternakku.modeldata.StatusHewan.TIDAK_DIKENAL -> R.string.status_tidak_dikenal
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
