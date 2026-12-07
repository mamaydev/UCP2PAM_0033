package com.mamay.ternakku.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Validasi {
    private val POLA_EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun emailValid(nilai: String): Boolean = POLA_EMAIL.matches(nilai.trim())

    fun tanggalValid(iso: String): Boolean {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val tanggal = runCatching { format.parse(iso) }.getOrNull() ?: return false
        return !tanggal.after(Date())
    }
}
