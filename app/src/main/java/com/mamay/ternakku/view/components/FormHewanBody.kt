package com.mamay.ternakku.view.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.mamay.ternakku.R
import com.mamay.ternakku.core.Validasi
import com.mamay.ternakku.core.formatTanggalIso
import com.mamay.ternakku.core.millisKeTanggalIso
import com.mamay.ternakku.core.tanggalIsoKeMillis
import com.mamay.ternakku.modeldata.DAFTAR_JENIS
import com.mamay.ternakku.modeldata.FormHewan
import com.mamay.ternakku.modeldata.HARGA_MAKS
import com.mamay.ternakku.modeldata.NAMA_MAKS
import com.mamay.ternakku.modeldata.StatusHewan
import com.mamay.ternakku.modeldata.ValidasiForm
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanBody(
    form: FormHewan,
    validasi: ValidasiForm,
    sudahCobaSimpan: Boolean,
    sedangMemproses: Boolean,
    pesanGalat: String?,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onTanggalChange: (String?) -> Unit,
    onHargaChange: (String) -> Unit,
    onStatusChange: (StatusHewan) -> Unit,
    onSimpan: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tampilDialogTanggal by rememberSaveable { mutableStateOf(false) }
    var menuJenisTerbuka by rememberSaveable { mutableStateOf(false) }
    val namaTerlaluPanjang = form.nama.trim().length > NAMA_MAKS
    val namaKarakterSalah = form.nama.isNotBlank() &&
        !Validasi.namaHewanValid(form.nama.trim())
    val tampilkanGalatNama = !validasi.namaValid &&
        (sudahCobaSimpan || namaTerlaluPanjang || namaKarakterSalah)
    val tampilkanGalatJenis = !validasi.jenisValid &&
        (sudahCobaSimpan || form.jenis.isNotBlank())
    val hargaTerlaluBesar =
        form.hargaTeks.trim().toLongOrNull()?.let { it > HARGA_MAKS } == true
    val tampilkanGalatHarga = !validasi.hargaValid &&
        (form.hargaTeks.isNotBlank() || sudahCobaSimpan)
    val tampilkanGalatTanggal = form.tanggalLahir != null && !validasi.tanggalValid

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
    ) {
        OutlinedTextField(
            value = form.nama,
            onValueChange = onNamaChange,
            label = { Text(stringResource(R.string.label_nama)) },
            placeholder = { Text(stringResource(R.string.placeholder_nama)) },
            singleLine = true,
            isError = tampilkanGalatNama,
            supportingText = if (tampilkanGalatNama) {
                {
                    Text(
                        stringResource(
                            when {
                                namaTerlaluPanjang -> R.string.galat_nama_terlalu_panjang
                                namaKarakterSalah -> R.string.galat_nama_karakter
                                else -> R.string.galat_nama_wajib
                            }
                        )
                    )
                }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = menuJenisTerbuka,
            onExpandedChange = { menuJenisTerbuka = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = form.jenis,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.label_jenis)) },
                placeholder = { Text(stringResource(R.string.placeholder_jenis)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuJenisTerbuka)
                },
                singleLine = true,
                isError = tampilkanGalatJenis,
                supportingText = if (tampilkanGalatJenis) {
                    {
                        Text(
                            stringResource(
                                if (form.jenis.isBlank()) R.string.galat_jenis_wajib
                                else R.string.galat_jenis_tidak_valid
                            )
                        )
                    }
                } else {
                    null
                },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = menuJenisTerbuka,
                onDismissRequest = { menuJenisTerbuka = false }
            ) {
                DAFTAR_JENIS.forEach { jenis ->
                    DropdownMenuItem(
                        text = { Text(jenis) },
                        onClick = {
                            onJenisChange(jenis)
                            menuJenisTerbuka = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = formatTanggalIso(form.tanggalLahir) ?: stringResource(R.string.nilai_kosong),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.label_tanggal_lahir)) },
            isError = tampilkanGalatTanggal,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
        ) {
            TextButton(onClick = { tampilDialogTanggal = true }) {
                Text(stringResource(R.string.action_pilih_tanggal))
            }
            if (form.tanggalLahir != null) {
                TextButton(onClick = { onTanggalChange(null) }) {
                    Text(stringResource(R.string.action_hapus_tanggal))
                }
            }
        }
        if (tampilkanGalatTanggal) {
            Text(
                text = stringResource(R.string.galat_tanggal_tidak_valid),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        OutlinedTextField(
            value = form.hargaTeks,
            onValueChange = { nilai -> onHargaChange(nilai.filter { it.isDigit() }.take(10)) },
            label = { Text(stringResource(R.string.label_harga)) },
            placeholder = { Text(stringResource(R.string.placeholder_harga)) },
            singleLine = true,
            isError = tampilkanGalatHarga,
            supportingText = if (tampilkanGalatHarga) {
                {
                    Text(
                        stringResource(
                            if (hargaTerlaluBesar) R.string.galat_harga_terlalu_besar
                            else R.string.galat_harga_tidak_valid
                        )
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = stringResource(R.string.label_status),
            style = MaterialTheme.typography.labelLarge
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
        ) {
            FilterChip(
                selected = form.status == StatusHewan.TERSEDIA,
                onClick = { onStatusChange(StatusHewan.TERSEDIA) },
                label = { Text(stringResource(R.string.status_tersedia)) }
            )
            FilterChip(
                selected = form.status == StatusHewan.TERJUAL,
                onClick = { onStatusChange(StatusHewan.TERJUAL) },
                label = { Text(stringResource(R.string.status_terjual)) }
            )
        }

        Button(
            onClick = onSimpan,
            enabled = !sedangMemproses,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (sedangMemproses) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon)),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(text = stringResource(R.string.action_simpan))
            }
        }

        if (pesanGalat != null) {
            Text(
                text = pesanGalat,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    if (tampilDialogTanggal) {
        val hariIniMillis = remember { tanggalIsoKeMillis(Validasi.hariIniIso()) }
        val tahunIni = remember { Calendar.getInstance().get(Calendar.YEAR) }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = tanggalIsoKeMillis(form.tanggalLahir ?: ""),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    hariIniMillis == null || utcTimeMillis <= hariIniMillis

                override fun isSelectableYear(year: Int): Boolean =
                    year <= tahunIni
            }
        )
        DatePickerDialog(
            onDismissRequest = { tampilDialogTanggal = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { onTanggalChange(millisKeTanggalIso(it)) }
                        tampilDialogTanggal = false
                    }
                ) {
                    Text(stringResource(R.string.action_pilih_tanggal))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialogTanggal = false }) {
                    Text(stringResource(R.string.action_batal))
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}
