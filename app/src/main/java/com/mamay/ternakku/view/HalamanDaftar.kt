package com.mamay.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import com.mamay.ternakku.viewmodel.DaftarViewModel
import com.mamay.ternakku.viewmodel.PenyediaViewModel
import com.mamay.ternakku.viewmodel.state.StatusAksi

@Composable
fun DaftarScreen(
    onMasuk: () -> Unit,
    onDaftarSelesai: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DaftarViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val status = viewModel.status
    LaunchedEffect(status) {
        if (status is StatusAksi.Sukses) onDaftarSelesai()
    }

    DaftarBody(
        username = viewModel.username,
        email = viewModel.email,
        password = viewModel.password,
        konfirmasiPassword = viewModel.konfirmasiPassword,
        usernameError = viewModel.usernameError,
        emailError = viewModel.emailError,
        passwordError = viewModel.passwordError,
        konfirmasiError = viewModel.konfirmasiError,
        status = status,
        onUsernameChange = viewModel::ubahUsername,
        onEmailChange = viewModel::ubahEmail,
        onPasswordChange = viewModel::ubahPassword,
        onKonfirmasiChange = viewModel::ubahKonfirmasiPassword,
        onDaftar = viewModel::daftar,
        onMasuk = onMasuk,
        modifier = modifier
    )
}

@Composable
private fun DaftarBody(
    username: String,
    email: String,
    password: String,
    konfirmasiPassword: String,
    usernameError: Boolean,
    emailError: Boolean,
    passwordError: Boolean,
    konfirmasiError: Boolean,
    status: StatusAksi,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onKonfirmasiChange: (String) -> Unit,
    onDaftar: () -> Unit,
    onMasuk: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tampilPassword by rememberSaveable { mutableStateOf(false) }
    val sedangMemproses = status is StatusAksi.Memproses

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
    ) {
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_large)))
        Text(
            text = stringResource(R.string.judul_daftar),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_small)))

        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            label = { Text(stringResource(R.string.label_username)) },
            placeholder = { Text(stringResource(R.string.placeholder_username)) },
            singleLine = true,
            isError = usernameError,
            supportingText = if (usernameError) {
                {
                    Text(
                        stringResource(
                            when {
                                username.isBlank() -> R.string.galat_username_wajib
                                username.trim().length > Validasi.USERNAME_MAX ->
                                    R.string.galat_username_terlalu_panjang
                                username.any { it.isWhitespace() } -> R.string.galat_username_spasi
                                username.any { !it.isLetterOrDigit() } ->
                                    R.string.galat_username_karakter
                                else -> R.string.galat_username_minimal
                            }
                        )
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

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
                                Validasi.emailValid(email) &&
                                    !Validasi.emailRegistrasiValid(email) ->
                                    R.string.galat_email_domain
                                else -> R.string.galat_email_tidak_valid
                            }
                        )
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(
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
                            when {
                                password.isEmpty() -> R.string.galat_password_wajib
                                password.length < Validasi.PASSWORD_MIN ->
                                    R.string.galat_password_minimal
                                Validasi.passwordTerlaluPanjang(password) ->
                                    R.string.galat_password_terlalu_panjang
                                password.all { it.isWhitespace() } ->
                                    R.string.galat_password_spasi
                                else -> R.string.galat_password_minimal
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
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = konfirmasiPassword,
            onValueChange = onKonfirmasiChange,
            label = { Text(stringResource(R.string.label_konfirmasi_password)) },
            singleLine = true,
            isError = konfirmasiError,
            supportingText = if (konfirmasiError) {
                {
                    Text(
                        stringResource(
                            if (konfirmasiPassword.isBlank()) R.string.galat_konfirmasi_wajib
                            else R.string.galat_konfirmasi_tidak_cocok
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
            keyboardOptions = KeyboardOptions(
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
            onClick = onDaftar,
            enabled = !sedangMemproses,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (sedangMemproses) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon)),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(text = stringResource(R.string.action_daftar))
            }
        }

        val galat = status as? StatusAksi.Gagal
        if (galat != null) {
            Text(
                text = pesanGalatDaftar(galat),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        TextButton(
            onClick = onMasuk,
            enabled = !sedangMemproses,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.action_ke_masuk))
        }
    }
}

@Composable
private fun pesanGalatDaftar(status: StatusAksi.Gagal): String {
    val pesanServer = status.pesanServer
    if (status.jenis == JenisGalat.VALIDASI && !pesanServer.isNullOrBlank()) {
        return pesanServer
    }
    return when (status.jenis) {
        JenisGalat.VALIDASI -> stringResource(R.string.pesan_gagal_validasi)
        JenisGalat.JARINGAN -> stringResource(R.string.pesan_gagal_jaringan)
        JenisGalat.SERVER -> stringResource(R.string.pesan_gagal_server)
        JenisGalat.SESI_BERAKHIR -> stringResource(R.string.pesan_gagal_umum)
        JenisGalat.TIDAK_DITEMUKAN -> stringResource(R.string.pesan_gagal_validasi)
        JenisGalat.TIDAK_DIKENAL -> stringResource(R.string.pesan_gagal_umum)
    }
}
