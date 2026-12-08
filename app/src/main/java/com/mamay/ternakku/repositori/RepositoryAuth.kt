package com.mamay.ternakku.repositori

import com.mamay.ternakku.apiservice.ServiceApiAuth
import com.mamay.ternakku.core.Hasil
import com.mamay.ternakku.core.JenisGalat
import com.mamay.ternakku.core.safeCall
import com.mamay.ternakku.modeldata.BodyDaftar
import com.mamay.ternakku.modeldata.BodyLogin

data class SesiLogin(
    val token: String,
    val username: String
)

interface RepositoryAuth {
    suspend fun login(email: String, password: String): Hasil<SesiLogin>
    suspend fun daftar(username: String, email: String, password: String): Hasil<Unit>
}

class JaringanRepositoryAuth(
    private val serviceApiAuth: ServiceApiAuth
) : RepositoryAuth {

    override suspend fun daftar(username: String, email: String, password: String): Hasil<Unit> {
        val hasil = safeCall {
            serviceApiAuth.daftar(
                BodyDaftar(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
        }
        return when (hasil) {
            is Hasil.Sukses -> Hasil.Sukses(Unit)
            is Hasil.Gagal -> hasil
        }
    }

    override suspend fun login(email: String, password: String): Hasil<SesiLogin> {
        val hasil = safeCall { serviceApiAuth.login(BodyLogin(email.trim(), password)) }
        return when (hasil) {
            is Hasil.Sukses -> {
                val body = hasil.data
                if (body.token.isBlank()) {
                    Hasil.Gagal(JenisGalat.TIDAK_DIKENAL)
                } else {
                    Hasil.Sukses(SesiLogin(body.token, body.user.username))
                }
            }
            is Hasil.Gagal ->
                if (hasil.jenis == JenisGalat.SESI_BERAKHIR) {
                    Hasil.Gagal(JenisGalat.VALIDASI, hasil.pesanServer)
                } else {
                    hasil
                }
        }
    }
}
