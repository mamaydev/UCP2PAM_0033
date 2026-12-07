package com.mamay.ternakku.view.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun DialogKonfirmasi(
    judul: String,
    isi: String,
    teksKonfirmasi: String,
    teksBatal: String,
    onKonfirmasi: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(text = judul) },
        text = { Text(text = isi) },
        confirmButton = {
            TextButton(onClick = onKonfirmasi) {
                Text(text = teksKonfirmasi)
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text(text = teksBatal)
            }
        }
    )
}
