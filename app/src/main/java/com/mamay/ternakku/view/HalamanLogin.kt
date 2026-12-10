package com.mamay.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mamay.ternakku.R
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.core.Validasi
import com.mamay.ternakku.viewmodel.AuthViewModel
import com.mamay.ternakku.viewmodel.PenyediaViewModel
import com.mamay.ternakku.viewmodel.state.StatusAksi

@Composable
fun LoginScreen(
    onMasuk: () -> Unit,
    onDaftar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val status = viewModel.status
    LaunchedEffect(status) {
        if (status is StatusAksi.Sukses) onMasuk()
    }

    LoginBody(
        email = viewModel.email,
        password = viewModel.password,
        emailError = viewModel.emailError,
        passwordError = viewModel.passwordError,
        status = status,
        onEmailChange = viewModel::ubahEmail,
        onPasswordChange = viewModel::ubahPassword,
        onMasuk = viewModel::masuk,
        onDaftar = onDaftar,
        modifier = modifier
    )
}

@Composable
private fun LoginBody(
    email: String,
    password: String,
    emailError: Boolean,
    passwordError: Boolean,
    status: StatusAksi,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onMasuk: () -> Unit,
    onDaftar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tampilPassword by rememberSaveable { mutableStateOf(false) }
    val sedangMemproses = status is StatusAksi.Memproses

    // Box memusatkan form saat ruang cukup; Column yang scrollable menjaga
    // field tetap terjangkau saat keyboard muncul atau layar pendek.
    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_medium)
            )
        ) {
            Text(
                text = stringResource(R.string.judul_login),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text(stringResource(R.string.label_email)) },
                placeholder = { Text(stringResource(R.string.placeholder_email)) },
                singleLine = true,
                isError = emailError,
                supportingText = if (emailError) {
                    {
                        Text(
                            stringResource(
                                when {
                                    email.isBlank() -> R.string.galat_email_wajib
                                    email.trim().length > Validasi.EMAIL_MAX ->
                                        R.string.galat_email_terlalu_panjang
                                    else -> R.string.galat_email_tidak_valid
                                }
                            )
                        )
                    }
                } else {
                    null
                },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text(stringResource(R.string.label_password)) },
                singleLine = true,
                isError = passwordError,
                supportingText = if (passwordError) {
                    {
                        Text(
                            stringResource(
                                if (Validasi.passwordTerlaluPanjang(password)) {
                                    R.string.galat_password_terlalu_panjang
                                } else {
                                    R.string.galat_password_wajib
                                }
                            )
                        )
                    }
                } else {
                    null
                },
                visualTransformation = if (tampilPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            TextButton(
                onClick = { tampilPassword = !tampilPassword },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = stringResource(
                        if (tampilPassword) R.string.action_sembunyikan_password
                        else R.string.action_tampilkan_password
                    )
                )
            }

            Button(
                onClick = onMasuk,
                enabled = !sedangMemproses,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (sedangMemproses) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(R.dimen.size_icon)),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(text = stringResource(R.string.action_masuk))
                }
            }

            val galat = status as? StatusAksi.Gagal
            if (galat != null) {
                Text(
                    text = pesanGalat(galat),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            TextButton(
                onClick = onDaftar,
                enabled = !sedangMemproses,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.action_ke_daftar))
            }
        }
    }
}

@Composable
private fun pesanGalat(status: StatusAksi.Gagal): String = when (status.jenis) {
    JenisGalat.VALIDASI -> stringResource(R.string.galat_kredensial_salah)
    JenisGalat.JARINGAN -> stringResource(R.string.pesan_gagal_jaringan)
    JenisGalat.SERVER -> stringResource(R.string.pesan_gagal_server)
    JenisGalat.SESI_BERAKHIR -> stringResource(R.string.galat_kredensial_salah)
    JenisGalat.TIDAK_DITEMUKAN -> stringResource(R.string.pesan_gagal_validasi)
    JenisGalat.TIDAK_DIKENAL -> stringResource(R.string.pesan_gagal_umum)
}
