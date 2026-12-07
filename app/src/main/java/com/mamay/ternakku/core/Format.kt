package com.mamay.ternakku.core

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private const val POLA_ISO = "yyyy-MM-dd"
private val LOKAL_ID = Locale.forLanguageTag("id-ID")
private val ZONA_UTC: TimeZone = TimeZone.getTimeZone("UTC")

fun formatAngka(nominal: Int): String =
    NumberFormat.getNumberInstance(LOKAL_ID).format(nominal)

fun formatTanggalIso(iso: String?): String? {
    if (iso.isNullOrBlank()) return null
    return runCatching {
        val masuk = SimpleDateFormat(POLA_ISO, Locale.US).apply {
            isLenient = false
            timeZone = ZONA_UTC
        }
        val keluar = SimpleDateFormat("dd MMM yyyy", LOKAL_ID).apply {
            timeZone = ZONA_UTC
        }
        masuk.parse(iso)?.let { keluar.format(it) }
    }.getOrNull()
}

fun tanggalIsoKeMillis(iso: String): Long? = runCatching {
    SimpleDateFormat(POLA_ISO, Locale.US).apply {
        isLenient = false
        timeZone = ZONA_UTC
    }.parse(iso)?.time
}.getOrNull()

fun millisKeTanggalIso(millis: Long): String =
    SimpleDateFormat(POLA_ISO, Locale.US).apply {
        isLenient = false
        timeZone = ZONA_UTC
    }.format(millis)
