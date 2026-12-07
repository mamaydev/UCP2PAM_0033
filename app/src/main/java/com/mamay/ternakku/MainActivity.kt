package com.mamay.ternakku

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.ContextCompat
import com.mamay.ternakku.uicontroller.route.DestinasiHome
import com.mamay.ternakku.uicontroller.route.DestinasiLogin
import com.mamay.ternakku.uicontroller.route.PetaNavigasi
import com.mamay.ternakku.ui.theme.TernakKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val aplikasi = applicationContext as TernakKuApp
        val mulai = if (aplikasi.container.sesiRepository.ambilToken() != null) {
            DestinasiHome.route
        } else {
            DestinasiLogin.route
        }

        setContent {
            TernakKuTheme {
                GerbangJaringanLokal {
                    PetaNavigasi(mulai = mulai)
                }
            }
        }
    }
}

@Composable
private fun GerbangJaringanLokal(content: @Composable () -> Unit) {
    if (Build.VERSION.SDK_INT < 37) {
        content()
        return
    }

    val context = LocalContext.current
    var diizinkan by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var sudahDiminta by remember { mutableStateOf(false) }
    val pemintaIzin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasil -> diizinkan = hasil }

    LaunchedEffect(Unit) {
        if (!diizinkan && !sudahDiminta) {
            sudahDiminta = true
            pemintaIzin.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
    }

    if (diizinkan) {
        content()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.spacing_large),
            Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.pesan_izin_jaringan_lokal),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
        Button(onClick = { pemintaIzin.launch(Manifest.permission.ACCESS_LOCAL_NETWORK) }) {
            Text(text = stringResource(R.string.action_beri_izin))
        }
    }
}
