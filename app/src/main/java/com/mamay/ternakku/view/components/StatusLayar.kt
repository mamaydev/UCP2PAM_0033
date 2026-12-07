package com.mamay.ternakku.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.mamay.ternakku.R
import com.mamay.ternakku.core.JenisGalat

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
        ) {
            CircularProgressIndicator()
            Text(text = stringResource(R.string.loading))
        }
    }
}

@Composable
fun EmptyScreen(
    pesan: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = pesan,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
        )
    }
}

@Composable
fun ErrorScreen(
    jenis: JenisGalat,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
        ) {
            Text(
                text = pesanGalat(jenis),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.error
            )
            Button(onClick = onRetry) {
                Text(text = stringResource(R.string.retry))
            }
        }
    }
}

@Composable
fun pesanGalat(jenis: JenisGalat): String = when (jenis) {
    JenisGalat.JARINGAN -> stringResource(R.string.pesan_gagal_jaringan)
    JenisGalat.SESI_BERAKHIR -> stringResource(R.string.pesan_sesi_berakhir)
    JenisGalat.TIDAK_DITEMUKAN -> stringResource(R.string.pesan_gagal_tidak_ditemukan)
    JenisGalat.VALIDASI -> stringResource(R.string.pesan_gagal_validasi)
    JenisGalat.SERVER -> stringResource(R.string.pesan_gagal_server)
    JenisGalat.TIDAK_DIKENAL -> stringResource(R.string.pesan_gagal_umum)
}
