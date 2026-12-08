package com.mamay.ternakku.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Validasi {
    private val POLA_EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun emailValid(nilai: String): Boolean = POLA_EMAIL.matches(nilai.trim())

    fun usernameValid(nilai: String): Boolean {
        val bersih = nilai.trim()
        return bersih.length >= 3 && bersih.none { it.isWhitespace() }
    }

    fun passwordValid(nilai: String): Boolean = nilai.length >= 8

    fun tanggalValid(iso: String): Boolean {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        if (runCatching { format.parse(iso) }.getOrNull() == null) return false
        // Bandingkan date-only dengan tanggal lokal hari ini; jangan memakai instant UTC
        // karena tanggal yang dipilih DatePicker adalah tengah malam UTC.
        val hariIni = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return iso <= hariIni
    }
}
