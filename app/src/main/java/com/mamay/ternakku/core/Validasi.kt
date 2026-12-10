package com.mamay.ternakku.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Validasi {
    const val USERNAME_MIN = 3
    const val USERNAME_MAX = 50
    const val EMAIL_MAX = 254
    const val PASSWORD_MIN = 6
    const val PASSWORD_MAX_BYTE = 72

    val DOMAIN_EMAIL = setOf("gmail.com", "yahoo.com", "yahoo.co.id", "icloud.com")

    // Pola ini sengaja lebih ketat dari versi awal agar hasil validasi klien
    // tidak menerima alamat yang akan ditolak backend (mis. a@b..c, a@b.c).
    private val POLA_EMAIL = Regex(
        """^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)*\.[A-Za-z]{2,63}${'$'}"""
    )
    private val POLA_TANGGAL = Regex("""^\d{4}-\d{2}-\d{2}${'$'}""")
    private val POLA_USERNAME = Regex("""^[\p{L}\p{N}]+${'$'}""")
    private val POLA_NAMA_HEWAN = Regex("""^[\p{L}\p{N} ]+${'$'}""")

    fun emailValid(nilai: String): Boolean {
        val bersih = nilai.trim()
        if (bersih.length !in 3..EMAIL_MAX) return false
        if (bersih.substringBefore('@').length > 64) return false
        return POLA_EMAIL.matches(bersih)
    }

    /** Registrasi hanya menerima Gmail, Yahoo, dan iCloud. Login tetap memakai [emailValid]. */
    fun emailRegistrasiValid(nilai: String): Boolean {
        if (!emailValid(nilai)) return false
        val domain = nilai.trim().substringAfterLast('@').lowercase(Locale.US)
        return domain in DOMAIN_EMAIL
    }

    fun usernameValid(nilai: String): Boolean {
        val bersih = nilai.trim()
        return bersih.length in USERNAME_MIN..USERNAME_MAX && POLA_USERNAME.matches(bersih)
    }

    /** Dipanggil dengan nilai yang sudah di-trim. */
    fun namaHewanValid(nilai: String): Boolean =
        nilai.isNotEmpty() && POLA_NAMA_HEWAN.matches(nilai)

    fun passwordValid(nilai: String): Boolean =
        nilai.length >= PASSWORD_MIN &&
            nilai.any { !it.isWhitespace() } &&
            !passwordTerlaluPanjang(nilai)

    fun passwordTerlaluPanjang(nilai: String): Boolean =
        nilai.toByteArray(Charsets.UTF_8).size > PASSWORD_MAX_BYTE

    fun hariIniIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun tanggalValid(iso: String): Boolean {
        if (!POLA_TANGGAL.matches(iso)) return false

        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val tanggal = runCatching { format.parse(iso) }.getOrNull() ?: return false
        // Tolak string yang hanya sebagian ter-parse (mis. 2023-05-20xyz).
        if (format.format(tanggal) != iso) return false

        // Bandingkan date-only dengan tanggal lokal hari ini; jangan memakai instant UTC
        // karena tanggal yang dipilih DatePicker adalah tengah malam UTC.
        return iso <= hariIniIso()
    }
}
