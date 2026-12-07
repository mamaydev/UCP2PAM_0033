package com.mamay.ternakku.view.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.mamay.ternakku.R
import com.mamay.ternakku.modeldata.StatusHewan

@Composable
fun BadgeStatus(
    status: StatusHewan,
    modifier: Modifier = Modifier
) {
    val teksRes: Int
    val warna: Color
    val warnaTeks: Color

    when (status) {
        StatusHewan.TERSEDIA -> {
            teksRes = R.string.status_tersedia
            warna = MaterialTheme.colorScheme.primaryContainer
            warnaTeks = MaterialTheme.colorScheme.onPrimaryContainer
        }
        StatusHewan.TERJUAL -> {
            teksRes = R.string.status_terjual
            warna = MaterialTheme.colorScheme.tertiaryContainer
            warnaTeks = MaterialTheme.colorScheme.onTertiaryContainer
        }
        StatusHewan.TIDAK_DIKENAL -> {
            teksRes = R.string.status_tidak_dikenal
            warna = MaterialTheme.colorScheme.surfaceVariant
            warnaTeks = MaterialTheme.colorScheme.onSurfaceVariant
        }
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = warna
    ) {
        Text(
            text = stringResource(teksRes),
            color = warnaTeks,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.spacing_small),
                vertical = dimensionResource(R.dimen.spacing_small)
            )
        )
    }
}
