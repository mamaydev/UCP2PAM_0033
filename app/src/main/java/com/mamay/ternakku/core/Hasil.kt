package com.mamay.ternakku.core

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException

private val JSON_GALAT = Json { ignoreUnknownKeys = true }

sealed interface Hasil<out T> {
    data class Sukses<T>(val data: T) : Hasil<T>
    data class Gagal(val jenis: JenisGalat, val pesanServer: String? = null) : Hasil<Nothing>
}

enum class JenisGalat {
    JARINGAN,
    SESI_BERAKHIR,
    TIDAK_DITEMUKAN,
    VALIDASI,
    SERVER,
    TIDAK_DIKENAL
}

suspend fun <T> safeCall(blok: suspend () -> T): Hasil<T> = try {
    Hasil.Sukses(blok())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    Hasil.Gagal(petakanKodeHttp(e.code()), ambilPesanGalat(e))
} catch (e: SerializationException) {
    Hasil.Gagal(JenisGalat.TIDAK_DIKENAL)
} catch (e: IOException) {
    Hasil.Gagal(JenisGalat.JARINGAN)
} catch (e: Exception) {
    Hasil.Gagal(JenisGalat.TIDAK_DIKENAL)
}

private fun petakanKodeHttp(kode: Int): JenisGalat = when (kode) {
    401, 403 -> JenisGalat.SESI_BERAKHIR
    404 -> JenisGalat.TIDAK_DITEMUKAN
    in 400..499 -> JenisGalat.VALIDASI
    else -> JenisGalat.SERVER
}

private fun ambilPesanGalat(e: HttpException): String? {
    val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull() ?: return null
    return runCatching {
        val root = JSON_GALAT.parseToJsonElement(body).jsonObject
        root["message"]?.jsonPrimitive?.contentOrNull
            ?: root["errors"]?.jsonArray?.firstOrNull()
                ?.jsonObject?.get("msg")?.jsonPrimitive?.contentOrNull
    }.getOrNull()
}
