package com.mamay.ternakku.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class HasilTest {

    private fun httpError(kode: Int, body: String = "{}"): HttpException =
        HttpException(
            Response.error<Any>(kode, body.toResponseBody("application/json".toMediaType()))
        )

    @Test
    fun suksesMengembalikanData() = runTest {
        val hasil = safeCall { 42 }
        assertTrue(hasil is Hasil.Sukses)
        assertEquals(42, (hasil as Hasil.Sukses).data)
    }

    @Test
    fun ioExceptionMenjadiJaringan() = runTest {
        val hasil = safeCall<Int> { throw IOException("offline") }
        assertTrue(hasil is Hasil.Gagal)
        assertEquals(JenisGalat.JARINGAN, (hasil as Hasil.Gagal).jenis)
    }

    @Test
    fun http400MenjadiValidasi() = runTest {
        val hasil = safeCall<Int> { throw httpError(400) }
        assertEquals(JenisGalat.VALIDASI, (hasil as Hasil.Gagal).jenis)
    }

    @Test
    fun http401MenjadiSesiBerakhir() = runTest {
        val hasil = safeCall<Int> { throw httpError(401) }
        assertEquals(JenisGalat.SESI_BERAKHIR, (hasil as Hasil.Gagal).jenis)
    }

    @Test
    fun http403MenjadiSesiBerakhir() = runTest {
        val hasil = safeCall<Int> { throw httpError(403) }
        assertEquals(JenisGalat.SESI_BERAKHIR, (hasil as Hasil.Gagal).jenis)
    }

    @Test
    fun http404MenjadiTidakDitemukan() = runTest {
        val hasil = safeCall<Int> { throw httpError(404) }
        assertEquals(JenisGalat.TIDAK_DITEMUKAN, (hasil as Hasil.Gagal).jenis)
    }

    @Test
    fun http500MenjadiServer() = runTest {
        val hasil = safeCall<Int> { throw httpError(500) }
        assertEquals(JenisGalat.SERVER, (hasil as Hasil.Gagal).jenis)
    }

    @Test
    fun pesanErrorDariBodyDibaca() = runTest {
        val hasil = safeCall<Int> {
            throw httpError(401, """{"message":"Email atau password salah"}""")
        }
        assertEquals("Email atau password salah", (hasil as Hasil.Gagal).pesanServer)
    }

    @Test
    fun pesanErrorDariArrayErrorsDibaca() = runTest {
        val hasil = safeCall<Int> {
            throw httpError(400, """{"success":false,"errors":[{"msg":"Nama hewan wajib diisi"}]}""")
        }
        assertEquals("Nama hewan wajib diisi", (hasil as Hasil.Gagal).pesanServer)
    }

    @Test
    fun cancellationExceptionDilemparUlang() = runTest {
        var tertangkap = false
        try {
            safeCall<Int> { throw CancellationException("batal") }
        } catch (e: CancellationException) {
            tertangkap = true
        }
        assertTrue(tertangkap)
    }
}
